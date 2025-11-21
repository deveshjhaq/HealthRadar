# HealthRadar - Healthcare Management Platform

HealthRadar is a comprehensive healthcare management platform that connects patients with healthcare providers including doctors, dentists, labs, ultrasound centers, and hospitals. The platform enables appointment booking, video consultations, payment processing, and complete healthcare service management.

## 🌟 Key Features

### For Patients (End Users)
- **User Registration & Authentication**: Secure signup and login with JWT-based authentication
- **Provider Search & Discovery**: Search for healthcare providers by location, specialty, service type
- **Appointment Booking**: Book appointments with doctors, dentists, labs, and other healthcare providers
- **Video Consultations**: Integrated video calling using Jitsi for remote consultations
- **Payment Integration**: Secure payment processing via Cashfree payment gateway
- **Document Management**: Upload and manage medical documents, prescriptions, and reports
- **SMS Notifications**: Receive OTP for verification and appointment confirmations via Fast2SMS
- **Reviews & Ratings**: Rate and review healthcare providers
- **Profile Management**: Manage personal information and profile photos

### For Healthcare Providers
- **Provider Profiles**: Create detailed profiles with specialty, experience, fees, and location
- **Service Management**: List and manage services offered with pricing
- **Availability Management**: Set weekly availability with time slots
- **Appointment Management**: View and manage patient appointments
- **Branch Management**: Manage multiple branches/locations
- **Dashboard**: Comprehensive provider dashboard for business management

### For Hospitals
- **Hospital Profiles**: Create and manage hospital information
- **Staff Management**: Manage doctors and staff associated with the hospital
- **Facilities Listing**: Showcase hospital facilities and services
- **Dashboard**: Hospital-specific dashboard for management

### For Administrators
- **User Management**: View and manage all users
- **Statistics Dashboard**: System-wide statistics and analytics
- **User Suspension**: Suspend problematic user accounts
- **Platform Monitoring**: Monitor platform activity and performance

## 📋 System Architecture

### Backend (FastAPI + MongoDB)
- **Framework**: FastAPI (Python)
- **Database**: MongoDB with Motor (async driver)
- **Authentication**: JWT tokens with bcrypt password hashing
- **File Storage**: Local storage + Cloudinary integration
- **Payment Gateway**: Cashfree
- **SMS Service**: Fast2SMS
- **Video Conferencing**: Jitsi Meet integration

### Frontend (React)
- **Framework**: React 19
- **UI Library**: Radix UI components with Tailwind CSS
- **Routing**: React Router DOM
- **State Management**: React Context API
- **Form Handling**: React Hook Form with Zod validation
- **HTTP Client**: Axios
- **Styling**: Tailwind CSS with custom animations

## 🚀 Getting Started

### Prerequisites
- Python 3.8 or higher
- Node.js 16 or higher
- MongoDB 4.4 or higher
- npm or yarn package manager

### Environment Variables

#### Backend Environment Variables (.env in backend directory)
\`\`\`env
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
CASHFREE_ENV=TEST  # or PROD for production

# Fast2SMS Configuration
FAST2SMS_API_KEY=your_fast2sms_api_key

# Cloudinary Configuration (Optional)
CLOUDINARY_CLOUD_NAME=your_cloudinary_cloud_name
CLOUDINARY_API_KEY=your_cloudinary_api_key
CLOUDINARY_API_SECRET=your_cloudinary_api_secret
\`\`\`

#### Frontend Environment Variables (.env in frontend directory)
\`\`\`env
REACT_APP_API_URL=http://localhost:8000/api
REACT_APP_ENABLE_VISUAL_EDITS=false
\`\`\`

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

## 📚 API Documentation

See the comprehensive API documentation in the [API Documentation section](#api-documentation) above or access the interactive API docs at http://localhost:8000/docs when running the backend server.

## 🗂️ Project Structure

\`\`\`
HealthRadar/
├── backend/
│   ├── server.py              # Main FastAPI application
│   ├── requirements.txt       # Python dependencies
│   ├── services/
│   │   ├── payment_service.py # Cashfree payment integration
│   │   ├── sms_service.py     # Fast2SMS integration
│   │   └── cloudinary_service.py # Cloudinary file storage
│   └── uploads/               # Local file storage
├── frontend/
│   ├── public/
│   │   └── index.html         # HTML template
│   ├── src/
│   │   ├── App.js             # Main React component
│   │   ├── pages/             # Page components
│   │   ├── components/        # Reusable components
│   │   ├── contexts/          # React contexts
│   │   └── hooks/             # Custom React hooks
│   └── package.json           # Node.js dependencies
├── tests/                     # Test files
├── README.md                  # This file
└── DEPLOYMENT.md              # Deployment guide
\`\`\`

## 📱 Supported User Roles

1. **end_user**: Regular patients
2. **doctor**: Medical doctors
3. **dentist**: Dental practitioners
4. **lab**: Laboratory services
5. **ultrasound**: Ultrasound/radiology centers
6. **other_service**: Other healthcare services
7. **hospital**: Hospital organizations
8. **admin**: System administrators

## 🔐 Security Features

- **JWT Authentication**: Secure token-based authentication
- **Password Hashing**: bcrypt for secure password storage
- **CORS Protection**: Configurable CORS origins
- **Input Validation**: Pydantic models for data validation
- **File Upload Validation**: Type and size restrictions
- **HTTPS**: SSL/TLS encryption in production

## 🧪 Testing

### Backend Testing
\`\`\`bash
# Run backend API tests
python backend_test.py
\`\`\`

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
