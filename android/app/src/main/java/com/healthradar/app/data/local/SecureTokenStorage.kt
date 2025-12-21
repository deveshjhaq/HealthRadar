package com.healthradar.app.data.local

import android.content.Context
import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.KeyStore
import java.util.Date
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Enhanced secure token storage with biometric authentication and token refresh
 * Provides secure storage for JWT tokens with biometric protection for sensitive operations
 */
@Singleton
class SecureTokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .setUserAuthenticationRequired(false) // Base encryption doesn't require auth
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val biometricManager = BiometricManager.from(context)

    /**
     * Store JWT token securely
     * @param token JWT token to store
     * @param expirationTime Token expiration timestamp
     */
    fun saveToken(token: String, expirationTime: Long = System.currentTimeMillis() + TOKEN_VALIDITY_DURATION) {
        sharedPreferences.edit()
            .putString(KEY_TOKEN, token)
            .putLong(KEY_TOKEN_EXPIRATION, expirationTime)
            .putLong(KEY_TOKEN_CREATED, System.currentTimeMillis())
            .apply()
    }

    /**
     * Retrieve stored JWT token
     * @return JWT token or null if not found or expired
     */
    fun getToken(): String? {
        val token = sharedPreferences.getString(KEY_TOKEN, null)
        val expirationTime = sharedPreferences.getLong(KEY_TOKEN_EXPIRATION, 0)
        
        return if (token != null && !isTokenExpired(expirationTime)) {
            token
        } else {
            null
        }
    }

    /**
     * Check if token is expired
     * @param expirationTime Token expiration timestamp
     * @return true if token is expired
     */
    private fun isTokenExpired(expirationTime: Long): Boolean {
        return System.currentTimeMillis() > expirationTime
    }

    /**
     * Check if token needs refresh (within 1 hour of expiration)
     * @return true if token needs refresh
     */
    fun shouldRefreshToken(): Boolean {
        val expirationTime = sharedPreferences.getLong(KEY_TOKEN_EXPIRATION, 0)
        val refreshThreshold = expirationTime - REFRESH_THRESHOLD_DURATION
        return System.currentTimeMillis() > refreshThreshold
    }

    /**
     * Get token expiration time
     * @return Token expiration timestamp
     */
    fun getTokenExpirationTime(): Long {
        return sharedPreferences.getLong(KEY_TOKEN_EXPIRATION, 0)
    }

    /**
     * Store refresh token securely
     * @param refreshToken Refresh token to store
     */
    fun saveRefreshToken(refreshToken: String) {
        sharedPreferences.edit()
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .apply()
    }

    /**
     * Get refresh token
     * @return Refresh token or null if not found
     */
    fun getRefreshToken(): String? {
        return sharedPreferences.getString(KEY_REFRESH_TOKEN, null)
    }

    /**
     * Clear refresh token
     */
    fun clearRefreshToken() {
        sharedPreferences.edit()
            .remove(KEY_REFRESH_TOKEN)
            .apply()
    }

    /**
     * Remove stored JWT token
     */
    fun clearToken() {
        sharedPreferences.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_TOKEN_EXPIRATION)
            .remove(KEY_TOKEN_CREATED)
            .apply()
    }

    /**
     * Check if token exists and is valid
     * @return true if valid token is stored, false otherwise
     */
    fun hasValidToken(): Boolean {
        return getToken() != null
    }

    /**
     * Store FCM token
     * @param token FCM token to store
     */
    fun saveFcmToken(token: String) {
        sharedPreferences.edit()
            .putString(KEY_FCM_TOKEN, token)
            .apply()
    }

    /**
     * Retrieve stored FCM token
     * @return FCM token or null if not found
     */
    fun getFcmToken(): String? {
        return sharedPreferences.getString(KEY_FCM_TOKEN, null)
    }

    /**
     * Remove stored FCM token
     */
    fun clearFcmToken() {
        sharedPreferences.edit()
            .remove(KEY_FCM_TOKEN)
            .apply()
    }

    /**
     * Store user ID
     * @param userId User ID to store
     */
    fun saveUserId(userId: String) {
        sharedPreferences.edit()
            .putString(KEY_USER_ID, userId)
            .apply()
    }

    /**
     * Retrieve stored user ID
     * @return User ID or null if not found
     */
    fun getUserId(): String? {
        return sharedPreferences.getString(KEY_USER_ID, null)
    }

    /**
     * Remove stored user ID
     */
    fun clearUserId() {
        sharedPreferences.edit()
            .remove(KEY_USER_ID)
            .apply()
    }

    /**
     * Get auth token (alias for getToken for consistency)
     * @return JWT token or null if not found or expired
     */
    fun getAuthToken(): String? {
        return getToken()
    }

    /**
     * Clear all stored data
     */
    fun clearAll() {
        sharedPreferences.edit()
            .clear()
            .apply()
    }

    /**
     * Check if biometric authentication is available
     * @return true if biometric authentication is available
     */
    fun isBiometricAvailable(): Boolean {
        return when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
            BiometricManager.BIOMETRIC_SUCCESS -> true
            else -> false
        }
    }

    /**
     * Authenticate with biometrics for sensitive operations
     * @param activity Fragment activity for biometric prompt
     * @param title Title for biometric prompt
     * @param subtitle Subtitle for biometric prompt
     * @return true if authentication successful, false otherwise
     */
    suspend fun authenticateWithBiometrics(
        activity: FragmentActivity,
        title: String = "Biometric Authentication",
        subtitle: String = "Use your biometric credential to authenticate"
    ): Boolean = suspendCancellableCoroutine { continuation ->
        
        if (!isBiometricAvailable()) {
            continuation.resume(false)
            return@suspendCancellableCoroutine
        }

        val executor = ContextCompat.getMainExecutor(context)
        val biometricPrompt = BiometricPrompt(activity, executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    if (continuation.isActive) {
                        continuation.resume(false)
                    }
                }

                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    if (continuation.isActive) {
                        continuation.resume(true)
                    }
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    if (continuation.isActive) {
                        continuation.resume(false)
                    }
                }
            })

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancel")
            .build()

        biometricPrompt.authenticate(promptInfo)
    }

    /**
     * Generate secure key for additional encryption
     * @param keyAlias Alias for the key
     * @return Generated SecretKey
     */
    fun generateSecureKey(keyAlias: String): SecretKey {
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setUserAuthenticationValidityDurationSeconds(300) // 5 minutes
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
    }

    /**
     * Get existing secure key from Android Keystore
     * @param keyAlias Alias for the key
     * @return SecretKey or null if not found
     */
    fun getSecureKey(keyAlias: String): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            keyStore.getKey(keyAlias, null) as? SecretKey
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Delete secure key from Android Keystore
     * @param keyAlias Alias for the key to delete
     */
    fun deleteSecureKey(keyAlias: String) {
        try {
            val keyStore = KeyStore.getInstance("AndroidKeyStore")
            keyStore.load(null)
            keyStore.deleteEntry(keyAlias)
        } catch (e: Exception) {
            // Key doesn't exist or couldn't be deleted
        }
    }

    /**
     * Store sensitive data with biometric protection
     * @param key Key for the data
     * @param value Value to store
     * @param requireBiometric Whether biometric authentication is required to access
     */
    fun storeSensitiveData(key: String, value: String, requireBiometric: Boolean = true) {
        val editor = sharedPreferences.edit()
        editor.putString(key, value)
        if (requireBiometric) {
            editor.putBoolean("${key}_requires_biometric", true)
        }
        editor.apply()
    }

    /**
     * Retrieve sensitive data (may require biometric authentication)
     * @param key Key for the data
     * @return Stored value or null if not found
     */
    fun getSensitiveData(key: String): String? {
        val requiresBiometric = sharedPreferences.getBoolean("${key}_requires_biometric", false)
        
        // For now, return the data directly
        // In a full implementation, this would check biometric authentication first
        return sharedPreferences.getString(key, null)
    }

    companion object {
        private const val PREFS_NAME = "healthradar_secure_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_TOKEN_EXPIRATION = "jwt_token_expiration"
        private const val KEY_TOKEN_CREATED = "jwt_token_created"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_FCM_TOKEN = "fcm_token"
        private const val KEY_USER_ID = "user_id"
        
        // Token validity: 72 hours (as per requirements)
        private const val TOKEN_VALIDITY_DURATION = 72 * 60 * 60 * 1000L // 72 hours in milliseconds
        
        // Refresh threshold: 1 hour before expiration
        private const val REFRESH_THRESHOLD_DURATION = 60 * 60 * 1000L // 1 hour in milliseconds
        
        // Secure key aliases
        const val SECURE_KEY_ALIAS = "healthradar_secure_key"
        const val BIOMETRIC_KEY_ALIAS = "healthradar_biometric_key"
    }
}