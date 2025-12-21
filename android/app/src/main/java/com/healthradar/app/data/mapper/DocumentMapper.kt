package com.healthradar.app.data.mapper

import com.healthradar.app.data.local.entity.DocumentEntity
import com.healthradar.app.data.remote.dto.DocumentDto
import com.healthradar.app.domain.model.MedicalDocument

/**
 * Convert DocumentDto to MedicalDocument domain model
 */
fun DocumentDto.toDomain(): MedicalDocument {
    return MedicalDocument(
        id = id,
        userId = userId,
        docType = docType,
        fileUrl = fileUrl,
        fileName = fileName,
        fileSize = fileSize,
        uploadedAt = uploadedAt
    )
}

/**
 * Convert DocumentDto to DocumentEntity for local storage
 */
fun DocumentDto.toEntity(): DocumentEntity {
    return DocumentEntity(
        id = id,
        userId = userId,
        docType = docType,
        fileUrl = fileUrl,
        fileName = fileName,
        fileSize = fileSize,
        uploadedAt = uploadedAt
    )
}

/**
 * Convert DocumentEntity to MedicalDocument domain model
 */
fun DocumentEntity.toDomain(): MedicalDocument {
    return MedicalDocument(
        id = id,
        userId = userId,
        docType = docType,
        fileUrl = fileUrl,
        fileName = fileName,
        fileSize = fileSize,
        uploadedAt = uploadedAt
    )
}

/**
 * Convert DocumentEntity to DocumentDto for API
 */
fun DocumentEntity.toDto(): DocumentDto {
    return DocumentDto(
        id = id,
        userId = userId,
        docType = docType,
        fileUrl = fileUrl,
        fileName = fileName,
        fileSize = fileSize,
        uploadedAt = uploadedAt
    )
}
