package com.healthradar.app.domain.model

/**
 * Domain model for Payment
 */
data class Payment(
    val id: String,
    val orderId: String,
    val appointmentId: String,
    val amount: Double,
    val status: String,
    val transactionId: String?,
    val createdAt: String
)


