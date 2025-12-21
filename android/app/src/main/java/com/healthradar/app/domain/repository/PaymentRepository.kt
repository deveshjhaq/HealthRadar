package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Payment
import com.healthradar.app.domain.model.PaymentOrder
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for payment operations
 */
interface PaymentRepository {
    /**
     * Create payment order for appointment
     * @param appointmentId Appointment ID
     * @param amount Payment amount
     * @return Result containing payment order or error
     */
    suspend fun createPaymentOrder(
        appointmentId: String,
        amount: Double
    ): Result<PaymentOrder>
    
    /**
     * Verify payment after completion
     * @param orderId Order ID
     * @param transactionId Transaction ID from payment gateway
     * @return Result containing payment details or error
     */
    suspend fun verifyPayment(
        orderId: String,
        transactionId: String
    ): Result<Payment>
    
    /**
     * Get all payments for current user
     * @return Result containing list of payments or error
     */
    suspend fun getPayments(): Result<List<Payment>>
    
    /**
     * Get all payments for current user as Flow
     * @return Flow of list of payments
     */
    suspend fun getUserPayments(): Flow<List<Payment>>
}
