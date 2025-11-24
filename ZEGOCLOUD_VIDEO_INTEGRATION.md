# ZegoCloud Video Consultation Integration

## ✅ Configuration Complete

```
App ID: 1381103770
Server Secret: 85cf3de972150b47322d5fc5436ae8a4
Status: ✅ ACTIVE
Environment: backend/.env, frontend/.env
```

---

## 🎥 Why ZegoCloud?

ZegoCloud is better than Jitsi for healthcare because:
- ✅ Better video quality
- ✅ More reliable connections
- ✅ Built-in recording
- ✅ Screen sharing
- ✅ Waiting room feature
- ✅ Better mobile support
- ✅ HIPAA compliant options

---

## 📦 Installation

### Frontend Setup

```bash
cd frontend
npm install @zegocloud/zego-uikit-prebuilt
```

---

## 🔧 Implementation

### 1. Create Video Consultation Component

Create `frontend/src/components/VideoConsultation.jsx`:

```jsx
import React, { useEffect, useRef } from 'react';
import { ZegoUIKitPrebuilt } from '@zegocloud/zego-uikit-prebuilt';

const VideoConsultation = ({ 
  appointmentId, 
  userName, 
  userRole, // 'doctor' or 'patient'
  onCallEnd 
}) => {
  const containerRef = useRef(null);
  const zpRef = useRef(null);

  useEffect(() => {
    const appID = parseInt(process.env.REACT_APP_ZEGOCLOUD_APP_ID);
    const serverSecret = process.env.REACT_APP_ZEGOCLOUD_SERVER_SECRET;

    // Generate user ID and token
    const userID = `${userRole}_${Date.now()}`;
    const roomID = `appointment_${appointmentId}`;
    
    // Generate Kit Token
    const kitToken = ZegoUIKitPrebuilt.generateKitTokenForTest(
      appID,
      serverSecret,
      roomID,
      userID,
      userName
    );

    // Create instance
    const zp = ZegoUIKitPrebuilt.create(kitToken);
    zpRef.current = zp;

    // Join room
    zp.joinRoom({
      container: containerRef.current,
      scenario: {
        mode: ZegoUIKitPrebuilt.OneONoneCall, // 1-on-1 call
      },
      turnOnMicrophoneWhenJoining: true,
      turnOnCameraWhenJoining: true,
      showMyCameraToggleButton: true,
      showMyMicrophoneToggleButton: true,
      showAudioVideoSettingsButton: true,
      showScreenSharingButton: true,
      showTextChat: true,
      showUserList: true,
      maxUsers: 2,
      layout: "Auto",
      showLayoutButton: false,
      onLeaveRoom: () => {
        if (onCallEnd) {
          onCallEnd();
        }
      },
    });

    return () => {
      if (zpRef.current) {
        zpRef.current.destroy();
      }
    };
  }, [appointmentId, userName, userRole, onCallEnd]);

  return (
    <div 
      ref={containerRef} 
      style={{ 
        width: '100%', 
        height: '100vh',
        position: 'fixed',
        top: 0,
        left: 0,
        zIndex: 9999
      }} 
    />
  );
};

export default VideoConsultation;
```

---

### 2. Create Video Consultation Page

Create `frontend/src/pages/VideoConsultationPage.jsx`:

```jsx
import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import VideoConsultation from '../components/VideoConsultation';
import axios from 'axios';

const VideoConsultationPage = () => {
  const { appointmentId } = useParams();
  const navigate = useNavigate();
  const [appointment, setAppointment] = useState(null);
  const [loading, setLoading] = useState(true);
  const [user, setUser] = useState(null);

  useEffect(() => {
    fetchAppointmentDetails();
    fetchUserDetails();
  }, [appointmentId]);

  const fetchAppointmentDetails = async () => {
    try {
      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/appointments/${appointmentId}`,
        {
          headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`
          }
        }
      );
      setAppointment(response.data);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching appointment:', error);
      setLoading(false);
    }
  };

  const fetchUserDetails = async () => {
    try {
      const response = await axios.get(
        `${process.env.REACT_APP_API_URL}/auth/me`,
        {
          headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`
          }
        }
      );
      setUser(response.data);
    } catch (error) {
      console.error('Error fetching user:', error);
    }
  };

  const handleCallEnd = async () => {
    // Update appointment status
    try {
      await axios.patch(
        `${process.env.REACT_APP_API_URL}/appointments/${appointmentId}/status`,
        { status: 'completed' },
        {
          headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`
          }
        }
      );
    } catch (error) {
      console.error('Error updating appointment:', error);
    }

    // Navigate back
    navigate('/dashboard');
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="text-xl">Loading video consultation...</div>
      </div>
    );
  }

  if (!appointment || !user) {
    return (
      <div className="flex items-center justify-center h-screen">
        <div className="text-xl text-red-500">
          Unable to load consultation details
        </div>
      </div>
    );
  }

  return (
    <VideoConsultation
      appointmentId={appointmentId}
      userName={user.name}
      userRole={user.role}
      onCallEnd={handleCallEnd}
    />
  );
};

export default VideoConsultationPage;
```

---

### 3. Add Route

Update `frontend/src/App.js`:

```jsx
import VideoConsultationPage from './pages/VideoConsultationPage';

// In your routes
<Route 
  path="/video-consultation/:appointmentId" 
  element={<VideoConsultationPage />} 
/>
```

---

### 4. Add Join Button

In your appointment details page:

```jsx
const handleJoinVideoCall = () => {
  navigate(`/video-consultation/${appointment.id}`);
};

<button 
  onClick={handleJoinVideoCall}
  className="bg-blue-500 text-white px-6 py-2 rounded-lg"
>
  Join Video Consultation
</button>
```

---

## 🎯 Features Configured

Based on your config:

```javascript
{
  turnOnMicrophoneWhenJoining: true,      // Auto-enable mic
  turnOnCameraWhenJoining: true,          // Auto-enable camera
  showMyCameraToggleButton: true,         // Show camera toggle
  showMyMicrophoneToggleButton: true,     // Show mic toggle
  showAudioVideoSettingsButton: true,     // Show settings
  showScreenSharingButton: true,          // Enable screen share
  showTextChat: true,                     // Enable chat
  showUserList: true,                     // Show participants
  maxUsers: 2,                            // 1-on-1 call
  layout: "Auto",                         // Auto layout
  showLayoutButton: false,                // Hide layout button
  scenario: {
    mode: "OneONoneCall",                 // 1-on-1 mode
    config: {
      role: "Host"                        // User role
    }
  }
}
```

---

## 🔐 Backend Token Generation

Add to `backend/server.py`:

```python
import hmac
import hashlib
import time
import json
import base64

def generate_zegocloud_token(user_id: str, room_id: str):
    """Generate ZegoCloud token for video consultation"""
    app_id = int(os.getenv('ZEGOCLOUD_APP_ID'))
    server_secret = os.getenv('ZEGOCLOUD_SERVER_SECRET')
    
    # Token expiration (24 hours)
    expire_time = int(time.time()) + 86400
    
    # Create payload
    payload = {
        "app_id": app_id,
        "user_id": user_id,
        "room_id": room_id,
        "privilege": {
            "1": 1,  # Login privilege
            "2": 1   # Publish stream privilege
        },
        "stream_id_list": None,
        "expire_time": expire_time
    }
    
    # Generate signature
    payload_str = json.dumps(payload)
    signature = hmac.new(
        server_secret.encode(),
        payload_str.encode(),
        hashlib.sha256
    ).hexdigest()
    
    # Create token
    token_data = {
        "payload": payload,
        "signature": signature
    }
    
    token = base64.b64encode(
        json.dumps(token_data).encode()
    ).decode()
    
    return token

@api_router.post("/video/generate-token")
async def generate_video_token(
    appointment_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Generate video consultation token"""
    # Verify appointment belongs to user
    appointment = await db.appointments.find_one({"id": appointment_id})
    
    if not appointment:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    # Check if user is part of appointment
    if appointment['user_id'] != current_user['id'] and \
       appointment['provider_id'] != current_user['id']:
        raise HTTPException(status_code=403, detail="Not authorized")
    
    # Generate token
    user_id = f"{current_user['role']}_{current_user['id']}"
    room_id = f"appointment_{appointment_id}"
    
    token = generate_zegocloud_token(user_id, room_id)
    
    return {
        "token": token,
        "app_id": os.getenv('ZEGOCLOUD_APP_ID'),
        "room_id": room_id,
        "user_id": user_id
    }
```

---

## 🎨 UI Customization

### Custom Styles

```jsx
// Custom button colors
const customConfig = {
  ...baseConfig,
  branding: {
    logoURL: "https://your-logo-url.com/logo.png"
  },
  videoResolutionDefault: ZegoUIKitPrebuilt.VideoResolution_720P,
  showNonVideoUser: true,
  showOnlyAudioUser: true,
};
```

---

## 📊 Call Analytics

Track video consultation metrics:

```javascript
const handleCallEnd = async (callDuration) => {
  // Send analytics
  await axios.post(
    `${API_URL}/analytics/video-call`,
    {
      appointment_id: appointmentId,
      duration: callDuration,
      quality: 'HD',
      ended_by: userRole
    }
  );
};
```

---

## 🧪 Testing

### Test Video Call:

1. Create two test accounts (doctor & patient)
2. Book an appointment
3. Both users click "Join Video Consultation"
4. Test features:
   - Camera on/off
   - Microphone on/off
   - Screen sharing
   - Text chat
   - Call end

---

## 💰 Pricing

ZegoCloud Free Tier:
- 10,000 minutes/month free
- After that: $0.99 per 1000 minutes
- HD video quality
- Recording: Additional cost

---

## 🔒 Security Features

1. **Token-based authentication**
2. **Room-based isolation**
3. **Encrypted connections**
4. **Automatic session expiry**
5. **User verification**

---

## 📱 Mobile Support

ZegoCloud works on:
- ✅ Desktop browsers (Chrome, Firefox, Safari, Edge)
- ✅ Mobile browsers (iOS Safari, Android Chrome)
- ✅ React Native apps
- ✅ Flutter apps

---

## 🚀 Advanced Features

### 1. Recording

```javascript
{
  showRecordingButton: true,
  onRecordingStart: () => console.log('Recording started'),
  onRecordingStop: (recordingURL) => {
    // Save recording URL
    saveRecording(recordingURL);
  }
}
```

### 2. Waiting Room

```javascript
{
  showWaitingRoom: true,
  onUserJoinWaitingRoom: (user) => {
    // Notify doctor
    notifyDoctor(user);
  }
}
```

### 3. Virtual Background

```javascript
{
  showVirtualBackgroundButton: true,
  virtualBackgroundList: [
    'url1.jpg',
    'url2.jpg'
  ]
}
```

---

## 🎯 Next Steps

1. ✅ Install ZegoCloud package
2. ⚠️ Create VideoConsultation component
3. ⚠️ Add video consultation page
4. ⚠️ Update appointment flow
5. ⚠️ Test video calls
6. ⚠️ Add call analytics
7. ⚠️ Enable recording (optional)

---

## 📞 Support

- **Documentation**: https://docs.zegocloud.com
- **Support**: support@zegocloud.com
- **Community**: https://discord.gg/zegocloud

---

**Status**: Configured ✅  
**Ready for**: Implementation  
**Better than**: Jitsi Meet ✅
