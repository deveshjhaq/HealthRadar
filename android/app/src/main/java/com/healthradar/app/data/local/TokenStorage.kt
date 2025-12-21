package com.healthradar.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure token storage using EncryptedSharedPreferences
 * Stores JWT tokens securely using Android Keystore
 */
@Singleton
class TokenStorage @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val sharedPreferences: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        PREFS_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    /**
     * Store JWT token securely
     * @param token JWT token to store
     */
    fun saveToken(token: String) {
        sharedPreferences.edit()
            .putString(KEY_TOKEN, token)
            .apply()
    }

    /**
     * Retrieve stored JWT token
     * @return JWT token or null if not found
     */
    fun getToken(): String? {
        return sharedPreferences.getString(KEY_TOKEN, null)
    }

    /**
     * Remove stored JWT token
     */
    fun clearToken() {
        sharedPreferences.edit()
            .remove(KEY_TOKEN)
            .apply()
    }

    /**
     * Check if token exists
     * @return true if token is stored, false otherwise
     */
    fun hasToken(): Boolean {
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
     * @return JWT token or null if not found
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

    companion object {
        private const val PREFS_NAME = "healthradar_secure_prefs"
        private const val KEY_TOKEN = "jwt_token"
        private const val KEY_FCM_TOKEN = "fcm_token"
        private const val KEY_USER_ID = "user_id"
    }
}
