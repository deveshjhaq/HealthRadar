package com.healthradar.app

import com.healthradar.app.data.local.LanguagePreferences
import com.healthradar.app.util.LanguageManager
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldContain
import io.mockk.mockk
import io.mockk.every
import android.content.Context

/**
 * Test to verify Maithili language support is properly implemented
 * **Feature: healthradar-android-app, Task 21.3: Add Maithili language support**
 */
class MaithiliLanguageSupportTest : FunSpec({
    
    test("Maithili language should be included in supported languages") {
        // Given
        val context = mockk<Context>()
        val languagePreferences = LanguagePreferences(context)
        
        // When
        val supportedLanguages = languagePreferences.getSupportedLanguages()
        
        // Then
        val maithiliLanguage = supportedLanguages.find { it.code == "mai" }
        maithiliLanguage shouldBe com.healthradar.app.data.local.Language(
            code = "mai",
            nativeName = "मैथिली",
            englishName = "Maithili"
        )
    }
    
    test("LanguageManager should return correct display name for Maithili") {
        // Given
        val languagePreferences = mockk<LanguagePreferences>()
        val languageManager = LanguageManager(languagePreferences)
        
        // When
        val displayName = languageManager.getLanguageDisplayName("mai")
        
        // Then
        displayName shouldBe "मैथिली"
    }
    
    test("Device language detection should handle Maithili") {
        // Given
        val context = mockk<Context>()
        every { context.getSharedPreferences(any(), any()) } returns mockk {
            every { getString(any(), any()) } returns null
            every { contains(any()) } returns false
        }
        val languagePreferences = LanguagePreferences(context)
        
        // When
        val supportedLanguages = languagePreferences.getSupportedLanguages()
        val languageCodes = supportedLanguages.map { it.code }
        
        // Then
        languageCodes shouldContain "mai"
    }
    
    test("Maithili should be properly formatted in native script") {
        // Given
        val context = mockk<Context>()
        val languagePreferences = LanguagePreferences(context)
        
        // When
        val supportedLanguages = languagePreferences.getSupportedLanguages()
        val maithiliLanguage = supportedLanguages.find { it.code == "mai" }
        
        // Then
        maithiliLanguage?.nativeName shouldBe "मैथिली"
        maithiliLanguage?.englishName shouldBe "Maithili"
    }
})