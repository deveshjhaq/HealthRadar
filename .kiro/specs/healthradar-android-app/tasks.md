# Implementation Plan - HealthRadar Android App

- [x] 1. Project Setup and Core Infrastructure
  - Create new Android project with Kotlin and Jetpack Compose
  - Configure Gradle build files with all dependencies (Retrofit, Room, Hilt, Coil, etc.)
  - Set up project structure following MVVM architecture (data, domain, presentation, di packages)
  - Configure BuildConfig for debug and release variants with backend URLs
  - Set up Hilt dependency injection modules
  - _Requirements: All requirements depend on proper project setup_

- [x] 1.1 Write property test for project configuration
  - **Property: Build configuration validation**
  - **Validates: Requirements: Project Setup**

- [x] 2. Network Layer Implementation
  - [x] 2.1 Create API service interface with Retrofit
    - Define HealthRadarApiService interface with all API endpoints
    - Create data transfer objects (DTOs) for API requests and responses
    - Configure Retrofit with Gson converter and base URL
    - _Requirements: 1.1-1.8, 2.1-2.7, 3.1-3.7, 4.1-4.8, 5.1-5.7, 6.1-6.7, 7.1-7.7, 8.1-8.7, 9.1-9.7, 10.1-10.7, 11.1-11.7, 12.1-12.7, 13.1-13.7, 14.1-14.7, 15.1-15.7, 18.1-18.7_

  - [x] 2.2 Implement OkHttp interceptors
    - Create AuthInterceptor to add JWT token to requests
    - Create LoggingInterceptor for debug builds
    - Create ErrorInterceptor for error handling
    - Configure network timeout settings
    - _Requirements: 1.5, 1.6, 20.1, 20.3_

  - [x] 2.3 Write property test for API authentication
    - **Property 5: Token storage on authentication**
    - **Validates: Requirements 1.7**

  - [x] 2.4 Write property test for token removal
    - **Property 5: Token removal on logout**
    - **Validates: Requirements 1.8**

- [x] 3. Local Database Layer Implementation
  - [x] 3.1 Create Room database entities
    - Define UserEntity, AppointmentEntity, ProviderEntity, DocumentEntity, NotificationEntity, ArticleEntity
    - Add proper annotations (@Entity, @PrimaryKey, @ColumnInfo)
    - Define relationships with @Relation annotations
    - _Requirements: 16.1, 16.3_

  - [x] 3.2 Create DAOs (Data Access Objects)
    - Implement UserDao with CRUD operations
    - Implement AppointmentDao with query and filter methods
    - Implement ProviderDao with search capabilities
    - Implement DocumentDao, NotificationDao, ArticleDao
    - _Requirements: 16.1, 16.3, 16.5_

  - [x] 3.3 Create Room database class
    - Define HealthRadarDatabase with all entities
    - Configure database version and migration strategy
    - Provide database instance through Hilt
    - _Requirements: 16.1, 16.3_

  - [x] 3.4 Write property test for data caching
    - **Property 74: Appointment caching**
    - **Validates: Requirements 16.1**

  - [x] 3.5 Write property test for metadata caching
    - **Property 75: Document metadata caching**
    - **Validates: Requirements 16.3**

- [x] 4. Repository Layer Implementation
  - [x] 4.1 Implement AuthRepository
    - Create login, register, and OTP verification methods
    - Coordinate between API service and local storage
    - Handle token storage in EncryptedSharedPreferences
    - _Requirements: 1.1-1.8, 15.1-15.7_

  - [x] 4.2 Implement ProviderRepository
    - Create search, getProfile, and caching methods
    - Implement offline-first strategy with Room database
    - Handle provider data synchronization
    - _Requirements: 2.1-2.7, 3.1-3.7_

  - [x] 4.3 Implement AppointmentRepository
    - Create booking, management, and sync methods
    - Implement offline caching for appointment history
    - Handle appointment status updates
    - _Requirements: 4.1-4.8, 6.1-6.7, 16.1, 16.5_

  - [x] 4.4 Implement PaymentRepository
    - Create payment order creation and status tracking methods
    - Integrate with Cashfree SDK
    - Handle payment callbacks
    - _Requirements: 5.1-5.7_

  - [x] 4.5 Implement MedicalRecordRepository
    - Create document upload, retrieval, and sharing methods
    - Integrate with Cloudinary/ImageKit
    - Handle document metadata caching
    - _Requirements: 9.1-9.7, 16.3_

  - [x] 4.6 Implement ChatRepository, NotificationRepository, ArticleRepository, ProfileRepository
    - Create respective methods for each repository
    - Implement caching strategies
    - Handle data synchronization
    - _Requirements: 8.1-8.7, 11.1-11.7, 13.1-13.7, 12.1-12.7_

  - [x] 4.7 Write property test for user registration
    - **Property 1: User registration creates end_user role**
    - **Validates: Requirements 1.2**

  - [x] 4.8 Write property test for JWT expiration
    - **Property 3: JWT token expiration**
    - **Validates: Requirements 1.5**

  - [x] 4.9 Write property test for data sync
    - **Property 76: Data sync on connectivity restore**
    - **Validates: Requirements 16.5**

- [x] 5. Use Case Layer Implementation
  - [x] 5.1 Implement authentication use cases
    - Create LoginUseCase with credential validation
    - Create RegisterUserUseCase with input validation
    - Create VerifyOTPUseCase
    - _Requirements: 1.1-1.8, 15.1-15.7_

  - [x] 5.2 Implement provider and appointment use cases
    - Create SearchProvidersUseCase with filter logic
    - Create BookAppointmentUseCase with validation
    - Create CancelAppointmentUseCase
    - _Requirements: 2.1-2.7, 4.1-4.8, 6.1-6.7_

  - [x] 5.3 Implement payment and medical record use cases
    - Create ProcessPaymentUseCase
    - Create UploadDocumentUseCase with file validation
    - Create RequestRefundUseCase
    - _Requirements: 5.1-5.7, 9.1-9.7, 18.1-18.7_

  - [x] 5.4 Implement messaging and review use cases
    - Create SendMessageUseCase with validation
    - Create SubmitReviewUseCase with duplicate prevention
    - _Requirements: 8.1-8.7, 10.1-10.7_

  - [x] 5.5 Write property test for consultation type validation
    - **Property 16: Consultation type validation**
    - **Validates: Requirements 4.4**

  - [x] 5.6 Write property test for message validation
    - **Property 32: Message whitespace validation**
    - **Validates: Requirements 8.2**

  - [x] 5.7 Write property test for duplicate review prevention
    - **Property 43: Duplicate review prevention**
    - **Validates: Requirements 10.3**

- [x] 6. ViewModels Implementation
  - [x] 6.1 Create AuthViewModel
    - Implement login, register, and OTP verification state management
    - Handle authentication UI states (loading, success, error)
    - Manage form validation and error display
    - _Requirements: 1.1-1.8, 15.1-15.7_

  - [x] 6.2 Create SearchViewModel
    - Implement provider search with filters
    - Handle location-based search
    - Manage search results and loading states
    - _Requirements: 2.1-2.7, 17.1-17.7_

  - [x] 6.3 Create ProviderProfileViewModel
    - Handle provider profile data loading
    - Manage reviews and services display
    - Handle booking navigation
    - _Requirements: 3.1-3.7_

  - [x] 6.4 Create BookingViewModel
    - Manage appointment booking flow
    - Handle date/time selection and validation
    - Coordinate with payment flow
    - _Requirements: 4.1-4.8_

  - [x] 6.5 Create AppointmentViewModel
    - Handle appointments list and filtering
    - Manage appointment details and actions
    - Handle video call and chat navigation
    - _Requirements: 6.1-6.7_

  - [x] 6.6 Create additional ViewModels
    - PaymentViewModel for payment processing
    - ChatViewModel for messaging
    - ProfileViewModel for user profile management
    - MedicalRecordsViewModel for document management
    - NotificationsViewModel for notification center
    - ArticlesViewModel for health articles
    - _Requirements: 5.1-5.7, 8.1-8.7, 9.1-9.7, 11.1-11.7, 12.1-12.7, 13.1-13.7_

- [x] 7. Navigation Implementation
  - [x] 7.1 Create navigation graph
    - Define all screen routes and arguments
    - Implement bottom navigation structure
    - Handle deep linking for notifications
    - Configure back stack management
    - _Requirements: All screen navigation requirements_

  - [x] 7.2 Create navigation utilities
    - Implement type-safe navigation helpers
    - Handle navigation arguments passing
    - Create navigation extensions
    - _Requirements: All screen navigation requirements_

- [x] 8. Authentication Screens Implementation
  - [x] 8.1 Create SplashScreen with Compose
    - Implement app initialization logic
    - Check authentication status
    - Navigate to appropriate screen
    - _Requirements: 1.1_

  - [x] 8.2 Create LoginScreen with Compose
    - Design login form with email and password fields
    - Implement form validation
    - Handle login button click
    - Display error messages
    - _Requirements: 1.1, 1.5, 20.2_

  - [x] 8.3 Create RegisterScreen with Compose
    - Design registration form with all required fields
    - Implement real-time validation
    - Handle OTP verification flow
    - _Requirements: 1.2, 1.3, 1.4, 15.1-15.7_

  - [x] 8.4 Create OTPVerificationScreen with Compose
    - Design OTP input UI with 6 digit fields
    - Implement OTP verification logic
    - Handle resend OTP functionality
    - Display countdown timer
    - _Requirements: 1.4, 15.1-15.7_

  - [x] 8.5 Write property test for OTP generation
    - **Property 2: OTP generation format**
    - **Validates: Requirements 15.1**

  - [ ] 8.6 Write property test for OTP expiration
    - **Property 6: OTP expiration time**
    - **Validates: Requirements 15.2**

  - [ ] 8.7 Write property test for phone verification
    - **Property 7: Phone verification on OTP success**
    - **Validates: Requirements 1.4**

- [x] 9. Home and Search Screens Implementation
  - [x] 9.1 Create HomeScreen with Compose
    - Design dashboard with quick actions
    - Display upcoming appointments
    - Show health tips and articles
    - Implement bottom navigation
    - _Requirements: 2.1_

  - [x] 9.2 Create SearchScreen with Compose
    - Design search interface with filters
    - Implement service type, location, specialty filters
    - Add location permission handling
    - Display search results in LazyColumn
    - _Requirements: 2.1-2.7, 17.1-17.7_

  - [x] 9.3 Create ProviderCard composable
    - Design provider list item UI
    - Display name, specialty, rating, fees, distance
    - Handle card click navigation
    - _Requirements: 2.4_

- [x] 10. Provider Profile and Booking Screens Implementation
  - [x] 10.1 Create ProviderProfileScreen with Compose
    - Design profile header with provider info
    - Display services list with prices
    - Show reviews section
    - Display location on Google Maps
    - Add "Book Appointment" button
    - _Requirements: 3.1-3.7_

  - [x] 10.2 Create BookingScreen with Compose
    - Design date picker with available dates
    - Implement time slot selection
    - Add service selection dropdown
    - Handle branch selection for multi-location providers
    - Add consultation type selection (in-person/video)
    - Implement notes input field
    - _Requirements: 4.1-4.8_

  - [x] 10.3 Create TimeSlotPicker and DatePicker composables
    - Design time slot grid UI
    - Implement date selection calendar
    - Handle availability filtering
    - _Requirements: 4.1, 4.2_

- [x] 11. Payment Integration Implementation
  - [x] 11.1 Create PaymentScreen with Compose
    - Design payment summary UI
    - Integrate Cashfree SDK
    - Handle payment callbacks
    - Display payment status
    - _Requirements: 5.1-5.7_

  - [x] 11.2 Implement Cashfree payment flow
    - Create payment order via API
    - Launch Cashfree payment interface
    - Handle success and failure callbacks
    - Update appointment status on success
    - _Requirements: 5.1, 5.3, 5.6_

- [x] 12. Appointments Management Screens Implementation
  - [x] 12.1 Create AppointmentsScreen with Compose
    - Design appointments list with filters
    - Implement sorting by date
    - Display appointment cards
    - Handle empty state
    - _Requirements: 6.1-6.7_

  - [x] 12.2 Create AppointmentDetailScreen with Compose
    - Design appointment details UI
    - Display provider information
    - Show appointment status
    - Add "Join Video Call" button for video appointments
    - Add "Write Review" button for completed appointments
    - Implement cancellation functionality
    - _Requirements: 6.1-6.7_

  - [x] 12.3 Create AppointmentCard composable
    - Design appointment list item UI
    - Display date, time, provider, status
    - Handle card click navigation
    - _Requirements: 6.2_

- [x] 13. Video Consultation Implementation
  - [x] 13.1 Create VideoCallScreen with Compose
    - Integrate Jitsi Meet SDK
    - Implement video room creation
    - Handle camera and microphone permissions
    - Add call controls (mute, video on/off, end call)
    - _Requirements: 7.1-7.7_

  - [x] 13.2 Implement ZegoCloud integration (alternative)
    - Configure ZegoCloud SDK
    - Implement token generation
    - Create video call UI
    - Handle call lifecycle
    - _Requirements: 7.1-7.7_

- [x] 14. Chat Messaging Implementation
  - [x] 14.1 Create ChatScreen with Compose
    - Design chat interface with message list
    - Implement message input field
    - Display chat bubbles for patient and provider
    - Handle real-time message updates
    - _Requirements: 8.1-8.7_

  - [x] 14.2 Create ChatBubble composable
    - Design message bubble UI
    - Differentiate patient and provider messages
    - Display timestamp
    - _Requirements: 8.1_

- [x] 15. Medical Records Implementation
  - [x] 15.1 Create MedicalRecordsScreen with Compose
    - Design document list with categories
    - Implement document upload functionality
    - Display document cards
    - Handle document viewer navigation
    - _Requirements: 9.1-9.7_

  - [x] 15.2 Create DocumentCard composable
    - Design document list item UI
    - Display document type, name, date
    - Handle card click to view document
    - _Requirements: 9.1_

  - [x] 15.3 Implement document upload with Cloudinary/ImageKit
    - Create file picker integration
    - Validate file type and size
    - Upload to cloud storage
    - Store document metadata
    - _Requirements: 9.2, 9.3, 9.4_

- [x] 16. Reviews and Ratings Implementation
  - [x] 16.1 Create ReviewScreen with Compose
    - Design review form with rating stars
    - Implement comment input field
    - Validate appointment status
    - Handle review submission
    - _Requirements: 10.1-10.7_

  - [x] 16.2 Create ReviewCard composable
    - Design review list item UI
    - Display rating stars, comment, date
    - Show reviewer name
    - _Requirements: 3.4_

- [x] 17. Notifications Implementation
  - [x] 17.1 Create NotificationsScreen with Compose
    - Design notification list
    - Display unread count badge
    - Implement mark as read functionality
    - Handle notification click navigation
    - _Requirements: 11.1-11.7_

  - [x] 17.2 Implement Firebase Cloud Messaging





    - Create FCM service class extending FirebaseMessagingService
    - Handle notification reception and display
    - Implement notification click handling with deep links
    - Configure FCM token registration and updates
    - _Requirements: 11.1-11.3_

- [x] 18. Profile Management Implementation
  - [x] 18.1 Create ProfileScreen with Compose
    - Design profile display UI
    - Show user information
    - Add edit profile button
    - Display profile photo
    - _Requirements: 12.1-12.7_

  - [x] 18.2 Create EditProfileScreen with Compose
    - Design profile edit form
    - Implement field validation
    - Handle profile photo upload
    - Add emergency contact field
    - _Requirements: 12.1-12.7_

- [x] 19. Articles and Coming Soon Services Implementation












  - [x] 19.1 Create ArticlesScreen with Compose

    - Design articles list with filters
    - Implement category filtering
    - Add search functionality
    - Display article cards
    - _Requirements: 13.1-13.7_


  - [x] 19.2 Create ArticleDetailScreen with Compose

    - Design article detail UI
    - Display full content
    - Show author information
    - Increment view count
    - _Requirements: 13.1-13.7_


  - [x] 19.3 Create ComingSoonScreen with Compose

    - Design coming soon services list
    - Display service cards with launch dates
    - Implement "Notify Me" functionality
    - Show interest status
    - _Requirements: 14.1-14.7_
-

- [x] 20. Refund Management Implementation



  - [x] 20.1 Create RefundRequestScreen with Compose


    - Design refund request form
    - Implement reason input with validation
    - Handle refund submission
    - _Requirements: 18.1-18.7_

  - [x] 20.2 Create RefundHistoryScreen with Compose


    - Design refund list UI
    - Display refund status and dates
    - Show rejection reasons
    - _Requirements: 18.6, 18.7_

- [x] 21. Multi-language Support Implementation
  - [x] 21.1 Create language resources
    - Define strings.xml for all supported languages (English, Hindi, Spanish)
    - Implement language selection UI
    - Handle language switching
    - _Requirements: 19.1-19.7_

  - [x] 21.2 Implement locale-based formatting
    - Create date formatter utility
    - Create currency formatter utility
    - Handle RTL languages
    - _Requirements: 19.6, 19.7_

  - [x] 21.3 Add Maithili language support

























    - Create strings-mai.xml resource file for Maithili language
    - Translate all app strings to Maithili
    - Add Maithili to language selection screen
    - Test proper font rendering for Devanagari script
    - _Requirements: 19.1-19.7_

- [x] 22. Location Services Implementation





  - [x] 22.1 Complete location permission handling


    - Enhance LocationPermissionHandler with proper permission flow
    - Implement location settings check and resolution
    - Add location accuracy validation
    - _Requirements: 17.1, 17.7_

  - [x] 22.2 Complete Google Maps integration


    - Enhance GoogleMapView with provider markers
    - Implement map clustering for multiple providers
    - Add navigation integration with Google Maps app
    - Implement current location display
    - _Requirements: 17.5, 17.6_

- [x] 23. Error Handling and Validation Implementation






  - [x] 23.1 Create comprehensive error handling utilities

    - Implement network error handler with retry logic
    - Create validation error display components
    - Handle authentication errors with automatic logout
    - Implement crash recovery with state restoration
    - _Requirements: 20.1-20.7_



  - [ ] 23.2 Create validation utilities
    - Implement email validator with regex patterns
    - Create phone number validator for different countries
    - Add file type and size validator
    - Create input sanitization utilities
    - _Requirements: 20.2_

- [x] 24. Security Implementation





  - [x] 24.1 Enhance secure token storage


    - Implement biometric authentication for sensitive operations
    - Add token refresh mechanism with automatic retry
    - Implement secure key generation and storage
    - _Requirements: 1.7, 1.8_

  - [x] 24.2 Implement certificate pinning


    - Configure OkHttp certificate pinning for production
    - Add SSL/TLS validation with custom trust manager
    - Implement request signing for sensitive operations
    - _Requirements: Network security_

- [ ] 25. Performance Optimization
  - [ ] 25.1 Optimize image loading and caching
    - Configure Coil with custom memory and disk cache
    - Implement image downsampling based on view size
    - Add lazy loading for image lists with placeholder
    - _Requirements: Performance requirements_

  - [ ] 25.2 Optimize database queries and pagination
    - Add database indices for frequently queried columns
    - Implement pagination for large data sets
    - Use Flow for reactive queries with proper lifecycle handling
    - _Requirements: 16.1, 16.3_

- [ ] 26. Missing Property Tests Implementation
  - [ ] 26.1 Write remaining authentication property tests
    - **Property 6: OTP expiration time**
    - **Property 7: Phone verification on OTP success**
    - _Requirements: 15.2, 1.4_

  - [ ] 26.2 Write search and provider property tests
    - **Property 8: Approved providers only in search**
    - **Property 9: Search results contain required fields**
    - **Property 10: Distance-based sorting**
    - **Property 11: Distance calculation**
    - _Requirements: 2.2, 2.4, 2.7, 17.3_

  - [ ] 26.3 Write appointment and payment property tests
    - **Property 17: Pending status on creation**
    - **Property 18: Notes storage**
    - **Property 20: Payment order creation**
    - **Property 21: Payment status update on success**
    - **Property 22: Appointment confirmation on payment**
    - _Requirements: 4.6, 4.8, 5.1, 5.3, 5.6_

  - [ ] 26.4 Write remaining property tests for all features
    - Complete all remaining property tests from design document
    - Ensure each test runs 100+ iterations
    - Tag tests with proper property numbers and requirements
    - _Requirements: All requirements validation_

- [ ] 27. Final Integration and Testing
  - [ ] 27.1 Integration testing
    - Test complete user flows end-to-end
    - Verify API integration with backend
    - Test offline functionality and sync
    - Validate payment gateway integration
    - _Requirements: All requirements_

  - [ ] 27.2 UI and accessibility testing
    - Test all screens with different screen sizes
    - Verify accessibility compliance
    - Test error states and edge cases
    - Validate multi-language support
    - _Requirements: All requirements_

- [ ] 28. UI/UX Enhancement and Accessibility






  - [ ] 28.1 Improve visual design and user experience
    - Enhance app icons and visual assets with professional design
    - Implement consistent Material Design 3 theming throughout
    - Add smooth animations and transitions between screens
    - Improve loading states with skeleton screens and progress indicators
    - Add haptic feedback for better user interaction
    - Implement dark mode support with proper color schemes
    - _Requirements: Enhanced user experience_

  - [ ] 28.2 Enhance accessibility and usability
    - Add content descriptions for all UI elements
    - Implement proper focus management for screen readers
    - Add support for large text sizes and high contrast
    - Ensure minimum touch target sizes (48dp)
    - Add voice-over support for visually impaired users
    - Implement keyboard navigation support
    - _Requirements: Accessibility compliance_

  - [ ] 28.3 Add Maithili language support
    - Create strings-mai.xml resource file for Maithili language
    - Translate all app strings to Maithili
    - Add Maithili to language selection screen
    - Test RTL layout support for Maithili text
    - Ensure proper font rendering for Devanagari script
    - _Requirements: 19.1-19.7_

- [x] 29. Build Configuration
  - [x] 29.1 Configure ProGuard/R8 for release builds
    - Add ProGuard rules for all libraries
    - Enable code shrinking and obfuscation
    - Test release build thoroughly
    - Optimize APK size and performance
    - _Requirements: Build configuration_