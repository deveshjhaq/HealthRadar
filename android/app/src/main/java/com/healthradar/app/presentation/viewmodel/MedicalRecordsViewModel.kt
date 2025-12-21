package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.MedicalDocument
import com.healthradar.app.domain.usecase.UploadDocumentUseCase
import com.healthradar.app.domain.repository.MedicalRecordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class MedicalRecordsViewModel @Inject constructor(
    private val uploadDocumentUseCase: UploadDocumentUseCase,
    private val medicalRecordRepository: MedicalRecordRepository
) : ViewModel() {

    private val _documentsState = MutableStateFlow(DocumentsState())
    val documentsState: StateFlow<DocumentsState> = _documentsState.asStateFlow()

    private val _uploadState = MutableStateFlow(UploadState())
    val uploadState: StateFlow<UploadState> = _uploadState.asStateFlow()

    private val _filterState = MutableStateFlow(DocumentFilterState())
    val filterState: StateFlow<DocumentFilterState> = _filterState.asStateFlow()

    init {
        loadDocuments()
    }

    fun loadDocuments() {
        viewModelScope.launch {
            _documentsState.value = _documentsState.value.copy(isLoading = true, error = null)

            try {
                val result = medicalRecordRepository.getUserDocuments("current_user_id")
                result.fold(
                    onSuccess = { documents ->
                        val categorizedDocuments = categorizeDocuments(documents)
                        val filteredDocuments = applyFilter(documents)
                        
                        _documentsState.value = _documentsState.value.copy(
                            isLoading = false,
                            allDocuments = documents,
                            filteredDocuments = filteredDocuments,
                            prescriptions = categorizedDocuments[DocumentType.PRESCRIPTION] ?: emptyList(),
                            reports = categorizedDocuments[DocumentType.REPORT] ?: emptyList(),
                            documents = categorizedDocuments[DocumentType.OTHER] ?: emptyList(),
                            isEmpty = documents.isEmpty()
                        )
                    },
                    onFailure = { error ->
                        _documentsState.value = _documentsState.value.copy(
                            isLoading = false,
                            error = error.message ?: "Failed to load documents"
                        )
                    }
                )
            } catch (e: Exception) {
                _documentsState.value = _documentsState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load documents"
                )
            }
        }
    }

    fun uploadDocument(file: File, documentType: String, description: String? = null) {
        viewModelScope.launch {
            _uploadState.value = _uploadState.value.copy(
                isUploading = true,
                error = null
            )

            try {
                val result = uploadDocumentUseCase(
                    file = file,
                    docType = documentType
                )
                result.fold(
                    onSuccess = { document ->
                        _uploadState.value = _uploadState.value.copy(
                            isUploading = false,
                            isSuccess = true,
                            uploadedDocument = document
                        )
                        
                        // Refresh documents list
                        loadDocuments()
                    },
                    onFailure = { exception ->
                        _uploadState.value = _uploadState.value.copy(
                            isUploading = false,
                            error = exception.message ?: "Failed to upload document"
                        )
                    }
                )
            } catch (e: Exception) {
                _uploadState.value = _uploadState.value.copy(
                    isUploading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }
    
    fun uploadDocumentFromUri(uri: android.net.Uri, documentType: String) {
        viewModelScope.launch {
            _uploadState.value = _uploadState.value.copy(
                isUploading = true,
                error = null
            )

            try {
                val result = uploadDocumentUseCase(
                    uri = uri,
                    docType = documentType
                )
                result.fold(
                    onSuccess = { document ->
                        _uploadState.value = _uploadState.value.copy(
                            isUploading = false,
                            isSuccess = true,
                            uploadedDocument = document
                        )
                        
                        // Refresh documents list
                        loadDocuments()
                    },
                    onFailure = { exception ->
                        _uploadState.value = _uploadState.value.copy(
                            isUploading = false,
                            error = exception.message ?: "Failed to upload document"
                        )
                    }
                )
            } catch (e: Exception) {
                _uploadState.value = _uploadState.value.copy(
                    isUploading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun deleteDocument(documentId: String) {
        viewModelScope.launch {
            _documentsState.value = _documentsState.value.copy(isDeletingDocument = true)

            try {
                val result = medicalRecordRepository.deleteDocument(documentId)
                result.fold(
                    onSuccess = {
                        _documentsState.value = _documentsState.value.copy(isDeletingDocument = false)
                        // Refresh documents list
                        loadDocuments()
                    },
                    onFailure = { exception ->
                        _documentsState.value = _documentsState.value.copy(
                            isDeletingDocument = false,
                            error = exception.message ?: "Failed to delete document"
                        )
                    }
                )
            } catch (e: Exception) {
                _documentsState.value = _documentsState.value.copy(
                    isDeletingDocument = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun shareDocument(documentId: String, recipientEmail: String) {
        viewModelScope.launch {
            try {
                val result = medicalRecordRepository.shareDocument(documentId, recipientEmail)
                result.fold(
                    onSuccess = {
                        // Show success message or update UI
                    },
                    onFailure = { exception ->
                        _documentsState.value = _documentsState.value.copy(
                            error = exception.message ?: "Failed to share document"
                        )
                    }
                )
            } catch (e: Exception) {
                _documentsState.value = _documentsState.value.copy(
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun setDocumentTypeFilter(documentType: DocumentType?) {
        _filterState.value = _filterState.value.copy(selectedType = documentType)
        applyCurrentFilter()
    }

    fun setDateRangeFilter(startDate: String?, endDate: String?) {
        _filterState.value = _filterState.value.copy(
            startDate = startDate,
            endDate = endDate
        )
        applyCurrentFilter()
    }

    fun clearFilters() {
        _filterState.value = DocumentFilterState()
        applyCurrentFilter()
    }

    private fun applyCurrentFilter() {
        val allDocuments = _documentsState.value.allDocuments
        val filteredDocuments = applyFilter(allDocuments)
        
        _documentsState.value = _documentsState.value.copy(
            filteredDocuments = filteredDocuments
        )
    }

    private fun applyFilter(documents: List<MedicalDocument>): List<MedicalDocument> {
        val filter = _filterState.value
        var filtered = documents

        // Apply document type filter
        filter.selectedType?.let { type ->
            filtered = filtered.filter { document ->
                getDocumentType(document.docType) == type
            }
        }

        // Apply date range filter
        if (filter.startDate != null && filter.endDate != null) {
            filtered = filtered.filter { document ->
                document.uploadedAt >= filter.startDate && 
                document.uploadedAt <= filter.endDate
            }
        }

        return filtered.sortedByDescending { it.uploadedAt }
    }

    private fun categorizeDocuments(documents: List<MedicalDocument>): Map<DocumentType, List<MedicalDocument>> {
        return documents.groupBy { getDocumentType(it.docType) }
    }

    private fun getDocumentType(docType: String): DocumentType {
        return when (docType.lowercase()) {
            "prescription", "prescriptions" -> DocumentType.PRESCRIPTION
            "report", "reports", "lab_report", "test_report" -> DocumentType.REPORT
            else -> DocumentType.OTHER
        }
    }



    fun clearUploadSuccess() {
        _uploadState.value = _uploadState.value.copy(
            isSuccess = false,
            uploadedDocument = null
        )
    }

    fun clearError() {
        _documentsState.value = _documentsState.value.copy(error = null)
        _uploadState.value = _uploadState.value.copy(error = null)
    }
}

// State data classes
data class DocumentsState(
    val isLoading: Boolean = false,
    val isDeletingDocument: Boolean = false,
    val allDocuments: List<MedicalDocument> = emptyList(),
    val filteredDocuments: List<MedicalDocument> = emptyList(),
    val prescriptions: List<MedicalDocument> = emptyList(),
    val reports: List<MedicalDocument> = emptyList(),
    val documents: List<MedicalDocument> = emptyList(),
    val error: String? = null,
    val isEmpty: Boolean = false
)

data class UploadState(
    val isUploading: Boolean = false,
    val isSuccess: Boolean = false,
    val uploadedDocument: MedicalDocument? = null,
    val error: String? = null
)

data class DocumentFilterState(
    val selectedType: DocumentType? = null,
    val startDate: String? = null,
    val endDate: String? = null
)

enum class DocumentType {
    PRESCRIPTION,
    REPORT,
    OTHER
}