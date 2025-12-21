package com.healthradar.app.data.repository

import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.SendMessageRequest
import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.domain.repository.ChatRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ChatRepository
 */
@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService
) : ChatRepository {

    override suspend fun getChatMessages(appointmentId: String): Result<List<ChatMessage>> {
        return try {
            val response = apiService.getChatMessages(appointmentId)
            
            if (response.isSuccessful && response.body() != null) {
                val messages = response.body()!!.map { dto ->
                    ChatMessage(
                        id = dto.id,
                        appointmentId = dto.appointmentId,
                        senderId = dto.senderId,
                        senderRole = dto.senderRole,
                        message = dto.message,
                        createdAt = dto.createdAt
                    )
                }
                Result.success(messages)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch messages"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendMessage(
        appointmentId: String,
        message: String
    ): Result<ChatMessage> {
        return try {
            val response = apiService.sendMessage(
                SendMessageRequest(
                    appointmentId = appointmentId,
                    message = message
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                val chatMessage = ChatMessage(
                    id = dto.id,
                    appointmentId = dto.appointmentId,
                    senderId = dto.senderId,
                    senderRole = dto.senderRole,
                    message = dto.message,
                    createdAt = dto.createdAt
                )
                Result.success(chatMessage)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to send message"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getAppointmentMessages(appointmentId: String): Result<List<ChatMessage>> {
        return getChatMessages(appointmentId)
    }

    override suspend fun markMessagesAsRead(appointmentId: String): Result<Unit> {
        return try {
            // For now, just return success as this would typically update read status
            // In a real implementation, this would call an API endpoint
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
