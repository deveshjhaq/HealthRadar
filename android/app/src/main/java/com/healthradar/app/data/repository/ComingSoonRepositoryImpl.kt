package com.healthradar.app.data.repository

import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.domain.model.ComingSoonService
import com.healthradar.app.domain.repository.ComingSoonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComingSoonRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService
) : ComingSoonRepository {

    override suspend fun getComingSoonServices(): Result<List<ComingSoonService>> {
        return try {
            val response = apiService.getComingSoonServices()
            if (response.isSuccessful) {
                val services = response.body()?.toDomain() ?: emptyList()
                Result.success(services)
            } else {
                Result.failure(Exception("Failed to fetch coming soon services: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun expressInterest(serviceId: String): Result<Unit> {
        return try {
            val response = apiService.expressInterest(serviceId)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Failed to express interest: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getComingSoonServicesFlow(): Flow<List<ComingSoonService>> = flow {
        val result = getComingSoonServices()
        result.fold(
            onSuccess = { services -> emit(services) },
            onFailure = { emit(emptyList()) }
        )
    }
}