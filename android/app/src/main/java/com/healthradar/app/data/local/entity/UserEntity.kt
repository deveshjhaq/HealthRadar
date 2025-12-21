package com.healthradar.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: String,
    val phoneVerified: Boolean,
    val emailVerified: Boolean,
    val gender: String?,
    val bloodGroup: String?,
    val profilePhotoUrl: String?,
    val emergencyContact: String?,
    val createdAt: String
)
