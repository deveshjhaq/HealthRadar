package com.healthradar.app.domain.model

/**
 * Domain model for Coming Soon Service
 */
data class ComingSoonService(
    val id: String,
    val name: String,
    val description: String,
    val icon: String?,
    val expectedLaunchDate: String?,
    val isActive: Boolean,
    val hasExpressedInterest: Boolean = false
)