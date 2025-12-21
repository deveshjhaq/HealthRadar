package com.healthradar.app.domain.model

data class PaymentOrder(
    val orderId: String,
    val amount: Double,
    val currency: String = "INR",
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val appointmentId: String,
    val sessionId: String? = null,
    val paymentSessionId: String? = null,
    val cftoken: String? = null,
    val orderStatus: String = "ACTIVE",
    val createdAt: String
)