package com.healthradar.app.data.repository

import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.local.dao.UserDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.*
import com.healthradar.app.data.service.FCMTokenManager
import com.healthradar.app.domain.model.User
import com.healthradar.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of AuthRepository
 * Coordinates between API service and local storage for authentication operations
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val tokenStorage: TokenStorage,
    private val userDao: UserDao,
    private val fcmTokenManager: FCMTokenManager
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                
                // Store token securely
                tokenStorage.saveToken(loginResponse.token)
                
                // Store user ID for FCM token association
                tokenStorage.saveUserId(loginResponse.user.id)
                
                // Cache user data locally
                userDao.insertUser(loginResponse.user.toEntity())
                
                // Initialize FCM token after successful login
                fcmTokenManager.initializeFCMToken()
                
                Result.success(loginResponse)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Login failed"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        name: String,
        phone: String
    ): Result<RegisterResponse> {
        return try {
            val response = apiService.register(
                RegisterRequest(
                    email = email,
                    password = password,
                    name = name,
                    phone = phone
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Registration failed"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(phone: String, otp: String): Result<VerifyOtpResponse> {
        return try {
            val response = apiService.verifyOtp(VerifyOtpRequest(phone, otp))
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "OTP verification failed"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendOtp(phone: String): Result<SendOtpResponse> {
        return try {
            val response = apiService.sendOtp(SendOtpRequest(phone))
            
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to send OTP"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            // Clear FCM token first
            fcmTokenManager.clearFCMToken()
            
            // Call logout API
            val response = apiService.logout()
            
            // Clear token and cached user data regardless of API response
            tokenStorage.clearAll()
            userDao.deleteAllUsers()
            
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                // Still return success since local cleanup was done
                Result.success(Unit)
            }
        } catch (e: Exception) {
            // Even if API call fails, clear local data
            tokenStorage.clearAll()
            userDao.deleteAllUsers()
            Result.success(Unit)
        }
    }

    override fun getToken(): String? {
        return tokenStorage.getToken()
    }

    override fun isAuthenticated(): Boolean {
        return tokenStorage.hasToken()
    }

    override suspend fun getCurrentUser(): User? {
        return try {
            // Try to get from local cache first
            val userEntity = userDao.getUserById("current").firstOrNull()
            userEntity?.toDomain()
        } catch (e: Exception) {
            null
        }
    }
}
