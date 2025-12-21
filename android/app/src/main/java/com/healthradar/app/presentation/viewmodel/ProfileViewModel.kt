package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.model.User
import com.healthradar.app.domain.repository.ProfileRepository
import com.healthradar.app.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    private val _editProfileState = MutableStateFlow(EditProfileState())
    val editProfileState: StateFlow<EditProfileState> = _editProfileState.asStateFlow()

    private val _photoUploadState = MutableStateFlow(PhotoUploadState())
    val photoUploadState: StateFlow<PhotoUploadState> = _photoUploadState.asStateFlow()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoading = true, error = null)

            try {
                val result = profileRepository.getCurrentUser()
                result.fold(
                    onSuccess = { user ->
                        _profileState.value = _profileState.value.copy(
                            isLoading = false,
                            user = user
                        )
                        
                        // Initialize edit state with current user data
                        initializeEditState(user)
                    },
                    onFailure = { error ->
                        _profileState.value = _profileState.value.copy(
                            isLoading = false,
                            error = "User not found"
                        )
                    }
                )
            } catch (e: Exception) {
                _profileState.value = _profileState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load profile"
                )
            }
        }
    }

    private fun initializeEditState(user: User) {
        _editProfileState.value = _editProfileState.value.copy(
            name = user.name,
            email = user.email,
            phone = user.phone,
            gender = user.gender,
            bloodGroup = user.bloodGroup,
            emergencyContact = user.emergencyContact
        )
    }

    fun updateName(name: String) {
        _editProfileState.value = _editProfileState.value.copy(
            name = name,
            nameError = null
        )
    }

    fun updateEmail(email: String) {
        _editProfileState.value = _editProfileState.value.copy(
            email = email,
            emailError = null
        )
    }

    fun updatePhone(phone: String) {
        _editProfileState.value = _editProfileState.value.copy(
            phone = phone,
            phoneError = null
        )
    }

    fun updateGender(gender: String?) {
        _editProfileState.value = _editProfileState.value.copy(gender = gender)
    }

    fun updateBloodGroup(bloodGroup: String?) {
        _editProfileState.value = _editProfileState.value.copy(bloodGroup = bloodGroup)
    }

    fun updateEmergencyContact(emergencyContact: String?) {
        _editProfileState.value = _editProfileState.value.copy(emergencyContact = emergencyContact)
    }

    fun saveProfile() {
        viewModelScope.launch {
            val editState = _editProfileState.value
            
            // Validate input
            val nameError = validateName(editState.name)
            val emailError = validateEmail(editState.email)
            val phoneError = validatePhone(editState.phone)
            
            if (nameError != null || emailError != null || phoneError != null) {
                _editProfileState.value = _editProfileState.value.copy(
                    nameError = nameError,
                    emailError = emailError,
                    phoneError = phoneError
                )
                return@launch
            }

            _editProfileState.value = _editProfileState.value.copy(
                isSaving = true,
                error = null
            )

            try {
                val result = profileRepository.updateProfile(
                    name = editState.name,
                    email = editState.email,
                    phone = editState.phone,
                    gender = editState.gender,
                    bloodGroup = editState.bloodGroup,
                    emergencyContact = editState.emergencyContact
                )

                result.fold(
                    onSuccess = { updatedUser ->
                        _editProfileState.value = _editProfileState.value.copy(
                            isSaving = false,
                            isSuccess = true
                        )
                        
                        _profileState.value = _profileState.value.copy(user = updatedUser)
                    },
                    onFailure = { exception ->
                        _editProfileState.value = _editProfileState.value.copy(
                            isSaving = false,
                            error = exception.message ?: "Failed to update profile"
                        )
                    }
                )
            } catch (e: Exception) {
                _editProfileState.value = _editProfileState.value.copy(
                    isSaving = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun uploadProfilePhoto(photoFile: File) {
        viewModelScope.launch {
            _photoUploadState.value = _photoUploadState.value.copy(
                isUploading = true,
                error = null
            )

            // Validate file
            val validationError = validatePhotoFile(photoFile)
            if (validationError != null) {
                _photoUploadState.value = _photoUploadState.value.copy(
                    isUploading = false,
                    error = validationError
                )
                return@launch
            }

            try {
                // For now, simulate photo upload to get URL
                val photoUrl = "https://example.com/uploads/profile/${photoFile.name}"
                
                val result = profileRepository.uploadProfilePhoto(photoUrl)
                result.fold(
                    onSuccess = { updatedUser ->
                        _photoUploadState.value = _photoUploadState.value.copy(
                            isUploading = false,
                            isSuccess = true,
                            uploadedPhotoUrl = updatedUser.profilePhotoUrl
                        )
                        
                        // Update user profile with new photo URL
                        _profileState.value = _profileState.value.copy(
                            user = updatedUser
                        )
                    },
                    onFailure = { exception ->
                        _photoUploadState.value = _photoUploadState.value.copy(
                            isUploading = false,
                            error = exception.message ?: "Failed to upload photo"
                        )
                    }
                )
            } catch (e: Exception) {
                _photoUploadState.value = _photoUploadState.value.copy(
                    isUploading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            _profileState.value = _profileState.value.copy(isLoggingOut = true)

            try {
                val result = authRepository.logout()
                result.fold(
                    onSuccess = {
                        _profileState.value = _profileState.value.copy(
                            isLoggingOut = false,
                            shouldNavigateToLogin = true
                        )
                    },
                    onFailure = { exception ->
                        _profileState.value = _profileState.value.copy(
                            isLoggingOut = false,
                            error = exception.message ?: "Failed to logout"
                        )
                    }
                )
            } catch (e: Exception) {
                _profileState.value = _profileState.value.copy(
                    isLoggingOut = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun onNavigatedToLogin() {
        _profileState.value = _profileState.value.copy(shouldNavigateToLogin = false)
    }

    fun clearEditSuccess() {
        _editProfileState.value = _editProfileState.value.copy(isSuccess = false)
    }

    fun clearPhotoUploadSuccess() {
        _photoUploadState.value = _photoUploadState.value.copy(
            isSuccess = false,
            uploadedPhotoUrl = null
        )
    }

    // Validation functions
    private fun validateName(name: String): String? {
        return when {
            name.isBlank() -> "Name is required"
            name.length < 2 -> "Name must be at least 2 characters"
            else -> null
        }
    }

    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Invalid email format"
            else -> null
        }
    }

    private fun validatePhone(phone: String): String? {
        return when {
            phone.isBlank() -> "Phone number is required"
            phone.length < 10 -> "Phone number must be at least 10 digits"
            !phone.matches(Regex("^[+]?[0-9]{10,15}$")) -> "Invalid phone number format"
            else -> null
        }
    }

    private fun validatePhotoFile(file: File): String? {
        val maxSizeBytes = 10 * 1024 * 1024 // 10MB
        val allowedExtensions = listOf("jpg", "jpeg", "png", "webp")
        
        return when {
            !file.exists() -> "File does not exist"
            file.length() > maxSizeBytes -> "File size must be less than 10MB"
            !allowedExtensions.contains(file.extension.lowercase()) -> "File must be JPG, PNG, or WEBP"
            else -> null
        }
    }

    fun clearError() {
        _profileState.value = _profileState.value.copy(error = null)
        _editProfileState.value = _editProfileState.value.copy(error = null)
        _photoUploadState.value = _photoUploadState.value.copy(error = null)
    }
}

// State data classes
data class ProfileState(
    val isLoading: Boolean = false,
    val isLoggingOut: Boolean = false,
    val user: User? = null,
    val error: String? = null,
    val shouldNavigateToLogin: Boolean = false
)

data class EditProfileState(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String? = null,
    val bloodGroup: String? = null,
    val emergencyContact: String? = null,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val nameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null
)

data class PhotoUploadState(
    val isUploading: Boolean = false,
    val isSuccess: Boolean = false,
    val uploadedPhotoUrl: String? = null,
    val error: String? = null
)