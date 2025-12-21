package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.ChatMessage

/**
 * Repository interface for chat operations
 */
interface ChatRepository {
    /**
     * Get chat messages for appointment
     * @param appointmentId Appointment ID
     * @return Result containing list of messages or error
     */
    suspend fun getChatMessages(appointmentId: String): Result<List<ChatMessage>>
    
    /**
     * Send message in appointment chat
     * @param appointmentId Appointment ID
     * @param message Message text
     * @return Result containing sent message or error
     */
    suspend fun sendMessage(
        appointmentId: String,
        message: String
    ): Result<ChatMessage>
    
    /**
     * Get appointment messages (alias for getChatMessages)
     * @param appointmentId Appointment ID
     * @return Result containing list of messages or error
     */
    suspend fun getAppointmentMessages(appointmentId: String): Result<List<ChatMessage>>
    
    /**
     * Mark messages as read
     * @param appointmentId Appointment ID
     * @return Result indicating success or error
     */
    suspend fun markMessagesAsRead(appointmentId: String): Result<Unit>
}
