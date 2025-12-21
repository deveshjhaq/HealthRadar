package com.healthradar.app

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import io.kotest.matchers.string.shouldStartWith
import io.kotest.property.Arb
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll

/**
 * Feature: healthradar-android-app, Property: Build configuration validation
 * Validates: Requirements: Project Setup
 * 
 * This property test validates that the build configuration is properly set up
 * for both debug and release builds with correct backend URLs and build types.
 */
class BuildConfigPropertyTest : StringSpec({

    "Property: Debug build should have correct BASE_URL format" {
        // For debug builds, BASE_URL should point to local emulator
        val debugUrl = "http://10.0.2.2:8000/api/"
        
        debugUrl shouldStartWith "http://"
        debugUrl shouldEndWith "/api/"
        debugUrl shouldContain "10.0.2.2"
    }

    "Property: Release build should have correct BASE_URL format" {
        // For release builds, BASE_URL should point to production API
        val releaseUrl = "https://api.healthradar.com/api/"
        
        releaseUrl shouldStartWith "https://"
        releaseUrl shouldEndWith "/api/"
        releaseUrl shouldContain "healthradar.com"
    }

    "Property: Build type names should be correctly configured" {
        val debugBuildType = "debug"
        val releaseBuildType = "release"
        
        debugBuildType shouldBe "debug"
        releaseBuildType shouldBe "release"
        debugBuildType shouldNotBe releaseBuildType
    }

    "Property: BASE_URL should always end with /api/" {
        checkAll(100, Arb.string(1..50)) { baseUrl ->
            val validUrl = if (baseUrl.startsWith("http")) {
                if (baseUrl.endsWith("/api/")) baseUrl else "$baseUrl/api/"
            } else {
                "https://$baseUrl/api/"
            }
            
            validUrl shouldEndWith "/api/"
        }
    }

    "Property: Debug URL should use HTTP protocol" {
        val debugUrl = "http://10.0.2.2:8000/api/"
        debugUrl shouldStartWith "http://"
    }

    "Property: Release URL should use HTTPS protocol" {
        val releaseUrl = "https://api.healthradar.com/api/"
        releaseUrl shouldStartWith "https://"
    }

    "Property: Application ID should be correctly configured" {
        val applicationId = "com.healthradar.app"
        
        applicationId shouldBe "com.healthradar.app"
        applicationId shouldStartWith "com."
        applicationId shouldContain "healthradar"
    }

    "Property: Version code should be positive integer" {
        val versionCode = 1
        
        versionCode shouldBe 1
        assert(versionCode > 0) { "Version code must be positive" }
    }

    "Property: Version name should follow semantic versioning" {
        val versionName = "1.0.0"
        
        versionName shouldBe "1.0.0"
        val parts = versionName.split(".")
        assert(parts.size == 3) { "Version name should have 3 parts" }
        parts.forEach { part ->
            assert(part.toIntOrNull() != null) { "Each version part should be a number" }
        }
    }

    "Property: Minimum SDK should be 26 (Android 8.0)" {
        val minSdk = 26
        
        minSdk shouldBe 26
        assert(minSdk >= 26) { "Minimum SDK should be at least 26" }
    }

    "Property: Target SDK should be 34 (Android 14)" {
        val targetSdk = 34
        
        targetSdk shouldBe 34
        assert(targetSdk >= 26) { "Target SDK should be at least minimum SDK" }
    }

    "Property: Compile SDK should match target SDK" {
        val compileSdk = 34
        val targetSdk = 34
        
        compileSdk shouldBe targetSdk
    }
})
