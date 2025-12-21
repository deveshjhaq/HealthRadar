package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.UserEntity
import com.healthradar.app.data.remote.dto.UserDto
import com.healthradar.app.domain.model.User

/**
 * Convert UserDto to User domain model
 */
fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        phone = phone,
        role = role,
        phoneVerified = phoneVerified,
        emailVerified = emailVerified,
        gender = gender,
        bloodGroup = bloodGroup,
        profilePhotoUrl = profilePhotoUrl,
        emergencyContact = emergencyContact,
        createdAt = createdAt
    )
}

/**
 * Convert UserDto to UserEntity for local storage
 */
fun UserDto.toEntity(): UserEntity {
    return UserEntity(
        id = id,
        email = email,
        name = name,
        phone = phone,
        role = role,
        phoneVerified = phoneVerified,
        emailVerified = emailVerified,
        gender = gender,
        bloodGroup = bloodGroup,
        profilePhotoUrl = profilePhotoUrl,
        emergencyContact = emergencyContact,
        createdAt = createdAt
    )
}

/**
 * Convert UserEntity to User domain model
 */
fun UserEntity.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        phone = phone,
        role = role,
        phoneVerified = phoneVerified,
        emailVerified = emailVerified,
        gender = gender,
        bloodGroup = bloodGroup,
        profilePhotoUrl = profilePhotoUrl,
        emergencyContact = emergencyContact,
        createdAt = createdAt
    )
}
