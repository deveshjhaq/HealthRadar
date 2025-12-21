package com.healthradar.app.domain.model

/**
 * Domain model for Notification
 */
data class Notification(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String,
    val appointmentId: String? = null
)
