package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.domain.repository.ChatRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.*
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking

/**
 * Feature: healthradar-android-app, Property 32: Message whitespace validation
 * Validates: Requirements 8.2
 * 
 * Property-based tests for message validation in chat messaging.
 * Tests that messages containing only whitespace are rejected.
 */
class MessageWhitespaceValidationPropertyTest : StringSpec({

    lateinit var chatRepository: ChatRepository
    lateinit var sendMessageUseCase: SendMessageUseCase

    beforeTest {
        chatRepository = mockk()
        sendMessageUseCase = SendMessageUseCase(chatRepository)
    }

    "Property 32: Message whitespace validation - empty messages should be rejected" {
        checkAll(100,
            Arb.uuid().map { it.toString() } // appointmentId
        ) { appointmentId ->
            // Test empty string
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = ""
                )
            }
            
            // Verify message was rejected
            result.isFailure shouldBe true
            result.exceptionOrNull()?.message shouldBe "Message cannot be empty or contain only whitespace"
        }
    }

    "Property 32: Message whitespace validation - whitespace-only messages should be rejected" {
        // Generate various whitespace-only strings
        val whitespaceArb = Arb.bind(
            Arb.int(1..20), // length of whitespace string
            Arb.of(listOf(' ', '\t', '\n', '\r')) // whitespace characters
        ) { length, char ->
            char.toString().repeat(length)
        }
        
        checkAll(100,
            Arb.uuid().map { it.toString() }, // appointmentId
            whitespaceArb // whitespace-only message
        ) { appointmentId, whitespaceMessage ->
            // Execute send message with whitespace-only content
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = whitespaceMessage
                )
            }
            
            // Verify message was rejected
            result.isFailure shouldBe true
            result.exceptionOrNull()?.message shouldBe "Message cannot be empty or contain only whitespace"
        }
    }

    "Property 32: Message whitespace validation - mixed whitespace should be rejected" {
        // Generate strings with mixed whitespace characters
        val mixedWhitespaceArb = Arb.bind(
            Arb.int(1..10),
            Arb.int(1..10),
            Arb.int(1..10),
            Arb.int(1..10)
        ) { spaces, tabs, newlines, returns ->
            " ".repeat(spaces) + "\t".repeat(tabs) + "\n".repeat(newlines) + "\r".repeat(returns)
        }
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            mixedWhitespaceArb
        ) { appointmentId, mixedWhitespace ->
            // Execute send message with mixed whitespace
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = mixedWhitespace
                )
            }
            
            // Verify message was rejected
            result.isFailure shouldBe true
            result.exceptionOrNull()?.message shouldBe "Message cannot be empty or contain only whitespace"
        }
    }

    "Property 32: Message whitespace validation - valid messages with content should be accepted" {
        // Generate valid messages (non-whitespace content)
        val validMessageArb = Arb.string(1..100).filter { it.isNotBlank() }
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            validMessageArb
        ) { appointmentId, validMessage ->
            // Mock successful message sending
            val mockChatMessage = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                appointmentId = appointmentId,
                senderId = "user_123",
                senderRole = "patient",
                message = validMessage.trim(),
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            coEvery {
                chatRepository.sendMessage(
                    appointmentId = appointmentId,
                    message = any()
                )
            } returns Result.success(mockChatMessage)
            
            // Execute send message with valid content
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = validMessage
                )
            }
            
            // Verify message was accepted
            result.isSuccess shouldBe true
        }
    }

    "Property 32: Message whitespace validation - messages with leading/trailing whitespace should be trimmed" {
        // Generate messages with leading/trailing whitespace
        val messageWithWhitespaceArb = Arb.bind(
            Arb.string(1..10).filter { it.isNotBlank() }, // core message
            Arb.int(0..5), // leading spaces
            Arb.int(0..5)  // trailing spaces
        ) { coreMessage, leadingSpaces, trailingSpaces ->
            " ".repeat(leadingSpaces) + coreMessage + " ".repeat(trailingSpaces)
        }
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            messageWithWhitespaceArb
        ) { appointmentId, messageWithWhitespace ->
            val trimmedMessage = messageWithWhitespace.trim()
            
            // Mock successful message sending
            val mockChatMessage = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                appointmentId = appointmentId,
                senderId = "user_123",
                senderRole = "patient",
                message = trimmedMessage,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            coEvery {
                chatRepository.sendMessage(
                    appointmentId = appointmentId,
                    message = trimmedMessage
                )
            } returns Result.success(mockChatMessage)
            
            // Execute send message
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = messageWithWhitespace
                )
            }
            
            // Verify message was accepted and trimmed
            result.isSuccess shouldBe true
            result.getOrNull()?.message shouldBe trimmedMessage
        }
    }

    "Property 32: Message whitespace validation - messages exceeding max length should be rejected" {
        // Generate messages exceeding 5000 characters
        val longMessageArb = Arb.string(5001..6000)
        
        checkAll(100,
            Arb.uuid().map { it.toString() },
            longMessageArb
        ) { appointmentId, longMessage ->
            // Execute send message with too long message
            val result = runBlocking {
                sendMessageUseCase(
                    appointmentId = appointmentId,
                    message = longMessage
                )
            }
            
            // Verify message was rejected
            result.isFailure shouldBe true
            result.exceptionOrNull()?.message shouldBe "Message cannot exceed 5000 characters"
        }
    }
})
