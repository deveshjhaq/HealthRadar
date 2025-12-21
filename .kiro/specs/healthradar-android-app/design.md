# Design Document - HealthRadar Android App

## Overview

The HealthRadar Android App is a native mobile application built using Kotlin and Jetpack Compose that provides patients with comprehensive access to healthcare services. The app follows modern Android development best practices including MVVM architecture, Jetpack libraries, and Material Design 3. It integrates with the existing HealthRadar FastAPI backend and provides offline-first capabilities for critical features.

The app is designed for Android 8.0 (API 26) and above, targeting the latest Android 14 (API 34). It uses Retrofit for network communication, Room for local database, Hilt for dependency injection, and Coil for image loading.

## Architecture

### MVVM Architecture Pattern

The app follows the Model-View-ViewModel (MVVM) architecture pattern recommended by Google:

- **Model**: Data layer including API services, database DAOs, and repositories
- **View**: UI layer built with Jetpack Compose
- **ViewModel**: Business logic and state management using StateFlow and SharedFlow

### Layer Structure

```
app/
├── data/
│   ├── remote/          # API services and DTOs
│   ├── local/           # Room database and DAOs
│   ├── repository/      # Repository implementations
│   └── model/           # Data models
├── domain/
│   ├── usecase/         # Business logic use cases
│   └── repository/      # Repository interfaces
├── presentation/
│   ├── screens/         # Compose screens
│   ├── components/      # Reusable UI components
│   ├── viewmodel/       # ViewModels
│   └── navigation/      # Navigation graph
└── di/                  # Dependency injection modules
```

## Components and Interfaces

### 1. Network Layer

**API Service Interface**

- **HealthRadarApiService**: Retrofit interface defining all API endpoints
  - Authentication endpoints (login, register, OTP)
  - Provider search and profile endpoints
  - Appointment booking and management endpoints
  - Payment integration endpoints
  - Medical records endpoints
  - Chat messaging endpoints
  - Notifications endpoints
  - Articles and coming soon services endpoints

**Network Configuration**
- Base URL configured from BuildConfig
- OkHttp client with interceptors for authentication, logging, and error handling
- JWT token automatically added to Authorization header
- Automatic token refresh on 401 responses
- Network timeout: 30 seconds for standard requests, 60 seconds for file uploads

### 2. Local Database Layer

**Room Database Entities**
- **UserEntity**: Cached user profile data
- **AppointmentEntity**: Offline appointment history
- **ProviderEntity**: Cached provider information
- **DocumentEntity**: Medical document metadata
- **NotificationEntity**: Notification history
- **ArticleEntity**: Cached articles for offline reading

**DAOs (Data Access Objects)**
- **UserDao**: CRUD operations for user data
- **AppointmentDao**: Query appointments with filters
- **ProviderDao**: Search and filter providers
- **DocumentDao**: Manage document metadata
- **NotificationDao**: Notification management
- **ArticleDao**: Article caching and search

### 3. Repository Layer

**Repository Pattern**
Each repository provides a single source of truth by coordinating between remote API and local database:

- **AuthRepository**: Authentication, registration, OTP verification
- **ProviderRepository**: Provider search, profile fetching, caching
- **AppointmentRepository**: Booking, management, offline sync
- **PaymentRepository**: Payment order creation, status tracking
- **MedicalRecordRepository**: Document upload, retrieval, sharing
- **ChatRepository**: Message sending, real-time updates
- **NotificationRepository**: Push notification handling, local storage
- **ArticleRepository**: Article fetching, caching, search
- **ProfileRepository**: User profile management, photo upload

### 4. Use Case Layer

**Single Responsibility Use Cases**
- **LoginUseCase**: Validate credentials and authenticate user
- **RegisterUserUseCase**: Create new user account with validation
- **SearchProvidersUseCase**: Search with filters and location
- **BookAppointmentUseCase**: Validate and create appointment
- **ProcessPaymentUseCase**: Handle payment flow
- **UploadDocumentUseCase**: Validate and upload medical documents
- **SendMessageUseCase**: Send chat messages with validation
- **SubmitReviewUseCase**: Validate and submit provider reviews
- **RequestRefundUseCase**: Create refund request with validation

### 5. Presentation Layer

**Jetpack Compose Screens**
- **SplashScreen**: App initialization and auth check
- **OnboardingScreen**: First-time user introduction
- **LoginScreen**: Email/password authentication
- **RegisterScreen**: User registration with OTP
- **HomeScreen**: Dashboard with quick actions
- **SearchScreen**: Provider search with filters
- **ProviderProfileScreen**: Detailed provider information
- **BookingScreen**: Appointment booking flow
- **PaymentScreen**: Cashfree payment integration
- **AppointmentsScreen**: List of all appointments
- **AppointmentDetailScreen**: Single appointment details with chat
- **VideoCallScreen**: Jitsi Meet or ZegoCloud integration
- **MedicalRecordsScreen**: Document management
- **ProfileScreen**: User profile and settings
- **NotificationsScreen**: Notification center
- **ArticlesScreen**: Health articles list
- **ArticleDetailScreen**: Single article view
- **ComingSoonScreen**: Upcoming services

**Reusable Components**
- **ProviderCard**: Provider list item
- **AppointmentCard**: Appointment list item
- **ServiceCard**: Service selection item
- **TimeSlotPicker**: Time slot selection
- **DatePicker**: Date selection calendar
- **ChatBubble**: Chat message item
- **DocumentCard**: Medical document item
- **ReviewCard**: Review display item
- **LoadingIndicator**: Loading states
- **ErrorView**: Error display with retry
- **EmptyView**: Empty state displays

### 6. Navigation

**Navigation Graph**
- Single activity architecture with Jetpack Navigation Compose
- Bottom navigation for main sections (Home, Appointments, Records, Profile)
- Deep linking support for notifications
- Argument passing using SavedStateHandle
- Back stack management for proper navigation flow

## Data Models

### Core Data Models

**User**
```kotlin
data class User(
    val id: String,
    val email: String,
    val name: String,
    val phone: String,
    val role: String,
    val phoneVerified: Boolean,
    val emailVerified: Boolean,
    val gender: String?,
    val bloodGroup: String?,
    val profilePhotoUrl: String?,
    val createdAt: String
)
```

**Provider**
```kotlin
data class Provider(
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
    val isVerified: Boolean,
    val branches: List<Branch>?,
    val services: List<Service>?
)
```

**Appointment**
```kotlin
data class Appointment(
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
    val provider: Provider?,
    val service: Service?,
    val createdAt: String
)
```

**Payment**
```kotlin
data class Payment(
    val id: String,
    val orderId: String,
    val appointmentId: String,
    val amount: Double,
    val status: String,
    val paymentSessionId: String?,
    val transactionId: String?,
    val paymentMethod: String?,
    val createdAt: String
)
```

**ChatMessage**
```kotlin
data class ChatMessage(
    val id: String,
    val appointmentId: String,
    val senderId: String,
    val senderRole: String,
    val message: String,
    val createdAt: String
)
```

**MedicalDocument**
```kotlin
data class MedicalDocument(
    val id: String,
    val userId: String,
    val docType: String,
    val fileUrl: String,
    val fileName: String,
    val fileSize: Long,
    val uploadedAt: String
)
```

**Article**
```kotlin
data class Article(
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
```

### UI State Models

**UiState Sealed Classes**
```kotlin
sealed class UiState<out T> {
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
```

**Search Filters**
```kotlin
data class SearchFilters(
    val serviceType: String? = null,
    val location: String? = null,
    val specialty: String? = null,
    val name: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val radius: Double? = null
)
```


## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Authentication and Security Properties

Property 1: User registration creates end_user role
*For any* valid registration input (email, password, name, phone), creating a new user account should result in a user with role "end_user"
**Validates: Requirements 1.2**

Property 2: OTP generation format
*For any* OTP generation request, the generated code should be exactly 6 digits and numeric only
**Validates: Requirements 15.1**

Property 3: JWT token expiration
*For any* successful login, the returned JWT token should have an expiration time of exactly 72 hours from creation
**Validates: Requirements 1.5**

Property 4: Token storage on authentication
*For any* successful authentication, the JWT token should be stored in secure device storage
**Validates: Requirements 1.7**

Property 5: Token removal on logout
*For any* logout action, the JWT token should be completely removed from device storage
**Validates: Requirements 1.8**

Property 6: OTP expiration time
*For any* generated OTP, the expiration time should be set to exactly 10 minutes from creation
**Validates: Requirements 15.2**

Property 7: Phone verification on OTP success
*For any* correct OTP verification, the user's phone_verified field should be set to true
**Validates: Requirements 1.4**

### Search and Discovery Properties

Property 8: Approved providers only in search
*For any* provider search with service type filter, all returned providers should have status "approved"
**Validates: Requirements 2.2**

Property 9: Search results contain required fields
*For any* provider search results, each provider card should contain name, specialty, rating, fees, and distance
**Validates: Requirements 2.4**

Property 10: Distance-based sorting
*For any* search results with patient location, providers should be sorted by distance in ascending order
**Validates: Requirements 2.7**

Property 11: Distance calculation
*For any* provider search with patient location, the distance from patient to each provider should be calculated using GPS coordinates
**Validates: Requirements 17.3**

### Provider Profile Properties

Property 12: Profile completeness
*For any* provider profile view, the display should include name, specialty, experience years, fees, description, and rating
**Validates: Requirements 3.1**

Property 13: Services display completeness
*For any* provider profile, all services should be displayed with price and duration
**Validates: Requirements 3.2**

Property 14: Reviews display completeness
*For any* provider profile, all reviews should be displayed with ratings and comments
**Validates: Requirements 3.4**

Property 15: Branch display for multi-location providers
*For any* provider with multiple branches, all branch locations should be displayed with contact information
**Validates: Requirements 3.5**

### Appointment Booking Properties

Property 16: Consultation type validation
*For any* appointment booking, the consultation type must be either "in-person" or "video"
**Validates: Requirements 4.4**

Property 17: Pending status on creation
*For any* confirmed appointment booking, the initial appointment status should be "pending"
**Validates: Requirements 4.6**

Property 18: Notes storage
*For any* appointment with optional notes, the notes should be stored with the appointment
**Validates: Requirements 4.8**

Property 19: Available time slots filtering
*For any* selected date, only time slots marked as available for that date should be displayed
**Validates: Requirements 4.2**

### Payment Properties

Property 20: Payment order creation
*For any* appointment proceeding to payment, a Cashfree payment order should be created with the correct appointment amount
**Validates: Requirements 5.1**

Property 21: Payment status update on success
*For any* successful payment completion, the payment status should be updated to "completed"
**Validates: Requirements 5.3**

Property 22: Appointment confirmation on payment
*For any* completed payment, the associated appointment status should be updated to "confirmed"
**Validates: Requirements 5.6**

Property 23: SMS confirmation on payment
*For any* completed payment, an SMS confirmation should be sent to the patient via Fast2SMS
**Validates: Requirements 5.4**

Property 24: Payment history completeness
*For any* payment history view, each payment should display order ID, amount, status, and date
**Validates: Requirements 5.7**

### Appointment Management Properties

Property 25: Appointment sorting by date
*For any* appointments list, appointments should be sorted by date with most recent first
**Validates: Requirements 6.1**

Property 26: Appointment display completeness
*For any* appointment view, the display should include date, time, provider name, service, status, and consultation type
**Validates: Requirements 6.2**

Property 27: Video call button for confirmed video appointments
*For any* appointment with status "confirmed" and consultation type "video", a "Join Video Call" button should be displayed
**Validates: Requirements 6.4**

Property 28: Review button for completed appointments
*For any* appointment with status "completed", a "Write Review" button should be displayed
**Validates: Requirements 6.5**

Property 29: Cancellation status update
*For any* appointment cancellation, the appointment status should be updated to "cancelled"
**Validates: Requirements 6.6**

### Video Consultation Properties

Property 30: Video call type verification
*For any* "Join Video Call" action, the appointment consultation type must be "video"
**Validates: Requirements 7.1**

Property 31: Video room creation
*For any* video call join, a video room should be created or retrieved using the appointment ID
**Validates: Requirements 7.2**

### Chat Messaging Properties

Property 32: Message whitespace validation
*For any* message input, messages that are empty or contain only whitespace should be rejected
**Validates: Requirements 8.2**

Property 33: Patient sender role
*For any* message sent by a patient, the sender_role should be set to "patient"
**Validates: Requirements 8.3**

Property 34: Message appointment association
*For any* sent message, the message should be associated with exactly one appointment_id
**Validates: Requirements 8.4**

Property 35: Message sorting by timestamp
*For any* chat view, messages should be sorted by created_at timestamp in ascending order
**Validates: Requirements 8.5**

### Medical Records Properties

Property 36: Document categorization
*For any* medical records view, documents should be categorized by type (prescriptions, reports, documents)
**Validates: Requirements 9.1**

Property 37: File type validation
*For any* document upload, the file type must be JPG, PNG, WEBP, PDF, or DOC
**Validates: Requirements 9.2**

Property 38: Document metadata storage
*For any* successful document upload, the document URL should be stored with user_id and doc_type
**Validates: Requirements 9.4**

Property 39: Document deletion
*For any* document deletion, the document should be removed from the database
**Validates: Requirements 9.6**

Property 40: Medical record sharing
*For any* shared medical record, the recipient should be added to the shared_with list
**Validates: Requirements 9.7**

### Reviews and Ratings Properties

Property 41: Review appointment status validation
*For any* review submission, the appointment status must be "completed"
**Validates: Requirements 10.1**

Property 42: Rating range validation
*For any* review submission, the rating must be between 1 and 5 inclusive
**Validates: Requirements 10.2**

Property 43: Duplicate review prevention
*For any* appointment, only one review should be allowed per patient
**Validates: Requirements 10.3**

Property 44: Provider rating recalculation
*For any* submitted review, the provider's average rating should be recalculated
**Validates: Requirements 10.4**

Property 45: Review sorting by date
*For any* provider reviews view, reviews should be sorted by created_at with most recent first
**Validates: Requirements 10.5**

Property 46: Review appointment association
*For any* submitted review, the review should be associated with the appointment_id
**Validates: Requirements 10.6**

Property 47: Optional comment acceptance
*For any* review submission with no comment, the review should be accepted with only the rating
**Validates: Requirements 10.7**

### Notifications Properties

Property 48: Appointment confirmation notification
*For any* confirmed appointment, a push notification should be sent to the patient
**Validates: Requirements 11.1**

Property 49: Chat message notification
*For any* provider chat message, a push notification should be sent to the patient
**Validates: Requirements 11.2**

Property 50: Notification display in center
*For any* received notification, the notification should be displayed in the app notification center
**Validates: Requirements 11.4**

Property 51: Notification read status update
*For any* notification marked as read, the is_read field should be updated to true
**Validates: Requirements 11.6**

Property 52: Unread count calculation
*For any* notifications view, the unread count badge should display the count of notifications with is_read false
**Validates: Requirements 11.7**

### Profile Management Properties

Property 53: Input format validation
*For any* profile update with name, email, or phone, the input format should be validated
**Validates: Requirements 12.2**

Property 54: Email verification reset
*For any* email update, the email_verified field should be set to false
**Validates: Requirements 12.3**

Property 55: Phone update OTP
*For any* phone number update, an OTP should be sent for verification
**Validates: Requirements 12.4**

Property 56: Profile photo file validation
*For any* profile photo upload, the file must be JPG, PNG, or WEBP
**Validates: Requirements 12.5**

Property 57: Profile update persistence
*For any* saved profile changes, the user document should be updated in the database
**Validates: Requirements 12.6**

Property 58: Emergency contact storage
*For any* emergency contact addition, the emergency_contact field should be stored
**Validates: Requirements 12.7**

### Articles Properties

Property 59: Approved articles only
*For any* articles screen view, only articles with status "approved" should be displayed
**Validates: Requirements 13.1**

Property 60: Article display completeness
*For any* article in the list, the display should include title, summary, author name, category, and image
**Validates: Requirements 13.2**

Property 61: Article view count increment
*For any* article view, the views_count should be incremented by exactly 1
**Validates: Requirements 13.4**

Property 62: Category filtering
*For any* article category filter, only articles matching that category should be displayed
**Validates: Requirements 13.5**

Property 63: Article search
*For any* article search query, results should match by title, summary, or tags
**Validates: Requirements 13.6**

### Coming Soon Services Properties

Property 64: Inactive services display
*For any* coming soon services view, only services with is_active false should be displayed
**Validates: Requirements 14.1**

Property 65: Service display completeness
*For any* coming soon service, the display should include name, description, icon, and expected launch date
**Validates: Requirements 14.2**

Property 66: Service interest creation
*For any* "Notify Me" action, a service interest record should be created with user_id and service_id
**Validates: Requirements 14.3**

Property 67: Interest status display
*For any* service where patient has expressed interest, "Interest Registered" should be displayed instead of "Notify Me"
**Validates: Requirements 14.4**

Property 68: Service activation notifications
*For any* activated coming soon service, push notifications should be sent to all interested users
**Validates: Requirements 14.5**

Property 69: Interest list display
*For any* patient interests view, all services the patient has expressed interest in should be displayed
**Validates: Requirements 14.6**

Property 70: Interest deletion
*For any* interest removal, the service interest record should be deleted
**Validates: Requirements 14.7**

### OTP Verification Properties

Property 71: OTP SMS delivery
*For any* OTP generation, the SMS should be sent using Fast2SMS service
**Validates: Requirements 15.3**

Property 72: OTP validation
*For any* OTP entry, the system should validate that the code matches and is not expired
**Validates: Requirements 15.4**

Property 73: Verification status update
*For any* successful OTP verification, the is_verified field should be set to true
**Validates: Requirements 15.5**

### Offline Support Properties

Property 74: Appointment caching
*For any* appointments viewed while online, the appointment data should be cached locally
**Validates: Requirements 16.1**

Property 75: Document metadata caching
*For any* medical records viewed while online, the document metadata should be cached locally
**Validates: Requirements 16.3**

Property 76: Data sync on connectivity restore
*For any* internet connectivity restoration, local data should be synced with the backend
**Validates: Requirements 16.5**

Property 77: Last sync timestamp display
*For any* cached data view, the last sync timestamp should be displayed
**Validates: Requirements 16.6**

Property 78: Cache expiration prompt
*For any* cached data older than 24 hours, the patient should be prompted to refresh
**Validates: Requirements 16.7**

### Location Services Properties

Property 79: GPS coordinates retrieval
*For any* granted location permission, the patient's current GPS coordinates should be retrieved
**Validates: Requirements 17.2**

Property 80: Distance formatting by locale
*For any* search results display, distance should be shown in kilometers or miles based on locale
**Validates: Requirements 17.4**

### Refund Management Properties

Property 81: Refund reason validation
*For any* refund request, the reason must have a minimum of 10 characters
**Validates: Requirements 18.2**

Property 82: Refund pending status
*For any* submitted refund request, a refund record should be created with status "pending"
**Validates: Requirements 18.3**

Property 83: Refund approval status update
*For any* admin-approved refund, the refund status should be updated to "approved"
**Validates: Requirements 18.4**

Property 84: Refund notification
*For any* processed refund, a notification should be sent to the patient
**Validates: Requirements 18.5**

Property 85: Refund history completeness
*For any* refund history view, each refund should display status and dates
**Validates: Requirements 18.6**

Property 86: Rejection reason display
*For any* rejected refund, the rejection reason should be displayed to the patient
**Validates: Requirements 18.7**

### Multi-language Properties

Property 87: Language UI update
*For any* language selection, all UI text should be updated to the selected language
**Validates: Requirements 19.3**

Property 88: Language preference persistence
*For any* language change, the language preference should be persisted
**Validates: Requirements 19.4**

Property 89: Language preference loading
*For any* app restart, the previously selected language should be loaded
**Validates: Requirements 19.5**

Property 90: Date formatting by locale
*For any* date display, the format should match the selected locale
**Validates: Requirements 19.6**

Property 91: Currency formatting by locale
*For any* currency display, the format should match the selected locale
**Validates: Requirements 19.7**

### Error Handling Properties

Property 92: Field-specific validation errors
*For any* invalid input entry, field-specific validation errors should be displayed
**Validates: Requirements 20.2**

Property 93: Backend error parsing
*For any* backend error response, the error detail should be parsed and displayed
**Validates: Requirements 20.3**


## Error Handling

### Network Error Handling

**Retry Strategy**
- Automatic retry for transient network failures (3 attempts with exponential backoff)
- Manual retry button for persistent failures
- Offline mode activation when network is unavailable

**Error Types**
- **Network Timeout**: Display "Connection timeout. Please check your internet connection."
- **Server Error (5xx)**: Display "Server error. Please try again later."
- **Client Error (4xx)**: Parse and display specific error message from backend
- **No Internet**: Display "No internet connection. Some features are limited."

### Authentication Error Handling

**Token Expiration**
- Detect 401 Unauthorized responses
- Clear stored token
- Redirect to login screen with message "Session expired. Please login again."

**Invalid Credentials**
- Display "Invalid email or password"
- Highlight error fields in red
- Provide "Forgot Password" link

### Validation Error Handling

**Input Validation**
- Real-time validation as user types
- Display error message below input field
- Disable submit button until all fields are valid

**File Upload Validation**
- Check file type before upload
- Check file size (max 10MB)
- Display specific error: "Invalid file type" or "File too large"

### Payment Error Handling

**Payment Failures**
- Display Cashfree error message
- Provide retry option
- Show support contact information
- Log payment failure for debugging

### Crash Handling

**Crash Recovery**
- Use Firebase Crashlytics for crash reporting
- Display crash recovery screen with "Restart App" button
- Log crash details including stack trace and device info
- Preserve user data and state when possible

## Testing Strategy

### Unit Testing

**Testing Framework**: JUnit 5 with MockK for mocking

**Unit Test Coverage**
- ViewModels: Test state management and business logic
- Repositories: Test data source coordination
- Use Cases: Test business rules and validation
- Utilities: Test helper functions and extensions
- Validators: Test input validation logic

**Example Unit Tests**
- Test login ViewModel handles successful login
- Test appointment repository caches data correctly
- Test OTP validation rejects expired codes
- Test distance calculation utility
- Test email format validator

### Property-Based Testing

**Testing Framework**: Kotest Property Testing

**Property Test Configuration**
- Minimum 100 iterations per property test
- Use custom generators for domain-specific data
- Tag each test with the property number from design document

**Property Test Examples**
- **Property 1**: Generate random valid registration data, verify user role is "end_user"
- **Property 2**: Generate 1000 OTPs, verify all are 6-digit numeric
- **Property 3**: Generate random login credentials, verify JWT expiration is 72 hours
- **Property 42**: Generate random ratings, verify all are between 1 and 5
- **Property 43**: Generate multiple reviews for same appointment, verify only one is accepted

**Property Test Tagging Format**
```kotlin
@Test
@Tag("Feature: healthradar-android-app, Property 1: User registration creates end_user role")
fun `property test for user registration role`() {
    // Test implementation
}
```

### Integration Testing

**Testing Framework**: AndroidX Test with Hilt for dependency injection

**Integration Test Coverage**
- API integration tests with mock server
- Database integration tests with Room
- Navigation flow tests
- Payment gateway integration tests
- Video call SDK integration tests

### UI Testing

**Testing Framework**: Jetpack Compose Testing with Espresso

**UI Test Coverage**
- Screen rendering tests
- User interaction tests
- Navigation tests
- Form validation tests
- Error state tests

### End-to-End Testing

**Testing Framework**: Appium or Maestro

**E2E Test Scenarios**
- Complete registration and login flow
- Search and book appointment flow
- Payment and confirmation flow
- Video consultation flow
- Medical record upload and view flow

## Security Considerations

### Data Security

**Encryption**
- Use Android Keystore for JWT token storage
- Encrypt sensitive data in Room database using SQLCipher
- Use HTTPS for all network communication
- Implement certificate pinning for API calls

**Secure Storage**
- Store JWT token in EncryptedSharedPreferences
- Never log sensitive data (passwords, tokens, OTPs)
- Clear sensitive data from memory after use

### Authentication Security

**Token Management**
- Automatic token refresh before expiration
- Secure token transmission in Authorization header
- Token revocation on logout
- Biometric authentication option for quick login

**OTP Security**
- Rate limiting on OTP requests (max 3 per 10 minutes)
- OTP expiration after 10 minutes
- Maximum 3 verification attempts before requiring new OTP

### Network Security

**API Security**
- Certificate pinning to prevent MITM attacks
- Request signing for sensitive operations
- API rate limiting on client side
- Timeout configuration for all requests

### Permission Security

**Runtime Permissions**
- Request permissions only when needed
- Explain permission rationale to user
- Graceful degradation when permissions denied
- Required permissions: Camera, Location, Storage, Notifications

## Performance Optimization

### Image Loading

**Coil Configuration**
- Memory cache: 25% of available memory
- Disk cache: 100MB
- Image downsampling for thumbnails
- Placeholder and error images
- Lazy loading in lists

### List Performance

**LazyColumn Optimization**
- Use keys for stable item identity
- Implement item prefetching
- Use contentType for different item types
- Avoid nested scrolling when possible

### Database Performance

**Room Optimization**
- Use indices on frequently queried columns
- Implement pagination for large datasets
- Use Flow for reactive queries
- Background thread for all database operations

### Network Performance

**API Optimization**
- Request caching with OkHttp
- Batch requests when possible
- Compress request/response bodies
- Implement request debouncing for search

### Memory Management

**Memory Optimization**
- Use ViewModels to survive configuration changes
- Clear image cache when memory low
- Use Kotlin coroutines for async operations
- Avoid memory leaks with lifecycle-aware components

## Deployment and Build Configuration

### Build Variants

**Debug Build**
- Backend URL: http://10.0.2.2:8000/api (Android emulator)
- Logging enabled
- Crashlytics disabled
- Strict mode enabled

**Release Build**
- Backend URL: Production API URL
- Logging disabled
- Crashlytics enabled
- ProGuard/R8 enabled for code obfuscation
- Code shrinking and resource shrinking enabled

### Minimum SDK and Target SDK

- **Minimum SDK**: API 26 (Android 8.0)
- **Target SDK**: API 34 (Android 14)
- **Compile SDK**: API 34

### Dependencies

**Core Dependencies**
- Kotlin 1.9.x
- Jetpack Compose 1.5.x
- Compose Material 3
- AndroidX Core KTX
- AndroidX Lifecycle
- AndroidX Navigation Compose

**Network Dependencies**
- Retrofit 2.9.x
- OkHttp 4.11.x
- Gson 2.10.x

**Database Dependencies**
- Room 2.6.x
- SQLCipher for encryption

**Dependency Injection**
- Hilt 2.48.x

**Image Loading**
- Coil 2.5.x

**Video Call**
- Jitsi Meet SDK 8.x
- ZegoCloud SDK (latest)

**Payment**
- Cashfree Android SDK

**Testing Dependencies**
- JUnit 5
- MockK
- Kotest Property Testing
- AndroidX Test
- Compose Testing
- Turbine (for Flow testing)

### CI/CD Pipeline

**Build Pipeline**
1. Lint check with Android Lint
2. Unit tests execution
3. Property-based tests execution
4. Integration tests execution
5. Build APK/AAB
6. Sign release build
7. Upload to Play Store (internal track)

**Quality Gates**
- Minimum 80% code coverage
- Zero critical lint issues
- All property tests passing
- All unit tests passing

## Future Enhancements

### Phase 2 Features
- Offline appointment booking with sync
- Health tracking and vitals monitoring
- Prescription reminders
- Family member profiles
- Insurance integration
- Telemedicine prescription generation

### Phase 3 Features
- AI-powered symptom checker
- Health risk assessment
- Wearable device integration
- Voice-based appointment booking
- Multi-language voice support
- AR-based medical education

