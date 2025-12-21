package com.healthradar.app.data.remote.interceptor

import com.healthradar.app.util.AuthErrorHandler
import com.healthradar.app.util.ErrorHandler
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject

class ErrorInterceptor @Inject constructor(
    private val errorHandler: ErrorHandler,
    private val authErrorHandler: AuthErrorHandler
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        try {
            val response = chain.proceed(request)
            
            // Handle specific error codes
            when (response.code) {
                401 -> {
                    // Handle authentication errors
                    val exception = IOException("Unauthorized: ${response.code}")
                    runBlocking {
                        authErrorHandler.handleAuthError(exception)
                    }
                    errorHandler.logError(exception)
                }
                403 -> {
                    // Handle forbidden errors
                    val exception = IOException("Forbidden: ${response.code}")
                    runBlocking {
                        authErrorHandler.handleAuthError(exception)
                    }
                    errorHandler.logError(exception)
                }
                500, 502, 503, 504 -> {
                    // Handle server errors
                    val exception = IOException("Server error: ${response.code}")
                    errorHandler.logError(exception)
                    throw exception
                }
                in 400..499 -> {
                    // Handle client errors
                    val exception = IOException("Client error: ${response.code}")
                    errorHandler.logError(exception)
                }
            }
            
            return response
        } catch (e: IOException) {
            errorHandler.logError(e)
            throw e
        } catch (e: Exception) {
            errorHandler.logError(e)
            throw e
        }
    }
}
