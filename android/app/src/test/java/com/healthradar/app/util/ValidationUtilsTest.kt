package com.healthradar.app.util

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.healthradar.app.R
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class ValidationUtilsTest {

    private lateinit var validationUtils: ValidationUtils
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        validationUtils = ValidationUtils(context)
    }

    @Test
    fun `validateEmail should return success for valid email`() {
        val result = validationUtils.validateEmail("test@example.com")
        assert(result.isValid)
    }

    @Test
    fun `validateEmail should return error for invalid email`() {
        val result = validationUtils.validateEmail("invalid-email")
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }

    @Test
    fun `validatePhone should return success for valid Indian phone`() {
        val result = validationUtils.validatePhone("9876543210", "IN")
        assert(result.isValid)
    }

    @Test
    fun `validatePhone should return error for invalid phone`() {
        val result = validationUtils.validatePhone("123", "IN")
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }

    @Test
    fun `validatePassword should return success for valid password`() {
        val result = validationUtils.validatePassword("password123")
        assert(result.isValid)
    }

    @Test
    fun `validatePassword should return error for short password`() {
        val result = validationUtils.validatePassword("123")
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }

    @Test
    fun `validateOTP should return success for valid OTP`() {
        val result = validationUtils.validateOTP("123456")
        assert(result.isValid)
    }

    @Test
    fun `validateOTP should return error for invalid OTP`() {
        val result = validationUtils.validateOTP("12345")
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }

    @Test
    fun `validateFile should return success for valid image file`() {
        val result = validationUtils.validateImageFile("test.jpg", 1024 * 1024) // 1MB
        assert(result.isValid)
    }

    @Test
    fun `validateFile should return error for oversized file`() {
        val result = validationUtils.validateImageFile("test.jpg", 50 * 1024 * 1024) // 50MB
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }

    @Test
    fun `validateCoordinates should return success for valid coordinates`() {
        val result = validationUtils.validateCoordinates(28.6139, 77.2090) // Delhi coordinates
        assert(result.isValid)
    }

    @Test
    fun `validateCoordinates should return error for invalid latitude`() {
        val result = validationUtils.validateCoordinates(100.0, 77.2090) // Invalid latitude
        assert(!result.isValid)
        assert(result.errorMessage != null)
    }
}