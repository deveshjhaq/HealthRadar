package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Appointment
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for appointment operations
 */
interface AppointmentRepository {
    /**
     * Create new appointment
     * @param providerId Provider ID
     * @param serviceId Service ID (optional)
     * @param branchId Branch ID (optional)
     * @param appointmentDate Appointment date
     * @param appointmentTime Appointment time
     * @param consultationType Consultation type (in-person or video)
     * @param notes Optional notes
     * @return Result containing created appointment or error
     */
    suspend fun createAppointment(
        providerId: String,
        serviceId: String?,
        branchId: String?,
        appointmentDate: String,
        appointmentTime: String,
        consultationType: String,
        notes: String?
    ): Result<Appointment>
    
    /**
     * Get all appointments for current user (offline-first)
     * @param userId User ID
     * @return Flow of list of appointments
     */
    fun getAppointments(userId: String): Flow<List<Appointment>>
    
    /**
     * Get appointment by ID (offline-first)
     * @param appointmentId Appointment ID
     * @return Flow of appointment or null
     */
    fun getAppointmentById(appointmentId: String): Flow<Appointment?>
    
    /**
     * Fetch appointments from API and sync with local database
     * @return Result indicating success or error
     */
    suspend fun syncAppointments(): Result<Unit>
    
    /**
     * Update appointment status
     * @param appointmentId Appointment ID
     * @param status New status
     * @param notes Optional notes
     * @return Result containing updated appointment or error
     */
    suspend fun updateAppointment(
        appointmentId: String,
        status: String?,
        notes: String?
    ): Result<Appointment>
    
    /**
     * Cancel appointment
     * @param appointmentId Appointment ID
     * @return Result indicating success or error
     */
    suspend fun cancelAppointment(appointmentId: String): Result<Unit>
    
    /**
     * Clear all cached appointments
     */
    suspend fun clearCache()
    
    /**
     * Get user appointments from API
     * @param userId User ID
     * @return Result containing list of appointments or error
     */
    suspend fun getUserAppointments(userId: String): Result<List<Appointment>>
}
