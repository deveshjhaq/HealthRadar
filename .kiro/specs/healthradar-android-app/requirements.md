# Requirements Document - HealthRadar Android App

## Introduction

HealthRadar Android App is a native mobile application for the HealthRadar healthcare management platform. The app provides patients with a seamless mobile experience to search for healthcare providers, book appointments, conduct video consultations, manage medical records, and access healthcare services on-the-go. The app integrates with the existing HealthRadar backend API and provides all core patient-facing features optimized for mobile devices.

## Glossary

- **HealthRadar System**: The complete healthcare management platform including backend API, web frontend, and mobile applications
- **Patient**: An end user with role "end_user" who uses the app to access healthcare services
- **Provider**: Healthcare service providers including doctors, dentists, labs, ultrasound centers, and other healthcare services
- **Appointment**: A scheduled consultation or service booking between a patient and a provider
- **Video Consultation**: Real-time video call between patient and provider using Jitsi Meet or ZegoCloud
- **Medical Record**: Digital health records including prescriptions, reports, and medical documents
- **KYC**: Know Your Customer - verification documents for provider authentication
- **OTP**: One-Time Password - 6-digit numeric code sent via SMS for phone verification
- **JWT Token**: JSON Web Token used for authentication with 72-hour expiration
- **Backend API**: FastAPI-based REST API running at the configured backend URL
- **Notification**: In-app or push notification for appointments, messages, and updates
- **Coming Soon Service**: Healthcare services that are planned but not yet available
- **Article**: Educational health content published by verified providers
- **Branch**: Physical location of a healthcare provider with separate contact information
- **Linked Service**: Healthcare providers connected for cross-referral and coordinated care

## Requirements

### Requirement 1: User Authentication and Registration

**User Story:** As a patient, I want to register and login to the app using my email and phone number, so that I can securely access healthcare services.

#### Acceptance Criteria

1. WHEN a patient opens the app for the first time THEN the HealthRadar System SHALL display a welcome screen with options to login or register
2. WHEN a patient enters email, password, name, and phone number for registration THEN the HealthRadar System SHALL create a new user account with role "end_user"
3. WHEN a patient submits registration form THEN the HealthRadar System SHALL send an OTP to the provided phone number via Fast2SMS
4. WHEN a patient enters the correct OTP THEN the HealthRadar System SHALL verify the phone number and mark phone_verified as true
5. WHEN a patient logs in with valid credentials THEN the HealthRadar System SHALL return a JWT token valid for 72 hours
6. WHEN a patient's JWT token expires THEN the HealthRadar System SHALL prompt the patient to login again
7. WHEN a patient successfully authenticates THEN the HealthRadar System SHALL store the JWT token securely in device storage
8. WHEN a patient logs out THEN the HealthRadar System SHALL remove the JWT token from device storage

### Requirement 2: Provider Search and Discovery

**User Story:** As a patient, I want to search for healthcare providers by location, specialty, and service type, so that I can find the right healthcare professional for my needs.

#### Acceptance Criteria

1. WHEN a patient accesses the search screen THEN the HealthRadar System SHALL display search filters for service type, location, specialty, and name
2. WHEN a patient selects a service type filter THEN the HealthRadar System SHALL return only providers matching that service type with status "approved"
3. WHEN a patient enters a location THEN the HealthRadar System SHALL use Google Maps API to geocode the location and find nearby providers
4. WHEN a patient searches for providers THEN the HealthRadar System SHALL display provider cards with name, specialty, rating, fees, and distance
5. WHEN a patient taps on a provider card THEN the HealthRadar System SHALL navigate to the provider profile screen
6. WHEN the search returns no results THEN the HealthRadar System SHALL display a message suggesting alternative search terms
7. WHEN a patient views search results THEN the HealthRadar System SHALL sort providers by distance from the patient's location

### Requirement 3: Provider Profile Viewing

**User Story:** As a patient, I want to view detailed provider profiles including services, availability, reviews, and location, so that I can make informed decisions about my healthcare.

#### Acceptance Criteria

1. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display provider name, specialty, experience years, fees, description, and rating
2. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display all services offered by the provider with prices and duration
3. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display provider location on Google Maps with address
4. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display all patient reviews with ratings and comments
5. WHEN a provider has multiple branches THEN the HealthRadar System SHALL display all branch locations with contact information
6. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display a "Book Appointment" button
7. WHEN a provider has linked services THEN the HealthRadar System SHALL display linked providers for coordinated care

### Requirement 4: Appointment Booking

**User Story:** As a patient, I want to book appointments with healthcare providers by selecting date, time, and consultation type, so that I can schedule my healthcare visits.

#### Acceptance Criteria

1. WHEN a patient taps "Book Appointment" THEN the HealthRadar System SHALL display available dates and time slots based on provider availability
2. WHEN a patient selects a date THEN the HealthRadar System SHALL display only available time slots for that date
3. WHEN a patient selects a service THEN the HealthRadar System SHALL display the service price and duration
4. WHEN a patient selects consultation type THEN the HealthRadar System SHALL validate that the value is either "in-person" or "video"
5. WHEN a provider has multiple branches THEN the HealthRadar System SHALL allow the patient to select a specific branch
6. WHEN a patient confirms booking THEN the HealthRadar System SHALL create an appointment with status "pending"
7. WHEN an appointment is created THEN the HealthRadar System SHALL redirect the patient to the payment screen
8. WHEN a patient adds optional notes THEN the HealthRadar System SHALL store the notes with the appointment

### Requirement 5: Payment Processing

**User Story:** As a patient, I want to pay for appointments securely using Cashfree payment gateway, so that I can confirm my bookings.

#### Acceptance Criteria

1. WHEN a patient proceeds to payment THEN the HealthRadar System SHALL create a Cashfree payment order with the appointment amount
2. WHEN a payment order is created THEN the HealthRadar System SHALL display the Cashfree payment interface within the app
3. WHEN a patient completes payment successfully THEN the HealthRadar System SHALL update the payment status to "completed"
4. WHEN a payment is completed THEN the HealthRadar System SHALL send an SMS confirmation to the patient via Fast2SMS
5. WHEN a payment fails THEN the HealthRadar System SHALL display an error message and allow the patient to retry
6. WHEN a payment is completed THEN the HealthRadar System SHALL update the appointment status to "confirmed"
7. WHEN a patient views payment history THEN the HealthRadar System SHALL display all payments with order ID, amount, status, and date

### Requirement 6: Appointment Management

**User Story:** As a patient, I want to view and manage my appointments including status updates and cancellations, so that I can keep track of my healthcare schedule.

#### Acceptance Criteria

1. WHEN a patient accesses the appointments screen THEN the HealthRadar System SHALL display all appointments sorted by date with most recent first
2. WHEN a patient views an appointment THEN the HealthRadar System SHALL display appointment date, time, provider name, service, status, and consultation type
3. WHEN a patient taps on an appointment THEN the HealthRadar System SHALL navigate to the appointment details screen
4. WHEN an appointment status is "confirmed" and consultation type is "video" THEN the HealthRadar System SHALL display a "Join Video Call" button
5. WHEN an appointment status is "completed" THEN the HealthRadar System SHALL display a "Write Review" button
6. WHEN a patient cancels an appointment THEN the HealthRadar System SHALL update the appointment status to "cancelled"
7. WHEN a patient views appointment details THEN the HealthRadar System SHALL display provider contact information and location

### Requirement 7: Video Consultation

**User Story:** As a patient, I want to conduct video consultations with healthcare providers using Jitsi Meet or ZegoCloud, so that I can receive remote healthcare services.

#### Acceptance Criteria

1. WHEN a patient taps "Join Video Call" THEN the HealthRadar System SHALL verify that the appointment consultation type is "video"
2. WHEN a patient joins a video call THEN the HealthRadar System SHALL create or retrieve a video room using the appointment ID
3. WHEN using Jitsi Meet THEN the HealthRadar System SHALL launch the Jitsi Meet SDK with the room ID
4. WHEN using ZegoCloud THEN the HealthRadar System SHALL generate a ZegoCloud token and initialize the video call
5. WHEN a video call is active THEN the HealthRadar System SHALL enable camera, microphone, and screen sharing controls
6. WHEN a patient ends a video call THEN the HealthRadar System SHALL return to the appointment details screen
7. WHEN a video call fails to connect THEN the HealthRadar System SHALL display an error message with retry option

### Requirement 8: In-Appointment Chat

**User Story:** As a patient, I want to send text messages to my healthcare provider during an appointment, so that I can communicate additional information.

#### Acceptance Criteria

1. WHEN a patient views appointment details THEN the HealthRadar System SHALL display a chat interface
2. WHEN a patient types a message THEN the HealthRadar System SHALL validate that the message is not empty or whitespace only
3. WHEN a patient sends a message THEN the HealthRadar System SHALL create a chat message with sender_role "patient"
4. WHEN a patient sends a message THEN the HealthRadar System SHALL associate the message with exactly one appointment_id
5. WHEN a patient views chat THEN the HealthRadar System SHALL display all messages sorted by created_at timestamp
6. WHEN a provider sends a message THEN the HealthRadar System SHALL display the message in real-time
7. WHEN a patient sends a message exceeding 5000 characters THEN the HealthRadar System SHALL reject the message with an error

### Requirement 9: Medical Records Management

**User Story:** As a patient, I want to upload, view, and manage my medical documents and records, so that I can maintain a digital health history.

#### Acceptance Criteria

1. WHEN a patient accesses medical records THEN the HealthRadar System SHALL display all documents categorized by type (prescriptions, reports, documents)
2. WHEN a patient uploads a document THEN the HealthRadar System SHALL validate that the file type is JPG, PNG, WEBP, PDF, or DOC
3. WHEN a patient uploads a document THEN the HealthRadar System SHALL upload the file to Cloudinary or ImageKit based on configuration
4. WHEN a document upload succeeds THEN the HealthRadar System SHALL store the document URL with user_id and doc_type
5. WHEN a patient taps on a document THEN the HealthRadar System SHALL display the document in a viewer
6. WHEN a patient deletes a document THEN the HealthRadar System SHALL remove the document from the database
7. WHEN a patient shares a medical record THEN the HealthRadar System SHALL add the recipient to the shared_with list

### Requirement 10: Reviews and Ratings

**User Story:** As a patient, I want to rate and review healthcare providers after appointments, so that I can share my experience with other patients.

#### Acceptance Criteria

1. WHEN a patient writes a review THEN the HealthRadar System SHALL validate that the appointment status is "completed"
2. WHEN a patient submits a review THEN the HealthRadar System SHALL validate that the rating is between 1 and 5
3. WHEN a patient submits a review THEN the HealthRadar System SHALL prevent duplicate reviews for the same appointment
4. WHEN a review is submitted THEN the HealthRadar System SHALL recalculate the provider's average rating
5. WHEN a patient views provider reviews THEN the HealthRadar System SHALL display all reviews sorted by created_at with most recent first
6. WHEN a patient submits a review THEN the HealthRadar System SHALL associate the review with the appointment_id
7. WHEN a patient submits a review with no comment THEN the HealthRadar System SHALL accept the review with only the rating

### Requirement 11: Notifications

**User Story:** As a patient, I want to receive push notifications for appointments, messages, and important updates, so that I stay informed about my healthcare.

#### Acceptance Criteria

1. WHEN an appointment is confirmed THEN the HealthRadar System SHALL send a push notification to the patient
2. WHEN a provider sends a chat message THEN the HealthRadar System SHALL send a push notification to the patient
3. WHEN an appointment is 24 hours away THEN the HealthRadar System SHALL send a reminder push notification
4. WHEN a patient receives a notification THEN the HealthRadar System SHALL display the notification in the app notification center
5. WHEN a patient taps on a notification THEN the HealthRadar System SHALL navigate to the relevant screen
6. WHEN a patient marks a notification as read THEN the HealthRadar System SHALL update is_read to true
7. WHEN a patient views notifications THEN the HealthRadar System SHALL display unread count badge

### Requirement 12: Profile Management

**User Story:** As a patient, I want to update my profile information including personal details and profile photo, so that I can keep my account information current.

#### Acceptance Criteria

1. WHEN a patient accesses profile settings THEN the HealthRadar System SHALL display current profile information
2. WHEN a patient updates name, email, or phone THEN the HealthRadar System SHALL validate the input format
3. WHEN a patient updates email THEN the HealthRadar System SHALL set email_verified to false
4. WHEN a patient updates phone THEN the HealthRadar System SHALL send an OTP for verification
5. WHEN a patient uploads a profile photo THEN the HealthRadar System SHALL validate that the file is JPG, PNG, or WEBP
6. WHEN a patient saves profile changes THEN the HealthRadar System SHALL update the user document in the database
7. WHEN a patient adds emergency contact THEN the HealthRadar System SHALL store the emergency_contact field

### Requirement 13: Health Articles

**User Story:** As a patient, I want to read educational health articles published by verified providers, so that I can learn about health topics.

#### Acceptance Criteria

1. WHEN a patient accesses the articles screen THEN the HealthRadar System SHALL display all articles with status "approved"
2. WHEN a patient views articles THEN the HealthRadar System SHALL display article title, summary, author name, category, and image
3. WHEN a patient taps on an article THEN the HealthRadar System SHALL navigate to the article detail screen
4. WHEN a patient views an article THEN the HealthRadar System SHALL increment the views_count by 1
5. WHEN a patient filters articles by category THEN the HealthRadar System SHALL display only articles matching that category
6. WHEN a patient searches articles THEN the HealthRadar System SHALL search by title, summary, and tags
7. WHEN a patient views an article THEN the HealthRadar System SHALL display author specialty and published date

### Requirement 14: Coming Soon Services

**User Story:** As a patient, I want to view upcoming healthcare services and express interest, so that I can be notified when they become available.

#### Acceptance Criteria

1. WHEN a patient accesses coming soon services THEN the HealthRadar System SHALL display all services with is_active false
2. WHEN a patient views a coming soon service THEN the HealthRadar System SHALL display name, description, icon, and expected launch date
3. WHEN a patient taps "Notify Me" THEN the HealthRadar System SHALL create a service interest record with the user_id and service_id
4. WHEN a patient has already expressed interest THEN the HealthRadar System SHALL display "Interest Registered" instead of "Notify Me"
5. WHEN a coming soon service is activated THEN the HealthRadar System SHALL send push notifications to all interested users
6. WHEN a patient views their interests THEN the HealthRadar System SHALL display all services they have expressed interest in
7. WHEN a patient removes interest THEN the HealthRadar System SHALL delete the service interest record

### Requirement 15: OTP Verification

**User Story:** As a patient, I want to verify my phone number using OTP sent via SMS, so that I can secure my account.

#### Acceptance Criteria

1. WHEN the HealthRadar System sends an OTP THEN the HealthRadar System SHALL generate a random 6-digit numeric code
2. WHEN an OTP is generated THEN the HealthRadar System SHALL set expiration time to 10 minutes from creation
3. WHEN an OTP is sent THEN the HealthRadar System SHALL use Fast2SMS service to deliver the SMS
4. WHEN a patient enters an OTP THEN the HealthRadar System SHALL validate that the code matches and is not expired
5. WHEN an OTP is verified successfully THEN the HealthRadar System SHALL set is_verified to true
6. WHEN an OTP expires THEN the HealthRadar System SHALL allow the patient to request a new OTP
7. WHEN an OTP verification fails THEN the HealthRadar System SHALL display an error message with remaining attempts

### Requirement 16: Offline Support

**User Story:** As a patient, I want to access my appointment history and medical records when offline, so that I can view my healthcare information without internet connectivity.

#### Acceptance Criteria

1. WHEN a patient views appointments while online THEN the HealthRadar System SHALL cache appointment data locally
2. WHEN a patient loses internet connectivity THEN the HealthRadar System SHALL display cached appointments with an offline indicator
3. WHEN a patient views medical records while online THEN the HealthRadar System SHALL cache document metadata locally
4. WHEN a patient attempts to book an appointment offline THEN the HealthRadar System SHALL display a message requiring internet connection
5. WHEN internet connectivity is restored THEN the HealthRadar System SHALL sync local data with the backend
6. WHEN a patient views cached data THEN the HealthRadar System SHALL display the last sync timestamp
7. WHEN cached data is older than 24 hours THEN the HealthRadar System SHALL prompt the patient to refresh

### Requirement 17: Location Services

**User Story:** As a patient, I want to use my device location to find nearby healthcare providers, so that I can access convenient healthcare services.

#### Acceptance Criteria

1. WHEN a patient enables location services THEN the HealthRadar System SHALL request location permission from the device
2. WHEN location permission is granted THEN the HealthRadar System SHALL retrieve the patient's current GPS coordinates
3. WHEN a patient searches for providers THEN the HealthRadar System SHALL calculate distance from patient location to each provider
4. WHEN displaying search results THEN the HealthRadar System SHALL show distance in kilometers or miles based on locale
5. WHEN a patient views a provider profile THEN the HealthRadar System SHALL display the provider location on Google Maps
6. WHEN a patient taps on a map marker THEN the HealthRadar System SHALL open navigation options
7. WHEN location permission is denied THEN the HealthRadar System SHALL allow manual location entry

### Requirement 18: Refund Management

**User Story:** As a patient, I want to request refunds for cancelled or problematic appointments, so that I can recover my payment.

#### Acceptance Criteria

1. WHEN a patient cancels an appointment THEN the HealthRadar System SHALL display a "Request Refund" option
2. WHEN a patient requests a refund THEN the HealthRadar System SHALL require a reason with minimum 10 characters
3. WHEN a refund request is submitted THEN the HealthRadar System SHALL create a refund record with status "pending"
4. WHEN a refund is approved by admin THEN the HealthRadar System SHALL update the refund status to "approved"
5. WHEN a refund is processed THEN the HealthRadar System SHALL send a notification to the patient
6. WHEN a patient views refund history THEN the HealthRadar System SHALL display all refunds with status and dates
7. WHEN a refund is rejected THEN the HealthRadar System SHALL display the rejection reason to the patient

### Requirement 19: Multi-language Support

**User Story:** As a patient, I want to use the app in my preferred language, so that I can understand the interface and content.

#### Acceptance Criteria

1. WHEN a patient opens the app for the first time THEN the HealthRadar System SHALL detect the device language
2. WHEN a patient accesses language settings THEN the HealthRadar System SHALL display all available languages
3. WHEN a patient selects a language THEN the HealthRadar System SHALL update all UI text to the selected language
4. WHEN a patient changes language THEN the HealthRadar System SHALL persist the language preference
5. WHEN the app restarts THEN the HealthRadar System SHALL load the previously selected language
6. WHEN displaying dates and times THEN the HealthRadar System SHALL format according to the selected locale
7. WHEN displaying currency THEN the HealthRadar System SHALL format according to the selected locale

### Requirement 20: Error Handling and Validation

**User Story:** As a patient, I want to receive clear error messages when something goes wrong, so that I can understand and resolve issues.

#### Acceptance Criteria

1. WHEN a network request fails THEN the HealthRadar System SHALL display a user-friendly error message
2. WHEN a patient enters invalid input THEN the HealthRadar System SHALL display field-specific validation errors
3. WHEN the backend returns an error THEN the HealthRadar System SHALL parse the error detail and display it
4. WHEN a JWT token expires THEN the HealthRadar System SHALL redirect the patient to the login screen
5. WHEN a file upload fails THEN the HealthRadar System SHALL display the failure reason and allow retry
6. WHEN a payment fails THEN the HealthRadar System SHALL display the payment error and provide support contact
7. WHEN the app crashes THEN the HealthRadar System SHALL log the error and display a crash recovery screen
