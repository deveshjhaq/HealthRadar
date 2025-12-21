package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.NotificationEntity
import com.healthradar.app.data.remote.dto.NotificationDto
import com.healthradar.app.domain.model.Notification

/**
 * Convert NotificationDto to Notification domain model
 */
fun NotificationDto.toDomain(): Notification {
    return Notification(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = type,
        isRead = isRead,
        createdAt = createdAt
    )
}

/**
 * Convert NotificationDto to NotificationEntity for local storage
 */
fun NotificationDto.toEntity(): NotificationEntity {
    return NotificationEntity(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = type,
        isRead = isRead,
        createdAt = createdAt
    )
}

/**
 * Convert NotificationEntity to Notification domain model
 */
fun NotificationEntity.toDomain(): Notification {
    return Notification(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = type,
        isRead = isRead,
        createdAt = createdAt
    )
}

/**
 * Convert NotificationEntity to NotificationDto for API
 */
fun NotificationEntity.toDto(): NotificationDto {
    return NotificationDto(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = type,
        isRead = isRead,
        createdAt = createdAt
    )
}
