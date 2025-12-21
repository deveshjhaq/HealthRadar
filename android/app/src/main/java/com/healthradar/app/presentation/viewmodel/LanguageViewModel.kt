package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.data.local.Language
import com.healthradar.app.util.LanguageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    private val languageManager: LanguageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageUiState())
    val uiState: StateFlow<LanguageUiState> = _uiState.asStateFlow()

    init {
        loadLanguages()
    }

    private fun loadLanguages() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                supportedLanguages = languageManager.getSupportedLanguages(),
                currentLanguage = languageManager.getCurrentLanguage()
            )
        }
    }

    fun setLanguage(languageCode: String) {
        viewModelScope.launch {
            try {
                _uiState.value = _uiState.value.copy(isLoading = true)
                
                // Update language preference
                // Note: Context update will be handled by the activity
                _uiState.value = _uiState.value.copy(
                    currentLanguage = languageCode,
                    languageChanged = true,
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to change language",
                    isLoading = false
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

data class LanguageUiState(
    val supportedLanguages: List<Language> = emptyList(),
    val currentLanguage: String = "en",
    val languageChanged: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)