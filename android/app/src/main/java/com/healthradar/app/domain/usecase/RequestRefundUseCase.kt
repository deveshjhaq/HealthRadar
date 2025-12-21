package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.repository.RefundRepository
import javax.inject.Inject

/**
 * Use case for requesting refunds with validation
 * Requirements: 18.1-18.7
 */
class RequestRefundUseCase @Inject constructor(
    private val refundRepository: RefundRepository
) {
    companion object {
        private const val MIN_REASON_LENGTH = 10
        private const val MAX_REASON_LENGTH = 1000
    }
    
    /**
     * Request refund with validation
     * @param appointmentId Appointment ID
     * @param reason Refund reason
     * @return Result indicating success or error
     */
    suspend operator fun invoke(
        appointmentId: String,
        reason: String
    ): Result<Unit> {
        // Validate appointment ID
        if (appointmentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Appointment ID cannot be empty"))
        }
        
        // Validate reason is not empty
        if (reason.isBlank()) {
            return Result.failure(IllegalArgumentException("Refund reason cannot be empty"))
        }
        
        // Validate reason minimum length (as per requirements: minimum 10 characters)
        if (reason.trim().length < MIN_REASON_LENGTH) {
            return Result.failure(IllegalArgumentException("Refund reason must be at least $MIN_REASON_LENGTH characters"))
        }
        
        // Validate reason maximum length
        if (reason.length > MAX_REASON_LENGTH) {
            return Result.failure(IllegalArgumentException("Refund reason cannot exceed $MAX_REASON_LENGTH characters"))
        }
        
        // Call refund repository
        return refundRepository.requestRefund(appointmentId, reason.trim())
    }
}
