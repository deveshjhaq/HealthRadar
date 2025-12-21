package com.healthradar.app.data.mapper

import com.healthradar.app.data.remote.dto.ReviewDto
import com.healthradar.app.domain.model.Review

/**
 * Convert ReviewDto to Review domain model
 */
fun ReviewDto.toDomain(): Review {
    return Review(
        id = id,
        appointmentId = appointmentId,
        providerId = providerId,
        userId = userId,
        rating = rating,
        comment = comment,
        userName = userName,
        createdAt = createdAt
    )
}