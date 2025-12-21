package com.healthradar.app.presentation.navigation

import android.content.Intent
import android.net.Uri
import androidx.navigation.NavController

/**
 * Handles deep linking for notifications and external links
 */
object DeepLinkHandler {
    
    private const val SCHEME = "healthradar"
    private const val HOST = "app"
    
    /**
     * Deep link URIs for different screens
     */
    object DeepLinks {
        const val APPOINTMENT_DETAIL = "$SCHEME://$HOST/appointment/{appointmentId}"
        const val CHAT = "$SCHEME://$HOST/chat/{appointmentId}"
        const val VIDEO_CALL = "$SCHEME://$HOST/video/{appointmentId}"
        const val PROVIDER_PROFILE = "$SCHEME://$HOST/provider/{providerId}"
        const val ARTICLE_DETAIL = "$SCHEME://$HOST/article/{articleId}"
        const val NOTIFICATIONS = "$SCHEME://$HOST/notifications"
        const val REFUND_REQUEST = "$SCHEME://$HOST/refund/{appointmentId}"
    }
    
    /**
     * Handle incoming deep link intent
     */
    fun handleDeepLink(intent: Intent, navController: NavController): Boolean {
        val uri = intent.data ?: return false
        
        if (uri.scheme != SCHEME || uri.host != HOST) {
            return false
        }
        
        return when (uri.pathSegments.firstOrNull()) {
            "appointment" -> {
                val appointmentId = uri.pathSegments.getOrNull(1)
                if (appointmentId != null) {
                    navController.navigate(Screen.AppointmentDetail.createRoute(appointmentId))
                    true
                } else false
            }
            "chat" -> {
                val appointmentId = uri.pathSegments.getOrNull(1)
                if (appointmentId != null) {
                    navController.navigate(Screen.Chat.createRoute(appointmentId))
                    true
                } else false
            }
            "video" -> {
                val appointmentId = uri.pathSegments.getOrNull(1)
                if (appointmentId != null) {
                    navController.navigate(Screen.VideoCall.createRoute(appointmentId))
                    true
                } else false
            }
            "provider" -> {
                val providerId = uri.pathSegments.getOrNull(1)
                if (providerId != null) {
                    navController.navigate(Screen.ProviderProfile.createRoute(providerId))
                    true
                } else false
            }
            "article" -> {
                val articleId = uri.pathSegments.getOrNull(1)
                if (articleId != null) {
                    navController.navigate(Screen.ArticleDetail.createRoute(articleId))
                    true
                } else false
            }
            "notifications" -> {
                navController.navigate(Screen.Notifications.route)
                true
            }
            "refund" -> {
                val appointmentId = uri.pathSegments.getOrNull(1)
                if (appointmentId != null) {
                    navController.navigate(Screen.RefundRequest.createRoute(appointmentId))
                    true
                } else false
            }
            else -> false
        }
    }
    
    /**
     * Create deep link URI for notification
     */
    fun createNotificationDeepLink(type: String, id: String): Uri {
        return when (type) {
            "appointment_confirmed" -> Uri.parse(DeepLinks.APPOINTMENT_DETAIL.replace("{appointmentId}", id))
            "appointment_reminder" -> Uri.parse(DeepLinks.APPOINTMENT_DETAIL.replace("{appointmentId}", id))
            "chat_message" -> Uri.parse(DeepLinks.CHAT.replace("{appointmentId}", id))
            "video_call_ready" -> Uri.parse(DeepLinks.VIDEO_CALL.replace("{appointmentId}", id))
            "refund_approved" -> Uri.parse(DeepLinks.REFUND_REQUEST.replace("{appointmentId}", id))
            "article_published" -> Uri.parse(DeepLinks.ARTICLE_DETAIL.replace("{articleId}", id))
            else -> Uri.parse(DeepLinks.NOTIFICATIONS)
        }
    }
    
    /**
     * Create share link for provider profile
     */
    fun createProviderShareLink(providerId: String): String {
        return DeepLinks.PROVIDER_PROFILE.replace("{providerId}", providerId)
    }
    
    /**
     * Create share link for article
     */
    fun createArticleShareLink(articleId: String): String {
        return DeepLinks.ARTICLE_DETAIL.replace("{articleId}", articleId)
    }
}