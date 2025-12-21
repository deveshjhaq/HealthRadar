package com.healthradar.app.domain.model

/**
 * Domain model for Provider Branch
 */
data class Branch(
    val id: String,
    val providerId: String,
    val name: String,
    val address: String,
    val phone: String?,
    val email: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isActive: Boolean = true
)