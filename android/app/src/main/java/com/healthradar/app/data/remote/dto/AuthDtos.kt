package com.healthradar.app.data.remote.dto

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: UserDto
)

data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String,
    val phone: String
)

data class RegisterResponse(
    val message: String,
    val userId: String
)

data class VerifyOtpRequest(
    val phone: String,
    val otp: String
)

data class VerifyOtpResponse(
    val message: String,
    val verified: Boolean
)

data class SendOtpRequest(
    val phone: String
)

data class SendOtpResponse(
    val message: String
)

data class UserDto(
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: String,
    val phoneVerified: Boolean,
    val emailVerified: Boolean,
    val gender: String?,
    val bloodGroup: String?,
    val profilePhotoUrl: String?,
    val emergencyContact: String?,
    val createdAt: String
)

data class RefreshTokenRequest(
    val refreshToken: String
)

data class RefreshTokenResponse(
    val accessToken: String,
    val refreshToken: String?
)
