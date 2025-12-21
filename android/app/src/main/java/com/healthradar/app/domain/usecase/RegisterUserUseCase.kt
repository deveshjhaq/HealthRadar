package com.healthradar.app.domain.usecase

import com.healthradar.app.data.remote.dto.RegisterResponse
import com.healthradar.app.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for user registration with input validation
 * Requirements: 1.1-1.8, 15.1-15.7
 */
class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Execute registration with validation
     * @param email User email
     * @param password User password
     * @param name User full name
     * @param phone User phone number
     * @return Result containing RegisterResponse or error
     */
    suspend operator fun invoke(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Result<RegisterResponse> {
        // Validate email format
        if (!isValidEmail(email)) {
            return Result.failure(IllegalArgumentException("Invalid email format"))
        }
        
        // Validate password
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Password cannot be empty"))
        }
        
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters"))
        }
        
        // Validate name
        if (name.isBlank()) {
            return Result.failure(IllegalArgumentException("Name cannot be empty"))
        }
        
        if (name.length < 2) {
            return Result.failure(IllegalArgumentException("Name must be at least 2 characters"))
        }
        
        // Validate phone format (assuming 10 digit format)
        if (!isValidPhone(phone)) {
            return Result.failure(IllegalArgumentException("Invalid phone number format"))
        }
        
        // Perform registration
        return authRepository.register(
            email = email.trim(),
            password = password,
            name = name.trim(),
            phone = phone.trim()
        )
    }
    
    private fun isValidEmail(email: String): Boolean {
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        return email.matches(emailRegex)
    }
    
    private fun isValidPhone(phone: String): Boolean {
        // Remove any spaces, dashes, or parentheses
        val cleanPhone = phone.replace(Regex("[\\s\\-()]"), "")
        // Check if it's 10 digits (can be adjusted based on requirements)
        return cleanPhone.matches(Regex("^\\d{10}$"))
    }
}
