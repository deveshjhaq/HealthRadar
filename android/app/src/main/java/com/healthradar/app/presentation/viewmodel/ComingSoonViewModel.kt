package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.ComingSoonService
import com.healthradar.app.domain.repository.ComingSoonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ComingSoonViewModel @Inject constructor(
    private val comingSoonRepository: ComingSoonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComingSoonUiState())
    val uiState: StateFlow<ComingSoonUiState> = _uiState.asStateFlow()

    private val _interestState = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val interestState: StateFlow<Map<String, Boolean>> = _interestState.asStateFlow()

    init {
        loadComingSoonServices()
    }

    fun loadComingSoonServices() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                val result = comingSoonRepository.getComingSoonServices()
                result.fold(
                    onSuccess = { services ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            services = services,
                            isEmpty = services.isEmpty()
                        )
                    },
                    onFailure = { error ->
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load coming soon services"
                        )
                    }
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun expressInterest(serviceId: String) {
        viewModelScope.launch {
            // Optimistically update UI
            _interestState.value = _interestState.value.toMutableMap().apply {
                put(serviceId, true)
            }

            try {
                val result = comingSoonRepository.expressInterest(serviceId)
                result.fold(
                    onSuccess = {
                        // Interest successfully registered
                        // Update the service in the list to reflect the change
                        val updatedServices = _uiState.value.services.map { service ->
                            if (service.id == serviceId) {
                                service.copy(hasExpressedInterest = true)
                            } else {
                                service
                            }
                        }
                        _uiState.value = _uiState.value.copy(services = updatedServices)
                    },
                    onFailure = { error ->
                        // Revert optimistic update
                        _interestState.value = _interestState.value.toMutableMap().apply {
                            put(serviceId, false)
                        }
                        _uiState.value = _uiState.value.copy(
                            error = error.message ?: "Failed to express interest"
                        )
                    }
                )
            } catch (e: Exception) {
                // Revert optimistic update
                _interestState.value = _interestState.value.toMutableMap().apply {
                    put(serviceId, false)
                }
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun hasExpressedInterest(serviceId: String): Boolean {
        val service = _uiState.value.services.find { it.id == serviceId }
        return service?.hasExpressedInterest == true || _interestState.value[serviceId] == true
    }

    fun refreshServices() {
        loadComingSoonServices()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class ComingSoonUiState(
    val isLoading: Boolean = false,
    val services: List<ComingSoonService> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)