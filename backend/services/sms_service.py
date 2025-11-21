import os
import requests
import json

class Fast2SMSService:
    def __init__(self):
        self.api_key = os.environ.get('FAST2SMS_API_KEY')
        self.sender_id = os.environ.get('FAST2SMS_SENDER_ID', 'HLTRAI')
        self.route = os.environ.get('FAST2SMS_ROUTE', 'dlt')
        self.base_url = 'https://www.fast2sms.com/dev/bulkV2'
    
    def send_sms(self, phone: str, message: str):
        """Send SMS using Fast2SMS"""
        
        # Remove country code if present
        phone = phone.replace('+91', '').replace(' ', '').replace('-', '')
        
        headers = {
            'authorization': self.api_key,
            'Content-Type': 'application/json'
        }
        
        payload = {
            'route': self.route,
            'sender_id': self.sender_id,
            'message': message,
            'language': 'english',
            'flash': 0,
            'numbers': phone
        }
        
        try:
            response = requests.post(self.base_url, headers=headers, json=payload)
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            print(f"Fast2SMS API Error: {e}")
            return None
    
    def send_otp(self, phone: str, otp: str):
        """Send OTP SMS"""
        message = f"Your HealthRadar OTP is: {otp}. Valid for 10 minutes. Do not share with anyone."
        return self.send_sms(phone, message)
    
    def send_appointment_confirmation(self, phone: str, appointment_details: dict):
        """Send appointment confirmation SMS"""
        message = f"HealthRadar: Your appointment is confirmed for {appointment_details['date']} at {appointment_details['time']} with {appointment_details['provider_name']}. Booking ID: {appointment_details['booking_id']}"
        return self.send_sms(phone, message)
    
    def send_appointment_reminder(self, phone: str, appointment_details: dict):
        """Send appointment reminder SMS"""
        message = f"HealthRadar Reminder: You have an appointment tomorrow at {appointment_details['time']} with {appointment_details['provider_name']}. Address: {appointment_details['address']}"
        return self.send_sms(phone, message)
