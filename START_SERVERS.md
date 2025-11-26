# 🚀 HealthRadar - Quick Start Guide

## Prerequisites

1. **Python 3.8+** installed
2. **Node.js 14+** and npm/yarn installed
3. **MongoDB** running on localhost:27017

---

## 🔧 Setup Instructions

### Step 1: Test Backend Setup
```bash
python test_backend.py
```
This will verify:
- All Python packages are installed
- Environment variables are configured
- Backend structure is correct
- Server can be imported

### Step 2: Install Backend Dependencies (if needed)
```bash
cd backend
pip install -r requirements.txt
cd ..
```

### Step 3: Install Frontend Dependencies (if needed)
```bash
cd frontend
npm install
# or
yarn install
cd ..
```

---

## 🏃 Running the Application

### Option 1: Run Both Servers (Recommended)

**Terminal 1 - Backend:**
```bash
python -m uvicorn backend.server:app --reload --port 8000
```

**Terminal 2 - Frontend:**
```bash
cd frontend
npm start
# or
yarn start
```

### Option 2: Run from Backend Directory

**Terminal 1 - Backend:**
```bash
cd backend
python -m uvicorn server:app --reload --port 8000
```

**Terminal 2 - Frontend:**
```bash
cd frontend
npm start
```

---

## 🌐 Access the Application

- **Frontend:** http://localhost:3000
- **Backend API:** http://localhost:8000
- **API Documentation:** http://localhost:8000/docs
- **Alternative API Docs:** http://localhost:8000/redoc

---

## 🔍 Verify Everything is Working

### 1. Check Backend Health
Open browser: http://localhost:8000/docs

You should see the FastAPI Swagger documentation.

### 2. Check Frontend
Open browser: http://localhost:3000

You should see the HealthRadar landing page.

### 3. Test API Connection
In the frontend, try:
- Registering a new user
- Logging in
- Browsing services

---

## 🐛 Troubleshooting

### Backend Issues

**Problem:** `ModuleNotFoundError`
```bash
# Solution: Install dependencies
cd backend
pip install -r requirements.txt
```

**Problem:** `MongoDB connection failed`
```bash
# Solution: Start MongoDB
# Windows:
net start MongoDB

# Linux/Mac:
sudo systemctl start mongodb
# or
brew services start mongodb-community
```

**Problem:** `Port 8000 already in use`
```bash
# Solution: Use different port
python -m uvicorn backend.server:app --reload --port 8001

# Update frontend/.env:
REACT_APP_BACKEND_URL=http://localhost:8001
```

### Frontend Issues

**Problem:** `npm install` fails
```bash
# Solution: Clear cache and retry
npm cache clean --force
rm -rf node_modules package-lock.json
npm install
```

**Problem:** `Port 3000 already in use`
```bash
# Solution: Use different port
# When prompted, press 'Y' to run on different port
# Or set PORT environment variable:
PORT=3001 npm start
```

**Problem:** API calls failing
```bash
# Solution: Check CORS settings in backend/.env
CORS_ORIGINS=http://localhost:3000,http://localhost:3001

# Restart backend server after changes
```

---

## 📝 Environment Variables

### Backend (.env)
Key variables to verify:
- `MONGO_URL` - MongoDB connection string
- `DB_NAME` - Database name
- `JWT_SECRET` - Secret key for JWT tokens
- `FAST2SMS_API_KEY` - SMS service API key
- `CASHFREE_APP_ID` - Payment gateway app ID
- `CASHFREE_SECRET_KEY` - Payment gateway secret

### Frontend (.env)
Key variables to verify:
- `REACT_APP_BACKEND_URL` - Backend API URL
- `REACT_APP_GOOGLE_MAPS_API_KEY` - Google Maps API key
- `REACT_APP_ZEGOCLOUD_APP_ID` - Video call app ID

---

## 🎯 Next Steps

1. ✅ Start both servers
2. ✅ Open http://localhost:3000
3. ✅ Register a test user
4. ✅ Explore the application
5. ✅ Test key features:
   - User registration/login
   - Provider search
   - Appointment booking
   - File upload
   - Video consultation

---

## 📞 Support

If you encounter any issues:
1. Check the console logs (both frontend and backend)
2. Verify all environment variables are set
3. Ensure MongoDB is running
4. Check that all dependencies are installed

---

## 🔐 Security Notes

- Never commit `.env` files to version control
- Keep API keys secure
- Use strong JWT secrets in production
- Enable HTTPS in production
- Regularly update dependencies

---

**Happy Coding! 🎉**
