import os
import httpx
import logging

logger = logging.getLogger(__name__)

class Fast2SMSService:
    def __init__(self):
        self.api_key = os.environ.get('FAST2SMS_API_KEY')
        self.sender_id = os.environ.get('FAST2SMS_SENDER_ID', 'HLTRAI')
        self.route = os.environ.get('FAST2SMS_ROUTE', 'dlt')
        self.otp_template_id = os.environ.get('FAST2SMS_OTP_TEMPLATE_ID', '199219')
        self.api_url = os.environ.get('FAST2SMS_API_URL', 'https://www.fast2sms.com/dev/bulkV2')
    
    def _clean_phone(self, phone: str) -> str:
        """Clean phone number - remove country code and special characters"""
        return phone.replace('+91', '').replace(' ', '').replace('-', '').strip()
    
    async def send_otp(self, phone: str, otp: str) -> dict:
        """Send OTP using DLT template"""
        phone = self._clean_phone(phone)
        
        # Only log OTP in non-production environments
        if os.environ.get("ENV", "development").lower() != "production":
            logger.info(f"OTP for {phone}: {otp}")
        
        try:
            params = {
                'authorization': self.api_key,
                'route': self.route,
                'sender_id': self.sender_id,
                'message': self.otp_template_id,
                'variables_values': otp,
                'flash': '0',
                'numbers': phone
            }
            
            async with httpx.AsyncClient() as client:
                response = await client.get(self.api_url, params=params, timeout=10.0)
                data = response.json()
                
                if data.get('return') == True:
                    logger.info(f"OTP sent successfully to {phone}")
                    return {
                        'success': True,
                        'message': 'OTP sent successfully',
                        'request_id': data.get('request_id')
                    }
                else:
                    logger.error(f"Failed to send OTP: {data.get('message')}")
                    # In non-production, we already logged the OTP above
                    return {
                        'success': True,
                        'message': 'OTP available in logs (SMS service unavailable)'
                    }
        
        except Exception as e:
            logger.error(f"Error sending OTP: {str(e)}")
            # In non-production, OTP is already logged; in production, fail closed
            if os.environ.get("ENV", "development").lower() != "production":
                return {
                    'success': True,
                    'message': 'OTP available in logs (SMS error)'
                }
            return {'success': False, 'message': 'Failed to send OTP'}
    
    async def send_sms(self, phone: str, message: str, template_id: str = None, variables: str = None) -> dict:
        """Send custom SMS"""
        phone = self._clean_phone(phone)
        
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
                    logger.info(f"SMS sent successfully to {phone}")
                    return {
                        'success': True,
                        'message': 'SMS sent successfully',
                        'request_id': data.get('request_id')
                    }
                else:
                    logger.error(f"Failed to send SMS: {data.get('message')}")
                    return {
                        'success': False,
                        'message': data.get('message', 'Failed to send SMS')
                    }
        
        except Exception as e:
            logger.error(f"Error sending SMS: {str(e)}")
            return {
                'success': False,
                'message': f'Error sending SMS: {str(e)}'
            }
    
    async def send_appointment_confirmation(self, phone: str, appointment_details: dict) -> dict:
        """Send appointment confirmation SMS"""
        message = f"Your appointment with {appointment_details.get('provider_name')} is confirmed for {appointment_details.get('date')} at {appointment_details.get('time')}. Booking ID: {appointment_details.get('booking_id')}"
        return await self.send_sms(phone, message)
    
    async def send_appointment_reminder(self, phone: str, appointment_details: dict) -> dict:
        """Send appointment reminder SMS"""
        message = f"Reminder: Your appointment is tomorrow at {appointment_details.get('time')} with {appointment_details.get('provider_name')}. Please arrive 10 minutes early."
        return await self.send_sms(phone, message)
    
    async def send_appointment_cancellation(self, phone: str, appointment_details: dict) -> dict:
        """Send appointment cancellation SMS"""
        message = f"Your appointment on {appointment_details.get('date')} has been cancelled. Refund will be processed in 5-7 days."
        return await self.send_sms(phone, message)
