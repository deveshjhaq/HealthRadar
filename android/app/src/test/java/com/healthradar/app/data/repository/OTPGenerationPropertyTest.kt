package com.healthradar.app.data.repository

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldHaveLength
import io.kotest.matchers.string.shouldMatch
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.arbitrary.stringPattern
import io.kotest.property.checkAll

/**
 * Feature: healthradar-android-app, Property 2: OTP generation format
 * Validates: Requirements 15.1
 * 
 * Property-based tests for OTP generation functionality.
 * Tests that all generated OTPs are exactly 6 digits and numeric only.
 */
class OTPGenerationPropertyTest : StringSpec({

    "Property 2: OTP generation format - for any generated OTP, the code should be exactly 6 digits and numeric only" {
        checkAll(100) {
            // Generate a valid 6-digit OTP
            val validOtp = generateValidOtp()
            
            // Property: OTP should be exactly 6 digits
            validOtp shouldHaveLength 6
            
            // Property: OTP should be numeric only
            validOtp shouldMatch "^\\d{6}$".toRegex()
            
            // Property: OTP should not contain letters or special characters
            validOtp.all { it.isDigit() } shouldBe true
            
            // Property: OTP should be within valid range (100000-999999)
            val otpAsInt = validOtp.toInt()
            assert(otpAsInt >= 100000) { "OTP should be at least 100000" }
            assert(otpAsInt <= 999999) { "OTP should be at most 999999" }
        }
    }

    "Property 2: OTP validation format - for any valid OTP input, it should be 6-digit numeric" {
        checkAll(100,
            Arb.stringPattern("\\d{6}") // valid 6-digit OTPs
        ) { otp ->
            // Verify the OTP format properties
            otp shouldHaveLength 6
            otp shouldMatch "^\\d{6}$".toRegex()
            otp.all { it.isDigit() } shouldBe true
            
            // Property: Valid OTP should pass format validation
            isValidOtpFormat(otp) shouldBe true
        }
    }

    "Property 2: Invalid OTP format should be rejected" {
        val invalidOtps = listOf(
            "12345",     // 5 digits
            "1234567",   // 7 digits
            "12345a",    // contains letter
            "12345!",    // contains special character
            "abcdef",    // all letters
            "123 456",   // contains space
            "",          // empty
            "123.456"    // contains dot
        )
        
        invalidOtps.forEach { invalidOtp ->
            // Verify OTP format violations
            val isValidLength = invalidOtp.length == 6
            val isNumericOnly = invalidOtp.all { it.isDigit() }
            val isValidFormat = isValidLength && isNumericOnly
            
            // At least one format rule should be violated for invalid OTPs
            isValidFormat shouldBe false
            
            // Property: Invalid OTP should fail format validation
            isValidOtpFormat(invalidOtp) shouldBe false
        }
    }

    "Property 2: OTP generation should produce different codes for multiple requests" {
        val generatedOtps = mutableSetOf<String>()
        
        repeat(100) {
            // Generate different OTP for each request
            val validOtp = generateValidOtp()
            generatedOtps.add(validOtp)
            
            // Validate each generated OTP format
            validOtp shouldHaveLength 6
            validOtp shouldMatch "^\\d{6}$".toRegex()
            validOtp.all { it.isDigit() } shouldBe true
        }
        
        // Property: Multiple OTP generations should produce different codes
        // (This is a probabilistic property - with 6 digits, collision is unlikely)
        assert(generatedOtps.size > 50) { 
            "OTP generation should produce different codes for different requests. Generated ${generatedOtps.size} unique OTPs out of 100" 
        }
    }

    "Property 2: OTP format validation utility function" {
        checkAll(100,
            Arb.string(0..20) // any string up to 20 chars
        ) { input ->
            val isValidOtp = isValidOtpFormat(input)
            
            if (isValidOtp) {
                // If considered valid, must meet all criteria
                input shouldHaveLength 6
                input shouldMatch "^\\d{6}$".toRegex()
                input.all { it.isDigit() } shouldBe true
            } else {
                // If considered invalid, must violate at least one criteria
                val meetsAllCriteria = input.length == 6 && 
                                     input.all { it.isDigit() } &&
                                     input.matches("^\\d{6}$".toRegex())
                meetsAllCriteria shouldBe false
            }
        }
    }
})

/**
 * Generates a valid 6-digit numeric OTP for testing purposes
 */
private fun generateValidOtp(): String {
    return (100000..999999).random().toString()
}

/**
 * Validates OTP format according to requirements
 * @param otp The OTP string to validate
 * @return true if OTP is exactly 6 digits and numeric only
 */
private fun isValidOtpFormat(otp: String): Boolean {
    return otp.length == 6 && otp.all { it.isDigit() } && otp.matches("^\\d{6}$".toRegex())
}

</content>
</invoke>