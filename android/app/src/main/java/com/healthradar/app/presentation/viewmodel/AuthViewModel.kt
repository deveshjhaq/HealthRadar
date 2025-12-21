package com.healthradar.app.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.healthradar.app.domain.usecase.LoginUseCase
import com.healthradar.app.domain.usecase.RegisterUserUseCase
import com.healthradar.app.domain.usecase.VerifyOTPUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUserUseCase: RegisterUserUseCase,
    private val verifyOTPUseCase: VerifyOTPUseCase,
    private val authRepository: com.healthradar.app.domain.repository.AuthRepository,
    private val validationUtils: com.healthradar.app.util.ValidationUtils,
    private val formValidator: com.healthradar.app.util.FormValidator
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkAuthenticationStatus()
    }

    private val _loginState = MutableStateFlow(LoginState())
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterState())
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    private val _otpState = MutableStateFlow(OTPState())
    val otpState: StateFlow<OTPState> = _otpState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = _loginState.value.copy(isLoading = true, error = null)
            
            // Validate input
            val emailError = validateEmail(email)
            val passwordError = validatePassword(password)
            
            if (emailError != null || passwordError != null) {
                _loginState.value = _loginState.value.copy(
                    isLoading = false,
                    emailError = emailError,
                    passwordError = passwordError
                )
                return@launch
            }

            try {
                val result = loginUseCase(email, password)
                result.fold(
                    onSuccess = { loginResponse ->
                        _loginState.value = _loginState.value.copy(
                            isLoading = false,
                            isSuccess = true,
                            user = null // Will be set from token storage
                        )
                    },
                    onFailure = { exception ->
                        _loginState.value = _loginState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Login failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _loginState.value = _loginState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun register(email: String, password: String, name: String, phone: String) {
        viewModelScope.launch {
            _registerState.value = _registerState.value.copy(isLoading = true, error = null)
            
            // Validate input
            val emailError = validateEmail(email)
            val passwordError = validatePassword(password)
            val nameError = validateName(name)
            val phoneError = validatePhone(phone)
            
            if (emailError != null || passwordError != null || nameError != null || phoneError != null) {
                _registerState.value = _registerState.value.copy(
                    isLoading = false,
                    emailError = emailError,
                    passwordError = passwordError,
                    nameError = nameError,
                    phoneError = phoneError
                )
                return@launch
            }

            try {
                val result = registerUserUseCase(email, password, name, phone)
                result.fold(
                    onSuccess = { registerResponse ->
                        _registerState.value = _registerState.value.copy(
                            isLoading = false,
                            isSuccess = true,
                            user = null,
                            shouldNavigateToOTP = true
                        )
                    },
                    onFailure = { exception ->
                        _registerState.value = _registerState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "Registration failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _registerState.value = _registerState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun verifyOTP(otp: String, phone: String) {
        viewModelScope.launch {
            _otpState.value = _otpState.value.copy(isLoading = true, error = null)
            
            // Validate OTP format
            val otpError = validateOTP(otp)
            if (otpError != null) {
                _otpState.value = _otpState.value.copy(
                    isLoading = false,
                    otpError = otpError
                )
                return@launch
            }

            try {
                val result = verifyOTPUseCase(otp, phone)
                result.fold(
                    onSuccess = { otpResponse ->
                        _otpState.value = _otpState.value.copy(
                            isLoading = false,
                            isSuccess = otpResponse.verified,
                            shouldNavigateToHome = otpResponse.verified
                        )
                    },
                    onFailure = { exception ->
                        _otpState.value = _otpState.value.copy(
                            isLoading = false,
                            error = exception.message ?: "OTP verification failed"
                        )
                    }
                )
            } catch (e: Exception) {
                _otpState.value = _otpState.value.copy(
                    isLoading = false,
                    error = e.message ?: "An unexpected error occurred"
                )
            }
        }
    }

    fun resendOTP(phone: String) {
        viewModelScope.launch {
            _otpState.value = _otpState.value.copy(isResending = true, error = null)
            
            try {
                // This would typically call a resend OTP use case
                // For now, we'll simulate the behavior
                kotlinx.coroutines.delay(1000) // Simulate network call
                _otpState.value = _otpState.value.copy(
                    isResending = false,
                    resendSuccess = true
                )
            } catch (e: Exception) {
                _otpState.value = _otpState.value.copy(
                    isResending = false,
                    error = e.message ?: "Failed to resend OTP"
                )
            }
        }
    }

    fun clearLoginState() {
        _loginState.value = LoginState()
    }

    fun clearRegisterState() {
        _registerState.value = RegisterState()
    }

    fun clearOTPState() {
        _otpState.value = OTPState()
    }

    fun onNavigatedToOTP() {
        _registerState.value = _registerState.value.copy(shouldNavigateToOTP = false)
    }

    fun onNavigatedToHome() {
        _otpState.value = _otpState.value.copy(shouldNavigateToHome = false)
    }

    private fun checkAuthenticationStatus() {
        viewModelScope.launch {
            try {
                // Check if user has valid token and get current user
                val isAuthenticated = authRepository.isAuthenticated()
                val currentUser = if (isAuthenticated) {
                    authRepository.getCurrentUser()
                } else {
                    null
                }
                
                _uiState.value = _uiState.value.copy(
                    isAuthenticated = isAuthenticated,
                    currentUser = currentUser
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isAuthenticated = false,
                    currentUser = null
                )
            }
        }
    }

    // Validation functions
    private fun validateEmail(email: String): String? {
        val result = formValidator.validateLoginForm(email, "dummy").getError("email")
        return result
    }

    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Password is required"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
    }

    private fun validateName(name: String): String? {
        val result = validationUtils.validateName(name)
        return result.errorMessage
    }

    private fun validatePhone(phone: String): String? {
        val result = validationUtils.validatePhone(phone)
        return result.errorMessage
    }

    private fun validateOTP(otp: String): String? {
        val result = validationUtils.validateOTP(otp)
        return result.errorMessage
    }
}

// UI State data classes
data class AuthUiState(
    val isAuthenticated: Boolean = false,
    val currentUser: com.healthradar.app.domain.model.User? = null
)

data class LoginState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val user: com.healthradar.app.domain.model.User? = null
)

data class RegisterState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val nameError: String? = null,
    val phoneError: String? = null,
    val user: com.healthradar.app.domain.model.User? = null,
    val shouldNavigateToOTP: Boolean = false
)

data class OTPState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null,
    val otpError: String? = null,
    val isResending: Boolean = false,
    val resendSuccess: Boolean = false,
    val shouldNavigateToHome: Boolean = false
)