package com.healthradar.app.util

import android.content.Context
import java.text.NumberFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CurrencyFormatter @Inject constructor(
    private val languageManager: LanguageManager
) {

    /**
     * Formats currency amount according to the current locale
     * Property 91: Currency formatting by locale
     */
    fun formatCurrency(amount: Double, context: Context): String {
        val locale = getCurrentLocale()
        val currencyFormat = NumberFormat.getCurrencyInstance(locale)
        
        // Override currency symbol based on locale/region
        val currencySymbol = getCurrencySymbol(locale, context)
        
        // For locales that don't have proper currency formatting, use custom format
        return if (shouldUseCustomFormat(locale)) {
            formatCustomCurrency(amount, currencySymbol, locale)
        } else {
            currencyFormat.format(amount)
        }
    }

    /**
     * Formats currency with specific currency code
     */
    fun formatCurrencyWithCode(amount: Double, currencyCode: String, context: Context): String {
        val locale = getCurrentLocale()
        val currencyFormat = NumberFormat.getCurrencyInstance(locale)
        
        try {
            val currency = Currency.getInstance(currencyCode)
            currencyFormat.currency = currency
            return currencyFormat.format(amount)
        } catch (e: Exception) {
            // Fallback to default formatting
            return formatCurrency(amount, context)
        }
    }

    /**
     * Formats amount without currency symbol (for calculations display)
     */
    fun formatAmount(amount: Double): String {
        val locale = getCurrentLocale()
        val numberFormat = NumberFormat.getNumberInstance(locale)
        numberFormat.minimumFractionDigits = 2
        numberFormat.maximumFractionDigits = 2
        return numberFormat.format(amount)
    }

    /**
     * Formats currency for display in lists (shorter format)
     */
    fun formatCurrencyCompact(amount: Double, context: Context): String {
        val locale = getCurrentLocale()
        val currencySymbol = getCurrencySymbol(locale, context)
        
        return when {
            amount >= 100000 -> {
                val lakhs = amount / 100000
                "${currencySymbol}${String.format(locale, "%.1f", lakhs)}L"
            }
            amount >= 1000 -> {
                val thousands = amount / 1000
                "${currencySymbol}${String.format(locale, "%.1f", thousands)}K"
            }
            else -> formatCustomCurrency(amount, currencySymbol, locale)
        }
    }

    /**
     * Parses currency string to double value
     */
    fun parseCurrency(currencyString: String): Double? {
        return try {
            val cleanString = currencyString
                .replace("[^\\d.,]".toRegex(), "")
                .replace(",", "")
            cleanString.toDoubleOrNull()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Gets the appropriate currency symbol for the locale
     */
    private fun getCurrencySymbol(locale: Locale, context: Context): String {
        return when (locale.language) {
            "hi" -> "₹" // Indian Rupee
            "es" -> when (locale.country) {
                "MX" -> "$" // Mexican Peso
                "AR" -> "$" // Argentine Peso
                else -> "€" // Euro for Spain
            }
            "de" -> "€" // Euro
            "fr" -> "€" // Euro
            else -> "$" // US Dollar for English and others
        }
    }

    /**
     * Determines if custom formatting should be used for the locale
     */
    private fun shouldUseCustomFormat(locale: Locale): Boolean {
        return when (locale.language) {
            "hi" -> true // Hindi needs custom formatting for INR
            else -> false
        }
    }

    /**
     * Custom currency formatting for specific locales
     */
    private fun formatCustomCurrency(amount: Double, symbol: String, locale: Locale): String {
        val numberFormat = NumberFormat.getNumberInstance(locale)
        numberFormat.minimumFractionDigits = 2
        numberFormat.maximumFractionDigits = 2
        
        val formattedAmount = numberFormat.format(amount)
        
        return when (locale.language) {
            "hi" -> {
                // Indian number system with lakhs and crores
                formatIndianCurrency(amount, symbol)
            }
            else -> {
                // Standard format: symbol + amount
                "$symbol$formattedAmount"
            }
        }
    }

    /**
     * Formats currency in Indian number system (lakhs, crores)
     */
    private fun formatIndianCurrency(amount: Double, symbol: String): String {
        val numberFormat = NumberFormat.getInstance(Locale("hi", "IN"))
        numberFormat.minimumFractionDigits = 2
        numberFormat.maximumFractionDigits = 2
        
        return "$symbol${numberFormat.format(amount)}"
    }

    /**
     * Formats currency range (e.g., "$100 - $200")
     */
    fun formatCurrencyRange(minAmount: Double, maxAmount: Double, context: Context): String {
        val minFormatted = formatCurrency(minAmount, context)
        val maxFormatted = formatCurrency(maxAmount, context)
        return "$minFormatted - $maxFormatted"
    }

    /**
     * Formats percentage with locale-specific formatting
     */
    fun formatPercentage(percentage: Double): String {
        val locale = getCurrentLocale()
        val percentFormat = NumberFormat.getPercentInstance(locale)
        percentFormat.minimumFractionDigits = 1
        percentFormat.maximumFractionDigits = 1
        return percentFormat.format(percentage / 100)
    }

    /**
     * Gets decimal separator for the current locale
     */
    fun getDecimalSeparator(): String {
        val locale = getCurrentLocale()
        val numberFormat = NumberFormat.getInstance(locale)
        return if (numberFormat is java.text.DecimalFormat) {
            numberFormat.decimalFormatSymbols.decimalSeparator.toString()
        } else {
            "."
        }
    }

    /**
     * Gets thousands separator for the current locale
     */
    fun getThousandsSeparator(): String {
        val locale = getCurrentLocale()
        val numberFormat = NumberFormat.getInstance(locale)
        return if (numberFormat is java.text.DecimalFormat) {
            numberFormat.decimalFormatSymbols.groupingSeparator.toString()
        } else {
            ","
        }
    }

    /**
     * Gets current locale based on language manager settings
     */
    private fun getCurrentLocale(): Locale {
        val languageCode = languageManager.getCurrentLanguage()
        return when (languageCode) {
            "hi" -> Locale("hi", "IN")
            "es" -> Locale("es", "ES")
            "de" -> Locale("de", "DE")
            "fr" -> Locale("fr", "FR")
            else -> Locale("en", "US")
        }
    }
}