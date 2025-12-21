package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Notification
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for notification operations
 */
interface NotificationRepository {
    /**
     * Get all notifications for user (offline-first)
     * @param userId User ID
     * @return Flow of list of notifications
     */
    fun getNotifications(userId: String): Flow<List<Notification>>
    
    /**
     * Get unread notification count (offline-first)
     * @param userId User ID
     * @return Flow of unread count
     */
    fun getUnreadCount(userId: String): Flow<Int>
    
    /**
     * Fetch notifications from API and sync with local database
     * @return Result indicating success or error
     */
    suspend fun syncNotifications(): Result<Unit>
    
    /**
     * Mark notification as read
     * @param notificationId Notification ID
     * @return Result indicating success or error
     */
    suspend fun markAsRead(notificationId: String): Result<Unit>
    
    /**
     * Clear all cached notifications
     */
    suspend fun clearCache()
    
    /**
     * Get user notifications (alias for getNotifications)
     * @param userId User ID
     * @return Result containing list of notifications or error
     */
    suspend fun getUserNotifications(userId: String): Result<List<Notification>>
    
    /**
     * Mark all notifications as read
     * @param userId User ID
     * @return Result indicating success or error
     */
    suspend fun markAllAsRead(userId: String): Result<Unit>
    
    /**
     * Delete notification
     * @param notificationId Notification ID
     * @return Result indicating success or error
     */
    suspend fun deleteNotification(notificationId: String): Result<Unit>
}
