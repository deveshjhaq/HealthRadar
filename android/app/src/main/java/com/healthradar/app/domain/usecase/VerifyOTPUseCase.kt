package com.healthradar.app.domain.usecase

import com.healthradar.app.data.remote.dto.VerifyOtpResponse
import com.healthradar.app.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Use case for OTP verification
 * Requirements: 1.1-1.8, 15.1-15.7
 */
class VerifyOTPUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    /**
     * Execute OTP verification with validation
     * @param phone Phone number
     * @param otp OTP code
     * @return Result containing VerifyOtpResponse or error
     */
    suspend operator fun invoke(phone: String, otp: String): Result<VerifyOtpResponse> {
        // Validate phone format
        if (!isValidPhone(phone)) {
            return Result.failure(IllegalArgumentException("Invalid phone number format"))
        }
        
        // Validate OTP format (must be 6 digits)
        if (!isValidOTP(otp)) {
            return Result.failure(IllegalArgumentException("OTP must be exactly 6 digits"))
        }
        
        // Perform OTP verification
        return authRepository.verifyOtp(phone.trim(), otp.trim())
    }
    
    private fun isValidPhone(phone: String): Boolean {
        // Remove any spaces, dashes, or parentheses
        val cleanPhone = phone.replace(Regex("[\\s\\-()]"), "")
        // Check if it's 10 digits
        return cleanPhone.matches(Regex("^\\d{10}$"))
    }
    
    private fun isValidOTP(otp: String): Boolean {
        // OTP must be exactly 6 digits
        return otp.matches(Regex("^\\d{6}$"))
    }
}
