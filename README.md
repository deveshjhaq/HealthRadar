# HealthRadar - Healthcare Management Platform

HealthRadar is a comprehensive healthcare management platform that connects patients with healthcare providers including doctors, dentists, labs, ultrasound centers, and hospitals. The platform enables appointment booking, video consultations, payment processing, and complete healthcare service management.

## 🎯 Platform Highlights

- **🏥 Multi-Provider Support**: Doctors, Dentists, Labs, Ultrasound Centers, Hospitals, and Other Healthcare Services
- **📱 End-to-End Patient Journey**: From search and booking to consultation and follow-up
- **💳 Integrated Payments**: Secure payment processing with Cashfree gateway
- **🎥 Video Consultations**: Built-in video calling with Jitsi Meet & ZegoCloud
- **📄 Medical Records Management**: Complete digital health records system
- **💬 Real-time Chat**: In-appointment messaging between patients and providers
- **🌍 Multi-language Support**: Access platform in multiple languages
- **📊 Advanced Analytics**: Revenue tracking and business insights for providers
- **✅ KYC Verification**: Complete document verification system for providers
- **🔔 Smart Notifications**: SMS and in-app notifications via Fast2SMS
- **🗺️ Location Services**: Google Maps integration for provider location and distance calculation
- **☁️ Cloud Storage**: Cloudinary integration for media file management
- **🔐 Role-Based Access Control**: Comprehensive permission system with employee role support
- **🏥 Hospital Integration**: Internal provider management and staff approval workflows
- **📝 Content Management**: Article creation and approval system for healthcare content
- **🔄 Appwrite Integration**: Hybrid MongoDB + Appwrite architecture for real-time features
- **👨‍👩‍👧‍👦 Family Management**: Add and manage family members for appointments
- **🚨 Disease Alerts**: Location-based disease outbreak notifications
- **🩸 Blood Bank Integration**: Blood bank search and donor registration system
- **📱 Native Android App**: Modern Android app with MVVM architecture and Jetpack Compose

## 🌟 Key Features

### For Patients (End Users)
- **User Registration & Authentication**: Secure signup and login with JWT-based authentication
- **Provider Search & Discovery**: Advanced search for healthcare providers by location, specialty, service type, and name
- **Appointment Booking**: Book appointments with doctors, dentists, labs, and other healthcare providers
- **Video Consultations**: Integrated video calling using Jitsi Meet for remote consultations with real-time communication
- **Payment Integration**: Secure payment processing via Cashfree payment gateway with order tracking
- **Document Management**: Upload and manage medical documents, prescriptions, and reports with secure storage
- **SMS Notifications**: Receive OTP for verification, appointment confirmations, and reminders via Fast2SMS
- **Reviews & Ratings**: Rate and review healthcare providers based on appointment experience
- **Profile Management**: Manage personal information and profile photos with image upload
- **Multi-language Support**: Access the platform in multiple languages with built-in internationalization
- **Chat Messaging**: Real-time messaging with healthcare providers within appointment context
- **Medical Records**: Access and manage personal medical records with sharing capabilities
- **Notifications System**: Receive in-app notifications for appointments, messages, and important updates
- **Appointment Details**: View comprehensive appointment information including status and history
- **Refund Requests**: Request refunds for cancelled or problematic appointments
- **Document Viewer**: View uploaded medical documents and reports
- **Coming Soon Services**: Express interest in upcoming healthcare services with notification system
- **Health Articles**: Browse and read educational health articles published by providers
- **Article Search**: Filter articles by category and search by keywords
- **Family Members Management**: Add and manage family members with profile details (name, relation, age, gender, phone)
- **Disease Alerts**: Location-based disease outbreak alerts with severity levels (critical, high, medium, low)
- **Blood Bank Finder**: Search blood banks by city and blood group availability
- **Blood Donor Registration**: Register as a blood donor with contact details and availability
- **Blood Request System**: Create urgent blood requests with hospital details and required units
- **Appwrite Real-time Sync**: Real-time data synchronization for appointments and notifications

### For Healthcare Providers (Doctors, Dentists, Labs, Ultrasound Centers)
- **Provider Profiles**: Create detailed profiles with specialty, experience, fees, and location
- **Service Management**: List and manage services offered with pricing and duration
- **Availability Management**: Set weekly availability with customizable time slots
- **Appointment Management**: View and manage patient appointments with status updates
- **Branch Management**: Manage multiple branches/locations with separate contact information
- **Dashboard**: Comprehensive provider dashboard for business management and analytics
- **Chat System**: Communicate with patients through secure messaging within appointments
- **KYC Documentation**: Upload and manage verification documents (medical degrees, licenses, ID proofs)
- **Revenue Analytics**: Track revenue, appointments, and financial performance over time
- **Payout Account Management**: Manage bank accounts, UPI, and wallet details for payment settlements
- **Offers & Promotions**: Create discount codes and promotional offers for patients
- **Document Approval Status**: Track verification status of submitted KYC documents
- **Refund Management**: View and process patient refund requests
- **Patient Medical Records**: Create and manage patient medical records with diagnosis and prescriptions
- **Video Room Management**: Create and manage video consultation rooms
- **Provider Chats**: Centralized chat interface to manage conversations with multiple patients
- **Appointment History**: Complete history of all appointments with filtering options
- **Linked Services**: Link to other healthcare providers for cross-referral and coordinated care
- **Provider Settings**: Manage notification preferences, availability, and booking configurations
- **Financial Summary**: View detailed financial reports and payout account information
- **Article Publishing**: Create and publish healthcare articles with admin approval workflow
- **Article Management**: View submission status, rejection reasons, and view counts
- **Rich Article Editor**: Publish articles with title, summary, content, category, images, and tags

### For Hospitals
- **Hospital Profiles**: Create and manage comprehensive hospital information
- **Staff Management**: Manage doctors and staff associated with the hospital
- **Facilities Listing**: Showcase hospital facilities and services
- **Dashboard**: Hospital-specific dashboard for management with provider oversight
- **Provider Association**: Link independent providers to hospital organization
- **Branch Coordination**: Coordinate multiple hospital branches and departments
- **Internal Provider Management**: Manage hospital-employed providers with approval workflows
- **Consolidated Appointments**: View and manage appointments across all hospital services
- **Revenue Analytics**: Track financial performance across all internal providers

### For Administrators
- **User Management**: View and manage all users across the platform
- **User Analytics**: Click on any user to view detailed insights including:
  - Last Login timestamp with IP address tracking
  - Last Active time for monitoring user engagement
  - Active Days count showing user lifetime activity
  - Device Information captured from user-agent headers
  - Total Actions performed by the user
  - Top Services Used with appointment counts per service type
- **Statistics Dashboard**: System-wide statistics including user counts, appointments, and revenue
- **User Suspension**: Suspend or activate user accounts for policy violations
- **Platform Monitoring**: Monitor platform activity and performance metrics with real-time audit logs
- **Provider Approval System**: Review and approve/reject provider registrations with KYC verification
- **Document Verification**: Verify provider KYC documents (degrees, licenses, IDs)
- **Audit Logs**: Complete audit trail of all system activities with user tracking, IP addresses, and device info
- **Pending Approvals**: Dashboard for managing pending provider verification requests
- **Offers Management**: Oversee platform-wide promotional offers and coupons
- **Banner Management**: Create and manage promotional banners for the platform
- **Refund Administration**: Approve or reject refund requests from patients
- **Article Moderation**: Review and approve/reject healthcare articles submitted by providers
- **Coming Soon Management**: Manage upcoming services and view user interest notifications
- **Role-Based Dashboards**: Specialized dashboards for patients, providers, hospitals, and admins
- **KYC Document Verification**: Review and approve provider identity and credential documents
- **Hospitals Management**: View all hospitals with provider counts, verify hospital credentials
- **Appointments Management**: View and monitor all appointments across the platform with filters
- **Analytics Dashboard**: View user growth trends, appointment distribution, revenue analytics with charts
- **FAQs Management**: Create, edit, and manage frequently asked questions with categories
- **Support Tickets System**: Manage customer support tickets with status, priority, and reply management

## 📋 System Architecture

### Backend (FastAPI + MongoDB + Appwrite)
- **Framework**: FastAPI (Python)
- **Primary Database**: MongoDB with Motor (async driver)
- **Real-time & Storage**: Appwrite (hybrid architecture for real-time features)
- **Authentication**: JWT tokens with bcrypt password hashing (72-hour expiration)
- **File Storage**: Local storage + Cloudinary integration + Appwrite storage
- **Payment Gateway**: Cashfree (supports both sandbox and production modes)
- **SMS Service**: Fast2SMS (OTP, confirmations, reminders)
- **Video Conferencing**: Jitsi Meet + ZegoCloud integration
- **Location Services**: Google Maps API + Geoapify (backup)
- **API Documentation**: Auto-generated with FastAPI/Swagger
- **Async Operations**: Full async/await support with Motor
- **Code Quality**: Black, Flake8, isort, mypy for linting and formatting
- **Testing**: Pytest with property-based testing using Hypothesis
- **Permission System**: Role-based access control with middleware
- **Audit Trail**: Comprehensive logging of all sensitive operations
- **Data Sync**: Automatic MongoDB ↔ Appwrite synchronization for real-time features

### Frontend (React)
- **Framework**: React 19
- **UI Library**: Radix UI components with Tailwind CSS
- **Routing**: React Router DOM v7
- **State Management**: React Context API
- **Form Handling**: React Hook Form with Zod validation
- **HTTP Client**: Axios with interceptors for authentication
- **Styling**: Tailwind CSS with custom animations
- **Internationalization**: Multi-language support built-in
- **Build Tool**: Create React App with CRACO for custom configuration
- **Notifications**: Sonner for toast notifications
- **Date Handling**: date-fns library
- **Carousel**: Embla Carousel for image galleries
- **Maps**: Google Maps integration for provider location
- **Video**: Jitsi Meet and ZegoCloud for video consultations
- **File Upload**: Cloudinary integration for media management
- **Content Management**: Rich article publishing and management interface
- **Real-time Features**: Appwrite SDK for real-time updates and storage
- **Components**: 20+ reusable components including Appwrite integrations

## 🚀 Getting Started

### Prerequisites
- Python 3.8 or higher
- Node.js 16 or higher
- MongoDB 4.4 or higher
- npm or yarn package manager

### Environment Variables

#### Backend Environment Variables (.env in backend directory)
```env
# Database Configuration
MONGO_URL=mongodb://localhost:27017
DB_NAME=healthradar

# Appwrite Configuration (Real-time & Storage)
APPWRITE_ENDPOINT=https://sgp.cloud.appwrite.io/v1
APPWRITE_PROJECT_ID=your_project_id
APPWRITE_API_KEY=your_api_key
APPWRITE_DATABASE_ID=healthradar-db
APPWRITE_ENABLED=true

# JWT Configuration
JWT_SECRET=your_jwt_secret_key_here
JWT_EXPIRATION_HOURS=72

# CORS Configuration
CORS_ORIGINS=http://localhost:3000,http://localhost:8000

# Application URL
APP_URL=http://localhost:8000

# Cashfree Payment Configuration
CASHFREE_APP_ID=your_cashfree_app_id
CASHFREE_SECRET_KEY=your_cashfree_secret_key
CASHFREE_MODE=sandbox  # or production for live payments
CASHFREE_API_VERSION=2023-08-01
CASHFREE_WEBHOOK_SECRET=your_webhook_secret

# Fast2SMS Configuration
FAST2SMS_API_KEY=your_fast2sms_api_key
FAST2SMS_SENDER_ID=HLTRAI  # Your SMS sender ID
FAST2SMS_ROUTE=dlt  # DLT route for regulated SMS

# Cloudinary Configuration (Optional)
CLOUDINARY_CLOUD_NAME=your_cloudinary_cloud_name
CLOUDINARY_API_KEY=your_cloudinary_api_key
CLOUDINARY_API_SECRET=your_cloudinary_api_secret
CLOUDINARY_ENABLED=false  # Set to true to enable Cloudinary

# Google Maps Configuration
GOOGLE_MAPS_API_KEY=your_google_maps_api_key

# Geoapify Configuration (Backup for location services)
GEOAPIFY_API_KEY=your_geoapify_api_key

# ZegoCloud Video Configuration
ZEGOCLOUD_APP_ID=1381103770
ZEGOCLOUD_SERVER_SECRET=your_zegocloud_server_secret
```

#### Frontend Environment Variables (.env in frontend directory)
```env
# Backend API URL
REACT_APP_API_URL=http://localhost:8000/api

# Backend base URL
REACT_APP_BACKEND_URL=http://localhost:8000

# Appwrite Configuration
REACT_APP_APPWRITE_ENDPOINT=https://sgp.cloud.appwrite.io/v1
REACT_APP_APPWRITE_PROJECT_ID=your_project_id
REACT_APP_APPWRITE_DATABASE_ID=healthradar-db
REACT_APP_APPWRITE_STORAGE_BUCKET_ID=your_bucket_id

# Optional: Enable visual editing tools (development only)
REACT_APP_ENABLE_VISUAL_EDITS=false
```

### Installation

#### Backend Setup
\`\`\`bash
# Navigate to backend directory
cd backend

# Create virtual environment
python -m venv venv

# Activate virtual environment
# On Windows:
venv\\Scripts\\activate
# On macOS/Linux:
source venv/bin/activate

# Install dependencies
pip install -r requirements.txt

# Create .env file with your configuration
# Edit .env with your settings

# Start the backend server
uvicorn server:app --reload --host 0.0.0.0 --port 8000
\`\`\`

#### Frontend Setup
\`\`\`bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install
# or
yarn install

# Create .env file with your configuration
# Edit .env with your settings

# Start the development server
npm start
# or
yarn start
\`\`\`

The application will be available at:
- Frontend: http://localhost:3000
- Backend API: http://localhost:8000
- API Documentation: http://localhost:8000/docs

## 📚 API Endpoints Overview

### Authentication & User Management
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - User login
- `GET /api/auth/me` - Get current user profile
- `GET /api/admin/users` - List all users (admin only)
- `PATCH /api/admin/users/{user_id}/suspend` - Suspend/activate user account

### Provider Management
- `POST /api/providers` - Create provider profile
- `GET /api/providers` - List all providers
- `GET /api/providers/{provider_id}` - Get provider details
- `POST /api/providers/search` - Search providers with filters
- `POST /api/providers/{provider_id}/documents` - Upload KYC documents
- `GET /api/providers/{provider_id}/documents` - Get provider documents
- `PATCH /api/admin/providers/{provider_id}/approve` - Approve provider
- `PATCH /api/admin/providers/{provider_id}/reject` - Reject provider
- `GET /api/admin/pending-approvals` - List pending provider approvals

### Hospital Management
- `POST /api/hospitals` - Create hospital profile
- `GET /api/hospitals` - List all hospitals
- `GET /api/hospitals/{hospital_id}` - Get hospital details
- `GET /api/hospitals/{hospital_id}/providers` - Get hospital staff

### Branch Management
- `POST /api/branches` - Create new branch
- `GET /api/branches/provider/{provider_id}` - List provider branches
- `GET /api/branches/{branch_id}` - Get branch details
- `DELETE /api/branches/{branch_id}` - Delete branch

### Service & Availability Management
- `POST /api/services` - Create service
- `GET /api/services/provider/{provider_id}` - List provider services
- `POST /api/availability` - Set availability
- `GET /api/availability/provider/{provider_id}` - Get provider availability

### Appointment Management
- `POST /api/appointments` - Book appointment
- `GET /api/appointments/user` - Get user appointments
- `GET /api/appointments/provider/{provider_id}` - Get provider appointments
- `PATCH /api/appointments/{appointment_id}/status` - Update appointment status
- `POST /api/appointments/{appointment_id}/messages` - Send message in appointment
- `GET /api/appointments/{appointment_id}/messages` - Get appointment messages
- `GET /api/chats/provider` - Get all provider chats

### Payment & Financial Management
- `POST /api/payments/create-order` - Create payment order
- `GET /api/payments/status/{order_id}` - Get payment status
- `POST /api/payments/webhook` - Payment webhook handler
- `POST /api/refunds` - Request refund
- `GET /api/refunds/provider` - Get provider refunds
- `PATCH /api/refunds/{refund_id}/approve` - Approve refund
- `POST /api/payout-accounts` - Add payout account
- `GET /api/payout-accounts` - Get payout accounts
- `GET /api/analytics/revenue` - Get revenue analytics

### Reviews & Ratings
- `POST /api/reviews` - Submit review
- `GET /api/reviews/provider/{provider_id}` - Get provider reviews

### Notifications
- `POST /api/notifications` - Create notification
- `GET /api/notifications/user` - Get user notifications
- `PATCH /api/notifications/{notification_id}/read` - Mark as read
- `GET /api/notifications/unread/count` - Get unread count

### SMS Services
- `POST /api/sms/send-otp` - Send OTP
- `POST /api/sms/verify-otp` - Verify OTP

### File Upload
- `POST /api/upload/document` - Upload document
- `POST /api/upload/profile-photo` - Upload profile photo
- `GET /api/documents/user` - Get user documents

### Location Services
- `GET /api/location/geocode` - Geocode address to coordinates
- `GET /api/location/reverse-geocode` - Convert coordinates to address
- `GET /api/providers/nearby` - Find providers within radius

### Video Consultation
- `POST /api/video/create-room` - Create video room
- `GET /api/video/room/{room_id}` - Get room details
- `POST /api/video/token` - Generate ZegoCloud token

### Medical Records
- `POST /api/medical-records` - Create medical record
- `GET /api/medical-records/patient/{patient_id}` - Get patient records
- `POST /api/medical-records/{record_id}/share` - Share medical record

### Financial Management
- `GET /api/analytics/revenue` - Get revenue analytics (restricted for employees)
- `POST /api/payout-accounts` - Add payout account (restricted for employees)
- `GET /api/payout-accounts` - Get payout accounts (restricted for employees)
- `PATCH /api/payout-accounts/{account_id}/set-primary` - Set primary payout account
- `GET /api/providers/{provider_id}/financial-summary` - Get financial summary (restricted)

### Refund Management
- `POST /api/refunds` - Request refund
- `GET /api/refunds/provider` - Get provider refunds
- `PATCH /api/refunds/{refund_id}/approve` - Approve refund

### Chat & Messaging
- `POST /api/appointments/{appointment_id}/messages` - Send message in appointment
- `GET /api/appointments/{appointment_id}/messages` - Get appointment messages
- `GET /api/chats/provider` - Get all provider chats

### Content Management
- `POST /api/articles` - Create article
- `GET /api/articles` - List articles
- `GET /api/articles/{article_id}` - Get article details
- `GET /api/articles/my-articles/list` - Get author's articles
- `GET /api/admin/pending-articles` - List pending articles (admin)
- `PATCH /api/admin/articles/{article_id}/approve` - Approve article (admin)
- `PATCH /api/admin/articles/{article_id}/reject` - Reject article (admin)

### Coming Soon Services
- `POST /api/coming-soon-services` - Create coming soon service (admin)
- `GET /api/coming-soon-services` - List coming soon services
- `GET /api/coming-soon-services/{service_id}` - Get service details
- `PATCH /api/coming-soon-services/{service_id}` - Update service (admin)
- `DELETE /api/coming-soon-services/{service_id}` - Delete service (admin)
- `POST /api/coming-soon-services/{service_id}/activate` - Activate service (admin)
- `POST /api/coming-soon-services/{service_id}/notify-me` - Express interest
- `GET /api/service-interests/user` - Get user's service interests
- `DELETE /api/service-interests/{interest_id}` - Remove interest
- `GET /api/coming-soon-services/{service_id}/interest-count` - Get interest count

### Provider Management (Extended)
- `PATCH /api/providers/{provider_id}/settings` - Update provider settings (restricted)
- `POST /api/appointments/{appointment_id}/check-in` - Check in patient (employee accessible)

### Role-Based Dashboards
- `GET /api/dashboard/patient` - Patient dashboard (end_user only)
- `GET /api/dashboard/provider` - Provider dashboard (providers only)
- `GET /api/dashboard/hospital` - Hospital dashboard (hospital only)
- `GET /api/dashboard/admin` - Admin dashboard (admin only)

### Offers & Promotions
- `POST /api/offers` - Create offer
- `GET /api/offers` - List offers
- `DELETE /api/offers/{offer_id}` - Delete offer
- `POST /api/banners` - Create banner
- `GET /api/banners` - List banners

### Admin & Analytics
- `GET /api/admin/stats` - Get platform statistics
- `GET /api/audit-logs` - Get audit logs
- `GET /api/admin/users` - List all users with complete profile data
- `GET /api/admin/users/{user_id}/analytics` - Get detailed user analytics including:
  - Last login timestamp and IP address
  - Last active timestamp for engagement tracking
  - Active days count (lifetime activity)
  - Device information from user-agent
  - Total actions performed
  - Top services used with appointment counts per service type
- `GET /api/admin/hospitals` - List all hospitals with provider counts
- `PATCH /api/admin/hospitals/{hospital_id}/verify` - Verify hospital credentials
- `GET /api/admin/appointments` - Get all appointments with enriched data
- `GET /api/admin/analytics/overview` - Get analytics (user growth, appointments, revenue)
- `GET /api/admin/refunds` - Get all refund requests
- `PATCH /api/admin/refunds/{refund_id}/approve` - Approve refund
- `PATCH /api/admin/refunds/{refund_id}/reject` - Reject refund with reason
- `GET /api/admin/support-tickets` - Get all support tickets
- `GET /api/admin/support-tickets/{ticket_id}` - Get single ticket details
- `PATCH /api/admin/support-tickets/{ticket_id}/status` - Update ticket status
- `PATCH /api/admin/support-tickets/{ticket_id}/priority` - Update ticket priority
- `PATCH /api/admin/support-tickets/{ticket_id}/assign` - Assign ticket to admin
- `POST /api/admin/support-tickets/{ticket_id}/reply` - Add admin reply to ticket

### Support Tickets (User)
- `POST /api/support-tickets` - Create new support ticket
- `GET /api/support-tickets/my` - Get user's support tickets

### Family Members Management
- `GET /api/family-members` - Get user's family members
- `POST /api/family-members` - Add new family member
- `PUT /api/family-members/{member_id}` - Update family member
- `DELETE /api/family-members/{member_id}` - Delete family member

### Disease Alerts
- `GET /api/disease-alerts` - Get disease alerts by city
- `POST /api/admin/disease-alerts` - Create disease alert (admin only)

### Blood Bank Services
- `GET /api/blood-banks` - Search blood banks by city and blood group
- `POST /api/blood-donors` - Register as blood donor
- `GET /api/blood-requests` - Get active blood requests
- `POST /api/blood-requests` - Create blood request

### Appwrite Integration
- `POST /api/appwrite/database/{collection_id}/documents` - Create Appwrite document
- `GET /api/appwrite/database/{collection_id}/documents/{document_id}` - Get Appwrite document
- `PUT /api/appwrite/database/{collection_id}/documents/{document_id}` - Update Appwrite document
- `DELETE /api/appwrite/database/{collection_id}/documents/{document_id}` - Delete Appwrite document
- `POST /api/appwrite/storage/files` - Upload file to Appwrite storage
- `GET /api/appwrite/storage/files/{file_id}` - Get file from Appwrite storage

## 📚 API Documentation

See the comprehensive API documentation in the [API Endpoints Overview](#-api-endpoints-overview) section above or access the interactive API docs at http://localhost:8000/docs when running the backend server.

## 🗂️ Project Structure

```
HealthRadar/
├── backend/
│   ├── server.py              # Main FastAPI application (5700+ lines)
│   ├── requirements.txt       # Python dependencies
│   ├── api_integrations.py    # OTP, Cloudinary, Maps, ZegoCloud integrations
│   ├── services/
│   │   ├── payment_service.py       # Cashfree payment integration
│   │   ├── sms_service.py           # Fast2SMS integration
│   │   ├── cloudinary_service.py    # Cloudinary file storage
│   │   ├── imagekit_service.py      # ImageKit integration
│   │   ├── appwrite_service.py      # Appwrite API integration
│   │   └── appwrite_sync_service.py # MongoDB ↔ Appwrite sync
│   ├── routes/
│   │   └── medical_records.py # Medical records routes (modular)
│   └── uploads/               # Local file storage
│       ├── documents/         # Medical documents
│       ├── prescriptions/     # Prescriptions
│       ├── reports/           # Lab reports
│       └── profiles/          # Profile photos
├── frontend/
│   ├── public/
│   │   └── index.html         # HTML template
│   ├── src/
│   │   ├── App.js             # Main React component
│   │   ├── pages/             # Page components (25+ pages)
│   │   │   ├── LandingPage.jsx
│   │   │   ├── AuthPage.jsx
│   │   │   ├── PatientAuth.jsx
│   │   │   ├── BusinessAuth.jsx
│   │   │   ├── PatientDashboard.jsx
│   │   │   ├── Dashboard.jsx
│   │   │   ├── ProviderDashboard.jsx
│   │   │   ├── HospitalDashboard.jsx
│   │   │   ├── AdminPanel.jsx
│   │   │   ├── ProviderProfile.jsx
│   │   │   ├── BookingPage.jsx
│   │   │   ├── SearchResults.jsx
│   │   │   ├── AppointmentDetails.jsx
│   │   │   ├── BranchManagement.jsx
│   │   │   ├── LinkedServiceBooking.jsx
│   │   │   ├── ArticlesPage.jsx
│   │   │   ├── ServicesPage.jsx
│   │   │   ├── BloodBankPage.jsx
│   │   │   ├── HealthAlarmsPage.jsx
│   │   │   ├── APITestPage.jsx
│   │   │   └── admin/         # Admin pages
│   │   │       ├── AdminLayout.jsx
│   │   │       ├── AdminDashboard.jsx
│   │   │       ├── ProvidersPending.jsx
│   │   │       ├── UsersManagement.jsx
│   │   │       ├── HospitalsManagement.jsx
│   │   │       ├── AppointmentsManagement.jsx
│   │   │       ├── AnalyticsPage.jsx
│   │   │       ├── FAQsManagement.jsx
│   │   │       ├── SupportTickets.jsx
│   │   │       ├── FinanceRefunds.jsx
│   │   │       ├── ContentManagement.jsx
│   │   │       └── SettingsPage.jsx
│   │   ├── components/        # Reusable components (20+ components)
│   │   │   ├── VideoCall.jsx
│   │   │   ├── AppointmentChat.jsx
│   │   │   ├── ProviderChats.jsx
│   │   │   ├── KYCUpload.jsx
│   │   │   ├── ReviewSection.jsx
│   │   │   ├── FileUpload.jsx
│   │   │   ├── PaymentGateway.jsx
│   │   │   ├── LanguageSelector.jsx
│   │   │   ├── GoogleMap.jsx
│   │   │   ├── LocationSearch.jsx
│   │   │   ├── ArticlePublisher.jsx
│   │   │   ├── ComingSoonModal.jsx
│   │   │   ├── LinkedServicesSelector.jsx
│   │   │   ├── ServiceCard.jsx
│   │   │   ├── FamilyMembers.jsx
│   │   │   ├── DiseaseAlerts.jsx
│   │   │   ├── AppwriteDatabase.jsx
│   │   │   ├── AppwriteStorage.jsx
│   │   │   ├── BannerSlider.jsx
│   │   │   ├── FAQSection.jsx
│   │   │   └── ui/            # Radix UI components
│   │   ├── contexts/          # React contexts
│   │   │   ├── LanguageContext.js
│   │   │   └── ThemeContext.js
│   │   ├── hooks/             # Custom React hooks
│   │   │   └── use-toast.js
│   │   ├── translations/      # i18n translations
│   │   │   └── translations.js
│   │   └── lib/               # Utility libraries
│   ├── plugins/               # Custom webpack/build plugins
│   │   ├── visual-edits/      # Visual editing tools
│   │   └── health-check/      # Health check plugins
│   ├── package.json           # Node.js dependencies
│   ├── tailwind.config.js     # Tailwind CSS configuration
│   └── craco.config.js        # CRACO configuration
├── android/                   # Native Android Application
│   ├── app/
│   │   ├── src/
│   │   │   └── main/
│   │   │       ├── data/      # Data layer (Room, Retrofit)
│   │   │       ├── domain/    # Domain layer (Use cases)
│   │   │       ├── presentation/ # UI layer (Compose)
│   │   │       └── di/        # Dependency injection
│   │   ├── build.gradle.kts
│   │   └── google-services.json
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── README.md
├── tests/                     # Comprehensive test suite (35+ test files)
│   ├── test_role_based_access_control.py
│   ├── test_dashboard_integration.py
│   ├── test_employee_role_integration.py
│   ├── test_permission_middleware.py
│   ├── test_property_*.py     # Property-based tests with Hypothesis
│   └── __init__.py
├── test_reports/              # Test result reports
│   └── iteration_1.json
├── backend_test.py            # Backend API tests
├── README.md                  # This file
├── DEPLOYMENT.md              # Deployment guide
├── MONGODB_APPWRITE_INTEGRATION.md  # Hybrid architecture docs
├── ROLE_BASED_ACCESS_CONTROL_IMPLEMENTATION.md
├── DASHBOARD_IMPLEMENTATION_SUMMARY.md
├── COMPLETE_API_INTEGRATION_SUMMARY.md
├── ACTUAL_IMPLEMENTATION_STATUS.md
└── Additional documentation files for various features
```

### For Employees (Limited Operational Access)
- **Patient Check-In**: Check in patients for appointments with timestamp tracking
- **Basic Operations**: Perform day-to-day operational tasks without financial access
- **Restricted Access**: Cannot access financial data, revenue analytics, or high-level settings
- **Audit Trail**: All employee actions are logged for accountability

## 📱 Supported User Roles

1. **end_user**: Regular patients
2. **doctor**: Medical doctors
3. **dentist**: Dental practitioners
4. **lab**: Laboratory services
5. **ultrasound**: Ultrasound/radiology centers
6. **other_service**: Other healthcare services
7. **hospital**: Hospital organizations
8. **employee**: Limited operational staff (check-in, basic tasks)
9. **admin**: System administrators

## 💡 Technical Features

### Core Capabilities
- **130+ API Endpoints**: Comprehensive REST API covering all healthcare operations
- **Role-Based Dashboards**: Specialized views for 4 different user types
- **Property-Based Testing**: 35+ test files with Hypothesis for system invariants
- **Real-time Notifications**: SMS, in-app, and email notification systems
- **Multi-Provider Architecture**: Support for 7 different healthcare provider types
- **Comprehensive Audit Trail**: All sensitive operations logged with user attribution
- **Admin Panel Features**: Complete management system for hospitals, appointments, analytics, FAQs, and support tickets
- **Hybrid Database Architecture**: MongoDB (primary) + Appwrite (real-time) for optimal performance
- **Native Mobile App**: Android app with MVVM architecture and Jetpack Compose

### Communication & Notifications
- **SMS Integration**: OTP verification, appointment confirmations, and reminders via Fast2SMS
- **In-App Notifications**: Real-time notification system with read/unread tracking
- **Chat System**: Secure messaging within appointment context with message history
- **Email Notifications**: Appointment and system email notifications
- **Service Interest Notifications**: Alert users when coming soon services become available
- **Disease Alert System**: Location-based outbreak notifications with severity levels

### Payment & Financial
- **Payment Gateway**: Cashfree integration with both sandbox and production support
- **Refund Management**: Complete refund request and approval workflow
- **Payout Accounts**: Multiple payout options (UPI, Bank, Wallet) for providers
- **Revenue Analytics**: Detailed financial tracking and reporting
- **Offers & Coupons**: Discount system with percentage and flat discounts

### Document & Media Management
- **File Upload**: Support for images (JPG, PNG, WEBP) and documents (PDF, DOC)
- **Cloudinary Integration**: Cloud storage for media files with automatic optimization
- **Appwrite Storage**: Real-time file storage with access control
- **Local Storage**: Built-in local file storage system as fallback
- **Medical Records**: Digital health records with sharing capabilities and access control
- **KYC Documents**: Support for degrees, licenses, IDs, and professional photos with verification status
- **Document Categorization**: Organized storage for prescriptions, reports, and medical documents

### Search & Discovery
- **Advanced Search**: Filter by location, specialty, service type, and name with multi-filter logic
- **Provider Profiles**: Detailed profiles with ratings, experience, and services
- **Hospital Listings**: Complete hospital information with staff details and internal services
- **Branch Support**: Multi-location support for providers with branch-specific appointments
- **Linked Services Filtering**: View only providers linked to a primary healthcare provider
- **Coming Soon Services**: Browse and express interest in upcoming healthcare services
- **Distance Calculation**: Find nearby providers using Google Maps geolocation
- **Approved Providers Only**: Search excludes pending and rejected providers
- **Blood Bank Search**: Find blood banks by city and blood group availability

### Scheduling & Appointments
- **Weekly Availability**: Customizable time slots per day of week
- **Appointment Booking**: Complete booking workflow with confirmation
- **Status Management**: Track appointments (pending, confirmed, completed, cancelled)
- **Branch Selection**: Book at specific provider branches
- **Family Member Appointments**: Book appointments for family members

### Video Consultations
- **Jitsi Meet Integration**: Secure video conferencing with screen sharing
- **ZegoCloud Integration**: Alternative video solution with token-based authentication
- **Room Management**: Create and manage video consultation rooms with unique identifiers
- **In-Consultation Chat**: Text chat during video calls
- **Multi-User Support**: Support for one-on-one consultations

### Administrative Features
- **Audit Logs**: Complete activity tracking with user and action details, IP addresses, and device info
- **User Management**: Suspend/activate users and view all platform users with detailed analytics
- **User Insights Modal**: Click on any user to view:
  - Last login timestamp with formatted date/time
  - Last login IP address for security monitoring
  - Last active timestamp for engagement tracking
  - Active days count showing lifetime activity
  - Device information extracted from user-agent headers
  - Total actions performed across the platform
  - Top services used with appointment counts per service type
- **Provider Approval**: Review and verify provider KYC documents with approval/rejection workflow
- **Platform Statistics**: Dashboard with key metrics and analytics across all user types
- **Banner Management**: Promotional banners for platform homepage
- **Article Moderation**: Review and approve healthcare content before publication
- **Role-Based Dashboards**: Specialized views for patients, providers, hospitals, and admins
- **Coming Soon Service Management**: Manage upcoming services and track user interest
- **Permission Middleware**: Fine-grained access control with role and resource validation
- **Employee Access Control**: Restrict employee access to operational tasks only
- **Real-time Tracking**: IP address and device capture on login/registration for security audit
- **Disease Alert Management**: Create and manage location-based disease outbreak alerts

### Internationalization
- **Multi-language Support**: Built-in i18n with translation files
- **Language Selector**: Easy language switching for users
- **Localized Content**: All UI text available in multiple languages

### Location & Maps
- **Google Maps Integration**: Address geocoding and reverse geocoding
- **Distance Calculation**: Calculate distance between patient and providers
- **Nearby Provider Search**: Find providers within specified radius
- **Map Display**: Interactive maps for provider locations
- **Geoapify Backup**: Alternative geocoding service for reliability

### Family & Health Management
- **Family Members**: Add and manage family member profiles with complete details
- **Relationship Tracking**: Track family relationships (parent, child, sibling, spouse, etc.)
- **Family Appointments**: Book appointments on behalf of family members
- **Health Monitoring**: Monitor family health records and appointments

### Community Health Features
- **Disease Alerts**: Location-based disease outbreak notifications
- **Severity Levels**: Critical, high, medium, and low severity classifications
- **Blood Bank Network**: Comprehensive blood bank directory
- **Blood Donor Registry**: Register and manage blood donor profiles
- **Emergency Blood Requests**: Create urgent blood requirement requests
- **Blood Group Matching**: Smart matching for blood requests

### Appointment & Booking Features
- **Consultation Type Validation**: Enforce valid consultation types (in-person/online) per service
- **Initial Appointment Status**: All appointments start as "pending" for provider review
- **Branch-Specific Booking**: Book appointments at specific provider branches
- **Hospital Context Appointments**: Track which hospital facilitated the appointment
- **Duplicate Review Prevention**: Users can only review appointments once
- **Appointment Data Completeness**: Comprehensive data capture including patient info and timestamps
- **Status Workflow**: Track appointments through pending → confirmed → completed → cancelled states
- **Payment Integration**: Link appointments to payment orders and track payment status

### Provider Relationship Management
- **Linked Services**: Providers can link to complementary healthcare services
- **Hospital-Provider Linkage**: Track relationships between hospitals and providers
- **Independent Provider Flag**: Identify providers not associated with any hospital
- **Service-Provider Relationship**: Maintain proper foreign key relationships between services and providers
- **Internal vs External Services**: Distinguish hospital-integrated vs independent services

### Content & Information Management
- **Healthcare Articles**: Providers can publish educational health content
- **Article Approval Workflow**: Admin moderation before public visibility
- **Coming Soon Services**: Manage and promote upcoming service offerings
- **User Interest Tracking**: Track user interest in unreleased services
- **Notification System**: Alert interested users when services launch
- **FAQ Management**: Comprehensive FAQ system with category organization

### Real-time & Sync Features
- **Appwrite Integration**: Hybrid architecture for real-time updates
- **Automatic Data Sync**: MongoDB ↔ Appwrite synchronization
- **Real-time Notifications**: Instant updates for appointments and messages
- **Live Chat**: Real-time messaging with Appwrite backend
- **File Sync**: Synchronized file storage across platforms

## 🔐 Security Features

- **JWT Authentication**: Secure token-based authentication with 72-hour expiration
- **Password Hashing**: bcrypt for secure password storage
- **CORS Protection**: Configurable CORS origins
- **Input Validation**: Pydantic models for data validation
- **File Upload Validation**: Type and size restrictions
- **HTTPS**: SSL/TLS encryption in production
- **Role-Based Access Control**: Comprehensive permission system with role validation
- **Resource Ownership Validation**: Ensure users can only access their own data
- **Permission Middleware**: Fine-grained access control for sensitive operations
- **Audit Logging**: Track all sensitive operations with user attribution
- **OTP Verification**: Secure phone number verification via SMS

## 🧪 Testing

### Backend Testing
```bash
# Run backend API tests (from project root)
python backend_test.py

# Or run property-based tests from tests/ directory
python -m pytest tests/

# Run specific test categories
python -m pytest tests/test_property_*.py  # Property-based tests
python -m pytest tests/test_role_based_access_control.py  # RBAC tests
python -m pytest tests/test_dashboard_integration.py  # Dashboard tests
```

### Property-Based Testing
The project uses Hypothesis for property-based testing to verify system invariants:
- Appointment data completeness
- Duplicate review prevention
- Consultation type validation
- JWT token expiration
- Password encryption
- Revenue calculation accuracy
- And 20+ more property tests

### Frontend Testing
\`\`\`bash
cd frontend
npm test
\`\`\`

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (\`git checkout -b feature/AmazingFeature\`)
3. Commit your changes (\`git commit -m 'Add some AmazingFeature'\`)
4. Push to the branch (\`git push origin feature/AmazingFeature\`)
5. Open a Pull Request

## 📱 Native Android Application

HealthRadar includes a native Android application built with modern Android development practices:

### Android Tech Stack
- **Language**: Kotlin 1.9.20
- **UI Framework**: Jetpack Compose with Material Design 3
- **Architecture**: MVVM with Clean Architecture
- **Dependency Injection**: Hilt
- **Networking**: Retrofit + OkHttp
- **Local Database**: Room
- **Image Loading**: Coil
- **Async Operations**: Kotlin Coroutines + Flow
- **Video Calls**: Jitsi Meet SDK
- **Payments**: Cashfree SDK
- **Testing**: JUnit 5, MockK, Kotest Property Testing
- **Firebase**: Analytics, Crashlytics, Cloud Messaging

### Android Features
- Native video consultations with Jitsi Meet
- Offline-first architecture with Room database
- Material Design 3 theming with dynamic colors
- Push notifications via Firebase Cloud Messaging
- Secure payment processing with Cashfree
- Image optimization and caching with Coil
- Type-safe navigation with Compose Navigation
- Reactive UI with Flow and StateFlow

### Android Build Variants
- **Debug**: Points to local backend (10.0.2.2:8000)
- **Release**: Production backend with ProGuard optimization

For detailed Android setup instructions, see `android/README.md`

## 🌐 Platform Compatibility

- **Web**: React-based responsive web application
- **Android**: Native Android app (Android 7.0+)
- **iOS**: Planned for future release
- **Desktop**: Web application works on desktop browsers

## 📄 License

This project is licensed under the MIT License.

## 📞 Support

For support, please create an issue in the GitHub repository or contact the development team.

## 📚 Additional Documentation

- `MONGODB_APPWRITE_INTEGRATION.md` - Hybrid database architecture guide
- `DEPLOYMENT.md` - Production deployment instructions
- `ROLE_BASED_ACCESS_CONTROL_IMPLEMENTATION.md` - RBAC system details
- `android/README.md` - Android app setup and architecture
- `android/FIREBASE_SETUP.md` - Firebase configuration guide
- `android/NETWORK_LAYER_IMPLEMENTATION.md` - Android networking details

---

© 2025 HealthRadar. All rights reserved.
