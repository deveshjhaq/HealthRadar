package com.healthradar.app.data.service

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.remote.HealthRadarApiService
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages FCM token registration and updates
 */
@Singleton
class FCMTokenManager @Inject constructor(
    private val tokenStorage: TokenStorage,
    private val apiService: HealthRadarApiService
) {
    companion object {
        private const val TAG = "FCMTokenManager"
    }

    /**
     * Initialize FCM token registration
     * Should be called after user login
     */
    suspend fun initializeFCMToken() {
        try {
            // Get current FCM token
            val token = FirebaseMessaging.getInstance().token.await()
            Log.d(TAG, "FCM token retrieved: $token")
            
            // Store token locally
            tokenStorage.saveFcmToken(token)
            
            // Send token to backend if user is authenticated
            val authToken = tokenStorage.getAuthToken()
            if (authToken != null) {
                updateTokenOnServer(token)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize FCM token", e)
        }
    }

    /**
     * Update FCM token on server
     */
    suspend fun updateTokenOnServer(fcmToken: String): Result<Unit> {
        return try {
            val response = apiService.updateFcmToken(mapOf("fcm_token" to fcmToken))
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token updated on server successfully")
                Result.success(Unit)
            } else {
                val error = "Failed to update FCM token on server: ${response.code()}"
                Log.e(TAG, error)
                Result.failure(Exception(error))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating FCM token on server", e)
            Result.failure(e)
        }
    }

    /**
     * Clear FCM token from server and local storage
     * Should be called on logout
     */
    suspend fun clearFCMToken(): Result<Unit> {
        return try {
            // Clear token on server by sending empty token
            val response = apiService.updateFcmToken(mapOf("fcm_token" to ""))
            
            // Clear local token regardless of server response
            tokenStorage.clearFcmToken()
            
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token cleared successfully")
                Result.success(Unit)
            } else {
                val error = "Failed to clear FCM token on server: ${response.code()}"
                Log.w(TAG, error)
                // Still return success since local token was cleared
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception clearing FCM token", e)
            // Clear local token even if server call fails
            tokenStorage.clearFcmToken()
            Result.failure(e)
        }
    }

    /**
     * Get current FCM token
     */
    suspend fun getCurrentToken(): String? {
        return try {
            FirebaseMessaging.getInstance().token.await()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get current FCM token", e)
            null
        }
    }

    /**
     * Subscribe to topic for broadcast notifications
     */
    suspend fun subscribeToTopic(topic: String): Result<Unit> {
        return try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            Log.d(TAG, "Subscribed to topic: $topic")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to subscribe to topic: $topic", e)
            Result.failure(e)
        }
    }

    /**
     * Unsubscribe from topic
     */
    suspend fun unsubscribeFromTopic(topic: String): Result<Unit> {
        return try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            Log.d(TAG, "Unsubscribed from topic: $topic")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to unsubscribe from topic: $topic", e)
            Result.failure(e)
        }
    }
}