package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.domain.repository.ChatRepository
import javax.inject.Inject

/**
 * Use case for sending chat messages with validation
 * Requirements: 8.1-8.7
 */
class SendMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository
) {
    companion object {
        private const val MAX_MESSAGE_LENGTH = 5000
    }
    
    /**
     * Send message with validation
     * @param appointmentId Appointment ID
     * @param message Message text
     * @return Result containing sent message or error
     */
    suspend operator fun invoke(
        appointmentId: String,
        message: String
    ): Result<ChatMessage> {
        // Validate appointment ID
        if (appointmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Appointment ID cannot be empty"))
        }
        
        // Validate message is not empty or whitespace only
        if (message.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty or contain only whitespace"))
        }
        
        // Validate message length
        if (message.length > MAX_MESSAGE_LENGTH) {
            return Result.failure(IllegalArgumentException("Message cannot exceed $MAX_MESSAGE_LENGTH characters"))
        }
        
        // Send message
        return chatRepository.sendMessage(
            appointmentId = appointmentId,
            message = message.trim()
        )
    }
}
