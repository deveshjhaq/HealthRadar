# Requirements Document

## Introduction

The Multi-Service Healthcare Booking System is a comprehensive platform that enables users to book appointments across various healthcare services including doctors, labs, hospitals, dentists, ultrasound centers, and other healthcare providers. The system must handle three distinct organizational models: (1) Hospital-integrated services where multiple services operate under a single hospital, (2) Independent standalone service providers, and (3) Linked/restricted services where certain providers have exclusive relationships with specific labs or facilities. The platform includes role-based access control with dedicated admin panels for each user type, comprehensive appointment management, payment processing, and multi-level service discovery.

## Glossary

- **System**: The Multi-Service Healthcare Booking System platform
- **User**: A patient/end-user who books healthcare appointments
- **Provider**: Any healthcare service provider (doctor, lab, dentist, ultrasound center, etc.)
- **Hospital**: A healthcare organization that may contain multiple internal services
- **Independent Service**: A standalone healthcare provider not affiliated with any hospital
- **Linked Service**: A healthcare service that is exclusively available through a specific provider
- **Admin Panel**: Role-specific dashboard for managing operations
- **Appointment**: A scheduled healthcare service booking
- **KYC**: Know Your Customer - verification documents for providers
- **Internal Service**: A service that operates within a hospital's organizational structure
- **Service Type**: Category of healthcare service (doctor, lab, dentist, ultrasound, other)
- **Branch**: A physical location of a provider's service
- **Slot**: A time period available for booking appointments
- **Employee**: Staff member with limited operational access (receptionist, technician)

## Requirements

### Requirement 1: User Registration and Authentication

**User Story:** As a user of any role, I want to register and login to the system, so that I can access role-appropriate features and manage my account.

#### Acceptance Criteria

1. WHEN a new user provides email, password, name, phone, and role THEN the System SHALL create a user account with encrypted password storage
2. WHEN a user provides valid credentials THEN the System SHALL authenticate the user and generate a JWT token valid for 72 hours
3. WHEN a user accesses protected resources THEN the System SHALL validate the JWT token and verify user permissions
4. WHEN a user's token expires THEN the System SHALL reject the request and require re-authentication
5. THE System SHALL support the following user roles: end_user, doctor, dentist, lab, ultrasound, other_service, hospital, admin, and employee

### Requirement 2: Hospital-Integrated Services (Case 1)

**User Story:** As a hospital administrator, I want to manage multiple internal services within my hospital, so that users can discover and book all hospital services from a single hospital profile.

#### Acceptance Criteria

1. WHEN a hospital admin creates a hospital profile THEN the System SHALL store hospital information including name, location, address, facilities, and contact details
2. WHEN a provider registers with a parent_hospital_id THEN the System SHALL link that provider as an internal service of the specified hospital
3. WHEN a user views a hospital profile THEN the System SHALL display all internal services including doctors, labs, ultrasound, and dentist services
4. WHEN a user books an appointment with a hospital's internal service THEN the System SHALL record both the provider_id and the hospital_id in the appointment
5. WHEN a hospital admin views appointments THEN the System SHALL display all appointments for any internal service within the hospital

### Requirement 3: Independent Service Providers (Case 2)

**User Story:** As an independent healthcare provider, I want to operate my service without hospital affiliation, so that users can discover and book my services directly.

#### Acceptance Criteria

1. WHEN a provider registers without a parent_hospital_id THEN the System SHALL mark the provider as independent with is_independent set to true
2. WHEN a user searches for services by type THEN the System SHALL include independent providers in search results
3. WHEN a user filters by location THEN the System SHALL return independent providers matching the location criteria
4. WHEN an independent provider creates services THEN the System SHALL associate those services only with the provider without hospital linkage
5. THE System SHALL display independent providers separately from hospital-integrated services in search results

### Requirement 4: Linked and Restricted Services (Case 3)

**User Story:** As a provider with exclusive service relationships, I want to restrict certain services to only my patients, so that linked services are only accessible through my booking flow.

#### Acceptance Criteria

1. WHEN a provider creates a linked service relationship THEN the System SHALL store the relationship between the primary provider and the linked service provider
2. WHEN a user books an appointment with a primary provider THEN the System SHALL display only linked services associated with that provider
3. WHEN a user searches for services independently THEN the System SHALL exclude restricted linked services from general search results
4. WHEN a provider suggests a linked service during consultation THEN the System SHALL enable direct booking of the linked service
5. WHEN a linked service appointment is created THEN the System SHALL record the referring provider's ID in the appointment

### Requirement 5: Multi-Branch Management

**User Story:** As a provider with multiple locations, I want to manage different branches, so that users can book appointments at their preferred location.

#### Acceptance Criteria

1. WHEN a provider creates a branch THEN the System SHALL store branch information including name, location, address, phone, email, and is_main flag
2. WHEN a user views a provider profile THEN the System SHALL display all available branches with their locations
3. WHEN a user books an appointment THEN the System SHALL allow selection of a specific branch and store the branch_id in the appointment
4. WHEN a provider views appointments THEN the System SHALL filter appointments by branch when requested
5. WHEN a provider deletes a branch THEN the System SHALL remove the branch while preserving historical appointment data

### Requirement 6: Role-Based Admin Panels

**User Story:** As a user with a specific role, I want access to a role-appropriate admin panel, so that I can perform only the operations permitted for my role.

#### Acceptance Criteria

1. WHEN a patient logs in THEN the System SHALL provide access to view providers, book appointments, manage profile, and view medical records
2. WHEN a doctor logs in THEN the System SHALL provide access to manage schedule, view appointments, upload prescriptions, and manage patients
3. WHEN a lab admin logs in THEN the System SHALL provide access to manage tests, lab appointments, upload reports, and manage slots
4. WHEN a hospital admin logs in THEN the System SHALL provide access to manage internal providers, approve staff, manage departments, and view all hospital appointments
5. WHEN a super admin logs in THEN the System SHALL provide access to approve users, verify KYC, manage platform settings, view audit logs, and handle disputes
6. WHEN an employee logs in THEN the System SHALL provide limited access to check-in patients and perform basic operations without high-level settings access
7. WHEN an independent service admin logs in THEN the System SHALL provide access to manage appointments, staff, revenue tracking, and promotional offers

### Requirement 7: Provider Search and Discovery

**User Story:** As a user, I want to search for healthcare providers by multiple criteria, so that I can find the most suitable provider for my needs.

#### Acceptance Criteria

1. WHEN a user searches by service type THEN the System SHALL return all approved providers matching that service type
2. WHEN a user searches by location THEN the System SHALL return providers whose location matches the search query using case-insensitive partial matching
3. WHEN a user searches by specialty THEN the System SHALL return providers whose specialty matches the search query using case-insensitive partial matching
4. WHEN a user searches by name THEN the System SHALL return providers whose name matches the search query using case-insensitive partial matching
5. WHEN a user applies multiple filters THEN the System SHALL return providers matching all specified criteria
6. THE System SHALL display only approved providers in search results for non-admin users

### Requirement 8: Appointment Booking and Management

**User Story:** As a user, I want to book, view, and manage appointments with healthcare providers, so that I can schedule and track my healthcare services.

#### Acceptance Criteria

1. WHEN a user creates an appointment THEN the System SHALL store user_id, provider_id, service_id, branch_id, appointment_date, appointment_time, consultation_type, and notes
2. WHEN a user views their appointments THEN the System SHALL display all appointments with status indicators (pending, confirmed, cancelled, completed)
3. WHEN a provider views appointments THEN the System SHALL display all appointments for that provider with patient information
4. WHEN a provider updates appointment status THEN the System SHALL change the status and notify the patient
5. WHEN an appointment is created THEN the System SHALL set the initial status to pending and record the creation timestamp

### Requirement 9: Service and Availability Management

**User Story:** As a provider, I want to define my services and availability schedule, so that users can book appointments during my available time slots.

#### Acceptance Criteria

1. WHEN a provider creates a service THEN the System SHALL store service name, description, price, duration_minutes, and provider_id
2. WHEN a provider sets availability THEN the System SHALL store day_of_week (0-6) and time slots with availability status
3. WHEN a user views provider availability THEN the System SHALL display all available time slots organized by day of week
4. WHEN a provider updates a time slot THEN the System SHALL mark the slot as available or unavailable
5. THE System SHALL associate each service with exactly one provider

### Requirement 10: Provider KYC and Verification

**User Story:** As a super admin, I want to verify provider credentials through KYC documents, so that only qualified healthcare providers can offer services on the platform.

#### Acceptance Criteria

1. WHEN a provider uploads a KYC document THEN the System SHALL store the document with doc_type (medical_degree, medical_license, govt_id, professional_photo), file_url, and status set to pending
2. WHEN an admin reviews a document THEN the System SHALL allow updating the status to verified or rejected with optional remarks
3. WHEN a provider's documents are verified THEN the System SHALL update the provider's is_verified flag to true
4. WHEN a provider registration is pending THEN the System SHALL set provider status to pending and exclude them from public search results
5. WHEN an admin approves a provider THEN the System SHALL update provider status to approved and include them in search results
6. WHEN an admin rejects a provider THEN the System SHALL update provider status to rejected and store the rejection_reason

### Requirement 11: Payment Processing

**User Story:** As a user, I want to pay for appointments securely through integrated payment gateways, so that I can complete my booking and receive confirmation.

#### Acceptance Criteria

1. WHEN a user initiates payment THEN the System SHALL create a payment order with Cashfree gateway including amount, currency, and customer details
2. WHEN payment is successful THEN the System SHALL update the appointment status to confirmed and store the payment transaction details
3. WHEN payment fails THEN the System SHALL notify the user and maintain the appointment in pending status
4. WHEN a payment webhook is received THEN the System SHALL verify the webhook signature and update payment status accordingly
5. THE System SHALL support both sandbox and production payment modes based on configuration

### Requirement 12: Refund Management

**User Story:** As a user, I want to request refunds for cancelled or problematic appointments, so that I can recover my payment when services are not delivered.

#### Acceptance Criteria

1. WHEN a user requests a refund THEN the System SHALL create a refund record with payment_id, appointment_id, amount, reason, and status set to pending
2. WHEN an admin reviews a refund request THEN the System SHALL allow approval or rejection with status update
3. WHEN a refund is approved THEN the System SHALL update the status to approved and record the approver's user_id
4. WHEN a refund is processed THEN the System SHALL update the status to completed and record the processed_at timestamp
5. WHEN a provider views refunds THEN the System SHALL display all refund requests related to their appointments

### Requirement 13: Reviews and Ratings

**User Story:** As a user, I want to rate and review providers after appointments, so that I can share my experience and help other users make informed decisions.

#### Acceptance Criteria

1. WHEN a user submits a review THEN the System SHALL store user_id, provider_id, appointment_id, rating (1-5), and comment
2. WHEN a user attempts to review the same provider twice THEN the System SHALL reject the duplicate review
3. WHEN a review is submitted THEN the System SHALL recalculate the provider's average rating across all reviews
4. WHEN a user views a provider profile THEN the System SHALL display the provider's average rating and all individual reviews
5. THE System SHALL update the provider's rating field with the rounded average rating to one decimal place

### Requirement 14: Notifications System

**User Story:** As a user, I want to receive notifications about appointments and important events, so that I stay informed about my healthcare activities.

#### Acceptance Criteria

1. WHEN a notification is created THEN the System SHALL store user_id, title, message, type (info, success, warning, error), and is_read set to false
2. WHEN a user views notifications THEN the System SHALL display all notifications sorted by creation time in descending order
3. WHEN a user marks a notification as read THEN the System SHALL update the is_read flag to true
4. WHEN a user requests unread count THEN the System SHALL return the count of notifications where is_read is false
5. THE System SHALL support optional link URLs in notifications for navigation to relevant resources

### Requirement 15: SMS Notifications

**User Story:** As a user, I want to receive SMS notifications for OTP verification and appointment confirmations, so that I can verify my identity and stay updated via text messages.

#### Acceptance Criteria

1. WHEN a user requests OTP THEN the System SHALL generate a random 6-digit code and send it via Fast2SMS service
2. WHEN a user submits OTP for verification THEN the System SHALL validate the code against the stored OTP and expiration time
3. WHEN an appointment is confirmed THEN the System SHALL send an SMS notification to the user's registered phone number
4. WHEN SMS sending fails THEN the System SHALL log the error and continue processing without blocking the operation
5. THE System SHALL use the configured Fast2SMS API key, sender ID, and DLT route for all SMS communications

### Requirement 16: Medical Records Management

**User Story:** As a provider, I want to create and manage patient medical records, so that I can maintain comprehensive health information and share it when authorized.

#### Acceptance Criteria

1. WHEN a provider creates a medical record THEN the System SHALL store patient_id, document_ids, diagnosis, prescription, notes, provider_id, and appointment_id
2. WHEN a medical record is created THEN the System SHALL set is_shared to false and initialize an empty shared_with list
3. WHEN a provider shares a medical record THEN the System SHALL update is_shared to true and add recipient IDs to the shared_with list
4. WHEN a user views their medical records THEN the System SHALL display all records where they are the patient or are in the shared_with list
5. THE System SHALL associate each medical record with the creating provider and optionally with an appointment

### Requirement 17: In-Appointment Chat

**User Story:** As a user or provider, I want to exchange messages within an appointment context, so that I can communicate about the appointment details and follow-up.

#### Acceptance Criteria

1. WHEN a user or provider sends a message THEN the System SHALL store appointment_id, sender_id, sender_role (patient, provider), message text, and timestamp
2. WHEN a user views appointment messages THEN the System SHALL display all messages for that appointment sorted by creation time
3. WHEN a provider views their chats THEN the System SHALL display all appointments with messages grouped by appointment
4. THE System SHALL associate each message with exactly one appointment
5. THE System SHALL identify the sender's role as either patient or provider in each message

### Requirement 18: Video Consultation

**User Story:** As a user and provider, I want to conduct video consultations, so that I can receive or provide healthcare services remotely.

#### Acceptance Criteria

1. WHEN a provider creates a video room THEN the System SHALL generate a unique room_id and store room configuration
2. WHEN a user joins a video consultation THEN the System SHALL provide access to the Jitsi Meet room using the room_id
3. WHEN an appointment is created with consultation_type as video THEN the System SHALL enable video consultation features for that appointment
4. THE System SHALL integrate with Jitsi Meet for video conferencing functionality
5. THE System SHALL support both in-person and video consultation types for appointments

### Requirement 19: Revenue Analytics

**User Story:** As a provider, I want to track my revenue and appointment statistics, so that I can monitor my business performance over time.

#### Acceptance Criteria

1. WHEN a provider requests revenue analytics THEN the System SHALL calculate total revenue from completed appointments
2. WHEN a provider views analytics THEN the System SHALL display appointment counts grouped by status
3. WHEN a provider filters analytics by date range THEN the System SHALL return data only for appointments within the specified period
4. THE System SHALL calculate revenue based on service prices for completed appointments
5. THE System SHALL provide analytics data in a format suitable for dashboard visualization

### Requirement 20: Payout Account Management

**User Story:** As a provider, I want to manage my payout accounts, so that I can receive payments through my preferred method (UPI, bank, wallet).

#### Acceptance Criteria

1. WHEN a provider adds a payout account THEN the System SHALL store account_type (upi, bank, wallet), account details, account_holder_name, and is_primary flag
2. WHEN a provider adds a UPI account THEN the System SHALL store the upi_id
3. WHEN a provider adds a bank account THEN the System SHALL store account_number, ifsc_code, and account_holder_name
4. WHEN a provider sets an account as primary THEN the System SHALL update is_primary to true for that account and false for all other accounts
5. THE System SHALL set is_verified to false by default for new payout accounts pending verification


### Requirement 21: Additional Healthcare Services (Coming Soon Features)

**User Story:** As a user, I want to see upcoming healthcare services on the platform, so that I know what additional features will be available in the future.

#### Acceptance Criteria

1. WHEN a user views the services page THEN the System SHALL display a "Coming Soon" section with upcoming services including Medicines, Ambulance, Telemedicine, Home Healthcare, Disease Alerts, Insurance, Prescription Scanner, Read & Stay Well, Health Alarm, Sushruta+ AI, My Fitness, Meditation, and Blood Bank
2. WHEN a user clicks on a coming soon service THEN the System SHALL display a modal or page with service description and expected launch information
3. WHEN a user wants to be notified about a service launch THEN the System SHALL allow the user to subscribe for notifications
4. THE System SHALL store user interest data for each coming soon service
5. THE System SHALL display coming soon services with appropriate visual indicators (badges, labels) to distinguish them from active services

### Requirement 22: Medicines Service (Future)

**User Story:** As a user, I want to order medicines online, so that I can get prescriptions filled and delivered to my home.

#### Acceptance Criteria

1. WHEN the medicines service is launched THEN the System SHALL allow users to upload prescriptions and search for medicines
2. WHEN a user searches for medicines THEN the System SHALL display available medicines with prices from partnered pharmacies
3. WHEN a user places a medicine order THEN the System SHALL process payment and coordinate delivery
4. THE System SHALL verify prescriptions before processing medicine orders
5. THE System SHALL track medicine delivery status and provide updates to users

### Requirement 23: Ambulance Service (Future)

**User Story:** As a user, I want to book ambulance services in emergencies, so that I can get quick medical transportation.

#### Acceptance Criteria

1. WHEN the ambulance service is launched THEN the System SHALL allow users to request ambulances with location tracking
2. WHEN a user requests an ambulance THEN the System SHALL display available ambulances with estimated arrival time
3. WHEN an ambulance is booked THEN the System SHALL provide real-time tracking and driver contact information
4. THE System SHALL support emergency and non-emergency ambulance bookings
5. THE System SHALL integrate with ambulance service providers for availability and dispatch

### Requirement 24: Telemedicine Service (Future)

**User Story:** As a user, I want to consult doctors remotely via telemedicine, so that I can get medical advice without visiting a clinic.

#### Acceptance Criteria

1. WHEN the telemedicine service is launched THEN the System SHALL enable instant video consultations with available doctors
2. WHEN a user requests telemedicine THEN the System SHALL match them with doctors based on specialty and availability
3. WHEN a telemedicine session starts THEN the System SHALL provide video, audio, and chat capabilities
4. THE System SHALL allow doctors to prescribe medicines and order tests during telemedicine sessions
5. THE System SHALL store telemedicine consultation records for future reference

### Requirement 25: Home Healthcare Service (Future)

**User Story:** As a user, I want to book home healthcare services, so that I can receive medical care at home.

#### Acceptance Criteria

1. WHEN the home healthcare service is launched THEN the System SHALL allow users to book nurses, physiotherapists, and caregivers for home visits
2. WHEN a user books home healthcare THEN the System SHALL schedule visits and assign qualified healthcare professionals
3. WHEN a home visit is scheduled THEN the System SHALL provide professional details and estimated arrival time
4. THE System SHALL support recurring home healthcare appointments
5. THE System SHALL collect feedback and ratings for home healthcare professionals

### Requirement 26: Disease Alerts Service (Future)

**User Story:** As a user, I want to receive alerts about disease outbreaks in my area, so that I can take preventive measures.

#### Acceptance Criteria

1. WHEN the disease alerts service is launched THEN the System SHALL send notifications about disease outbreaks based on user location
2. WHEN a disease alert is issued THEN the System SHALL provide information about symptoms, prevention, and nearby healthcare facilities
3. WHEN a user views disease alerts THEN the System SHALL display current and historical alerts for their region
4. THE System SHALL integrate with health authorities for accurate disease outbreak data
5. THE System SHALL allow users to report symptoms and contribute to disease surveillance

### Requirement 27: Insurance Integration (Future)

**User Story:** As a user, I want to use my health insurance for appointments and services, so that I can reduce out-of-pocket expenses.

#### Acceptance Criteria

1. WHEN the insurance service is launched THEN the System SHALL allow users to link their health insurance policies
2. WHEN a user books an appointment THEN the System SHALL check insurance coverage and display applicable benefits
3. WHEN a user makes a payment THEN the System SHALL process insurance claims automatically
4. THE System SHALL integrate with major insurance providers for real-time verification
5. THE System SHALL provide users with claim status and reimbursement tracking

### Requirement 28: Prescription Scanner (Future)

**User Story:** As a user, I want to scan and digitize my prescriptions, so that I can maintain digital health records.

#### Acceptance Criteria

1. WHEN the prescription scanner is launched THEN the System SHALL allow users to capture prescription images using their device camera
2. WHEN a prescription is scanned THEN the System SHALL use OCR to extract medicine names, dosages, and instructions
3. WHEN prescription data is extracted THEN the System SHALL store it in the user's medical records
4. THE System SHALL allow users to set medication reminders based on scanned prescriptions
5. THE System SHALL enable users to reorder medicines directly from scanned prescriptions

### Requirement 29: Health Content Platform (Future)

**User Story:** As a user, I want to read health articles and stay informed, so that I can make better health decisions.

#### Acceptance Criteria

1. WHEN the Read & Stay Well service is launched THEN the System SHALL provide curated health articles, tips, and wellness content
2. WHEN a user browses health content THEN the System SHALL categorize articles by topics like nutrition, fitness, mental health, and disease prevention
3. WHEN a user reads an article THEN the System SHALL track reading history and recommend related content
4. THE System SHALL allow healthcare providers to publish verified health content
5. THE System SHALL support bookmarking and sharing of health articles

### Requirement 30: Health Alarm and Reminders (Future)

**User Story:** As a user, I want to set health reminders, so that I don't miss medications, appointments, or health checkups.

#### Acceptance Criteria

1. WHEN the health alarm service is launched THEN the System SHALL allow users to create custom health reminders
2. WHEN a reminder time arrives THEN the System SHALL send notifications via app, SMS, or email
3. WHEN a user sets medication reminders THEN the System SHALL track adherence and provide reports
4. THE System SHALL support recurring reminders for daily medications and periodic checkups
5. THE System SHALL allow users to snooze or mark reminders as completed

### Requirement 31: Sushruta+ AI Assistant (Future)

**User Story:** As a user, I want an AI health assistant, so that I can get instant answers to health questions and symptom analysis.

#### Acceptance Criteria

1. WHEN the Sushruta+ AI is launched THEN the System SHALL provide an AI chatbot for health queries
2. WHEN a user describes symptoms THEN the System SHALL analyze symptoms and suggest possible conditions
3. WHEN AI provides suggestions THEN the System SHALL recommend appropriate specialists and tests
4. THE System SHALL clarify that AI suggestions are not medical diagnoses and recommend consulting doctors
5. THE System SHALL learn from user interactions to improve response accuracy

### Requirement 32: Fitness Tracking (Future)

**User Story:** As a user, I want to track my fitness activities, so that I can monitor my health and wellness progress.

#### Acceptance Criteria

1. WHEN the My Fitness service is launched THEN the System SHALL allow users to log workouts, steps, and physical activities
2. WHEN a user tracks fitness THEN the System SHALL display progress charts and achievement milestones
3. WHEN a user sets fitness goals THEN the System SHALL provide personalized workout plans and reminders
4. THE System SHALL integrate with fitness wearables and health apps for automatic data sync
5. THE System SHALL allow users to share fitness achievements with friends or healthcare providers

### Requirement 33: Meditation and Mental Wellness (Future)

**User Story:** As a user, I want guided meditation sessions, so that I can improve my mental health and reduce stress.

#### Acceptance Criteria

1. WHEN the meditation service is launched THEN the System SHALL provide guided meditation sessions of varying durations
2. WHEN a user starts a meditation session THEN the System SHALL play audio guidance with calming background music
3. WHEN a user completes sessions THEN the System SHALL track meditation streaks and mindfulness progress
4. THE System SHALL offer meditation programs for specific needs like sleep, anxiety, and focus
5. THE System SHALL allow users to set daily meditation reminders

### Requirement 34: Blood Bank Service (Future)

**User Story:** As a user, I want to find blood donors and blood banks, so that I can arrange blood in emergencies.

#### Acceptance Criteria

1. WHEN the blood bank service is launched THEN the System SHALL allow users to search for blood availability by type and location
2. WHEN a user requests blood THEN the System SHALL connect them with nearby blood banks and registered donors
3. WHEN a user registers as a donor THEN the System SHALL store their blood type, location, and availability
4. THE System SHALL send notifications to donors when blood requests match their profile
5. THE System SHALL maintain a database of blood banks with real-time inventory updates

### Requirement 35: Coming Soon Service Management

**User Story:** As an admin, I want to manage coming soon services, so that I can control which services are displayed and when they launch.

#### Acceptance Criteria

1. WHEN an admin manages coming soon services THEN the System SHALL allow adding, editing, and removing services from the coming soon list
2. WHEN an admin activates a service THEN the System SHALL move it from coming soon to active services
3. WHEN users have subscribed for notifications THEN the System SHALL send launch announcements when a service goes live
4. THE System SHALL allow admins to set expected launch dates and service descriptions
5. THE System SHALL track user interest metrics for each coming soon service to prioritize development


### Requirement 36: Coming Soon Services UI/UX

**User Story:** As a user, I want to see all services with proper navigation tabs and buttons, so that I can easily explore both active and upcoming services.

#### Acceptance Criteria

1. WHEN a user views the main services page THEN the System SHALL display navigation tabs for all service categories including active and coming soon services
2. WHEN a user clicks on a service tab THEN the System SHALL display the corresponding service page or coming soon placeholder
3. WHEN a service is in coming soon status THEN the System SHALL display a button with "Coming Soon" badge that opens a modal with service details
4. WHEN a user clicks a coming soon button THEN the System SHALL show a modal with service description, expected launch date, and "Notify Me" option
5. THE System SHALL display all service buttons in a grid or list layout with icons, titles, and status indicators
6. THE System SHALL maintain consistent UI design for both active and coming soon service buttons
7. WHEN a user hovers over a coming soon service button THEN the System SHALL show a tooltip with brief service information
