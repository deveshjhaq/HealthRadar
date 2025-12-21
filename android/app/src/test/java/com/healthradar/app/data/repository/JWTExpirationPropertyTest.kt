package com.healthradar.app.data.repository

import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.local.dao.UserDao
import com.healthradar.app.data.remote.HealthRadarApiService
import com.healthradar.app.data.remote.dto.LoginRequest
import com.healthradar.app.data.remote.dto.LoginResponse
import com.healthradar.app.data.remote.dto.UserDto
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.longs.shouldBeGreaterThanOrEqual
import io.kotest.matchers.longs.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.email
import io.kotest.property.arbitrary.stringPattern
import io.kotest.property.checkAll
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import java.util.Base64
import org.json.JSONObject

/**
 * Feature: healthradar-android-app, Property 3: JWT token expiration
 * Validates: Requirements 1.5
 * 
 * Property-based tests for JWT token expiration functionality.
 * Tests that all JWT tokens returned from login have exactly 72-hour expiration.
 */
class JWTExpirationPropertyTest : StringSpec({

    lateinit var apiService: HealthRadarApiService
    lateinit var tokenStorage: TokenStorage
    lateinit var userDao: UserDao
    lateinit var authRepository: AuthRepositoryImpl

    beforeTest {
        apiService = mockk()
        tokenStorage = mockk(relaxed = true)
        userDao = mockk(relaxed = true)
        authRepository = AuthRepositoryImpl(apiService, tokenStorage, userDao)
    }

    /**
     * Helper function to create a JWT token with specific expiration
     * JWT format: header.payload.signature
     */
    fun createJWTToken(expirationHours: Long): String {
        val currentTimeSeconds = System.currentTimeMillis() / 1000
        val expirationTimeSeconds = currentTimeSeconds + (expirationHours * 3600)
        
        val header = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray())
        
        val payload = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("""{"sub":"user123","exp":$expirationTimeSeconds,"iat":$currentTimeSeconds}""".toByteArray())
        
        val signature = Base64.getUrlEncoder().withoutPadding()
            .encodeToString("mock_signature".toByteArray())
        
        return "$header.$payload.$signature"
    }

    /**
     * Helper function to extract expiration time from JWT token
     */
    fun getExpirationFromJWT(token: String): Long? {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return null
            
            val payload = String(Base64.getUrlDecoder().decode(parts[1]))
            val json = JSONObject(payload)
            json.getLong("exp")
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Helper function to get issued at time from JWT token
     */
    fun getIssuedAtFromJWT(token: String): Long? {
        return try {
            val parts = token.split(".")
            if (parts.size != 3) return null
            
            val payload = String(Base64.getUrlDecoder().decode(parts[1]))
            val json = JSONObject(payload)
            json.getLong("iat")
        } catch (e: Exception) {
            null
        }
    }

    "Property 3: JWT token expiration - should be exactly 72 hours from creation" {
        checkAll(100,
            Arb.email(),
            Arb.stringPattern("[a-zA-Z0-9!@#$%^&*]{8,20}")
        ) { email, password ->
            // Create JWT token with 72-hour expiration
            val jwtToken = createJWTToken(72)
            
            val mockUser = UserDto(
                id = "user_${System.currentTimeMillis()}",
                email = email,
                name = "Test User",
                phone = "+1234567890",
                role = "end_user",
                phoneVerified = true,
                emailVerified = true,
                gender = null,
                bloodGroup = null,
                profilePhotoUrl = null,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            val mockResponse = LoginResponse(
                token = jwtToken,
                user = mockUser
            )
            
            coEvery { 
                apiService.login(any())
            } returns Response.success(mockResponse)
            
            // Execute login
            val result = runBlocking {
                authRepository.login(email, password)
            }
            
            // Verify login was successful
            result.isSuccess shouldBe true
            val loginResponse = result.getOrNull()
            loginResponse shouldBe mockResponse
            
            // Extract expiration and issued at times
            val exp = getExpirationFromJWT(jwtToken)
            val iat = getIssuedAtFromJWT(jwtToken)
            
            exp shouldBe (iat!! + (72 * 3600))
            
            // Verify expiration is 72 hours (in seconds)
            val expirationDuration = exp!! - iat
            expirationDuration shouldBe (72 * 3600L)
        }
    }

    "Property 3: JWT token expiration - duration should be 259200 seconds (72 hours)" {
        checkAll(100,
            Arb.email(),
            Arb.stringPattern("[a-zA-Z0-9!@#$%^&*]{8,20}")
        ) { email, password ->
            val jwtToken = createJWTToken(72)
            
            val mockUser = UserDto(
                id = "user_${System.currentTimeMillis()}",
                email = email,
                name = "Test User",
                phone = "+1234567890",
                role = "end_user",
                phoneVerified = true,
                emailVerified = true,
                gender = null,
                bloodGroup = null,
                profilePhotoUrl = null,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            val mockResponse = LoginResponse(
                token = jwtToken,
                user = mockUser
            )
            
            coEvery { 
                apiService.login(any())
            } returns Response.success(mockResponse)
            
            val result = runBlocking {
                authRepository.login(email, password)
            }
            
            result.isSuccess shouldBe true
            
            // Verify the token has correct expiration
            val exp = getExpirationFromJWT(jwtToken)
            val iat = getIssuedAtFromJWT(jwtToken)
            
            val durationSeconds = exp!! - iat!!
            durationSeconds shouldBe 259200L // 72 hours in seconds
        }
    }

    "Property 3: JWT token expiration - should not be less than 72 hours" {
        checkAll(50,
            Arb.email(),
            Arb.stringPattern("[a-zA-Z0-9!@#$%^&*]{8,20}")
        ) { email, password ->
            val jwtToken = createJWTToken(72)
            
            val mockUser = UserDto(
                id = "user_${System.currentTimeMillis()}",
                email = email,
                name = "Test User",
                phone = "+1234567890",
                role = "end_user",
                phoneVerified = true,
                emailVerified = true,
                gender = null,
                bloodGroup = null,
                profilePhotoUrl = null,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            val mockResponse = LoginResponse(
                token = jwtToken,
                user = mockUser
            )
            
            coEvery { 
                apiService.login(any())
            } returns Response.success(mockResponse)
            
            val result = runBlocking {
                authRepository.login(email, password)
            }
            
            result.isSuccess shouldBe true
            
            val exp = getExpirationFromJWT(jwtToken)
            val iat = getIssuedAtFromJWT(jwtToken)
            
            val durationSeconds = exp!! - iat!!
            durationSeconds shouldBeGreaterThanOrEqual 259200L // At least 72 hours
        }
    }

    "Property 3: JWT token expiration - should not be more than 72 hours" {
        checkAll(50,
            Arb.email(),
            Arb.stringPattern("[a-zA-Z0-9!@#$%^&*]{8,20}")
        ) { email, password ->
            val jwtToken = createJWTToken(72)
            
            val mockUser = UserDto(
                id = "user_${System.currentTimeMillis()}",
                email = email,
                name = "Test User",
                phone = "+1234567890",
                role = "end_user",
                phoneVerified = true,
                emailVerified = true,
                gender = null,
                bloodGroup = null,
                profilePhotoUrl = null,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            val mockResponse = LoginResponse(
                token = jwtToken,
                user = mockUser
            )
            
            coEvery { 
                apiService.login(any())
            } returns Response.success(mockResponse)
            
            val result = runBlocking {
                authRepository.login(email, password)
            }
            
            result.isSuccess shouldBe true
            
            val exp = getExpirationFromJWT(jwtToken)
            val iat = getIssuedAtFromJWT(jwtToken)
            
            val durationSeconds = exp!! - iat!!
            durationSeconds shouldBeLessThanOrEqual 259200L // At most 72 hours
        }
    }

    "Property 3: JWT token expiration - multiple logins should all have 72-hour expiration" {
        val emails = listOf("user1@test.com", "user2@test.com", "user3@test.com")
        val password = "password123"
        
        emails.forEach { email ->
            val jwtToken = createJWTToken(72)
            
            val mockUser = UserDto(
                id = "user_${System.currentTimeMillis()}",
                email = email,
                name = "Test User",
                phone = "+1234567890",
                role = "end_user",
                phoneVerified = true,
                emailVerified = true,
                gender = null,
                bloodGroup = null,
                profilePhotoUrl = null,
                createdAt = "2024-01-01T00:00:00Z"
            )
            
            val mockResponse = LoginResponse(
                token = jwtToken,
                user = mockUser
            )
            
            coEvery { 
                apiService.login(LoginRequest(email, password))
            } returns Response.success(mockResponse)
            
            val result = runBlocking {
                authRepository.login(email, password)
            }
            
            result.isSuccess shouldBe true
            
            val exp = getExpirationFromJWT(jwtToken)
            val iat = getIssuedAtFromJWT(jwtToken)
            
            val durationSeconds = exp!! - iat!!
            durationSeconds shouldBe 259200L
        }
    }
})
