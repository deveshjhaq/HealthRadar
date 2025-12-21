package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Refund
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for refund operations
 * Requirements: 18.1-18.7
 */
interface RefundRepository {
    /**
     * Request a refund for an appointment
     * @param appointmentId Appointment ID
     * @param reason Refund reason
     * @return Result indicating success or error
     */
    suspend fun requestRefund(appointmentId: String, reason: String): Result<Unit>
    
    /**
     * Get refund history for the current user
     * @return Flow of refund list
     */
    fun getRefundHistory(): Flow<List<Refund>>
    
    /**
     * Get refund by ID
     * @param refundId Refund ID
     * @return Refund or null if not found
     */
    suspend fun getRefundById(refundId: String): Refund?
}