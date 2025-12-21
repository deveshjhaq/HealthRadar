package com.healthradar.app.presentation.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.data.payment.CashfreePaymentService
import com.healthradar.app.domain.model.Payment
import com.healthradar.app.domain.model.PaymentOrder
import com.healthradar.app.domain.usecase.ProcessPaymentUseCase
import com.healthradar.app.domain.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val processPaymentUseCase: ProcessPaymentUseCase,
    private val paymentRepository: PaymentRepository,
    private val appointmentRepository: com.healthradar.app.domain.repository.AppointmentRepository,
    private val cashfreePaymentService: CashfreePaymentService
) : ViewModel() {

    private val _paymentState = MutableStateFlow(PaymentState())
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    private val _paymentHistoryState = MutableStateFlow(PaymentHistoryState())
    val paymentHistoryState: StateFlow<PaymentHistoryState> = _paymentHistoryState.asStateFlow()

    fun initializePayment(appointmentId: String, amount: Double) {
        _paymentState.value = _paymentState.value.copy(
            appointmentId = appointmentId,
            amount = amount,
            isInitialized = true
        )
    }

    fun initializePaymentForAppointment(appointmentId: String) {
        viewModelScope.launch {
            _paymentState.value = _paymentState.value.copy(
                isProcessing = true,
                error = null
            )

            try {
                appointmentRepository.getAppointmentById(appointmentId).fold(
                    onSuccess = { appointment ->
                        // Get amount from appointment fees
                        val amount = appointment.fees ?: 0.0
                        
                        _paymentState.value = _paymentState.value.copy(
                            isProcessing = false,
                            appointmentId = appointmentId,
                            amount = amount,
                            appointment = appointment,
                            isInitialized = true
                        )
                    },
                    onFailure = { exception ->
                        _paymentState.value = _paymentState.value.copy(
                            isProcessing = false,
                            error = exception.message ?: "Failed to load appointment details"
                        )
                    }
                )
            } catch (e: Exception) {
                _paymentState.value = _paymentState.value.copy(
                    isProcessing = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun processPayment(appointmentId: String, amount: Double) {
        viewModelScope.launch {
            _paymentState.value = _paymentState.value.copy(
                isProcessing = true,
                error = null
            )

            try {
                // Step 1: Create payment order via API
                val orderResult = paymentRepository.createPaymentOrder(appointmentId, amount)
                orderResult.fold(
                    onSuccess = { paymentOrder ->
                        _paymentState.value = _paymentState.value.copy(
                            paymentOrder = paymentOrder,
                            shouldLaunchCashfree = true
                        )
                    },
                    onFailure = { exception ->
                        _paymentState.value = _paymentState.value.copy(
                            isProcessing = false,
                            error = exception.message ?: "Failed to create payment order"
                        )
                    }
                )
            } catch (e: Exception) {
                _paymentState.value = _paymentState.value.copy(
                    isProcessing = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun launchCashfreePayment(activity: Activity) {
        viewModelScope.launch {
            val paymentOrder = _paymentState.value.paymentOrder
            if (paymentOrder == null) {
                _paymentState.value = _paymentState.value.copy(
                    isProcessing = false,
                    error = "Payment order not found"
                )
                return@launch
            }

            try {
                // Step 2: Launch Cashfree payment interface
                val result = cashfreePaymentService.launchPayment(activity, paymentOrder)
                result.fold(
                    onSuccess = { transactionId ->
                        // Step 3: Verify payment with backend
                        verifyPayment(paymentOrder.orderId, transactionId)
                    },
                    onFailure = { exception ->
                        _paymentState.value = _paymentState.value.copy(
                            isProcessing = false,
                            error = exception.message ?: "Payment failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _paymentState.value = _paymentState.value.copy(
                    isProcessing = false,
                    error = e.message ?: "Payment processing failed"
                )
            }
        }
    }

    private suspend fun verifyPayment(orderId: String, transactionId: String) {
        try {
            val result = paymentRepository.verifyPayment(orderId, transactionId)
            result.fold(
                onSuccess = { payment ->
                    _paymentState.value = _paymentState.value.copy(
                        isProcessing = false,
                        isSuccess = true,
                        payment = payment,
                        transactionId = transactionId,
                        shouldNavigateToSuccess = true
                    )
                },
                onFailure = { exception ->
                    _paymentState.value = _paymentState.value.copy(
                        isProcessing = false,
                        error = exception.message ?: "Payment verification failed"
                    )
                }
            )
        } catch (e: Exception) {
            _paymentState.value = _paymentState.value.copy(
                isProcessing = false,
                error = e.message ?: "Payment verification failed"
            )
        }
    }

    fun onPaymentCallback(success: Boolean, transactionId: String?, errorMessage: String?) {
        if (success && transactionId != null) {
            _paymentState.value = _paymentState.value.copy(
                isProcessing = false,
                isSuccess = true,
                transactionId = transactionId,
                shouldNavigateToSuccess = true
            )
        } else {
            _paymentState.value = _paymentState.value.copy(
                isProcessing = false,
                error = errorMessage ?: "Payment failed"
            )
        }
    }

    fun loadPaymentHistory() {
        viewModelScope.launch {
            _paymentHistoryState.value = _paymentHistoryState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                paymentRepository.getUserPayments().fold(
                    onSuccess = { payments ->
                        _paymentHistoryState.value = _paymentHistoryState.value.copy(
                            isLoading = false,
                            payments = payments.sortedByDescending { it.createdAt },
                            isEmpty = payments.isEmpty()
                        )
                    },
                    onFailure = { exception ->
                        _paymentHistoryState.value = _paymentHistoryState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load payment history"
                        )
                    }
                )
            } catch (e: Exception) {
                _paymentHistoryState.value = _paymentHistoryState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load payment history"
                )
            }
        }
    }

    fun retryPayment() {
        val currentState = _paymentState.value
        if (currentState.appointmentId != null && currentState.amount != null) {
            processPayment(currentState.appointmentId, currentState.amount)
        }
    }

    fun onNavigatedToSuccess() {
        _paymentState.value = _paymentState.value.copy(shouldNavigateToSuccess = false)
    }

    fun onCashfreeLaunched() {
        _paymentState.value = _paymentState.value.copy(shouldLaunchCashfree = false)
    }

    fun clearError() {
        _paymentState.value = _paymentState.value.copy(error = null)
        _paymentHistoryState.value = _paymentHistoryState.value.copy(error = null)
    }

    fun resetPayment() {
        _paymentState.value = PaymentState()
    }
}

// State data classes
data class PaymentState(
    val isProcessing: Boolean = false,
    val isSuccess: Boolean = false,
    val isInitialized: Boolean = false,
    val appointmentId: String? = null,
    val amount: Double? = null,
    val payment: Payment? = null,
    val appointment: com.healthradar.app.domain.model.Appointment? = null,
    val paymentOrder: PaymentOrder? = null,
    val transactionId: String? = null,
    val error: String? = null,
    val shouldNavigateToSuccess: Boolean = false,
    val shouldLaunchCashfree: Boolean = false
)

data class PaymentHistoryState(
    val isLoading: Boolean = false,
    val payments: List<Payment> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)