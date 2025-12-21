package com.healthradar.app.domain.model

/**
 * Domain model for Provider
 */
data class Provider(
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
    val isVerified: Boolean,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val branches: List<Branch>? = null,
    val services: List<Service>? = null
)
