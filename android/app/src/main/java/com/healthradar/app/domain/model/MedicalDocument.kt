package com.healthradar.app.domain.model

/**
 * Domain model for Medical Document
 */
data class MedicalDocument(
    val id: String,
    val userId: String,
    val docType: String,
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long,
    val uploadedAt: String
)
