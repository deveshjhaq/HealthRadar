package com.healthradar.app.domain.usecase

import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.repository.ProviderRepository
import javax.inject.Inject

/**
 * Use case for searching providers with filter logic
 * Requirements: 2.1-2.7
 */
class SearchProvidersUseCase @Inject constructor(
    private val providerRepository: ProviderRepository
) {
    /**
     * Execute provider search with filters
     * @param serviceType Service type filter
     * @param location Location filter
     * @param specialty Specialty filter
     * @param name Name filter
     * @param latitude Latitude for distance calculation
     * @param longitude Longitude for distance calculation
     * @param radius Search radius in kilometers
     * @return Result containing list of providers sorted by distance or error
     */
    suspend operator fun invoke(
        serviceType: String? = null,
        location: String? = null,
        specialty: String? = null,
        name: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        radius: Double? = null
    ): Result<List<Provider>> {
        // Validate latitude and longitude if provided
        if (latitude != null && (latitude < -90 || latitude > 90)) {
            return Result.failure(IllegalArgumentException("Latitude must be between -90 and 90"))
        }
        
        if (longitude != null && (longitude < -180 || longitude > 180)) {
            return Result.failure(IllegalArgumentException("Longitude must be between -180 and 180"))
        }
        
        // Validate radius if provided
        if (radius != null && radius <= 0) {
            return Result.failure(IllegalArgumentException("Radius must be greater than 0"))
        }
        
        // Validate that if latitude is provided, longitude must also be provided and vice versa
        if ((latitude != null && longitude == null) || (latitude == null && longitude != null)) {
            return Result.failure(IllegalArgumentException("Both latitude and longitude must be provided together"))
        }
        
        // Perform search
        return providerRepository.searchProviders(
            serviceType = serviceType?.trim(),
            location = location?.trim(),
            specialty = specialty?.trim(),
            name = name?.trim(),
            latitude = latitude,
            longitude = longitude,
            radius = radius
        )
    }
}
