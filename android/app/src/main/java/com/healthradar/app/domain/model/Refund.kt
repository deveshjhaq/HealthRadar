package com.healthradar.app.domain.model

/**
 * Domain model representing a refund request
 * Requirements: 18.1-18.7
 */
data class Refund(
    val id: String,
    val appointmentId: String,
    val userId: String,
    val amount: Double,
    val reason: String,
    val status: RefundStatus,
    val rejectionReason: String? = null,
    val requestedAt: String,
    val processedAt: String? = null,
    val appointment: Appointment? = null
)

/**
 * Refund status enumeration
 */
enum class RefundStatus {
    PENDING,
    APPROVED,
    REJECTED,
    PROCESSED
}