package com.healthradar.app.domain.repository

import com.healthradar.app.data.remote.dto.*
import com.healthradar.app.domain.model.User

/**
 * Repository interface for authentication operations
 */
interface AuthRepository {
    /**
     * Login with email and password
     * @param email User email
     * @param password User password
     * @return Result containing LoginResponse or error
     */
    suspend fun login(email: String, password: String): Result<LoginResponse>
    
    /**
     * Register new user account
     * @param email User email
     * @param password User password
     * @param name User full name
     * @param phone User phone number
     * @return Result containing RegisterResponse or error
     */
    suspend fun register(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Result<RegisterResponse>
    
    /**
     * Verify OTP for phone verification
     * @param phone Phone number
     * @param otp OTP code
     * @return Result containing VerifyOtpResponse or error
     */
    suspend fun verifyOtp(phone: String, otp: String): Result<VerifyOtpResponse>
    
    /**
     * Send OTP to phone number
     * @param phone Phone number
     * @return Result containing SendOtpResponse or error
     */
    suspend fun sendOtp(phone: String): Result<SendOtpResponse>
    
    /**
     * Logout current user
     * @return Result indicating success or error
     */
    suspend fun logout(): Result<Unit>
    
    /**
     * Get stored JWT token
     * @return JWT token or null if not found
     */
    fun getToken(): String?
    
    /**
     * Check if user is authenticated
     * @return true if token exists, false otherwise
     */
    fun isAuthenticated(): Boolean
    
    /**
     * Get current user from local cache
     * @return User or null if not cached
     */
    suspend fun getCurrentUser(): User?
}
