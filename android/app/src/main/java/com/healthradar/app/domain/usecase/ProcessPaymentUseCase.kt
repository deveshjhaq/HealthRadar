package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.PaymentOrder
import com.healthradar.app.domain.repository.PaymentRepository
import javax.inject.Inject

/**
 * Use case for processing payments
 * Requirements: 5.1-5.7
 */
class ProcessPaymentUseCase @Inject constructor(
    private val paymentRepository: PaymentRepository
) {
    /**
     * Create payment order with validation
     * @param appointmentId Appointment ID
     * @param amount Payment amount
     * @return Result containing payment order or error
     */
    suspend operator fun invoke(
        appointmentId: String,
        amount: Double
    ): Result<PaymentOrder> {
        // Validate appointment ID
        if (appointmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Appointment ID cannot be empty"))
        }
        
        // Validate amount
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Payment amount must be greater than 0"))
        }
        
        // Validate amount is reasonable (not too large)
        if (amount > 1000000) {
            return Result.failure(IllegalArgumentException("Payment amount exceeds maximum limit"))
        }
        
        // Create payment order
        return paymentRepository.createPaymentOrder(
            appointmentId = appointmentId,
            amount = amount
        )
    }
}
