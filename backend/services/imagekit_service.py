import os
import logging
from imagekitio import ImageKit
from imagekitio.models.UploadFileRequestOptions import UploadFileRequestOptions
import tempfile
from typing import Optional

class ImageKitService:
    def __init__(self):
        self.logger = logging.getLogger(__name__)
        self.public_key = os.environ.get('IMAGEKIT_PUBLIC_KEY', 'public_uMrdSn1N1KezS+LQTo3Ouh7HGGU=')
        self.private_key = os.environ.get('IMAGEKIT_PRIVATE_KEY', 'private_dHoAoO1qpx7eY88R3cradCjHkmE=')
        self.url_endpoint = os.environ.get('IMAGEKIT_URL_ENDPOINT', 'https://ik.imagekit.io/4hmwnzav8')
        
        self.imagekit = ImageKit(
            private_key=self.private_key,
            public_key=self.public_key,
            url_endpoint=self.url_endpoint
        )
        
        self.enabled = os.environ.get('IMAGEKIT_ENABLED', 'true').lower() == 'true'
    
    async def upload_file(self, file, folder: str = 'healthradar', file_name: Optional[str] = None):
        """Upload file (async) to ImageKit from FastAPI UploadFile"""
        if not self.enabled:
            return {'success': False, 'message': 'ImageKit not enabled'}
        
        try:
            # Read file content
            content = await file.read()
            
            # Use provided filename or original
            upload_file_name = file_name or file.filename
            
            # Prepare upload options
            options = UploadFileRequestOptions(
                folder=folder,
                use_unique_file_name=True,
                response_fields=['file_id', 'name', 'url', 'thumbnail_url', 'file_type', 'size']
            )
            
            # Upload to ImageKit
            result = self.imagekit.upload_file(
                file=content,
                file_name=upload_file_name,
                options=options
            )
            
            return {
                'success': True,
                'url': result.url,
                'file_id': result.file_id,
                'name': result.name,
                'thumbnail_url': result.thumbnail_url if hasattr(result, 'thumbnail_url') else None,
                'file_type': result.file_type,
                'size': result.size,
                'folder': folder
            }
        
        except Exception as e:
            self.logger.error(f"ImageKit upload error: {e}")
            return {'success': False, 'message': str(e)}
    
    def delete_file(self, file_id: str):
        """Delete file from ImageKit"""
        if not self.enabled:
            return {'success': False, 'message': 'ImageKit not enabled'}
        
        try:
            result = self.imagekit.delete_file(file_id=file_id)
            return {'success': True, 'result': result}
        except Exception as e:
            self.logger.error(f"ImageKit delete error: {e}")
            return {'success': False, 'message': str(e)}
    
    def get_file_details(self, file_id: str):
        """Get file details from ImageKit"""
        if not self.enabled:
            return {'success': False, 'message': 'ImageKit not enabled'}
        
        try:
            result = self.imagekit.get_file_details(file_id=file_id)
            return {
                'success': True,
                'file_id': result.file_id,
                'name': result.name,
                'url': result.url,
                'thumbnail_url': result.thumbnail_url if hasattr(result, 'thumbnail_url') else None,
                'file_type': result.file_type,
                'size': result.size,
                'created_at': result.created_at
            }
        except Exception as e:
            self.logger.error(f"ImageKit get file details error: {e}")
            return {'success': False, 'message': str(e)}
    
    def get_optimized_url(self, file_path: str, width: int = 800, height: int = None, quality: int = 80):
        """Get optimized image URL with transformations"""
        if not self.enabled:
            return None
        
        try:
            transformations = [
                {'width': str(width), 'quality': str(quality)}
            ]
            
            if height:
                transformations[0]['height'] = str(height)
            
            url = self.imagekit.url({
                'path': file_path,
                'transformation': transformations
            })
            
            return url
        except Exception as e:
            self.logger.error(f"ImageKit URL generation error: {e}")
            return None
    
    def list_files(self, folder: str = None, limit: int = 100):
        """List files from ImageKit"""
        if not self.enabled:
            return {'success': False, 'message': 'ImageKit not enabled'}
        
        try:
            options = {'limit': limit}
            if folder:
                options['path'] = folder
            
            result = self.imagekit.list_files(options=options)
            
            files = []
            for file in result.list:
                files.append({
                    'file_id': file.file_id,
                    'name': file.name,
                    'url': file.url,
                    'thumbnail_url': file.thumbnail_url if hasattr(file, 'thumbnail_url') else None,
                    'file_type': file.file_type,
                    'size': file.size,
                    'created_at': file.created_at
                })
            
            return {
                'success': True,
                'files': files,
                'count': len(files)
            }
        except Exception as e:
            self.logger.error(f"ImageKit list files error: {e}")
            return {'success': False, 'message': str(e)}
