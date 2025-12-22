import os
import logging
import requests
import json
import hashlib
import base64
from datetime import datetime

class CashfreePaymentService:
    def __init__(self):
        self.logger = logging.getLogger(__name__)
        self.app_id = os.environ.get('CASHFREE_APP_ID')
        self.secret_key = os.environ.get('CASHFREE_SECRET_KEY')
        self.mode = os.environ.get('CASHFREE_MODE', 'production')
        
        if self.mode == 'production':
            self.base_url = 'https://api.cashfree.com/pg'
        else:
            self.base_url = 'https://sandbox.cashfree.com/pg'
        
        self.api_version = os.environ.get('CASHFREE_API_VERSION', '2023-08-01')
    
    def create_order(self, order_id: str, amount: float, customer_details: dict, return_url: str):
        """Create a Cashfree payment order"""
        
        url = f"{self.base_url}/orders"
        
        headers = {
            'Content-Type': 'application/json',
            'x-api-version': self.api_version,
            'x-client-id': self.app_id,
            'x-client-secret': self.secret_key
        }
        
        payload = {
            'order_id': order_id,
            'order_amount': float(amount),
            'order_currency': 'INR',
            'customer_details': {
                'customer_id': customer_details.get('customer_id'),
                'customer_name': customer_details.get('customer_name'),
                'customer_email': customer_details.get('customer_email'),
                'customer_phone': customer_details.get('customer_phone')
            },
            'order_meta': {
                'return_url': return_url,
                'notify_url': customer_details.get('notify_url', '')
            }
        }
        
        try:
            response = requests.post(url, headers=headers, json=payload)
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            self.logger.error(f"Cashfree API Error: {e}")
            return None
    
    def get_order_status(self, order_id: str):
        """Get order payment status"""
        
        url = f"{self.base_url}/orders/{order_id}"
        
        headers = {
            'Content-Type': 'application/json',
            'x-api-version': self.api_version,
            'x-client-id': self.app_id,
            'x-client-secret': self.secret_key
        }
        
        try:
            response = requests.get(url, headers=headers)
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            self.logger.error(f"Cashfree API Error: {e}")
            return None
    
    def verify_webhook_signature(self, webhook_data: str, signature: str):
        """Verify Cashfree webhook signature"""
        webhook_secret = os.environ.get('CASHFREE_WEBHOOK_SECRET', '')
        
        computed_signature = base64.b64encode(
            hashlib.sha256(f"{webhook_data}{webhook_secret}".encode()).digest()
        ).decode()
        
        return computed_signature == signature
