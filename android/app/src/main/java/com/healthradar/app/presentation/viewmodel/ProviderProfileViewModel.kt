package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.model.Service
import com.healthradar.app.domain.model.Branch
import com.healthradar.app.domain.model.Review
import com.healthradar.app.domain.repository.ProviderRepository
import kotlinx.coroutines.flow.first
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProviderProfileViewModel @Inject constructor(
    private val providerRepository: ProviderRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProviderProfileState())
    val profileState: StateFlow<ProviderProfileState> = _profileState.asStateFlow()

    private val _servicesState = MutableStateFlow(ServicesState())
    val servicesState: StateFlow<ServicesState> = _servicesState.asStateFlow()

    private val _reviewsState = MutableStateFlow(ReviewsState())
    val reviewsState: StateFlow<ReviewsState> = _reviewsState.asStateFlow()

    private val _branchesState = MutableStateFlow(BranchesState())
    val branchesState: StateFlow<BranchesState> = _branchesState.asStateFlow()

    fun loadProviderProfile(providerId: String) {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, error = null)

            try {
                // First try to get from cache
                val cachedProvider = providerRepository.getProviderById(providerId).first()
                if (cachedProvider != null) {
                    _profileState.value = _profileState.value.copy(
                        isLoading = false,
                        provider = cachedProvider
                    )
                    
                    // Load additional data
                    loadProviderServices(providerId)
                    loadProviderReviews(providerId)
                    loadProviderBranches(providerId)
                } else {
                    // Fetch from API if not in cache
                    val result = providerRepository.fetchProviderProfile(providerId)
                    result.fold(
                        onSuccess = { provider ->
                            _profileState.value = _profileState.value.copy(
                                isLoading = false,
                                provider = provider
                            )
                            
                            // Load additional data
                            loadProviderServices(providerId)
                            loadProviderReviews(providerId)
                            loadProviderBranches(providerId)
                        },
                        onFailure = { exception ->
                            _profileState.value = _profileState.value.copy(
                                isLoading = false,
                                error = exception.message ?: "Failed to load provider profile"
                            )
                        }
                    )
                }
            } catch (e: Exception) {
                _profileState.value = _profileState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun loadProviderServices(providerId: String) {
        viewModelScope.launch {
            _servicesState.value = _servicesState.value.copy(isLoading = true, error = null)

            try {
                val result = providerRepository.getProviderServices(providerId)
                result.fold(
                    onSuccess = { services ->
                        _servicesState.value = _servicesState.value.copy(
                            isLoading = false,
                            services = services
                        )
                    },
                    onFailure = { exception ->
                        _servicesState.value = _servicesState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load services"
                        )
                    }
                )
            } catch (e: Exception) {
                _servicesState.value = _servicesState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun loadProviderReviews(providerId: String) {
        viewModelScope.launch {
            _reviewsState.value = _reviewsState.value.copy(isLoading = true, error = null)

            try {
                val result = providerRepository.getProviderReviews(providerId)
                result.fold(
                    onSuccess = { reviews ->
                        _reviewsState.value = _reviewsState.value.copy(
                            isLoading = false,
                            reviews = reviews,
                            averageRating = calculateAverageRating(reviews),
                            totalReviews = reviews.size
                        )
                    },
                    onFailure = { exception ->
                        _reviewsState.value = _reviewsState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load reviews"
                        )
                    }
                )
            } catch (e: Exception) {
                _reviewsState.value = _reviewsState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    private fun loadProviderBranches(providerId: String) {
        viewModelScope.launch {
            _branchesState.value = _branchesState.value.copy(isLoading = true, error = null)

            try {
                val result = providerRepository.getProviderBranches(providerId)
                result.fold(
                    onSuccess = { branches ->
                        _branchesState.value = _branchesState.value.copy(
                            isLoading = false,
                            branches = branches,
                            hasMultipleBranches = branches.size > 1
                        )
                    },
                    onFailure = { exception ->
                        _branchesState.value = _branchesState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Failed to load branches"
                        )
                    }
                )
            } catch (e: Exception) {
                _branchesState.value = _branchesState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun selectService(service: Service) {
        _servicesState.value = _servicesState.value.copy(selectedService = service)
    }

    fun selectBranch(branch: Branch) {
        _branchesState.value = _branchesState.value.copy(selectedBranch = branch)
    }

    fun navigateToBooking(providerId: String, serviceId: String?, branchId: String?) {
        _profileState.value = _profileState.value.copy(
            shouldNavigateToBooking = true,
            bookingData = BookingNavigationData(
                providerId = providerId,
                serviceId = serviceId,
                branchId = branchId
            )
        )
    }

    fun onNavigatedToBooking() {
        _profileState.value = _profileState.value.copy(
            shouldNavigateToBooking = false,
            bookingData = null
        )
    }

    fun refreshProfile() {
        val currentProvider = _profileState.value.provider
        if (currentProvider != null) {
            loadProviderProfile(currentProvider.id)
        }
    }

    private fun calculateAverageRating(reviews: List<Review>): Double {
        return if (reviews.isEmpty()) {
            0.0
        } else {
            reviews.map { it.rating }.average()
        }
    }

    fun clearError() {
        _profileState.value = _profileState.value.copy(error = null)
        _servicesState.value = _servicesState.value.copy(error = null)
        _reviewsState.value = _reviewsState.value.copy(error = null)
        _branchesState.value = _branchesState.value.copy(error = null)
    }
}

// State data classes
data class ProviderProfileState(
    val isLoading: Boolean = false,
    val provider: Provider? = null,
    val error: String? = null,
    val shouldNavigateToBooking: Boolean = false,
    val bookingData: BookingNavigationData? = null
)

data class ServicesState(
    val isLoading: Boolean = false,
    val services: List<Service> = emptyList(),
    val selectedService: Service? = null,
    val error: String? = null
)

data class ReviewsState(
    val isLoading: Boolean = false,
    val reviews: List<Review> = emptyList(),
    val averageRating: Double = 0.0,
    val totalReviews: Int = 0,
    val error: String? = null
)

data class BranchesState(
    val isLoading: Boolean = false,
    val branches: List<Branch> = emptyList(),
    val selectedBranch: Branch? = null,
    val hasMultipleBranches: Boolean = false,
    val error: String? = null
)

data class BookingNavigationData(
    val providerId: String,
    val serviceId: String?,
    val branchId: String?
)

