package com.healthradar.app.domain.model

/**
 * Domain model for Appointment
 */
data class Appointment(
    val id: String,
    val userId: String,
    val providerId: String,
    val serviceId: String?,
    val branchId: String?,
    val appointmentDate: String,
    val appointmentTime: String,
    val consultationType: String,
    val status: String,
    val notes: String?,
    val provider: Provider?,
    val service: Service?,
    val createdAt: String
)
