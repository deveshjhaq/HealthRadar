package com.healthradar.app.data.repository

import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.CreatePaymentOrderRequest
import com.healthradar.app.data.remote.dto.VerifyPaymentRequest
import com.healthradar.app.domain.model.Payment
import com.healthradar.app.domain.model.PaymentOrder
import com.healthradar.app.domain.repository.PaymentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of PaymentRepository
 * Integrates with Cashfree SDK for payment processing
 */
@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService
) : PaymentRepository {

    override suspend fun createPaymentOrder(
        appointmentId: String,
        amount: Double
    ): Result<PaymentOrder> {
        return try {
            val response = apiService.createPaymentOrder(
                CreatePaymentOrderRequest(
                    appointmentId = appointmentId,
                    amount = amount
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val orderDto = response.body()!!
                val paymentOrder = PaymentOrder(
                    orderId = orderDto.orderId,
                    amount = orderDto.amount,
                    customerName = orderDto.customerName ?: "",
                    customerEmail = orderDto.customerEmail ?: "",
                    customerPhone = orderDto.customerPhone ?: "",
                    appointmentId = appointmentId,
                    paymentSessionId = orderDto.paymentSessionId,
                    createdAt = orderDto.createdAt ?: System.currentTimeMillis().toString()
                )
                Result.success(paymentOrder)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to create payment order"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyPayment(
        orderId: String,
        transactionId: String
    ): Result<Payment> {
        return try {
            val response = apiService.verifyPayment(
                VerifyPaymentRequest(
                    orderId = orderId,
                    transactionId = transactionId
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val paymentDto = response.body()!!
                val payment = Payment(
                    id = paymentDto.id,
                    orderId = paymentDto.orderId,
                    appointmentId = paymentDto.appointmentId,
                    amount = paymentDto.amount,
                    status = paymentDto.status,
                    transactionId = paymentDto.transactionId,
                    createdAt = paymentDto.createdAt
                )
                Result.success(payment)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to verify payment"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPayments(): Result<List<Payment>> {
        return try {
            val response = apiService.getPayments()
            
            if (response.isSuccessful && response.body() != null) {
                val payments = response.body()!!.map { paymentDto ->
                    Payment(
                        id = paymentDto.id,
                        orderId = paymentDto.orderId,
                        appointmentId = paymentDto.appointmentId,
                        amount = paymentDto.amount,
                        status = paymentDto.status,
                        transactionId = paymentDto.transactionId,
                        createdAt = paymentDto.createdAt
                    )
                }
                Result.success(payments)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch payments"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserPayments(): Flow<List<Payment>> = flow {
        try {
            val result = getPayments()
            result.fold(
                onSuccess = { payments -> emit(payments) },
                onFailure = { emit(emptyList()) }
            )
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
}
