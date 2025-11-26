# MongoDB + Appwrite Hybrid Integration

## Architecture Overview

### MongoDB (Primary Database)
- **Purpose**: Primary authentication, business logic, and data persistence
- **Used For**:
  - User authentication (login/register with bcrypt password hashing)
  - Core business data (appointments, providers, hospitals, payments)
  - Complex queries and transactions
  - Payment processing records
  - Audit logs and compliance data

### Appwrite (Real-time & Storage Layer)
- **Purpose**: Real-time updates, file storage, and collaborative features
- **Used For**:
  - Real-time notifications and updates
  - File uploads (profile photos, documents, prescriptions)
  - Chat messages with live sync
  - Appointment status updates (real-time)
  - Collaborative features (shared medical records)

## Data Sync Strategy

### Automatic Sync Events
1. **User Registration** → Syncs user profile to Appwrite (without password)
2. **Appointment Creation** → Syncs to Appwrite for real-time tracking
3. **Profile Updates** → Bidirectional sync between MongoDB ↔ Appwrite

### Configuration

**Backend Environment** (`backend/.env`):
```env
# MongoDB (Primary)
MONGO_URL=mongodb://localhost:27017
DB_NAME=healthradar

# Appwrite (Real-time & Storage)
APPWRITE_ENDPOINT=https://sgp.cloud.appwrite.io/v1
APPWRITE_PROJECT_ID=692567e0002c73a29060
APPWRITE_API_KEY=standard_41f68ccc5143fff2f3834d00177ccdce...
APPWRITE_DATABASE_ID=healthradar-db
APPWRITE_ENABLED=true
```

**Frontend Environment** (`frontend/.env`):
```env
# Backend API (MongoDB via FastAPI)
REACT_APP_API_URL=http://localhost:5000/api

# Appwrite (Real-time features)
REACT_APP_APPWRITE_ENDPOINT=https://sgp.cloud.appwrite.io/v1
REACT_APP_APPWRITE_PROJECT_ID=692567e0002c73a29060
REACT_APP_APPWRITE_PROJECT_NAME=healthradar
```

## Usage Examples

### Backend: Create User with Sync
```python
# MongoDB stores auth data, Appwrite syncs profile
@api_router.post("/auth/register")
async def register(user_data: UserCreate):
    # 1. Create in MongoDB (primary)
    await db.users.insert_one(doc)
    
    # 2. Auto-sync to Appwrite (real-time)
    await appwrite_sync.sync_user_to_appwrite(doc)
    
    return TokenResponse(token=token, user=user_obj)
```

### Frontend: Subscribe to Real-time Updates
```javascript
import { Client, Databases } from 'appwrite';

const client = new Client()
    .setEndpoint(process.env.REACT_APP_APPWRITE_ENDPOINT)
    .setProject(process.env.REACT_APP_APPWRITE_PROJECT_ID);

const databases = new Databases(client);

// Subscribe to appointment updates
client.subscribe('databases.healthradar-db.collections.appointments.documents', response => {
    console.log('Real-time appointment update:', response);
    // Update UI immediately without polling
});
```

## Appwrite Collections Created

### 1. Users Collection
- **Collection ID**: `users`
- **Attributes**:
  - `email` (string, 255, required, unique)
  - `name` (string, 255, required)
  - `phone` (string, 30, required)
  - `role` (string, 50, required)
  - `phone_verified` (boolean, default: false)
- **Permissions**: User can read own data, admins can read all

### 2. Appointments Collection (To be created)
- **Collection ID**: `appointments`
- **Attributes**:
  - `user_id`, `provider_id`, `appointment_date`, `appointment_time`, `status`, `consultation_type`
- **Use Case**: Real-time appointment status updates

## CLI Commands

### View Appwrite Data
```powershell
# List all users
appwrite databases list-documents --database-id "healthradar-db" --collection-id "users"

# Get specific user
appwrite databases get-document --database-id "healthradar-db" --collection-id "users" --document-id "6926881925cdf6072430"

# Update user
$data = '{ "phone_verified": true }'
appwrite databases update-document --database-id "healthradar-db" --collection-id "users" --document-id "6926881925cdf6072430" --data $data
```

### Create Additional Collections
```powershell
# Create appointments collection
appwrite databases create-collection --database-id "healthradar-db" --collection-id "appointments" --name "Appointments" --permissions 'read("any")' --document-security true

# Add attributes
appwrite databases create-string-attribute --database-id "healthradar-db" --collection-id "appointments" --key "user_id" --size 255 --required true
appwrite databases create-string-attribute --database-id "healthradar-db" --collection-id "appointments" --key "provider_id" --size 255 --required true
appwrite databases create-string-attribute --database-id "healthradar-db" --collection-id "appointments" --key "status" --size 50 --required true
appwrite databases create-string-attribute --database-id "healthradar-db" --collection-id "appointments" --key "appointment_date" --size 20 --required true
```

## When to Use Which Database?

### Use MongoDB When:
- ✅ User authentication and password verification
- ✅ Complex business logic queries
- ✅ Payment processing and financial records
- ✅ Audit logs and compliance data
- ✅ Data requiring ACID transactions

### Use Appwrite When:
- ✅ Real-time UI updates (appointment status changes)
- ✅ File uploads (photos, documents, reports)
- ✅ Chat and messaging features
- ✅ Collaborative features (shared medical records)
- ✅ Push notifications
- ✅ Mobile app sync

## Security Model

### MongoDB
- JWT-based authentication (FastAPI)
- Password hashing with bcrypt
- Role-based access control in API endpoints

### Appwrite
- Document-level permissions
- API key authentication for backend
- User session authentication for frontend
- No passwords stored in Appwrite (only in MongoDB)

## Testing the Integration

### 1. Start Backend
```powershell
cd backend
python server.py
```

### 2. Start Frontend
```powershell
cd frontend
npm start
```

### 3. Register New User
- Frontend sends to: `http://localhost:5000/api/auth/register`
- MongoDB: Stores user with hashed password
- Appwrite: Syncs user profile (no password)
- Result: User can login via MongoDB, receives real-time updates via Appwrite

### 4. Check Sync Status
```powershell
# View MongoDB users
# (Connect to MongoDB Compass: mongodb://localhost:27017)

# View Appwrite users
appwrite databases list-documents --database-id "healthradar-db" --collection-id "users"
```

## Benefits of This Architecture

✅ **Best of Both Worlds**:
- MongoDB: Robust authentication and complex queries
- Appwrite: Real-time updates without WebSocket complexity

✅ **Scalability**:
- Offload real-time features to Appwrite's infrastructure
- Keep critical business logic in self-hosted MongoDB

✅ **Developer Experience**:
- Use Appwrite SDK for real-time features
- Keep existing FastAPI routes for REST API

✅ **Cost-Effective**:
- Free tier of Appwrite covers real-time needs
- Self-hosted MongoDB for unlimited data storage
