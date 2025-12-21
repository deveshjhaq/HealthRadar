package com.healthradar.app.domain.repository

import com.healthradar.app.domain.model.User

/**
 * Repository interface for profile operations
 */
interface ProfileRepository {
    /**
     * Get user profile from API
     * @return Result containing user profile or error
     */
    suspend fun getProfile(): Result<User>
    
    /**
     * Update user profile
     * @param name User name (optional)
     * @param email User email (optional)
     * @param phone User phone (optional)
     * @param gender User gender (optional)
     * @param bloodGroup User blood group (optional)
     * @param profilePhotoUrl Profile photo URL (optional)
     * @return Result containing updated user or error
     */
    suspend fun updateProfile(
        name: String? = null,
        email: String? = null,
        phone: String? = null,
        gender: String? = null,
        bloodGroup: String? = null,
        profilePhotoUrl: String? = null,
        emergencyContact: String? = null
    ): Result<User>
    
    /**
     * Get current user (alias for getProfile)
     * @return Result containing current user or error
     */
    suspend fun getCurrentUser(): Result<User>
    
    /**
     * Upload profile photo
     * @param photoUrl Photo URL
     * @return Result containing updated user or error
     */
    suspend fun uploadProfilePhoto(photoUrl: String): Result<User>
}
