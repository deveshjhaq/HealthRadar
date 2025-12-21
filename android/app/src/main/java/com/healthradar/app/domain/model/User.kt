package com.healthradar.app.domain.model

/**
 * Domain model for User
 */
data class User(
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
