# Fast2SMS Integration Guide

## ✅ Configuration Complete

```
API Key: N04ax4sBBqL4hvz227HLGSeHPBqNggNlEFLxjmJtsrUHiGYeNfWevrQsYaMP
Sender ID: HLTRAI
Route: DLT
OTP Template ID: 199219
API URL: https://www.fast2sms.com/dev/bulkV2
```

---

## 📱 API Endpoint

```
GET https://www.fast2sms.com/dev/bulkV2
```

### Query Parameters:
- `authorization` - Your API key
- `route` - dlt (for DLT compliant SMS)
- `sender_id` - HLTRAI
- `message` - Template ID (199219 for OTP)
- `variables_values` - OTP code or dynamic values
- `numbers` - Recipient phone number(s)
- `flash` - 0 (normal SMS) or 1 (flash SMS)
- `schedule_time` - Optional scheduling

---

## 🔧 Backend Implementation

### Update `backend/services/sms_service.py`

```python
import os
import httpx
from typing import Optional

class Fast2SMSService:
    def __init__(self):
        self.api_key = os.getenv('FAST2SMS_API_KEY')
        self.sender_id = os.getenv('FAST2SMS_SENDER_ID', 'HLTRAI')
        self.route = os.getenv('FAST2SMS_ROUTE', 'dlt')
        self.otp_template_id = os.getenv('FAST2SMS_OTP_TEMPLATE_ID', '199219')
        self.api_url = os.getenv('FAST2SMS_API_URL', 'https://www.fast2sms.com/dev/bulkV2')
    
    async def send_otp(self, phone: str, otp: str) -> dict:
        """Send OTP to phone number"""
        try:
            params = {
                'authorization': self.api_key,
                'route': self.route,
                'sender_id': self.sender_id,
                'message': self.otp_template_id,
                'variables_values': otp,  # OTP code
                'flash': '0',
                'numbers': phone
            }
            
            async with httpx.AsyncClient() as client:
                response = await client.get(self.api_url, params=params, timeout=10.0)
                data = response.json()
                
                if data.get('return') == True:
                    return {
                        'success': True,
                        'message': 'OTP sent successfully',
                        'message_id': data.get('request_id')
                    }
                else:
                    return {
                        'success': False,
                        'message': data.get('message', 'Failed to send OTP')
                    }
        
        except Exception as e:
            return {
                'success': False,
                'message': f'Error sending OTP: {str(e)}'
            }
    
    async def send_sms(
        self, 
        phone: str, 
        message: str, 
        template_id: Optional[str] = None,
        variables: Optional[str] = None
    ) -> dict:
        """Send custom SMS"""
        try:
            params = {
                'authorization': self.api_key,
                'route': self.route,
                'sender_id': self.sender_id,
                'message': template_id or message,
                'flash': '0',
                'numbers': phone
            }
            
            if variables:
                params['variables_values'] = variables
            
            async with httpx.AsyncClient() as client:
                response = await client.get(self.api_url, params=params, timeout=10.0)
                data = response.json()
                
                if data.get('return') == True:
                    return {
                        'success': True,
                        'message': 'SMS sent successfully',
                        'message_id': data.get('request_id')
                    }
                else:
                    return {
                        'success': False,
                        'message': data.get('message', 'Failed to send SMS')
                    }
        
        except Exception as e:
            return {
                'success': False,
                'message': f'Error sending SMS: {str(e)}'
            }
    
    async def send_appointment_confirmation(
        self, 
        phone: str, 
        appointment_details: dict
    ) -> dict:
        """Send appointment confirmation SMS"""
        # You'll need to create a DLT template for this
        # For now, using generic message
        message = f"Your appointment is confirmed for {appointment_details.get('date')} at {appointment_details.get('time')}"
        return await self.send_sms(phone, message)
    
    async def send_appointment_reminder(
        self, 
        phone: str, 
        appointment_details: dict
    ) -> dict:
        """Send appointment reminder SMS"""
        message = f"Reminder: Your appointment is tomorrow at {appointment_details.get('time')}"
        return await self.send_sms(phone, message)
```

---

## 🔐 OTP Implementation

### 1. Generate and Store OTP

Add to `backend/server.py`:

```python
import random
from datetime import datetime, timedelta

# In-memory OTP storage (use Redis in production)
otp_storage = {}

def generate_otp() -> str:
    """Generate 6-digit OTP"""
    return str(random.randint(100000, 999999))

@api_router.post("/sms/send-otp")
async def send_otp(phone: str):
    """Send OTP to phone number"""
    # Generate OTP
    otp = generate_otp()
    
    # Store OTP with expiration (5 minutes)
    otp_storage[phone] = {
        'otp': otp,
        'expires_at': datetime.now() + timedelta(minutes=5),
        'attempts': 0
    }
    
    # Send OTP via Fast2SMS
    result = await sms_service.send_otp(phone, otp)
    
    if result['success']:
        return {
            'success': True,
            'message': 'OTP sent successfully',
            'expires_in': 300  # 5 minutes in seconds
        }
    else:
        raise HTTPException(status_code=500, detail=result['message'])

@api_router.post("/sms/verify-otp")
async def verify_otp(phone: str, otp: str):
    """Verify OTP"""
    stored_data = otp_storage.get(phone)
    
    if not stored_data:
        raise HTTPException(status_code=400, detail="OTP not found or expired")
    
    # Check expiration
    if datetime.now() > stored_data['expires_at']:
        del otp_storage[phone]
        raise HTTPException(status_code=400, detail="OTP expired")
    
    # Check attempts
    if stored_data['attempts'] >= 3:
        del otp_storage[phone]
        raise HTTPException(status_code=400, detail="Too many attempts")
    
    # Verify OTP
    if stored_data['otp'] == otp:
        del otp_storage[phone]
        return {
            'success': True,
            'message': 'OTP verified successfully'
        }
    else:
        stored_data['attempts'] += 1
        raise HTTPException(status_code=400, detail="Invalid OTP")

@api_router.post("/sms/resend-otp")
async def resend_otp(phone: str):
    """Resend OTP"""
    # Delete old OTP
    if phone in otp_storage:
        del otp_storage[phone]
    
    # Send new OTP
    return await send_otp(phone)
```

---

## 📧 SMS Templates

### DLT Templates Required:

1. **OTP Template** (Already have: 199219)
   ```
   Your OTP is {#var#}. Valid for 5 minutes. Do not share with anyone.
   ```

2. **Appointment Confirmation**
   ```
   Your appointment with {#var#} is confirmed for {#var#} at {#var#}. 
   Booking ID: {#var#}
   ```

3. **Appointment Reminder**
   ```
   Reminder: Your appointment with {#var#} is tomorrow at {#var#}. 
   Please arrive 10 minutes early.
   ```

4. **Appointment Cancellation**
   ```
   Your appointment on {#var#} has been cancelled. 
   Refund will be processed in 5-7 days.
   ```

---

## 🎯 Use Cases

### 1. User Registration/Login
```python
# Send OTP for verification
await sms_service.send_otp(user.phone, otp_code)
```

### 2. Appointment Confirmation
```python
# After successful booking
await sms_service.send_appointment_confirmation(
    user.phone,
    {
        'date': '2024-01-15',
        'time': '10:00 AM',
        'provider': 'Dr. Smith'
    }
)
```

### 3. Appointment Reminder
```python
# Send 24 hours before appointment
await sms_service.send_appointment_reminder(
    user.phone,
    {
        'time': '10:00 AM',
        'provider': 'Dr. Smith'
    }
)
```

### 4. Status Updates
```python
# When appointment status changes
await sms_service.send_sms(
    user.phone,
    f"Your appointment status: {new_status}"
)
```

---

## 🧪 Testing

### Test OTP Sending:

```bash
curl -X POST "http://localhost:8000/api/sms/send-otp?phone=9876543210"
```

### Test OTP Verification:

```bash
curl -X POST "http://localhost:8000/api/sms/verify-otp?phone=9876543210&otp=123456"
```

### Direct API Test:

```bash
curl "https://www.fast2sms.com/dev/bulkV2?authorization=N04ax4sBBqL4hvz227HLGSeHPBqNggNlEFLxjmJtsrUHiGYeNfWevrQsYaMP&route=dlt&sender_id=HLTRAI&message=199219&variables_values=123456&flash=0&numbers=9876543210"
```

---

## 📊 Response Format

### Success Response:
```json
{
  "return": true,
  "request_id": "abc123xyz",
  "message": ["SMS sent successfully"]
}
```

### Error Response:
```json
{
  "return": false,
  "message": "Invalid API key"
}
```

---

## ⚠️ Important Notes

1. **DLT Compliance**: All templates must be registered with DLT
2. **Rate Limits**: Check Fast2SMS dashboard for limits
3. **Credits**: Monitor SMS credits regularly
4. **Phone Format**: Use 10-digit Indian mobile numbers (without +91)
5. **Template Variables**: Use `{#var#}` in DLT templates
6. **Production**: Use Redis for OTP storage instead of in-memory

---

## 🔒 Security Best Practices

1. **OTP Expiration**: Set 5-minute expiry
2. **Attempt Limits**: Max 3 verification attempts
3. **Rate Limiting**: Limit OTP requests per phone (1 per minute)
4. **Logging**: Log all SMS attempts for audit
5. **Error Handling**: Don't expose sensitive info in errors

---

## 💰 Cost Optimization

1. **Batch SMS**: Send multiple SMS in one request
2. **Template Reuse**: Use same template for similar messages
3. **Timing**: Send reminders at optimal times
4. **Validation**: Validate phone numbers before sending
5. **Monitoring**: Track delivery rates and optimize

---

## 📈 Monitoring

### Track These Metrics:
- SMS sent count
- Delivery success rate
- Failed SMS reasons
- OTP verification rate
- Average delivery time
- Credit balance

---

## 🚀 Next Steps

1. ✅ API key configured
2. ⚠️ Update `sms_service.py` with new implementation
3. ⚠️ Add OTP endpoints to `server.py`
4. ⚠️ Register additional DLT templates
5. ⚠️ Implement Redis for OTP storage (production)
6. ⚠️ Add SMS logging and monitoring
7. ⚠️ Test OTP flow end-to-end

---

**Status**: API Configured ✅  
**Ready for**: Implementation  
**Documentation**: https://docs.fast2sms.com
