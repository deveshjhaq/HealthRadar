package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.domain.usecase.SendMessageUseCase
import com.healthradar.app.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val chatRepository: ChatRepository
) : ViewModel() {

    private val _chatState = MutableStateFlow(ChatState())
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    private val _messageInputState = MutableStateFlow(MessageInputState())
    val messageInputState: StateFlow<MessageInputState> = _messageInputState.asStateFlow()

    fun loadChatMessages(appointmentId: String) {
        viewModelScope.launch {
            _chatState.value = _chatState.value.copy(
                isLoading = true,
                error = null,
                appointmentId = appointmentId
            )

            try {
                val result = chatRepository.getAppointmentMessages(appointmentId)
                result.fold(
                    onSuccess = { messages ->
                        _chatState.value = _chatState.value.copy(
                            isLoading = false,
                            messages = messages.sortedBy { it.createdAt },
                            isEmpty = messages.isEmpty()
                        )
                    },
                    onFailure = { error ->
                        _chatState.value = _chatState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load messages"
                        )
                    }
                )
            } catch (e: Exception) {
                _chatState.value = _chatState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load messages"
                )
            }
        }
    }

    fun sendMessage(message: String) {
        val appointmentId = _chatState.value.appointmentId
        if (appointmentId == null) {
            _messageInputState.value = _messageInputState.value.copy(
                error = "No appointment selected"
            )
            return
        }

        viewModelScope.launch {
            _messageInputState.value = _messageInputState.value.copy(
                isSending = true,
                error = null
            )

            // Validate message
            val validationError = validateMessage(message)
            if (validationError != null) {
                _messageInputState.value = _messageInputState.value.copy(
                    isSending = false,
                    error = validationError
                )
                return@launch
            }

            try {
                val result = sendMessageUseCase(appointmentId, message)
                result.fold(
                    onSuccess = { sentMessage ->
                        _messageInputState.value = _messageInputState.value.copy(
                            isSending = false,
                            currentMessage = "",
                            shouldClearInput = true
                        )
                        
                        // Add the sent message to the local list immediately for better UX
                        val currentMessages = _chatState.value.messages.toMutableList()
                        currentMessages.add(sentMessage)
                        _chatState.value = _chatState.value.copy(
                            messages = currentMessages,
                            isEmpty = false
                        )
                    },
                    onFailure = { exception ->
                        _messageInputState.value = _messageInputState.value.copy(
                            isSending = false,
                            error = exception.message ?: "Failed to send message"
                        )
                    }
                )
            } catch (e: Exception) {
                _messageInputState.value = _messageInputState.value.copy(
                    isSending = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun updateMessageInput(message: String) {
        _messageInputState.value = _messageInputState.value.copy(
            currentMessage = message,
            error = null
        )
    }

    fun onInputCleared() {
        _messageInputState.value = _messageInputState.value.copy(shouldClearInput = false)
    }

    private fun validateMessage(message: String): String? {
        return when {
            message.isBlank() -> "Message cannot be empty"
            message.trim().isEmpty() -> "Message cannot contain only whitespace"
            message.length > 5000 -> "Message is too long (maximum 5000 characters)"
            else -> null
        }
    }

    fun markMessagesAsRead(appointmentId: String) {
        viewModelScope.launch {
            try {
                chatRepository.markMessagesAsRead(appointmentId)
            } catch (e: Exception) {
                // Silently handle error for marking as read
            }
        }
    }

    fun refreshMessages() {
        val appointmentId = _chatState.value.appointmentId
        if (appointmentId != null) {
            loadChatMessages(appointmentId)
        }
    }

    fun clearError() {
        _chatState.value = _chatState.value.copy(error = null)
        _messageInputState.value = _messageInputState.value.copy(error = null)
    }

    fun clearChat() {
        _chatState.value = ChatState()
        _messageInputState.value = MessageInputState()
    }
}

// State data classes
data class ChatState(
    val isLoading: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val appointmentId: String? = null,
    val error: String? = null,
    val isEmpty: Boolean = false
)

data class MessageInputState(
    val currentMessage: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
    val shouldClearInput: Boolean = false
)