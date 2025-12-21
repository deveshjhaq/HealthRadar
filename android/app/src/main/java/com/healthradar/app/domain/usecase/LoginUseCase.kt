package com.healthradar.app.domain.usecase

import com.healthradar.app.data.remote.dto.LoginResponse
import com.healthradar.app.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for user login with credential validation
 * Requirements: 1.1-1.8
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Execute login with validation
     * @param email User email
     * @param password User password
     * @return Result containing LoginResponse or error
     */
    suspend operator fun invoke(email: String, password: String): Result<LoginResponse> {
        // Validate email format
        if (!isValidEmail(email)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }
        
        // Validate password is not empty
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty"))
        }
        
        // Validate password minimum length
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        
        // Perform login
        return authRepository.login(email.trim(), password)
    }
    
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return email.matches(emailRegex)
    }
}
