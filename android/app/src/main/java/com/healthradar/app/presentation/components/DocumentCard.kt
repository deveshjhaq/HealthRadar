package com.healthradar.app.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.healthradar.app.R
import com.healthradar.app.domain.model.MedicalDocument
import com.healthradar.app.util.DateFormatter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Document Card composable for displaying medical document information
 * Requirements: 9.1 - Display document type, name, date
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentCard(
    document: MedicalDocument,
    onCardClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showOptionsMenu by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header row with document type icon and options menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Document type icon
                    Icon(
                        imageVector = getDocumentTypeIcon(document.docType),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = getDocumentTypeColor(document.docType)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Document type badge
                    Surface(
                        color = getDocumentTypeColor(document.docType).copy(alpha = 0.1f),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = getDocumentTypeLabel(document.docType),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = getDocumentTypeColor(document.docType)
                        )
                    }
                }
                
                // Options menu
                Box {
                    IconButton(onClick = { showOptionsMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More options"
                        )
                    }
                    
                    DropdownMenu(
                        expanded = showOptionsMenu,
                        onDismissRequest = { showOptionsMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.share)) },
                            onClick = {
                                showOptionsMenu = false
                                onShareClick()
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Share, contentDescription = null)
                            }
                        )
                        
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.delete)) },
                            onClick = {
                                showOptionsMenu = false
                                onDeleteClick()
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Document name
            Text(
                text = document.fileName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Document details row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Upload date
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = formatUploadDate(document.uploadedAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // File size
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Storage,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = formatFileSize(document.fileSize),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(
                    onClick = onCardClick,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.view))
                }
            }
        }
    }
}

/**
 * Get icon for document type
 */
@Composable
private fun getDocumentTypeIcon(docType: String): ImageVector {
    return when (docType.lowercase()) {
        "prescription", "prescriptions" -> Icons.Default.LocalPharmacy
        "report", "reports", "lab_report", "test_report" -> Icons.Default.Assessment
        else -> Icons.Default.Description
    }
}

/**
 * Get color for document type
 */
@Composable
private fun getDocumentTypeColor(docType: String): androidx.compose.ui.graphics.Color {
    return when (docType.lowercase()) {
        "prescription", "prescriptions" -> MaterialTheme.colorScheme.primary
        "report", "reports", "lab_report", "test_report" -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.tertiary
    }
}

/**
 * Get label for document type
 */
@Composable
private fun getDocumentTypeLabel(docType: String): String {
    return when (docType.lowercase()) {
        "prescription", "prescriptions" -> stringResource(R.string.prescription)
        "report", "reports", "lab_report", "test_report" -> stringResource(R.string.report)
        else -> stringResource(R.string.document)
    }
}

/**
 * Format upload date for display
 */
private fun formatUploadDate(uploadedAt: String): String {
    return try {
        // Assuming uploadedAt is in ISO format
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val date = inputFormat.parse(uploadedAt)
        date?.let { outputFormat.format(it) } ?: uploadedAt
    } catch (e: Exception) {
        // Fallback to original string if parsing fails
        uploadedAt
    }
}

/**
 * Format file size for display
 */
private fun formatFileSize(sizeInBytes: Long): String {
    return when {
        sizeInBytes < 1024 -> "${sizeInBytes} B"
        sizeInBytes < 1024 * 1024 -> "${sizeInBytes / 1024} KB"
        sizeInBytes < 1024 * 1024 * 1024 -> "${sizeInBytes / (1024 * 1024)} MB"
        else -> "${sizeInBytes / (1024 * 1024 * 1024)} GB"
    }
}

/**
 * Compact version of DocumentCard for list views
 */
@Composable
fun CompactDocumentCard(
    document: MedicalDocument,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onCardClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Document type icon
            Icon(
                imageVector = getDocumentTypeIcon(document.docType),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = getDocumentTypeColor(document.docType)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Document info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = document.fileName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = "${getDocumentTypeLabel(document.docType)} • ${formatUploadDate(document.uploadedAt)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            // View icon
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "View document",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}