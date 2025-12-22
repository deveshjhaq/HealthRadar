import os
import logging
from appwrite.client import Client
from appwrite.services.databases import Databases
from appwrite.services.storage import Storage
from appwrite.services.users import Users
from appwrite.services.account import Account
from appwrite.id import ID
from appwrite.query import Query
from typing import Optional, List, Dict

class AppwriteService:
    def __init__(self):
        self.logger = logging.getLogger(__name__)
        self.endpoint = os.environ.get('APPWRITE_ENDPOINT', 'https://cloud.appwrite.io/v1')
        self.project_id = os.environ.get('APPWRITE_PROJECT_ID', 'healthradar')
        self.api_key = os.environ.get('APPWRITE_API_KEY', '')
        self.database_id = os.environ.get('APPWRITE_DATABASE_ID', 'healthradar_db')
        
        # Initialize client
        self.client = Client()
        self.client.set_endpoint(self.endpoint)
        self.client.set_project(self.project_id)
        self.client.set_key(self.api_key)
        
        # Initialize services
        self.databases = Databases(self.client)
        self.storage = Storage(self.client)
        self.users = Users(self.client)
        
        self.enabled = os.environ.get('APPWRITE_ENABLED', 'false').lower() == 'true'
    
    # ============ DATABASE OPERATIONS ============
    
    async def create_document(self, collection_id: str, data: dict, document_id: Optional[str] = None):
        """Create a document in Appwrite database"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            doc_id = document_id or ID.unique()
            
            result = self.databases.create_document(
                database_id=self.database_id,
                collection_id=collection_id,
                document_id=doc_id,
                data=data
            )
            
            return {
                'success': True,
                'document': result,
                'id': result['$id']
            }
        except Exception as e:
            self.logger.error(f"Appwrite create document error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def get_document(self, collection_id: str, document_id: str):
        """Get a document from Appwrite database"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.databases.get_document(
                database_id=self.database_id,
                collection_id=collection_id,
                document_id=document_id
            )
            
            return {
                'success': True,
                'document': result
            }
        except Exception as e:
            self.logger.error(f"Appwrite get document error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def list_documents(self, collection_id: str, queries: List = None, limit: int = 25):
        """List documents from Appwrite database"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.databases.list_documents(
                database_id=self.database_id,
                collection_id=collection_id,
                queries=queries or [],
            )
            
            return {
                'success': True,
                'documents': result['documents'],
                'total': result['total']
            }
        except Exception as e:
            self.logger.error(f"Appwrite list documents error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def update_document(self, collection_id: str, document_id: str, data: dict):
        """Update a document in Appwrite database"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.databases.update_document(
                database_id=self.database_id,
                collection_id=collection_id,
                document_id=document_id,
                data=data
            )
            
            return {
                'success': True,
                'document': result
            }
        except Exception as e:
            self.logger.error(f"Appwrite update document error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def delete_document(self, collection_id: str, document_id: str):
        """Delete a document from Appwrite database"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            self.databases.delete_document(
                database_id=self.database_id,
                collection_id=collection_id,
                document_id=document_id
            )
            
            return {
                'success': True,
                'message': 'Document deleted successfully'
            }
        except Exception as e:
            self.logger.error(f"Appwrite delete document error: {e}")
            return {'success': False, 'message': str(e)}
    
    # ============ STORAGE OPERATIONS ============
    
    async def upload_file(self, file, bucket_id: str = 'default', file_id: Optional[str] = None):
        """Upload file to Appwrite storage"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            upload_file_id = file_id or ID.unique()
            
            # Read file content
            content = await file.read()
            
            result = self.storage.create_file(
                bucket_id=bucket_id,
                file_id=upload_file_id,
                file=content
            )
            
            # Get file URL
            file_url = f"{self.endpoint}/storage/buckets/{bucket_id}/files/{result['$id']}/view?project={self.project_id}"
            
            return {
                'success': True,
                'file': result,
                'file_id': result['$id'],
                'url': file_url,
                'name': result['name'],
                'size': result['sizeOriginal']
            }
        except Exception as e:
            self.logger.error(f"Appwrite upload file error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def get_file(self, bucket_id: str, file_id: str):
        """Get file details from Appwrite storage"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.storage.get_file(
                bucket_id=bucket_id,
                file_id=file_id
            )
            
            file_url = f"{self.endpoint}/storage/buckets/{bucket_id}/files/{file_id}/view?project={self.project_id}"
            
            return {
                'success': True,
                'file': result,
                'url': file_url
            }
        except Exception as e:
            self.logger.error(f"Appwrite get file error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def delete_file(self, bucket_id: str, file_id: str):
        """Delete file from Appwrite storage"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            self.storage.delete_file(
                bucket_id=bucket_id,
                file_id=file_id
            )
            
            return {
                'success': True,
                'message': 'File deleted successfully'
            }
        except Exception as e:
            self.logger.error(f"Appwrite delete file error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def list_files(self, bucket_id: str, limit: int = 25):
        """List files from Appwrite storage"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.storage.list_files(
                bucket_id=bucket_id,
                queries=[Query.limit(limit)]
            )
            
            files = []
            for file in result['files']:
                file_url = f"{self.endpoint}/storage/buckets/{bucket_id}/files/{file['$id']}/view?project={self.project_id}"
                files.append({
                    'file_id': file['$id'],
                    'name': file['name'],
                    'size': file['sizeOriginal'],
                    'url': file_url,
                    'created_at': file['$createdAt']
                })
            
            return {
                'success': True,
                'files': files,
                'total': result['total']
            }
        except Exception as e:
            self.logger.error(f"Appwrite list files error: {e}")
            return {'success': False, 'message': str(e)}
    
    # ============ USER OPERATIONS ============
    
    async def create_user(self, email: str, password: str, name: str, user_id: Optional[str] = None):
        """Create a user in Appwrite"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            new_user_id = user_id or ID.unique()
            
            result = self.users.create(
                user_id=new_user_id,
                email=email,
                password=password,
                name=name
            )
            
            return {
                'success': True,
                'user': result,
                'user_id': result['$id']
            }
        except Exception as e:
            self.logger.error(f"Appwrite create user error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def get_user(self, user_id: str):
        """Get user details from Appwrite"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.users.get(user_id=user_id)
            
            return {
                'success': True,
                'user': result
            }
        except Exception as e:
            self.logger.error(f"Appwrite get user error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def list_users(self, limit: int = 25):
        """List users from Appwrite"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            result = self.users.list(queries=[Query.limit(limit)])
            
            return {
                'success': True,
                'users': result['users'],
                'total': result['total']
            }
        except Exception as e:
            self.logger.error(f"Appwrite list users error: {e}")
            return {'success': False, 'message': str(e)}
    
    async def delete_user(self, user_id: str):
        """Delete user from Appwrite"""
        if not self.enabled:
            return {'success': False, 'message': 'Appwrite not enabled'}
        
        try:
            self.users.delete(user_id=user_id)
            
            return {
                'success': True,
                'message': 'User deleted successfully'
            }
        except Exception as e:
            self.logger.error(f"Appwrite delete user error: {e}")
            return {'success': False, 'message': str(e)}
