package com.healthradar.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguagePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    fun getCurrentLanguage(): String {
        return prefs.getString(KEY_LANGUAGE, getDeviceLanguage()) ?: getDeviceLanguage()
    }

    fun setLanguage(languageCode: String) {
        prefs.edit {
            putString(KEY_LANGUAGE, languageCode)
        }
    }

    fun isLanguageSet(): Boolean {
        return prefs.contains(KEY_LANGUAGE)
    }

    private fun getDeviceLanguage(): String {
        val deviceLocale = Locale.getDefault()
        return when (deviceLocale.language) {
            "hi" -> "hi"
            "es" -> "es"
            "fr" -> "fr"
            "de" -> "de"
            "mai" -> "mai"
            else -> "en"
        }
    }

    fun getSupportedLanguages(): List<Language> {
        return listOf(
            Language("en", "English", "English"),
            Language("hi", "हिंदी", "Hindi"),
            Language("es", "Español", "Spanish"),
            Language("fr", "Français", "French"),
            Language("de", "Deutsch", "German"),
            Language("mai", "मैथिली", "Maithili")
        )
    }

    companion object {
        private const val PREFS_NAME = "language_prefs"
        private const val KEY_LANGUAGE = "selected_language"
    }
}

data class Language(
    val code: String,
    val nativeName: String,
    val englishName: String
)