package com.healthradar.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val docType: String,
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long,
    val uploadedAt: String
)
