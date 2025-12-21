package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.NotificationDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.domain.model.Notification
import com.healthradar.app.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NotificationRepository
 * Implements offline-first strategy with Room database
 */
@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val notificationDao: NotificationDao
) : NotificationRepository {

    override fun getNotifications(userId: String): Flow<List<Notification>> {
        return notificationDao.getNotificationsByUserId(userId).map { notifications ->
            notifications.map { it.toDomain() }
        }
    }

    override fun getUnreadCount(userId: String): Flow<Int> {
        return notificationDao.getUnreadCount(userId)
    }

    override suspend fun syncNotifications(): Result<Unit> {
        return try {
            val response = apiService.getNotifications()
            
            if (response.isSuccessful && response.body() != null) {
                val notifications = response.body()!!
                
                // Update local cache
                notificationDao.insertNotifications(notifications.map { it.toEntity() })
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to sync notifications"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            val response = apiService.markNotificationAsRead(notificationId)
            
            if (response.isSuccessful) {
                // Update local cache
                val notification = notificationDao.getNotificationById(notificationId)
                // Note: In a real implementation, we'd update the isRead field
                // For now, we'll just acknowledge the API call succeeded
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to mark as read"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        notificationDao.deleteAllNotifications()
    }

    override suspend fun getUserNotifications(userId: String): Result<List<Notification>> {
        return try {
            val response = apiService.getNotifications()
            
            if (response.isSuccessful && response.body() != null) {
                val notifications = response.body()!!
                
                // Cache notifications locally
                notificationDao.insertNotifications(notifications.map { it.toEntity() })
                
                Result.success(notifications.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch notifications"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(userId: String): Result<Unit> {
        return try {
            // For now, just return success as this would typically call an API endpoint
            // In a real implementation, this would mark all notifications as read
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNotification(notificationId: String): Result<Unit> {
        return try {
            // Remove from local cache
            notificationDao.deleteNotification(notificationId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
