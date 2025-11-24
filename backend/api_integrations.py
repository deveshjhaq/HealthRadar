"""
Complete API Integrations for HealthRadar
All third-party API implementations in one place
"""

import os
import random
import hmac
import hashlib
import time
import json
import base64
from datetime import datetime, timedelta
from typing import Optional, Dict
import httpx
from fastapi import HTTPException
import cloudinary
import cloudinary.uploader
from motor.motor_asyncio import AsyncIOMotorClient

# Initialize Cloudinary
cloudinary.config(
    cloud_name=os.getenv('CLOUDINARY_CLOUD_NAME'),
    api_key=os.getenv('CLOUDINARY_API_KEY'),
    api_secret=os.getenv('CLOUDINARY_API_SECRET')
)

# OTP Storage (use Redis in production)
otp_storage = {}

# ============ OTP MANAGEMENT ============

def generate_otp() -> str:
    """Generate 6-digit OTP"""
    return str(random.randint(100000, 999999))

async def store_otp(phone: str, otp: str):
    """Store OTP with expiration"""
    otp_storage[phone] = {
        'otp': otp,
        'expires_at': datetime.now() + timedelta(minutes=5),
        'attempts': 0,
        'created_at': datetime.now()
    }

async def verify_otp(phone: str, otp: str) -> bool:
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
        return True
    else:
        stored_data['attempts'] += 1
        raise HTTPException(status_code=400, detail="Invalid OTP")

# ============ CLOUDINARY INTEGRATION ============

async def upload_to_cloudinary(file, folder: str = "healthradar") -> Dict:
    """Upload file to Cloudinary"""
    try:
        # Check if Cloudinary is enabled
        if os.getenv('CLOUDINARY_ENABLED', 'false').lower() != 'true':
            raise Exception("Cloudinary is not enabled")
        
        # Upload file
        result = cloudinary.uploader.upload(
            file,
            folder=folder,
            resource_type="auto"
        )
        
        return {
            'success': True,
            'url': result['secure_url'],
            'public_id': result['public_id'],
            'format': result.get('format'),
            'size': result.get('bytes')
        }
    
    except Exception as e:
        return {
            'success': False,
            'message': f'Upload failed: {str(e)}'
        }

async def delete_from_cloudinary(public_id: str) -> Dict:
    """Delete file from Cloudinary"""
    try:
        result = cloudinary.uploader.destroy(public_id)
        return {
            'success': result.get('result') == 'ok',
            'message': 'File deleted successfully'
        }
    except Exception as e:
        return {
            'success': False,
            'message': f'Delete failed: {str(e)}'
        }

# ============ GOOGLE MAPS INTEGRATION ============

async def geocode_address(address: str) -> Optional[Dict]:
    """Convert address to coordinates using Google Maps"""
    api_key = os.getenv('GOOGLE_MAPS_API_KEY')
    
    if not api_key:
        return None
    
    try:
        async with httpx.AsyncClient() as client:
            response = await client.get(
                "https://maps.googleapis.com/maps/api/geocode/json",
                params={
                    'address': address,
                    'key': api_key
                }
            )
            data = response.json()
            
            if data['status'] == 'OK' and data['results']:
                location = data['results'][0]['geometry']['location']
                return {
                    'lat': location['lat'],
                    'lng': location['lng'],
                    'formatted_address': data['results'][0]['formatted_address']
                }
            
            return None
    
    except Exception as e:
        print(f"Geocoding error: {e}")
        return None

async def reverse_geocode(lat: float, lng: float) -> Optional[Dict]:
    """Convert coordinates to address"""
    api_key = os.getenv('GOOGLE_MAPS_API_KEY')
    
    if not api_key:
        return None
    
    try:
        async with httpx.AsyncClient() as client:
            response = await client.get(
                "https://maps.googleapis.com/maps/api/geocode/json",
                params={
                    'latlng': f"{lat},{lng}",
                    'key': api_key
                }
            )
            data = response.json()
            
            if data['status'] == 'OK' and data['results']:
                return {
                    'address': data['results'][0]['formatted_address'],
                    'components': data['results'][0]['address_components']
                }
            
            return None
    
    except Exception as e:
        print(f"Reverse geocoding error: {e}")
        return None

def calculate_distance(lat1: float, lon1: float, lat2: float, lon2: float) -> float:
    """Calculate distance between two coordinates in kilometers"""
    from math import radians, sin, cos, sqrt, atan2
    
    R = 6371  # Earth's radius in km
    
    lat1, lon1, lat2, lon2 = map(radians, [lat1, lon1, lat2, lon2])
    
    dlat = lat2 - lat1
    dlon = lon2 - lon1
    
    a = sin(dlat/2)**2 + cos(lat1) * cos(lat2) * sin(dlon/2)**2
    c = 2 * atan2(sqrt(a), sqrt(1-a))
    
    return R * c

# ============ ZEGOCLOUD INTEGRATION ============

def generate_zegocloud_token(user_id: str, room_id: str) -> str:
    """Generate ZegoCloud token for video consultation"""
    app_id = int(os.getenv('ZEGOCLOUD_APP_ID', 0))
    server_secret = os.getenv('ZEGOCLOUD_SERVER_SECRET', '')
    
    if not app_id or not server_secret:
        raise Exception("ZegoCloud credentials not configured")
    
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

# ============ GEOAPIFY INTEGRATION (Backup) ============

async def geocode_with_geoapify(address: str) -> Optional[Dict]:
    """Geocode using Geoapify as backup"""
    api_key = os.getenv('GEOAPIFY_API_KEY')
    
    if not api_key:
        return None
    
    try:
        async with httpx.AsyncClient() as client:
            response = await client.get(
                "https://api.geoapify.com/v1/geocode/search",
                params={
                    'text': address,
                    'apiKey': api_key
                }
            )
            data = response.json()
            
            if data.get('features') and len(data['features']) > 0:
                props = data['features'][0]['properties']
                return {
                    'lat': props['lat'],
                    'lng': props['lon'],
                    'formatted_address': props.get('formatted')
                }
            
            return None
    
    except Exception as e:
        print(f"Geoapify error: {e}")
        return None
