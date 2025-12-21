package com.healthradar.app.util

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import com.healthradar.app.data.local.LanguagePreferences
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LanguageManager @Inject constructor(
    private val languagePreferences: LanguagePreferences
) {

    fun setAppLanguage(context: Context, languageCode: String) {
        languagePreferences.setLanguage(languageCode)
        updateContextLocale(context, languageCode)
    }

    fun getCurrentLanguage(): String {
        return languagePreferences.getCurrentLanguage()
    }

    fun updateContextLocale(context: Context, languageCode: String): Context {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(locale)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(configuration)
        } else {
            @Suppress("DEPRECATION")
            context.resources.updateConfiguration(configuration, context.resources.displayMetrics)
            context
        }
    }

    fun applyLanguageToActivity(activity: Activity) {
        val languageCode = getCurrentLanguage()
        updateContextLocale(activity, languageCode)
        
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            activity.recreate()
        }
    }

    fun isRTLLanguage(languageCode: String): Boolean {
        return when (languageCode) {
            "ar", "fa", "he", "ur" -> true
            else -> false
        }
    }

    fun getLanguageDisplayName(languageCode: String): String {
        return when (languageCode) {
            "en" -> "English"
            "hi" -> "हिंदी"
            "es" -> "Español"
            "fr" -> "Français"
            "de" -> "Deutsch"
            "mai" -> "मैथिली"
            else -> "English"
        }
    }

    fun getSupportedLanguages() = languagePreferences.getSupportedLanguages()
}