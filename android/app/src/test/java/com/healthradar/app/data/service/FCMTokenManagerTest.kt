package com.healthradar.app.data.service

import com.healthradar.app.data.local.TokenStorage
import com.healthradar.app.data.remote.HealthRadarApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import retrofit2.Response

class FCMTokenManagerTest {

    private lateinit var tokenStorage: TokenStorage
    private lateinit var apiService: HealthRadarApiService
    private lateinit var fcmTokenManager: FCMTokenManager

    @BeforeEach
    fun setup() {
        tokenStorage = mockk(relaxed = true)
        apiService = mockk()
        fcmTokenManager = FCMTokenManager(tokenStorage, apiService)
    }

    @Test
    fun `updateTokenOnServer should call API and return success`() = runTest {
        // Given
        val fcmToken = "test_fcm_token"
        val response = mockk<Response<Unit>>()
        every { response.isSuccessful } returns true
        coEvery { apiService.updateFcmToken(any()) } returns response

        // When
        val result = fcmTokenManager.updateTokenOnServer(fcmToken)

        // Then
        assert(result.isSuccess)
        coVerify { apiService.updateFcmToken(mapOf("fcm_token" to fcmToken)) }
    }

    @Test
    fun `updateTokenOnServer should return failure when API call fails`() = runTest {
        // Given
        val fcmToken = "test_fcm_token"
        val response = mockk<Response<Unit>>()
        every { response.isSuccessful } returns false
        every { response.code() } returns 400
        coEvery { apiService.updateFcmToken(any()) } returns response

        // When
        val result = fcmTokenManager.updateTokenOnServer(fcmToken)

        // Then
        assert(result.isFailure)
        coVerify { apiService.updateFcmToken(mapOf("fcm_token" to fcmToken)) }
    }

    @Test
    fun `clearFCMToken should clear local token and call API`() = runTest {
        // Given
        val response = mockk<Response<Unit>>()
        every { response.isSuccessful } returns true
        coEvery { apiService.updateFcmToken(any()) } returns response

        // When
        val result = fcmTokenManager.clearFCMToken()

        // Then
        assert(result.isSuccess)
        verify { tokenStorage.clearFcmToken() }
        coVerify { apiService.updateFcmToken(mapOf("fcm_token" to "")) }
    }

    @Test
    fun `clearFCMToken should clear local token even when API call fails`() = runTest {
        // Given
        val response = mockk<Response<Unit>>()
        every { response.isSuccessful } returns false
        every { response.code() } returns 500
        coEvery { apiService.updateFcmToken(any()) } returns response

        // When
        val result = fcmTokenManager.clearFCMToken()

        // Then
        assert(result.isSuccess) // Should still return success since local token was cleared
        verify { tokenStorage.clearFcmToken() }
        coVerify { apiService.updateFcmToken(mapOf("fcm_token" to "")) }
    }
}