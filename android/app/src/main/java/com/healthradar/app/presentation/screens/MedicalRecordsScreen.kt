package com.healthradar.app.presentation.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.healthradar.app.R
import com.healthradar.app.domain.model.MedicalDocument
import com.healthradar.app.presentation.components.DocumentCard
import com.healthradar.app.presentation.viewmodel.DocumentType
import com.healthradar.app.presentation.viewmodel.MedicalRecordsViewModel
import java.io.File

/**
 * Medical Records Screen with document list, categories, and upload functionality
 * Requirements: 9.1-9.7
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicalRecordsScreen(
    onNavigateToDocumentViewer: (String) -> Unit,
    onNavigateBack: () -> Unit = {},
    viewModel: MedicalRecordsViewModel = hiltViewModel()
) {
    val documentsState by viewModel.documentsState.collectAsStateWithLifecycle()
    val uploadState by viewModel.uploadState.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()
    
    var showUploadDialog by remember { mutableStateOf(false) }
    var selectedDocumentType by remember { mutableStateOf("documents") }
    var showFilterDialog by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    
    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { fileUri ->
            viewModel.uploadDocumentFromUri(
                uri = fileUri,
                documentType = selectedDocumentType
            )
        }
    }
    
    // Handle upload success
    LaunchedEffect(uploadState.isSuccess) {
        if (uploadState.isSuccess) {
            showUploadDialog = false
            viewModel.clearUploadSuccess()
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with title and actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.medical_records),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            
            Row {
                // Filter button
                IconButton(onClick = { showFilterDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filter documents"
                    )
                }
                
                // Upload button
                IconButton(onClick = { showUploadDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Upload document"
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Category tabs
        DocumentCategoryTabs(
            selectedType = filterState.selectedType,
            onTypeSelected = { type ->
                viewModel.setDocumentTypeFilter(type)
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Documents list
        when {
            documentsState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            documentsState.error != null -> {
                ErrorView(
                    error = documentsState.error,
                    onRetry = { viewModel.loadDocuments() },
                    onDismiss = { viewModel.clearError() }
                )
            }
            
            documentsState.isEmpty -> {
                EmptyDocumentsView(
                    onUploadClick = { showUploadDialog = true }
                )
            }
            
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(documentsState.filteredDocuments) { document ->
                        DocumentCard(
                            document = document,
                            onCardClick = { onNavigateToDocumentViewer(document.id) },
                            onDeleteClick = { viewModel.deleteDocument(document.id) },
                            onShareClick = { /* TODO: Implement sharing */ }
                        )
                    }
                }
            }
        }
    }
    
    // Upload dialog
    if (showUploadDialog) {
        UploadDocumentDialog(
            isUploading = uploadState.isUploading,
            error = uploadState.error,
            selectedDocumentType = selectedDocumentType,
            onDocumentTypeChanged = { selectedDocumentType = it },
            onUploadClick = { 
                filePickerLauncher.launch("*/*")
            },
            onDismiss = { 
                showUploadDialog = false
                viewModel.clearError()
            }
        )
    }
    
    // Filter dialog
    if (showFilterDialog) {
        FilterDocumentsDialog(
            currentFilter = filterState,
            onFilterApplied = { type, startDate, endDate ->
                viewModel.setDocumentTypeFilter(type)
                viewModel.setDateRangeFilter(startDate, endDate)
                showFilterDialog = false
            },
            onClearFilters = {
                viewModel.clearFilters()
                showFilterDialog = false
            },
            onDismiss = { showFilterDialog = false }
        )
    }
}

@Composable
private fun DocumentCategoryTabs(
    selectedType: DocumentType?,
    onTypeSelected: (DocumentType?) -> Unit
) {
    val tabs = listOf(
        "All" to null,
        "Prescriptions" to DocumentType.PRESCRIPTION,
        "Reports" to DocumentType.REPORT,
        "Documents" to DocumentType.OTHER
    )
    
    ScrollableTabRow(
        selectedTabIndex = tabs.indexOfFirst { it.second == selectedType },
        modifier = Modifier.fillMaxWidth()
    ) {
        tabs.forEachIndexed { index, (title, type) ->
            Tab(
                selected = selectedType == type,
                onClick = { onTypeSelected(type) },
                text = { Text(title) }
            )
        }
    }
}

@Composable
private fun EmptyDocumentsView(
    onUploadClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Folder,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.no_documents_found),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = stringResource(R.string.upload_first_document),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(onClick = onUploadClick) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.upload_document))
        }
    }
}

@Composable
private fun ErrorView(
    error: String,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Error,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = stringResource(R.string.error_loading_documents),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = error,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onDismiss) {
                Text(stringResource(R.string.dismiss))
            }
            
            Button(onClick = onRetry) {
                Text(stringResource(R.string.retry))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UploadDocumentDialog(
    isUploading: Boolean,
    error: String?,
    selectedDocumentType: String,
    onDocumentTypeChanged: (String) -> Unit,
    onUploadClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.upload_document)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.select_document_type),
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Document type selection
                val documentTypes = listOf(
                    "prescriptions" to stringResource(R.string.prescriptions),
                    "reports" to stringResource(R.string.reports),
                    "documents" to stringResource(R.string.documents)
                )
                
                documentTypes.forEach { (type, label) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = selectedDocumentType == type,
                            onClick = { onDocumentTypeChanged(type) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label)
                    }
                }
                
                if (error != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onUploadClick,
                enabled = !isUploading
            ) {
                if (isUploading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(stringResource(R.string.select_file))
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isUploading
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun FilterDocumentsDialog(
    currentFilter: com.healthradar.app.presentation.viewmodel.DocumentFilterState,
    onFilterApplied: (DocumentType?, String?, String?) -> Unit,
    onClearFilters: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedType by remember { mutableStateOf(currentFilter.selectedType) }
    var startDate by remember { mutableStateOf(currentFilter.startDate ?: "") }
    var endDate by remember { mutableStateOf(currentFilter.endDate ?: "") }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.filter_documents)) },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.document_type),
                    style = MaterialTheme.typography.labelMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                val filterTypes = listOf(
                    "All" to null,
                    "Prescriptions" to DocumentType.PRESCRIPTION,
                    "Reports" to DocumentType.REPORT,
                    "Documents" to DocumentType.OTHER
                )
                
                filterTypes.forEach { (label, type) ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = selectedType == type,
                            onClick = { selectedType = type }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Date range inputs (simplified for demo)
                Text(
                    text = stringResource(R.string.date_range),
                    style = MaterialTheme.typography.labelMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text(stringResource(R.string.start_date)) },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text(stringResource(R.string.end_date)) },
                    placeholder = { Text("YYYY-MM-DD") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onFilterApplied(
                        selectedType,
                        startDate.takeIf { it.isNotBlank() },
                        endDate.takeIf { it.isNotBlank() }
                    )
                }
            ) {
                Text(stringResource(R.string.apply_filters))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onClearFilters) {
                    Text(stringResource(R.string.clear_filters))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}