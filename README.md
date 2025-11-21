# HealthRadar - Healthcare Management Platform

HealthRadar is a comprehensive healthcare management platform that connects patients with healthcare providers including doctors, dentists, labs, ultrasound centers, and hospitals. The platform enables appointment booking, video consultations, payment processing, and complete healthcare service management.

## 🎯 Platform Highlights

- **🏥 Multi-Provider Support**: Doctors, Dentists, Labs, Ultrasound Centers, Hospitals, and Other Healthcare Services
- **📱 End-to-End Patient Journey**: From search and booking to consultation and follow-up
- **💳 Integrated Payments**: Secure payment processing with Cashfree gateway
- **🎥 Video Consultations**: Built-in Jitsi Meet video calling
- **📄 Medical Records Management**: Complete digital health records system
- **💬 Real-time Chat**: In-appointment messaging between patients and providers
- **🌍 Multi-language Support**: Access platform in multiple languages
- **📊 Advanced Analytics**: Revenue tracking and business insights for providers
- **✅ KYC Verification**: Complete document verification system for providers
- **🔔 Smart Notifications**: SMS and in-app notifications for appointments and updates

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

### For Hospitals
- **Hospital Profiles**: Create and manage comprehensive hospital information
- **Staff Management**: Manage doctors and staff associated with the hospital
- **Facilities Listing**: Showcase hospital facilities and services
- **Dashboard**: Hospital-specific dashboard for management with provider oversight
- **Provider Association**: Link independent providers to hospital organization
- **Branch Coordination**: Coordinate multiple hospital branches and departments

### For Administrators
- **User Management**: View and manage all users across the platform
- **Statistics Dashboard**: System-wide statistics including user counts, appointments, and revenue
- **User Suspension**: Suspend or activate user accounts for policy violations
- **Platform Monitoring**: Monitor platform activity and performance metrics
- **Provider Approval System**: Review and approve/reject provider registrations with KYC verification
- **Document Verification**: Verify provider KYC documents (degrees, licenses, IDs)
- **Audit Logs**: Complete audit trail of all system activities with user tracking
- **Pending Approvals**: Dashboard for managing pending provider verification requests
- **Offers Management**: Oversee platform-wide promotional offers and coupons
- **Banner Management**: Create and manage promotional banners for the platform
- **Refund Administration**: Approve or reject refund requests from patients

## 📋 System Architecture

### Backend (FastAPI + MongoDB)
- **Framework**: FastAPI (Python)
- **Database**: MongoDB with Motor (async driver)
- **Authentication**: JWT tokens with bcrypt password hashing
- **File Storage**: Local storage + Cloudinary integration (optional)
- **Payment Gateway**: Cashfree (supports both sandbox and production modes)
- **SMS Service**: Fast2SMS (OTP, confirmations, reminders)
- **Video Conferencing**: Jitsi Meet integration
- **API Documentation**: Auto-generated with FastAPI/Swagger
- **Async Operations**: Full async/await support with Motor
- **Code Quality**: Black, Flake8, isort, mypy for linting and formatting
- **Testing**: Pytest for automated testing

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
```

#### Frontend Environment Variables (.env in frontend directory)
```env
# Backend API URL
REACT_APP_API_URL=http://localhost:8000/api

# Optional: Enable visual editing tools (development only)
REACT_APP_ENABLE_VISUAL_EDITS=false

# Backend base URL
REACT_APP_BACKEND_URL=http://localhost:8000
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

### Video Consultation
- `POST /api/video/create-room` - Create video room
- `GET /api/video/room/{room_id}` - Get room details

### Medical Records
- `POST /api/medical-records` - Create medical record
- `GET /api/medical-records/patient/{patient_id}` - Get patient records
- `POST /api/medical-records/{record_id}/share` - Share medical record

### Offers & Promotions
- `POST /api/offers` - Create offer
- `GET /api/offers` - List offers
- `DELETE /api/offers/{offer_id}` - Delete offer
- `POST /api/banners` - Create banner
- `GET /api/banners` - List banners

### Admin & Analytics
- `GET /api/admin/stats` - Get platform statistics
- `GET /api/audit-logs` - Get audit logs

## 📚 API Documentation

See the comprehensive API documentation in the [API Endpoints Overview](#-api-endpoints-overview) section above or access the interactive API docs at http://localhost:8000/docs when running the backend server.

## 🗂️ Project Structure

```
HealthRadar/
├── backend/
│   ├── server.py              # Main FastAPI application
│   ├── requirements.txt       # Python dependencies
│   ├── services/
│   │   ├── payment_service.py # Cashfree payment integration
│   │   ├── sms_service.py     # Fast2SMS integration
│   │   └── cloudinary_service.py # Cloudinary file storage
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
│   │   ├── pages/             # Page components
│   │   │   ├── LandingPage.jsx
│   │   │   ├── AuthPage.jsx
│   │   │   ├── PatientAuth.jsx
│   │   │   ├── BusinessAuth.jsx
│   │   │   ├── Dashboard.jsx
│   │   │   ├── ProviderDashboard.jsx
│   │   │   ├── HospitalDashboard.jsx
│   │   │   ├── AdminPanel.jsx
│   │   │   ├── ProviderProfile.jsx
│   │   │   ├── BookingPage.jsx
│   │   │   ├── SearchResults.jsx
│   │   │   ├── AppointmentDetails.jsx
│   │   │   └── BranchManagement.jsx
│   │   ├── components/        # Reusable components
│   │   │   ├── VideoCall.jsx
│   │   │   ├── AppointmentChat.jsx
│   │   │   ├── ProviderChats.jsx
│   │   │   ├── KYCUpload.jsx
│   │   │   ├── ReviewSection.jsx
│   │   │   ├── FileUpload.jsx
│   │   │   ├── PaymentGateway.jsx
│   │   │   ├── LanguageSelector.jsx
│   │   │   └── ui/            # Radix UI components
│   │   ├── contexts/          # React contexts
│   │   │   └── LanguageContext.js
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
├── tests/                     # Test files
│   └── __init__.py
├── backend_test.py            # Backend API tests
├── test_reports/              # Test result reports
├── README.md                  # This file
└── DEPLOYMENT.md              # Deployment guide
```

## 📱 Supported User Roles

1. **end_user**: Regular patients
2. **doctor**: Medical doctors
3. **dentist**: Dental practitioners
4. **lab**: Laboratory services
5. **ultrasound**: Ultrasound/radiology centers
6. **other_service**: Other healthcare services
7. **hospital**: Hospital organizations
8. **admin**: System administrators

## 💡 Technical Features

### Communication & Notifications
- **SMS Integration**: OTP verification, appointment confirmations, and reminders via Fast2SMS
- **In-App Notifications**: Real-time notification system with read/unread tracking
- **Chat System**: Secure messaging within appointment context
- **Email Notifications**: Appointment and system email notifications

### Payment & Financial
- **Payment Gateway**: Cashfree integration with both sandbox and production support
- **Refund Management**: Complete refund request and approval workflow
- **Payout Accounts**: Multiple payout options (UPI, Bank, Wallet) for providers
- **Revenue Analytics**: Detailed financial tracking and reporting
- **Offers & Coupons**: Discount system with percentage and flat discounts

### Document & Media Management
- **File Upload**: Support for images (JPG, PNG, WEBP) and documents (PDF, DOC)
- **Cloudinary Integration**: Optional cloud storage for media files
- **Local Storage**: Built-in local file storage system
- **Medical Records**: Digital health records with sharing capabilities
- **KYC Documents**: Support for degrees, licenses, IDs, and professional photos

### Search & Discovery
- **Advanced Search**: Filter by location, specialty, service type, and name
- **Provider Profiles**: Detailed profiles with ratings, experience, and services
- **Hospital Listings**: Complete hospital information with staff details
- **Branch Support**: Multi-location support for providers

### Scheduling & Appointments
- **Weekly Availability**: Customizable time slots per day of week
- **Appointment Booking**: Complete booking workflow with confirmation
- **Status Management**: Track appointments (pending, confirmed, completed, cancelled)
- **Branch Selection**: Book at specific provider branches

### Video Consultations
- **Jitsi Integration**: Secure video conferencing
- **Room Management**: Create and manage video consultation rooms
- **In-Consultation Chat**: Text chat during video calls

### Administrative Features
- **Audit Logs**: Complete activity tracking with user and action details
- **User Management**: Suspend/activate users and view all platform users
- **Provider Approval**: Review and verify provider KYC documents
- **Platform Statistics**: Dashboard with key metrics and analytics
- **Banner Management**: Promotional banners for platform homepage

### Internationalization
- **Multi-language Support**: Built-in i18n with translation files
- **Language Selector**: Easy language switching for users
- **Localized Content**: All UI text available in multiple languages

## 🔐 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Hashing**: bcrypt for secure password storage
- **CORS Protection**: Configurable CORS origins
- **Input Validation**: Pydantic models for data validation
- **File Upload Validation**: Type and size restrictions
- **HTTPS**: SSL/TLS encryption in production

## 🧪 Testing

### Backend Testing
```bash
# Run backend API tests (from project root)
python backend_test.py

# Or run tests from tests/ directory
python -m pytest tests/
```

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

## 📄 License

This project is licensed under the MIT License.

## 📞 Support

For support, please email support@healthradar.com or create an issue in the GitHub repository.

---

Made with ❤️ by the HealthRadar Team
