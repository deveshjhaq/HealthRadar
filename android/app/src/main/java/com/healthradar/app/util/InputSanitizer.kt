package com.healthradar.app.util

import android.util.Log
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Input sanitization utilities to prevent security vulnerabilities
 * Provides protection against XSS, SQL injection, and other input-based attacks
 */
@Singleton
class InputSanitizer @Inject constructor() {
    
    companion object {
        private const val TAG = "InputSanitizer"
        
        // Patterns for detecting potentially malicious input
        private val SQL_INJECTION_PATTERNS = listOf(
            Pattern.compile("('|(\\-\\-)|(;)|(\\|)|(\\*)|(%))", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(union|select|insert|update|delete|drop|create|alter|exec|execute)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(script|javascript|vbscript|onload|onerror|onclick)", Pattern.CASE_INSENSITIVE)
        )
        
        private val XSS_PATTERNS = listOf(
            Pattern.compile("<[^>]*>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("on\\w+\\s*=", Pattern.CASE_INSENSITIVE)
        )
        
        // Characters to escape for HTML
        private val HTML_ESCAPE_MAP = mapOf(
            "&" to "&amp;",
            "<" to "&lt;",
            ">" to "&gt;",
            "\"" to "&quot;",
            "'" to "&#x27;",
            "/" to "&#x2F;"
        )
        
        // Characters to remove or replace
        private val DANGEROUS_CHARS = setOf(
            '\u0000', '\u0001', '\u0002', '\u0003', '\u0004', '\u0005', '\u0006', '\u0007',
            '\u0008', '\u000B', '\u000C', '\u000E', '\u000F', '\u0010', '\u0011', '\u0012',
            '\u0013', '\u0014', '\u0015', '\u0016', '\u0017', '\u0018', '\u0019', '\u001A',
            '\u001B', '\u001C', '\u001D', '\u001E', '\u001F', '\u007F'
        )
    }

    /**
     * Sanitize general text input
     * @param input Raw input text
     * @param maxLength Maximum allowed length
     * @return Sanitized text
     */
    fun sanitizeText(input: String?, maxLength: Int = 1000): String {
        if (input.isNullOrBlank()) return ""
        
        return input
            .trim()
            .take(maxLength)
            .filter { it !in DANGEROUS_CHARS }
            .replace(Regex("\\s+"), " ") // Normalize whitespace
            .let { removeSuspiciousPatterns(it) }
    }

    /**
     * Sanitize HTML content by escaping dangerous characters
     * @param input HTML content to sanitize
     * @return HTML-escaped content
     */
    fun sanitizeHtml(input: String?): String {
        if (input.isNullOrBlank()) return ""
        
        var sanitized = input
        HTML_ESCAPE_MAP.forEach { (char, escape) ->
            sanitized = sanitized.replace(char, escape)
        }
        
        return sanitized
    }

    /**
     * Sanitize input for database queries (basic protection)
     * @param input Input that will be used in database queries
     * @return Sanitized input safe for database use
     */
    fun sanitizeForDatabase(input: String?): String {
        if (input.isNullOrBlank()) return ""
        
        return input
            .trim()
            .replace("'", "''") // Escape single quotes
            .replace("\"", "\\\"") // Escape double quotes
            .replace("\\", "\\\\") // Escape backslashes
            .let { removeSqlInjectionPatterns(it) }
    }

    /**
     * Sanitize search query input
     * @param query Search query to sanitize
     * @param maxLength Maximum query length
     * @return Sanitized search query
     */
    fun sanitizeSearchQuery(query: String?, maxLength: Int = 100): String {
        if (query.isNullOrBlank()) return ""
        
        return query
            .trim()
            .take(maxLength)
            .replace(Regex("[<>\"'&%]"), "") // Remove potentially dangerous characters
            .replace(Regex("\\s+"), " ") // Normalize spaces
            .replace(Regex("^[\\s\\-_]+|[\\s\\-_]+$"), "") // Remove leading/trailing special chars
    }

    /**
     * Sanitize email input
     * @param email Email address to sanitize
     * @return Sanitized email address
     */
    fun sanitizeEmail(email: String?): String {
        if (email.isNullOrBlank()) return ""
        
        return email
            .trim()
            .lowercase()
            .take(254) // RFC 5321 limit
            .filter { it.isLetterOrDigit() || it in "@.-_+" }
    }

    /**
     * Sanitize phone number input
     * @param phone Phone number to sanitize
     * @return Sanitized phone number
     */
    fun sanitizePhoneNumber(phone: String?): String {
        if (phone.isNullOrBlank()) return ""
        
        return phone
            .trim()
            .filter { it.isDigit() || it in "+()-. " }
            .replace(Regex("\\s+"), "") // Remove all spaces
            .take(20) // Reasonable phone number length limit
    }

    /**
     * Sanitize name input
     * @param name Name to sanitize
     * @return Sanitized name
     */
    fun sanitizeName(name: String?): String {
        if (name.isNullOrBlank()) return ""
        
        return name
            .trim()
            .take(50)
            .filter { it.isLetter() || it in " .-'" }
            .replace(Regex("\\s+"), " ") // Normalize spaces
            .replace(Regex("^[\\s\\-'.]+|[\\s\\-'.]+$"), "") // Remove leading/trailing special chars
    }

    /**
     * Sanitize URL input
     * @param url URL to sanitize
     * @return Sanitized URL or empty string if invalid
     */
    fun sanitizeUrl(url: String?): String {
        if (url.isNullOrBlank()) return ""
        
        val trimmed = url.trim()
        
        // Check for dangerous protocols
        val dangerousProtocols = listOf("javascript:", "vbscript:", "data:", "file:")
        if (dangerousProtocols.any { trimmed.startsWith(it, ignoreCase = true) }) {
            Log.w(TAG, "Dangerous protocol detected in URL: $url")
            return ""
        }
        
        return try {
            // Basic URL validation and encoding
            if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                URLEncoder.encode(trimmed, StandardCharsets.UTF_8.toString())
                    .replace("%3A", ":")
                    .replace("%2F", "/")
                    .take(2048) // Reasonable URL length limit
            } else {
                ""
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to sanitize URL: $url", e)
            ""
        }
    }

    /**
     * Sanitize file name input
     * @param fileName File name to sanitize
     * @return Sanitized file name
     */
    fun sanitizeFileName(fileName: String?): String {
        if (fileName.isNullOrBlank()) return ""
        
        return fileName
            .trim()
            .replace(Regex("[<>:\"/\\\\|?*]"), "") // Remove invalid file name characters
            .replace(Regex("\\s+"), "_") // Replace spaces with underscores
            .take(255) // File system limit
            .let { name ->
                // Remove reserved names
                val reservedNames = setOf("CON", "PRN", "AUX", "NUL", "COM1", "COM2", "COM3", "COM4", "COM5", "COM6", "COM7", "COM8", "COM9", "LPT1", "LPT2", "LPT3", "LPT4", "LPT5", "LPT6", "LPT7", "LPT8", "LPT9")
                if (name.uppercase() in reservedNames) {
                    "file_$name"
                } else {
                    name
                }
            }
    }

    /**
     * Sanitize numeric input
     * @param input Numeric input as string
     * @param allowDecimal Whether to allow decimal points
     * @param allowNegative Whether to allow negative numbers
     * @return Sanitized numeric string
     */
    fun sanitizeNumeric(
        input: String?,
        allowDecimal: Boolean = true,
        allowNegative: Boolean = true
    ): String {
        if (input.isNullOrBlank()) return ""
        
        val allowedChars = buildString {
            append("0123456789")
            if (allowDecimal) append(".")
            if (allowNegative) append("-")
        }
        
        return input
            .trim()
            .filter { it in allowedChars }
            .take(20) // Reasonable numeric length limit
    }

    /**
     * Check if input contains suspicious patterns
     * @param input Input to check
     * @return true if suspicious patterns are detected
     */
    fun containsSuspiciousPatterns(input: String?): Boolean {
        if (input.isNullOrBlank()) return false
        
        return SQL_INJECTION_PATTERNS.any { it.matcher(input).find() } ||
               XSS_PATTERNS.any { it.matcher(input).find() }
    }

    /**
     * Remove suspicious SQL injection patterns
     */
    private fun removeSqlInjectionPatterns(input: String): String {
        var sanitized = input
        SQL_INJECTION_PATTERNS.forEach { pattern ->
            sanitized = pattern.matcher(sanitized).replaceAll("")
        }
        return sanitized
    }

    /**
     * Remove suspicious patterns from input
     */
    private fun removeSuspiciousPatterns(input: String): String {
        var sanitized = input
        
        // Remove potential XSS patterns
        XSS_PATTERNS.forEach { pattern ->
            sanitized = pattern.matcher(sanitized).replaceAll("")
        }
        
        // Remove potential SQL injection patterns
        sanitized = removeSqlInjectionPatterns(sanitized)
        
        return sanitized
    }

    /**
     * Validate that input doesn't exceed reasonable limits
     * @param input Input to validate
     * @param maxLength Maximum allowed length
     * @param fieldName Field name for logging
     * @return true if input is within limits
     */
    fun validateInputLimits(input: String?, maxLength: Int, fieldName: String = "input"): Boolean {
        if (input == null) return true
        
        if (input.length > maxLength) {
            Log.w(TAG, "Input too long for field $fieldName: ${input.length} > $maxLength")
            return false
        }
        
        if (containsSuspiciousPatterns(input)) {
            Log.w(TAG, "Suspicious patterns detected in field $fieldName")
            return false
        }
        
        return true
    }

    /**
     * Sanitize and validate input in one step
     * @param input Raw input
     * @param maxLength Maximum length
     * @param fieldName Field name for logging
     * @return Sanitized input or null if validation fails
     */
    fun sanitizeAndValidate(
        input: String?,
        maxLength: Int = 1000,
        fieldName: String = "input"
    ): String? {
        if (input.isNullOrBlank()) return null
        
        val sanitized = sanitizeText(input, maxLength)
        
        return if (validateInputLimits(sanitized, maxLength, fieldName)) {
            sanitized
        } else {
            null
        }
    }
}