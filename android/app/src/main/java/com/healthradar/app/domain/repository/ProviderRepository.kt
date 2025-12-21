package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.Provider
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for provider operations
 */
interface ProviderRepository {
    /**
     * Search providers with filters
     * @param serviceType Service type filter
     * @param location Location filter
     * @param specialty Specialty filter
     * @param name Name filter
     * @param latitude Latitude for distance calculation
     * @param longitude Longitude for distance calculation
     * @param radius Search radius in kilometers
     * @return Result containing list of providers or error
     */
    suspend fun searchProviders(
        serviceType: String? = null,
        location: String? = null,
        specialty: String? = null,
        name: String? = null,
        latitude: Double? = null,
        longitude: Double? = null,
        radius: Double? = null
    ): Result<List<Provider>>
    
    /**
     * Get provider by ID (offline-first)
     * @param providerId Provider ID
     * @return Flow of provider or null
     */
    fun getProviderById(providerId: String): Flow<Provider?>
    
    /**
     * Fetch provider profile from API and cache
     * @param providerId Provider ID
     * @return Result containing provider or error
     */
    suspend fun fetchProviderProfile(providerId: String): Result<Provider>
    
    /**
     * Get all cached approved providers
     * @return Flow of list of providers
     */
    fun getCachedProviders(): Flow<List<Provider>>
    
    /**
     * Clear all cached providers
     */
    suspend fun clearCache()
    
    /**
     * Get provider services
     * @param providerId Provider ID
     * @return Result containing list of services or error
     */
    suspend fun getProviderServices(providerId: String): Result<List<com.healthradar.app.domain.model.Service>>
    
    /**
     * Get provider reviews
     * @param providerId Provider ID
     * @return Result containing list of reviews or error
     */
    suspend fun getProviderReviews(providerId: String): Result<List<com.healthradar.app.domain.model.Review>>
    
    /**
     * Get provider branches
     * @param providerId Provider ID
     * @return Result containing list of branches or error
     */
    suspend fun getProviderBranches(providerId: String): Result<List<com.healthradar.app.domain.model.Branch>>
}
