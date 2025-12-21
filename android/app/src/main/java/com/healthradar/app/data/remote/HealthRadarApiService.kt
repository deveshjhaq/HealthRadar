package com.healthradar.app.data.remote

import com.healthradar.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface HealthRadarApiService {
    
    // Authentication endpoints
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
    
    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<VerifyOtpResponse>
    
    @POST("auth/send-otp")
    suspend fun sendOtp(@Body request: SendOtpRequest): Response<SendOtpResponse>
    
    @POST("auth/logout")
    suspend fun logout(): Response<Unit>
    
    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>
    
    // Provider endpoints
    @GET("providers/search")
    suspend fun searchProviders(
        @Query("service_type") serviceType: String?,
        @Query("location") location: String?,
        @Query("specialty") specialty: String?,
        @Query("name") name: String?,
        @Query("latitude") latitude: Double?,
        @Query("longitude") longitude: Double?,
        @Query("radius") radius: Double?
    ): Response<List<ProviderDto>>
    
    @GET("providers/{id}")
    suspend fun getProviderById(@Path("id") providerId: String): Response<ProviderDto>
    
    @GET("providers/{id}/services")
    suspend fun getProviderServices(@Path("id") providerId: String): Response<List<ServiceDto>>
    
    @GET("providers/{id}/branches")
    suspend fun getProviderBranches(@Path("id") providerId: String): Response<List<BranchDto>>
    
    // Appointment endpoints
    @POST("appointments")
    suspend fun createAppointment(@Body request: CreateAppointmentRequest): Response<AppointmentDto>
    
    @GET("appointments")
    suspend fun getAppointments(): Response<List<AppointmentDto>>
    
    @GET("appointments/{id}")
    suspend fun getAppointmentById(@Path("id") appointmentId: String): Response<AppointmentDto>
    
    @PUT("appointments/{id}")
    suspend fun updateAppointment(
        @Path("id") appointmentId: String,
        @Body request: UpdateAppointmentRequest
    ): Response<AppointmentDto>
    
    @DELETE("appointments/{id}")
    suspend fun cancelAppointment(@Path("id") appointmentId: String): Response<Unit>
    
    // Payment endpoints
    @POST("payments/create-order")
    suspend fun createPaymentOrder(@Body request: CreatePaymentOrderRequest): Response<PaymentOrderDto>
    
    @POST("payments/verify")
    suspend fun verifyPayment(@Body request: VerifyPaymentRequest): Response<PaymentDto>
    
    @GET("payments")
    suspend fun getPayments(): Response<List<PaymentDto>>
    
    // Medical records endpoints
    @GET("medical-records")
    suspend fun getMedicalRecords(): Response<List<DocumentDto>>
    
    @POST("medical-records/upload")
    suspend fun uploadDocument(@Body request: UploadDocumentRequest): Response<DocumentDto>
    
    @DELETE("medical-records/{id}")
    suspend fun deleteDocument(@Path("id") documentId: String): Response<Unit>
    
    // Chat endpoints
    @GET("chat/{appointmentId}")
    suspend fun getChatMessages(@Path("appointmentId") appointmentId: String): Response<List<ChatMessageDto>>
    
    @POST("chat")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<ChatMessageDto>
    
    // Notification endpoints
    @GET("notifications")
    suspend fun getNotifications(): Response<List<NotificationDto>>
    
    @PUT("notifications/{id}/read")
    suspend fun markNotificationAsRead(@Path("id") notificationId: String): Response<Unit>
    
    // Article endpoints
    @GET("articles")
    suspend fun getArticles(@Query("category") category: String?): Response<List<ArticleDto>>
    
    @GET("articles/{id}")
    suspend fun getArticleById(@Path("id") articleId: String): Response<ArticleDto>
    
    @POST("articles/{id}/view")
    suspend fun incrementArticleView(@Path("id") articleId: String): Response<Unit>
    
    // Review endpoints
    @POST("reviews")
    suspend fun submitReview(@Body request: SubmitReviewRequest): Response<ReviewDto>
    
    @GET("reviews/provider/{providerId}")
    suspend fun getProviderReviews(@Path("providerId") providerId: String): Response<List<ReviewDto>>
    
    // Profile endpoints
    @GET("profile")
    suspend fun getProfile(): Response<UserDto>
    
    @PUT("profile")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): Response<UserDto>
    
    // Coming soon services
    @GET("coming-soon")
    suspend fun getComingSoonServices(): Response<List<ComingSoonServiceDto>>
    
    @POST("coming-soon/{id}/interest")
    suspend fun expressInterest(@Path("id") serviceId: String): Response<Unit>
    
    // Refund endpoints
    @POST("refunds")
    suspend fun requestRefund(@Body request: RefundRequest): Response<RefundDto>
    
    @GET("refunds")
    suspend fun getRefunds(): Response<List<RefundDto>>
    
    // FCM token endpoint
    @PUT("auth/fcm-token")
    suspend fun updateFcmToken(@Body request: Map<String, String>): Response<Unit>
}
