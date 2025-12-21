package com.healthradar.app.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.healthradar.app.R
import com.healthradar.app.domain.model.Review
import com.healthradar.app.util.DateFormatter
import java.text.SimpleDateFormat
import java.util.*

/**
 * ReviewCard composable for displaying individual reviews
 * Requirements: 3.4 - Display rating stars, comment, date, and reviewer name
 */
@Composable
fun ReviewCard(
    review: Review,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with reviewer name and date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reviewer name with avatar placeholder
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .then(
                                Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.userName.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    Text(
                        text = review.userName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                
                // Review date
                Text(
                    text = formatReviewDate(review.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            // Rating stars
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(5) { index ->
                    val starIndex = index + 1
                    val isSelected = starIndex <= review.rating
                    
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = if (isSelected) {
                            stringResource(R.string.filled_star)
                        } else {
                            stringResource(R.string.empty_star)
                        },
                        modifier = Modifier.size(16.dp),
                        tint = if (isSelected) {
                            Color(0xFFFFB000) // Golden color for filled stars
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        }
                    )
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = "${review.rating}/5",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }
            
            // Review comment (if available)
            if (!review.comment.isNullOrBlank()) {
                Text(
                    text = review.comment,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 4
                )
            }
        }
    }
}

/**
 * Compact version of ReviewCard for use in lists where space is limited
 */
@Composable
fun CompactReviewCard(
    review: Review,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .then(
                        Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = review.userName.firstOrNull()?.uppercase() ?: "?",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            
            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Name and rating
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = review.userName,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1
                    )
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(1.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = stringResource(R.string.rating),
                            modifier = Modifier.size(12.dp),
                            tint = Color(0xFFFFB000)
                        )
                        Text(
                            text = review.rating.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                
                // Comment (if available)
                if (!review.comment.isNullOrBlank()) {
                    Text(
                        text = review.comment,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2
                    )
                }
                
                // Date
                Text(
                    text = formatReviewDate(review.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

/**
 * Format review date for display
 * Shows relative time for recent reviews, absolute date for older ones
 */
private fun formatReviewDate(createdAt: String): String {
    return try {
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = inputFormat.parse(createdAt)
        
        if (date != null) {
            val now = Date()
            val diffInMillis = now.time - date.time
            val diffInDays = diffInMillis / (24 * 60 * 60 * 1000)
            
            when {
                diffInDays < 1 -> {
                    val diffInHours = diffInMillis / (60 * 60 * 1000)
                    when {
                        diffInHours < 1 -> {
                            val diffInMinutes = diffInMillis / (60 * 1000)
                            if (diffInMinutes < 1) "Just now" else "${diffInMinutes}m ago"
                        }
                        else -> "${diffInHours}h ago"
                    }
                }
                diffInDays < 7 -> "${diffInDays}d ago"
                else -> {
                    val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    outputFormat.format(date)
                }
            }
        } else {
            createdAt
        }
    } catch (e: Exception) {
        createdAt
    }
}

/**
 * Preview composable for ReviewCard
 */
@Composable
fun ReviewCardPreview() {
    val sampleReview = Review(
        id = "1",
        userId = "user1",
        providerId = "provider1",
        appointmentId = "appointment1",
        rating = 4,
        comment = "Great service! The doctor was very professional and took time to explain everything clearly. Highly recommended.",
        userName = "John Doe",
        createdAt = "2024-01-15T10:30:00"
    )
    
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Regular Review Card",
            style = MaterialTheme.typography.titleMedium
        )
        ReviewCard(review = sampleReview)
        
        Text(
            text = "Compact Review Card",
            style = MaterialTheme.typography.titleMedium
        )
        CompactReviewCard(review = sampleReview)
    }
}