package com.healthradar.app.domain.usecase

import android.net.Uri
import com.healthradar.app.data.upload.FileUploadService
import com.healthradar.app.domain.model.MedicalDocument
import com.healthradar.app.domain.repository.MedicalRecordRepository
import java.io.File
import javax.inject.Inject

/**
 * Use case for uploading medical documents with file validation
 * Requirements: 9.1-9.7
 */
class UploadDocumentUseCase @Inject constructor(
    private val medicalRecordRepository: MedicalRecordRepository,
    private val fileUploadService: FileUploadService
) {
    companion object {
        // Allowed file types as per requirements
        private val ALLOWED_FILE_TYPES = setOf("jpg", "jpeg", "png", "webp", "pdf", "doc", "docx")
        
        // Maximum file size: 10MB
        private const val MAX_FILE_SIZE = 10 * 1024 * 1024L
        
        // Valid document types
        private val VALID_DOC_TYPES = setOf("prescriptions", "reports", "documents")
    }
    
    /**
     * Upload document from URI with validation
     * @param uri File URI from file picker
     * @param docType Document type (prescriptions, reports, documents)
     * @return Result containing uploaded document or error
     */
    suspend operator fun invoke(
        uri: Uri,
        docType: String
    ): Result<MedicalDocument> {
        // Validate document type
        if (docType !in VALID_DOC_TYPES) {
            return Result.failure(IllegalArgumentException("Document type must be one of: prescriptions, reports, documents"))
        }
        
        // Upload file to cloud storage first
        val uploadResult = fileUploadService.uploadFile(uri, docType)
        
        return uploadResult.fold(
            onSuccess = { fileResult ->
                // Store document metadata in backend
                medicalRecordRepository.uploadDocument(
                    docType = docType,
                    fileUrl = fileResult.fileUrl,
                    fileName = fileResult.fileName,
                    fileSize = fileResult.fileSize
                )
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }
    
    /**
     * Upload document from File with validation
     * @param file File to upload
     * @param docType Document type (prescriptions, reports, documents)
     * @return Result containing uploaded document or error
     */
    suspend operator fun invoke(
        file: File,
        docType: String
    ): Result<MedicalDocument> {
        // Validate document type
        if (docType !in VALID_DOC_TYPES) {
            return Result.failure(IllegalArgumentException("Document type must be one of: prescriptions, reports, documents"))
        }
        
        // Upload file to cloud storage first
        val uploadResult = fileUploadService.uploadFile(file, docType)
        
        return uploadResult.fold(
            onSuccess = { fileResult ->
                // Store document metadata in backend
                medicalRecordRepository.uploadDocument(
                    docType = docType,
                    fileUrl = fileResult.fileUrl,
                    fileName = fileResult.fileName,
                    fileSize = fileResult.fileSize
                )
            },
            onFailure = { exception ->
                Result.failure(exception)
            }
        )
    }
    
    /**
     * Upload document with pre-uploaded file URL (legacy method)
     * @param docType Document type (prescriptions, reports, documents)
     * @param fileUrl File URL from cloud storage
     * @param fileName File name
     * @param fileSize File size in bytes
     * @return Result containing uploaded document or error
     */
    suspend operator fun invoke(
        docType: String,
        fileUrl: String,
        fileName: String,
        fileSize: Long
    ): Result<MedicalDocument> {
        // Validate document type
        if (docType !in VALID_DOC_TYPES) {
            return Result.failure(IllegalArgumentException("Document type must be one of: prescriptions, reports, documents"))
        }
        
        // Validate file URL
        if (fileUrl.isBlank()) {
            return Result.failure(IllegalArgumentException("File URL cannot be empty"))
        }
        
        // Validate file name
        if (fileName.isBlank()) {
            return Result.failure(IllegalArgumentException("File name cannot be empty"))
        }
        
        // Validate file type
        val fileExtension = fileName.substringAfterLast('.', "").lowercase()
        if (fileExtension !in ALLOWED_FILE_TYPES) {
            return Result.failure(IllegalArgumentException("File type must be one of: JPG, PNG, WEBP, PDF, DOC"))
        }
        
        // Validate file size
        if (fileSize <= 0) {
            return Result.failure(IllegalArgumentException("File size must be greater than 0"))
        }
        
        if (fileSize > MAX_FILE_SIZE) {
            return Result.failure(IllegalArgumentException("File size exceeds maximum limit of 10MB"))
        }
        
        // Upload document
        return medicalRecordRepository.uploadDocument(
            docType = docType,
            fileUrl = fileUrl,
            fileName = fileName,
            fileSize = fileSize
        )
    }
}
