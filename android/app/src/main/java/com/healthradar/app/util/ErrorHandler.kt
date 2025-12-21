package com.healthradar.app.util

import android.content.Context
import android.util.Log
import com.healthradar.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Comprehensive error handler for network requests and general application errors
 * Provides retry logic, user-friendly error messages, and error categorization
 */
@Singleton
class ErrorHandler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "ErrorHandler"
        private const val MAX_RETRY_ATTEMPTS = 3
        private const val INITIAL_RETRY_DELAY = 1000L // 1 second
        private const val RETRY_DELAY_MULTIPLIER = 2
    }

    /**
     * Handle network errors with retry logic
     * @param operation The suspend function to retry
     * @param maxRetries Maximum number of retry attempts
     * @return Result of the operation
     */
    suspend fun <T> handleWithRetry(
        operation: suspend () -> T,
        maxRetries: Int = MAX_RETRY_ATTEMPTS
    ): Result<T> {
        var lastException: Exception? = null
        var retryDelay = INITIAL_RETRY_DELAY

        repeat(maxRetries) { attempt ->
            try {
                val result = operation()
                return Result.success(result)
            } catch (e: Exception) {
                lastException = e
                Log.w(TAG, "Attempt ${attempt + 1} failed: ${e.message}")

                // Don't retry for certain types of errors
                if (!shouldRetry(e) || attempt == maxRetries - 1) {
                    break
                }

                // Wait before retrying with exponential backoff
                delay(retryDelay)
                retryDelay *= RETRY_DELAY_MULTIPLIER
            }
        }

        return Result.failure(lastException ?: Exception("Unknown error"))
    }

    /**
     * Determine if an error should be retried
     * @param exception The exception to check
     * @return true if the error should be retried, false otherwise
     */
    private fun shouldRetry(exception: Exception): Boolean {
        return when (exception) {
            is SocketTimeoutException,
            is ConnectException,
            is UnknownHostException -> true
            is HttpException -> {
                // Retry on server errors (5xx) but not client errors (4xx)
                exception.code() in 500..599
            }
            is IOException -> true
            else -> false
        }
    }

    /**
     * Convert exceptions to user-friendly error messages
     * @param exception The exception to convert
     * @return User-friendly error message
     */
    fun getErrorMessage(exception: Throwable): String {
        return when (exception) {
            is UnknownHostException,
            is ConnectException -> context.getString(R.string.error_no_internet)
            
            is SocketTimeoutException -> context.getString(R.string.error_connection_timeout)
            
            is HttpException -> {
                when (exception.code()) {
                    400 -> context.getString(R.string.error_bad_request)
                    401 -> context.getString(R.string.error_unauthorized)
                    403 -> context.getString(R.string.error_forbidden)
                    404 -> context.getString(R.string.error_not_found)
                    422 -> context.getString(R.string.error_validation_failed)
                    429 -> context.getString(R.string.error_too_many_requests)
                    in 500..599 -> context.getString(R.string.error_server_error)
                    else -> context.getString(R.string.error_unknown_http, exception.code())
                }
            }
            
            is IOException -> context.getString(R.string.error_network_io)
            
            else -> exception.message ?: context.getString(R.string.error_unknown)
        }
    }

    /**
     * Get error category for analytics and logging
     * @param exception The exception to categorize
     * @return Error category
     */
    fun getErrorCategory(exception: Throwable): ErrorCategory {
        return when (exception) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException,
            is IOException -> ErrorCategory.NETWORK
            
            is HttpException -> {
                when (exception.code()) {
                    401, 403 -> ErrorCategory.AUTHENTICATION
                    400, 422 -> ErrorCategory.VALIDATION
                    in 500..599 -> ErrorCategory.SERVER
                    else -> ErrorCategory.HTTP_CLIENT
                }
            }
            
            is SecurityException -> ErrorCategory.SECURITY
            is IllegalArgumentException,
            is IllegalStateException -> ErrorCategory.VALIDATION
            
            else -> ErrorCategory.UNKNOWN
        }
    }

    /**
     * Log error with appropriate level based on category
     * @param exception The exception to log
     * @param tag Optional tag for logging
     */
    fun logError(exception: Throwable, tag: String = TAG) {
        val category = getErrorCategory(exception)
        val message = "Error [${category.name}]: ${exception.message}"
        
        when (category) {
            ErrorCategory.NETWORK,
            ErrorCategory.VALIDATION -> Log.w(tag, message, exception)
            
            ErrorCategory.AUTHENTICATION,
            ErrorCategory.SECURITY,
            ErrorCategory.SERVER,
            ErrorCategory.UNKNOWN -> Log.e(tag, message, exception)
            
            ErrorCategory.HTTP_CLIENT -> Log.i(tag, message, exception)
        }
    }

    /**
     * Check if error requires user authentication
     * @param exception The exception to check
     * @return true if authentication is required
     */
    fun requiresAuthentication(exception: Throwable): Boolean {
        return when (exception) {
            is HttpException -> exception.code() == 401
            else -> false
        }
    }

    /**
     * Check if error is recoverable
     * @param exception The exception to check
     * @return true if error is recoverable
     */
    fun isRecoverable(exception: Throwable): Boolean {
        return when (exception) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException -> true
            
            is HttpException -> exception.code() in 500..599
            
            else -> false
        }
    }
}

/**
 * Error categories for classification and handling
 */
enum class ErrorCategory {
    NETWORK,
    AUTHENTICATION,
    VALIDATION,
    SERVER,
    HTTP_CLIENT,
    SECURITY,
    UNKNOWN
}

/**
 * Error result wrapper for consistent error handling
 */
sealed class ErrorResult<out T> {
    data class Success<T>(val data: T) : ErrorResult<T>()
    data class Error(
        val exception: Throwable,
        val message: String,
        val category: ErrorCategory,
        val isRecoverable: Boolean = false
    ) : ErrorResult<Nothing>()
    
    object Loading : ErrorResult<Nothing>()
}

/**
 * Extension function to convert Result to ErrorResult
 */
fun <T> Result<T>.toErrorResult(errorHandler: ErrorHandler): ErrorResult<T> {
    return fold(
        onSuccess = { ErrorResult.Success(it) },
        onFailure = { exception ->
            ErrorResult.Error(
                exception = exception,
                message = errorHandler.getErrorMessage(exception),
                category = errorHandler.getErrorCategory(exception),
                isRecoverable = errorHandler.isRecoverable(exception)
            )
        }
    )
}