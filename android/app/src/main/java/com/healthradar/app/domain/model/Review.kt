package com.healthradar.app.domain.model

/**
 * Domain model for Review
 */
data class Review(
    val id: String,
    val userId: String,
    val providerId: String,
    val appointmentId: String,
    val rating: Int,
    val comment: String?,
    val userName: String,
    val createdAt: String
)