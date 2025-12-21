package com.healthradar.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthradar.app.domain.model.ChatMessage
import com.healthradar.app.util.DateFormatter

/**
 * Chat bubble component for displaying messages
 * Requirements: 8.1
 */
@Composable
fun ChatBubble(
    message: ChatMessage,
    isPatient: Boolean,
    modifier: Modifier = Modifier
) {
    val isFromPatient = message.senderRole == "patient"
    val alignment = if (isFromPatient) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (isFromPatient) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isFromPatient) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        contentAlignment = alignment
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .wrapContentWidth(),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isFromPatient) 16.dp else 4.dp,
                bottomEnd = if (isFromPatient) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(
                containerColor = bubbleColor
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Sender role indicator (only show for provider messages)
                if (!isFromPatient) {
                    Text(
                        text = "Provider",
                        style = MaterialTheme.typography.labelSmall,
                        color = textColor.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                
                // Message text
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                    lineHeight = 20.sp
                )
                
                // Timestamp
                Text(
                    text = formatMessageTime(message.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = textColor.copy(alpha = 0.7f),
                    textAlign = if (isFromPatient) TextAlign.End else TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

/**
 * Format message timestamp for display
 */
private fun formatMessageTime(createdAt: String): String {
    return try {
        DateFormatter.formatChatTime(createdAt)
    } catch (e: Exception) {
        // Fallback to showing the raw timestamp if parsing fails
        createdAt
    }
}