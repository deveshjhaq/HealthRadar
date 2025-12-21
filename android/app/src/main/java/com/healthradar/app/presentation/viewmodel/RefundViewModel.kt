package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Refund
import com.healthradar.app.domain.repository.RefundRepository
import com.healthradar.app.domain.usecase.RequestRefundUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for refund management
 * Requirements: 18.1-18.7
 */
@HiltViewModel
class RefundViewModel @Inject constructor(
    private val requestRefundUseCase: RequestRefundUseCase,
    private val refundRepository: RefundRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RefundUiState())
    val uiState: StateFlow<RefundUiState> = _uiState.asStateFlow()

    private val _refundHistory = MutableStateFlow<List<Refund>>(emptyList())
    val refundHistory: StateFlow<List<Refund>> = _refundHistory.asStateFlow()

    init {
        loadRefundHistory()
    }

    /**
     * Request refund for an appointment
     */
    fun requestRefund(appointmentId: String, reason: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            requestRefundUseCase(appointmentId, reason)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRefundRequested = true,
                        successMessage = "Refund request submitted successfully"
                    )
                    // Reload refund history
                    loadRefundHistory()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to request refund"
                    )
                }
        }
    }

    /**
     * Load refund history
     */
    private fun loadRefundHistory() {
        viewModelScope.launch {
            refundRepository.getRefundHistory().collect { refunds ->
                _refundHistory.value = refunds
            }
        }
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    /**
     * Reset refund request state
     */
    fun resetRefundRequestState() {
        _uiState.value = _uiState.value.copy(isRefundRequested = false)
    }
}

/**
 * UI state for refund screens
 */
data class RefundUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isRefundRequested: Boolean = false
)