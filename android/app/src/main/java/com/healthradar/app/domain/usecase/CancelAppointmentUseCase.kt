package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.repository.AppointmentRepository
import javax.inject.Inject

/**
 * Use case for cancelling appointments
 * Requirements: 6.1-6.7
 */
class CancelAppointmentUseCase @Inject constructor(
    private val appointmentRepository: AppointmentRepository
) {
    /**
     * Execute appointment cancellation with validation
     * @param appointmentId Appointment ID
     * @return Result indicating success or error
     */
    suspend operator fun invoke(appointmentId: String): Result<Unit> {
        // Validate appointment ID
        if (appointmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Appointment ID cannot be empty"))
        }
        
        // Cancel appointment
        return appointmentRepository.cancelAppointment(appointmentId)
    }
}
