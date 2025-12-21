package com.healthradar.app.data.mapper

import com.healthradar.app.data.remote.dto.ComingSoonServiceDto
import com.healthradar.app.domain.model.ComingSoonService

fun ComingSoonServiceDto.toDomain(): ComingSoonService {
    return ComingSoonService(
        id = id,
        name = name,
        description = description,
        icon = icon,
        expectedLaunchDate = expectedLaunchDate,
        isActive = isActive,
        hasExpressedInterest = false // This will be determined by the repository
    )
}

fun List<ComingSoonServiceDto>.toDomain(): List<ComingSoonService> {
    return map { it.toDomain() }
}