package com.healthradar.app.data.mapper

import com.healthradar.app.data.remote.dto.BranchDto
import com.healthradar.app.domain.model.Branch

/**
 * Convert BranchDto to Branch domain model
 */
fun BranchDto.toDomain(): Branch {
    return Branch(
        id = id,
        providerId = providerId,
        name = name,
        address = address,
        phone = phone,
        email = email,
        latitude = latitude,
        longitude = longitude,
        isActive = isActive
    )
}