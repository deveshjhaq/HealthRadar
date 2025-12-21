package com.healthradar.app.util

import android.content.Context
import android.util.Log
import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handles authentication-related errors and automatic logout
 * Provides centralized authentication error handling across the app
 */
@Singleton
class AuthErrorHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val tokenStorage: TokenStorage
) {
    companion object {
        private const val TAG = "AuthErrorHandler"
    }

    private val _authErrorEvents = MutableSharedFlow<AuthErrorEvent>()
    val authErrorEvents: SharedFlow<AuthErrorEvent> = _authErrorEvents.asSharedFlow()

    /**
     * Handle authentication errors and trigger appropriate actions
     * @param exception The exception to handle
     * @return true if the error was handled, false otherwise
     */
    suspend fun handleAuthError(exception: Throwable): Boolean {
        return when {
            isTokenExpiredError(exception) -> {
                handleTokenExpired()
                true
            }
            isUnauthorizedError(exception) -> {
                handleUnauthorized()
                true
            }
            isForbiddenError(exception) -> {
                handleForbidden()
                true
            }
            else -> false
        }
    }

    /**
     * Check if the error indicates an expired token
     */
    private fun isTokenExpiredError(exception: Throwable): Boolean {
        return when (exception) {
            is HttpException -> {
                exception.code() == 401 && 
                (exception.message()?.contains("token", ignoreCase = true) == true ||
                 exception.message()?.contains("expired", ignoreCase = true) == true)
            }
            else -> false
        }
    }

    /**
     * Check if the error is unauthorized (401)
     */
    private fun isUnauthorizedError(exception: Throwable): Boolean {
        return when (exception) {
            is HttpException -> exception.code() == 401
            else -> false
        }
    }

    /**
     * Check if the error is forbidden (403)
     */
    private fun isForbiddenError(exception: Throwable): Boolean {
        return when (exception) {
            is HttpException -> exception.code() == 403
            else -> false
        }
    }

    /**
     * Handle token expiration by clearing stored data and triggering logout
     */
    private suspend fun handleTokenExpired() {
        Log.i(TAG, "Token expired, clearing authentication data")
        
        // Clear all stored authentication data
        tokenStorage.clearAll()
        
        // Emit event to trigger navigation to login
        _authErrorEvents.emit(
            AuthErrorEvent.TokenExpired(
                message = context.getString(R.string.error_session_expired)
            )
        )
    }

    /**
     * Handle unauthorized access
     */
    private suspend fun handleUnauthorized() {
        Log.w(TAG, "Unauthorized access detected")
        
        // Clear authentication data
        tokenStorage.clearAll()
        
        // Emit event to trigger navigation to login
        _authErrorEvents.emit(
            AuthErrorEvent.Unauthorized(
                message = context.getString(R.string.error_unauthorized_access)
            )
        )
    }

    /**
     * Handle forbidden access
     */
    private suspend fun handleForbidden() {
        Log.w(TAG, "Forbidden access detected")
        
        // Don't clear token for forbidden errors as user might still be authenticated
        // but just doesn't have permission for this specific resource
        _authErrorEvents.emit(
            AuthErrorEvent.Forbidden(
                message = context.getString(R.string.error_access_denied)
            )
        )
    }

    /**
     * Manually trigger logout (for user-initiated logout)
     */
    suspend fun logout() {
        Log.i(TAG, "Manual logout initiated")
        
        // Clear all stored data
        tokenStorage.clearAll()
        
        // Emit logout event
        _authErrorEvents.emit(
            AuthErrorEvent.ManualLogout(
                message = context.getString(R.string.message_logged_out)
            )
        )
    }

    /**
     * Check if user is currently authenticated
     */
    fun isAuthenticated(): Boolean {
        return tokenStorage.hasToken()
    }

    /**
     * Get current auth token
     */
    fun getAuthToken(): String? {
        return tokenStorage.getToken()
    }

    /**
     * Validate token format (basic validation)
     */
    fun isValidTokenFormat(token: String?): Boolean {
        if (token.isNullOrBlank()) return false
        
        // Basic JWT format validation (header.payload.signature)
        val parts = token.split(".")
        return parts.size == 3 && parts.all { it.isNotBlank() }
    }

    /**
     * Get authentication error message for display
     */
    fun getAuthErrorMessage(exception: Throwable): String {
        return when {
            isTokenExpiredError(exception) -> context.getString(R.string.error_session_expired)
            isUnauthorizedError(exception) -> context.getString(R.string.error_please_login)
            isForbiddenError(exception) -> context.getString(R.string.error_access_denied)
            else -> context.getString(R.string.error_authentication_failed)
        }
    }
}

/**
 * Authentication error events that can be observed by UI components
 */
sealed class AuthErrorEvent {
    data class TokenExpired(val message: String) : AuthErrorEvent()
    data class Unauthorized(val message: String) : AuthErrorEvent()
    data class Forbidden(val message: String) : AuthErrorEvent()
    data class ManualLogout(val message: String) : AuthErrorEvent()
}