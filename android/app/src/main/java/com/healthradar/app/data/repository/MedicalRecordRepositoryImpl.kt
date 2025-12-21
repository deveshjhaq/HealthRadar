package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.DocumentDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.UploadDocumentRequest
import com.healthradar.app.domain.model.MedicalDocument
import com.healthradar.app.domain.repository.MedicalRecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of MedicalRecordRepository
 * Integrates with Cloudinary/ImageKit for document storage
 */
@Singleton
class MedicalRecordRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val documentDao: DocumentDao
) : MedicalRecordRepository {

    override suspend fun uploadDocument(
        docType: String,
        fileUrl: String,
        fileName: String,
        fileSize: Long
    ): Result<MedicalDocument> {
        return try {
            val response = apiService.uploadDocument(
                UploadDocumentRequest(
                    docType = docType,
                    fileUrl = fileUrl,
                    fileName = fileName,
                    fileSize = fileSize
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val document = response.body()!!
                
                // Cache document metadata locally
                documentDao.insertDocument(document.toEntity())
                
                Result.success(document.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to upload document"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getMedicalRecords(userId: String): Flow<List<MedicalDocument>> {
        return documentDao.getDocumentsByUserId(userId).map { documents ->
            documents.map { it.toDomain() }
        }
    }

    override fun getDocumentById(documentId: String): Flow<MedicalDocument?> {
        return documentDao.getDocumentById(documentId).map { it?.toDomain() }
    }

    override suspend fun syncMedicalRecords(): Result<Unit> {
        return try {
            val response = apiService.getMedicalRecords()
            
            if (response.isSuccessful && response.body() != null) {
                val documents = response.body()!!
                
                // Update local cache
                documentDao.insertDocuments(documents.map { it.toEntity() })
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to sync medical records"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteDocument(documentId: String): Result<Unit> {
        return try {
            val response = apiService.deleteDocument(documentId)
            
            if (response.isSuccessful) {
                // Remove from local cache
                documentDao.deleteDocument(documentId)
                
                Result.success(Unit)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to delete document"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun clearCache() {
        documentDao.deleteAllDocuments()
    }

    override suspend fun getUserDocuments(userId: String): Result<List<MedicalDocument>> {
        return try {
            val response = apiService.getMedicalRecords()
            
            if (response.isSuccessful && response.body() != null) {
                val documents = response.body()!!
                
                // Cache documents locally
                documentDao.insertDocuments(documents.map { it.toEntity() })
                
                Result.success(documents.map { it.toDomain() })
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch documents"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun shareDocument(documentId: String, recipientId: String): Result<Unit> {
        return try {
            // For now, just return success as this would typically call an API endpoint
            // In a real implementation, this would share the document with another user
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
