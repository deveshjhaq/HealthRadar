from fastapi import FastAPI, APIRouter, HTTPException, Depends, status, UploadFile, File, Form
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from dotenv import load_dotenv
from starlette.middleware.cors import CORSMiddleware
from motor.motor_asyncio import AsyncIOMotorClient
import os
import logging
from pathlib import Path
from pydantic import BaseModel, Field, ConfigDict, EmailStr
from typing import List, Optional
import uuid
from datetime import datetime, timezone, timedelta
import bcrypt
import jwt
import aiofiles
import random

# Import services
from services.payment_service import CashfreePaymentService
from services.sms_service import Fast2SMSService
from services.cloudinary_service import CloudinaryService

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

# Create upload directories
UPLOAD_DIR = Path("/app/backend/uploads")
UPLOAD_DIR.mkdir(exist_ok=True)
(UPLOAD_DIR / "documents").mkdir(exist_ok=True)
(UPLOAD_DIR / "prescriptions").mkdir(exist_ok=True)
(UPLOAD_DIR / "reports").mkdir(exist_ok=True)
(UPLOAD_DIR / "profiles").mkdir(exist_ok=True)

# Create the main app
app = FastAPI(title="HealthRadar API")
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
    appointment_date: str  # YYYY-MM-DD
    appointment_time: str  # HH:MM
    status: str = "pending"  # pending, confirmed, cancelled, completed
    notes: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))

class AppointmentCreate(BaseModel):
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    appointment_date: str
    appointment_time: str
    notes: Optional[str] = None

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

class SearchQuery(BaseModel):
    service_type: Optional[str] = None
    location: Optional[str] = None
    specialty: Optional[str] = None
    name: Optional[str] = None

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

# ============ AUTH ROUTES ============

@api_router.post("/auth/register", response_model=TokenResponse)
async def register(user_data: UserCreate):
    # Check if user exists
    existing = await db.users.find_one({"email": user_data.email})
    if existing:
        raise HTTPException(status_code=400, detail="Email already registered")
    
    # Hash password
    hashed_pw = hash_password(user_data.password)
    
    # Create user
    user_dict = user_data.model_dump()
    user_obj = User(**{k: v for k, v in user_dict.items() if k != 'password'})
    
    doc = user_obj.model_dump()
    doc['password'] = hashed_pw
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.users.insert_one(doc)
    
    # Generate token
    token = create_token(user_obj.id, user_obj.email, user_obj.role)
    
    return TokenResponse(token=token, user=user_obj)

@api_router.post("/auth/login", response_model=TokenResponse)
async def login(credentials: UserLogin):
    user = await db.users.find_one({"email": credentials.email}, {"_id": 0})
    if not user or not verify_password(credentials.password, user['password']):
        raise HTTPException(status_code=401, detail="Invalid credentials")
    
    token = create_token(user['id'], user['email'], user['role'])
    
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

# ============ PROVIDER ROUTES ============

@api_router.post("/providers", response_model=Provider)
async def create_provider(provider_data: ProviderCreate, current_user: dict = Depends(get_current_user)):
    provider_obj = Provider(user_id=current_user['id'], **provider_data.model_dump())
    
    doc = provider_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.providers.insert_one(doc)
    
    return provider_obj

@api_router.get("/providers", response_model=List[Provider])
async def get_providers():
    providers = await db.providers.find({}, {"_id": 0}).to_list(1000)
    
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
    filter_dict = {}
    
    if query.service_type:
        filter_dict['service_type'] = query.service_type
    if query.location:
        filter_dict['location'] = {'$regex': query.location, '$options': 'i'}
    if query.specialty:
        filter_dict['specialty'] = {'$regex': query.specialty, '$options': 'i'}
    if query.name:
        filter_dict['name'] = {'$regex': query.name, '$options': 'i'}
    
    providers = await db.providers.find(filter_dict, {"_id": 0}).to_list(1000)
    
    for p in providers:
        if isinstance(p['created_at'], str):
            p['created_at'] = datetime.fromisoformat(p['created_at'])
    
    return providers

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

# ============ SERVICE ROUTES ============

@api_router.post("/services", response_model=Service)
async def create_service(service_data: ServiceCreate, current_user: dict = Depends(get_current_user)):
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
    appt_obj = Appointment(user_id=current_user['id'], **appt_data.model_dump())
    
    doc = appt_obj.model_dump()
    doc['created_at'] = doc['created_at'].isoformat()
    
    await db.appointments.insert_one(doc)
    
    return appt_obj

@api_router.get("/appointments/user", response_model=List[Appointment])
async def get_user_appointments(current_user: dict = Depends(get_current_user)):
    appointments = await db.appointments.find({"user_id": current_user['id']}, {"_id": 0}).to_list(1000)
    
    for a in appointments:
        if isinstance(a['created_at'], str):
            a['created_at'] = datetime.fromisoformat(a['created_at'])
    
    return appointments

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
async def get_all_users(current_user: dict = Depends(get_current_user)):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    users = await db.users.find({}, {"_id": 0, "password": 0}).to_list(1000)
    
    for u in users:
        if isinstance(u.get('created_at'), str):
            u['created_at'] = datetime.fromisoformat(u['created_at'])
    
    return users

@api_router.patch("/admin/users/{user_id}/suspend")
async def suspend_user(user_id: str, current_user: dict = Depends(get_current_user)):
    if current_user['role'] != 'admin':
        raise HTTPException(status_code=403, detail="Admin access required")
    
    result = await db.users.update_one(
        {"id": user_id},
        {"$set": {"suspended": True}}
    )
    
    if result.matched_count == 0:
        raise HTTPException(status_code=404, detail="User not found")
    
    return {"message": "User suspended successfully"}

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
    """Handle Cashfree payment webhooks"""
    
    # Verify webhook signature (implement based on Cashfree docs)
    # Update payment and appointment status
    
    order_id = request_data.get('order_id')
    payment_status = request_data.get('order_status')
    
    if payment_status == 'PAID':
        # Update payment status
        await db.payments.update_one(
            {"order_id": order_id},
            {"$set": {
                "status": "completed",
                "paid_at": datetime.now(timezone.utc).isoformat()
            }}
        )
        
        # Get appointment ID and confirm appointment
        payment = await db.payments.find_one({"order_id": order_id})
        if payment:
            await db.appointments.update_one(
                {"id": payment['appointment_id']},
                {"$set": {"status": "confirmed", "payment_status": "paid"}}
            )
            
            # Send SMS confirmation
            appointment = await db.appointments.find_one({"id": payment['appointment_id']})
            user = await db.users.find_one({"id": appointment['user_id']})
            provider = await db.providers.find_one({"id": appointment['provider_id']})
            
            if user and provider:
                sms_service.send_appointment_confirmation(
                    user['phone'],
                    {
                        'date': appointment['appointment_date'],
                        'time': appointment['appointment_time'],
                        'provider_name': provider['name'],
                        'booking_id': appointment['id'][:8]
                    }
                )
    
    return {"status": "success"}

# ============ SMS ROUTES ============

@api_router.post("/sms/send-otp")
async def send_otp(phone: str):
    """Send OTP to phone number"""
    
    # Generate 6-digit OTP
    otp = str(random.randint(100000, 999999))
    
    # Store OTP in DB with expiry
    await db.otps.insert_one({
        "phone": phone,
        "otp": otp,
        "expires_at": (datetime.now(timezone.utc) + timedelta(minutes=10)).isoformat(),
        "created_at": datetime.now(timezone.utc).isoformat()
    })
    
    # Send SMS
    result = sms_service.send_otp(phone, otp)
    
    if result:
        return {"message": "OTP sent successfully", "success": True}
    else:
        raise HTTPException(status_code=500, detail="Failed to send OTP")

@api_router.post("/sms/verify-otp")
async def verify_otp(phone: str, otp: str):
    """Verify OTP"""
    
    stored_otp = await db.otps.find_one({
        "phone": phone,
        "otp": otp
    })
    
    if not stored_otp:
        raise HTTPException(status_code=400, detail="Invalid OTP")
    
    # Check expiry
    expires_at = datetime.fromisoformat(stored_otp['expires_at'])
    if datetime.now(timezone.utc) > expires_at:
        raise HTTPException(status_code=400, detail="OTP expired")
    
    # Delete used OTP
    await db.otps.delete_one({"phone": phone, "otp": otp})
    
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

# ============ ROOT ROUTES ============

@api_router.get("/")
async def root():
    return {"message": "HealthRadar API", "version": "1.0"}

# Include router
app.include_router(api_router)

app.add_middleware(
    CORSMiddleware,
    allow_credentials=True,
    allow_origins=os.environ.get('CORS_ORIGINS', '*').split(','),
    allow_methods=["*"],
    allow_headers=["*"],
)

logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

@app.on_event("shutdown")
async def shutdown_db_client():
    client.close()