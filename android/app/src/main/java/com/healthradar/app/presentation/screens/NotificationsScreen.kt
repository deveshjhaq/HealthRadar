package com.healthradar.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.healthradar.app.R
import com.healthradar.app.domain.model.Notification
import com.healthradar.app.presentation.theme.HealthRadarTheme
import com.healthradar.app.presentation.viewmodel.NotificationsViewModel
import com.healthradar.app.util.DateFormatter

/**
 * Notifications screen that displays list of notifications with unread count badge
 * Validates Requirements 11.1-11.7: Display notifications, mark as read, handle navigation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    onNavigateToAppointments: () -> Unit,
    onNavigateToAppointmentDetail: (String) -> Unit,
    onNavigateToChat: (String) -> Unit,
    onNavigateToPaymentHistory: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = hiltViewModel()
) {
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    
    var showFilterBottomSheet by remember { mutableStateOf(false) }
    
    // Handle navigation events
    LaunchedEffect(notificationsState) {
        when {
            notificationsState.shouldNavigateToAppointments -> {
                onNavigateToAppointments()
                viewModel.onNavigationHandled()
            }
            notificationsState.shouldNavigateToAppointmentDetail -> {
                notificationsState.navigationAppointmentId?.let { appointmentId ->
                    onNavigateToAppointmentDetail(appointmentId)
                    viewModel.onNavigationHandled()
                }
            }
            notificationsState.shouldNavigateToChat -> {
                notificationsState.navigationAppointmentId?.let { appointmentId ->
                    onNavigateToChat(appointmentId)
                    viewModel.onNavigationHandled()
                }
            }
            notificationsState.shouldNavigateToPaymentHistory -> {
                onNavigateToPaymentHistory()
                viewModel.onNavigationHandled()
            }
        }
    }
    
    // Show error snackbar
    notificationsState.error?.let { error ->
        LaunchedEffect(error) {
            // Error will be shown in the UI, clear it after showing
            viewModel.clearError()
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar with unread count badge
        TopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.notifications),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Unread count badge
                    if (notificationsState.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Badge(
                            modifier = Modifier.size(24.dp),
                            containerColor = MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = if (notificationsState.unreadCount > 99) "99+" else notificationsState.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onError
                            )
                        }
                    }
                }
            },
            actions = {
                // Filter button
                IconButton(
                    onClick = { showFilterBottomSheet = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = stringResource(R.string.filter_notifications)
                    )
                }
                
                // Mark all as read button
                if (notificationsState.unreadCount > 0) {
                    IconButton(
                        onClick = { viewModel.markAllAsRead() },
                        enabled = !notificationsState.isMarkingAllRead
                    ) {
                        if (notificationsState.isMarkingAllRead) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = stringResource(R.string.mark_all_as_read)
                            )
                        }
                    }
                }
                
                // Refresh button
                IconButton(
                    onClick = { viewModel.refreshNotifications() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh)
                    )
                }
            }
        )
        
        // Content
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                notificationsState.isLoading -> {
                    // Loading state
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.loading_notifications),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                
                notificationsState.isEmpty -> {
                    // Empty state
                    EmptyNotificationsView(
                        onRefresh = { viewModel.refreshNotifications() }
                    )
                }
                
                else -> {
                    // Notifications list
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = notificationsState.filteredNotifications,
                            key = { it.id }
                        ) { notification ->
                            NotificationCard(
                                notification = notification,
                                onClick = { viewModel.onNotificationClicked(notification) },
                                onMarkAsRead = { viewModel.markAsRead(notification.id) },
                                onDelete = { viewModel.deleteNotification(notification.id) }
                            )
                        }
                    }
                }
            }
            
            // Error display
            notificationsState.error?.let { error ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .align(Alignment.BottomCenter),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { viewModel.clearError() }
                        ) {
                            Text(
                                text = stringResource(R.string.dismiss),
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }
    }
    
    // Filter bottom sheet
    if (showFilterBottomSheet) {
        NotificationFilterBottomSheet(
            filterState = filterState,
            onDismiss = { showFilterBottomSheet = false },
            onApplyFilter = { showOnlyUnread, typeFilter ->
                viewModel.setReadStatusFilter(showOnlyUnread)
                viewModel.setTypeFilter(typeFilter)
                showFilterBottomSheet = false
            },
            onClearFilters = {
                viewModel.clearFilters()
                showFilterBottomSheet = false
            }
        )
    }
}

/**
 * Individual notification card component
 */
@Composable
private fun NotificationCard(
    notification: Notification,
    onClick: () -> Unit,
    onMarkAsRead: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (notification.isRead) 2.dp else 4.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) 
                MaterialTheme.colorScheme.surface 
            else 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Notification icon based on type
            Icon(
                imageVector = getNotificationIcon(notification.type),
                contentDescription = null,
                tint = getNotificationIconColor(notification.type),
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // Content
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Title and unread indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = notification.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    if (!notification.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Message
                Text(
                    text = notification.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Timestamp and actions
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = DateFormatter.formatRelativeTime(notification.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Spacer(modifier = Modifier.weight(1f))
                    
                    // Mark as read button (only show if unread)
                    if (!notification.isRead) {
                        TextButton(
                            onClick = onMarkAsRead,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.mark_as_read),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
            
            // Delete button
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_notification),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Empty state view when no notifications
 */
@Composable
private fun EmptyNotificationsView(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Notifications,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.no_notifications),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.no_notifications_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRefresh
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.refresh))
        }
    }
}

/**
 * Filter bottom sheet for notifications
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationFilterBottomSheet(
    filterState: com.healthradar.app.presentation.viewmodel.NotificationFilterState,
    onDismiss: () -> Unit,
    onApplyFilter: (Boolean, String?) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showOnlyUnread by remember { mutableStateOf(filterState.showOnlyUnread) }
    var selectedType by remember { mutableStateOf(filterState.typeFilter) }
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.filter_notifications),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Read status filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = showOnlyUnread,
                    onCheckedChange = { showOnlyUnread = it }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.show_only_unread),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Type filter
            Text(
                text = stringResource(R.string.notification_type),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            val notificationTypes = listOf(
                null to stringResource(R.string.all_types),
                "appointment_confirmed" to stringResource(R.string.appointment_confirmed),
                "appointment_reminder" to stringResource(R.string.appointment_reminder),
                "chat_message" to stringResource(R.string.chat_message),
                "payment_success" to stringResource(R.string.payment_success)
            )
            
            notificationTypes.forEach { (type, label) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedType = type },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selectedType == type,
                        onClick = { selectedType = type }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onClearFilters,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.clear_filters))
                }
                
                Button(
                    onClick = { onApplyFilter(showOnlyUnread, selectedType) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(text = stringResource(R.string.apply_filter))
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Get notification icon based on type
 */
private fun getNotificationIcon(type: String): ImageVector {
    return when (type) {
        "appointment_confirmed" -> Icons.Default.CheckCircle
        "appointment_reminder" -> Icons.Default.Schedule
        "chat_message" -> Icons.Default.Message
        "payment_success" -> Icons.Default.Payment
        else -> Icons.Default.Notifications
    }
}

/**
 * Get notification icon color based on type
 */
@Composable
private fun getNotificationIconColor(type: String): Color {
    return when (type) {
        "appointment_confirmed" -> Color(0xFF4CAF50) // Green
        "appointment_reminder" -> Color(0xFFFF9800) // Orange
        "chat_message" -> Color(0xFF2196F3) // Blue
        "payment_success" -> Color(0xFF4CAF50) // Green
        else -> MaterialTheme.colorScheme.primary
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationsScreenPreview() {
    HealthRadarTheme {
        // Preview with mock data would go here
    }
}