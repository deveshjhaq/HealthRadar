package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.AppointmentEntity
import com.healthradar.app.data.remote.dto.AppointmentDto
import com.healthradar.app.domain.model.Appointment

/**
 * Convert AppointmentDto to Appointment domain model
 */
fun AppointmentDto.toDomain(): Appointment {
    return Appointment(
        id = id,
        userId = userId,
        providerId = providerId,
        serviceId = serviceId,
        branchId = branchId,
        appointmentDate = appointmentDate,
        appointmentTime = appointmentTime,
        consultationType = consultationType,
        status = status,
        notes = notes,
        provider = null, // Will be populated separately if needed
        service = null, // Will be populated separately if needed
        createdAt = createdAt
    )
}

/**
 * Convert AppointmentDto to AppointmentEntity for local storage
 */
fun AppointmentDto.toEntity(): AppointmentEntity {
    return AppointmentEntity(
        id = id,
        userId = userId,
        providerId = providerId,
        serviceId = serviceId,
        branchId = branchId,
        appointmentDate = appointmentDate,
        appointmentTime = appointmentTime,
        consultationType = consultationType,
        status = status,
        notes = notes,
        createdAt = createdAt
    )
}

/**
 * Convert AppointmentEntity to Appointment domain model
 */
fun AppointmentEntity.toDomain(): Appointment {
    return Appointment(
        id = id,
        userId = userId,
        providerId = providerId,
        serviceId = serviceId,
        branchId = branchId,
        appointmentDate = appointmentDate,
        appointmentTime = appointmentTime,
        consultationType = consultationType,
        status = status,
        notes = notes,
        provider = null, // Will be populated separately if needed
        service = null, // Will be populated separately if needed
        createdAt = createdAt
    )
}

/**
 * Convert AppointmentEntity to AppointmentDto for API
 */
fun AppointmentEntity.toDto(): AppointmentDto {
    return AppointmentDto(
        id = id,
        userId = userId,
        providerId = providerId,
        serviceId = serviceId,
        branchId = branchId,
        appointmentDate = appointmentDate,
        appointmentTime = appointmentTime,
        consultationType = consultationType,
        status = status,
        notes = notes,
        createdAt = createdAt
    )
}
