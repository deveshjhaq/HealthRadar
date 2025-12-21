package com.healthradar.app.domain.model

data class Service(
    val id: String,
    val providerId: String,
    val name: String,
    val description: String? = null,
    val duration: Int, // in minutes
    val price: Double? = null,
    val category: String? = null,
    val isActive: Boolean = true
)