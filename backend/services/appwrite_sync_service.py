"""
Appwrite Sync Service
Syncs data between MongoDB (primary) and Appwrite (real-time/storage)
"""
import os
from appwrite.client import Client
from appwrite.services.databases import Databases
from appwrite.services.users import Users
from appwrite.exception import AppwriteException
from typing import Optional, Dict, Any
import logging

logger = logging.getLogger(__name__)

class AppwriteSyncService:
    def __init__(self):
        self.enabled = False
        self.client = None
        self.databases = None
        self.users_service = None
        self.database_id = "healthradar-db"
        
        # Initialize if credentials exist
        endpoint = os.getenv('APPWRITE_ENDPOINT', 'https://sgp.cloud.appwrite.io/v1')
        project_id = os.getenv('APPWRITE_PROJECT_ID', '692567e0002c73a29060')
        api_key = os.getenv('APPWRITE_API_KEY')
        
        if endpoint and project_id and api_key:
            try:
                self.client = Client()
                self.client.set_endpoint(endpoint)
                self.client.set_project(project_id)
                self.client.set_key(api_key)
                
                self.databases = Databases(self.client)
                self.users_service = Users(self.client)
                self.enabled = True
                logger.info("✓ Appwrite Sync Service initialized")
            except Exception as e:
                logger.warning(f"Appwrite sync disabled: {e}")
    
    async def sync_user_to_appwrite(self, user_data: Dict[str, Any]) -> Optional[str]:
        """
        Sync MongoDB user to Appwrite
        Returns: Appwrite document ID or None
        """
        if not self.enabled:
            return None
        
        try:
            import asyncio
            # Run sync Appwrite SDK in thread pool to avoid blocking
            loop = asyncio.get_event_loop()
            return await loop.run_in_executor(None, self._sync_user_sync, user_data)
        except Exception as e:
            logger.error(f"Failed to sync user to Appwrite: {e}")
            return None
    
    def _sync_user_sync(self, user_data: Dict[str, Any]) -> Optional[str]:
        """Synchronous implementation for thread pool execution"""
        try:
            # Check if user already exists in Appwrite
            try:
                result = self.databases.list_documents(
                    database_id=self.database_id,
                    collection_id='users',
                    queries=[f'equal("email", "{user_data["email"]}")']
                )
                
                if result['total'] > 0:
                    # Update existing
                    doc_id = result['documents'][0]['$id']
                    self.databases.update_document(
                        database_id=self.database_id,
                        collection_id='users',
                        document_id=doc_id,
                        data={
                            'name': user_data.get('name'),
                            'phone': user_data.get('phone'),
                            'role': user_data.get('role'),
                            'phone_verified': user_data.get('phone_verified', False)
                        }
                    )
                    logger.info(f"Updated Appwrite user: {doc_id}")
                    return doc_id
            except AppwriteException:
                pass  # User doesn't exist, create new
            
            # Create new user in Appwrite
            result = self.databases.create_document(
                database_id=self.database_id,
                collection_id='users',
                document_id='unique()',
                data={
                    'email': user_data['email'],
                    'name': user_data['name'],
                    'phone': user_data['phone'],
                    'role': user_data['role'],
                    'phone_verified': user_data.get('phone_verified', False)
                },
                permissions=[
                    f'read("user:{user_data.get("id", "")}")',
                    'read("role:admin")'
                ]
            )
            
            logger.info(f"Created Appwrite user: {result['$id']}")
            return result['$id']
            
        except Exception as e:
            logger.error(f"Sync error: {e}")
            return None
    
    async def sync_appointment_to_appwrite(self, appointment_data: Dict[str, Any]) -> Optional[str]:
        """Sync appointment to Appwrite for real-time updates"""
        if not self.enabled:
            return None
        
        try:
            # Create appointments collection if needed (admin should do this once)
            result = self.databases.create_document(
                database_id=self.database_id,
                collection_id='appointments',
                document_id='unique()',
                data={
                    'user_id': appointment_data['user_id'],
                    'provider_id': appointment_data['provider_id'],
                    'appointment_date': appointment_data['appointment_date'],
                    'appointment_time': appointment_data['appointment_time'],
                    'status': appointment_data.get('status', 'pending'),
                    'consultation_type': appointment_data.get('consultation_type', 'in-person')
                },
                permissions=[
                    f'read("user:{appointment_data["user_id"]}")',
                    'read("role:admin")',
                    'read("role:doctor")'
                ]
            )
            
            logger.info(f"Synced appointment to Appwrite: {result['$id']}")
            return result['$id']
            
        except Exception as e:
            logger.error(f"Failed to sync appointment: {e}")
            return None
    
    def get_realtime_subscription_url(self, channel: str) -> Optional[str]:
        """Get Appwrite realtime subscription URL for frontend"""
        if not self.enabled:
            return None
        
        endpoint = os.getenv('APPWRITE_ENDPOINT', 'https://sgp.cloud.appwrite.io/v1')
        project_id = os.getenv('APPWRITE_PROJECT_ID')
        
        return f"{endpoint}/realtime?project={project_id}&channels[]={channel}"

# Singleton instance
appwrite_sync = AppwriteSyncService()
