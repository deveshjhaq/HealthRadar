package com.healthradar.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey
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
    val createdAt: String
)
