package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.ComingSoonService
import kotlinx.coroutines.flow.Flow

interface ComingSoonRepository {
    suspend fun getComingSoonServices(): Result<List<ComingSoonService>>
    suspend fun expressInterest(serviceId: String): Result<Unit>
    fun getComingSoonServicesFlow(): Flow<List<ComingSoonService>>
}