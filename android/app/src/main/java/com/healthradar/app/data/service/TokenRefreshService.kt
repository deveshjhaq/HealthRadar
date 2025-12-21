package com.healthradar.app.data.service

import com.healthradar.app.data.local.SecureTokenStorage
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.RefreshTokenRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for handling automatic JWT token refresh
 * Monitors token expiration and refreshes tokens automatically with retry logic
 */
@Singleton
class TokenRefreshService @Inject constructor(
    private val tokenStorage: SecureTokenStorage,
    private val apiService: HealthRadarApiService
) {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()
    private var isRefreshing = false
    private var refreshAttempts = 0

    /**
     * Start automatic token refresh monitoring
     */
    fun startTokenRefreshMonitoring() {
        serviceScope.launch {
            while (true) {
                try {
                    if (tokenStorage.hasValidToken() && tokenStorage.shouldRefreshToken()) {
                        refreshTokenIfNeeded()
                    }
                    // Check every 5 minutes
                    delay(REFRESH_CHECK_INTERVAL)
                } catch (e: Exception) {
                    // Log error and continue monitoring
                    delay(REFRESH_CHECK_INTERVAL)
                }
            }
        }
    }

    /**
     * Refresh token if needed with retry logic
     * @return true if refresh successful, false otherwise
     */
    suspend fun refreshTokenIfNeeded(): Boolean {
        return refreshMutex.withLock {
            if (isRefreshing) {
                return@withLock false
            }

            if (!tokenStorage.shouldRefreshToken()) {
                return@withLock true
            }

            isRefreshing = true
            var success = false

            try {
                success = performTokenRefresh()
                if (success) {
                    refreshAttempts = 0
                } else {
                    refreshAttempts++
                }
            } catch (e: Exception) {
                refreshAttempts++
            } finally {
                isRefreshing = false
            }

            // If max attempts reached, clear tokens to force re-login
            if (refreshAttempts >= MAX_REFRESH_ATTEMPTS) {
                tokenStorage.clearAll()
                refreshAttempts = 0
            }

            success
        }
    }

    /**
     * Perform the actual token refresh API call
     * @return true if refresh successful, false otherwise
     */
    private suspend fun performTokenRefresh(): Boolean {
        val refreshToken = tokenStorage.getRefreshToken()
        if (refreshToken == null) {
            // No refresh token available, need to re-login
            return false
        }

        return try {
            val response = apiService.refreshToken(RefreshTokenRequest(refreshToken))
            
            if (response.isSuccessful && response.body() != null) {
                val refreshResponse = response.body()!!
                
                // Store new tokens
                tokenStorage.saveToken(
                    refreshResponse.accessToken,
                    System.currentTimeMillis() + TOKEN_VALIDITY_DURATION
                )
                
                if (refreshResponse.refreshToken != null) {
                    tokenStorage.saveRefreshToken(refreshResponse.refreshToken)
                }
                
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /**
     * Force token refresh (for manual refresh)
     * @return true if refresh successful, false otherwise
     */
    suspend fun forceTokenRefresh(): Boolean {
        return refreshMutex.withLock {
            if (isRefreshing) {
                return@withLock false
            }

            isRefreshing = true
            var success = false

            try {
                success = performTokenRefresh()
            } catch (e: Exception) {
                // Handle exception
            } finally {
                isRefreshing = false
            }

            success
        }
    }

    /**
     * Check if token refresh is currently in progress
     * @return true if refresh is in progress
     */
    fun isRefreshInProgress(): Boolean {
        return isRefreshing
    }

    /**
     * Get number of failed refresh attempts
     * @return Number of failed attempts
     */
    fun getRefreshAttempts(): Int {
        return refreshAttempts
    }

    /**
     * Reset refresh attempts counter
     */
    fun resetRefreshAttempts() {
        refreshAttempts = 0
    }

    /**
     * Stop token refresh monitoring
     */
    fun stopTokenRefreshMonitoring() {
        // The coroutine will naturally stop when the service is destroyed
        // or when the scope is cancelled
    }

    companion object {
        // Check for token refresh every 5 minutes
        private const val REFRESH_CHECK_INTERVAL = 5 * 60 * 1000L // 5 minutes in milliseconds
        
        // Maximum number of refresh attempts before forcing re-login
        private const val MAX_REFRESH_ATTEMPTS = 3
        
        // Token validity: 72 hours (as per requirements)
        private const val TOKEN_VALIDITY_DURATION = 72 * 60 * 60 * 1000L // 72 hours in milliseconds
    }
}