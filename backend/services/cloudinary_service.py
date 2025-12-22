import os
import logging
import cloudinary
import cloudinary.uploader
import cloudinary.api
from typing import Optional
import tempfile
import aiofiles

class CloudinaryService:
    def __init__(self):
        self.logger = logging.getLogger(__name__)
        cloudinary.config(
            cloud_name=os.environ.get('CLOUDINARY_CLOUD_NAME', ''),
            api_key=os.environ.get('CLOUDINARY_API_KEY', ''),
            api_secret=os.environ.get('CLOUDINARY_API_SECRET', ''),
            secure=True
        )
        self.enabled = os.environ.get('CLOUDINARY_ENABLED', 'false').lower() == 'true'
    
    def upload_image(self, file_path: str, folder: str = 'healthradar', public_id: Optional[str] = None):
        """Upload image to Cloudinary"""
        if not self.enabled:
            return {'error': 'Cloudinary not enabled'}
        
        try:
            options = {
                'folder': folder,
                'resource_type': 'image',
                'allowed_formats': ['jpg', 'jpeg', 'png', 'gif', 'webp']
            }
            
            if public_id:
                options['public_id'] = public_id
            
            result = cloudinary.uploader.upload(file_path, **options)
            
            return {
                'success': True,
                'url': result.get('secure_url'),
                'public_id': result.get('public_id'),
                'format': result.get('format'),
                'width': result.get('width'),
                'height': result.get('height')
            }
        except Exception as e:
            self.logger.error(f"Cloudinary upload error: {e}")
            return {'success': False, 'error': str(e)}
    
    def upload_document(self, file_path: str, folder: str = 'healthradar/documents', public_id: Optional[str] = None):
        """Upload document (PDF, etc.) to Cloudinary"""
        if not self.enabled:
            return {'error': 'Cloudinary not enabled'}
        
        try:
            options = {
                'folder': folder,
                'resource_type': 'raw',
                'allowed_formats': ['pdf', 'doc', 'docx']
            }
            
            if public_id:
                options['public_id'] = public_id
            
            result = cloudinary.uploader.upload(file_path, **options)
            
            return {
                'success': True,
                'url': result.get('secure_url'),
                'public_id': result.get('public_id'),
                'format': result.get('format')
            }
        except Exception as e:
            self.logger.error(f"Cloudinary document upload error: {e}")
            return {'success': False, 'error': str(e)}
    
    def delete_file(self, public_id: str, resource_type: str = 'image'):
        """Delete file from Cloudinary"""
        if not self.enabled:
            return {'error': 'Cloudinary not enabled'}
        
        try:
            result = cloudinary.uploader.destroy(public_id, resource_type=resource_type)
            return {'success': True, 'result': result}
        except Exception as e:
            self.logger.error(f"Cloudinary delete error: {e}")
            return {'success': False, 'error': str(e)}
    
    def get_optimized_url(self, public_id: str, width: int = 800, quality: str = 'auto'):
        """Get optimized image URL"""
        if not self.enabled:
            return None
        
        try:
            url = cloudinary.CloudinaryImage(public_id).build_url(
                width=width,
                quality=quality,
                fetch_format='auto'
            )
            return url
        except Exception as e:
            self.logger.error(f"Cloudinary URL generation error: {e}")
            return None
    
    async def upload_file(self, file, folder: str = 'healthradar'):
        """Upload file (async) to Cloudinary from FastAPI UploadFile"""
        if not self.enabled:
            return {'success': False, 'message': 'Cloudinary not enabled'}
        
        try:
            # Read file content
            content = await file.read()
            
            # Create temporary file
            with tempfile.NamedTemporaryFile(delete=False, suffix=os.path.splitext(file.filename)[1]) as tmp:
                tmp.write(content)
                tmp_path = tmp.name
            
            try:
                # Determine resource type based on file extension
                file_ext = os.path.splitext(file.filename)[1].lower()
                if file_ext in ['.jpg', '.jpeg', '.png', '.gif', '.webp']:
                    resource_type = 'image'
                else:
                    resource_type = 'raw'
                
                # Upload to Cloudinary
                result = cloudinary.uploader.upload(
                    tmp_path,
                    folder=folder,
                    resource_type=resource_type
                )
                
                return {
                    'success': True,
                    'url': result.get('secure_url'),
                    'public_id': result.get('public_id'),
                    'format': result.get('format'),
                    'resource_type': result.get('resource_type')
                }
            finally:
                # Clean up temp file
                if os.path.exists(tmp_path):
                    os.unlink(tmp_path)
        
        except Exception as e:
            self.logger.error(f"Cloudinary async upload error: {e}")
            return {'success': False, 'message': str(e)}
