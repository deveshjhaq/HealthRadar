package com.healthradar.app.util

import android.content.Context
import com.healthradar.app.R
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DateFormatter @Inject constructor(
    private val languageManager: LanguageManager
) {

    /**
     * Formats date according to the current locale
     * Property 90: Date formatting by locale
     */
    fun formatDate(date: Date, context: Context): String {
        val locale = getCurrentLocale()
        val dateFormat = DateFormat.getDateInstance(DateFormat.MEDIUM, locale)
        return dateFormat.format(date)
    }

    /**
     * Formats date and time according to the current locale
     */
    fun formatDateTime(date: Date, context: Context): String {
        val locale = getCurrentLocale()
        val dateTimeFormat = DateFormat.getDateTimeInstance(
            DateFormat.MEDIUM, 
            DateFormat.SHORT, 
            locale
        )
        return dateTimeFormat.format(date)
    }

    /**
     * Formats time according to the current locale
     */
    fun formatTime(date: Date, context: Context): String {
        val locale = getCurrentLocale()
        val timeFormat = DateFormat.getTimeInstance(DateFormat.SHORT, locale)
        return timeFormat.format(date)
    }

    /**
     * Formats date for appointment display (e.g., "Today", "Tomorrow", or formatted date)
     */
    fun formatAppointmentDate(date: Date, context: Context): String {
        val calendar = Calendar.getInstance()
        val today = calendar.time
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val tomorrow = calendar.time
        
        calendar.add(Calendar.DAY_OF_YEAR, -2)
        val yesterday = calendar.time

        val appointmentCalendar = Calendar.getInstance()
        appointmentCalendar.time = date

        val todayCalendar = Calendar.getInstance()
        todayCalendar.time = today

        return when {
            isSameDay(appointmentCalendar, todayCalendar) -> 
                context.getString(R.string.today)
            isSameDay(appointmentCalendar, Calendar.getInstance().apply { time = tomorrow }) -> 
                context.getString(R.string.tomorrow)
            isSameDay(appointmentCalendar, Calendar.getInstance().apply { time = yesterday }) -> 
                context.getString(R.string.yesterday)
            else -> formatDate(date, context)
        }
    }

    /**
     * Formats relative time (e.g., "2 hours ago", "in 30 minutes")
     */
    fun formatRelativeTime(date: Date, context: Context): String {
        val now = System.currentTimeMillis()
        val time = date.time
        val diff = now - time

        val minute = 60 * 1000L
        val hour = 60 * minute
        val day = 24 * hour
        val week = 7 * day
        val month = 30 * day

        return when {
            diff < minute -> "Just now"
            diff < hour -> "${diff / minute}m ago"
            diff < day -> "${diff / hour}h ago"
            diff < week -> "${diff / day}d ago"
            diff < month -> "${diff / week}w ago"
            else -> formatDate(date, context)
        }
    }

    /**
     * Formats date for ISO string (API communication)
     */
    fun formatISODate(date: Date): String {
        val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
        isoFormat.timeZone = TimeZone.getTimeZone("UTC")
        return isoFormat.format(date)
    }

    /**
     * Parses ISO date string to Date object
     */
    fun parseISODate(dateString: String): Date? {
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US)
            isoFormat.timeZone = TimeZone.getTimeZone("UTC")
            isoFormat.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Formats date for display in different patterns based on locale
     */
    fun formatWithPattern(date: Date, pattern: String): String {
        val locale = getCurrentLocale()
        val formatter = SimpleDateFormat(pattern, locale)
        return formatter.format(date)
    }

    /**
     * Gets the appropriate date pattern for the current locale
     */
    fun getLocaleDatePattern(): String {
        val locale = getCurrentLocale()
        return when (locale.language) {
            "hi" -> "dd/MM/yyyy" // Indian format
            "es" -> "dd/MM/yyyy" // Spanish format
            "de" -> "dd.MM.yyyy" // German format
            "fr" -> "dd/MM/yyyy" // French format
            else -> "MM/dd/yyyy" // US format for English
        }
    }

    /**
     * Gets the appropriate time pattern for the current locale
     */
    fun getLocaleTimePattern(): String {
        val locale = getCurrentLocale()
        return when (locale.language) {
            "hi", "es", "de", "fr" -> "HH:mm" // 24-hour format
            else -> "h:mm a" // 12-hour format for English
        }
    }

    /**
     * Formats duration in minutes to human-readable format
     */
    fun formatDuration(minutes: Int, context: Context): String {
        val locale = getCurrentLocale()
        return when {
            minutes < 60 -> "$minutes min"
            minutes % 60 == 0 -> "${minutes / 60}h"
            else -> "${minutes / 60}h ${minutes % 60}m"
        }
    }

    /**
     * Gets current locale based on language manager settings
     */
    private fun getCurrentLocale(): Locale {
        val languageCode = languageManager.getCurrentLanguage()
        return Locale(languageCode)
    }



    /**
     * Checks if two calendar instances represent the same day
     */
    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    companion object {
        /**
         * Static method to format appointment date from string (e.g., "2024-01-15")
         */
        fun formatAppointmentDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = inputFormat.parse(dateString)
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e: Exception) {
                dateString
            }
        }

        /**
         * Static method to format appointment time from string (e.g., "14:30")
         */
        fun formatAppointmentTime(timeString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("HH:mm", Locale.US)
                val time = inputFormat.parse(timeString)
                val outputFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                time?.let { outputFormat.format(it) } ?: timeString
            } catch (e: Exception) {
                timeString
            }
        }

        /**
         * Static method to format ISO datetime string for display
         */
        fun formatDateTime(dateTimeString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
                val date = inputFormat.parse(dateTimeString)
                val outputFormat = SimpleDateFormat("MMM dd, yyyy h:mm a", Locale.getDefault())
                date?.let { outputFormat.format(it) } ?: dateTimeString
            } catch (e: Exception) {
                dateTimeString
            }
        }

        /**
         * Static method to format chat message time from ISO string
         */
        fun formatChatTime(dateTimeString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
                val date = inputFormat.parse(dateTimeString)
                
                if (date != null) {
                    val now = Date()
                    val diff = now.time - date.time
                    val minute = 60 * 1000L
                    val hour = 60 * minute
                    val day = 24 * hour
                    
                    when {
                        diff < minute -> "Just now"
                        diff < hour -> "${diff / minute}m ago"
                        diff < day -> {
                            val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
                            timeFormat.format(date)
                        }
                        else -> {
                            val dateFormat = SimpleDateFormat("MMM dd, h:mm a", Locale.getDefault())
                            dateFormat.format(date)
                        }
                    }
                } else {
                    dateTimeString
                }
            } catch (e: Exception) {
                dateTimeString
            }
        }

        /**
         * Static method to format published date for articles
         */
        fun formatPublishedDate(dateTimeString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
                val date = inputFormat.parse(dateTimeString)
                val outputFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                date?.let { outputFormat.format(it) } ?: dateTimeString
            } catch (e: Exception) {
                dateTimeString
            }
        }

        /**
         * Static method to format expected launch date for coming soon services
         */
        fun formatExpectedLaunchDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = inputFormat.parse(dateString)
                val outputFormat = SimpleDateFormat("MMM yyyy", Locale.getDefault())
                date?.let { outputFormat.format(it) } ?: dateString
            } catch (e: Exception) {
                dateString
            }
        }
    }
}