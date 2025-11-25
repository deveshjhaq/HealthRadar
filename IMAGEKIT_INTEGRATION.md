# 🖼️ ImageKit Integration - Complete Guide

## ✅ What's Been Added

ImageKit has been fully integrated as an alternative/additional image storage service alongside Cloudinary.

---

## 📦 Components Added

### 1. **ImageKit Service**
**Location:** `backend/services/imagekit_service.py`

**Features:**
- Async file upload
- File deletion
- Get file details
- List files in folder
- Generate optimized URLs with transformations
- Full error handling

### 2. **Backend Endpoints (4 new)**
- `POST /api/upload/imagekit` - Upload file
- `DELETE /api/upload/imagekit/{file_id}` - Delete file
- `GET /api/upload/imagekit/{file_id}` - Get file details
- `GET /api/upload/imagekit/list/{folder}` - List files in folder

### 3. **Configuration**
- ✅ ImageKit credentials added to `.env`
- ✅ `imagekitio` package added to `requirements.txt`
- ✅ Service initialized in `server.py`

---

## 🔑 Credentials (Already Configured)

```env
# ImageKit Configuration
IMAGEKIT_PUBLIC_KEY=public_uMrdSn1N1KezS+LQTo3Ouh7HGGU=
IMAGEKIT_PRIVATE_KEY=private_dHoAoO1qpx7eY88R3cradCjHkmE=
IMAGEKIT_URL_ENDPOINT=https://ik.imagekit.io/4hmwnzav8
IMAGEKIT_ID=4hmwnzav8
IMAGEKIT_ENABLED=true
```

---

## 🚀 Installation

```bash
cd backend
pip install -r requirements.txt
```

This will install: `imagekitio==3.2.0`

---

## 📖 API Usage

### 1. Upload File to ImageKit

```bash
curl -X POST "http://localhost:8000/api/upload/imagekit" \
  -F "file=@image.jpg" \
  -F "folder=healthradar/profiles"
```

**Response:**
```json
{
  "success": true,
  "url": "https://ik.imagekit.io/4hmwnzav8/healthradar/profiles/image_abc123.jpg",
  "file_id": "abc123xyz",
  "name": "image_abc123.jpg",
  "thumbnail_url": "https://ik.imagekit.io/4hmwnzav8/tr:n-media_library_thumbnail/healthradar/profiles/image_abc123.jpg",
  "file_type": "image",
  "size": 245678,
  "message": "File uploaded successfully"
}
```

### 2. Delete File from ImageKit

```bash
curl -X DELETE "http://localhost:8000/api/upload/imagekit/abc123xyz"
```

**Response:**
```json
{
  "success": true,
  "message": "File deleted successfully"
}
```

### 3. Get File Details

```bash
curl "http://localhost:8000/api/upload/imagekit/abc123xyz"
```

**Response:**
```json
{
  "success": true,
  "file_id": "abc123xyz",
  "name": "image.jpg",
  "url": "https://ik.imagekit.io/4hmwnzav8/healthradar/profiles/image.jpg",
  "thumbnail_url": "https://ik.imagekit.io/4hmwnzav8/tr:n-media_library_thumbnail/healthradar/profiles/image.jpg",
  "file_type": "image",
  "size": 245678,
  "created_at": "2025-01-15T10:30:00Z"
}
```

### 4. List Files in Folder

```bash
curl "http://localhost:8000/api/upload/imagekit/list/healthradar?limit=50"
```

**Response:**
```json
{
  "success": true,
  "files": [
    {
      "file_id": "abc123",
      "name": "image1.jpg",
      "url": "https://ik.imagekit.io/4hmwnzav8/healthradar/image1.jpg",
      "thumbnail_url": "...",
      "file_type": "image",
      "size": 123456,
      "created_at": "2025-01-15T10:30:00Z"
    }
  ],
  "count": 1
}
```

---

## 💻 Frontend Integration

### Using with FileUpload Component

Update your FileUpload component to use ImageKit:

```jsx
import React, { useState } from 'react';
import axios from 'axios';

const FileUploadImageKit = ({ onUploadSuccess }) => {
  const [file, setFile] = useState(null);
  const [uploading, setUploading] = useState(false);

  const handleUpload = async () => {
    if (!file) return;
    
    setUploading(true);
    
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('folder', 'healthradar/documents');
      
      const response = await axios.post('/api/upload/imagekit', formData, {
        headers: { 'Content-Type': 'multipart/form-data' }
      });
      
      if (response.data.success) {
        console.log('Uploaded:', response.data);
        if (onUploadSuccess) onUploadSuccess(response.data);
      }
    } catch (error) {
      console.error('Upload failed:', error);
    } finally {
      setUploading(false);
    }
  };
  
  return (
    <div>
      <input 
        type="file" 
        onChange={(e) => setFile(e.target.files[0])}
      />
      <button onClick={handleUpload} disabled={uploading}>
        {uploading ? 'Uploading...' : 'Upload to ImageKit'}
      </button>
    </div>
  );
};

export default FileUploadImageKit;
```

---

## 🎨 Image Transformations

ImageKit provides powerful URL-based transformations:

### Get Optimized URL

```python
# In your backend code
from services.imagekit_service import ImageKitService

imagekit = ImageKitService()

# Get optimized URL with transformations
optimized_url = imagekit.get_optimized_url(
    file_path='/healthradar/image.jpg',
    width=800,
    height=600,
    quality=80
)
```

### Direct URL Transformations

You can also transform images directly in the URL:

```
# Original
https://ik.imagekit.io/4hmwnzav8/healthradar/image.jpg

# Resize to 400px width
https://ik.imagekit.io/4hmwnzav8/tr:w-400/healthradar/image.jpg

# Resize and compress
https://ik.imagekit.io/4hmwnzav8/tr:w-400,q-80/healthradar/image.jpg

# Crop to square
https://ik.imagekit.io/4hmwnzav8/tr:w-400,h-400,c-at_max/healthradar/image.jpg

# Multiple transformations
https://ik.imagekit.io/4hmwnzav8/tr:w-400,h-400,q-80,f-auto/healthradar/image.jpg
```

**Common Transformations:**
- `w-{width}` - Width
- `h-{height}` - Height
- `q-{quality}` - Quality (1-100)
- `f-auto` - Auto format (WebP, AVIF)
- `c-at_max` - Crop mode
- `r-{radius}` - Border radius
- `bl-{amount}` - Blur

---

## 🔄 Cloudinary vs ImageKit

### When to Use Cloudinary:
- Video processing
- Advanced AI features
- Existing Cloudinary workflows

### When to Use ImageKit:
- Better performance (CDN)
- Real-time image transformations
- Lower costs for high traffic
- Better developer experience

### Use Both:
You can use both services simultaneously:
- **Cloudinary** for videos and complex media
- **ImageKit** for images and documents

---

## 📝 Code Examples

### Upload Profile Picture

```python
# Backend endpoint
@api_router.post("/users/profile-picture")
async def upload_profile_picture(
    file: UploadFile = File(...),
    current_user: dict = Depends(get_current_user)
):
    # Upload to ImageKit
    result = await imagekit_service.upload_file(
        file, 
        folder=f"healthradar/profiles/{current_user['id']}"
    )
    
    if result['success']:
        # Update user profile
        await db.users.update_one(
            {"id": current_user['id']},
            {"$set": {"profile_picture": result['url']}}
        )
        
        return {
            "success": True,
            "profile_picture": result['url']
        }
    
    raise HTTPException(status_code=500, detail="Upload failed")
```

### Upload Medical Document

```python
@api_router.post("/appointments/{appointment_id}/documents")
async def upload_appointment_document(
    appointment_id: str,
    file: UploadFile = File(...),
    current_user: dict = Depends(get_current_user)
):
    # Upload to ImageKit
    result = await imagekit_service.upload_file(
        file,
        folder=f"healthradar/appointments/{appointment_id}"
    )
    
    if result['success']:
        # Save document reference
        document = {
            "id": str(uuid.uuid4()),
            "appointment_id": appointment_id,
            "file_id": result['file_id'],
            "url": result['url'],
            "name": result['name'],
            "uploaded_by": current_user['id'],
            "uploaded_at": datetime.now(timezone.utc)
        }
        
        await db.documents.insert_one(document)
        
        return {
            "success": True,
            "document": document
        }
    
    raise HTTPException(status_code=500, detail="Upload failed")
```

### Display Optimized Images in Frontend

```jsx
function ProviderCard({ provider }) {
  // Original URL from database
  const originalUrl = provider.profile_picture;
  
  // Generate optimized URLs for different sizes
  const thumbnailUrl = originalUrl.replace(
    'https://ik.imagekit.io/4hmwnzav8/',
    'https://ik.imagekit.io/4hmwnzav8/tr:w-150,h-150,q-80/'
  );
  
  const fullUrl = originalUrl.replace(
    'https://ik.imagekit.io/4hmwnzav8/',
    'https://ik.imagekit.io/4hmwnzav8/tr:w-800,q-85,f-auto/'
  );
  
  return (
    <div>
      {/* Thumbnail */}
      <img src={thumbnailUrl} alt={provider.name} />
      
      {/* Full size on click */}
      <a href={fullUrl} target="_blank">
        View Full Size
      </a>
    </div>
  );
}
```

---

## 🧪 Testing

### Test Upload

```bash
# Create a test image
echo "test" > test.txt

# Upload to ImageKit
curl -X POST "http://localhost:8000/api/upload/imagekit" \
  -F "file=@test.txt" \
  -F "folder=test"
```

### Test in Python

```python
import requests

# Upload file
with open('image.jpg', 'rb') as f:
    files = {'file': f}
    data = {'folder': 'test'}
    response = requests.post(
        'http://localhost:8000/api/upload/imagekit',
        files=files,
        data=data
    )
    print(response.json())
```

---

## 🔒 Security Best Practices

1. **Never expose private key in frontend**
   - Private key is only in backend `.env`
   - Frontend only receives URLs

2. **Validate file types**
   ```python
   ALLOWED_EXTENSIONS = {'.jpg', '.jpeg', '.png', '.pdf'}
   file_ext = os.path.splitext(file.filename)[1].lower()
   if file_ext not in ALLOWED_EXTENSIONS:
       raise HTTPException(400, "Invalid file type")
   ```

3. **Limit file sizes**
   ```python
   MAX_FILE_SIZE = 5 * 1024 * 1024  # 5MB
   content = await file.read()
   if len(content) > MAX_FILE_SIZE:
       raise HTTPException(400, "File too large")
   ```

4. **Use folder structure**
   - Organize by user: `healthradar/users/{user_id}/`
   - Organize by type: `healthradar/documents/`, `healthradar/profiles/`

---

## 📊 Comparison Table

| Feature | Cloudinary | ImageKit |
|---------|-----------|----------|
| **Image Upload** | ✅ | ✅ |
| **Video Upload** | ✅ | ❌ |
| **Real-time Transforms** | ✅ | ✅ |
| **CDN** | ✅ | ✅ (Better) |
| **Free Tier** | 25GB | 20GB |
| **Pricing** | Higher | Lower |
| **Performance** | Good | Excellent |
| **API Simplicity** | Good | Excellent |

---

## ✅ Integration Checklist

- [x] ImageKit service created
- [x] Credentials added to `.env`
- [x] Package added to `requirements.txt`
- [x] Service initialized in `server.py`
- [x] Upload endpoint added
- [x] Delete endpoint added
- [x] Get details endpoint added
- [x] List files endpoint added
- [x] Documentation created

---

## 🎉 You're Ready!

ImageKit is now fully integrated and ready to use alongside Cloudinary. You can:

1. Upload files to ImageKit
2. Delete files from ImageKit
3. Get file details
4. List files in folders
5. Generate optimized URLs
6. Use URL-based transformations

**Start using it in your application!** 🚀

For more ImageKit features, visit: https://docs.imagekit.io/
