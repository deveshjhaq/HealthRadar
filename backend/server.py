from fastapi import FastAPI, APIRouter, HTTPException, Depends, status, UploadFile, File, Form, Request
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from dotenv import load_dotenv
from starlette.middleware.cors import CORSMiddleware
from motor.motor_asyncio import AsyncIOMotorClient
from bson import ObjectId
import os
import logging
from pathlib import Path
from pydantic import BaseModel, Field, ConfigDict, EmailStr, field_validator
from typing import List, Optional
import uuid
from datetime import datetime, timezone, timedelta
import bcrypt
import jwt
import aiofiles
import random

# Import services (use relative imports for reliable execution)
try:
    from backend.services.payment_service import CashfreePaymentService
    from backend.services.sms_service import Fast2SMSService
    from backend.services.cloudinary_service import CloudinaryService
    from backend.services.imagekit_service import ImageKitService
    from backend.services.appwrite_service import AppwriteService
    from backend.services.appwrite_sync_service import appwrite_sync
except ModuleNotFoundError:
    # Fallback to relative imports if running from backend directory
    from services.payment_service import CashfreePaymentService
    from services.sms_service import Fast2SMSService
    from services.cloudinary_service import CloudinaryService
    from services.imagekit_service import ImageKitService
    from services.appwrite_service import AppwriteService
    from services.appwrite_sync_service import appwrite_sync

ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

# MongoDB connection
mongo_url = os.environ['MONGO_URL']
client = AsyncIOMotorClient(mongo_url)
db = client[os.environ['DB_NAME']]

# JWT Configuration
JWT_SECRET = os.environ.get('JWT_SECRET', 'healthradar_secret_key_2025')
JWT_ALGORITHM = 'HS256'
JWT_EXPIRATION_HOURS = 72

security = HTTPBearer()

# Initialize services
payment_service = CashfreePaymentService()
sms_service = Fast2SMSService()
cloudinary_service = CloudinaryService()
imagekit_service = ImageKitService()
appwrite_service = AppwriteService()

# Create upload directories (use project-relative path for local dev)
UPLOAD_DIR = ROOT_DIR / "uploads"
UPLOAD_DIR.mkdir(exist_ok=True)
(UPLOAD_DIR / "documents").mkdir(exist_ok=True)
(UPLOAD_DIR / "prescriptions").mkdir(exist_ok=True)
(UPLOAD_DIR / "reports").mkdir(exist_ok=True)
(UPLOAD_DIR / "profiles").mkdir(exist_ok=True)

# Create the main app
app = FastAPI(title="HealthRadar API")

# Add CORS middleware FIRST (before routes)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000", "http://localhost:3001", "http://localhost:8000"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

api_router = APIRouter(prefix="/api")

# ============ MODELS ============

class UserRole(str):
    END_USER = "end_user"
    DOCTOR = "doctor"
    DENTIST = "dentist"
    LAB = "lab"
    ULTRASOUND = "ultrasound"
    OTHER_SERVICE = "other_service"
    HOSPITAL = "hospital"
    ADMIN = "admin"
    EMPLOYEE = "employee"  # Requirement 6.6: Limited operational access

class ServiceType(str):
    DOCTOR = "doctor"
    DENTIST = "dentist"
    LAB = "lab"
    ULTRASOUND = "ultrasound"
    OTHER = "other"

class User(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    email: EmailStr
    name: str
    phone: str
    role: str
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    phone_verified: Optional[bool] = None
    email_verified: Optional[bool] = None
    gender: Optional[str] = None
    blood_group: Optional[str] = None
    suspended: Optional[bool] = None

class UserCreate(BaseModel):
    email: EmailStr
    password: str
    name: str
    phone: str
    role: str = "end_user"

class UserLogin(BaseModel):
    email: EmailStr
    password: str

class TokenResponse(BaseModel):
    token: str
    user: User

class Provider(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    service_type: str
    name: str
    specialty: Optional[str] = None
    experience_years: Optional[int] = None
    fees: Optional[float] = None
    location: str
    address: str
    description: Optional[str] = None
    rating: float = 0.0
    parent_hospital_id: Optional[str] = None  # Case 1: If employee of hospital
    is_independent: bool = True  # Case 2: Independent provider
    status: str = "pending"  # pending, approved, rejected
    is_verified: bool = False
    rejection_reason: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class ProviderCreate(BaseModel):
    service_type: str
    name: str
    specialty: Optional[str] = None
    experience_years: Optional[int] = None
    fees: Optional[float] = None
    location: str
    address: str
    description: Optional[str] = None
    parent_hospital_id: Optional[str] = None

class Hospital(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    name: str
    location: str
    address: str
    phone: str
    email: EmailStr
    description: Optional[str] = None
    facilities: List[str] = []
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class HospitalCreate(BaseModel):
    name: str
    location: str
    address: str
    phone: str
    email: EmailStr
    description: Optional[str] = None
    facilities: List[str] = []

class Service(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    provider_id: str
    name: str
    description: Optional[str] = None
    price: float
    duration_minutes: int = 30
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class ServiceCreate(BaseModel):
    provider_id: str
    name: str
    description: Optional[str] = None
    price: float
    duration_minutes: int = 30

class TimeSlot(BaseModel):
    time: str  # HH:MM format
    available: bool = True

class Availability(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    provider_id: str
    day_of_week: int  # 0=Monday, 6=Sunday
    slots: List[TimeSlot] = []
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class AvailabilityCreate(BaseModel):
    provider_id: str
    day_of_week: int
    slots: List[TimeSlot]

class Appointment(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    hospital_id: Optional[str] = None  # For Case 1: Hospital-integrated services
    referring_provider_id: Optional[str] = None  # For Case 3: Linked services
    appointment_date: str  # YYYY-MM-DD
    appointment_time: str  # HH:MM
    consultation_type: str = "in-person"  # in-person, video
    status: str = "pending"  # pending, confirmed, cancelled, completed
    notes: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    
    @field_validator('consultation_type')
    @classmethod
    def validate_consultation_type(cls, v):
        """Validate consultation_type is either 'in-person' or 'video' (Requirement 18.5)"""
        if v not in ["in-person", "video"]:
            raise ValueError("consultation_type must be either 'in-person' or 'video'")
        return v

class AppointmentCreate(BaseModel):
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    referring_provider_id: Optional[str] = None  # For Case 3: Linked services
    appointment_date: str
    appointment_time: str
    consultation_type: Optional[str] = "in-person"  # in-person, video
    notes: Optional[str] = None
    
    @field_validator('consultation_type')
    @classmethod
    def validate_consultation_type(cls, v):
        """Validate consultation_type is either 'in-person' or 'video' (Requirement 18.5)"""
        if v is not None and v not in ["in-person", "video"]:
            raise ValueError("consultation_type must be either 'in-person' or 'video'")
        return v

# Branch Model (Case 3)
class Branch(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    provider_id: str
    name: str
    location: str
    address: str
    phone: str
    email: Optional[EmailStr] = None
    is_main: bool = False
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class BranchCreate(BaseModel):
    provider_id: str
    name: str
    location: str
    address: str
    phone: str
    email: Optional[EmailStr] = None
    is_main: bool = False

# LinkedService Model (Case 3: Linked and Restricted Services)
class LinkedService(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    primary_provider_id: str
    linked_provider_id: str
    service_type: str
    is_exclusive: bool = False  # If true, linked service is restricted from general search
    restrictions: dict = Field(default_factory=lambda: {
        "only_through_referral": False,
        "visible_in_search": True
    })
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class LinkedServiceCreate(BaseModel):
    primary_provider_id: str
    linked_provider_id: str
    service_type: str
    is_exclusive: bool = False
    restrictions: dict = Field(default_factory=lambda: {
        "only_through_referral": False,
        "visible_in_search": True
    })

# Review Model
class Review(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    provider_id: str
    appointment_id: Optional[str] = None
    rating: int  # 1-5
    comment: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class ReviewCreate(BaseModel):
    provider_id: str
    appointment_id: Optional[str] = None
    rating: int
    comment: Optional[str] = None

# Notification Model
class Notification(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    title: str
    message: str
    type: str = "info"  # info, success, warning, error
    is_read: bool = False
    link: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class NotificationCreate(BaseModel):
    user_id: str
    title: str
    message: str
    type: str = "info"
    link: Optional[str] = None

# Medical Records Model
class MedicalRecord(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    patient_id: str
    document_ids: List[str] = []
    diagnosis: Optional[str] = None
    prescription: Optional[str] = None
    notes: Optional[str] = None
    provider_id: str
    appointment_id: Optional[str] = None
    is_shared: bool = False
    shared_with: List[str] = []
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class MedicalRecordCreate(BaseModel):
    patient_id: str
    document_ids: List[str] = []
    diagnosis: Optional[str] = None
    prescription: Optional[str] = None
    notes: Optional[str] = None
    appointment_id: Optional[str] = None

# Audit Log Model
class AuditLog(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    action: str
    resource_type: str
    resource_id: str
    details: dict = {}
    ip_address: Optional[str] = None
    device_info: Optional[str] = None
    timestamp: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

# Payment Model
class Payment(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    order_id: str
    appointment_id: str
    user_id: str
    amount: float
    status: str = "pending"  # pending, completed, failed
    payment_session_id: Optional[str] = None
    transaction_id: Optional[str] = None
    payment_method: Optional[str] = None
    paid_at: Optional[datetime] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

# Refund Model
class Refund(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    payment_id: str
    appointment_id: str
    amount: float
    reason: str
    status: str = "pending"  # pending, approved, rejected, completed
    requested_by: str
    approved_by: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    processed_at: Optional[datetime] = None

class RefundRequest(BaseModel):
    payment_id: str
    appointment_id: str
    amount: float
    reason: str

# Payout Account Model
class PayoutAccount(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    provider_id: str
    account_type: str  # upi, bank, wallet
    upi_id: Optional[str] = None
    account_number: Optional[str] = None
    ifsc_code: Optional[str] = None
    account_holder_name: str
    is_verified: bool = False
    is_primary: bool = False
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class PayoutAccountCreate(BaseModel):
    account_type: str
    upi_id: Optional[str] = None
    account_number: Optional[str] = None
    ifsc_code: Optional[str] = None
    account_holder_name: str
    is_primary: bool = False

# Offer/Coupon Model
class Offer(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    title: str
    description: str
    discount_type: str  # percentage, flat
    discount_value: float
    code: Optional[str] = None
    provider_id: Optional[str] = None  # null for platform-wide
    min_amount: float = 0
    max_discount: Optional[float] = None
    valid_from: str
    valid_until: str
    is_active: bool = True
    usage_limit: Optional[int] = None
    used_count: int = 0
    created_by: str
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class OfferCreate(BaseModel):
    title: str
    description: str
    discount_type: str
    discount_value: float
    code: Optional[str] = None
    provider_id: Optional[str] = None
    min_amount: float = 0
    max_discount: Optional[float] = None
    valid_from: str
    valid_until: str
    usage_limit: Optional[int] = None

# Banner Model
class Banner(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    title: str
    image_url: str
    link_url: Optional[str] = None
    provider_id: Optional[str] = None
    display_order: int = 0
    is_active: bool = True
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class BannerCreate(BaseModel):
    title: str
    image_url: str
    link_url: Optional[str] = None
    provider_id: Optional[str] = None
    display_order: int = 0

# KYC Document Model
class Document(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    provider_id: str
    user_id: str
    doc_type: str  # medical_degree, medical_license, govt_id, professional_photo, clinic_affiliation, etc.
    file_url: str
    status: str = "pending"  # pending, verified, rejected
    remarks: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    verified_at: Optional[datetime] = None

class DocumentUpload(BaseModel):
    provider_id: str
    doc_type: str
    file_url: str

# Chat Message Model
class ChatMessage(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    appointment_id: str = Field(..., description="Each message must have exactly one appointment_id", min_length=1)
    sender_id: str = Field(..., min_length=1)
    sender_role: str = Field(..., pattern="^(patient|provider)$")  # patient, provider
    message: str = Field(..., min_length=1, max_length=5000)
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    
    @field_validator('appointment_id', 'sender_id')
    @classmethod
    def validate_uuid_format(cls, v):
        """Validate that appointment_id and sender_id are valid UUIDs"""
        if not v:
            raise ValueError("Field cannot be empty")
        try:
            uuid.UUID(v)
        except (ValueError, TypeError):
            raise ValueError("Must be a valid UUID format")
        return v
    
    @field_validator('message')
    @classmethod
    def validate_message_content(cls, v):
        """Validate message content is not empty or just whitespace"""
        if not v or not v.strip():
            raise ValueError("Message content cannot be empty or just whitespace")
        return v.strip()

class MessageCreate(BaseModel):
    message: str = Field(..., min_length=1, max_length=5000)
    
    @field_validator('message')
    @classmethod
    def validate_message_content(cls, v):
        """Validate message content is not empty or just whitespace"""
        if not v or not v.strip():
            raise ValueError("Message content cannot be empty or just whitespace")
        return v.strip()

# Health Article Model
class Article(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    title: str
    summary: str  # Short description
    content: str  # Full article content
    author_id: str  # Provider/doctor user ID
    author_name: str
    author_type: str  # doctor, dentist, lab, etc.
    author_specialty: Optional[str] = None
    category: str  # Nutrition, Fitness, Mental Health, Disease Prevention, etc.
    image_url: Optional[str] = None
    tags: List[str] = []
    status: str = "pending"  # pending, approved, rejected
    rejection_reason: Optional[str] = None
    views_count: int = 0
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    published_at: Optional[datetime] = None

class ArticleCreate(BaseModel):
    title: str
    summary: str
    content: str
    category: str
    image_url: Optional[str] = None
    tags: List[str] = []

class SearchQuery(BaseModel):
    service_type: Optional[str] = None
    location: Optional[str] = None
    specialty: Optional[str] = None
    name: Optional[str] = None

# OTP Model
class OTP(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    phone: str
    code: str
    purpose: str = "verification"  # verification, password_reset, etc.
    is_verified: bool = False
    expires_at: datetime
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class OTPRequest(BaseModel):
    phone: str
    purpose: str = "verification"

class OTPVerify(BaseModel):
    phone: str
    code: str
    purpose: str = "verification"

# User Profile Update Model
class ProfileUpdate(BaseModel):
    name: Optional[str] = None
    email: Optional[EmailStr] = None
    phone: Optional[str] = None
    gender: Optional[str] = None  # male, female, other, prefer_not_to_say
    blood_group: Optional[str] = None
    dob: Optional[str] = None  # YYYY-MM-DD
    address: Optional[str] = None
    emergency_contact: Optional[str] = None
    aadhar_no: Optional[str] = None
    other_info: Optional[str] = None

# Coming Soon Service Model (Requirements 35.1, 35.4)
class ComingSoonService(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    name: str
    description: str
    icon: Optional[str] = None
    expected_launch_date: Optional[str] = None  # ISO date string
    category: str
    is_active: bool = False  # When activated, service moves to active
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    updated_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class ComingSoonServiceCreate(BaseModel):
    name: str
    description: str
    icon: Optional[str] = None
    expected_launch_date: Optional[str] = None
    category: str

class ComingSoonServiceUpdate(BaseModel):
    name: Optional[str] = None
    description: Optional[str] = None
    icon: Optional[str] = None
    expected_launch_date: Optional[str] = None
    category: Optional[str] = None

# Service Interest Model (Requirements 21.3, 35.5)
class ServiceInterest(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    service_id: str  # ComingSoonService ID
    notified: bool = False
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class ServiceInterestCreate(BaseModel):
    service_id: str

# FAQ Model
class FAQ(BaseModel):
    model_config = ConfigDict(extra="ignore")
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    question: str
    answer: str
    category: str = "general"  # general, appointment, payment, services, etc.
    order: int = 0  # For sorting
    is_active: bool = True
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    updated_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class FAQCreate(BaseModel):
    question: str
    answer: str
    category: str = "general"
    order: int = 0

class FAQUpdate(BaseModel):
    question: Optional[str] = None
    answer: Optional[str] = None
    category: Optional[str] = None
    order: Optional[int] = None
    is_active: Optional[bool] = None

# ============ ADMIN MANAGEMENT MODELS (NEW) ============

class AdminUserCreate(BaseModel):
    email: EmailStr
    password: str
    name: str
    phone: str
    role: str = "end_user"  # Can be any valid role
    phone_verified: Optional[bool] = False
    email_verified: Optional[bool] = False

class AdminUserUpdate(BaseModel):
    email: Optional[EmailStr] = None
    name: Optional[str] = None
    phone: Optional[str] = None
    role: Optional[str] = None
    gender: Optional[str] = None
    blood_group: Optional[str] = None
    dob: Optional[str] = None
    address: Optional[str] = None
    emergency_contact: Optional[str] = None
    aadhar_no: Optional[str] = None
    other_info: Optional[str] = None
    suspended: Optional[bool] = None
    phone_verified: Optional[bool] = None
    email_verified: Optional[bool] = None

class AdminPasswordReset(BaseModel):
    new_password: str

class AdminSuspendUpdate(BaseModel):
    suspended: bool

class ProviderUpdate(BaseModel):
    service_type: Optional[str] = None
    name: Optional[str] = None
    specialty: Optional[str] = None
    experience_years: Optional[int] = None
    fees: Optional[float] = None
    location: Optional[str] = None
    address: Optional[str] = None
    description: Optional[str] = None
    parent_hospital_id: Optional[str] = None
    status: Optional[str] = None  # pending, approved, rejected
    is_verified: Optional[bool] = None
    rejection_reason: Optional[str] = None

class AdminProviderCreate(BaseModel):
    # Provider fields
    service_type: str
    name: str
    specialty: Optional[str] = None
    experience_years: Optional[int] = None
    fees: Optional[float] = None
    location: str
    address: str
    description: Optional[str] = None
    parent_hospital_id: Optional[str] = None
    # User association or creation
    user_id: Optional[str] = None
    user_email: Optional[EmailStr] = None
    user_password: Optional[str] = None
    user_phone: Optional[str] = None
    user_role: Optional[str] = None  # doctor, dentist, lab, ultrasound, other_service

class HospitalUpdate(BaseModel):
    name: Optional[str] = None
    location: Optional[str] = None
    address: Optional[str] = None
    phone: Optional[str] = None
    email: Optional[EmailStr] = None
    description: Optional[str] = None
    facilities: Optional[List[str]] = None

# ============ HELPER FUNCTIONS ============

def hash_password(password: str) -> str:
    return bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt()).decode('utf-8')

def verify_password(password: str, hashed: str) -> bool:
    return bcrypt.checkpw(password.encode('utf-8'), hashed.encode('utf-8'))

def create_token(user_id: str, email: str, role: str) -> str:
    payload = {
        'user_id': user_id,
        'email': email,
        'role': role,
        'exp': datetime.now(timezone.utc) + timedelta(hours=JWT_EXPIRATION_HOURS)
    }
    return jwt.encode(payload, JWT_SECRET, algorithm=JWT_ALGORITHM)

def decode_token(token: str) -> dict:
    try:
        return jwt.decode(token, JWT_SECRET, algorithms=[JWT_ALGORITHM])
    except jwt.ExpiredSignatureError:
        raise HTTPException(status_code=401, detail="Token expired")
    except jwt.InvalidTokenError:
        raise HTTPException(status_code=401, detail="Invalid token")

async def get_current_user(credentials: HTTPAuthorizationCredentials = Depends(security)):
    token = credentials.credentials
    payload = decode_token(token)
    user = await db.users.find_one({"id": payload['user_id']}, {"_id": 0})
    if not user:
        raise HTTPException(status_code=401, detail="User not found")
    return user

async def log_audit(user_id: str, action: str, resource_type: str, resource_id: str, details: dict = {}, request = None):
    """Log all actions to audit trail"""
    ip_address = None
    device_info = None
    
    if request:
        ip_address = request.client.host if hasattr(request, 'client') else None
        device_info = request.headers.get('user-agent', None) if hasattr(request, 'headers') else None
    
    audit_log = {
        "id": str(uuid.uuid4()),
        "user_id": user_id,
        "action": action,
        "resource_type": resource_type,
        "resource_id": resource_id,
        "details": details,
        "ip_address": ip_address,
        "device_info": device_info,
        "timestamp": datetime.now(timezone.utc).isoformat()
    }
    
    await db.audit_logs.insert_one(audit_log)

def can_access_financial_data(user: dict) -> bool:
    """Check if user role can access financial data (Requirement 6.6)"""
    # Employees cannot access financial data
    restricted_roles = ['employee']
    return user.get('role') not in restricted_roles

def can_access_settings(user: dict) -> bool:
    """Check if user role can access settings (Requirement 6.6)"""
    # Employees cannot access high-level settings
    restricted_roles = ['employee']
    return user.get('role') not in restricted_roles

def can_perform_basic_operations(user: dict) -> bool:
    """Check if user can perform basic operations (Requirement 6.6)"""
    # Employees can perform basic operations like check-in
    return True  # All authenticated users can perform basic operations

def generate_otp() -> str:
    """Generate random 6-digit numeric OTP code (Requirement 15.1)"""
    return str(random.randint(100000, 999999))

# ============ PERMISSION CHECKING DECORATORS ============

def require_roles(allowed_roles: List[str]):
    """
    Dependency function to require specific roles for endpoint access (Requirements 6.1-6.7)
    
    Usage:
        @api_router.get("/some-endpoint")
        async def some_endpoint(current_user: dict = Depends(require_roles(['admin', 'doctor']))):
            ...
    """
    async def role_checker(current_user: dict = Depends(get_current_user)) -> dict:
        if current_user.get('role') not in allowed_roles:
            raise HTTPException(
                status_code=403,
                detail=f"Access denied. Required roles: {', '.join(allowed_roles)}"
            )
        return current_user
    return role_checker

def require_permission(permission_check_func):
    """
    Dependency function to require specific permission for endpoint access (Requirements 6.1-6.7)
    
    Usage:
        @api_router.get("/financial-data")
        async def get_financial_data(current_user: dict = Depends(require_permission(can_access_financial_data))):
            ...
    """
    async def permission_checker(current_user: dict = Depends(get_current_user)) -> dict:
        if not permission_check_func(current_user):
            raise HTTPException(
                status_code=403,
                detail="You do not have permission to access this resource"
            )
        return current_user
    return permission_checker

def require_resource_ownership(resource_type: str, resource_id_param: str = "resource_id"):
    """
    Dependency function to require resource ownership for endpoint access (Requirements 6.1-6.7)
    
    Usage:
        @api_router.get("/appointments/{appointment_id}")
        async def get_appointment(
            appointment_id: str,
            current_user: dict = Depends(require_resource_ownership("appointment", "appointment_id"))
        ):
            ...
    """
    async def ownership_checker(
        current_user: dict = Depends(get_current_user),
        **path_params
    ) -> dict:
        resource_id = path_params.get(resource_id_param)
        if not resource_id:
            raise HTTPException(status_code=400, detail=f"Missing {resource_id_param}")
        
        has_access = await check_resource_ownership(current_user, resource_type, resource_id)
        if not has_access:
            raise HTTPException(
                status_code=403,
                detail=f"You do not have access to this {resource_type}"
            )
        return current_user
    return ownership_checker

async def check_resource_ownership(user: dict, resource_type: str, resource_id: str) -> bool:
    """
    Check if user owns or has access to a specific resource (Requirements 6.1-6.7)
    
    Args:
        user: Current user dict
        resource_type: Type of resource (appointment, provider, hospital, etc.)
        resource_id: ID of the resource
    
    Returns:
        bool: True if user has access, False otherwise
    """
    if user.get('role') == 'admin':
        # Admins have access to all resources
        return True
    
    if resource_type == 'appointment':
        appointment = await db.appointments.find_one({"id": resource_id})
        if not appointment:
            return False
        # User owns appointment or is the provider
        return (appointment.get('user_id') == user['id'] or 
                appointment.get('provider_id') in [p['id'] for p in await db.providers.find({"user_id": user['id']}).to_list(10)])
    
    elif resource_type == 'provider':
        provider = await db.providers.find_one({"id": resource_id})
        if not provider:
            return False
        # User owns the provider profile
        return provider.get('user_id') == user['id']
    
    elif resource_type == 'hospital':
        hospital = await db.hospitals.find_one({"id": resource_id})
        if not hospital:
            return False
        # User owns the hospital profile
        return hospital.get('user_id') == user['id']
    
    elif resource_type == 'medical_record':
        record = await db.medical_records.find_one({"id": resource_id})
        if not record:
            return False
        # User is the patient or has shared access
        return (record.get('patient_id') == user['id'] or 
                user['id'] in record.get('shared_with', []))
    
    elif resource_type == 'review':
        review = await db.reviews.find_one({"id": resource_id})
        if not review:
            return False
        # User wrote the review
        return review.get('user_id') == user['id']
    
    # Default: no access
    return False

async def validate_role_access(user: dict, required_roles: List[str]) -> bool:
    """
    Validate if user's role is in the list of required roles (Requirements 6.1-6.7)
    
    Args:
        user: Current user dict
        required_roles: List of allowed roles
    
    Returns:
        bool: True if user has required role, False otherwise
    """
    return user.get('role') in required_roles

async def handle_payment_success(order_id: str, transaction_details: dict = None) -> bool:
    """
    Handle successful payment processing
    Requirement 11.2: Update appointment status to "confirmed" on successful payment
    
    Args:
        order_id: Payment order ID
        transaction_details: Optional dict with transaction_id, payment_method, etc.
    
    Returns:
        bool: True if successful, False otherwise
    """
    try:
        # Prepare payment update with transaction details
        payment_update = {
            "status": "completed",
            "paid_at": datetime.now(timezone.utc).isoformat()
        }
        
        if transaction_details:
            if 'transaction_id' in transaction_details:
                payment_update['transaction_id'] = transaction_details['transaction_id']
            if 'payment_method' in transaction_details:
                payment_update['payment_method'] = transaction_details['payment_method']
        
        # Update payment status with transaction details
        await db.payments.update_one(
            {"order_id": order_id},
            {"$set": payment_update}
        )
        
        # Get payment and appointment
        payment = await db.payments.find_one({"order_id": order_id})
        if not payment:
            return False
        
        # Requirement 11.2: Update appointment status to "confirmed" on successful payment
        await db.appointments.update_one(
            {"id": payment['appointment_id']},
            {"$set": {"status": "confirmed", "payment_status": "paid"}}
        )
        
        return True
    except Exception as e:
        logger = logging.getLogger(__name__)
        logger.error(f"Error handling payment success: {e}")
        return False

# ============ AUTH ROUTES ============

@api_router.post("/auth/register", response_model=TokenResponse)
async def register(user_data: UserCreate, request: Request):
    # Check if user exists
    existing = await db.users.find_one({"email": user_data.email})
    if existing:
        raise HTTPException(status_code=400, detail="Email already registered")
    
    # MANDATORY: Check if phone number is verified
    verified_otp = await db.otps.find_one({
        "phone": user_data.phone,
        "is_verified": True,
        "purpose": "verification"
    })
    
    if not verified_otp:
        raise HTTPException(
            status_code=400, 
            detail="Phone number not verified. Please verify your phone number with OTP first."
        )
    
    # Hash password
    hashed_pw = hash_password(user_data.password)
    
    # Create user
    user_dict = user_data.model_dump()
    user_obj = User(**{k: v for k, v in user_dict.items() if k != 'password'})
    
    doc = user_obj.model_dump()
    doc['password'] = hashed_pw
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.users.insert_one(doc)
    
    # Create audit log for user registration
    await log_audit(
        user_id=user_obj.id,
        action="user_registered",
        details=f"New {user_obj.role} account created: {user_obj.email}",
        resource_type="user",
        resource_id=user_obj.id,
        request=request
    )
    
    # Sync to Appwrite for real-time features
    await appwrite_sync.sync_user_to_appwrite({
        **doc,
        'phone_verified': True  # OTP verified
    })
    
    # Generate token
    token = create_token(user_obj.id, user_obj.email, user_obj.role)
    
    return TokenResponse(token=token, user=user_obj)

@api_router.post("/auth/login", response_model=TokenResponse)
async def login(credentials: UserLogin, request: Request):
    user = await db.users.find_one({"email": credentials.email}, {"_id": 0})
    if not user or not verify_password(credentials.password, user['password']):
        raise HTTPException(status_code=401, detail="Invalid credentials")
    
    token = create_token(user['id'], user['email'], user['role'])
    
    # Create audit log for successful login
    await log_audit(
        user_id=user['id'],
        action="user_login",
        details=f"User logged in: {user['email']} ({user['role']})",
        resource_type="user",
        resource_id=user['id'],
        request=request
    )
    
    # Convert timestamp
    if isinstance(user['created_at'], str):
        user['created_at'] = datetime.fromisoformat(user['created_at'])
    
    user_obj = User(**{k: v for k, v in user.items() if k != 'password'})
    
    return TokenResponse(token=token, user=user_obj)

@api_router.get("/auth/me", response_model=User)
async def get_me(current_user: dict = Depends(get_current_user)):
    if isinstance(current_user['created_at'], str):
        current_user['created_at'] = datetime.fromisoformat(current_user['created_at'])
    return User(**current_user)

# ============ PROFILE ROUTES ============

@api_router.get("/profile")
async def get_profile(current_user: dict = Depends(get_current_user)):
    """Return the current user's profile with extended fields."""
    user = await db.users.find_one({"id": current_user['id']}, {"_id": 0, "password": 0})
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    return user

@api_router.patch("/profile")
async def update_profile(update: ProfileUpdate, current_user: dict = Depends(get_current_user)):
    """Update editable profile fields for the current user."""
    data = {k: v for k, v in update.model_dump().items() if v is not None}
    if not data:
        return {"message": "No changes"}

    # Basic validations
    if data.get('aadhar_no') and not str(data['aadhar_no']).isdigit():
        raise HTTPException(status_code=400, detail="Aadhar number must be numeric")
    if data.get('blood_group') and data['blood_group'] not in ['A+','A-','B+','B-','AB+','AB-','O+','O-']:
        raise HTTPException(status_code=400, detail="Invalid blood group")
    if data.get('gender') and data['gender'] not in ['male','female','other','prefer_not_to_say']:
        raise HTTPException(status_code=400, detail="Invalid gender value")

    data['updated_at'] = datetime.now(timezone.utc).isoformat()

    await db.users.update_one({"id": current_user['id']}, {"$set": data})

    updated = await db.users.find_one({"id": current_user['id']}, {"_id": 0, "password": 0})

    # Audit log
    await db.audit_logs.insert_one({
        "id": str(uuid.uuid4()),
        "user_id": current_user['id'],
        "action": "profile_updated",
        "resource_type": "user",
        "resource_id": current_user['id'],
        "details": {k: True for k in data.keys() if k != 'updated_at'},
        "timestamp": datetime.now(timezone.utc).isoformat()
    })

    return updated

@api_router.post("/auth/change-password")
async def change_password(
    password_data: dict,
    current_user: dict = Depends(get_current_user)
):
    """Change user password"""
    current_password = password_data.get("current_password")
    new_password = password_data.get("new_password")
    
    if not current_password or not new_password:
        raise HTTPException(status_code=400, detail="Current and new password required")
    
    if len(new_password) < 6:
        raise HTTPException(status_code=400, detail="New password must be at least 6 characters")
    
    # Get user with password
    user = await db.users.find_one({"id": current_user['id']})
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    
    # Verify current password
    if not verify_password(current_password, user['password']):
        raise HTTPException(status_code=401, detail="Current password is incorrect")
    
    # Hash new password
    hashed_new_password = hash_password(new_password)
    
    # Update password
    await db.users.update_one(
        {"id": current_user['id']},
        {"$set": {"password": hashed_new_password}}
    )
    
    # Log password change
    await db.audit_logs.insert_one({
        "action": "password_changed",
        "user_id": current_user['id'],
        "user_email": current_user['email'],
        "timestamp": datetime.now().isoformat(),
        "ip_address": None  # Can be added from request if needed
    })
    
    return {"message": "Password changed successfully"}

# ============ PROVIDER ROUTES ============

@api_router.post("/providers", response_model=Provider)
async def create_provider(provider_data: ProviderCreate, current_user: dict = Depends(get_current_user)):
    # Create provider data dict
    provider_dict = provider_data.model_dump()
    
    # Set is_independent based on parent_hospital_id (Requirement 3.1)
    # If parent_hospital_id is None, provider is independent
    provider_dict['is_independent'] = provider_dict.get('parent_hospital_id') is None
    
    # Validate hospital exists if parent_hospital_id is provided (Requirement 2.2)
    if provider_dict.get('parent_hospital_id'):
        hospital = await db.hospitals.find_one({"id": provider_dict['parent_hospital_id']}, {"_id": 0})
        if not hospital:
            raise HTTPException(status_code=404, detail="Hospital not found")
    
    provider_obj = Provider(user_id=current_user['id'], **provider_dict)
    
    doc = provider_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.providers.insert_one(doc)
    
    return provider_obj

@api_router.get("/providers", response_model=List[Provider])
async def get_providers(current_user: dict = Depends(get_current_user)):
    # Only show approved providers to non-admin users
    filter_query = {}
    if current_user.get('role') != 'admin':
        filter_query['status'] = 'approved'
    
    providers = await db.providers.find(filter_query, {"_id": 0}).to_list(1000)
    
    for p in providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return providers

@api_router.get("/providers/{provider_id}", response_model=Provider)
async def get_provider(provider_id: str):
    provider = await db.providers.find_one({"id": provider_id}, {"_id": 0})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    if isinstance(provider['created_at'], str):
        provider['created_at'] = datetime.fromisoformat(provider['created_at'])
    
    return Provider(**provider)

@api_router.post("/providers/search", response_model=List[Provider])
async def search_providers(query: SearchQuery):
    # Only show approved providers in search
    filter_dict = {"status": "approved"}
    
    if query.service_type:
        filter_dict['service_type'] = query.service_type
    if query.location:
        filter_dict['location'] = {'$regex': query.location, '$options': 'i'}
    if query.specialty:
        filter_dict['specialty'] = {'$regex': query.specialty, '$options': 'i'}
    if query.name:
        filter_dict['name'] = {'$regex': query.name, '$options': 'i'}
    
    providers = await db.providers.find(filter_dict, {"_id": 0}).to_list(1000)
    
    # Requirement 4.3: Exclude exclusive linked services from general search
    # Get all exclusive linked service provider IDs
    exclusive_linked_services = await db.linked_services.find(
        {"is_exclusive": True},
        {"_id": 0, "linked_provider_id": 1}
    ).to_list(1000)
    
    exclusive_provider_ids = {ls['linked_provider_id'] for ls in exclusive_linked_services}
    
    # Filter out exclusive linked providers
    filtered_providers = [p for p in providers if p['id'] not in exclusive_provider_ids]
    
    for p in filtered_providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return filtered_providers

# ============ ADMIN PROVIDER MANAGEMENT ROUTES (NEW) ============

@api_router.post("/admin/providers", response_model=Provider)
async def admin_create_provider(data: AdminProviderCreate, current_user: dict = Depends(get_current_user)):
    """Admin creates a provider either for an existing user (user_id) or by creating a new user inline."""
    if current_user.get('role') != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    # Resolve user
    user_id = data.user_id
    created_new_user = False
    if not user_id:
        # Need fields to create new user
        required = [data.user_email, data.user_password, data.user_phone]
        if not all(required):
            raise HTTPException(status_code=400, detail="Missing user creation fields (email, password, phone)")
        # Validate role
        provider_roles = [UserRole.DOCTOR, UserRole.DENTIST, UserRole.LAB, UserRole.ULTRASOUND, UserRole.OTHER_SERVICE]
        if not data.user_role or data.user_role not in provider_roles:
            raise HTTPException(status_code=400, detail="user_role must be a valid provider role")
        # Unique checks
        if await db.users.find_one({"email": data.user_email}):
            raise HTTPException(status_code=400, detail="Email already exists")
        if await db.users.find_one({"phone": data.user_phone}):
            raise HTTPException(status_code=400, detail="Phone already exists")
        # Create user
        hashed_pw = hash_password(data.user_password)
        user_id = str(uuid.uuid4())
        user_doc = {
            "id": user_id,
            "email": data.user_email,
            "name": data.name,
            "phone": data.user_phone,
            "password": hashed_pw,
            "role": data.user_role,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "phone_verified": False
        }
        await db.users.insert_one(user_doc)
        created_new_user = True
        await log_audit(
            user_id=current_user['id'],
            action="admin_create_provider_user",
            resource_type="user",
            resource_id=user_id,
            details={"email": data.user_email, "role": data.user_role}
        )
    else:
        existing_user = await db.users.find_one({"id": user_id})
        if not existing_user:
            raise HTTPException(status_code=404, detail="Associated user not found")

    # Optional hospital validation
    if data.parent_hospital_id:
        hospital = await db.hospitals.find_one({"id": data.parent_hospital_id})
        if not hospital:
            raise HTTPException(status_code=404, detail="Hospital not found")

    allowed_service_types = [ServiceType.DOCTOR, ServiceType.DENTIST, ServiceType.LAB, ServiceType.ULTRASOUND, ServiceType.OTHER]
    if data.service_type not in allowed_service_types:
        raise HTTPException(status_code=400, detail="Invalid service_type")

    provider_payload = {
        "user_id": user_id,
        "service_type": data.service_type,
        "name": data.name,
        "specialty": data.specialty,
        "experience_years": data.experience_years,
        "fees": data.fees,
        "location": data.location,
        "address": data.address,
        "description": data.description,
        "parent_hospital_id": data.parent_hospital_id,
        "is_independent": data.parent_hospital_id is None,
        "status": "pending",  # initial status
        "is_verified": False,
        "rating": 0.0,
        "rejection_reason": None,
        "id": str(uuid.uuid4()),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(provider_payload)

    await log_audit(
        user_id=current_user['id'],
        action="admin_create_provider",
        resource_type="provider",
        resource_id=provider_payload['id'],
        details={"service_type": data.service_type, "user_created": created_new_user}
    )

    # Return Provider model
    provider_obj = Provider(**{k: v for k, v in provider_payload.items() if k != '_id'})
    if isinstance(provider_obj.created_at, str):
        provider_obj.created_at = datetime.fromisoformat(provider_obj.created_at)
    return provider_obj

@api_router.patch("/admin/providers/{provider_id}", response_model=Provider)
async def admin_update_provider(provider_id: str, update: ProviderUpdate, current_user: dict = Depends(get_current_user)):
    """Admin updates provider details and approval state."""
    if current_user.get('role') != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")

    data = {k: v for k, v in update.model_dump().items() if v is not None}
    if not data:
        return {"message": "No changes"}

    # Validate service_type if provided
    if data.get('service_type'):
        allowed_service_types = [ServiceType.DOCTOR, ServiceType.DENTIST, ServiceType.LAB, ServiceType.ULTRASOUND, ServiceType.OTHER]
        if data['service_type'] not in allowed_service_types:
            raise HTTPException(status_code=400, detail="Invalid service_type")

    # Validate status
    if data.get('status') and data['status'] not in ['pending','approved','rejected']:
        raise HTTPException(status_code=400, detail="Invalid status value")
    if data.get('status') == 'rejected':
        if not data.get('rejection_reason') or len(data.get('rejection_reason','').strip()) < 10:
            raise HTTPException(status_code=400, detail="rejection_reason required (>=10 chars) when rejecting")
    if data.get('status') == 'approved':
        data['rejection_reason'] = None

    # Validate hospital if changed
    if 'parent_hospital_id' in data:
        if data['parent_hospital_id']:
            hospital = await db.hospitals.find_one({"id": data['parent_hospital_id']})
            if not hospital:
                raise HTTPException(status_code=404, detail="Hospital not found")
            data['is_independent'] = False
        else:
            data['parent_hospital_id'] = None
            data['is_independent'] = True

    data['updated_at'] = datetime.now(timezone.utc).isoformat()

    await db.providers.update_one({"id": provider_id}, {"$set": data})
    updated = await db.providers.find_one({"id": provider_id}, {"_id": 0})

    await log_audit(
        user_id=current_user['id'],
        action="admin_update_provider",
        resource_type="provider",
        resource_id=provider_id,
        details={k: True for k in data.keys() if k != 'updated_at'}
    )

    if isinstance(updated.get('created_at'), str):
        try:
            updated['created_at'] = datetime.fromisoformat(updated['created_at'])
        except Exception:
            pass
    return Provider(**updated)

# ============ HOSPITAL ROUTES ============

@api_router.post("/hospitals", response_model=Hospital)
async def create_hospital(hospital_data: HospitalCreate, current_user: dict = Depends(get_current_user)):
    if current_user['role'] not in ['hospital', 'admin']:
        raise HTTPException(status_code=403, detail="Not authorized")
    
    hospital_obj = Hospital(user_id=current_user['id'], **hospital_data.model_dump())
    
    doc = hospital_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.hospitals.insert_one(doc)
    
    return hospital_obj

@api_router.get("/hospitals", response_model=List[Hospital])
async def get_hospitals():
    hospitals = await db.hospitals.find({}, {"_id": 0}).to_list(1000)
    
    for h in hospitals:
        if isinstance(h['created_at'], str):
            h['created_at'] = datetime.fromisoformat(h['created_at'])
    
    return hospitals

@api_router.get("/hospitals/{hospital_id}", response_model=Hospital)
async def get_hospital(hospital_id: str):
    hospital = await db.hospitals.find_one({"id": hospital_id}, {"_id": 0})
    if not hospital:
        raise HTTPException(status_code=404, detail="Hospital not found")
    
    if isinstance(hospital['created_at'], str):
        hospital['created_at'] = datetime.fromisoformat(hospital['created_at'])
    
    return Hospital(**hospital)

@api_router.get("/hospitals/{hospital_id}/providers", response_model=List[Provider])
async def get_hospital_providers(hospital_id: str):
    providers = await db.providers.find({"parent_hospital_id": hospital_id}, {"_id": 0}).to_list(1000)
    
    for p in providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return providers

@api_router.patch("/admin/hospitals/{hospital_id}")
async def admin_update_hospital(hospital_id: str, update: HospitalUpdate, current_user: dict = Depends(get_current_user)):
    """Admin updates hospital details including facilities."""
    if current_user.get('role') != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    hospital = await db.hospitals.find_one({"id": hospital_id})
    if not hospital:
        raise HTTPException(status_code=404, detail="Hospital not found")

    data = {k: v for k, v in update.model_dump().items() if v is not None}
    if not data:
        return {"message": "No changes"}

    data['updated_at'] = datetime.now(timezone.utc).isoformat()
    await db.hospitals.update_one({"id": hospital_id}, {"$set": data})
    updated = await db.hospitals.find_one({"id": hospital_id}, {"_id": 0})

    await log_audit(
        user_id=current_user['id'],
        action="admin_update_hospital",
        resource_type="hospital",
        resource_id=hospital_id,
        details={k: True for k in data.keys() if k != 'updated_at'}
    )

    if isinstance(updated.get('created_at'), str):
        try:
            updated['created_at'] = datetime.fromisoformat(updated['created_at'])
        except Exception:
            pass
    return updated

# ============ SERVICE ROUTES ============

@api_router.post("/services", response_model=Service)
async def create_service(service_data: ServiceCreate, current_user: dict = Depends(get_current_user)):
    # Requirement 9.5: Validate provider exists when creating service
    provider = await db.providers.find_one({"id": service_data.provider_id}, {"_id": 0})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    service_obj = Service(**service_data.model_dump())
    
    doc = service_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.services.insert_one(doc)
    
    return service_obj

@api_router.get("/services/provider/{provider_id}", response_model=List[Service])
async def get_provider_services(provider_id: str):
    services = await db.services.find({"provider_id": provider_id}, {"_id": 0}).to_list(1000)
    
    for s in services:
        if isinstance(s['created_at'], str):
            s['created_at'] = datetime.fromisoformat(s['created_at'])
    
    return services

# ============ AVAILABILITY ROUTES ============

@api_router.post("/availability", response_model=Availability)
async def create_availability(avail_data: AvailabilityCreate, current_user: dict = Depends(get_current_user)):
    avail_obj = Availability(**avail_data.model_dump())
    
    doc = avail_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.availability.insert_one(doc)
    
    return avail_obj

@api_router.get("/availability/provider/{provider_id}", response_model=List[Availability])
async def get_provider_availability(provider_id: str):
    availability = await db.availability.find({"provider_id": provider_id}, {"_id": 0}).to_list(1000)
    
    for a in availability:
        if isinstance(a['created_at'], str):
            a['created_at'] = datetime.fromisoformat(a['created_at'])
    
    return availability

# ============ APPOINTMENT ROUTES ============

@api_router.post("/appointments", response_model=Appointment)
async def create_appointment(appt_data: AppointmentCreate, current_user: dict = Depends(get_current_user)):
    # Get provider to check if it's linked to a hospital (Requirement 2.4)
    provider = await db.providers.find_one({"id": appt_data.provider_id}, {"_id": 0})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    # Create appointment data dict
    appt_dict = appt_data.model_dump()
    
    # Capture hospital context if provider is linked to a hospital (Requirement 2.4)
    if provider.get('parent_hospital_id'):
        appt_dict['hospital_id'] = provider['parent_hospital_id']
    
    appt_obj = Appointment(user_id=current_user['id'], **appt_dict)
    
    doc = appt_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.appointments.insert_one(doc)
    
    return appt_obj

@api_router.get("/appointments/user")
async def get_user_appointments(
    current_user: dict = Depends(get_current_user),
    upcoming: Optional[int] = None
):
    """Get user's appointments with optional filtering"""
    query = {"user_id": current_user['id']}
    
    # If upcoming flag is set, filter for future appointments
    if upcoming:
        current_time = datetime.now(timezone.utc).isoformat()
        query["appointment_date"] = {"$gte": current_time}
        query["status"] = {"$nin": ["cancelled", "completed"]}
    
    appointments = await db.appointments.find(query, {"_id": 0}).sort("appointment_date", 1).to_list(1000)
    
    for a in appointments:
        if isinstance(a.get('created_at'), str):
            a['created_at'] = datetime.fromisoformat(a['created_at'])
        
        # Enrich with provider details
        if a.get('provider_id'):
            provider = await db.providers.find_one({"id": a['provider_id']}, {"_id": 0})
            if provider:
                a['provider_name'] = provider.get('name', 'Unknown')
                a['provider_specialty'] = provider.get('specialty', 'General')
    
    return {"appointments": appointments}

@api_router.get("/appointments/provider/{provider_id}", response_model=List[Appointment])
async def get_provider_appointments(provider_id: str, current_user: dict = Depends(get_current_user)):
    appointments = await db.appointments.find({"provider_id": provider_id}, {"_id": 0}).to_list(1000)
    
    for a in appointments:
        if isinstance(a['created_at'], str):
            a['created_at'] = datetime.fromisoformat(a['created_at'])
    
    return appointments

@api_router.patch("/appointments/{appointment_id}/status")
async def update_appointment_status(appointment_id: str, status: str, current_user: dict = Depends(get_current_user)):
    result = await db.appointments.update_one(
        {"id": appointment_id},
        {"$set": {"status": status}}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    return {"message": "Status updated", "status": status}

# ============ BRANCH ROUTES (Case 3) ============

@api_router.post("/branches", response_model=Branch)
async def create_branch(branch_data: BranchCreate, current_user: dict = Depends(get_current_user)):
    branch_obj = Branch(**branch_data.model_dump())
    
    doc = branch_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.branches.insert_one(doc)
    
    return branch_obj

@api_router.get("/branches/provider/{provider_id}", response_model=List[Branch])
async def get_provider_branches(provider_id: str):
    branches = await db.branches.find({"provider_id": provider_id}, {"_id": 0}).to_list(1000)
    
    for b in branches:
        if isinstance(b['created_at'], str):
            b['created_at'] = datetime.fromisoformat(b['created_at'])
    
    return branches

@api_router.get("/branches/{branch_id}", response_model=Branch)
async def get_branch(branch_id: str):
    branch = await db.branches.find_one({"id": branch_id}, {"_id": 0})
    if not branch:
        raise HTTPException(status_code=404, detail="Branch not found")
    
    if isinstance(branch['created_at'], str):
        branch['created_at'] = datetime.fromisoformat(branch['created_at'])
    
    return Branch(**branch)

@api_router.delete("/branches/{branch_id}")
async def delete_branch(branch_id: str, current_user: dict = Depends(get_current_user)):
    result = await db.branches.delete_one({"id": branch_id})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Branch not found")
    
    return {"message": "Branch deleted successfully"}

# ============ LINKED SERVICE ROUTES (Case 3) ============

@api_router.post("/linked-services", response_model=LinkedService)
async def create_linked_service(linked_service_data: LinkedServiceCreate, current_user: dict = Depends(get_current_user)):
    """
    Create a linked service relationship between a primary provider and a linked provider.
    Requirement 4.1: Store relationship between primary provider and linked service provider
    """
    # Validate that both providers exist
    primary_provider = await db.providers.find_one({"id": linked_service_data.primary_provider_id}, {"_id": 0})
    if not primary_provider:
        raise HTTPException(status_code=404, detail="Primary provider not found")
    
    linked_provider = await db.providers.find_one({"id": linked_service_data.linked_provider_id}, {"_id": 0})
    if not linked_provider:
        raise HTTPException(status_code=404, detail="Linked provider not found")
    
    # Check if relationship already exists
    existing = await db.linked_services.find_one({
        "primary_provider_id": linked_service_data.primary_provider_id,
        "linked_provider_id": linked_service_data.linked_provider_id
    })
    
    if existing:
        raise HTTPException(status_code=400, detail="Linked service relationship already exists")
    
    linked_service_obj = LinkedService(**linked_service_data.model_dump())
    
    doc = linked_service_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.linked_services.insert_one(doc)
    
    return linked_service_obj

@api_router.get("/linked-services/primary/{primary_provider_id}", response_model=List[Provider])
async def get_linked_services_for_provider(primary_provider_id: str):
    """
    Get all linked services for a primary provider.
    Requirement 4.2: Display only linked services associated with primary provider
    """
    # Get all linked service relationships for this primary provider
    linked_services = await db.linked_services.find(
        {"primary_provider_id": primary_provider_id},
        {"_id": 0}
    ).to_list(1000)
    
    if not linked_services:
        return []
    
    # Get the linked provider details
    linked_provider_ids = [ls['linked_provider_id'] for ls in linked_services]
    
    providers = await db.providers.find(
        {"id": {"$in": linked_provider_ids}},
        {"_id": 0}
    ).to_list(1000)
    
    for p in providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return providers

@api_router.get("/linked-services/check/{provider_id}")
async def check_if_provider_is_linked(provider_id: str):
    """
    Check if a provider is linked (restricted) to any primary provider.
    Requirement 4.3: Exclude restricted linked services from general search
    """
    # Check if this provider is linked as an exclusive service
    linked_service = await db.linked_services.find_one(
        {
            "linked_provider_id": provider_id,
            "is_exclusive": True
        },
        {"_id": 0}
    )
    
    return {
        "is_linked": linked_service is not None,
        "is_exclusive": linked_service.get('is_exclusive', False) if linked_service else False,
        "primary_provider_id": linked_service.get('primary_provider_id') if linked_service else None
    }

@api_router.get("/linked-services", response_model=List[LinkedService])
async def get_all_linked_services(current_user: dict = Depends(get_current_user)):
    """Get all linked service relationships (admin or provider access)"""
    linked_services = await db.linked_services.find({}, {"_id": 0}).to_list(1000)
    
    for ls in linked_services:
        if isinstance(ls['created_at'], str):
            ls['created_at'] = datetime.fromisoformat(ls['created_at'])
    
    return linked_services

@api_router.delete("/linked-services/{linked_service_id}")
async def delete_linked_service(linked_service_id: str, current_user: dict = Depends(get_current_user)):
    """Delete a linked service relationship"""
    result = await db.linked_services.delete_one({"id": linked_service_id})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Linked service not found")
    
    return {"message": "Linked service relationship deleted successfully"}

@api_router.get("/providers/booking-context/{primary_provider_id}", response_model=List[Provider])
async def get_providers_for_booking(primary_provider_id: str, service_type: Optional[str] = None):
    """
    Get filtered providers for booking flow based on primary provider context.
    Requirement 4.2: When booking with a primary provider, show only linked services
    and filter out non-linked providers of same type.
    
    Args:
        primary_provider_id: The ID of the primary provider initiating the booking
        service_type: Optional service type filter (doctor, lab, dentist, ultrasound, other)
    
    Returns:
        List of providers that are linked to the primary provider, optionally filtered by service type
    """
    # Get all linked service relationships for this primary provider
    query = {"primary_provider_id": primary_provider_id}
    if service_type:
        query["service_type"] = service_type
    
    linked_services = await db.linked_services.find(query, {"_id": 0}).to_list(1000)
    
    if not linked_services:
        return []
    
    # Get the linked provider IDs
    linked_provider_ids = [ls['linked_provider_id'] for ls in linked_services]
    
    # Fetch only the linked providers (filtering out non-linked providers)
    provider_query = {
        "id": {"$in": linked_provider_ids},
        "status": "approved"  # Only show approved providers
    }
    
    providers = await db.providers.find(provider_query, {"_id": 0}).to_list(1000)
    
    # Convert timestamps
    for p in providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return providers

# ============ REVIEW ROUTES ============

@api_router.post("/reviews", response_model=Review)
async def create_review(review_data: ReviewCreate, current_user: dict = Depends(get_current_user)):
    # Check if user already reviewed this provider
    existing = await db.reviews.find_one({
        "user_id": current_user['id'],
        "provider_id": review_data.provider_id
    })
    
    if existing:
        raise HTTPException(status_code=400, detail="You have already reviewed this provider")
    
    review_obj = Review(user_id=current_user['id'], **review_data.model_dump())
    
    doc = review_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.reviews.insert_one(doc)
    
    # Update provider rating
    await update_provider_rating(review_data.provider_id)
    
    return review_obj

@api_router.get("/reviews/provider/{provider_id}", response_model=List[Review])
async def get_provider_reviews(provider_id: str):
    reviews = await db.reviews.find({"provider_id": provider_id}, {"_id": 0}).to_list(1000)
    
    for r in reviews:
        if isinstance(r['created_at'], str):
            r['created_at'] = datetime.fromisoformat(r['created_at'])
    
    return reviews

async def update_provider_rating(provider_id: str):
    reviews = await db.reviews.find({"provider_id": provider_id}).to_list(1000)
    
    if reviews:
        avg_rating = sum(r['rating'] for r in reviews) / len(reviews)
        await db.providers.update_one(
            {"id": provider_id},
            {"$set": {"rating": round(avg_rating, 1)}}
        )

# ============ NOTIFICATION ROUTES ============

@api_router.post("/notifications", response_model=Notification)
async def create_notification(notif_data: NotificationCreate):
    notif_obj = Notification(**notif_data.model_dump())
    
    doc = notif_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.notifications.insert_one(doc)
    
    return notif_obj

@api_router.get("/notifications/user", response_model=List[Notification])
async def get_user_notifications(current_user: dict = Depends(get_current_user)):
    notifications = await db.notifications.find(
        {"user_id": current_user['id']},
        {"_id": 0}
    ).sort("created_at", -1).to_list(100)
    
    for n in notifications:
        if isinstance(n['created_at'], str):
            n['created_at'] = datetime.fromisoformat(n['created_at'])
    
    return notifications

@api_router.patch("/notifications/{notification_id}/read")
async def mark_notification_read(notification_id: str, current_user: dict = Depends(get_current_user)):
    result = await db.notifications.update_one(
        {"id": notification_id, "user_id": current_user['id']},
        {"$set": {"is_read": True}}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Notification not found")
    
    return {"message": "Notification marked as read"}

@api_router.get("/notifications/unread/count")
async def get_unread_count(current_user: dict = Depends(get_current_user)):
    count = await db.notifications.count_documents({
        "user_id": current_user['id'],
        "is_read": False
    })
    
    return {"count": count}

# ============ ADMIN ROUTES ============

@api_router.get("/admin/stats")
async def get_admin_stats(current_user: dict = Depends(get_current_user)):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    users_count = await db.users.count_documents({})
    providers_count = await db.providers.count_documents({})
    hospitals_count = await db.hospitals.count_documents({})
    appointments_count = await db.appointments.count_documents({})
    
    return {
        "total_users": users_count,
        "total_providers": providers_count,
        "total_hospitals": hospitals_count,
        "total_appointments": appointments_count
    }

@api_router.get("/admin/users")
async def get_all_users(
    current_user: dict = Depends(get_current_user),
    skip: int = 0,
    limit: int = 50,
    role: Optional[str] = None,
    suspended: Optional[bool] = None
):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    if limit > 200:
        raise HTTPException(status_code=400, detail="Limit too large (max 200)")

    query: dict = {}
    if role and role != 'all':
        query['role'] = role
    if suspended is not None:
        query['suspended'] = suspended

    total = await db.users.count_documents(query)
    cursor = db.users.find(query, {"_id": 0, "password": 0}).skip(skip).limit(limit)
    users = await cursor.to_list(length=limit)
    for u in users:
        if isinstance(u.get('created_at'), str):
            try:
                u['created_at'] = datetime.fromisoformat(u['created_at'])
            except Exception:
                pass
    return {"items": users, "total": total, "skip": skip, "limit": limit}

@api_router.post("/admin/users", response_model=User)
async def admin_create_user(user_data: AdminUserCreate, current_user: dict = Depends(get_current_user)):
    """Admin creates a new user of any valid role (bypasses OTP)."""
    if current_user.get('role') != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    # Validate role
    valid_roles = [
        UserRole.END_USER, UserRole.DOCTOR, UserRole.DENTIST, UserRole.LAB,
        UserRole.ULTRASOUND, UserRole.OTHER_SERVICE, UserRole.HOSPITAL,
        UserRole.ADMIN, UserRole.EMPLOYEE
    ]
    if user_data.role not in valid_roles:
        raise HTTPException(status_code=400, detail="Invalid role supplied")

    # Unique checks
    if await db.users.find_one({"email": user_data.email}):
        raise HTTPException(status_code=400, detail="Email already exists")
    if await db.users.find_one({"phone": user_data.phone}):
        raise HTTPException(status_code=400, detail="Phone already exists")

    hashed_pw = hash_password(user_data.password)
    user_doc = {
        "id": str(uuid.uuid4()),
        "email": user_data.email,
        "name": user_data.name,
        "phone": user_data.phone,
        "password": hashed_pw,
        "role": user_data.role,
        "created_at": datetime.now(timezone.utc).isoformat(),
        "phone_verified": bool(user_data.phone_verified),
        "email_verified": bool(user_data.email_verified)
    }
    await db.users.insert_one(user_doc)

    # Audit
    await log_audit(
        user_id=current_user['id'],
        action="admin_create_user",
        resource_type="user",
        resource_id=user_doc['id'],
        details={"email": user_data.email, "role": user_data.role}
    )

    # Return sanitized user
    return User(**{k: v for k, v in user_doc.items() if k != 'password'})

@api_router.patch("/admin/users/{user_id}")
async def admin_update_user(user_id: str, update: AdminUserUpdate, current_user: dict = Depends(get_current_user)):
    """Admin updates user basic/profile fields and suspension state."""
    if current_user.get('role') != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    user = await db.users.find_one({"id": user_id})
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    data = {k: v for k, v in update.model_dump().items() if v is not None}
    if not data:
        return {"message": "No changes"}

    # Validations
    if data.get('blood_group') and data['blood_group'] not in ['A+','A-','B+','B-','AB+','AB-','O+','O-']:
        raise HTTPException(status_code=400, detail="Invalid blood group")
    if data.get('gender') and data['gender'] not in ['male','female','other','prefer_not_to_say']:
        raise HTTPException(status_code=400, detail="Invalid gender value")
    if data.get('role'):
        valid_roles = [
            UserRole.END_USER, UserRole.DOCTOR, UserRole.DENTIST, UserRole.LAB,
            UserRole.ULTRASOUND, UserRole.OTHER_SERVICE, UserRole.HOSPITAL,
            UserRole.ADMIN, UserRole.EMPLOYEE
        ]
        if data['role'] not in valid_roles:
            raise HTTPException(status_code=400, detail="Invalid role supplied")

    if data.get('email') and data['email'] != user.get('email'):
        if await db.users.find_one({"email": data['email']}):
            raise HTTPException(status_code=400, detail="Email already exists")
    if data.get('phone') and data['phone'] != user.get('phone'):
        if await db.users.find_one({"phone": data['phone']}):
            raise HTTPException(status_code=400, detail="Phone already exists")

    data['updated_at'] = datetime.now(timezone.utc).isoformat()
    if 'phone_verified' in data:
        data['phone_verified'] = bool(data['phone_verified'])
    if 'email_verified' in data:
        data['email_verified'] = bool(data['email_verified'])

    await db.users.update_one({"id": user_id}, {"$set": data})
    updated = await db.users.find_one({"id": user_id}, {"_id": 0, "password": 0})

    await log_audit(
        user_id=current_user['id'],
        action="admin_update_user",
        resource_type="user",
        resource_id=user_id,
        details={k: True for k in data.keys() if k != 'updated_at'}
    )

    return updated

@api_router.get("/admin/users/{user_id}/analytics")
async def get_user_analytics(user_id: str, current_user: dict = Depends(get_current_user)):
    """Return user analytics for admin: last login, IP, activity, and service usage."""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    # Fetch user
    user = await db.users.find_one({"id": user_id}, {"_id": 0, "password": 0})
    if not user:
        raise HTTPException(status_code=404, detail="User not found")

    # Fetch audit logs
    logs = await db.audit_logs.find({"user_id": user_id}).sort("timestamp", -1).limit(500).to_list(500)
    last_login = next((l for l in logs if l.get("action") == "user_login"), None)
    last_activity = logs[0] if logs else None

    # Active days
    active_days = set()
    for l in logs:
        ts = l.get("timestamp")
        if isinstance(ts, str):
            try:
                dt = datetime.fromisoformat(ts.replace('Z', '+00:00'))
                active_days.add(dt.date().isoformat())
            except Exception:
                continue

    # Appointments usage and service mix
    appts = await db.appointments.find({"user_id": user_id}, {"_id": 0, "provider_id": 1}).to_list(5000)
    service_counts = {}
    if appts:
        provider_ids = list({a.get('provider_id') for a in appts if a.get('provider_id')})
        providers = await db.providers.find({"id": {"$in": provider_ids}}, {"_id": 0, "id": 1, "service_type": 1}).to_list(len(provider_ids) or 1)
        service_by_provider = {p['id']: p.get('service_type', 'other') for p in providers}
        for a in appts:
            st = service_by_provider.get(a.get('provider_id'), 'other')
            service_counts[st] = service_counts.get(st, 0) + 1

    top_services = sorted(
        ({"service_type": k, "count": v} for k, v in service_counts.items()),
        key=lambda x: x["count"], reverse=True
    )

    # Compose response
    resp = {
        "user": user,
        "last_login_at": last_login.get("timestamp") if last_login else None,
        "last_login_ip": last_login.get("ip_address") if last_login else None,
        "last_login_device": last_login.get("device_info") if last_login else None,
        "last_active_at": last_activity.get("timestamp") if last_activity else None,
        "active_days_count": len(active_days),
        "total_actions": len(logs),
        "appointments_count": len(appts),
        "services_used_top": top_services,
    }

    return resp

@api_router.patch("/admin/users/{user_id}/suspend")
async def suspend_user(user_id: str, body: AdminSuspendUpdate, current_user: dict = Depends(get_current_user)):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    result = await db.users.update_one({"id": user_id}, {"$set": {"suspended": body.suspended}})
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="User not found")
    action = "admin_unsuspend_user" if not body.suspended else "admin_suspend_user"
    await log_audit(user_id=current_user['id'], action=action, resource_type="user", resource_id=user_id, details={"suspended": body.suspended})
    return {"message": f"User {'suspended' if body.suspended else 'unsuspended'} successfully"}

@api_router.patch("/admin/users/{user_id}/password")
async def admin_reset_password(user_id: str, payload: AdminPasswordReset, current_user: dict = Depends(get_current_user)):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    if len(payload.new_password) < 8:
        raise HTTPException(status_code=400, detail="Password must be at least 8 characters")
    user = await db.users.find_one({"id": user_id})
    if not user:
        raise HTTPException(status_code=404, detail="User not found")
    hashed_pw = hash_password(payload.new_password)
    await db.users.update_one({"id": user_id}, {"$set": {"password": hashed_pw}})
    await log_audit(user_id=current_user['id'], action="admin_reset_password", resource_type="user", resource_id=user_id, details={})
    return {"message": "Password reset successfully"}

@api_router.get("/admin/appointments/chart-data")
async def get_appointment_chart_data(current_user: dict = Depends(get_current_user)):
    """Get monthly appointment data for charts"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        # Get all appointments
        appointments = await db.appointments.find({}).to_list(None)
        
        # Initialize monthly data
        months = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec']
        monthly_data = {month: {'appointments': 0, 'completed': 0} for month in months}
        
        for appointment in appointments:
            # Parse appointment date
            appt_date = appointment.get('date')
            if isinstance(appt_date, str):
                try:
                    appt_datetime = datetime.fromisoformat(appt_date.replace('Z', '+00:00'))
                except:
                    continue
            elif isinstance(appt_date, datetime):
                appt_datetime = appt_date
            else:
                continue
            
            month_name = months[appt_datetime.month - 1]
            monthly_data[month_name]['appointments'] += 1
            
            # Count completed appointments
            if appointment.get('status') in ['completed', 'done']:
                monthly_data[month_name]['completed'] += 1
        
        # Convert to list format
        chart_data = [
            {
                'month': month,
                'appointments': data['appointments'],
                'completed': data['completed']
            }
            for month, data in monthly_data.items()
        ]
        
        return chart_data
    except Exception as e:
        logging.error(f"Error fetching appointment chart data: {e}")
        return []

@api_router.get("/admin/staff/distribution")
async def get_staff_distribution(current_user: dict = Depends(get_current_user)):
    """Get staff distribution by role"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        # Count providers by role
        doctors_count = await db.providers.count_documents({"role": "doctor"})
        nurses_count = await db.users.count_documents({"role": "nurse"})
        technicians_count = await db.users.count_documents({"role": "technician"})
        admin_count = await db.users.count_documents({"role": "admin"})
        
        distribution = [
            {"name": "Doctors", "value": doctors_count, "color": "#ef4444"},
            {"name": "Nurses", "value": nurses_count, "color": "#3b82f6"},
            {"name": "Technicians", "value": technicians_count, "color": "#10b981"},
            {"name": "Admin Staff", "value": admin_count, "color": "#f59e0b"}
        ]
        
        return distribution
    except Exception as e:
        logging.error(f"Error fetching staff distribution: {e}")
        return []

@api_router.get("/admin/doctors/available")
async def get_available_doctors(current_user: dict = Depends(get_current_user)):
    """Get list of available doctors"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        # Get approved doctors/providers
        doctors = await db.providers.find({
            "role": {"$in": ["doctor", "dentist"]},
            "approved": True
        }).limit(10).to_list(10)
        
        available_doctors = []
        for doc in doctors:
            available_doctors.append({
                "id": doc.get('id'),
                "name": doc.get('name', 'Unknown'),
                "fullName": doc.get('fullName', doc.get('name', 'Unknown')),
                "specialty": doc.get('specialty', doc.get('role', 'General')),
                "role": doc.get('role', 'doctor'),
                "availableTime": "09:00 - 17:00"  # Default time, can be made dynamic
            })
        
        return available_doctors
    except Exception as e:
        logging.error(f"Error fetching available doctors: {e}")
        return []

@api_router.get("/admin/appointments/recent")
async def get_recent_appointments(current_user: dict = Depends(get_current_user)):
    """Get recent appointments"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        # Get recent appointments with patient and provider details
        appointments = await db.appointments.find({}).sort("created_at", -1).limit(10).to_list(10)
        
        recent_appointments = []
        for appt in appointments:
            # Get patient details
            patient = await db.users.find_one({"id": appt.get('user_id')})
            # Get provider details
            provider = await db.providers.find_one({"id": appt.get('provider_id')})
            
            if patient and provider:
                recent_appointments.append({
                    "id": appt.get('id'),
                    "patientName": patient.get('name', 'Unknown Patient'),
                    "gender": patient.get('gender', 'Unknown'),
                    "date": appt.get('date', ''),
                    "time": appt.get('time', ''),
                    "doctor": provider.get('name', 'Unknown Doctor'),
                    "specialty": provider.get('specialty', provider.get('role', 'General')),
                    "status": appt.get('status', 'pending').upper()
                })
        
        return recent_appointments
    except Exception as e:
        logging.error(f"Error fetching recent appointments: {e}")
        return []

# ============ PAYMENT ROUTES ============

@api_router.post("/payments/create-order")
async def create_payment_order(
    appointment_id: str,
    amount: float,
    current_user: dict = Depends(get_current_user)
):
    """Create Cashfree payment order for appointment"""
    
    # Get appointment details
    appointment = await db.appointments.find_one({"id": appointment_id})
    if not appointment:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    # Generate unique order ID
    order_id = f"ORD_{appointment_id}_{int(datetime.now().timestamp())}"
    
    customer_details = {
        'customer_id': current_user['id'],
        'customer_name': current_user['name'],
        'customer_email': current_user['email'],
        'customer_phone': current_user['phone'],
        'notify_url': f"{os.environ.get('APP_URL', 'http://localhost')}/api/payments/webhook"
    }
    
    return_url = f"{os.environ.get('APP_URL', 'http://localhost')}/payment/success"
    
    result = payment_service.create_order(
        order_id=order_id,
        amount=amount,
        customer_details=customer_details,
        return_url=return_url
    )
    
    if result:
        # Store payment info
        await db.payments.insert_one({
            "id": str(uuid.uuid4()),
            "order_id": order_id,
            "appointment_id": appointment_id,
            "user_id": current_user['id'],
            "amount": amount,
            "status": "pending",
            "payment_session_id": result.get('payment_session_id'),
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        return result
    else:
        raise HTTPException(status_code=500, detail="Failed to create payment order")

@api_router.get("/payments/status/{order_id}")
async def get_payment_status(order_id: str, current_user: dict = Depends(get_current_user)):
    """Get payment status"""
    
    status = payment_service.get_order_status(order_id)
    
    if status:
        # Update payment status in DB
        await db.payments.update_one(
            {"order_id": order_id},
            {"$set": {
                "status": status.get('order_status'),
                "updated_at": datetime.now(timezone.utc).isoformat()
            }}
        )
        
        return status
    else:
        raise HTTPException(status_code=404, detail="Payment not found")

@api_router.post("/payments/webhook")
async def payment_webhook(request_data: dict):
    """
    Handle Cashfree payment webhooks
    Requirement 11.2: Update appointment status to "confirmed" on successful payment
    """
    
    # Verify webhook signature (implement based on Cashfree docs)
    # Update payment and appointment status
    
    order_id = request_data.get('order_id')
    payment_status = request_data.get('order_status')
    
    if payment_status == 'PAID':
        # Requirement 11.2: Handle payment success with transaction details
        transaction_details = {
            'transaction_id': request_data.get('cf_payment_id'),
            'payment_method': request_data.get('payment_method')
        }
        
        success = await handle_payment_success(order_id, transaction_details)
        
        if success:
            # Send SMS confirmation
            payment = await db.payments.find_one({"order_id": order_id})
            if payment:
                appointment = await db.appointments.find_one({"id": payment['appointment_id']})
                user = await db.users.find_one({"id": appointment['user_id']})
                provider = await db.providers.find_one({"id": appointment['provider_id']})
                
                if user and provider:
                    await sms_service.send_appointment_confirmation(
                        user['phone'],
                        {
                            'date': appointment['appointment_date'],
                            'time': appointment['appointment_time'],
                            'provider_name': provider['name'],
                            'booking_id': appointment['id'][:8]
                        }
                    )
    
    return {"status": "success"}

# ============ FAQ ROUTES ============

@api_router.get("/faqs")
async def get_faqs(category: Optional[str] = None):
    """Get all active FAQs, optionally filtered by category"""
    filter_query = {"is_active": True}
    if category:
        filter_query['category'] = category
    
    faqs = await db.faqs.find(filter_query, {"_id": 0}).sort("order", 1).to_list(1000)
    
    for faq in faqs:
        if isinstance(faq.get('created_at'), str):
            faq['created_at'] = datetime.fromisoformat(faq['created_at'])
        if isinstance(faq.get('updated_at'), str):
            faq['updated_at'] = datetime.fromisoformat(faq['updated_at'])
    
    return faqs

@api_router.get("/faqs/{faq_id}")
async def get_faq(faq_id: str):
    """Get a specific FAQ by ID"""
    faq = await db.faqs.find_one({"id": faq_id}, {"_id": 0})
    if not faq:
        raise HTTPException(status_code=404, detail="FAQ not found")
    
    if isinstance(faq.get('created_at'), str):
        faq['created_at'] = datetime.fromisoformat(faq['created_at'])
    if isinstance(faq.get('updated_at'), str):
        faq['updated_at'] = datetime.fromisoformat(faq['updated_at'])
    
    return FAQ(**faq)

@api_router.post("/admin/faqs", response_model=FAQ)
async def create_faq(
    faq_data: FAQCreate,
    current_user: dict = Depends(require_roles(['admin']))
):
    """Create a new FAQ (admin only)"""
    faq_obj = FAQ(**faq_data.model_dump())
    
    doc = faq_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    doc['updated_at'] = doc['updated_at'].isoformat()
    
    await db.faqs.insert_one(doc)
    
    return faq_obj

@api_router.patch("/admin/faqs/{faq_id}", response_model=FAQ)
async def update_faq(
    faq_id: str,
    faq_update: FAQUpdate,
    current_user: dict = Depends(require_roles(['admin']))
):
    """Update an existing FAQ (admin only)"""
    existing_faq = await db.faqs.find_one({"id": faq_id}, {"_id": 0})
    if not existing_faq:
        raise HTTPException(status_code=404, detail="FAQ not found")
    
    update_data = {k: v for k, v in faq_update.model_dump().items() if v is not None}
    if update_data:
        update_data['updated_at'] = datetime.now(timezone.utc)
        await db.faqs.update_one(
            {"id": faq_id},
            {"$set": update_data}
        )
    
    updated_faq = await db.faqs.find_one({"id": faq_id}, {"_id": 0})
    
    if isinstance(updated_faq.get('created_at'), str):
        updated_faq['created_at'] = datetime.fromisoformat(updated_faq['created_at'])
    if isinstance(updated_faq.get('updated_at'), str):
        updated_faq['updated_at'] = datetime.fromisoformat(updated_faq['updated_at'])
    
    return FAQ(**updated_faq)

@api_router.delete("/admin/faqs/{faq_id}")
async def delete_faq(
    faq_id: str,
    current_user: dict = Depends(require_roles(['admin']))
):
    """Delete an FAQ (admin only)"""
    result = await db.faqs.delete_one({"id": faq_id})
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="FAQ not found")
    
    return {"message": "FAQ deleted successfully"}

# ============ SMS ROUTES ============

@api_router.post("/sms/send-otp")
async def send_otp(otp_request: OTPRequest):
    """Send OTP to phone number (Requirement 15.1)"""
    
    # Generate random 6-digit numeric code (Requirement 15.1)
    otp_code = generate_otp()
    
    # Create OTP record with 10-minute expiry
    otp_obj = OTP(
        phone=otp_request.phone,
        code=otp_code,
        purpose=otp_request.purpose,
        expires_at=datetime.now(timezone.utc) + timedelta(minutes=10)
    )
    
    # Store OTP in database
    await db.otps.insert_one(otp_obj.model_dump())
    
    # Send SMS via Fast2SMS service (Requirement 15.1)
    result = await sms_service.send_otp(otp_request.phone, otp_code)
    
    if result:
        return {"message": "OTP sent successfully", "success": True}
    else:
        # Log error but continue processing (Requirement 15.4)
        logger = logging.getLogger(__name__)
        logger.error(f"SMS sending failed for phone {otp_request.phone}")
        raise HTTPException(status_code=500, detail="Failed to send OTP")

@api_router.post("/sms/verify-otp")
async def verify_otp(otp_verify: OTPVerify):
    """Verify OTP (Requirement 15.2)"""
    
    # Find OTP record
    stored_otp = await db.otps.find_one({
        "phone": otp_verify.phone,
        "code": otp_verify.code,
        "purpose": otp_verify.purpose,
        "is_verified": False
    }, {"_id": 0})
    
    if not stored_otp:
        raise HTTPException(status_code=400, detail="Invalid OTP")
    
    # Check expiry
    otp_record = OTP(**stored_otp)
    if datetime.now(timezone.utc).replace(tzinfo=None) > otp_record.expires_at.replace(tzinfo=None):
        raise HTTPException(status_code=400, detail="OTP expired")
    
    # Mark OTP as verified
    await db.otps.update_one(
        {"phone": otp_verify.phone, "code": otp_verify.code, "purpose": otp_verify.purpose},
        {"$set": {"is_verified": True}}
    )
    
    return {"message": "OTP verified successfully", "success": True}

# ============ FILE UPLOAD ROUTES ============

@api_router.post("/upload/document")
async def upload_document(
    file: UploadFile = File(...),
    document_type: str = Form(...),
    current_user: dict = Depends(get_current_user)
):
    """Upload document (prescription, report, etc.)"""
    
    # Validate file type
    allowed_extensions = ['pdf', 'jpg', 'jpeg', 'png']
    file_ext = file.filename.split('.')[-1].lower()
    
    if file_ext not in allowed_extensions:
        raise HTTPException(status_code=400, detail="Invalid file type")
    
    # Generate unique filename
    filename = f"{current_user['id']}_{document_type}_{uuid.uuid4()}.{file_ext}"
    file_path = UPLOAD_DIR / "documents" / filename
    
    # Save file
    async with aiofiles.open(file_path, 'wb') as f:
        content = await file.read()
        await f.write(content)
    
    # Upload to Cloudinary if enabled
    cloudinary_url = None
    if cloudinary_service.enabled:
        result = cloudinary_service.upload_document(
            str(file_path),
            folder=f"healthradar/documents/{document_type}"
        )
        if result.get('success'):
            cloudinary_url = result.get('url')
    
    # Store document info in DB
    doc_id = str(uuid.uuid4())
    await db.documents.insert_one({
        "id": doc_id,
        "user_id": current_user['id'],
        "filename": filename,
        "original_filename": file.filename,
        "document_type": document_type,
        "file_path": str(file_path),
        "cloudinary_url": cloudinary_url,
        "created_at": datetime.now(timezone.utc).isoformat()
    })
    
    return {
        "success": True,
        "document_id": doc_id,
        "filename": filename,
        "url": cloudinary_url or f"/api/files/{filename}"
    }

@api_router.post("/admin/providers/{provider_id}/documents")
async def admin_upload_provider_document(
    provider_id: str,
    file: UploadFile = File(...),
    doc_type: str = Form(...),
    remarks: Optional[str] = Form(None),
    current_user: dict = Depends(get_current_user)
):
    """Admin uploads a KYC document for a provider (e.g., license)."""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")

    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")

    allowed_extensions = ['pdf', 'jpg', 'jpeg', 'png']
    file_ext = file.filename.split('.')[-1].lower()
    if file_ext not in allowed_extensions:
        raise HTTPException(status_code=400, detail="Invalid file type")

    filename = f"provider_{provider_id}_{doc_type}_{uuid.uuid4()}.{file_ext}"
    file_path = UPLOAD_DIR / "documents" / filename

    async with aiofiles.open(file_path, 'wb') as f:
        content = await file.read()
        await f.write(content)

    cloudinary_url = None
    if cloudinary_service.enabled:
        result = cloudinary_service.upload_document(
            str(file_path), folder=f"healthradar/provider_docs/{provider_id}"
        )
        if result.get('success'):
            cloudinary_url = result.get('url')

    doc_id = str(uuid.uuid4())
    document_record = {
        "id": doc_id,
        "provider_id": provider_id,
        "user_id": provider['user_id'],
        "doc_type": doc_type,
        "file_url": cloudinary_url or f"/api/files/{filename}",
        "status": "pending",
        "remarks": remarks,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.documents.insert_one(document_record)

    await log_audit(current_user['id'], "admin_upload_provider_document", "provider", provider_id, {"doc_type": doc_type})

    return {"success": True, "document": document_record}

@api_router.post("/upload/profile-photo")
async def upload_profile_photo(
    file: UploadFile = File(...),
    current_user: dict = Depends(get_current_user)
):
    """Upload profile photo"""
    
    # Validate file type
    allowed_extensions = ['jpg', 'jpeg', 'png', 'gif']
    file_ext = file.filename.split('.')[-1].lower()
    
    if file_ext not in allowed_extensions:
        raise HTTPException(status_code=400, detail="Invalid image type")
    
    # Generate unique filename
    filename = f"profile_{current_user['id']}.{file_ext}"
    file_path = UPLOAD_DIR / "profiles" / filename
    
    # Save file
    async with aiofiles.open(file_path, 'wb') as f:
        content = await file.read()
        await f.write(content)
    
    # Upload to Cloudinary
    cloudinary_url = None
    if cloudinary_service.enabled:
        result = cloudinary_service.upload_image(
            str(file_path),
            folder="healthradar/profiles",
            public_id=f"profile_{current_user['id']}"
        )
        if result.get('success'):
            cloudinary_url = result.get('url')
    
    # Update user profile with photo URL
    await db.users.update_one(
        {"id": current_user['id']},
        {"$set": {"profile_photo": cloudinary_url or f"/api/files/profiles/{filename}"}}
    )
    
    return {
        "success": True,
        "url": cloudinary_url or f"/api/files/profiles/{filename}"
    }

@api_router.get("/documents/user")
async def get_user_documents(current_user: dict = Depends(get_current_user)):
    """Get all documents for current user"""
    
    documents = await db.documents.find(
        {"user_id": current_user['id']},
        {"_id": 0}
    ).to_list(1000)
    
    return documents

# ============ VIDEO CONSULTATION ROUTES ============

@api_router.post("/video/create-room")
async def create_video_room(
    appointment_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Create video consultation room (Jitsi)"""
    
    appointment = await db.appointments.find_one({"id": appointment_id})
    if not appointment:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    # Generate unique room name
    room_name = f"healthradar_{appointment_id}"
    
    # For Jitsi, we just need the room name
    # Frontend will initialize Jitsi with this room name
    
    video_room = {
        "id": str(uuid.uuid4()),
        "appointment_id": appointment_id,
        "room_name": room_name,
        "jitsi_url": f"https://meet.jit.si/{room_name}",
        "provider": "jitsi",
        "created_by": current_user['id'],
        "created_at": datetime.now(timezone.utc).isoformat(),
        "expires_at": (datetime.now(timezone.utc) + timedelta(hours=2)).isoformat()
    }
    
    await db.video_rooms.insert_one(video_room)
    
    # Update appointment with video room info
    await db.appointments.update_one(
        {"id": appointment_id},
        {"$set": {"video_room_id": video_room['id'], "has_video_call": True}}
    )
    
    return {
        "success": True,
        "room_name": room_name,
        "jitsi_url": video_room['jitsi_url'],
        "video_room_id": video_room['id']
    }

@api_router.get("/video/room/{room_id}")
async def get_video_room(room_id: str, current_user: dict = Depends(get_current_user)):
    """Get video room details"""
    
    room = await db.video_rooms.find_one({"id": room_id}, {"_id": 0})
    if not room:
        raise HTTPException(status_code=404, detail="Video room not found")
    
    # Check expiry
    expires_at = datetime.fromisoformat(room['expires_at'])
    if datetime.now(timezone.utc) > expires_at:
        raise HTTPException(status_code=410, detail="Video room expired")
    
    return room

# ============ MEDICAL RECORDS ROUTES ============

@api_router.post("/medical-records")
async def create_medical_record(
    record_data: MedicalRecordCreate,
    current_user: dict = Depends(get_current_user)
):
    """Create medical record for patient"""
    
    record = MedicalRecord(provider_id=current_user['id'], **record_data.model_dump())
    
    doc = record.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.medical_records.insert_one(doc)
    
    # Log audit
    await log_audit(current_user['id'], "CREATE", "medical_record", record.id, 
                   {"patient_id": record.patient_id})
    
    return record

@api_router.get("/medical-records/patient/{patient_id}")
async def get_patient_records(patient_id: str, current_user: dict = Depends(get_current_user)):
    """Get all medical records for a patient"""
    
    # Check if user is patient or provider
    if current_user['id'] != patient_id and current_user['role'] not in ['doctor', 'dentist', 'hospital', 'admin']:
        raise HTTPException(status_code=403, detail="Access denied")
    
    records = await db.medical_records.find({"patient_id": patient_id}, {"_id": 0}).to_list(1000)
    
    for r in records:
        if isinstance(r.get('created_at'), str):
            r['created_at'] = datetime.fromisoformat(r['created_at'])
    
    # Log audit
    await log_audit(current_user['id'], "VIEW", "medical_records", patient_id)
    
    return records

@api_router.post("/medical-records/{record_id}/share")
async def share_medical_record(
    record_id: str,
    provider_ids: List[str],
    current_user: dict = Depends(get_current_user)
):
    """Share medical record with specific providers"""
    
    record = await db.medical_records.find_one({"id": record_id})
    if not record:
        raise HTTPException(status_code=404, detail="Record not found")
    
    # Check if user is the patient
    if record['patient_id'] != current_user['id']:
        raise HTTPException(status_code=403, detail="Only patient can share their records")
    
    await db.medical_records.update_one(
        {"id": record_id},
        {"$set": {"is_shared": True, "shared_with": provider_ids}}
    )
    
    # Log audit
    await log_audit(current_user['id'], "SHARE", "medical_record", record_id,
                   {"shared_with": provider_ids})
    
    return {"message": "Record shared successfully"}

# ============ REVENUE/ANALYTICS ROUTES ============

@api_router.get("/analytics/revenue")
async def get_revenue_analytics(
    start_date: Optional[str] = None,
    end_date: Optional[str] = None,
    current_user: dict = Depends(get_current_user)
):
    """
    Get revenue analytics for provider based on service prices for completed appointments
    Requirement 19.4: Calculate revenue based on service prices for completed appointments
    """
    
    # Requirement 6.6: Employees cannot access financial data
    if not can_access_financial_data(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access financial data")
    
    if current_user['role'] not in ['doctor', 'dentist', 'lab', 'ultrasound', 'hospital']:
        raise HTTPException(status_code=403, detail="Only providers can access revenue")
    
    # Get provider ID
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    # Parse and validate date range
    from datetime import timedelta
    try:
        if start_date and end_date:
            start_dt = datetime.fromisoformat(start_date.replace('Z', '+00:00'))
            end_dt = datetime.fromisoformat(end_date.replace('Z', '+00:00'))
        else:
            # Default to last 3 months if no date range provided
            end_dt = datetime.now(timezone.utc)
            start_dt = end_dt - timedelta(days=90)
    except ValueError:
        raise HTTPException(status_code=400, detail="Invalid date format. Use ISO format (YYYY-MM-DD)")
    
    if start_dt > end_dt:
        raise HTTPException(status_code=400, detail="Start date must be before end date")
    
    # Get completed appointments for this provider within date range
    # Requirement 19.4: Calculate revenue based on service prices for completed appointments
    completed_appointments = await db.appointments.find({
        "provider_id": provider['id'],
        "status": "completed"
    }).to_list(1000)
    
    # Filter by date range in Python for more reliable date comparison
    if start_date or end_date:
        filtered_appointments = []
        for appointment in completed_appointments:
            try:
                appt_date = datetime.fromisoformat(appointment['created_at'].replace('Z', '+00:00'))
                if start_dt <= appt_date <= end_dt:
                    filtered_appointments.append(appointment)
            except (ValueError, KeyError):
                # Skip appointments with invalid dates
                continue
        completed_appointments = filtered_appointments
    
    # Calculate revenue by summing service prices for completed appointments
    total_revenue = 0.0
    appointment_count_by_status = {"completed": len(completed_appointments)}
    
    # Get service prices for completed appointments
    for appointment in completed_appointments:
        if appointment.get('service_id'):
            service = await db.services.find_one({"id": appointment['service_id']})
            if service and 'price' in service:
                total_revenue += float(service['price'])
    
    # Get appointment counts grouped by status (Requirement 19.2)
    all_appointments = await db.appointments.find({
        "provider_id": provider['id']
    }).to_list(1000)
    
    # Filter by date range in Python for more reliable date comparison
    if start_date or end_date:
        filtered_all_appointments = []
        for appointment in all_appointments:
            try:
                appt_date = datetime.fromisoformat(appointment['created_at'].replace('Z', '+00:00'))
                if start_dt <= appt_date <= end_dt:
                    filtered_all_appointments.append(appointment)
            except (ValueError, KeyError):
                # Skip appointments with invalid dates
                continue
        all_appointments = filtered_all_appointments
    
    # Group appointments by status
    status_counts = {}
    for appointment in all_appointments:
        status = appointment.get('status', 'unknown')
        status_counts[status] = status_counts.get(status, 0) + 1
    
    # Requirement 19.5: Provide analytics data in format suitable for dashboard visualization
    analytics = {
        "total_revenue": total_revenue,
        "appointment_counts": status_counts,
        "total_appointments": len(all_appointments),
        "completed_appointments": len(completed_appointments),
        "date_range": {
            "start": start_dt.isoformat(),
            "end": end_dt.isoformat()
        },
        "provider_id": provider['id']
    }
    
    return analytics

# ============ REFUND ROUTES ============

@api_router.post("/refunds")
async def request_refund(
    refund_data: RefundRequest,
    current_user: dict = Depends(get_current_user)
):
    """
    Request refund (mandatory reason)
    Requirement 12.1: Create refund with initial status "pending" and store all required details
    """
    
    # Validate reason is provided and meaningful
    if not refund_data.reason or len(refund_data.reason.strip()) < 10:
        raise HTTPException(status_code=400, detail="Refund reason must be at least 10 characters")
    
    # Validate payment exists
    payment = await db.payments.find_one({"id": refund_data.payment_id})
    if not payment:
        raise HTTPException(status_code=404, detail="Payment not found")
    
    # Validate appointment exists
    appointment = await db.appointments.find_one({"id": refund_data.appointment_id})
    if not appointment:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    # Requirement 12.1: Create refund with initial status "pending"
    # The Refund model automatically sets status to "pending" by default
    refund = Refund(requested_by=current_user['id'], **refund_data.model_dump())
    
    doc = refund.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    # Requirement 12.1: Store all required refund details (payment_id, appointment_id, amount, reason)
    await db.refunds.insert_one(doc)
    
    # Log audit
    await log_audit(current_user['id'], "REQUEST_REFUND", "payment", refund_data.payment_id,
                   {"amount": refund_data.amount, "reason": refund_data.reason})
    
    return refund

@api_router.get("/refunds/provider")
async def get_provider_refunds(current_user: dict = Depends(get_current_user)):
    """Get all refund requests for provider"""
    
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=403, detail="Provider profile not found")
    
    refunds = await db.refunds.find({}, {"_id": 0}).to_list(1000)
    
    # Filter for this provider's appointments
    provider_refunds = []
    for refund in refunds:
        appointment = await db.appointments.find_one({"id": refund['appointment_id']})
        if appointment and appointment['provider_id'] == provider['id']:
            provider_refunds.append(refund)
    
    return provider_refunds

@api_router.patch("/refunds/{refund_id}/approve")
async def approve_refund(
    refund_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Approve refund (providers can approve)"""
    
    refund = await db.refunds.find_one({"id": refund_id})
    if not refund:
        raise HTTPException(status_code=404, detail="Refund not found")
    
    await db.refunds.update_one(
        {"id": refund_id},
        {"$set": {
            "status": "approved",
            "approved_by": current_user['id'],
            "processed_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    # Log audit
    await log_audit(current_user['id'], "APPROVE_REFUND", "refund", refund_id)
    
    return {"message": "Refund approved successfully"}

# ============ PAYOUT ACCOUNT ROUTES ============

@api_router.post("/payout-accounts")
async def add_payout_account(
    account_data: PayoutAccountCreate,
    current_user: dict = Depends(get_current_user)
):
    """Add payout account (UPI/Bank)"""
    
    # Requirement 6.6: Employees cannot access financial data
    if not can_access_financial_data(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access financial data")
    
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    # Requirement 20.4: When a provider sets an account as primary, 
    # update is_primary to true for that account and false for all other accounts
    if account_data.is_primary:
        # Set all existing accounts for this provider to non-primary
        await db.payout_accounts.update_many(
            {"provider_id": provider['id']},
            {"$set": {"is_primary": False}}
        )
    
    account = PayoutAccount(provider_id=provider['id'], **account_data.model_dump())
    
    doc = account.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.payout_accounts.insert_one(doc)
    
    # Log audit
    await log_audit(current_user['id'], "ADD_PAYOUT_ACCOUNT", "payout_account", account.id,
                   {"account_type": account.account_type})
    
    return account

@api_router.get("/payout-accounts")
async def get_payout_accounts(current_user: dict = Depends(get_current_user)):
    """Get all payout accounts"""
    
    # Requirement 6.6: Employees cannot access financial data
    if not can_access_financial_data(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access financial data")
    
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    accounts = await db.payout_accounts.find({"provider_id": provider['id']}, {"_id": 0}).to_list(1000)
    
    return accounts

@api_router.patch("/payout-accounts/{account_id}/set-primary")
async def set_primary_payout_account(
    account_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Set a payout account as primary"""
    
    # Requirement 6.6: Employees cannot access financial data
    if not can_access_financial_data(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access financial data")
    
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    # Check if the account exists and belongs to this provider
    account = await db.payout_accounts.find_one({
        "id": account_id,
        "provider_id": provider['id']
    })
    if not account:
        raise HTTPException(status_code=404, detail="Payout account not found")
    
    # Requirement 20.4: When a provider sets an account as primary,
    # update is_primary to true for that account and false for all other accounts
    # First, set all accounts for this provider to non-primary
    await db.payout_accounts.update_many(
        {"provider_id": provider['id']},
        {"$set": {"is_primary": False}}
    )
    
    # Then set the specified account as primary
    await db.payout_accounts.update_one(
        {"id": account_id},
        {"$set": {"is_primary": True}}
    )
    
    # Log audit
    await log_audit(current_user['id'], "SET_PRIMARY_PAYOUT_ACCOUNT", "payout_account", account_id,
                   {"provider_id": provider['id']})
    
    return {"message": "Payout account set as primary successfully"}

# ============ OFFERS/COUPONS ROUTES ============

@api_router.post("/offers")
async def create_offer(
    offer_data: OfferCreate,
    current_user: dict = Depends(get_current_user)
):
    """Create offer/coupon (specific to provider or platform-wide)"""
    
    offer = Offer(created_by=current_user['id'], **offer_data.model_dump())
    
    doc = offer.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.offers.insert_one(doc)
    
    # Log audit
    await log_audit(current_user['id'], "CREATE_OFFER", "offer", offer.id,
                   {"code": offer.code, "provider_specific": offer.provider_id is not None})
    
    return offer

@api_router.get("/offers")
async def get_offers(provider_id: Optional[str] = None):
    """Get all active offers (filter by provider)"""
    
    filter_query = {"is_active": True}
    if provider_id:
        # Get both platform-wide and provider-specific offers
        filter_query["$or"] = [
            {"provider_id": None},
            {"provider_id": provider_id}
        ]
    
    offers = await db.offers.find(filter_query, {"_id": 0}).to_list(1000)
    
    return offers

@api_router.delete("/offers/{offer_id}")
async def delete_offer(offer_id: str, current_user: dict = Depends(get_current_user)):
    """Delete/deactivate offer"""
    
    offer = await db.offers.find_one({"id": offer_id})
    if not offer:
        raise HTTPException(status_code=404, detail="Offer not found")
    
    # Check ownership
    if offer['created_by'] != current_user['id'] and current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Not authorized")
    
    await db.offers.update_one({"id": offer_id}, {"$set": {"is_active": False}})
    
    # Log audit
    await log_audit(current_user['id'], "DELETE_OFFER", "offer", offer_id)
    
    return {"message": "Offer deactivated successfully"}

# ============ BANNER ROUTES ============

@api_router.post("/banners")
async def create_banner(
    banner_data: BannerCreate,
    current_user: dict = Depends(get_current_user)
):
    """Create banner"""
    
    banner = Banner(**banner_data.model_dump())
    
    doc = banner.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.banners.insert_one(doc)
    
    # Log audit
    await log_audit(current_user['id'], "CREATE_BANNER", "banner", banner.id)
    
    return banner

@api_router.get("/banners")
async def get_banners(provider_id: Optional[str] = None):
    """Get active banners"""
    
    filter_query = {"is_active": True}
    if provider_id:
        filter_query["$or"] = [
            {"provider_id": None},
            {"provider_id": provider_id}
        ]
    
    banners = await db.banners.find(filter_query, {"_id": 0}).sort("display_order", 1).to_list(100)
    
    return banners

# ============ AUDIT LOG ROUTES ============

@api_router.get("/audit-logs")
async def get_audit_logs(
    resource_type: Optional[str] = None,
    current_user: dict = Depends(get_current_user)
):
    """Get audit logs (Admin only or own logs)"""
    
    if current_user['role'] == 'admin':
        # Admin can see all logs
        filter_query = {}
        if resource_type:
            filter_query['resource_type'] = resource_type
    else:
        # Users can only see their own logs
        filter_query = {"user_id": current_user['id']}
    
    logs = await db.audit_logs.find(filter_query, {"_id": 0}).sort("timestamp", -1).limit(1000).to_list(1000)
    
    return logs

# ============ KYC & DOCUMENTS ROUTES ============

@api_router.post("/providers/{provider_id}/documents")
async def upload_provider_document(
    provider_id: str,
    document_data: DocumentUpload,
    current_user: dict = Depends(get_current_user)
):
    """Upload KYC document for provider"""
    # Verify provider belongs to current user
    provider = await db.providers.find_one({"id": provider_id, "user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=403, detail="Not authorized to upload documents for this provider")
    
    document = Document(
        provider_id=provider_id,
        user_id=current_user['id'],
        doc_type=document_data.doc_type,
        file_url=document_data.file_url
    )
    
    doc = document.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    if doc.get('verified_at'):
        doc['verified_at'] = doc['verified_at'].isoformat()
    
    await db.documents.insert_one(doc)
    
    await log_audit(current_user['id'], "UPLOAD_DOCUMENT", "provider", provider_id,
                   {"doc_type": document_data.doc_type})
    
    return document

@api_router.get("/providers/{provider_id}/documents")
async def get_provider_documents(
    provider_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Get all documents for a provider"""
    # Check if user owns provider or is admin
    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    if current_user['role'] != 'admin' and provider['user_id'] != current_user['id']:
        raise HTTPException(status_code=403, detail="Not authorized")
    
    documents = await db.documents.find({"provider_id": provider_id}, {"_id": 0}).to_list(100)
    
    for doc in documents:
        if isinstance(doc.get('created_at'), str):
            doc['created_at'] = datetime.fromisoformat(doc['created_at'])
        if doc.get('verified_at') and isinstance(doc['verified_at'], str):
            doc['verified_at'] = datetime.fromisoformat(doc['verified_at'])
    
    return documents

@api_router.get("/admin/pending-approvals")
async def get_pending_approvals(
    current_user: dict = Depends(get_current_user),
    skip: int = 0,
    limit: int = 50,
    service_type: Optional[str] = None,
    hospital_attached: Optional[bool] = None
):
    """Get providers pending approval (Admin only) with pagination & filters"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    if limit > 200:
        raise HTTPException(status_code=400, detail="Limit too large (max 200)")

    query: dict = {"status": "pending"}
    if service_type:
        query['service_type'] = service_type
    if hospital_attached is not None:
        if hospital_attached:
            query['parent_hospital_id'] = {"$ne": None}
        else:
            query['parent_hospital_id'] = None

    total = await db.providers.count_documents(query)
    cursor = db.providers.find(query, {"_id": 0}).skip(skip).limit(limit)
    providers = await cursor.to_list(length=limit)

    # Batch fetch documents (one call per provider still, could optimize later)
    enriched = []
    for provider in providers:
        if isinstance(provider.get('created_at'), str):
            try:
                provider['created_at'] = datetime.fromisoformat(provider['created_at'])
            except Exception:
                pass
        documents = await db.documents.find({"provider_id": provider['id']}, {"_id": 0}).to_list(50)
        for doc in documents:
            if isinstance(doc.get('created_at'), str):
                try:
                    doc['created_at'] = datetime.fromisoformat(doc['created_at'])
                except Exception:
                    pass
        enriched.append({"provider": provider, "documents": documents})

    return {"items": enriched, "total": total, "skip": skip, "limit": limit}

@api_router.patch("/admin/providers/{provider_id}/approve")
async def approve_provider(
    provider_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Approve provider (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    # Update provider status
    await db.providers.update_one(
        {"id": provider_id},
        {"$set": {
            "status": "approved",
            "is_verified": True,
            "rejection_reason": None
        }}
    )
    
    # Update all documents to verified
    await db.documents.update_many(
        {"provider_id": provider_id},
        {"$set": {
            "status": "verified",
            "verified_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    await log_audit(current_user['id'], "APPROVE_PROVIDER", "provider", provider_id, {})
    
    return {"message": "Provider approved successfully", "provider_id": provider_id}

@api_router.patch("/admin/providers/{provider_id}/reject")
async def reject_provider(
    provider_id: str,
    reason: str,
    current_user: dict = Depends(get_current_user)
):
    """Reject provider with reason (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    if not reason or len(reason.strip()) < 10:
        raise HTTPException(status_code=400, detail="Rejection reason must be at least 10 characters")
    
    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    # Update provider status
    await db.providers.update_one(
        {"id": provider_id},
        {"$set": {
            "status": "rejected",
            "is_verified": False,
            "rejection_reason": reason
        }}
    )
    
    await log_audit(current_user['id'], "REJECT_PROVIDER", "provider", provider_id,
                   {"reason": reason})
    
    return {"message": "Provider rejected", "provider_id": provider_id, "reason": reason}

# ============ CHAT/MESSAGING ROUTES ============

async def validate_message_appointment_association(appointment_id: str) -> dict:
    """
    Validate that appointment exists for message creation (Requirement 17.4)
    Ensures each message has exactly one appointment_id and that appointment exists
    
    Args:
        appointment_id: The appointment ID to validate
        
    Returns:
        dict: The appointment document if valid
        
    Raises:
        HTTPException: If appointment_id is invalid or appointment doesn't exist
    """
    # Validate appointment_id format (must be non-empty string)
    if not appointment_id or not isinstance(appointment_id, str) or not appointment_id.strip():
        raise HTTPException(
            status_code=400,
            detail="Invalid appointment_id - must be a non-empty string"
        )
    
    # Validate appointment_id is a valid UUID format
    try:
        uuid.UUID(appointment_id)
    except (ValueError, TypeError):
        raise HTTPException(
            status_code=400,
            detail="Invalid appointment_id format - must be a valid UUID"
        )
    
    # Check if appointment exists in database
    appointment = await db.appointments.find_one({"id": appointment_id})
    if not appointment:
        raise HTTPException(
            status_code=404, 
            detail="Appointment not found - cannot create message without valid appointment"
        )
    
    return appointment

async def validate_message_sender_authorization(appointment: dict, current_user: dict) -> str:
    """
    Validate that the current user is authorized to send messages for this appointment
    
    Args:
        appointment: The appointment document
        current_user: The current user making the request
        
    Returns:
        str: The sender role ("patient" or "provider")
        
    Raises:
        HTTPException: If user is not authorized to send messages for this appointment
    """
    # Check if user is the patient
    is_patient = appointment['user_id'] == current_user['id']
    is_provider = False
    
    if not is_patient:
        # Check if user is the provider for this appointment
        provider = await db.providers.find_one({
            "id": appointment['provider_id'], 
            "user_id": current_user['id']
        })
        is_provider = provider is not None
    
    if not is_patient and not is_provider:
        raise HTTPException(
            status_code=403, 
            detail="Not authorized to send messages in this appointment - must be patient or provider"
        )
    
    return "patient" if is_patient else "provider"

@api_router.post("/appointments/{appointment_id}/messages")
async def send_message(
    appointment_id: str,
    message_data: MessageCreate,
    current_user: dict = Depends(get_current_user)
):
    """
    Send message in appointment chat
    Requirement 17.4: Ensure each message has exactly one appointment_id and validate appointment exists
    """
    # Validate appointment exists (Requirement 17.4)
    appointment = await validate_message_appointment_association(appointment_id)
    
    # Validate user authorization and get sender role
    sender_role = await validate_message_sender_authorization(appointment, current_user)
    
    # Create message with validated appointment_id (Requirement 17.4)
    message = ChatMessage(
        appointment_id=appointment_id,
        sender_id=current_user['id'],
        sender_role=sender_role,
        message=message_data.message
    )
    
    doc = message.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.chat_messages.insert_one(doc)
    
    await log_audit(current_user['id'], "SEND_MESSAGE", "appointment", appointment_id, {
        "message_length": len(message_data.message),
        "sender_role": sender_role
    })
    
    return message

@api_router.get("/appointments/{appointment_id}/messages")
async def get_messages(
    appointment_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Get all messages for an appointment
    Requirement 17.4: Validate appointment exists before retrieving messages
    """
    # Validate appointment exists (Requirement 17.4)
    appointment = await validate_message_appointment_association(appointment_id)
    
    # Validate user authorization (will raise exception if not authorized)
    await validate_message_sender_authorization(appointment, current_user)
    
    messages = await db.chat_messages.find(
        {"appointment_id": appointment_id},
        {"_id": 0}
    ).sort("created_at", 1).to_list(1000)
    
    for msg in messages:
        if isinstance(msg.get('created_at'), str):
            msg['created_at'] = datetime.fromisoformat(msg['created_at'])
    
    return messages

@api_router.get("/chats/provider")
async def get_provider_chats(current_user: dict = Depends(get_current_user)):
    """Get all chats for provider (appointments with messages)"""
    # Get provider
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    # Get all appointments for this provider
    appointments = await db.appointments.find(
        {"provider_id": provider['id']},
        {"_id": 0}
    ).to_list(1000)
    
    # For each appointment, get message count and last message
    result = []
    for appointment in appointments:
        if isinstance(appointment.get('created_at'), str):
            appointment['created_at'] = datetime.fromisoformat(appointment['created_at'])
        
        messages = await db.chat_messages.find(
            {"appointment_id": appointment['id']},
            {"_id": 0}
        ).sort("created_at", -1).to_list(1)
        
        message_count = await db.chat_messages.count_documents({"appointment_id": appointment['id']})
        
        # Get patient info
        patient = await db.users.find_one({"id": appointment['user_id']}, {"_id": 0, "name": 1, "email": 1, "phone": 1})
        
        last_message = messages[0] if messages else None
        if last_message and isinstance(last_message.get('created_at'), str):
            last_message['created_at'] = datetime.fromisoformat(last_message['created_at'])
        
        result.append({
            "appointment": appointment,
            "patient": patient,
            "message_count": message_count,
            "last_message": last_message
        })
    
    # Sort by last message timestamp
    result.sort(key=lambda x: x['last_message']['created_at'] if x['last_message'] else x['appointment']['created_at'], reverse=True)
    
    return result

# ============ HEALTH ARTICLES ROUTES ============

@api_router.post("/articles")
async def create_article(
    article_data: ArticleCreate,
    current_user: dict = Depends(get_current_user)
):
    """Create health article (Provider/Doctor only)"""
    # Check if user is a provider
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=403, detail="Only healthcare providers can publish articles")
    
    # Create article
    article = Article(
        title=article_data.title,
        summary=article_data.summary,
        content=article_data.content,
        author_id=current_user['id'],
        author_name=provider['name'],
        author_type=provider['service_type'],
        author_specialty=provider.get('specialty'),
        category=article_data.category,
        image_url=article_data.image_url,
        tags=article_data.tags,
        status="pending"
    )
    
    doc = article.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    if doc.get('published_at'):
        doc['published_at'] = doc['published_at'].isoformat()
    
    await db.articles.insert_one(doc)
    
    await log_audit(current_user['id'], "CREATE_ARTICLE", "article", article.id,
                   {"title": article_data.title, "category": article_data.category})
    
    return article

@api_router.get("/articles")
async def get_articles(
    category: Optional[str] = None,
    limit: int = 20,
    skip: int = 0
):
    """Get approved articles (public access)"""
    query = {"status": "approved"}
    if category:
        query['category'] = category
    
    articles = await db.articles.find(
        query,
        {"_id": 0}
    ).sort("published_at", -1).skip(skip).limit(limit).to_list(limit)
    
    for article in articles:
        if isinstance(article.get('created_at'), str):
            article['created_at'] = datetime.fromisoformat(article['created_at'])
        if article.get('published_at') and isinstance(article['published_at'], str):
            article['published_at'] = datetime.fromisoformat(article['published_at'])
    
    return articles

@api_router.get("/articles/{article_id}")
async def get_article(article_id: str):
    """Get single article by ID"""
    article = await db.articles.find_one({"id": article_id, "status": "approved"}, {"_id": 0})
    if not article:
        raise HTTPException(status_code=404, detail="Article not found")
    
    # Increment view count
    await db.articles.update_one(
        {"id": article_id},
        {"$inc": {"views_count": 1}}
    )
    article['views_count'] = article.get('views_count', 0) + 1
    
    if isinstance(article.get('created_at'), str):
        article['created_at'] = datetime.fromisoformat(article['created_at'])
    if article.get('published_at') and isinstance(article['published_at'], str):
        article['published_at'] = datetime.fromisoformat(article['published_at'])
    
    return article

@api_router.get("/articles/my-articles/list")
async def get_my_articles(current_user: dict = Depends(get_current_user)):
    """Get provider's own articles"""
    provider = await db.providers.find_one({"user_id": current_user['id']})
    if not provider:
        raise HTTPException(status_code=403, detail="Only providers can access this")
    
    articles = await db.articles.find(
        {"author_id": current_user['id']},
        {"_id": 0}
    ).sort("created_at", -1).to_list(1000)
    
    for article in articles:
        if isinstance(article.get('created_at'), str):
            article['created_at'] = datetime.fromisoformat(article['created_at'])
        if article.get('published_at') and isinstance(article['published_at'], str):
            article['published_at'] = datetime.fromisoformat(article['published_at'])
    
    return articles

@api_router.get("/admin/pending-articles")
async def get_pending_articles(current_user: dict = Depends(get_current_user)):
    """Get all pending articles for admin approval"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    articles = await db.articles.find(
        {"status": "pending"},
        {"_id": 0}
    ).sort("created_at", -1).to_list(1000)
    
    for article in articles:
        if isinstance(article.get('created_at'), str):
            article['created_at'] = datetime.fromisoformat(article['created_at'])
    
    return articles

@api_router.patch("/admin/articles/{article_id}/approve")
async def approve_article(
    article_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Approve article (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    article = await db.articles.find_one({"id": article_id})
    if not article:
        raise HTTPException(status_code=404, detail="Article not found")
    
    await db.articles.update_one(
        {"id": article_id},
        {"$set": {
            "status": "approved",
            "published_at": datetime.now(timezone.utc).isoformat(),
            "rejection_reason": None
        }}
    )
    
    await log_audit(current_user['id'], "APPROVE_ARTICLE", "article", article_id, {})
    
    return {"message": "Article approved successfully", "article_id": article_id}

@api_router.patch("/admin/articles/{article_id}/reject")
async def reject_article(
    article_id: str,
    reason: str,
    current_user: dict = Depends(get_current_user)
):
    """Reject article with reason (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    if not reason or len(reason.strip()) < 10:
        raise HTTPException(status_code=400, detail="Rejection reason must be at least 10 characters")
    
    article = await db.articles.find_one({"id": article_id})
    if not article:
        raise HTTPException(status_code=404, detail="Article not found")
    
    await db.articles.update_one(
        {"id": article_id},
        {"$set": {
            "status": "rejected",
            "rejection_reason": reason
        }}
    )
    
    await log_audit(current_user['id'], "REJECT_ARTICLE", "article", article_id,
                   {"reason": reason})
    
    return {"message": "Article rejected", "article_id": article_id, "reason": reason}

# ============ PROVIDER SETTINGS ROUTES (with permission middleware) ============

@api_router.patch("/providers/{provider_id}/settings")
async def update_provider_settings(
    provider_id: str,
    settings: dict,
    current_user: dict = Depends(get_current_user)
):
    """
    Update provider settings - Restricted for employees (Requirement 6.6)
    Demonstrates permission checking middleware
    """
    
    # Check if user can access settings
    if not can_access_settings(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access high-level settings")
    
    # Check resource ownership
    has_access = await check_resource_ownership(current_user, 'provider', provider_id)
    if not has_access:
        raise HTTPException(status_code=403, detail="You do not have access to this provider")
    
    # Update settings
    allowed_settings = ['notification_preferences', 'availability_preferences', 'booking_preferences']
    update_data = {k: v for k, v in settings.items() if k in allowed_settings}
    
    if not update_data:
        raise HTTPException(status_code=400, detail="No valid settings provided")
    
    result = await db.providers.update_one(
        {"id": provider_id},
        {"$set": {"settings": update_data}}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    # Log audit
    await log_audit(current_user['id'], "UPDATE_PROVIDER_SETTINGS", "provider", provider_id, 
                   {"settings_updated": list(update_data.keys())})
    
    return {
        "message": "Settings updated successfully",
        "provider_id": provider_id,
        "updated_settings": list(update_data.keys())
    }

@api_router.get("/providers/{provider_id}/financial-summary")
async def get_provider_financial_summary(
    provider_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Get provider financial summary - Restricted for employees (Requirement 6.6)
    Demonstrates financial data access restriction
    """
    
    # Check if user can access financial data
    if not can_access_financial_data(current_user):
        raise HTTPException(status_code=403, detail="Employees cannot access financial data")
    
    # Check resource ownership
    has_access = await check_resource_ownership(current_user, 'provider', provider_id)
    if not has_access:
        raise HTTPException(status_code=403, detail="You do not have access to this provider")
    
    # Get provider
    provider = await db.providers.find_one({"id": provider_id})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider not found")
    
    # Get completed appointments
    completed_appointments = await db.appointments.count_documents({
        "provider_id": provider_id,
        "status": "completed"
    })
    
    # Get revenue from payments
    revenue_pipeline = [
        {
            "$match": {
                "appointment_id": {"$in": [appt['id'] for appt in await db.appointments.find({
                    "provider_id": provider_id,
                    "status": "completed"
                }, {"_id": 0, "id": 1}).to_list(1000)]},
                "status": "completed"
            }
        },
        {
            "$group": {
                "_id": None,
                "total_revenue": {"$sum": "$amount"}
            }
        }
    ]
    
    revenue_result = await db.payments.aggregate(revenue_pipeline).to_list(1)
    total_revenue = revenue_result[0]['total_revenue'] if revenue_result else 0
    
    # Get payout accounts count
    payout_accounts = await db.payout_accounts.count_documents({"provider_id": provider_id})
    
    return {
        "provider_id": provider_id,
        "completed_appointments": completed_appointments,
        "total_revenue": total_revenue,
        "payout_accounts_count": payout_accounts
    }

# ============ EMPLOYEE BASIC OPERATIONS ============

@api_router.post("/appointments/{appointment_id}/check-in")
async def check_in_patient(
    appointment_id: str,
    current_user: dict = Depends(get_current_user)
):
    """Check in patient for appointment - Basic operation allowed for employees (Requirement 6.6)"""
    
    # Employees can perform basic operations like check-in
    if not can_perform_basic_operations(current_user):
        raise HTTPException(status_code=403, detail="Not authorized to perform this operation")
    
    # Get appointment
    appointment = await db.appointments.find_one({"id": appointment_id})
    if not appointment:
        raise HTTPException(status_code=404, detail="Appointment not found")
    
    # Update appointment with check-in status
    await db.appointments.update_one(
        {"id": appointment_id},
        {"$set": {
            "checked_in": True,
            "checked_in_at": datetime.now(timezone.utc).isoformat(),
            "checked_in_by": current_user['id']
        }}
    )
    
    # Log audit
    await log_audit(current_user['id'], "CHECK_IN_PATIENT", "appointment", appointment_id, {})
    
    return {
        "message": "Patient checked in successfully",
        "appointment_id": appointment_id,
        "checked_in_at": datetime.now(timezone.utc).isoformat()
    }

# ============ ROLE-SPECIFIC DASHBOARD ROUTES ============

@api_router.get("/dashboard/patient")
async def get_patient_dashboard(current_user: dict = Depends(get_current_user)):
    """Get patient-specific dashboard data (Requirement 6.1)"""
    if current_user['role'] != 'end_user':
        raise HTTPException(status_code=403, detail="Patient access required")
    
    # Get upcoming appointments
    upcoming_appointments = await db.appointments.find({
        "user_id": current_user['id'],
        "status": {"$in": ["pending", "confirmed"]}
    }, {"_id": 0}).sort("appointment_date", 1).limit(5).to_list(5)
    
    # Convert timestamps
    for appt in upcoming_appointments:
        if isinstance(appt.get('created_at'), str):
            appt['created_at'] = datetime.fromisoformat(appt['created_at'])
    
    # Get recent appointments
    recent_appointments = await db.appointments.find({
        "user_id": current_user['id'],
        "status": {"$in": ["completed", "cancelled"]}
    }, {"_id": 0}).sort("created_at", -1).limit(5).to_list(5)
    
    for appt in recent_appointments:
        if isinstance(appt.get('created_at'), str):
            appt['created_at'] = datetime.fromisoformat(appt['created_at'])
    
    # Get medical records count
    medical_records_count = await db.medical_records.count_documents({
        "$or": [
            {"patient_id": current_user['id']},
            {"shared_with": current_user['id']}
        ]
    })
    
    # Get unread notifications count
    unread_notifications = await db.notifications.count_documents({
        "user_id": current_user['id'],
        "is_read": False
    })
    
    # Get favorite providers (if we track this)
    # For now, get providers from past appointments
    provider_ids = list(set([appt['provider_id'] for appt in recent_appointments if appt.get('provider_id')]))
    providers = []
    if provider_ids:
        providers = await db.providers.find({
            "id": {"$in": provider_ids[:5]}
        }, {"_id": 0, "id": 1, "name": 1, "service_type": 1, "rating": 1}).to_list(5)
    
    return {
        "user": {
            "id": current_user['id'],
            "name": current_user['name'],
            "email": current_user['email'],
            "phone": current_user['phone']
        },
        "upcoming_appointments": upcoming_appointments,
        "recent_appointments": recent_appointments,
        "medical_records_count": medical_records_count,
        "unread_notifications": unread_notifications,
        "recent_providers": providers
    }

@api_router.get("/dashboard/provider")
async def get_provider_dashboard(current_user: dict = Depends(get_current_user)):
    """Get provider-specific dashboard data (Requirement 6.2)"""
    # Check if user is a provider
    provider_roles = ['doctor', 'dentist', 'lab', 'ultrasound', 'other_service']
    if current_user['role'] not in provider_roles:
        raise HTTPException(status_code=403, detail="Provider access required")
    
    # Get provider profile
    provider = await db.providers.find_one({"user_id": current_user['id']}, {"_id": 0})
    if not provider:
        raise HTTPException(status_code=404, detail="Provider profile not found")
    
    if isinstance(provider.get('created_at'), str):
        provider['created_at'] = datetime.fromisoformat(provider['created_at'])
    
    # Get today's appointments
    today = datetime.now(timezone.utc).strftime("%Y-%m-%d")
    todays_appointments = await db.appointments.find({
        "provider_id": provider['id'],
        "appointment_date": today,
        "status": {"$in": ["pending", "confirmed"]}
    }, {"_id": 0}).sort("appointment_time", 1).to_list(100)
    
    for appt in todays_appointments:
        if isinstance(appt.get('created_at'), str):
            appt['created_at'] = datetime.fromisoformat(appt['created_at'])
    
    # Get upcoming appointments (next 7 days)
    upcoming_appointments = await db.appointments.find({
        "provider_id": provider['id'],
        "status": {"$in": ["pending", "confirmed"]}
    }, {"_id": 0}).sort("appointment_date", 1).limit(10).to_list(10)
    
    for appt in upcoming_appointments:
        if isinstance(appt.get('created_at'), str):
            appt['created_at'] = datetime.fromisoformat(appt['created_at'])
    
    # Get appointment statistics
    total_appointments = await db.appointments.count_documents({"provider_id": provider['id']})
    pending_appointments = await db.appointments.count_documents({
        "provider_id": provider['id'],
        "status": "pending"
    })
    completed_appointments = await db.appointments.count_documents({
        "provider_id": provider['id'],
        "status": "completed"
    })
    
    # Get recent reviews
    recent_reviews = await db.reviews.find({
        "provider_id": provider['id']
    }, {"_id": 0}).sort("created_at", -1).limit(5).to_list(5)
    
    for review in recent_reviews:
        if isinstance(review.get('created_at'), str):
            review['created_at'] = datetime.fromisoformat(review['created_at'])
    
    # Get revenue (if payment data exists)
    # Calculate from completed appointments with payment info
    revenue_pipeline = [
        {
            "$match": {
                "appointment_id": {"$in": [appt['id'] for appt in await db.appointments.find({
                    "provider_id": provider['id'],
                    "status": "completed"
                }, {"_id": 0, "id": 1}).to_list(1000)]},
                "status": "completed"
            }
        },
        {
            "$group": {
                "_id": None,
                "total_revenue": {"$sum": "$amount"}
            }
        }
    ]
    
    revenue_result = await db.payments.aggregate(revenue_pipeline).to_list(1)
    total_revenue = revenue_result[0]['total_revenue'] if revenue_result else 0
    
    return {
        "provider": provider,
        "todays_appointments": todays_appointments,
        "upcoming_appointments": upcoming_appointments,
        "statistics": {
            "total_appointments": total_appointments,
            "pending_appointments": pending_appointments,
            "completed_appointments": completed_appointments,
            "total_revenue": total_revenue,
            "rating": provider.get('rating', 0.0)
        },
        "recent_reviews": recent_reviews
    }

@api_router.get("/dashboard/hospital")
async def get_hospital_dashboard(current_user: dict = Depends(get_current_user)):
    """Get hospital-specific dashboard data (Requirement 6.4)"""
    if current_user['role'] != 'hospital':
        raise HTTPException(status_code=403, detail="Hospital access required")
    
    # Get hospital profile
    hospital = await db.hospitals.find_one({"user_id": current_user['id']}, {"_id": 0})
    if not hospital:
        raise HTTPException(status_code=404, detail="Hospital profile not found")
    
    if isinstance(hospital.get('created_at'), str):
        hospital['created_at'] = datetime.fromisoformat(hospital['created_at'])
    
    # Get all internal providers (Case 1: Hospital-integrated services)
    internal_providers = await db.providers.find({
        "parent_hospital_id": hospital['id']
    }, {"_id": 0}).to_list(1000)
    
    for provider in internal_providers:
        if isinstance(provider.get('created_at'), str):
            provider['created_at'] = datetime.fromisoformat(provider['created_at'])
    
    # Get provider IDs for appointment queries
    provider_ids = [p['id'] for p in internal_providers]
    
    # Get all appointments for hospital's internal services (Requirement 2.5)
    total_appointments = await db.appointments.count_documents({
        "hospital_id": hospital['id']
    })
    
    # Get today's appointments across all internal services
    today = datetime.now(timezone.utc).strftime("%Y-%m-%d")
    todays_appointments = await db.appointments.find({
        "hospital_id": hospital['id'],
        "appointment_date": today,
        "status": {"$in": ["pending", "confirmed"]}
    }, {"_id": 0}).sort("appointment_time", 1).to_list(100)
    
    for appt in todays_appointments:
        if isinstance(appt.get('created_at'), str):
            appt['created_at'] = datetime.fromisoformat(appt['created_at'])
    
    # Get pending staff approvals
    pending_providers = await db.providers.find({
        "parent_hospital_id": hospital['id'],
        "status": "pending"
    }, {"_id": 0}).to_list(100)
    
    for provider in pending_providers:
        if isinstance(provider.get('created_at'), str):
            provider['created_at'] = datetime.fromisoformat(provider['created_at'])
    
    # Get appointment statistics by status
    appointment_stats = {}
    for status in ["pending", "confirmed", "completed", "cancelled"]:
        count = await db.appointments.count_documents({
            "hospital_id": hospital['id'],
            "status": status
        })
        appointment_stats[status] = count
    
    # Get revenue across all services
    revenue_pipeline = [
        {
            "$match": {
                "appointment_id": {"$in": [appt['id'] for appt in await db.appointments.find({
                    "hospital_id": hospital['id'],
                    "status": "completed"
                }, {"_id": 0, "id": 1}).to_list(1000)]},
                "status": "completed"
            }
        },
        {
            "$group": {
                "_id": None,
                "total_revenue": {"$sum": "$amount"}
            }
        }
    ]
    
    revenue_result = await db.payments.aggregate(revenue_pipeline).to_list(1)
    total_revenue = revenue_result[0]['total_revenue'] if revenue_result else 0
    
    return {
        "hospital": hospital,
        "internal_providers": internal_providers,
        "internal_providers_count": len(internal_providers),
        "pending_staff_approvals": pending_providers,
        "todays_appointments": todays_appointments,
        "statistics": {
            "total_appointments": total_appointments,
            "appointment_by_status": appointment_stats,
            "total_revenue": total_revenue
        }
    }

@api_router.get("/dashboard/admin")
async def get_admin_dashboard(current_user: dict = Depends(get_current_user)):
    """Get admin-specific dashboard data (Requirement 6.5)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    # Get platform-wide statistics
    total_users = await db.users.count_documents({})
    total_providers = await db.providers.count_documents({})
    total_hospitals = await db.hospitals.count_documents({})
    total_appointments = await db.appointments.count_documents({})
    
    # Get pending approvals
    pending_providers = await db.providers.count_documents({"status": "pending"})
    pending_kyc_documents = await db.documents.count_documents({"status": "pending"})
    pending_articles = await db.articles.count_documents({"status": "pending"})
    
    # Get recent registrations (last 7 days)
    seven_days_ago = (datetime.now(timezone.utc) - timedelta(days=7)).isoformat()
    recent_users = await db.users.count_documents({
        "created_at": {"$gte": seven_days_ago}
    })
    recent_providers = await db.providers.count_documents({
        "created_at": {"$gte": seven_days_ago}
    })
    
    # Get pending provider list
    pending_provider_list = await db.providers.find({
        "status": "pending"
    }, {"_id": 0}).sort("created_at", -1).limit(10).to_list(10)
    
    for provider in pending_provider_list:
        if isinstance(provider.get('created_at'), str):
            provider['created_at'] = datetime.fromisoformat(provider['created_at'])
    
    # Get pending KYC documents
    pending_kyc_list = await db.documents.find({
        "status": "pending"
    }, {"_id": 0}).sort("created_at", -1).limit(10).to_list(10)
    
    for doc in pending_kyc_list:
        if isinstance(doc.get('created_at'), str):
            doc['created_at'] = datetime.fromisoformat(doc['created_at'])
    
    # Get recent audit logs
    recent_audit_logs = await db.audit_logs.find(
        {},
        {"_id": 0}
    ).sort("timestamp", -1).limit(20).to_list(20)
    
    # Get user distribution by role
    user_roles_pipeline = [
        {
            "$group": {
                "_id": "$role",
                "count": {"$sum": 1}
            }
        }
    ]
    user_roles = await db.users.aggregate(user_roles_pipeline).to_list(100)
    user_distribution = {role['_id']: role['count'] for role in user_roles}
    
    # Get appointment statistics
    appointment_stats = {}
    for status in ["pending", "confirmed", "completed", "cancelled"]:
        count = await db.appointments.count_documents({"status": status})
        appointment_stats[status] = count
    
    return {
        "platform_statistics": {
            "total_users": total_users,
            "total_providers": total_providers,
            "total_hospitals": total_hospitals,
            "total_appointments": total_appointments,
            "user_distribution": user_distribution,
            "appointment_by_status": appointment_stats
        },
        "pending_approvals": {
            "providers": pending_providers,
            "kyc_documents": pending_kyc_documents,
            "articles": pending_articles
        },
        "recent_activity": {
            "new_users_7days": recent_users,
            "new_providers_7days": recent_providers
        },
        "pending_provider_list": pending_provider_list,
        "pending_kyc_list": pending_kyc_list,
        "recent_audit_logs": recent_audit_logs
    }

# ============ COMING SOON SERVICES ROUTES ============

@api_router.post("/coming-soon-services", response_model=ComingSoonService)
async def create_coming_soon_service(
    service_data: ComingSoonServiceCreate, 
    current_user: dict = Depends(require_roles(['admin']))
):
    """
    Create a new coming soon service (admin only)
    Requirements: 35.1, 35.4
    """
    service_obj = ComingSoonService(**service_data.model_dump())
    await db.coming_soon_services.insert_one(service_obj.model_dump())
    return service_obj

@api_router.get("/coming-soon-services", response_model=List[ComingSoonService])
async def get_coming_soon_services():
    """
    Get all coming soon services (public endpoint)
    Requirements: 35.1
    """
    services = await db.coming_soon_services.find(
        {"is_active": False},
        {"_id": 0}
    ).to_list(1000)
    
    # Convert datetime strings if needed
    for service in services:
        if isinstance(service.get('created_at'), str):
            service['created_at'] = datetime.fromisoformat(service['created_at'])
        if isinstance(service.get('updated_at'), str):
            service['updated_at'] = datetime.fromisoformat(service['updated_at'])
    
    return [ComingSoonService(**service) for service in services]

@api_router.get("/coming-soon-services/{service_id}", response_model=ComingSoonService)
async def get_coming_soon_service(service_id: str):
    """
    Get a specific coming soon service by ID (public endpoint)
    """
    service = await db.coming_soon_services.find_one({"id": service_id}, {"_id": 0})
    if not service:
        raise HTTPException(status_code=404, detail="Coming soon service not found")
    
    # Convert datetime strings if needed
    if isinstance(service.get('created_at'), str):
        service['created_at'] = datetime.fromisoformat(service['created_at'])
    if isinstance(service.get('updated_at'), str):
        service['updated_at'] = datetime.fromisoformat(service['updated_at'])
    
    return ComingSoonService(**service)

@api_router.patch("/coming-soon-services/{service_id}", response_model=ComingSoonService)
async def update_coming_soon_service(
    service_id: str,
    service_data: ComingSoonServiceUpdate,
    current_user: dict = Depends(require_roles(['admin']))
):
    """
    Update a coming soon service (admin only)
    Requirements: 35.4
    """
    # Check if service exists
    existing_service = await db.coming_soon_services.find_one({"id": service_id}, {"_id": 0})
    if not existing_service:
        raise HTTPException(status_code=404, detail="Coming soon service not found")
    
    # Prepare update data (only include non-None fields)
    update_data = {k: v for k, v in service_data.model_dump().items() if v is not None}
    update_data['updated_at'] = datetime.now(timezone.utc)
    
    # Update the service
    await db.coming_soon_services.update_one(
        {"id": service_id},
        {"$set": update_data}
    )
    
    # Fetch and return updated service
    updated_service = await db.coming_soon_services.find_one({"id": service_id}, {"_id": 0})
    
    # Convert datetime strings if needed
    if isinstance(updated_service.get('created_at'), str):
        updated_service['created_at'] = datetime.fromisoformat(updated_service['created_at'])
    if isinstance(updated_service.get('updated_at'), str):
        updated_service['updated_at'] = datetime.fromisoformat(updated_service['updated_at'])
    
    return ComingSoonService(**updated_service)

@api_router.delete("/coming-soon-services/{service_id}")
async def delete_coming_soon_service(
    service_id: str,
    current_user: dict = Depends(require_roles(['admin']))
):
    """
    Delete a coming soon service (admin only)
    Requirements: 35.4
    """
    result = await db.coming_soon_services.delete_one({"id": service_id})
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Coming soon service not found")
    
    # Also delete any associated service interests
    await db.service_interests.delete_many({"service_id": service_id})
    
    return {"message": "Coming soon service deleted successfully"}

@api_router.post("/coming-soon-services/{service_id}/activate")
async def activate_coming_soon_service(
    service_id: str,
    current_user: dict = Depends(require_roles(['admin']))
):
    """
    Activate a coming soon service - moves it from coming soon to active status
    Requirements: 35.2, 35.3
    """
    # Check if service exists
    service = await db.coming_soon_services.find_one({"id": service_id}, {"_id": 0})
    if not service:
        raise HTTPException(status_code=404, detail="Coming soon service not found")
    
    if service.get('is_active'):
        raise HTTPException(status_code=400, detail="Service is already active")
    
    # Update service to active status
    await db.coming_soon_services.update_one(
        {"id": service_id},
        {"$set": {
            "is_active": True,
            "updated_at": datetime.now(timezone.utc)
        }}
    )
    
    # Get all users who expressed interest in this service (Requirement 35.3)
    interested_users = await db.service_interests.find(
        {"service_id": service_id, "notified": False},
        {"_id": 0}
    ).to_list(10000)
    
    # Send notifications to all interested users
    for interest in interested_users:
        # Create notification
        notification = Notification(
            user_id=interest['user_id'],
            title=f"🎉 {service['name']} is now live!",
            message=f"Great news! {service['name']} is now available. Start using it today!",
            type="success",
            link=f"/services/{service_id}"
        )
        await db.notifications.insert_one(notification.model_dump())
        
        # Mark user as notified
        await db.service_interests.update_one(
            {"id": interest['id']},
            {"$set": {"notified": True}}
        )
    
    return {
        "message": "Service activated successfully",
        "service_id": service_id,
        "notifications_sent": len(interested_users)
    }

# ============ SERVICE INTEREST ROUTES ============

@api_router.post("/coming-soon-services/{service_id}/notify-me")
async def express_interest_in_service(
    service_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Allow users to express interest in a coming soon service
    Requirements: 21.3, 35.5
    """
    # Check if service exists
    service = await db.coming_soon_services.find_one({"id": service_id}, {"_id": 0})
    if not service:
        raise HTTPException(status_code=404, detail="Coming soon service not found")
    
    # Check if service is already active
    if service.get('is_active'):
        raise HTTPException(status_code=400, detail="Service is already active")
    
    # Check if user already expressed interest
    existing_interest = await db.service_interests.find_one({
        "user_id": current_user['id'],
        "service_id": service_id
    })
    
    if existing_interest:
        return {
            "message": "You are already subscribed for notifications",
            "interest_id": existing_interest['id']
        }
    
    # Create service interest record
    interest = ServiceInterest(
        user_id=current_user['id'],
        service_id=service_id
    )
    await db.service_interests.insert_one(interest.model_dump())
    
    return {
        "message": "Successfully subscribed for launch notifications",
        "interest_id": interest.id,
        "service_name": service['name']
    }

@api_router.get("/service-interests/user")
async def get_user_service_interests(current_user: dict = Depends(get_current_user)):
    """
    Get all services the current user has expressed interest in
    """
    interests = await db.service_interests.find(
        {"user_id": current_user['id']},
        {"_id": 0}
    ).to_list(1000)
    
    # Enrich with service details
    enriched_interests = []
    for interest in interests:
        service = await db.coming_soon_services.find_one(
            {"id": interest['service_id']},
            {"_id": 0}
        )
        if service:
            enriched_interests.append({
                **interest,
                "service": service
            })
    
    return enriched_interests

@api_router.delete("/service-interests/{interest_id}")
async def remove_service_interest(
    interest_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Remove user's interest in a coming soon service
    """
    # Check if interest exists and belongs to user
    interest = await db.service_interests.find_one({"id": interest_id}, {"_id": 0})
    if not interest:
        raise HTTPException(status_code=404, detail="Interest record not found")
    
    if interest['user_id'] != current_user['id']:
        raise HTTPException(status_code=403, detail="Not authorized to delete this interest")
    
    # Delete the interest
    await db.service_interests.delete_one({"id": interest_id})
    
    return {"message": "Interest removed successfully"}

@api_router.get("/coming-soon-services/{service_id}/interest-count")
async def get_service_interest_count(
    service_id: str,
    current_user: dict = Depends(require_roles(['admin']))
):
    """
    Get the count of users interested in a coming soon service (admin only)
    Requirements: 35.5
    """
    count = await db.service_interests.count_documents({"service_id": service_id})
    
    return {
        "service_id": service_id,
        "interest_count": count
    }

# ============ ROOT ROUTES ============

@api_router.get("/")
async def root():
    return {"message": "HealthRadar API", "version": "1.0"}

# ============================================================
# SMS & OTP ENDPOINTS
# ============================================================

# OTP storage (use Redis in production)
otp_storage = {}

@api_router.post("/sms/send-otp")
async def send_otp_endpoint(phone: str):
    """Send OTP to phone number"""
    try:
        # Generate 6-digit OTP
        otp = str(random.randint(100000, 999999))
        
        # Store OTP with expiration (5 minutes)
        otp_storage[phone] = {
            'otp': otp,
            'expires_at': datetime.now(timezone.utc) + timedelta(minutes=5)
        }
        
        # Send OTP via SMS
        result = await sms_service.send_otp(phone, otp)
        
        if result['success']:
            return {
                "success": True,
                "message": "OTP sent successfully",
                "expires_in": 300  # 5 minutes
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to send OTP: {str(e)}")

@api_router.post("/sms/verify-otp")
async def verify_otp_endpoint(phone: str, otp: str):
    """Verify OTP"""
    try:
        if phone not in otp_storage:
            raise HTTPException(status_code=400, detail="OTP not found or expired")
        
        stored_data = otp_storage[phone]
        
        # Check expiration
        if datetime.now(timezone.utc) > stored_data['expires_at']:
            del otp_storage[phone]
            raise HTTPException(status_code=400, detail="OTP expired")
        
        # Verify OTP
        if stored_data['otp'] == otp:
            del otp_storage[phone]
            return {
                "success": True,
                "message": "OTP verified successfully"
            }
        else:
            raise HTTPException(status_code=400, detail="Invalid OTP")
    
    except HTTPException:
        raise
    except Exception as e:
        raise HTTPException(status_code=400, detail=str(e))

@api_router.post("/sms/resend-otp")
async def resend_otp_endpoint(phone: str):
    """Resend OTP"""
    # Clear old OTP and send new one
    if phone in otp_storage:
        del otp_storage[phone]
    
    return await send_otp_endpoint(phone)

# ============================================================
# FILE UPLOAD ENDPOINTS (Cloudinary)
# ============================================================

@api_router.post("/upload/cloudinary")
async def upload_file_cloudinary(
    file: UploadFile = File(...),
    folder: str = "healthradar"
):
    """Upload file to Cloudinary"""
    try:
        result = await cloudinary_service.upload_file(file, folder)
        
        if result['success']:
            return {
                "success": True,
                "url": result['url'],
                "public_id": result['public_id'],
                "message": "File uploaded successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Upload failed: {str(e)}")

@api_router.delete("/upload/cloudinary/{public_id:path}")
async def delete_file_cloudinary(public_id: str):
    """Delete file from Cloudinary"""
    try:
        result = await cloudinary_service.delete_file(public_id)
        
        if result['success']:
            return {
                "success": True,
                "message": "File deleted successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Delete failed: {str(e)}")

# ============================================================
# IMAGEKIT UPLOAD ENDPOINTS
# ============================================================

@api_router.post("/upload/imagekit")
async def upload_file_imagekit(
    file: UploadFile = File(...),
    folder: str = "healthradar"
):
    """Upload file to ImageKit"""
    try:
        result = await imagekit_service.upload_file(file, folder)
        
        if result['success']:
            return {
                "success": True,
                "url": result['url'],
                "file_id": result['file_id'],
                "name": result['name'],
                "thumbnail_url": result.get('thumbnail_url'),
                "file_type": result['file_type'],
                "size": result['size'],
                "message": "File uploaded successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Upload failed: {str(e)}")

@api_router.delete("/upload/imagekit/{file_id}")
async def delete_file_imagekit(file_id: str):
    """Delete file from ImageKit"""
    try:
        result = imagekit_service.delete_file(file_id)
        
        if result['success']:
            return {
                "success": True,
                "message": "File deleted successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Delete failed: {str(e)}")

@api_router.get("/upload/imagekit/{file_id}")
async def get_file_details_imagekit(file_id: str):
    """Get file details from ImageKit"""
    try:
        result = imagekit_service.get_file_details(file_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=404, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to get file details: {str(e)}")

@api_router.get("/upload/imagekit/list/{folder}")
async def list_files_imagekit(folder: str = None, limit: int = 100):
    """List files from ImageKit folder"""
    try:
        result = imagekit_service.list_files(folder, limit)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to list files: {str(e)}")

# ============================================================
# APPWRITE ENDPOINTS (Database, Storage, Users)
# ============================================================

# Database Operations
@api_router.post("/appwrite/database/{collection_id}/documents")
async def create_appwrite_document(collection_id: str, data: dict):
    """Create document in Appwrite database"""
    try:
        result = await appwrite_service.create_document(collection_id, data)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to create document: {str(e)}")

@api_router.get("/appwrite/database/{collection_id}/documents/{document_id}")
async def get_appwrite_document(collection_id: str, document_id: str):
    """Get document from Appwrite database"""
    try:
        result = await appwrite_service.get_document(collection_id, document_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=404, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to get document: {str(e)}")

@api_router.get("/appwrite/database/{collection_id}/documents")
async def list_appwrite_documents(collection_id: str, limit: int = 25):
    """List documents from Appwrite database"""
    try:
        result = await appwrite_service.list_documents(collection_id, limit=limit)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to list documents: {str(e)}")

@api_router.put("/appwrite/database/{collection_id}/documents/{document_id}")
async def update_appwrite_document(collection_id: str, document_id: str, data: dict):
    """Update document in Appwrite database"""
    try:
        result = await appwrite_service.update_document(collection_id, document_id, data)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to update document: {str(e)}")

@api_router.delete("/appwrite/database/{collection_id}/documents/{document_id}")
async def delete_appwrite_document(collection_id: str, document_id: str):
    """Delete document from Appwrite database"""
    try:
        result = await appwrite_service.delete_document(collection_id, document_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to delete document: {str(e)}")

# Storage Operations
@api_router.post("/appwrite/storage/{bucket_id}/files")
async def upload_appwrite_file(bucket_id: str, file: UploadFile = File(...)):
    """Upload file to Appwrite storage"""
    try:
        result = await appwrite_service.upload_file(file, bucket_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to upload file: {str(e)}")

@api_router.get("/appwrite/storage/{bucket_id}/files/{file_id}")
async def get_appwrite_file(bucket_id: str, file_id: str):
    """Get file from Appwrite storage"""
    try:
        result = await appwrite_service.get_file(bucket_id, file_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=404, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to get file: {str(e)}")

@api_router.delete("/appwrite/storage/{bucket_id}/files/{file_id}")
async def delete_appwrite_file(bucket_id: str, file_id: str):
    """Delete file from Appwrite storage"""
    try:
        result = await appwrite_service.delete_file(bucket_id, file_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to delete file: {str(e)}")

@api_router.get("/appwrite/storage/{bucket_id}/files")
async def list_appwrite_files(bucket_id: str, limit: int = 25):
    """List files from Appwrite storage"""
    try:
        result = await appwrite_service.list_files(bucket_id, limit)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to list files: {str(e)}")

# User Operations
@api_router.post("/appwrite/users")
async def create_appwrite_user(email: str, password: str, name: str):
    """Create user in Appwrite"""
    try:
        result = await appwrite_service.create_user(email, password, name)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to create user: {str(e)}")

@api_router.get("/appwrite/users/{user_id}")
async def get_appwrite_user(user_id: str):
    """Get user from Appwrite"""
    try:
        result = await appwrite_service.get_user(user_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=404, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to get user: {str(e)}")

@api_router.get("/appwrite/users")
async def list_appwrite_users(limit: int = 25):
    """List users from Appwrite"""
    try:
        result = await appwrite_service.list_users(limit)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to list users: {str(e)}")

@api_router.delete("/appwrite/users/{user_id}")
async def delete_appwrite_user(user_id: str):
    """Delete user from Appwrite"""
    try:
        result = await appwrite_service.delete_user(user_id)
        
        if result['success']:
            return result
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Failed to delete user: {str(e)}")

# ============================================================
# LOCATION & MAPPING ENDPOINTS
# ============================================================

@api_router.get("/location/geocode")
async def geocode_location(address: str):
    """Convert address to coordinates using Google Maps API"""
    try:
        import httpx
        
        api_key = os.getenv('GOOGLE_MAPS_API_KEY', 'AIzaSyB04_I8Ods-rQBXR-gx0HdLTq5xVGCp4WY')
        url = f"https://maps.googleapis.com/maps/api/geocode/json?address={address}&key={api_key}"
        
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.get(url)
            data = response.json()
            
            if data.get('status') == 'OK' and len(data.get('results', [])) > 0:
                result = data['results'][0]
                location = result['geometry']['location']
                
                return {
                    "success": True,
                    "latitude": location['lat'],
                    "longitude": location['lng'],
                    "formatted_address": result['formatted_address']
                }
            else:
                raise HTTPException(status_code=404, detail="Location not found")
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Geocoding failed: {str(e)}")

@api_router.get("/location/reverse-geocode")
async def reverse_geocode_location(lat: float, lng: float):
    """Convert coordinates to address using Google Maps API"""
    try:
        import httpx
        
        api_key = os.getenv('GOOGLE_MAPS_API_KEY', 'AIzaSyB04_I8Ods-rQBXR-gx0HdLTq5xVGCp4WY')
        url = f"https://maps.googleapis.com/maps/api/geocode/json?latlng={lat},{lng}&key={api_key}"
        
        async with httpx.AsyncClient(timeout=10.0) as client:
            response = await client.get(url)
            data = response.json()
            
            if data.get('status') == 'OK' and len(data.get('results', [])) > 0:
                result = data['results'][0]
                
                return {
                    "success": True,
                    "address": result['formatted_address'],
                    "components": result.get('address_components', [])
                }
            else:
                raise HTTPException(status_code=404, detail="Address not found")
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Reverse geocoding failed: {str(e)}")

@api_router.get("/providers/nearby")
async def get_nearby_providers(
    lat: float,
    lng: float,
    radius_km: float = 10,
    service_type: Optional[str] = None
):
    """Get providers within specified radius"""
    try:
        import math
        
        def calculate_distance(lat1, lon1, lat2, lon2):
            """Calculate distance between two points using Haversine formula"""
            R = 6371  # Earth's radius in kilometers
            
            lat1_rad = math.radians(lat1)
            lat2_rad = math.radians(lat2)
            delta_lat = math.radians(lat2 - lat1)
            delta_lon = math.radians(lon2 - lon1)
            
            a = math.sin(delta_lat/2)**2 + math.cos(lat1_rad) * math.cos(lat2_rad) * math.sin(delta_lon/2)**2
            c = 2 * math.atan2(math.sqrt(a), math.sqrt(1-a))
            
            return R * c
        
        # Build query
        query = {"status": "approved"}
        if service_type:
            query["service_type"] = service_type
        
        providers = await db.providers.find(query).to_list(1000)
        
        nearby_providers = []
        for provider in providers:
            if 'latitude' in provider and 'longitude' in provider:
                distance = calculate_distance(
                    lat, lng,
                    provider['latitude'], provider['longitude']
                )
                
                if distance <= radius_km:
                    provider['distance_km'] = round(distance, 2)
                    provider['_id'] = str(provider['_id'])
                    nearby_providers.append(provider)
        
        # Sort by distance
        nearby_providers.sort(key=lambda x: x['distance_km'])
        
        return {
            "success": True,
            "providers": nearby_providers,
            "count": len(nearby_providers)
        }
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Search failed: {str(e)}")

# ============================================================
# VIDEO CONSULTATION ENDPOINTS
# ============================================================

@api_router.post("/video/create-room")
async def create_video_room(appointment_id: str = Form(...)):
    """Create video consultation room using Jitsi Meet"""
    try:
        # Generate unique room name
        room_name = f"healthradar_{appointment_id}_{uuid.uuid4().hex[:8]}"
        
        # Store room info in database
        room_data = {
            "room_name": room_name,
            "appointment_id": appointment_id,
            "created_at": datetime.now(timezone.utc),
            "status": "active",
            "jitsi_url": f"https://meet.jit.si/{room_name}"
        }
        
        await db.video_rooms.insert_one(room_data)
        
        return {
            "success": True,
            "room_name": room_name,
            "jitsi_url": room_data['jitsi_url'],
            "message": "Video room created successfully"
        }
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Room creation failed: {str(e)}")

# ============================================================
# ADDITIONAL ADMIN ENDPOINTS
# ============================================================

@api_router.get("/admin/appointments")
async def get_all_appointments_admin(current_user: dict = Depends(get_current_user)):
    """Get all appointments for admin dashboard"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        appointments = await db.appointments.find({}, {"_id": 0}).sort("created_at", -1).to_list(1000)
        
        # Enrich with user and provider details
        for appt in appointments:
            if isinstance(appt.get('created_at'), str):
                appt['created_at'] = datetime.fromisoformat(appt['created_at'])
            
            # Get patient info
            user = await db.users.find_one({"id": appt.get('user_id')}, {"_id": 0, "password": 0})
            if user:
                appt['patient_name'] = user.get('name')
                appt['patient_email'] = user.get('email')
            
            # Get provider info
            provider = await db.providers.find_one({"id": appt.get('provider_id')}, {"_id": 0})
            if provider:
                appt['provider_name'] = provider.get('name')
                appt['provider_specialty'] = provider.get('specialty')
        
        return appointments
    except Exception as e:
        logging.error(f"Error fetching admin appointments: {e}")
        return []

@api_router.get("/admin/hospitals")
async def get_all_hospitals_admin(current_user: dict = Depends(get_current_user)):
    """Get all hospitals for admin"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        hospitals = await db.hospitals.find({}, {"_id": 0}).to_list(1000)
        
        for h in hospitals:
            if isinstance(h.get('created_at'), str):
                h['created_at'] = datetime.fromisoformat(h['created_at'])
            
            # Count providers in this hospital
            provider_count = await db.providers.count_documents({"parent_hospital_id": h['id']})
            h['provider_count'] = provider_count
        
        return hospitals
    except Exception as e:
        logging.error(f"Error fetching hospitals: {e}")
        return []

@api_router.patch("/admin/hospitals/{hospital_id}/verify")
async def verify_hospital(hospital_id: str, current_user: dict = Depends(get_current_user)):
    """Verify/approve hospital"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    result = await db.hospitals.update_one(
        {"id": hospital_id},
        {"$set": {"verified": True}}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Hospital not found")
    
    return {"message": "Hospital verified successfully"}

@api_router.patch("/admin/hospitals/{hospital_id}/unverify")
async def unverify_hospital(hospital_id: str, current_user: dict = Depends(get_current_user)):
    """Revoke hospital verification"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    result = await db.hospitals.update_one({"id": hospital_id}, {"$set": {"verified": False}})
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Hospital not found")
    await log_audit(user_id=current_user['id'], action="admin_unverify_hospital", resource_type="hospital", resource_id=hospital_id, details={})
    return {"message": "Hospital unverified successfully"}

@api_router.get("/admin/analytics/overview")
async def get_analytics_overview(current_user: dict = Depends(get_current_user)):
    """Get analytics overview data"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        # User growth over time
        users = await db.users.find({}, {"_id": 0, "created_at": 1}).to_list(10000)
        user_growth = {}
        for user in users:
            created = user.get('created_at')
            if isinstance(created, str):
                month = created[:7]  # YYYY-MM
                user_growth[month] = user_growth.get(month, 0) + 1
        
        # Appointment trends
        appointments = await db.appointments.find({}, {"_id": 0, "created_at": 1, "status": 1}).to_list(10000)
        appt_by_status = {}
        for appt in appointments:
            status = appt.get('status', 'unknown')
            appt_by_status[status] = appt_by_status.get(status, 0) + 1
        
        # Revenue data (from payments)
        payments = await db.payments.find({"status": "completed"}, {"_id": 0, "amount": 1}).to_list(10000)
        total_revenue = sum(p.get('amount', 0) for p in payments)
        
        return {
            "user_growth": user_growth,
            "appointment_by_status": appt_by_status,
            "total_revenue": total_revenue,
            "total_payments": len(payments)
        }
    except Exception as e:
        logging.error(f"Error fetching analytics: {e}")
        return {}

@api_router.get("/admin/refunds")
async def get_all_refunds(current_user: dict = Depends(get_current_user)):
    """Get all refund requests"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    try:
        refunds = await db.refunds.find({}, {"_id": 0}).sort("created_at", -1).to_list(1000)
        
        # Enrich with user and appointment details
        for refund in refunds:
            if isinstance(refund.get('created_at'), str):
                refund['created_at'] = datetime.fromisoformat(refund['created_at'])
            
            # Get appointment
            appt = await db.appointments.find_one({"id": refund.get('appointment_id')}, {"_id": 0})
            if appt:
                refund['appointment_date'] = appt.get('appointment_date')
                
                # Get patient
                user = await db.users.find_one({"id": appt.get('user_id')}, {"_id": 0, "password": 0})
                if user:
                    refund['patient_name'] = user.get('name')
        
        return refunds
    except Exception as e:
        logging.error(f"Error fetching refunds: {e}")
        return []

@api_router.patch("/admin/refunds/{refund_id}/approve")
async def approve_refund(refund_id: str, current_user: dict = Depends(get_current_user)):
    """Approve refund request"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    result = await db.refunds.update_one(
        {"id": refund_id},
        {"$set": {
            "status": "approved",
            "approved_by": current_user['id'],
            "processed_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Refund not found")
    
    return {"message": "Refund approved successfully"}

@api_router.patch("/admin/refunds/{refund_id}/reject")
async def reject_refund(refund_id: str, reason: str, current_user: dict = Depends(get_current_user)):
    """Reject refund request"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    result = await db.refunds.update_one(
        {"id": refund_id},
        {"$set": {
            "status": "rejected",
            "approved_by": current_user['id'],
            "rejection_reason": reason,
            "processed_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Refund not found")
    
    return {"message": "Refund rejected"}

# ============================================================
# SUPPORT TICKETS ENDPOINTS
# ============================================================

@api_router.get("/admin/support-tickets")
async def get_support_tickets(current_user: dict = Depends(get_current_user)):
    """Get all support tickets (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    tickets = []
    async for ticket in db.support_tickets.find().sort("created_at", -1):
        # Get user details
        user = await db.users.find_one({"id": ticket.get('user_id')})
        ticket['user_name'] = user.get('name', 'Unknown') if user else 'Unknown'
        ticket['user_email'] = user.get('email', 'Unknown') if user else 'Unknown'
        ticket['_id'] = str(ticket['_id'])
        tickets.append(ticket)
    
    return {"tickets": tickets}

@api_router.get("/admin/support-tickets/{ticket_id}")
async def get_support_ticket(ticket_id: str, current_user: dict = Depends(get_current_user)):
    """Get single support ticket details"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    ticket = await db.support_tickets.find_one({"id": ticket_id})
    if not ticket:
        raise HTTPException(status_code=404, detail="Ticket not found")
    
    # Get user details
    user = await db.users.find_one({"id": ticket.get('user_id')})
    ticket['user_name'] = user.get('name', 'Unknown') if user else 'Unknown'
    ticket['user_email'] = user.get('email', 'Unknown') if user else 'Unknown'
    ticket['_id'] = str(ticket['_id'])
    
    return {"ticket": ticket}

@api_router.patch("/admin/support-tickets/{ticket_id}/status")
async def update_ticket_status(
    ticket_id: str,
    status: str,
    current_user: dict = Depends(get_current_user)
):
    """Update support ticket status"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    valid_statuses = ['open', 'in_progress', 'resolved', 'closed']
    if status not in valid_statuses:
        raise HTTPException(status_code=400, detail=f"Invalid status. Must be one of: {valid_statuses}")
    
    result = await db.support_tickets.update_one(
        {"id": ticket_id},
        {"$set": {
            "status": status,
            "updated_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Ticket not found")
    
    return {"message": f"Ticket status updated to {status}"}

@api_router.patch("/admin/support-tickets/{ticket_id}/priority")
async def update_ticket_priority(
    ticket_id: str,
    priority: str,
    current_user: dict = Depends(get_current_user)
):
    """Update support ticket priority"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    valid_priorities = ['low', 'medium', 'high']
    if priority not in valid_priorities:
        raise HTTPException(status_code=400, detail=f"Invalid priority. Must be one of: {valid_priorities}")
    
    result = await db.support_tickets.update_one(
        {"id": ticket_id},
        {"$set": {
            "priority": priority,
            "updated_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Ticket not found")
    
    return {"message": f"Ticket priority updated to {priority}"}

@api_router.patch("/admin/support-tickets/{ticket_id}/assign")
async def assign_ticket(
    ticket_id: str,
    assigned_to: str,
    current_user: dict = Depends(get_current_user)
):
    """Assign ticket to admin"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    result = await db.support_tickets.update_one(
        {"id": ticket_id},
        {"$set": {
            "assigned_to": assigned_to,
            "updated_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Ticket not found")
    
    return {"message": "Ticket assigned successfully"}

@api_router.post("/admin/support-tickets/{ticket_id}/reply")
async def add_ticket_reply(
    ticket_id: str,
    message: str,
    current_user: dict = Depends(get_current_user)
):
    """Add reply to support ticket"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    reply = {
        "message": message,
        "is_admin": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    result = await db.support_tickets.update_one(
        {"id": ticket_id},
        {
            "$push": {"replies": reply},
            "$set": {
                "status": "in_progress",
                "updated_at": datetime.now(timezone.utc).isoformat()
            }
        }
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Ticket not found")
    
    return {"message": "Reply added successfully"}

@api_router.post("/support-tickets")
async def create_support_ticket(
    subject: str,
    description: str,
    category: str,
    priority: str = "medium",
    current_user: dict = Depends(get_current_user)
):
    """Create new support ticket (User)"""
    valid_categories = ['technical', 'billing', 'appointment', 'account', 'other']
    valid_priorities = ['low', 'medium', 'high']
    
    if category not in valid_categories:
        raise HTTPException(status_code=400, detail=f"Invalid category. Must be one of: {valid_categories}")
    
    if priority not in valid_priorities:
        raise HTTPException(status_code=400, detail=f"Invalid priority. Must be one of: {valid_priorities}")
    
    # Generate ticket number
    ticket_count = await db.support_tickets.count_documents({})
    ticket_number = f"TKT{ticket_count + 1:05d}"
    
    ticket = {
        "id": str(ObjectId()),
        "ticket_number": ticket_number,
        "user_id": current_user['id'],
        "subject": subject,
        "description": description,
        "category": category,
        "priority": priority,
        "status": "open",
        "assigned_to": None,
        "replies": [],
        "created_at": datetime.now(timezone.utc).isoformat(),
        "updated_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.support_tickets.insert_one(ticket)
    
    return {
        "message": "Support ticket created successfully",
        "ticket_id": ticket['id'],
        "ticket_number": ticket_number
    }

@api_router.get("/support-tickets/my")
async def get_my_tickets(current_user: dict = Depends(get_current_user)):
    """Get current user's support tickets"""
    tickets = []
    async for ticket in db.support_tickets.find({"user_id": current_user['id']}).sort("created_at", -1):
        ticket['_id'] = str(ticket['_id'])
        tickets.append(ticket)
    
    return {"tickets": tickets}

# ============================================================
# BANNERS & OFFERS ENDPOINTS
# ============================================================

@api_router.get("/banners/active")
async def get_active_banners():
    """Get all active banners"""
    current_date = datetime.now(timezone.utc).isoformat()
    banners = []
    
    async for banner in db.banners.find({
        "status": "active",
        "active_from": {"$lte": current_date},
        "active_to": {"$gte": current_date}
    }).sort("created_at", -1):
        banner['_id'] = str(banner['_id'])
        banners.append(banner)
    
    return {"banners": banners}

@api_router.post("/admin/banners")
async def create_banner(
    title: str,
    description: str,
    image_url: str,
    redirect_type: str,
    redirect_id: str,
    active_from: str,
    active_to: str,
    current_user: dict = Depends(get_current_user)
):
    """Create new banner (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    banner = {
        "id": str(ObjectId()),
        "title": title,
        "description": description,
        "image_url": image_url,
        "redirect_type": redirect_type,
        "redirect_id": redirect_id,
        "active_from": active_from,
        "active_to": active_to,
        "status": "active",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.banners.insert_one(banner)
    return {"message": "Banner created successfully", "banner_id": banner['id']}

# ============================================================
# FAMILY MEMBERS ENDPOINTS
# ============================================================

@api_router.get("/family-members")
async def get_family_members(current_user: dict = Depends(get_current_user)):
    """Get user's family members"""
    members = []
    async for member in db.family_members.find({"user_id": current_user['id']}):
        member['_id'] = str(member['_id'])
        members.append(member)
    
    return {"members": members}

@api_router.post("/family-members")
async def add_family_member(
    name: str,
    relation: str,
    age: int,
    gender: str,
    phone: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Add family member"""
    member = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "name": name,
        "relation": relation,
        "age": age,
        "gender": gender,
        "phone": phone,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.family_members.insert_one(member)
    return {"message": "Family member added successfully", "member_id": member['id']}

@api_router.put("/family-members/{member_id}")
async def update_family_member(
    member_id: str,
    name: str,
    relation: str,
    age: int,
    gender: str,
    phone: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Update family member"""
    result = await db.family_members.update_one(
        {"id": member_id, "user_id": current_user['id']},
        {"$set": {
            "name": name,
            "relation": relation,
            "age": age,
            "gender": gender,
            "phone": phone,
            "updated_at": datetime.now(timezone.utc).isoformat()
        }}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="Family member not found")
    
    return {"message": "Family member updated successfully"}

@api_router.delete("/family-members/{member_id}")
async def delete_family_member(member_id: str, current_user: dict = Depends(get_current_user)):
    """Delete family member"""
    result = await db.family_members.delete_one({"id": member_id, "user_id": current_user['id']})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Family member not found")
    
    return {"message": "Family member deleted successfully"}

# ============================================================
# HEALTH ALARMS ENDPOINTS
# ============================================================

@api_router.get("/health-alarms")
async def get_health_alarms(current_user: dict = Depends(get_current_user)):
    """Get user's health alarms"""
    alarms = []
    async for alarm in db.health_alarms.find({"user_id": current_user['id']}).sort("time", 1):
        alarm['_id'] = str(alarm['_id'])
        alarms.append(alarm)
    
    return {"alarms": alarms}

@api_router.get("/health-alarms/today")
async def get_today_alarms(current_user: dict = Depends(get_current_user)):
    """Get today's health alarms"""
    today = datetime.now(timezone.utc).date().isoformat()
    alarms = []
    
    async for alarm in db.health_alarms.find({
        "user_id": current_user['id'],
        "is_active": True,
        "$or": [
            {"repeat": "daily"},
            {"reminder_for": today}
        ]
    }).sort("time", 1):
        alarm['_id'] = str(alarm['_id'])
        alarms.append(alarm)
    
    return {"alarms": alarms}

@api_router.post("/health-alarms")
async def create_health_alarm(
    title: str,
    alarm_type: str,
    time: str,
    repeat: str,
    reminder_for: str = None,
    notes: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Create health alarm"""
    alarm = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "title": title,
        "alarm_type": alarm_type,
        "time": time,
        "repeat": repeat,
        "reminder_for": reminder_for,
        "notes": notes,
        "is_active": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.health_alarms.insert_one(alarm)
    return {"message": "Health alarm created successfully", "alarm_id": alarm['id']}

@api_router.delete("/health-alarms/{alarm_id}")
async def delete_health_alarm(alarm_id: str, current_user: dict = Depends(get_current_user)):
    """Delete health alarm"""
    result = await db.health_alarms.delete_one({"id": alarm_id, "user_id": current_user['id']})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Alarm not found")
    
    return {"message": "Alarm deleted successfully"}

@api_router.patch("/health-alarms/{alarm_id}/toggle")
async def toggle_health_alarm(alarm_id: str, current_user: dict = Depends(get_current_user)):
    """Toggle alarm on/off"""
    alarm = await db.health_alarms.find_one({"id": alarm_id, "user_id": current_user['id']})
    
    if not alarm:
        raise HTTPException(status_code=404, detail="Alarm not found")
    
    new_status = not alarm.get('is_active', True)
    await db.health_alarms.update_one(
        {"id": alarm_id},
        {"$set": {"is_active": new_status}}
    )
    
    return {"message": f"Alarm {'activated' if new_status else 'deactivated'}", "is_active": new_status}

# ============================================================
# DISEASE ALERTS ENDPOINTS
# ============================================================

@api_router.get("/disease-alerts")
async def get_disease_alerts(city: str = "India"):
    """Get disease alerts for a city"""
    alerts = []
    
    async for alert in db.disease_alerts.find({
        "$or": [
            {"location": {"$regex": city, "$options": "i"}},
            {"location": "All India"}
        ],
        "is_active": True
    }).sort("severity_order", -1):
        alert['_id'] = str(alert['_id'])
        alerts.append(alert)
    
    return {"alerts": alerts}

@api_router.post("/admin/disease-alerts")
async def create_disease_alert(
    title: str,
    description: str,
    severity: str,
    location: str,
    prevention_tips: str,
    source: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Create disease alert (Admin only)"""
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    severity_order = {"critical": 4, "high": 3, "medium": 2, "low": 1}
    
    alert = {
        "id": str(ObjectId()),
        "title": title,
        "description": description,
        "severity": severity,
        "severity_order": severity_order.get(severity, 1),
        "location": location,
        "prevention_tips": prevention_tips,
        "source": source,
        "is_active": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.disease_alerts.insert_one(alert)
    return {"message": "Disease alert created successfully", "alert_id": alert['id']}

# ============================================================
# BLOOD BANK ENDPOINTS
# ============================================================

@api_router.get("/blood-banks")
async def get_blood_banks(city: str = None, blood_group: str = None):
    """Search blood banks"""
    query = {}
    if city:
        query["city"] = {"$regex": city, "$options": "i"}
    if blood_group:
        query["available_blood_groups"] = blood_group
    
    blood_banks = []
    async for bank in db.blood_banks.find(query):
        bank['_id'] = str(bank['_id'])
        blood_banks.append(bank)
    
    return {"blood_banks": blood_banks}

@api_router.post("/blood-requests")
async def create_blood_request(
    blood_group: str,
    units: int,
    required_by: str,
    hospital_name: str,
    city: str,
    contact_number: str,
    urgency: str,
    notes: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Create blood request"""
    request = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "user_name": current_user['name'],
        "blood_group": blood_group,
        "units": units,
        "required_by": required_by,
        "hospital_name": hospital_name,
        "city": city,
        "contact_number": contact_number,
        "urgency": urgency,
        "notes": notes,
        "status": "active",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.blood_requests.insert_one(request)
    return {"message": "Blood request created successfully", "request_id": request['id']}

@api_router.get("/blood-requests")
async def get_blood_requests(city: str = None, blood_group: str = None):
    """Get active blood requests"""
    query = {"status": "active"}
    if city:
        query["city"] = {"$regex": city, "$options": "i"}
    if blood_group:
        query["blood_group"] = blood_group
    
    requests = []
    async for req in db.blood_requests.find(query).sort("created_at", -1):
        req['_id'] = str(req['_id'])
        requests.append(req)
    
    return {"requests": requests}

@api_router.post("/blood-donors")
async def register_blood_donor(
    blood_group: str,
    last_donation_date: str = None,
    city: str = None,
    contact_number: str = None,
    current_user: dict = Depends(get_current_user)
):
    """Register as blood donor"""
    donor = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "name": current_user['name'],
        "blood_group": blood_group,
        "last_donation_date": last_donation_date,
        "city": city,
        "contact_number": contact_number,
        "is_available": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.blood_donors.insert_one(donor)
    return {"message": "Registered as blood donor successfully", "donor_id": donor['id']}

# ============================================================
# MEDICINES ENDPOINTS
# ============================================================

@api_router.get("/medicines/search")
async def search_medicines(query: str):
    """Search medicines"""
    medicines = []
    async for medicine in db.medicines.find({
        "$or": [
            {"name": {"$regex": query, "$options": "i"}},
            {"generic_name": {"$regex": query, "$options": "i"}}
        ]
    }).limit(20):
        medicine['_id'] = str(medicine['_id'])
        medicines.append(medicine)
    
    return {"medicines": medicines}

@api_router.post("/medicine-orders")
async def create_medicine_order(
    medicines: list,
    delivery_address: str,
    contact_number: str,
    prescription_id: str = None,
    create_alarm: bool = False,
    current_user: dict = Depends(get_current_user)
):
    """Create medicine order"""
    order = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "medicines": medicines,
        "delivery_address": delivery_address,
        "contact_number": contact_number,
        "prescription_id": prescription_id,
        "status": "pending",
        "total_amount": sum(item.get('price', 0) * item.get('quantity', 1) for item in medicines),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.medicine_orders.insert_one(order)
    
    # Create health alarms if requested
    if create_alarm:
        for medicine in medicines:
            if medicine.get('frequency'):
                alarm = {
                    "id": str(ObjectId()),
                    "user_id": current_user['id'],
                    "title": f"Take {medicine['name']}",
                    "alarm_type": "medicine",
                    "time": medicine.get('time', '09:00'),
                    "repeat": "daily",
                    "notes": medicine.get('dosage'),
                    "is_active": True,
                    "created_at": datetime.now(timezone.utc).isoformat()
                }
                await db.health_alarms.insert_one(alarm)
    
    return {"message": "Medicine order placed successfully", "order_id": order['id']}

@api_router.get("/medicine-orders/my")
async def get_my_medicine_orders(current_user: dict = Depends(get_current_user)):
    """Get user's medicine orders"""
    orders = []
    async for order in db.medicine_orders.find({"user_id": current_user['id']}).sort("created_at", -1):
        order['_id'] = str(order['_id'])
        orders.append(order)
    
    return {"orders": orders}

# ============================================================
# REPORTS & FITNESS ENDPOINTS
# ============================================================

@api_router.get("/reports/pending")
async def get_pending_reports(current_user: dict = Depends(get_current_user)):
    """Get pending lab reports"""
    reports = []
    async for report in db.lab_reports.find({
        "user_id": current_user['id'],
        "status": "pending"
    }).sort("created_at", -1):
        report['_id'] = str(report['_id'])
        reports.append(report)
    
    return {"reports": reports}

@api_router.get("/fitness/current-goal")
async def get_current_fitness_goal(current_user: dict = Depends(get_current_user)):
    """Get user's current fitness goal"""
    goal = await db.fitness_goals.find_one({
        "user_id": current_user['id'],
        "is_active": True
    })
    
    if goal:
        goal['_id'] = str(goal['_id'])
        return {"goal": goal}
    
    return {"goal": None}

@api_router.post("/fitness/goals")
async def create_fitness_goal(
    title: str,
    goal_type: str,
    target_value: float,
    current_value: float,
    unit: str,
    deadline: str,
    current_user: dict = Depends(get_current_user)
):
    """Create fitness goal"""
    progress = (current_value / target_value * 100) if target_value > 0 else 0
    
    goal = {
        "id": str(ObjectId()),
        "user_id": current_user['id'],
        "title": title,
        "goal_type": goal_type,
        "target_value": target_value,
        "current_value": current_value,
        "unit": unit,
        "deadline": deadline,
        "progress": progress,
        "is_active": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.fitness_goals.insert_one(goal)
    return {"message": "Fitness goal created successfully", "goal_id": goal['id']}

# ============================================================
# NOTIFICATION ENDPOINTS
# ============================================================

@api_router.post("/notifications/appointment-confirmation")
async def send_appointment_confirmation(
    phone: str,
    appointment_data: dict
):
    """Send appointment confirmation SMS"""
    try:
        result = await sms_service.send_appointment_confirmation(phone, appointment_data)
        
        if result['success']:
            return {
                "success": True,
                "message": "Confirmation sent successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Notification failed: {str(e)}")

@api_router.post("/notifications/appointment-reminder")
async def send_appointment_reminder(
    phone: str,
    appointment_data: dict
):
    """Send appointment reminder SMS"""
    try:
        result = await sms_service.send_appointment_reminder(phone, appointment_data)
        
        if result['success']:
            return {
                "success": True,
                "message": "Reminder sent successfully"
            }
        else:
            raise HTTPException(status_code=500, detail=result['message'])
    
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Reminder failed: {str(e)}")

# Include router
app.include_router(api_router)

logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

@app.on_event("startup")
async def startup_db_client():
    """Initialize database indexes on startup"""
    async def create_index_safe(collection, keys, **kwargs):
        """Create index with error handling for existing indexes"""
        try:
            await collection.create_index(keys, **kwargs)
        except Exception as e:
            if 'already exists' in str(e) or 'IndexOptionsConflict' in str(e):
                logger.debug(f"Index already exists: {kwargs.get('name', 'unnamed')}")
            else:
                logger.warning(f"Error creating index {kwargs.get('name', 'unnamed')}: {e}")
    
    try:
        # Create indexes with safe error handling
        await create_index_safe(db.providers, [("status", 1), ("service_type", 1), ("location", 1)], name="provider_search_idx")
        await create_index_safe(db.appointments, [("user_id", 1), ("status", 1), ("appointment_date", 1)], name="appointment_user_idx")
        await create_index_safe(db.providers, [("parent_hospital_id", 1)], name="provider_hospital_idx")
        await create_index_safe(db.providers, [("name", "text"), ("specialty", "text")], name="provider_text_idx")
        await create_index_safe(db.linked_services, [("primary_provider_id", 1)], name="linked_service_primary_idx")
        await create_index_safe(db.linked_services, [("linked_provider_id", 1)], name="linked_service_linked_idx")
        await create_index_safe(db.appointments, [("provider_id", 1), ("appointment_date", 1)], name="appointment_provider_idx")
        await create_index_safe(db.branches, [("provider_id", 1)], name="branch_provider_idx")
        await create_index_safe(db.reviews, [("provider_id", 1)], name="review_provider_idx")
        await create_index_safe(db.reviews, [("user_id", 1), ("provider_id", 1)], unique=True, name="review_unique_idx")
        await create_index_safe(db.notifications, [("user_id", 1), ("created_at", -1)], name="notification_user_idx")
        await create_index_safe(db.medical_records, [("patient_id", 1)], name="medical_record_patient_idx")
        await create_index_safe(db.chat_messages, [("appointment_id", 1), ("created_at", 1)], name="chat_message_appointment_idx")
        
        logger.info("Database indexes initialized successfully")
    except Exception as e:
        logger.error(f"Error initializing database indexes: {e}")

@app.on_event("shutdown")
async def shutdown_db_client():
    client.close()

# Run the FastAPI app with Uvicorn when executed directly
if __name__ == "__main__":
    import uvicorn
    port = int(os.environ.get("PORT", "8000"))
    host = os.environ.get("HOST", "0.0.0.0")
    uvicorn.run(
        "server:app",
        host=host,
        port=port,
        reload=False
    )

