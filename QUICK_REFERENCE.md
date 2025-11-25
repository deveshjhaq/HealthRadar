# 🚀 QUICK REFERENCE - API Components

## 📦 Components Location

```
frontend/src/components/
├── GoogleMap.jsx          ✅ NEW
├── LocationSearch.jsx     ✅ NEW
├── VideoCall.jsx          ✅ EXISTS
└── FileUpload.jsx         ✅ EXISTS

frontend/src/pages/
└── APITestPage.jsx        ✅ NEW (Test all components)
```

---

## 🎯 Quick Import & Usage

### GoogleMap
```jsx
import GoogleMap from './components/GoogleMap';

<GoogleMap 
  center={{ lat: 28.6139, lng: 77.2090 }}
  markers={[{ lat: 28.6139, lng: 77.2090, title: "Location" }]}
  onLocationSelect={(loc) => console.log(loc)}
  height="400px"
/>
```

### LocationSearch
```jsx
import LocationSearch from './components/LocationSearch';

<LocationSearch 
  onLocationSelect={(loc) => console.log(loc)}
  placeholder="Search location..."
/>
```

### VideoCall
```jsx
import VideoCall from './components/VideoCall';

<VideoCall appointmentId="appointment-123" />
```

### FileUpload
```jsx
import FileUpload from './components/FileUpload';

<FileUpload onUploadSuccess={(result) => console.log(result)} />
```

---

## 🔌 Backend Endpoints

### SMS & OTP
```bash
POST /api/sms/send-otp?phone=9876543210
POST /api/sms/verify-otp?phone=9876543210&otp=123456
POST /api/sms/resend-otp?phone=9876543210
```

### Location
```bash
GET /api/location/geocode?address=Apollo+Hospital
GET /api/location/reverse-geocode?lat=28.6139&lng=77.2090
GET /api/providers/nearby?lat=28.6139&lng=77.2090&radius_km=10
```

### File Upload
```bash
# Cloudinary
POST /api/upload/cloudinary (multipart/form-data)
DELETE /api/upload/cloudinary/{public_id}

# ImageKit
POST /api/upload/imagekit (multipart/form-data)
DELETE /api/upload/imagekit/{file_id}
GET /api/upload/imagekit/{file_id}
GET /api/upload/imagekit/list/{folder}
```

### Video
```bash
POST /api/video/create-room (form-data: appointment_id)
```

### Notifications
```bash
POST /api/notifications/appointment-confirmation
POST /api/notifications/appointment-reminder
```

---

## ⚡ Quick Start

```bash
# Backend
cd backend
pip install -r requirements.txt
python -m uvicorn server:app --reload

# Frontend
cd frontend
npm start

# Test
Visit: http://localhost:3000/api-test
```

---

## 📝 Common Use Cases

### 1. Provider Registration
```jsx
<LocationSearch onLocationSelect={setClinicLocation} />
<GoogleMap center={clinicLocation} markers={[clinicLocation]} />
```

### 2. Provider Search
```jsx
<LocationSearch onLocationSelect={searchNearby} />
<GoogleMap markers={providers.map(p => ({ lat: p.latitude, lng: p.longitude }))} />
```

### 3. Appointment
```jsx
<VideoCall appointmentId={id} />
<FileUpload onUploadSuccess={saveDocument} />
```

### 4. OTP Login
```jsx
await fetch(`/api/sms/send-otp?phone=${phone}`, { method: 'POST' });
await fetch(`/api/sms/verify-otp?phone=${phone}&otp=${otp}`, { method: 'POST' });
```

---

## 🔧 Configuration Files

### HTML Scripts (already added)
```html
<!-- frontend/public/index.html -->
<script src="https://maps.googleapis.com/maps/api/js?key=...&libraries=places"></script>
<script src="https://unpkg.com/@zegocloud/zego-uikit-prebuilt/zego-uikit-prebuilt.js"></script>
```

### Environment Variables
```env
# backend/.env
FAST2SMS_API_KEY=your_key
CLOUDINARY_CLOUD_NAME=your_cloud
CLOUDINARY_API_KEY=your_key
CLOUDINARY_API_SECRET=your_secret
GOOGLE_MAPS_API_KEY=AIzaSyB04_I8Ods-rQBXR-gx0HdLTq5xVGCp4WY
```

---

## ✅ Status

- ✅ GoogleMap component
- ✅ LocationSearch component
- ✅ VideoCall component
- ✅ FileUpload component
- ✅ All backend endpoints
- ✅ Scripts loaded
- ✅ Dependencies installed
- ✅ Test page created

**Everything is ready to use!** 🎉

---

## 📚 Full Documentation

- `FINAL_SETUP_INSTRUCTIONS.md` - Complete setup guide
- `COMPLETE_INTEGRATION_READY.md` - Component details
- `API_COMPONENTS_COMPLETE.md` - API reference
- `APITestPage.jsx` - Working examples
