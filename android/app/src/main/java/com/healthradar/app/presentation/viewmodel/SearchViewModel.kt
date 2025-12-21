package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.data.location.LocationResult
import com.healthradar.app.data.location.LocationService
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.usecase.SearchProvidersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchProvidersUseCase: SearchProvidersUseCase,
    private val locationService: LocationService
) : ViewModel() {

    private val _searchState = MutableStateFlow(SearchState())
    val searchState: StateFlow<SearchState> = _searchState.asStateFlow()

    private val _filtersState = MutableStateFlow(SearchFilters())
    val filtersState: StateFlow<SearchFilters> = _filtersState.asStateFlow()

    private val _locationState = MutableStateFlow(LocationState())
    val locationState: StateFlow<LocationState> = _locationState.asStateFlow()

    fun searchProviders(
        serviceType: String? = null,
        location: String? = null,
        specialty: String? = null,
        name: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        radius: Double? = null
    ) {
        viewModelScope.launch {
            _searchState.value = _searchState.value.copy(
                isLoading = true,
                error = null
            )

            try {
                val result = searchProvidersUseCase(
                    serviceType = serviceType,
                    location = location,
                    specialty = specialty,
                    name = name,
                    latitude = latitude,
                    longitude = longitude,
                    radius = radius
                )

                result.fold(
                    onSuccess = { providers ->
                        _searchState.value = _searchState.value.copy(
                            isLoading = false,
                            providers = providers,
                            hasSearched = true,
                            isEmpty = providers.isEmpty()
                        )
                    },
                    onFailure = { exception ->
                        _searchState.value = _searchState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Search failed",
                            hasSearched = true
                        )
                    }
                )
            } catch (e: Exception) {
                _searchState.value = _searchState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred",
                    hasSearched = true
                )
            }
        }
    }

    fun searchWithCurrentFilters() {
        val filters = _filtersState.value
        val location = _locationState.value
        
        searchProviders(
            serviceType = filters.serviceType,
            location = filters.location,
            specialty = filters.specialty,
            name = filters.name,
            latitude = location.latitude,
            longitude = location.longitude,
            radius = filters.radius
        )
    }

    fun updateServiceTypeFilter(serviceType: String?) {
        _filtersState.value = _filtersState.value.copy(serviceType = serviceType)
    }

    fun updateLocationFilter(location: String?) {
        _filtersState.value = _filtersState.value.copy(location = location)
    }

    fun updateSpecialtyFilter(specialty: String?) {
        _filtersState.value = _filtersState.value.copy(specialty = specialty)
    }

    fun updateNameFilter(name: String?) {
        _filtersState.value = _filtersState.value.copy(name = name)
    }

    fun updateRadiusFilter(radius: Double?) {
        _filtersState.value = _filtersState.value.copy(radius = radius)
    }

    fun updateUserLocation(latitude: Double, longitude: Double) {
        _locationState.value = _locationState.value.copy(
            latitude = latitude,
            longitude = longitude,
            hasLocation = true
        )
    }

    fun requestLocationPermission() {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = true
        )
    }

    fun onLocationPermissionGranted() {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = false,
            hasPermission = true
        )
        // Automatically get current location when permission is granted
        getCurrentLocation()
    }

    fun onLocationPermissionDenied() {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = false,
            hasPermission = false,
            permissionDenied = true
        )
    }

    fun onLocationServicesDisabled() {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = false,
            hasPermission = true, // Permission granted but services disabled
            locationError = "Location services are disabled. Please enable them in settings."
        )
    }

    fun onLocationPermissionPermanentlyDenied() {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = false,
            hasPermission = false,
            permissionDenied = true,
            locationError = "Location permission permanently denied. Please enable it in app settings."
        )
    }

    fun onLocationError(error: String) {
        _locationState.value = _locationState.value.copy(
            isRequestingPermission = false,
            locationError = error,
            isGettingLocation = false
        )
    }

    fun getCurrentLocation() {
        viewModelScope.launch {
            _locationState.value = _locationState.value.copy(
                isGettingLocation = true,
                locationError = null
            )

            // First check location settings
            when (val settingsResult = locationService.checkLocationSettings(highAccuracy = true)) {
                is LocationResult.LocationDisabled -> {
                    _locationState.value = _locationState.value.copy(
                        isGettingLocation = false,
                        locationError = "Location services are disabled"
                    )
                    return@launch
                }
                else -> {
                    // Settings are OK, proceed with location request
                }
            }

            when (val result = locationService.getCurrentLocation(requiredAccuracy = 100f)) {
                is LocationResult.Success -> {
                    _locationState.value = _locationState.value.copy(
                        latitude = result.coordinates.latitude,
                        longitude = result.coordinates.longitude,
                        accuracy = result.coordinates.accuracy,
                        hasLocation = true,
                        isGettingLocation = false
                    )
                }
                is LocationResult.Error -> {
                    // Try last known location as fallback with more lenient accuracy
                    when (val lastKnownResult = locationService.getLastKnownLocation(requiredAccuracy = 500f)) {
                        is LocationResult.Success -> {
                            _locationState.value = _locationState.value.copy(
                                latitude = lastKnownResult.coordinates.latitude,
                                longitude = lastKnownResult.coordinates.longitude,
                                accuracy = lastKnownResult.coordinates.accuracy,
                                hasLocation = true,
                                isGettingLocation = false,
                                locationError = "Using last known location (accuracy: ${lastKnownResult.coordinates.accuracy?.toInt()}m)"
                            )
                        }
                        else -> {
                            _locationState.value = _locationState.value.copy(
                                isGettingLocation = false,
                                locationError = result.message
                            )
                        }
                    }
                }
                is LocationResult.PermissionDenied -> {
                    _locationState.value = _locationState.value.copy(
                        isGettingLocation = false,
                        hasPermission = false,
                        permissionDenied = true
                    )
                }
                is LocationResult.LocationDisabled -> {
                    _locationState.value = _locationState.value.copy(
                        isGettingLocation = false,
                        locationError = "Location services are disabled"
                    )
                }
            }
        }
    }

    fun setManualLocation(latitude: Double, longitude: Double) {
        _locationState.value = _locationState.value.copy(
            latitude = latitude,
            longitude = longitude,
            hasLocation = true,
            isManualLocation = true,
            locationError = null
        )
    }

    fun clearLocationError() {
        _locationState.value = _locationState.value.copy(locationError = null)
    }

    fun clearFilters() {
        _filtersState.value = SearchFilters()
    }

    fun clearSearchResults() {
        _searchState.value = SearchState()
    }

    fun sortProvidersByDistance() {
        val currentProviders = _searchState.value.providers
        val userLocation = _locationState.value
        
        if (userLocation.hasLocation && currentProviders.isNotEmpty()) {
            val sortedProviders = currentProviders.sortedBy { provider ->
                calculateDistance(
                    userLocation.latitude!!,
                    userLocation.longitude!!,
                    provider.latitude ?: 0.0,
                    provider.longitude ?: 0.0
                )
            }
            
            _searchState.value = _searchState.value.copy(providers = sortedProviders)
        }
    }

    fun sortProvidersByRating() {
        val currentProviders = _searchState.value.providers
        val sortedProviders = currentProviders.sortedByDescending { it.rating }
        _searchState.value = _searchState.value.copy(providers = sortedProviders)
    }

    fun sortProvidersByFees() {
        val currentProviders = _searchState.value.providers
        val sortedProviders = currentProviders.sortedBy { it.fees ?: Double.MAX_VALUE }
        _searchState.value = _searchState.value.copy(providers = sortedProviders)
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        return locationService.calculateDistance(lat1, lon1, lat2, lon2)
    }
}

// State data classes
data class SearchState(
    val isLoading: Boolean = false,
    val providers: List<Provider> = emptyList(),
    val error: String? = null,
    val hasSearched: Boolean = false,
    val isEmpty: Boolean = false
)

data class SearchFilters(
    val serviceType: String? = null,
    val location: String? = null,
    val specialty: String? = null,
    val name: String? = null,
    val radius: Double? = null
)

data class LocationState(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val accuracy: Float? = null,
    val hasLocation: Boolean = false,
    val hasPermission: Boolean = false,
    val isRequestingPermission: Boolean = false,
    val isGettingLocation: Boolean = false,
    val permissionDenied: Boolean = false,
    val isManualLocation: Boolean = false,
    val locationError: String? = null
)