package com.healthradar.app.data.remote.dto

// Provider DTOs
data class ProviderDto(
    val id: String,
    val userId: String,
    val serviceType: String,
    val name: String,
    val specialty: String?,
    val experienceYears: Int?,
    val fees: Double?,
    val location: String,
    val address: String,
    val description: String?,
    val rating: Double,
    val status: String,
    val isVerified: Boolean
)

data class ServiceDto(
    val id: String,
    val providerId: String,
    val name: String,
    val description: String?,
    val price: Double?,
    val duration: Int?,
    val isActive: Boolean
)

data class BranchDto(
    val id: String,
    val providerId: String,
    val name: String,
    val address: String,
    val phone: String?,
    val email: String?,
    val latitude: Double?,
    val longitude: Double?,
    val isActive: Boolean
)

// Appointment DTOs
data class AppointmentDto(
    val id: String,
    val userId: String,
    val providerId: String,
    val serviceId: String?,
    val branchId: String?,
    val appointmentDate: String,
    val appointmentTime: String,
    val consultationType: String,
    val status: String,
    val notes: String?,
    val createdAt: String
)

data class CreateAppointmentRequest(
    val providerId: String,
    val serviceId: String?,
    val branchId: String?,
    val appointmentDate: String,
    val appointmentTime: String,
    val consultationType: String,
    val notes: String?
)

data class UpdateAppointmentRequest(
    val status: String?,
    val notes: String?
)

// Payment DTOs
data class PaymentOrderDto(
    val orderId: String,
    val paymentSessionId: String,
    val amount: Double,
    val customerName: String? = null,
    val customerEmail: String? = null,
    val customerPhone: String? = null,
    val createdAt: String? = null
)

data class CreatePaymentOrderRequest(
    val appointmentId: String,
    val amount: Double
)

data class VerifyPaymentRequest(
    val orderId: String,
    val transactionId: String
)

data class PaymentDto(
    val id: String,
    val orderId: String,
    val appointmentId: String,
    val amount: Double,
    val status: String,
    val transactionId: String?,
    val createdAt: String
)

// Document DTOs
data class DocumentDto(
    val id: String,
    val userId: String,
    val docType: String,
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long,
    val uploadedAt: String
)

data class UploadDocumentRequest(
    val docType: String,
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long
)

// Chat DTOs
data class ChatMessageDto(
    val id: String,
    val appointmentId: String,
    val senderId: String,
    val senderRole: String,
    val message: String,
    val createdAt: String
)

data class SendMessageRequest(
    val appointmentId: String,
    val message: String
)

// Notification DTOs
data class NotificationDto(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean,
    val createdAt: String
)

// Article DTOs
data class ArticleDto(
    val id: String,
    val title: String,
    val summary: String,
    val content: String,
    val authorId: String,
    val authorName: String,
    val authorType: String,
    val category: String,
    val imageUrl: String?,
    val tags: List<String>,
    val viewsCount: Int,
    val publishedAt: String?
)

// Review DTOs
data class ReviewDto(
    val id: String,
    val appointmentId: String,
    val providerId: String,
    val userId: String,
    val rating: Int,
    val comment: String?,
    val userName: String,
    val createdAt: String
)

data class SubmitReviewRequest(
    val appointmentId: String,
    val providerId: String,
    val rating: Int,
    val comment: String?
)

// Profile DTOs
data class UpdateProfileRequest(
    val name: String?,
    val email: String?,
    val phone: String?,
    val gender: String?,
    val bloodGroup: String?,
    val profilePhotoUrl: String?,
    val emergencyContact: String?
)

// Coming Soon DTOs
data class ComingSoonServiceDto(
    val id: String,
    val name: String,
    val description: String,
    val icon: String?,
    val expectedLaunchDate: String?,
    val isActive: Boolean
)

// Refund DTOs
data class RefundDto(
    val id: String,
    val appointmentId: String,
    val userId: String,
    val amount: Double,
    val reason: String,
    val status: String,
    val rejectionReason: String?,
    val createdAt: String
)

data class RefundRequest(
    val appointmentId: String,
    val reason: String
)
