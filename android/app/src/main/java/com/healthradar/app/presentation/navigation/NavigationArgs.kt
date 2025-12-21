package com.healthradar.app.presentation.navigation

import androidx.lifecycle.SavedStateHandle

/**
 * Type-safe argument handling for navigation
 */

/**
 * Navigation argument keys
 */
object NavArgs {
    const val PROVIDER_ID = "providerId"
    const val APPOINTMENT_ID = "appointmentId"
    const val DOCUMENT_ID = "documentId"
    const val ARTICLE_ID = "articleId"
    const val PHONE = "phone"
}

/**
 * Navigation result keys
 */
object NavResults {
    const val PAYMENT_SUCCESS = "payment_success"
    const val REVIEW_SUBMITTED = "review_submitted"
    const val PROFILE_UPDATED = "profile_updated"
    const val REFUND_REQUESTED = "refund_requested"
    const val APPOINTMENT_BOOKED = "appointment_booked"
    const val DOCUMENT_UPLOADED = "document_uploaded"
}

/**
 * Extension functions for SavedStateHandle to get navigation arguments safely
 */

/**
 * Get provider ID from navigation arguments
 */
fun SavedStateHandle.getProviderId(): String {
    return get<String>(NavArgs.PROVIDER_ID) ?: ""
}

/**
 * Get appointment ID from navigation arguments
 */
fun SavedStateHandle.getAppointmentId(): String {
    return get<String>(NavArgs.APPOINTMENT_ID) ?: ""
}

/**
 * Get document ID from navigation arguments
 */
fun SavedStateHandle.getDocumentId(): String {
    return get<String>(NavArgs.DOCUMENT_ID) ?: ""
}

/**
 * Get article ID from navigation arguments
 */
fun SavedStateHandle.getArticleId(): String {
    return get<String>(NavArgs.ARTICLE_ID) ?: ""
}

/**
 * Get phone number from navigation arguments
 */
fun SavedStateHandle.getPhone(): String {
    return get<String>(NavArgs.PHONE) ?: ""
}

/**
 * Data classes for complex navigation arguments
 */

/**
 * Arguments for booking screen
 */
data class BookingArgs(
    val providerId: String,
    val serviceId: String? = null,
    val branchId: String? = null
)

/**
 * Arguments for payment screen
 */
data class PaymentArgs(
    val appointmentId: String,
    val amount: Double,
    val currency: String = "INR"
)

/**
 * Arguments for chat screen
 */
data class ChatArgs(
    val appointmentId: String,
    val providerName: String? = null
)

/**
 * Arguments for video call screen
 */
data class VideoCallArgs(
    val appointmentId: String,
    val roomId: String? = null,
    val token: String? = null
)

/**
 * Arguments for document viewer screen
 */
data class DocumentViewerArgs(
    val documentId: String,
    val documentUrl: String? = null,
    val documentType: String? = null
)

/**
 * Arguments for write review screen
 */
data class WriteReviewArgs(
    val appointmentId: String,
    val providerId: String,
    val providerName: String? = null
)

/**
 * Arguments for refund request screen
 */
data class RefundRequestArgs(
    val appointmentId: String,
    val amount: Double,
    val paymentId: String
)

/**
 * Navigation result data classes
 */

/**
 * Result from payment screen
 */
data class PaymentResult(
    val success: Boolean,
    val transactionId: String? = null,
    val errorMessage: String? = null
)

/**
 * Result from review submission
 */
data class ReviewResult(
    val success: Boolean,
    val rating: Int? = null,
    val comment: String? = null
)

/**
 * Result from profile update
 */
data class ProfileUpdateResult(
    val success: Boolean,
    val updatedFields: List<String> = emptyList()
)

/**
 * Result from appointment booking
 */
data class AppointmentBookingResult(
    val success: Boolean,
    val appointmentId: String? = null,
    val appointmentDate: String? = null,
    val appointmentTime: String? = null
)

/**
 * Result from document upload
 */
data class DocumentUploadResult(
    val success: Boolean,
    val documentId: String? = null,
    val documentUrl: String? = null,
    val documentType: String? = null
)

/**
 * Result from refund request
 */
data class RefundRequestResult(
    val success: Boolean,
    val refundId: String? = null,
    val estimatedProcessingTime: String? = null
)