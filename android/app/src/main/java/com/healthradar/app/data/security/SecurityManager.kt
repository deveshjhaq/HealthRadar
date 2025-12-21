package com.healthradar.app.data.security

import androidx.fragment.app.FragmentActivity
import com.healthradar.app.data.local.SecureTokenStorage
import com.healthradar.app.data.service.TokenRefreshService
import com.healthradar.app.util.BiometricAuthHelper
import com.healthradar.app.util.BiometricAuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central security manager for the HealthRadar app
 * Coordinates all security features including biometric authentication,
 * token management, and secure storage
 */
@Singleton
class SecurityManager @Inject constructor(
    private val secureTokenStorage: SecureTokenStorage,
    private val tokenRefreshService: TokenRefreshService,
    private val biometricAuthHelper: BiometricAuthHelper
) {

    private val _securityState = MutableStateFlow(SecurityState())
    val securityState: StateFlow<SecurityState> = _securityState.asStateFlow()

    private var failedAuthAttempts = 0
    private var lastFailedAttemptTime = 0L

    /**
     * Initialize security manager
     */
    fun initialize() {
        // Start token refresh monitoring
        tokenRefreshService.startTokenRefreshMonitoring()
        
        // Update security state
        updateSecurityState()
    }

    /**
     * Authenticate user for sensitive operation
     * @param activity Fragment activity for biometric prompt
     * @param operation Security operation being performed
     * @param title Title for biometric prompt
     * @param subtitle Subtitle for biometric prompt
     * @return Authentication result
     */
    suspend fun authenticateForOperation(
        activity: FragmentActivity,
        operation: SecurityOperation,
        title: String = "Authentication Required",
        subtitle: String = "Please authenticate to continue"
    ): AuthenticationResult {
        
        // Check if operation requires biometric authentication
        if (!SecurityConfig.requiresBiometricAuth(operation)) {
            return AuthenticationResult.Success
        }

        // Check if biometric authentication is available
        if (!biometricAuthHelper.isBiometricAvailable()) {
            return AuthenticationResult.BiometricNotAvailable
        }

        // Check for lockout
        if (isLockedOut()) {
            return AuthenticationResult.LockedOut(getRemainingLockoutTime())
        }

        // Perform biometric authentication
        return when (val result = biometricAuthHelper.authenticateWithBiometrics(activity, title, subtitle)) {
            is BiometricAuthResult.Success -> {
                resetFailedAttempts()
                AuthenticationResult.Success
            }
            is BiometricAuthResult.UserCanceled -> {
                AuthenticationResult.UserCanceled
            }
            is BiometricAuthResult.NegativeButton -> {
                AuthenticationResult.UserCanceled
            }
            is BiometricAuthResult.Lockout -> {
                AuthenticationResult.BiometricLockout
            }
            is BiometricAuthResult.PermanentLockout -> {
                AuthenticationResult.BiometricPermanentLockout
            }
            is BiometricAuthResult.Error -> {
                incrementFailedAttempts()
                AuthenticationResult.Error(result.message)
            }
        }
    }

    /**
     * Check if user is currently locked out
     * @return true if user is locked out
     */
    private fun isLockedOut(): Boolean {
        if (failedAuthAttempts < SecurityConfig.getMaxFailedAuthAttempts()) {
            return false
        }

        val lockoutDuration = SecurityConfig.getLockoutDuration()
        val timeSinceLastAttempt = System.currentTimeMillis() - lastFailedAttemptTime
        
        return timeSinceLastAttempt < lockoutDuration
    }

    /**
     * Get remaining lockout time in milliseconds
     * @return Remaining lockout time
     */
    private fun getRemainingLockoutTime(): Long {
        val lockoutDuration = SecurityConfig.getLockoutDuration()
        val timeSinceLastAttempt = System.currentTimeMillis() - lastFailedAttemptTime
        return maxOf(0, lockoutDuration - timeSinceLastAttempt)
    }

    /**
     * Increment failed authentication attempts
     */
    private fun incrementFailedAttempts() {
        failedAuthAttempts++
        lastFailedAttemptTime = System.currentTimeMillis()
        updateSecurityState()
    }

    /**
     * Reset failed authentication attempts
     */
    private fun resetFailedAttempts() {
        failedAuthAttempts = 0
        lastFailedAttemptTime = 0L
        updateSecurityState()
    }

    /**
     * Check if token needs refresh
     * @return true if token needs refresh
     */
    fun shouldRefreshToken(): Boolean {
        return secureTokenStorage.shouldRefreshToken()
    }

    /**
     * Force token refresh
     * @return true if refresh successful
     */
    suspend fun refreshToken(): Boolean {
        return tokenRefreshService.forceTokenRefresh()
    }

    /**
     * Clear all security data (logout)
     */
    fun clearSecurityData() {
        secureTokenStorage.clearAll()
        resetFailedAttempts()
        updateSecurityState()
    }

    /**
     * Get security level for operation
     * @param operation Security operation
     * @return Security level
     */
    fun getSecurityLevel(operation: SecurityOperation): SecurityConfig.SecurityLevel {
        return SecurityConfig.getSecurityLevel(operation)
    }

    /**
     * Check if biometric authentication is available
     * @return true if biometric authentication is available
     */
    fun isBiometricAvailable(): Boolean {
        return biometricAuthHelper.isBiometricAvailable()
    }

    /**
     * Get biometric availability status
     * @return Biometric availability
     */
    fun getBiometricAvailability() = biometricAuthHelper.getBiometricAvailability()

    /**
     * Store sensitive data with appropriate security level
     * @param key Data key
     * @param value Data value
     * @param operation Security operation context
     */
    fun storeSensitiveData(key: String, value: String, operation: SecurityOperation) {
        val requiresBiometric = SecurityConfig.requiresBiometricAuth(operation)
        secureTokenStorage.storeSensitiveData(key, value, requiresBiometric)
    }

    /**
     * Retrieve sensitive data
     * @param key Data key
     * @return Data value or null
     */
    fun getSensitiveData(key: String): String? {
        return secureTokenStorage.getSensitiveData(key)
    }

    /**
     * Update security state
     */
    private fun updateSecurityState() {
        _securityState.value = SecurityState(
            isAuthenticated = secureTokenStorage.hasValidToken(),
            isBiometricAvailable = biometricAuthHelper.isBiometricAvailable(),
            failedAuthAttempts = failedAuthAttempts,
            isLockedOut = isLockedOut(),
            remainingLockoutTime = if (isLockedOut()) getRemainingLockoutTime() else 0L,
            tokenNeedsRefresh = secureTokenStorage.shouldRefreshToken(),
            isTokenRefreshInProgress = tokenRefreshService.isRefreshInProgress()
        )
    }

    /**
     * Get current security state
     * @return Current security state
     */
    fun getCurrentSecurityState(): SecurityState {
        updateSecurityState()
        return _securityState.value
    }
}

/**
 * Security state data class
 */
data class SecurityState(
    val isAuthenticated: Boolean = false,
    val isBiometricAvailable: Boolean = false,
    val failedAuthAttempts: Int = 0,
    val isLockedOut: Boolean = false,
    val remainingLockoutTime: Long = 0L,
    val tokenNeedsRefresh: Boolean = false,
    val isTokenRefreshInProgress: Boolean = false
)

/**
 * Authentication result sealed class
 */
sealed class AuthenticationResult {
    object Success : AuthenticationResult()
    object UserCanceled : AuthenticationResult()
    object BiometricNotAvailable : AuthenticationResult()
    object BiometricLockout : AuthenticationResult()
    object BiometricPermanentLockout : AuthenticationResult()
    data class LockedOut(val remainingTime: Long) : AuthenticationResult()
    data class Error(val message: String) : AuthenticationResult()
}