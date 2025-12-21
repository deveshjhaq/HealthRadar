package com.healthradar.app.domain.model

/**
 * Domain model for Chat Message
 */
data class ChatMessage(
    val id: String,
    val appointmentId: String,
    val senderId: String,
    val senderRole: String,
    val message: String,
    val createdAt: String
)
