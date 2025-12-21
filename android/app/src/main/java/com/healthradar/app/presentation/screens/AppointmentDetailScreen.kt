package com.healthradar.app.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.healthradar.app.R
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.model.Service
import com.healthradar.app.presentation.theme.HealthRadarTheme
import com.healthradar.app.presentation.viewmodel.AppointmentViewModel
import com.healthradar.app.util.DateFormatter

/**
 * Appointment detail screen that shows comprehensive appointment information
 * Validates Requirements 6.1-6.7: Display provider info, status, video call button, review button, cancellation
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentDetailScreen(
    appointmentId: String,
    onNavigateBack: () -> Unit,
    onNavigateToVideoCall: (String) -> Unit,
    onNavigateToReview: (String) -> Unit,
    onNavigateToChat: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppointmentViewModel = hiltViewModel()
) {
    val detailState by viewModel.appointmentDetailState.collectAsStateWithLifecycle()
    
    var showCancelDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(appointmentId) {
        viewModel.loadAppointmentDetails(appointmentId)
    }
    
    // Handle navigation effects
    LaunchedEffect(detailState.shouldNavigateToVideoCall) {
        if (detailState.shouldNavigateToVideoCall) {
            onNavigateToVideoCall(appointmentId)
            viewModel.onNavigatedToVideoCall()
        }
    }
    
    LaunchedEffect(detailState.shouldNavigateToReview) {
        if (detailState.shouldNavigateToReview) {
            onNavigateToReview(appointmentId)
            viewModel.onNavigatedToReview()
        }
    }
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Top App Bar
        TopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.appointment_details),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.navigate_back)
                    )
                }
            }
        )
        
        // Content
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            when {
                detailState.isLoading -> {
                    LoadingContent()
                }
                
                detailState.error != null -> {
                    val error = detailState.error!!
                    ErrorContent(
                        error = error,
                        onRetry = { viewModel.loadAppointmentDetails(appointmentId) }
                    )
                }
                
                detailState.appointment != null -> {
                    val appointment = detailState.appointment!!
                    AppointmentDetailContent(
                        appointment = appointment,
                        canJoinVideoCall = detailState.canJoinVideoCall,
                        canWriteReview = detailState.canWriteReview,
                        canCancel = detailState.canCancel,
                        isCancelling = detailState.isCancelling,
                        onJoinVideoCall = { viewModel.joinVideoCall(appointmentId) },
                        onWriteReview = { viewModel.navigateToReview(appointmentId) },
                        onCancelAppointment = { showCancelDialog = true },
                        onNavigateToChat = { onNavigateToChat(appointmentId) }
                    )
                }
            }
        }
    }
    
    // Cancel Confirmation Dialog
    if (showCancelDialog) {
        CancelAppointmentDialog(
            onConfirm = {
                viewModel.cancelAppointment(appointmentId)
                showCancelDialog = false
            },
            onDismiss = { showCancelDialog = false }
        )
    }
}

@Composable
private fun LoadingContent(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading_appointment_details),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ErrorContent(
    error: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(64.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = stringResource(R.string.error_loading_appointment),
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = error,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(onClick = onRetry) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@Composable
private fun AppointmentDetailContent(
    appointment: Appointment,
    canJoinVideoCall: Boolean,
    canWriteReview: Boolean,
    canCancel: Boolean,
    isCancelling: Boolean,
    onJoinVideoCall: () -> Unit,
    onWriteReview: () -> Unit,
    onCancelAppointment: () -> Unit,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Status and Type Card
        StatusCard(
            status = appointment.status,
            consultationType = appointment.consultationType
        )
        
        // Provider Information Card
        ProviderInfoCard(
            provider = appointment.provider
        )
        
        // Appointment Details Card
        AppointmentDetailsCard(
            appointment = appointment
        )
        
        // Service Information Card
        appointment.service?.let { service ->
            ServiceInfoCard(service = service)
        }
        
        // Notes Card (if available)
        appointment.notes?.let { notes ->
            NotesCard(notes = notes)
        }
        
        // Action Buttons
        ActionButtonsSection(
            canJoinVideoCall = canJoinVideoCall,
            canWriteReview = canWriteReview,
            canCancel = canCancel,
            isCancelling = isCancelling,
            onJoinVideoCall = onJoinVideoCall,
            onWriteReview = onWriteReview,
            onCancelAppointment = onCancelAppointment,
            onNavigateToChat = onNavigateToChat
        )
    }
}

@Composable
private fun StatusCard(
    status: String,
    consultationType: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status
            Column {
                Text(
                    text = stringResource(R.string.status),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                StatusBadge(status = status)
            }
            
            // Consultation Type
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = stringResource(R.string.consultation_type),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                ConsultationTypeBadge(consultationType = consultationType)
            }
        }
    }
}

@Composable
private fun ProviderInfoCard(
    provider: Provider?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.provider_information),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            if (provider != null) {
                InfoRow(
                    icon = Icons.Default.Person,
                    label = stringResource(R.string.provider_name),
                    value = provider.name
                )
                
                provider.specialty?.let { specialty ->
                    InfoRow(
                        icon = Icons.Default.MedicalServices,
                        label = stringResource(R.string.specialty),
                        value = specialty
                    )
                }
                
                provider.experienceYears?.let { years ->
                    InfoRow(
                        icon = Icons.Default.Work,
                        label = stringResource(R.string.experience),
                        value = stringResource(R.string.years_experience, years)
                    )
                }
                
                InfoRow(
                    icon = Icons.Default.LocationOn,
                    label = stringResource(R.string.location),
                    value = provider.address
                )
                
                InfoRow(
                    icon = Icons.Default.Star,
                    label = stringResource(R.string.rating),
                    value = stringResource(R.string.rating_format, provider.rating)
                )
            } else {
                Text(
                    text = stringResource(R.string.provider_info_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AppointmentDetailsCard(
    appointment: Appointment,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.appointment_details),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            InfoRow(
                icon = Icons.Default.DateRange,
                label = stringResource(R.string.date),
                value = DateFormatter.formatAppointmentDate(appointment.appointmentDate)
            )
            
            InfoRow(
                icon = Icons.Default.AccessTime,
                label = stringResource(R.string.time),
                value = DateFormatter.formatAppointmentTime(appointment.appointmentTime)
            )
            
            InfoRow(
                icon = Icons.Default.CalendarToday,
                label = stringResource(R.string.booked_on),
                value = DateFormatter.formatDateTime(appointment.createdAt)
            )
        }
    }
}

@Composable
private fun ServiceInfoCard(
    service: Service,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.service_information),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            InfoRow(
                icon = Icons.Default.MedicalServices,
                label = stringResource(R.string.service_name),
                value = service.name
            )
            
            service.description?.let { description ->
                InfoRow(
                    icon = Icons.Default.Description,
                    label = stringResource(R.string.description),
                    value = description
                )
            }
            
            InfoRow(
                icon = Icons.Default.AttachMoney,
                label = stringResource(R.string.price),
                value = stringResource(R.string.price_format, service.price ?: 0.0)
            )
            
            InfoRow(
                icon = Icons.Default.Schedule,
                label = stringResource(R.string.duration),
                value = stringResource(R.string.duration_minutes, service.duration)
            )
        }
    }
}

@Composable
private fun NotesCard(
    notes: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.notes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = notes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ActionButtonsSection(
    canJoinVideoCall: Boolean,
    canWriteReview: Boolean,
    canCancel: Boolean,
    isCancelling: Boolean,
    onJoinVideoCall: () -> Unit,
    onWriteReview: () -> Unit,
    onCancelAppointment: () -> Unit,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.actions),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            // Join Video Call Button (Requirements 6.4)
            if (canJoinVideoCall) {
                Button(
                    onClick = onJoinVideoCall,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.VideoCall,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.join_video_call))
                }
            }
            
            // Chat Button
            OutlinedButton(
                onClick = onNavigateToChat,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Chat,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.open_chat))
            }
            
            // Write Review Button (Requirements 6.5)
            if (canWriteReview) {
                OutlinedButton(
                    onClick = onWriteReview,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.RateReview,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.write_review))
                }
            }
            
            // Cancel Appointment Button (Requirements 6.6)
            if (canCancel) {
                OutlinedButton(
                    onClick = onCancelAppointment,
                    enabled = !isCancelling,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    if (isCancelling) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isCancelling) {
                            stringResource(R.string.cancelling)
                        } else {
                            stringResource(R.string.cancel_appointment)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StatusBadge(
    status: String,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, text) = when (status.lowercase()) {
        "pending" -> Triple(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            "Pending"
        )
        "confirmed" -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            "Confirmed"
        )
        "completed" -> Triple(
            Color(0xFF4CAF50).copy(alpha = 0.2f),
            Color(0xFF2E7D32),
            "Completed"
        )
        "cancelled" -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            "Cancelled"
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            status.replaceFirstChar { it.uppercase() }
        )
    }
    
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ConsultationTypeBadge(
    consultationType: String,
    modifier: Modifier = Modifier
) {
    val (icon, text, color) = when (consultationType.lowercase()) {
        "video" -> Triple(
            Icons.Default.VideoCall,
            "Video Call",
            MaterialTheme.colorScheme.primary
        )
        "in-person" -> Triple(
            Icons.Default.LocationOn,
            "In-Person",
            MaterialTheme.colorScheme.secondary
        )
        else -> Triple(
            Icons.Default.Help,
            consultationType.replaceFirstChar { it.uppercase() },
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun CancelAppointmentDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(R.string.cancel_appointment_title))
        },
        text = {
            Text(stringResource(R.string.cancel_appointment_message))
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(stringResource(R.string.cancel))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.keep_appointment))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun AppointmentDetailScreenPreview() {
    HealthRadarTheme {
        // Preview would require mocking the ViewModel
        // For now, showing a loading state
        LoadingContent()
    }
}