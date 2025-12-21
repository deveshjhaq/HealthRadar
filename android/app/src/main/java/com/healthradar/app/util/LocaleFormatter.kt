package com.healthradar.app.util

import android.content.Context
import com.healthradar.app.R
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Comprehensive locale-based formatting utility
 * Handles date, currency, and RTL formatting based on current locale
 */
@Singleton
class LocaleFormatter @Inject constructor(
    private val dateFormatter: DateFormatter,
    private val currencyFormatter: CurrencyFormatter,
    private val rtlHelper: RTLHelper,
    private val languageManager: LanguageManager
) {

    /**
     * Formats appointment display with proper locale formatting
     */
    fun formatAppointmentDisplay(
        date: Date,
        time: Date,
        amount: Double,
        context: Context
    ): AppointmentDisplayData {
        val formattedDate = dateFormatter.formatAppointmentDate(date, context)
        val formattedTime = dateFormatter.formatTime(time, context)
        val formattedAmount = currencyFormatter.formatCurrency(amount, context)
        
        val dateTimeDisplay = if (rtlHelper.isRTL()) {
            "$formattedTime - $formattedDate"
        } else {
            "$formattedDate - $formattedTime"
        }

        return AppointmentDisplayData(
            dateTime = dateTimeDisplay,
            date = formattedDate,
            time = formattedTime,
            amount = formattedAmount,
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats provider card display with locale-specific formatting
     */
    fun formatProviderDisplay(
        name: String,
        distance: Double,
        fees: Double,
        rating: Double,
        context: Context
    ): ProviderDisplayData {
        val formattedDistance = formatDistance(distance, context)
        val formattedFees = currencyFormatter.formatCurrency(fees, context)
        val formattedRating = String.format(getCurrentLocale(), "%.1f", rating)

        return ProviderDisplayData(
            name = rtlHelper.formatMixedText(name),
            distance = formattedDistance,
            fees = formattedFees,
            rating = formattedRating,
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats distance based on locale preferences
     */
    fun formatDistance(distance: Double, context: Context): String {
        val locale = getCurrentLocale()
        val useMetric = shouldUseMetricSystem(locale)
        
        return if (useMetric) {
            when {
                distance < 1.0 -> {
                    val meters = (distance * 1000).toInt()
                    "${meters}m"
                }
                else -> {
                    String.format(locale, "%.1f km", distance)
                }
            }
        } else {
            val miles = distance * 0.621371
            String.format(locale, "%.1f mi", miles)
        }
    }

    /**
     * Formats payment summary with proper locale formatting
     */
    fun formatPaymentSummary(
        subtotal: Double,
        tax: Double,
        total: Double,
        context: Context
    ): PaymentSummaryData {
        return PaymentSummaryData(
            subtotal = currencyFormatter.formatCurrency(subtotal, context),
            tax = currencyFormatter.formatCurrency(tax, context),
            total = currencyFormatter.formatCurrency(total, context),
            taxPercentage = currencyFormatter.formatPercentage(tax / subtotal * 100),
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats review display with locale-specific formatting
     */
    fun formatReviewDisplay(
        rating: Int,
        date: Date,
        context: Context
    ): ReviewDisplayData {
        val formattedDate = dateFormatter.formatRelativeTime(date, context)
        val starsText = context.getString(R.string.stars, rating)
        
        return ReviewDisplayData(
            rating = rating,
            starsText = starsText,
            date = formattedDate,
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats notification display with proper locale formatting
     */
    fun formatNotificationDisplay(
        title: String,
        message: String,
        timestamp: Date,
        context: Context
    ): NotificationDisplayData {
        val formattedTime = dateFormatter.formatRelativeTime(timestamp, context)
        
        return NotificationDisplayData(
            title = rtlHelper.formatMixedText(title),
            message = rtlHelper.formatMixedText(message),
            timestamp = formattedTime,
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats medical record display with locale formatting
     */
    fun formatMedicalRecordDisplay(
        fileName: String,
        fileSize: Long,
        uploadDate: Date,
        context: Context
    ): MedicalRecordDisplayData {
        val formattedDate = dateFormatter.formatDate(uploadDate, context)
        val formattedSize = formatFileSize(fileSize, context)
        
        return MedicalRecordDisplayData(
            fileName = rtlHelper.formatMixedText(fileName),
            fileSize = formattedSize,
            uploadDate = formattedDate,
            isRTL = rtlHelper.isRTL()
        )
    }

    /**
     * Formats file size with locale-appropriate units
     */
    private fun formatFileSize(bytes: Long, context: Context): String {
        val locale = getCurrentLocale()
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0

        return when {
            gb >= 1.0 -> String.format(locale, "%.1f GB", gb)
            mb >= 1.0 -> String.format(locale, "%.1f MB", mb)
            kb >= 1.0 -> String.format(locale, "%.1f KB", kb)
            else -> "$bytes B"
        }
    }

    /**
     * Determines if metric system should be used based on locale
     */
    private fun shouldUseMetricSystem(locale: Locale): Boolean {
        return when (locale.country) {
            "US", "LR", "MM" -> false // Countries using Imperial system
            else -> true // Most countries use metric
        }
    }

    /**
     * Gets current locale from language manager
     */
    private fun getCurrentLocale(): Locale {
        val languageCode = languageManager.getCurrentLanguage()
        return Locale(languageCode)
    }

    // Data classes for formatted display data
    data class AppointmentDisplayData(
        val dateTime: String,
        val date: String,
        val time: String,
        val amount: String,
        val isRTL: Boolean
    )

    data class ProviderDisplayData(
        val name: String,
        val distance: String,
        val fees: String,
        val rating: String,
        val isRTL: Boolean
    )

    data class PaymentSummaryData(
        val subtotal: String,
        val tax: String,
        val total: String,
        val taxPercentage: String,
        val isRTL: Boolean
    )

    data class ReviewDisplayData(
        val rating: Int,
        val starsText: String,
        val date: String,
        val isRTL: Boolean
    )

    data class NotificationDisplayData(
        val title: String,
        val message: String,
        val timestamp: String,
        val isRTL: Boolean
    )

    data class MedicalRecordDisplayData(
        val fileName: String,
        val fileSize: String,
        val uploadDate: String,
        val isRTL: Boolean
    )
}