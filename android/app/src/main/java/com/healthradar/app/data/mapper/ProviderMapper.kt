package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.ProviderEntity
import com.healthradar.app.data.remote.dto.ProviderDto
import com.healthradar.app.domain.model.Provider

/**
 * Convert ProviderDto to Provider domain model
 */
fun ProviderDto.toDomain(): Provider {
    return Provider(
        id = id,
        userId = userId,
        serviceType = serviceType,
        name = name,
        specialty = specialty,
        experienceYears = experienceYears,
        fees = fees,
        location = location,
        address = address,
        description = description,
        rating = rating,
        status = status,
        isVerified = isVerified
    )
}

/**
 * Convert ProviderDto to ProviderEntity for local storage
 */
fun ProviderDto.toEntity(): ProviderEntity {
    return ProviderEntity(
        id = id,
        userId = userId,
        serviceType = serviceType,
        name = name,
        specialty = specialty,
        experienceYears = experienceYears,
        fees = fees,
        location = location,
        address = address,
        description = description,
        rating = rating,
        status = status,
        isVerified = isVerified
    )
}

/**
 * Convert ProviderEntity to Provider domain model
 */
fun ProviderEntity.toDomain(): Provider {
    return Provider(
        id = id,
        userId = userId,
        serviceType = serviceType,
        name = name,
        specialty = specialty,
        experienceYears = experienceYears,
        fees = fees,
        location = location,
        address = address,
        description = description,
        rating = rating,
        status = status,
        isVerified = isVerified
    )
}
