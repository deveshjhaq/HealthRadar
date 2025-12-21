package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.AppointmentDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.CreateAppointmentRequest
import com.healthradar.app.data.remote.dto.UpdateAppointmentRequest
import com.healthradar.app.domain.model.Appointment
import com.healthradar.app.domain.repository.AppointmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AppointmentRepository
 * Implements offline-first strategy with Room database
 */
@Singleton
class AppointmentRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val appointmentDao: AppointmentDao
) : AppointmentRepository {

    override suspend fun createAppointment(
        providerId: String,
        serviceId: String?,
        branchId: String?,
        appointmentDate: String,
        appointmentTime: String,
        consultationType: String,
        notes: String?
    ): Result<Appointment> {
        return try {
            val response = apiService.createAppointment(
                CreateAppointmentRequest(
                    providerId = providerId,
                    serviceId = serviceId,
                    branchId = branchId,
                    appointmentDate = appointmentDate,
                    appointmentTime = appointmentTime,
                    consultationType = consultationType,
                    notes = notes
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val appointment = response.body()!!
                
                // Cache appointment locally
                appointmentDao.insertAppointment(appointment.toEntity())
                
                Result.success(appointment.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to create appointment"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getAppointments(userId: String): Flow<List<Appointment>> {
        return appointmentDao.getAppointmentsByUserId(userId).map { appointments ->
            appointments.map { it.toDomain() }
        }
    }

    override fun getAppointmentById(appointmentId: String): Flow<Appointment?> {
        return appointmentDao.getAppointmentById(appointmentId).map { it?.toDomain() }
    }

    override suspend fun syncAppointments(): Result<Unit> {
        return try {
            val response = apiService.getAppointments()
            
            if (response.isSuccessful && response.body() != null) {
                val appointments = response.body()!!
                
                // Update local cache
                appointmentDao.insertAppointments(appointments.map { it.toEntity() })
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to sync appointments"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateAppointment(
        appointmentId: String,
        status: String?,
        notes: String?
    ): Result<Appointment> {
        return try {
            val response = apiService.updateAppointment(
                appointmentId,
                UpdateAppointmentRequest(status, notes)
            )
            
            if (response.isSuccessful && response.body() != null) {
                val appointment = response.body()!!
                
                // Update local cache
                appointmentDao.insertAppointment(appointment.toEntity())
                
                Result.success(appointment.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to update appointment"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelAppointment(appointmentId: String): Result<Unit> {
        return try {
            val response = apiService.cancelAppointment(appointmentId)
            
            if (response.isSuccessful) {
                // Update local cache - mark as cancelled
                val appointment = appointmentDao.getAppointmentById(appointmentId)
                // Note: In a real implementation, we'd update the status to "cancelled"
                // For now, we'll just delete it from cache
                appointmentDao.deleteAppointment(appointmentId)
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to cancel appointment"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        appointmentDao.deleteAllAppointments()
    }

    override suspend fun getUserAppointments(userId: String): Result<List<Appointment>> {
        return try {
            val response = apiService.getAppointments()
            
            if (response.isSuccessful && response.body() != null) {
                val appointments = response.body()!!
                
                // Cache appointments locally
                appointmentDao.insertAppointments(appointments.map { it.toEntity() })
                
                Result.success(appointments.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch appointments"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
