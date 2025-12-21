package com.healthradar.app.data.upload

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Service for uploading files to cloud storage (Cloudinary/ImageKit)
 * Requirements: 9.2, 9.3, 9.4 - File upload with validation
 */
@Singleton
class FileUploadService @Inject constructor(
    @ApplicationContext private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    companion object {
        // Allowed file types as per requirements 9.2
        private val ALLOWED_FILE_TYPES = setOf("jpg", "jpeg", "png", "webp", "pdf", "doc", "docx")
        
        // Maximum file size: 10MB as per requirements 9.3
        private const val MAX_FILE_SIZE = 10 * 1024 * 1024L
        
        // Upload endpoints - these would be configured based on backend
        private const val UPLOAD_ENDPOINT = "/api/upload/document"
    }
    
    /**
     * Upload file from URI to cloud storage
     * @param uri File URI from file picker
     * @param documentType Document type (prescriptions, reports, documents)
     * @return Result containing file URL or error
     */
    suspend fun uploadFile(uri: Uri, documentType: String): Result<FileUploadResult> {
        return withContext(Dispatchers.IO) {
            try {
                // Get file info from URI
                val fileInfo = getFileInfoFromUri(uri)
                    ?: return@withContext Result.failure(Exception("Unable to read file information"))
                
                // Validate file
                val validationError = validateFile(fileInfo)
                if (validationError != null) {
                    return@withContext Result.failure(Exception(validationError))
                }
                
                // Create temporary file
                val tempFile = createTempFileFromUri(uri, fileInfo.fileName)
                    ?: return@withContext Result.failure(Exception("Unable to create temporary file"))
                
                try {
                    // Upload to cloud storage
                    val uploadResult = uploadToCloudStorage(tempFile, documentType, fileInfo)
                    Result.success(uploadResult)
                } finally {
                    // Clean up temporary file
                    tempFile.delete()
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Upload file directly to cloud storage
     * @param file File to upload
     * @param documentType Document type
     * @return Result containing file URL or error
     */
    suspend fun uploadFile(file: File, documentType: String): Result<FileUploadResult> {
        return withContext(Dispatchers.IO) {
            try {
                // Validate file
                val fileInfo = FileInfo(
                    fileName = file.name,
                    fileSize = file.length(),
                    mimeType = getMimeTypeFromExtension(file.extension)
                )
                
                val validationError = validateFile(fileInfo)
                if (validationError != null) {
                    return@withContext Result.failure(Exception(validationError))
                }
                
                // Upload to cloud storage
                val uploadResult = uploadToCloudStorage(file, documentType, fileInfo)
                Result.success(uploadResult)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    /**
     * Get file information from URI
     */
    private fun getFileInfoFromUri(uri: Uri): FileInfo? {
        return try {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = it.getColumnIndex(OpenableColumns.SIZE)
                    
                    val fileName = if (nameIndex >= 0) it.getString(nameIndex) else "document"
                    val fileSize = if (sizeIndex >= 0) it.getLong(sizeIndex) else 0L
                    val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
                    
                    FileInfo(fileName, fileSize, mimeType)
                } else null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Create temporary file from URI
     */
    private fun createTempFileFromUri(uri: Uri, fileName: String): File? {
        return try {
            val inputStream: InputStream = context.contentResolver.openInputStream(uri) ?: return null
            val tempFile = File(context.cacheDir, "upload_${System.currentTimeMillis()}_$fileName")
            
            FileOutputStream(tempFile).use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            
            tempFile
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Validate file according to requirements
     */
    private fun validateFile(fileInfo: FileInfo): String? {
        // Check file size (Requirements 9.3)
        if (fileInfo.fileSize > MAX_FILE_SIZE) {
            return "File size exceeds maximum limit of 10MB"
        }
        
        if (fileInfo.fileSize <= 0) {
            return "Invalid file size"
        }
        
        // Check file type (Requirements 9.2)
        val extension = fileInfo.fileName.substringAfterLast('.', "").lowercase()
        if (extension !in ALLOWED_FILE_TYPES) {
            return "File type must be one of: JPG, PNG, WEBP, PDF, DOC"
        }
        
        return null
    }
    
    /**
     * Upload file to cloud storage (Cloudinary/ImageKit via backend)
     */
    private suspend fun uploadToCloudStorage(
        file: File,
        documentType: String,
        fileInfo: FileInfo
    ): FileUploadResult {
        // Create multipart request body
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("documentType", documentType)
            .addFormDataPart(
                "file",
                fileInfo.fileName,
                file.asRequestBody(fileInfo.mimeType.toMediaType())
            )
            .build()
        
        // Create request
        val request = Request.Builder()
            .url("${getBaseUrl()}$UPLOAD_ENDPOINT")
            .post(requestBody)
            .build()
        
        // Execute request
        val response = okHttpClient.newCall(request).execute()
        
        if (response.isSuccessful) {
            val responseBody = response.body?.string()
            // Parse response to get file URL
            // For now, return a mock URL - this would be parsed from actual response
            return FileUploadResult(
                fileUrl = "https://example.com/uploads/${file.name}",
                fileName = fileInfo.fileName,
                fileSize = fileInfo.fileSize,
                mimeType = fileInfo.mimeType
            )
        } else {
            throw Exception("Upload failed: ${response.message}")
        }
    }
    
    /**
     * Get MIME type from file extension
     */
    private fun getMimeTypeFromExtension(extension: String): String {
        return when (extension.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "pdf" -> "application/pdf"
            "doc" -> "application/msword"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            else -> "application/octet-stream"
        }
    }
    
    /**
     * Get base URL from configuration
     */
    private fun getBaseUrl(): String {
        // This would be injected from BuildConfig or configuration
        return "https://api.healthradar.com"
    }
}

/**
 * File information data class
 */
data class FileInfo(
    val fileName: String,
    val fileSize: Long,
    val mimeType: String
)

/**
 * File upload result data class
 */
data class FileUploadResult(
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String
)