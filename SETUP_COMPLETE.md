# HealthRadar - MongoDB + Appwrite Hybrid Setup

## ✅ Integration Complete!

### What's Configured:

1. **MongoDB (Primary Database)**
   - Running on: `mongodb://localhost:27017`
   - Database: `healthradar`
   - Purpose: Authentication, business logic, payments

2. **Appwrite (Real-time & Storage)**
   - Endpoint: `https://sgp.cloud.appwrite.io/v1`
   - Project ID: `692567e0002c73a29060`
   - Database: `healthradar-db`
   - Collections: `users` (with admin user created)

3. **Auto-Sync Service**
   - Location: `backend/services/appwrite_sync_service.py`
   - Feature: Automatically syncs user data from MongoDB → Appwrite
   - Status: Enabled

### How to Start:

**Backend (MongoDB + Appwrite)**:
```powershell
cd backend
python server.py
```
Server will run on: `http://localhost:5000`

**Frontend**:
```powershell
cd frontend
npm start
```
Server will run on: `http://localhost:3000`

### Login Credentials:

**Admin Account**:
- Email: `admin@healthradar.com`
- Password: `admin123`
- Phone: `+919999999999`
- Status: Phone Verified ✓

### Data Flow:

```
User Registration:
  Frontend → FastAPI (MongoDB) → Auto-sync → Appwrite
  
User Login:
  Frontend → FastAPI (MongoDB auth) ✓
  
Real-time Updates:
  Frontend ← Appwrite Realtime API ← Auto-sync ← FastAPI
```

### Key Features:

✅ **MongoDB**: Handles authentication with bcrypt password hashing  
✅ **Appwrite**: Provides real-time updates without WebSocket setup  
✅ **Auto-Sync**: New users automatically appear in both databases  
✅ **Security**: Passwords only in MongoDB, never in Appwrite  
✅ **Scalability**: Offload real-time features to Appwrite infrastructure  

### Verification Commands:

**Check MongoDB**:
```powershell
# Connect to MongoDB Compass
# URI: mongodb://localhost:27017
# Database: healthradar
# Collection: users
```

**Check Appwrite**:
```powershell
appwrite databases list-documents --database-id "healthradar-db" --collection-id "users"
```

### Next Steps:

1. **Test Registration**:
   - Register a new user via frontend
   - Verify user appears in both MongoDB and Appwrite

2. **Test Real-time**:
   - Use Appwrite SDK in frontend for live updates
   - Subscribe to appointment status changes

3. **Add More Collections**:
   ```powershell
   # Create appointments collection for real-time booking updates
   appwrite databases create-collection --database-id "healthradar-db" --collection-id "appointments" --name "Appointments"
   ```

### Documentation:

Full integration guide: `MONGODB_APPWRITE_INTEGRATION.md`

### Troubleshooting:

**Backend won't start?**
- Ensure MongoDB is running (`mongod` process)
- Check `.env` file has correct Appwrite credentials

**Appwrite sync not working?**
- Verify `APPWRITE_ENABLED=true` in `backend/.env`
- Check API key has Database permissions

**Login failing?**
- MongoDB handles auth, not Appwrite
- Use `admin@healthradar.com` / `admin123`
- Backend must be on port 5000

---

Happy coding! 🚀
