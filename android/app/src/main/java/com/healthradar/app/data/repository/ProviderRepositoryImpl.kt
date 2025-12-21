package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.ProviderDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.domain.model.Provider
import com.healthradar.app.domain.repository.ProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ProviderRepository
 * Implements offline-first strategy with Room database
 */
@Singleton
class ProviderRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val providerDao: ProviderDao
) : ProviderRepository {

    override suspend fun searchProviders(
        serviceType: String?,
        location: String?,
        specialty: String?,
        name: String?,
        latitude: Double?,
        longitude: Double?,
        radius: Double?
    ): Result<List<Provider>> {
        return try {
            val response = apiService.searchProviders(
                serviceType = serviceType,
                location = location,
                specialty = specialty,
                name = name,
                latitude = latitude,
                longitude = longitude,
                radius = radius
            )
            
            if (response.isSuccessful && response.body() != null) {
                val providers = response.body()!!
                
                // Cache providers locally
                providerDao.insertProviders(providers.map { it.toEntity() })
                
                Result.success(providers.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Search failed"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getProviderById(providerId: String): Flow<Provider?> {
        return providerDao.getProviderById(providerId).map { it?.toDomain() }
    }

    override suspend fun fetchProviderProfile(providerId: String): Result<Provider> {
        return try {
            val response = apiService.getProviderById(providerId)
            
            if (response.isSuccessful && response.body() != null) {
                val provider = response.body()!!
                
                // Cache provider locally
                providerDao.insertProvider(provider.toEntity())
                
                Result.success(provider.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch provider"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCachedProviders(): Flow<List<Provider>> {
        return providerDao.getAllApprovedProviders().map { providers ->
            providers.map { it.toDomain() }
        }
    }

    override suspend fun clearCache() {
        providerDao.deleteAllProviders()
    }

    override suspend fun getProviderServices(providerId: String): Result<List<com.healthradar.app.domain.model.Service>> {
        return try {
            val response = apiService.getProviderServices(providerId)
            
            if (response.isSuccessful && response.body() != null) {
                val services = response.body()!!
                Result.success(services.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch services"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProviderReviews(providerId: String): Result<List<com.healthradar.app.domain.model.Review>> {
        return try {
            val response = apiService.getProviderReviews(providerId)
            
            if (response.isSuccessful && response.body() != null) {
                val reviews = response.body()!!
                Result.success(reviews.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch reviews"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getProviderBranches(providerId: String): Result<List<com.healthradar.app.domain.model.Branch>> {
        return try {
            val response = apiService.getProviderBranches(providerId)
            
            if (response.isSuccessful && response.body() != null) {
                val branches = response.body()!!
                Result.success(branches.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch branches"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
