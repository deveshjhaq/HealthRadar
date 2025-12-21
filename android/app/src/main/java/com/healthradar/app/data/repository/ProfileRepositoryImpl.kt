package com.healthradar.app.data.repository

import com.healthradar.app.data.local.dao.UserDao
import com.healthradar.app.data.mapper.toDomain
import com.healthradar.app.data.mapper.toEntity
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.UpdateProfileRequest
import com.healthradar.app.domain.model.User
import com.healthradar.app.domain.repository.ProfileRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ProfileRepository
 */
@Singleton
class ProfileRepositoryImpl @Inject constructor(
    private val apiService: HealthRadarApiService,
    private val userDao: UserDao
) : ProfileRepository {

    override suspend fun getProfile(): Result<User> {
        return try {
            val response = apiService.getProfile()
            
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                
                // Cache user data locally
                userDao.insertUser(user.toEntity())
                
                Result.success(user.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch profile"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(
        name: String?,
        email: String?,
        phone: String?,
        gender: String?,
        bloodGroup: String?,
        profilePhotoUrl: String?,
        emergencyContact: String?
    ): Result<User> {
        return try {
            val response = apiService.updateProfile(
                UpdateProfileRequest(
                    name = name,
                    email = email,
                    phone = phone,
                    gender = gender,
                    bloodGroup = bloodGroup,
                    profilePhotoUrl = profilePhotoUrl,
                    emergencyContact = emergencyContact
                )
            )
            
            if (response.isSuccessful && response.body() != null) {
                val user = response.body()!!
                
                // Update local cache
                userDao.insertUser(user.toEntity())
                
                Result.success(user.toDomain())
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to update profile"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): Result<User> {
        return getProfile()
    }

    override suspend fun uploadProfilePhoto(photoUrl: String): Result<User> {
        return updateProfile(profilePhotoUrl = photoUrl)
    }
}
