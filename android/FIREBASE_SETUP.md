# Firebase Setup for HealthRadar Android App

This document explains how to set up Firebase Cloud Messaging (FCM) for the HealthRadar Android app.

## Prerequisites

1. A Firebase project
2. Android Studio
3. Google account

## Setup Steps

### 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Create a project" or select an existing project
3. Follow the setup wizard

### 2. Add Android App to Firebase Project

1. In the Firebase console, click "Add app" and select Android
2. Enter the package name: `com.healthradar.app`
3. Enter app nickname: `HealthRadar Android`
4. Enter SHA-1 certificate fingerprint (optional for development)

### 3. Download google-services.json

1. Download the `google-services.json` file from Firebase console
2. Place it in the `android/app/` directory
3. Replace the template file `google-services.json.template`

### 4. Enable Firebase Cloud Messaging

1. In Firebase console, go to "Cloud Messaging"
2. No additional setup required - FCM is enabled by default

### 5. Configure Backend API

The backend API should have an endpoint to receive and store FCM tokens:

```
PUT /api/auth/fcm-token
Content-Type: application/json
Authorization: Bearer <JWT_TOKEN>

{
  "fcm_token": "FCM_TOKEN_STRING"
}
```

### 6. Test FCM

1. Build and run the app
2. Login with a user account
3. Check logs for FCM token registration
4. Send a test notification from Firebase console

## FCM Implementation Details

### Service Class
- `HealthRadarFirebaseMessagingService`: Handles incoming FCM messages
- Displays notifications with deep links
- Stores notifications in local database

### Token Management
- `FCMTokenManager`: Manages token registration and updates
- Automatically registers token on login
- Clears token on logout

### Deep Links
Supported deep link formats:
- `healthradar://app/appointment/{appointmentId}`
- `healthradar://app/chat/{appointmentId}`
- `healthradar://app/video/{appointmentId}`
- `healthradar://app/provider/{providerId}`
- `healthradar://app/article/{articleId}`
- `healthradar://app/notifications`

### Notification Types
- `appointment_confirmed`: Appointment confirmation
- `appointment_reminder`: 24-hour reminder
- `chat_message`: New chat message
- `video_call_ready`: Video call ready
- `refund_approved`: Refund approved
- `article_published`: New article published

## Troubleshooting

### Common Issues

1. **google-services.json not found**
   - Ensure the file is in `android/app/` directory
   - Check file name is exactly `google-services.json`

2. **FCM token not received**
   - Check internet connection
   - Verify Firebase project configuration
   - Check app package name matches Firebase configuration

3. **Notifications not displayed**
   - Check notification permissions
   - Verify notification channel creation
   - Check device notification settings

### Debug Commands

```bash
# Check FCM token in logs
adb logcat | grep "FCM"

# Check notification channel
adb shell dumpsys notification_listener

# Test deep links
adb shell am start -W -a android.intent.action.VIEW -d "healthradar://app/notifications" com.healthradar.app
```

## Security Considerations

1. **Token Security**: FCM tokens are stored securely using EncryptedSharedPreferences
2. **Deep Link Validation**: All deep links are validated before navigation
3. **Authentication**: FCM token updates require valid JWT authentication
4. **Data Privacy**: Notification data is stored locally and synced with backend

## Production Deployment

1. Generate release SHA-1 certificate fingerprint
2. Add fingerprint to Firebase project
3. Update google-services.json with production configuration
4. Test FCM in production environment
5. Monitor FCM delivery reports in Firebase console