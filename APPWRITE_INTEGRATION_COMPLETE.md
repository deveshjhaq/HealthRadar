# 🚀 Appwrite Integration - Complete Guide

## ✅ What's Been Added

Appwrite has been fully integrated as a Backend-as-a-Service (BaaS) alternative to MongoDB!

---

## 📦 Components Created

### 1. **Appwrite Service** ✅
**Location:** `backend/services/appwrite_service.py`

**Features:**
- Database operations (CRUD)
- File storage
- User management
- Full async support

### 2. **Backend Endpoints (14 new)** ✅

#### Database (5 endpoints):
- `POST /api/appwrite/database/{collection_id}/documents` - Create document
- `GET /api/appwrite/database/{collection_id}/documents/{document_id}` - Get document
- `GET /api/appwrite/database/{collection_id}/documents` - List documents
- `PUT /api/appwrite/database/{collection_id}/documents/{document_id}` - Update document
- `DELETE /api/appwrite/database/{collection_id}/documents/{document_id}` - Delete document

#### Storage (4 endpoints):
- `POST /api/appwrite/storage/{bucket_id}/files` - Upload file
- `GET /api/appwrite/storage/{bucket_id}/files/{file_id}` - Get file
- `DELETE /api/appwrite/storage/{bucket_id}/files/{file_id}` - Delete file
- `GET /api/appwrite/storage/{bucket_id}/files` - List files

#### Users (5 endpoints):
- `POST /api/appwrite/users` - Create user
- `GET /api/appwrite/users/{user_id}` - Get user
- `GET /api/appwrite/users` - List users
- `DELETE /api/appwrite/users/{user_id}` - Delete user

### 3. **Frontend Components (2)** ✅

#### AppwriteStorage.jsx
- File upload to Appwrite
- List uploaded files
- Delete files
- View files

#### AppwriteDatabase.jsx
- Create documents
- Read documents
- Update documents
- Delete documents
- JSON editor

---

## 🔑 Your Credentials (Configured)

```env
# Backend (.env)
APPWRITE_ENDPOINT=https://cloud.appwrite.io/v1
APPWRITE_PROJECT_ID=healthradar
APPWRITE_API_KEY=standard_41f68ccc5143fff2f3834d00177ccdce80922accc400ee9ba4bbaee3ac427801fc89e29ddeadc77ae867a2e4e6f4674148e4275a11de9ddee507a0b3320c7a1c470e2f383efe4e6871aecb04da0e07c7a06113ef79532694ca35f12a46e676e1b280c7e6705c2ea8a62f99e380693e8ced4ba4aa83605a86e15bd508af4e2129
APPWRITE_DATABASE_ID=healthradar_db
APPWRITE_ENABLED=false  # Set to true to enable

# Frontend (.env)
REACT_APP_APPWRITE_ENDPOINT=https://cloud.appwrite.io/v1
REACT_APP_APPWRITE_PROJECT_ID=healthradar
```

---

## 🚀 Quick Start

### 1. Install Dependencies
```bash
cd backend
pip install -r requirements.txt
```

This installs: `appwrite==4.1.0`

### 2. Enable Appwrite
Edit `backend/.env`:
```env
APPWRITE_ENABLED=true
```

### 3. Setup Appwrite Project

Go to https://cloud.appwrite.io and:
1. Create a project named "healthradar"
2. Create a database named "healthradar_db"
3. Create collections (e.g., "appointments", "users")
4. Create a storage bucket (e.g., "default")
5. Get your API key from Settings > API Keys

### 4. Start Server
```bash
python -m uvicorn server:app --reload
```

---

## 📖 API Usage

### Database Operations

#### Create Document
```bash
curl -X POST "http://localhost:8000/api/appwrite/database/appointments/documents" \
  -H "Content-Type: application/json" \
  -d '{
    "patient_name": "John Doe",
    "doctor_name": "Dr. Smith",
    "date": "2025-01-20",
    "status": "pending"
  }'
```

**Response:**
```json
{
  "success": true,
  "document": {
    "$id": "abc123",
    "patient_name": "John Doe",
    "doctor_name": "Dr. Smith",
    "date": "2025-01-20",
    "status": "pending",
    "$createdAt": "2025-01-15T10:30:00.000Z"
  },
  "id": "abc123"
}
```

#### Get Document
```bash
curl "http://localhost:8000/api/appwrite/database/appointments/documents/abc123"
```

#### List Documents
```bash
curl "http://localhost:8000/api/appwrite/database/appointments/documents?limit=50"
```

#### Update Document
```bash
curl -X PUT "http://localhost:8000/api/appwrite/database/appointments/documents/abc123" \
  -H "Content-Type: application/json" \
  -d '{"status": "confirmed"}'
```

#### Delete Document
```bash
curl -X DELETE "http://localhost:8000/api/appwrite/database/appointments/documents/abc123"
```

### Storage Operations

#### Upload File
```bash
curl -X POST "http://localhost:8000/api/appwrite/storage/default/files" \
  -F "file=@document.pdf"
```

**Response:**
```json
{
  "success": true,
  "file_id": "xyz789",
  "url": "https://cloud.appwrite.io/v1/storage/buckets/default/files/xyz789/view?project=healthradar",
  "name": "document.pdf",
  "size": 245678
}
```

#### Get File
```bash
curl "http://localhost:8000/api/appwrite/storage/default/files/xyz789"
```

#### Delete File
```bash
curl -X DELETE "http://localhost:8000/api/appwrite/storage/default/files/xyz789"
```

#### List Files
```bash
curl "http://localhost:8000/api/appwrite/storage/default/files?limit=50"
```

### User Operations

#### Create User
```bash
curl -X POST "http://localhost:8000/api/appwrite/users" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "SecurePass123",
    "name": "John Doe"
  }'
```

#### Get User
```bash
curl "http://localhost:8000/api/appwrite/users/user123"
```

#### List Users
```bash
curl "http://localhost:8000/api/appwrite/users?limit=50"
```

---

## 💻 Frontend Integration

### Using AppwriteStorage Component

```jsx
import AppwriteStorage from './components/AppwriteStorage';

function MyPage() {
  const handleUploadSuccess = (result) => {
    console.log('File uploaded:', result);
  };

  const handleError = (error) => {
    console.error('Error:', error);
  };

  return (
    <div>
      <AppwriteStorage
        bucketId="default"
        onUploadSuccess={handleUploadSuccess}
        onError={handleError}
      />
    </div>
  );
}
```

### Using AppwriteDatabase Component

```jsx
import AppwriteDatabase from './components/AppwriteDatabase';

function MyPage() {
  const handleSuccess = (message) => {
    console.log('Success:', message);
  };

  const handleError = (error) => {
    console.error('Error:', error);
  };

  return (
    <div>
      <AppwriteDatabase
        collectionId="appointments"
        onSuccess={handleSuccess}
        onError={handleError}
      />
    </div>
  );
}
```

---

## 🎯 Use Cases

### 1. Store Appointments
```python
# Backend
result = await appwrite_service.create_document(
    'appointments',
    {
        'patient_id': user_id,
        'doctor_id': doctor_id,
        'date': '2025-01-20',
        'time': '10:00',
        'status': 'pending'
    }
)
```

### 2. Upload Medical Documents
```python
# Backend
result = await appwrite_service.upload_file(
    file,
    bucket_id='medical-documents'
)
```

### 3. Manage Users
```python
# Backend
result = await appwrite_service.create_user(
    email='patient@example.com',
    password='SecurePass123',
    name='Patient Name'
)
```

---

## 📊 Appwrite vs MongoDB

| Feature | MongoDB | Appwrite |
|---------|---------|----------|
| **Database** | ✅ | ✅ |
| **File Storage** | ❌ (Need GridFS) | ✅ Built-in |
| **User Auth** | ❌ (Manual) | ✅ Built-in |
| **Real-time** | ✅ (Change Streams) | ✅ (Subscriptions) |
| **Self-hosted** | ✅ | ✅ |
| **Cloud** | ✅ (Atlas) | ✅ (Cloud) |
| **Free Tier** | 512MB | Generous |
| **Setup** | Complex | Simple |

### When to Use Appwrite:
- ✅ Need built-in auth
- ✅ Need file storage
- ✅ Want simpler setup
- ✅ Building MVP quickly

### When to Use MongoDB:
- ✅ Complex queries
- ✅ Large scale data
- ✅ Existing MongoDB expertise
- ✅ Need aggregation pipelines

---

## 🔄 Migration from MongoDB to Appwrite

If you want to switch from MongoDB to Appwrite:

### 1. Create Collections in Appwrite
Match your MongoDB collections:
- `users` → Appwrite Users
- `appointments` → Appwrite Collection
- `providers` → Appwrite Collection
- `documents` → Appwrite Storage

### 2. Update Endpoints
Replace MongoDB calls with Appwrite:

```python
# Before (MongoDB)
await db.appointments.insert_one(data)

# After (Appwrite)
await appwrite_service.create_document('appointments', data)
```

### 3. Migrate Data
```python
# Export from MongoDB
appointments = await db.appointments.find().to_list(1000)

# Import to Appwrite
for appointment in appointments:
    await appwrite_service.create_document('appointments', appointment)
```

---

## 🎨 Frontend Examples

### Complete CRUD Example

```jsx
import React, { useState, useEffect } from 'react';
import axios from 'axios';

function AppointmentManager() {
  const [appointments, setAppointments] = useState([]);
  const [formData, setFormData] = useState({
    patient_name: '',
    doctor_name: '',
    date: '',
    time: ''
  });

  // Load appointments
  const loadAppointments = async () => {
    const response = await axios.get('/api/appwrite/database/appointments/documents');
    if (response.data.success) {
      setAppointments(response.data.documents);
    }
  };

  // Create appointment
  const createAppointment = async () => {
    const response = await axios.post(
      '/api/appwrite/database/appointments/documents',
      formData
    );
    
    if (response.data.success) {
      loadAppointments();
      setFormData({ patient_name: '', doctor_name: '', date: '', time: '' });
    }
  };

  // Delete appointment
  const deleteAppointment = async (id) => {
    await axios.delete(`/api/appwrite/database/appointments/documents/${id}`);
    loadAppointments();
  };

  useEffect(() => {
    loadAppointments();
  }, []);

  return (
    <div>
      <h2>Appointments</h2>
      
      {/* Create Form */}
      <div>
        <input
          placeholder="Patient Name"
          value={formData.patient_name}
          onChange={(e) => setFormData({...formData, patient_name: e.target.value})}
        />
        <input
          placeholder="Doctor Name"
          value={formData.doctor_name}
          onChange={(e) => setFormData({...formData, doctor_name: e.target.value})}
        />
        <input
          type="date"
          value={formData.date}
          onChange={(e) => setFormData({...formData, date: e.target.value})}
        />
        <button onClick={createAppointment}>Create</button>
      </div>

      {/* List */}
      <div>
        {appointments.map(apt => (
          <div key={apt.$id}>
            <h4>{apt.patient_name} - {apt.doctor_name}</h4>
            <p>{apt.date} at {apt.time}</p>
            <button onClick={() => deleteAppointment(apt.$id)}>Delete</button>
          </div>
        ))}
      </div>
    </div>
  );
}
```

---

## ✅ Setup Checklist

- [x] Appwrite service created
- [x] Backend endpoints added (14)
- [x] Frontend components created (2)
- [x] Credentials configured
- [x] Dependencies added
- [x] Documentation complete

---

## 🎉 You're Ready!

Appwrite is now fully integrated! You can:

1. ✅ Store data in Appwrite database
2. ✅ Upload files to Appwrite storage
3. ✅ Manage users with Appwrite
4. ✅ Use as MongoDB alternative
5. ✅ Build features faster with BaaS

**Start using Appwrite in your application!** 🚀

---

## 📚 Resources

- **Appwrite Docs:** https://appwrite.io/docs
- **Appwrite Console:** https://cloud.appwrite.io
- **Python SDK:** https://github.com/appwrite/sdk-for-python
- **React Examples:** https://appwrite.io/docs/quick-starts/react

**Appwrite makes backend development easy!** 🎊
