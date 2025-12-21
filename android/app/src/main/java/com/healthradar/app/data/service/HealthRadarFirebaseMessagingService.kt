package com.healthradar.app.data.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.healthradar.app.R
import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.local.dao.NotificationDao
import com.healthradar.app.data.local.entity.NotificationEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.presentation.MainActivity
import com.healthradar.app.presentation.navigation.DeepLinkHandler
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * Firebase Cloud Messaging service for handling push notifications
 * Handles notification reception, display, and deep link navigation
 */
@AndroidEntryPoint
class HealthRadarFirebaseMessagingService : FirebaseMessagingService() {

    @Inject
    lateinit var tokenStorage: TokenStorage
    
    @Inject
    lateinit var apiService: HealthRadarApiService
    
    @Inject
    lateinit var notificationDao: NotificationDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "FCMService"
        private const val CHANNEL_ID = "healthradar_notifications"
        private const val CHANNEL_NAME = "HealthRadar Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications for appointments, messages, and updates"
        private const val NOTIFICATION_ID_BASE = 1000
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    /**
     * Called when a new FCM token is generated
     * Updates the token on the backend server
     */
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token received: $token")
        
        serviceScope.launch {
            try {
                // Store token locally
                tokenStorage.saveFcmToken(token)
                
                // Send token to backend if user is authenticated
                val authToken = tokenStorage.getAuthToken()
                if (authToken != null) {
                    updateTokenOnServer(token)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to handle new FCM token", e)
            }
        }
    }

    /**
     * Called when a message is received
     * Handles notification display and local storage
     */
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        Log.d(TAG, "Message received from: ${remoteMessage.from}")
        
        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message data payload: ${remoteMessage.data}")
            handleDataMessage(remoteMessage.data)
        }

        // Handle notification payload
        remoteMessage.notification?.let { notification ->
            Log.d(TAG, "Message notification body: ${notification.body}")
            
            val title = notification.title ?: "HealthRadar"
            val body = notification.body ?: ""
            val data = remoteMessage.data
            
            showNotification(title, body, data)
            storeNotificationLocally(title, body, data)
        }
    }

    /**
     * Handle data-only messages
     */
    private fun handleDataMessage(data: Map<String, String>) {
        val title = data["title"] ?: "HealthRadar"
        val body = data["body"] ?: ""
        val type = data["type"] ?: "general"
        
        showNotification(title, body, data)
        storeNotificationLocally(title, body, data)
    }

    /**
     * Display notification to user
     */
    private fun showNotification(title: String, body: String, data: Map<String, String>) {
        val intent = createNotificationIntent(data)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)

        // Add action buttons based on notification type
        addNotificationActions(notificationBuilder, data)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = generateNotificationId(data)
        notificationManager.notify(notificationId, notificationBuilder.build())
    }

    /**
     * Create intent for notification click
     */
    private fun createNotificationIntent(data: Map<String, String>): Intent {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val type = data["type"]
        val id = data["id"] ?: data["appointment_id"] ?: data["article_id"]

        if (type != null && id != null) {
            val deepLinkUri = DeepLinkHandler.createNotificationDeepLink(type, id)
            intent.data = deepLinkUri
        }

        return intent
    }

    /**
     * Add action buttons to notification based on type
     */
    private fun addNotificationActions(
        builder: NotificationCompat.Builder,
        data: Map<String, String>
    ) {
        when (data["type"]) {
            "appointment_confirmed" -> {
                // Add "View Appointment" action
                val viewIntent = createNotificationIntent(data)
                val viewPendingIntent = PendingIntent.getActivity(
                    this,
                    1,
                    viewIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(
                    R.drawable.ic_launcher_foreground,
                    "View Appointment",
                    viewPendingIntent
                )
            }
            "chat_message" -> {
                // Add "Reply" action
                val replyIntent = createNotificationIntent(data)
                val replyPendingIntent = PendingIntent.getActivity(
                    this,
                    2,
                    replyIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(
                    R.drawable.ic_launcher_foreground,
                    "Reply",
                    replyPendingIntent
                )
            }
            "video_call_ready" -> {
                // Add "Join Call" action
                val joinIntent = createNotificationIntent(data)
                val joinPendingIntent = PendingIntent.getActivity(
                    this,
                    3,
                    joinIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                builder.addAction(
                    R.drawable.ic_launcher_foreground,
                    "Join Call",
                    joinPendingIntent
                )
            }
        }
    }

    /**
     * Store notification in local database
     */
    private fun storeNotificationLocally(title: String, body: String, data: Map<String, String>) {
        serviceScope.launch {
            try {
                val userId = tokenStorage.getUserId() ?: return@launch
                
                val notification = NotificationEntity(
                    id = data["notification_id"] ?: UUID.randomUUID().toString(),
                    userId = userId,
                    title = title,
                    message = body,
                    type = data["type"] ?: "general",
                    isRead = false,
                    createdAt = System.currentTimeMillis().toString()
                )
                
                notificationDao.insertNotification(notification)
                Log.d(TAG, "Notification stored locally: ${notification.id}")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to store notification locally", e)
            }
        }
    }

    /**
     * Generate unique notification ID based on data
     */
    private fun generateNotificationId(data: Map<String, String>): Int {
        val id = data["notification_id"] ?: data["id"] ?: UUID.randomUUID().toString()
        return NOTIFICATION_ID_BASE + id.hashCode()
    }

    /**
     * Create notification channel for Android O and above
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableLights(true)
                enableVibration(true)
                setShowBadge(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Update FCM token on backend server
     */
    private suspend fun updateTokenOnServer(token: String) {
        try {
            val response = apiService.updateFcmToken(mapOf("fcm_token" to token))
            if (response.isSuccessful) {
                Log.d(TAG, "FCM token updated on server successfully")
            } else {
                Log.e(TAG, "Failed to update FCM token on server: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception updating FCM token on server", e)
        }
    }
}