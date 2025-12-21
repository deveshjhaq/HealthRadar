package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.MedicalDocument
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for medical record operations
 */
interface MedicalRecordRepository {
    /**
     * Upload document to cloud storage
     * @param docType Document type (prescriptions, reports, documents)
     * @param fileUrl File URL from cloud storage
     * @param fileName File name
     * @param fileSize File size in bytes
     * @return Result containing uploaded document or error
     */
    suspend fun uploadDocument(
        docType: String,
        fileUrl: String,
        fileName: String,
        fileSize: Long
    ): Result<MedicalDocument>
    
    /**
     * Get all medical records for user (offline-first)
     * @param userId User ID
     * @return Flow of list of documents
     */
    fun getMedicalRecords(userId: String): Flow<List<MedicalDocument>>
    
    /**
     * Get document by ID (offline-first)
     * @param documentId Document ID
     * @return Flow of document or null
     */
    fun getDocumentById(documentId: String): Flow<MedicalDocument?>
    
    /**
     * Fetch medical records from API and sync with local database
     * @return Result indicating success or error
     */
    suspend fun syncMedicalRecords(): Result<Unit>
    
    /**
     * Delete document
     * @param documentId Document ID
     * @return Result indicating success or error
     */
    suspend fun deleteDocument(documentId: String): Result<Unit>
    
    /**
     * Clear all cached documents
     */
    suspend fun clearCache()
    
    /**
     * Get user documents (alias for getMedicalRecords)
     * @param userId User ID
     * @return Result containing list of documents or error
     */
    suspend fun getUserDocuments(userId: String): Result<List<MedicalDocument>>
    
    /**
     * Share document with another user
     * @param documentId Document ID
     * @param recipientId Recipient user ID
     * @return Result indicating success or error
     */
    suspend fun shareDocument(documentId: String, recipientId: String): Result<Unit>
}
