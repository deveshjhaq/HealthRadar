package com.healthradar.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.model.Service
import com.healthradar.app.presentation.theme.HealthRadarTheme
import com.healthradar.app.util.DateFormatter
import java.text.SimpleDateFormat
import java.util.*

/**
 * Reusable appointment card component that displays appointment information
 * Validates Requirements 6.2: Display appointment date, time, provider name, service, status, and consultation type
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentCard(
    appointment: Appointment,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick(appointment.id) }
            .padding(horizontal = 16.dp, vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with status and consultation type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status badge
                AppointmentStatusBadge(
                    status = appointment.status,
                    modifier = Modifier.weight(1f, fill = false)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Consultation type icon
                ConsultationTypeIcon(
                    consultationType = appointment.consultationType
                )
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Provider information
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Provider",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = appointment.provider?.name ?: "Unknown Provider",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Service information
            appointment.service?.let { service ->
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = "Service",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            // Date and time information
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Date",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = DateFormatter.formatAppointmentDate(appointment.appointmentDate),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                // Time
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Time",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = DateFormatter.formatAppointmentTime(appointment.appointmentTime),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AppointmentStatusBadge(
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
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ConsultationTypeIcon(
    consultationType: String,
    modifier: Modifier = Modifier
) {
    val (icon, tint, contentDescription) = when (consultationType.lowercase()) {
        "video" -> Triple(
            Icons.Default.VideoCall,
            MaterialTheme.colorScheme.primary,
            "Video Consultation"
        )
        "in-person" -> Triple(
            Icons.Default.LocationOn,
            MaterialTheme.colorScheme.secondary,
            "In-Person Consultation"
        )
        else -> Triple(
            Icons.Default.Help,
            MaterialTheme.colorScheme.onSurfaceVariant,
            "Unknown Consultation Type"
        )
    }
    
    Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier.size(20.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun AppointmentCardPreview() {
    HealthRadarTheme {
        val sampleAppointment = Appointment(
            id = "1",
            userId = "user1",
            providerId = "provider1",
            serviceId = "service1",
            branchId = null,
            appointmentDate = "2024-01-15",
            appointmentTime = "10:30",
            consultationType = "video",
            status = "confirmed",
            notes = "Regular checkup",
            provider = Provider(
                id = "provider1",
                userId = "user1",
                serviceType = "doctor",
                name = "Dr. John Smith",
                specialty = "Cardiology",
                experienceYears = 10,
                fees = 500.0,
                location = "New York",
                address = "123 Main St",
                description = "Experienced cardiologist",
                rating = 4.5,
                status = "approved",
                isVerified = true
            ),
            service = Service(
                id = "service1",
                providerId = "provider1",
                name = "Cardiology Consultation",
                description = "Heart health checkup",
                price = 500.0,
                duration = 30,
                isActive = true
            ),
            createdAt = "2024-01-10T10:00:00Z"
        )
        
        AppointmentCard(
            appointment = sampleAppointment,
            onClick = { }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AppointmentCardCancelledPreview() {
    HealthRadarTheme {
        val sampleAppointment = Appointment(
            id = "2",
            userId = "user1",
            providerId = "provider1",
            serviceId = "service1",
            branchId = null,
            appointmentDate = "2024-01-20",
            appointmentTime = "14:00",
            consultationType = "in-person",
            status = "cancelled",
            notes = null,
            provider = Provider(
                id = "provider1",
                userId = "user1",
                serviceType = "dentist",
                name = "Dr. Sarah Johnson",
                specialty = "General Dentistry",
                experienceYears = 8,
                fees = 300.0,
                location = "Los Angeles",
                address = "456 Oak Ave",
                description = "General dentist",
                rating = 4.2,
                status = "approved",
                isVerified = true
            ),
            service = Service(
                id = "service1",
                providerId = "provider1",
                name = "Dental Cleaning",
                description = "Regular dental cleaning",
                price = 300.0,
                duration = 45,
                isActive = true
            ),
            createdAt = "2024-01-15T09:00:00Z"
        )
        
        AppointmentCard(
            appointment = sampleAppointment,
            onClick = { }
        )
    }
}