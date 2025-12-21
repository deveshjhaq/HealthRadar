package com.healthradar.app.util

import android.content.Context
import com.healthradar.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Comprehensive form validator that combines validation and sanitization
 * Provides high-level validation methods for common form scenarios
 */
@Singleton
class FormValidator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val validationUtils: ValidationUtils,
    private val inputSanitizer: InputSanitizer
) {

    /**
     * Validate login form
     * @param email Email address
     * @param password Password
     * @return FormValidationResult with all validation results
     */
    fun validateLoginForm(email: String?, password: String?): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedEmail = inputSanitizer.sanitizeEmail(email)
        val sanitizedPassword = inputSanitizer.sanitizeText(password, 128)
        
        // Validate email
        results["email"] = validationUtils.validateEmail(sanitizedEmail)
        
        // Validate password (basic validation for login)
        results["password"] = when {
            sanitizedPassword.isBlank() -> ValidationResult.Error(context.getString(R.string.field_required))
            else -> ValidationResult.Success
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "email" to sanitizedEmail,
                "password" to sanitizedPassword
            )
        )
    }

    /**
     * Validate registration form
     * @param email Email address
     * @param password Password
     * @param confirmPassword Password confirmation
     * @param name Full name
     * @param phone Phone number
     * @return FormValidationResult with all validation results
     */
    fun validateRegistrationForm(
        email: String?,
        password: String?,
        confirmPassword: String?,
        name: String?,
        phone: String?
    ): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedEmail = inputSanitizer.sanitizeEmail(email)
        val sanitizedPassword = inputSanitizer.sanitizeText(password, 128)
        val sanitizedConfirmPassword = inputSanitizer.sanitizeText(confirmPassword, 128)
        val sanitizedName = inputSanitizer.sanitizeName(name)
        val sanitizedPhone = inputSanitizer.sanitizePhoneNumber(phone)
        
        // Validate all fields
        results["email"] = validationUtils.validateEmail(sanitizedEmail)
        results["password"] = validationUtils.validatePassword(sanitizedPassword)
        results["confirmPassword"] = validationUtils.validatePasswordConfirmation(sanitizedPassword, sanitizedConfirmPassword)
        results["name"] = validationUtils.validateName(sanitizedName)
        results["phone"] = validationUtils.validatePhone(sanitizedPhone)
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "email" to sanitizedEmail,
                "password" to sanitizedPassword,
                "confirmPassword" to sanitizedConfirmPassword,
                "name" to sanitizedName,
                "phone" to sanitizedPhone
            )
        )
    }

    /**
     * Validate OTP form
     * @param otp OTP code
     * @param phone Phone number (for context)
     * @return FormValidationResult with validation results
     */
    fun validateOTPForm(otp: String?, phone: String?): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedOTP = inputSanitizer.sanitizeNumeric(otp, allowDecimal = false, allowNegative = false)
        val sanitizedPhone = inputSanitizer.sanitizePhoneNumber(phone)
        
        // Validate OTP
        results["otp"] = validationUtils.validateOTP(sanitizedOTP)
        
        // Validate phone (if provided)
        if (!phone.isNullOrBlank()) {
            results["phone"] = validationUtils.validatePhone(sanitizedPhone)
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "otp" to sanitizedOTP,
                "phone" to sanitizedPhone
            )
        )
    }

    /**
     * Validate profile update form
     * @param name Full name
     * @param email Email address
     * @param phone Phone number
     * @param gender Gender
     * @param bloodGroup Blood group
     * @param emergencyContact Emergency contact
     * @return FormValidationResult with validation results
     */
    fun validateProfileForm(
        name: String?,
        email: String?,
        phone: String?,
        gender: String? = null,
        bloodGroup: String? = null,
        emergencyContact: String? = null
    ): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedName = inputSanitizer.sanitizeName(name)
        val sanitizedEmail = inputSanitizer.sanitizeEmail(email)
        val sanitizedPhone = inputSanitizer.sanitizePhoneNumber(phone)
        val sanitizedGender = inputSanitizer.sanitizeText(gender, 20)
        val sanitizedBloodGroup = inputSanitizer.sanitizeText(bloodGroup, 10)
        val sanitizedEmergencyContact = inputSanitizer.sanitizePhoneNumber(emergencyContact)
        
        // Validate required fields
        results["name"] = validationUtils.validateName(sanitizedName)
        results["email"] = validationUtils.validateEmail(sanitizedEmail)
        results["phone"] = validationUtils.validatePhone(sanitizedPhone)
        
        // Validate optional fields
        if (!gender.isNullOrBlank()) {
            results["gender"] = validationUtils.validateRequired(sanitizedGender, "Gender")
        }
        
        if (!bloodGroup.isNullOrBlank()) {
            results["bloodGroup"] = validationUtils.validateRequired(sanitizedBloodGroup, "Blood Group")
        }
        
        if (!emergencyContact.isNullOrBlank()) {
            results["emergencyContact"] = validationUtils.validatePhone(sanitizedEmergencyContact)
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "name" to sanitizedName,
                "email" to sanitizedEmail,
                "phone" to sanitizedPhone,
                "gender" to sanitizedGender,
                "bloodGroup" to sanitizedBloodGroup,
                "emergencyContact" to sanitizedEmergencyContact
            )
        )
    }

    /**
     * Validate appointment booking form
     * @param serviceId Service ID
     * @param date Appointment date
     * @param time Appointment time
     * @param consultationType Consultation type (in-person/video)
     * @param notes Optional notes
     * @param branchId Branch ID (optional)
     * @return FormValidationResult with validation results
     */
    fun validateAppointmentForm(
        serviceId: String?,
        date: String?,
        time: String?,
        consultationType: String?,
        notes: String? = null,
        branchId: String? = null
    ): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedServiceId = inputSanitizer.sanitizeText(serviceId, 50)
        val sanitizedDate = inputSanitizer.sanitizeText(date, 20)
        val sanitizedTime = inputSanitizer.sanitizeText(time, 20)
        val sanitizedConsultationType = inputSanitizer.sanitizeText(consultationType, 20)
        val sanitizedNotes = inputSanitizer.sanitizeText(notes, 500)
        val sanitizedBranchId = inputSanitizer.sanitizeText(branchId, 50)
        
        // Validate required fields
        results["serviceId"] = validationUtils.validateRequired(sanitizedServiceId, "Service")
        results["date"] = validationUtils.validateRequired(sanitizedDate, "Date")
        results["time"] = validationUtils.validateRequired(sanitizedTime, "Time")
        
        // Validate consultation type
        results["consultationType"] = when {
            sanitizedConsultationType.isBlank() -> ValidationResult.Error("Consultation type is required")
            sanitizedConsultationType !in listOf("in-person", "video") -> ValidationResult.Error("Invalid consultation type")
            else -> ValidationResult.Success
        }
        
        // Validate optional notes
        if (!notes.isNullOrBlank()) {
            results["notes"] = validationUtils.validateTextLength(sanitizedNotes, 0, 500, "Notes")
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "serviceId" to sanitizedServiceId,
                "date" to sanitizedDate,
                "time" to sanitizedTime,
                "consultationType" to sanitizedConsultationType,
                "notes" to sanitizedNotes,
                "branchId" to sanitizedBranchId
            )
        )
    }

    /**
     * Validate search form
     * @param query Search query
     * @param serviceType Service type filter
     * @param location Location filter
     * @param specialty Specialty filter
     * @return FormValidationResult with validation results
     */
    fun validateSearchForm(
        query: String?,
        serviceType: String? = null,
        location: String? = null,
        specialty: String? = null
    ): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize inputs
        val sanitizedQuery = inputSanitizer.sanitizeSearchQuery(query, 100)
        val sanitizedServiceType = inputSanitizer.sanitizeText(serviceType, 50)
        val sanitizedLocation = inputSanitizer.sanitizeText(location, 100)
        val sanitizedSpecialty = inputSanitizer.sanitizeText(specialty, 50)
        
        // Validate search query (at least one field should be provided)
        val hasQuery = sanitizedQuery.isNotBlank()
        val hasFilters = sanitizedServiceType.isNotBlank() || 
                        sanitizedLocation.isNotBlank() || 
                        sanitizedSpecialty.isNotBlank()
        
        if (!hasQuery && !hasFilters) {
            results["query"] = ValidationResult.Error("Please enter a search term or select filters")
        } else {
            results["query"] = ValidationResult.Success
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "query" to sanitizedQuery,
                "serviceType" to sanitizedServiceType,
                "location" to sanitizedLocation,
                "specialty" to sanitizedSpecialty
            )
        )
    }

    /**
     * Validate file upload form
     * @param fileName File name
     * @param fileSize File size in bytes
     * @param fileType Expected file type (image/document)
     * @return FormValidationResult with validation results
     */
    fun validateFileUploadForm(
        fileName: String?,
        fileSize: Long,
        fileType: FileType = FileType.ANY
    ): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize file name
        val sanitizedFileName = inputSanitizer.sanitizeFileName(fileName)
        
        // Validate file
        results["file"] = when (fileType) {
            FileType.IMAGE -> validationUtils.validateImageFile(sanitizedFileName, fileSize)
            FileType.DOCUMENT -> validationUtils.validateDocumentFile(sanitizedFileName, fileSize)
            FileType.ANY -> validationUtils.validateFile(sanitizedFileName, fileSize)
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "fileName" to sanitizedFileName
            )
        )
    }

    /**
     * Validate review form
     * @param rating Rating (1-5)
     * @param comment Review comment (optional)
     * @return FormValidationResult with validation results
     */
    fun validateReviewForm(rating: Int?, comment: String? = null): FormValidationResult {
        val results = mutableMapOf<String, ValidationResult>()
        
        // Sanitize comment
        val sanitizedComment = inputSanitizer.sanitizeText(comment, 1000)
        
        // Validate rating
        results["rating"] = when {
            rating == null -> ValidationResult.Error("Rating is required")
            rating < 1 || rating > 5 -> ValidationResult.Error("Rating must be between 1 and 5")
            else -> ValidationResult.Success
        }
        
        // Validate optional comment
        if (!comment.isNullOrBlank()) {
            results["comment"] = validationUtils.validateTextLength(sanitizedComment, 0, 1000, "Comment")
        }
        
        return FormValidationResult(
            results = results,
            sanitizedData = mapOf(
                "rating" to rating?.toString() ?: "",
                "comment" to sanitizedComment
            )
        )
    }
}

/**
 * Form validation result containing all field validations and sanitized data
 */
data class FormValidationResult(
    val results: Map<String, ValidationResult>,
    val sanitizedData: Map<String, String>
) {
    val isValid: Boolean
        get() = results.values.all { it.isValid }
    
    val errors: Map<String, String>
        get() = results.filterValues { !it.isValid }
            .mapValues { it.value.errorMessage ?: "Invalid input" }
    
    fun getError(field: String): String? = errors[field]
    
    fun getSanitizedValue(field: String): String = sanitizedData[field] ?: ""
}

/**
 * File type enumeration for validation
 */
enum class FileType {
    IMAGE,
    DOCUMENT,
    ANY
}