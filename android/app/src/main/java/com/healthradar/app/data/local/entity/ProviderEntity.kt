package com.healthradar.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val serviceType: String,
    val name: String,
    val specialty: String?,
    val experienceYears: Int?,
    val fees: Double?,
    val location: String,
    val address: String,
    val description: String?,
    val rating: Double,
    val status: String,
    val isVerified: Boolean
)
