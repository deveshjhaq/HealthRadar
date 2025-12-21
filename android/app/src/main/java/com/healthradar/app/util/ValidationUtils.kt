package com.healthradar.app.util

import android.content.Context
import android.util.Patterns
import com.healthradar.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Comprehensive validation utilities for form inputs and data validation
 * Provides email, phone, file, and input sanitization validation
 */
@Singleton
class ValidationUtils @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        // Email validation patterns
        private val EMAIL_PATTERN = Patterns.EMAIL_ADDRESS
        
        // Phone number patterns for different countries
        private val PHONE_PATTERNS = mapOf(
            "IN" to Pattern.compile("^[+]?91[6-9]\\d{9}$|^[6-9]\\d{9}$"), // India
            "US" to Pattern.compile("^[+]?1[2-9]\\d{2}[2-9]\\d{2}\\d{4}$|^[2-9]\\d{2}[2-9]\\d{2}\\d{4}$"), // USA
            "GB" to Pattern.compile("^[+]?44[1-9]\\d{8,9}$|^0[1-9]\\d{8,9}$"), // UK
            "AU" to Pattern.compile("^[+]?61[2-478]\\d{8}$|^0[2-478]\\d{8}$"), // Australia
            "CA" to Pattern.compile("^[+]?1[2-9]\\d{2}[2-9]\\d{2}\\d{4}$|^[2-9]\\d{2}[2-9]\\d{2}\\d{4}$"), // Canada
            "DE" to Pattern.compile("^[+]?49[1-9]\\d{10,11}$|^0[1-9]\\d{10,11}$"), // Germany
            "FR" to Pattern.compile("^[+]?33[1-9]\\d{8}$|^0[1-9]\\d{8}$"), // France
            "ES" to Pattern.compile("^[+]?34[6-9]\\d{8}$|^[6-9]\\d{8}$"), // Spain
            "GENERIC" to Pattern.compile("^[+]?[1-9]\\d{1,14}$") // Generic international format
        )
        
        // File type validation
        private val ALLOWED_IMAGE_TYPES = setOf("jpg", "jpeg", "png", "webp")
        private val ALLOWED_DOCUMENT_TYPES = setOf("pdf", "doc", "docx")
        private val ALLOWED_ALL_TYPES = ALLOWED_IMAGE_TYPES + ALLOWED_DOCUMENT_TYPES
        
        // File size limits (in bytes)
        private const val MAX_IMAGE_SIZE = 10 * 1024 * 1024 // 10MB
        private const val MAX_DOCUMENT_SIZE = 20 * 1024 * 1024 // 20MB
        
        // Password requirements
        private const val MIN_PASSWORD_LENGTH = 8
        private const val MAX_PASSWORD_LENGTH = 128
        
        // Name requirements
        private const val MIN_NAME_LENGTH = 2
        private const val MAX_NAME_LENGTH = 50
        
        // OTP requirements
        private const val OTP_LENGTH = 6
        
        // Coordinate validation
        private const val MIN_LATITUDE = -90.0
        private const val MAX_LATITUDE = 90.0
        private const val MIN_LONGITUDE = -180.0
        private const val MAX_LONGITUDE = 180.0
    }

    /**
     * Validate email address format
     * @param email Email address to validate
     * @return ValidationResult with success/error message
     */
    fun validateEmail(email: String?): ValidationResult {
        return when {
            email.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            !EMAIL_PATTERN.matcher(email.trim()).matches() -> ValidationResult.Error(context.getString(R.string.invalid_email))
            email.trim().length > 254 -> ValidationResult.Error("Email address is too long")
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate phone number for different countries
     * @param phone Phone number to validate
     * @param countryCode Country code (default: IN for India)
     * @return ValidationResult with success/error message
     */
    fun validatePhone(phone: String?, countryCode: String = "IN"): ValidationResult {
        return when {
            phone.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            else -> {
                val cleanPhone = phone.trim().replace("\\s+".toRegex(), "")
                val pattern = PHONE_PATTERNS[countryCode] ?: PHONE_PATTERNS["GENERIC"]!!
                
                if (pattern.matcher(cleanPhone).matches()) {
                    ValidationResult.Success
                } else {
                    ValidationResult.Error(context.getString(R.string.invalid_phone))
                }
            }
        }
    }

    /**
     * Validate password strength
     * @param password Password to validate
     * @return ValidationResult with success/error message
     */
    fun validatePassword(password: String?): ValidationResult {
        return when {
            password.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            password.length < MIN_PASSWORD_LENGTH -> ValidationResult.Error(context.getString(R.string.password_too_short))
            password.length > MAX_PASSWORD_LENGTH -> ValidationResult.Error("Password is too long")
            !hasValidPasswordCharacters(password) -> ValidationResult.Error("Password contains invalid characters")
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate password confirmation
     * @param password Original password
     * @param confirmPassword Confirmation password
     * @return ValidationResult with success/error message
     */
    fun validatePasswordConfirmation(password: String?, confirmPassword: String?): ValidationResult {
        return when {
            confirmPassword.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            password != confirmPassword -> ValidationResult.Error(context.getString(R.string.passwords_dont_match))
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate name field
     * @param name Name to validate
     * @return ValidationResult with success/error message
     */
    fun validateName(name: String?): ValidationResult {
        return when {
            name.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            name.trim().length < MIN_NAME_LENGTH -> ValidationResult.Error("Name must be at least $MIN_NAME_LENGTH characters")
            name.trim().length > MAX_NAME_LENGTH -> ValidationResult.Error("Name must be less than $MAX_NAME_LENGTH characters")
            !hasValidNameCharacters(name.trim()) -> ValidationResult.Error("Name contains invalid characters")
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate OTP format
     * @param otp OTP to validate
     * @return ValidationResult with success/error message
     */
    fun validateOTP(otp: String?): ValidationResult {
        return when {
            otp.isNullOrBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            otp.length != OTP_LENGTH -> ValidationResult.Error("OTP must be $OTP_LENGTH digits")
            !otp.matches(Regex("^\\d{$OTP_LENGTH}$")) -> ValidationResult.Error(context.getString(R.string.invalid_otp))
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate file type and size
     * @param fileName File name with extension
     * @param fileSize File size in bytes
     * @param allowedTypes Set of allowed file types (default: all supported types)
     * @return ValidationResult with success/error message
     */
    fun validateFile(
        fileName: String?,
        fileSize: Long,
        allowedTypes: Set<String> = ALLOWED_ALL_TYPES
    ): ValidationResult {
        return when {
            fileName.isNullOrBlank() -> ValidationResult.Error("File name is required")
            else -> {
                val extension = getFileExtension(fileName).lowercase()
                when {
                    !allowedTypes.contains(extension) -> ValidationResult.Error(context.getString(R.string.invalid_file_type))
                    fileSize > getMaxFileSize(extension) -> ValidationResult.Error(context.getString(R.string.file_too_large))
                    fileSize <= 0 -> ValidationResult.Error("Invalid file size")
                    else -> ValidationResult.Success
                }
            }
        }
    }

    /**
     * Validate image file specifically
     * @param fileName Image file name
     * @param fileSize File size in bytes
     * @return ValidationResult with success/error message
     */
    fun validateImageFile(fileName: String?, fileSize: Long): ValidationResult {
        return validateFile(fileName, fileSize, ALLOWED_IMAGE_TYPES)
    }

    /**
     * Validate document file specifically
     * @param fileName Document file name
     * @param fileSize File size in bytes
     * @return ValidationResult with success/error message
     */
    fun validateDocumentFile(fileName: String?, fileSize: Long): ValidationResult {
        return validateFile(fileName, fileSize, ALLOWED_DOCUMENT_TYPES)
    }

    /**
     * Validate GPS coordinates
     * @param latitude Latitude value
     * @param longitude Longitude value
     * @return ValidationResult with success/error message
     */
    fun validateCoordinates(latitude: Double?, longitude: Double?): ValidationResult {
        return when {
            latitude == null -> ValidationResult.Error("Latitude is required")
            longitude == null -> ValidationResult.Error("Longitude is required")
            latitude < MIN_LATITUDE || latitude > MAX_LATITUDE -> ValidationResult.Error(context.getString(R.string.invalid_latitude))
            longitude < MIN_LONGITUDE || longitude > MAX_LONGITUDE -> ValidationResult.Error(context.getString(R.string.invalid_longitude))
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate required field
     * @param value Field value
     * @param fieldName Field name for error message
     * @return ValidationResult with success/error message
     */
    fun validateRequired(value: String?, fieldName: String = "Field"): ValidationResult {
        return when {
            value.isNullOrBlank() -> ValidationResult.Error("$fieldName is required")
            else -> ValidationResult.Success
        }
    }

    /**
     * Validate text length
     * @param text Text to validate
     * @param minLength Minimum length
     * @param maxLength Maximum length
     * @param fieldName Field name for error message
     * @return ValidationResult with success/error message
     */
    fun validateTextLength(
        text: String?,
        minLength: Int = 0,
        maxLength: Int = Int.MAX_VALUE,
        fieldName: String = "Field"
    ): ValidationResult {
        val trimmedText = text?.trim() ?: ""
        return when {
            trimmedText.length < minLength -> ValidationResult.Error("$fieldName must be at least $minLength characters")
            trimmedText.length > maxLength -> ValidationResult.Error("$fieldName must be less than $maxLength characters")
            else -> ValidationResult.Success
        }
    }

    /**
     * Sanitize input text by removing potentially harmful characters
     * @param input Input text to sanitize
     * @return Sanitized text
     */
    fun sanitizeInput(input: String?): String {
        if (input.isNullOrBlank()) return ""
        
        return input
            .trim()
            .replace(Regex("[<>\"'&]"), "") // Remove HTML/XML characters
            .replace(Regex("\\s+"), " ") // Replace multiple spaces with single space
            .take(1000) // Limit length to prevent abuse
    }

    /**
     * Sanitize HTML input by removing all HTML tags
     * @param input Input text that may contain HTML
     * @return Text with HTML tags removed
     */
    fun sanitizeHtml(input: String?): String {
        if (input.isNullOrBlank()) return ""
        
        return input
            .replace(Regex("<[^>]*>"), "") // Remove HTML tags
            .replace(Regex("&[a-zA-Z0-9#]+;"), "") // Remove HTML entities
            .trim()
    }

    /**
     * Validate and sanitize search query
     * @param query Search query to validate
     * @param maxLength Maximum allowed length
     * @return ValidationResult with sanitized query or error
     */
    fun validateSearchQuery(query: String?, maxLength: Int = 100): ValidationResult {
        val sanitized = sanitizeInput(query)
        return when {
            sanitized.isBlank() -> ValidationResult.Error("Search query cannot be empty")
            sanitized.length > maxLength -> ValidationResult.Error("Search query is too long")
            else -> ValidationResult.Success(sanitized)
        }
    }

    /**
     * Check if password has valid characters
     */
    private fun hasValidPasswordCharacters(password: String): Boolean {
        // Allow letters, numbers, and common special characters
        return password.matches(Regex("^[a-zA-Z0-9@#$%^&+=!?._-]+$"))
    }

    /**
     * Check if name has valid characters
     */
    private fun hasValidNameCharacters(name: String): Boolean {
        // Allow letters, spaces, hyphens, apostrophes, and dots
        return name.matches(Regex("^[a-zA-Z\\s\\-'.]+$"))
    }

    /**
     * Get file extension from filename
     */
    private fun getFileExtension(fileName: String): String {
        val lastDotIndex = fileName.lastIndexOf('.')
        return if (lastDotIndex > 0 && lastDotIndex < fileName.length - 1) {
            fileName.substring(lastDotIndex + 1)
        } else {
            ""
        }
    }

    /**
     * Get maximum file size based on file type
     */
    private fun getMaxFileSize(extension: String): Long {
        return if (ALLOWED_IMAGE_TYPES.contains(extension)) {
            MAX_IMAGE_SIZE.toLong()
        } else {
            MAX_DOCUMENT_SIZE.toLong()
        }
    }
}

/**
 * Validation result sealed class
 */
sealed class ValidationResult {
    object Success : ValidationResult()
    data class Error(val message: String) : ValidationResult()
    
    // Success with data (for sanitized input)
    data class Success(val data: String) : ValidationResult()
    
    val isValid: Boolean
        get() = this is Success
    
    val errorMessage: String?
        get() = if (this is Error) message else null
}

/**
 * Extension function to validate multiple fields
 */
fun List<ValidationResult>.combineResults(): ValidationResult {
    val errors = this.filterIsInstance<ValidationResult.Error>()
    return if (errors.isEmpty()) {
        ValidationResult.Success
    } else {
        ValidationResult.Error(errors.joinToString(", ") { it.message })
    }
}

/**
 * Extension function for easy validation chaining
 */
infix fun ValidationResult.and(other: ValidationResult): ValidationResult {
    return when {
        this is ValidationResult.Error -> this
        other is ValidationResult.Error -> other
        else -> ValidationResult.Success
    }
}