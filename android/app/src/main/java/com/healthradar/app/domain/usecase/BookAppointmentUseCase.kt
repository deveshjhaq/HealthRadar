package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.repository.AppointmentRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import javax.inject.Inject

/**
 * Use case for booking appointments with validation
 * Requirements: 4.1-4.8, 6.1-6.7
 */
class BookAppointmentUseCase @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) {
    /**
     * Execute appointment booking with validation
     * @param providerId Provider ID
     * @param serviceId Service ID (optional)
     * @param branchId Branch ID (optional)
     * @param appointmentDate Appointment date (YYYY-MM-DD format)
     * @param appointmentTime Appointment time (HH:mm format)
     * @param consultationType Consultation type (in-person or video)
     * @param notes Optional notes
     * @return Result containing created appointment or error
     */
    suspend operator fun invoke(
        providerId: String,
        serviceId: String?,
        branchId: String?,
        appointmentDate: String,
        appointmentTime: String,
        consultationType: String,
        notes: String?
    ): Result<Appointment> {
        // Validate provider ID
        if (providerId.isBlank()) {
            return Result.failure(IllegalArgumentException("Provider ID cannot be empty"))
        }
        
        // Validate consultation type (must be "in-person" or "video")
        if (consultationType !in listOf("in-person", "video")) {
            return Result.failure(IllegalArgumentException("Consultation type must be either 'in-person' or 'video'"))
        }
        
        // Validate date format and that it's not in the past
        try {
            val date = LocalDate.parse(appointmentDate, DateTimeFormatter.ISO_LOCAL_DATE)
            if (date.isBefore(LocalDate.now())) {
                return Result.failure(IllegalArgumentException("Appointment date cannot be in the past"))
            }
        } catch (e: DateTimeParseException) {
            return Result.failure(IllegalArgumentException("Invalid date format. Use YYYY-MM-DD"))
        }
        
        // Validate time format
        try {
            LocalTime.parse(appointmentTime, DateTimeFormatter.ofPattern("HH:mm"))
        } catch (e: DateTimeParseException) {
            return Result.failure(IllegalArgumentException("Invalid time format. Use HH:mm"))
        }
        
        // Validate notes length if provided
        if (notes != null && notes.length > 5000) {
            return Result.failure(IllegalArgumentException("Notes cannot exceed 5000 characters"))
        }
        
        // Create appointment
        return appointmentRepository.createAppointment(
            providerId = providerId,
            serviceId = serviceId,
            branchId = branchId,
            appointmentDate = appointmentDate,
            appointmentTime = appointmentTime,
            consultationType = consultationType,
            notes = notes?.trim()
        )
    }
}
