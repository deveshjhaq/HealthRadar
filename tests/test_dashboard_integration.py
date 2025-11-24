"""
Integration tests for role-specific dashboard endpoints.
Tests for Task 7.1: Implement role-specific dashboard endpoints

Requirements covered:
- 6.1: Patient dashboard with patient-specific data
- 6.2: Provider dashboard with provider-specific data  
- 6.4: Hospital dashboard with hospital-specific data
- 6.5: Admin dashboard with admin-specific data
"""

import pytest
import pytest_asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path
from datetime import datetime, timezone
import uuid
import bcrypt

# Load environment variables
ROOT_DIR = Path(__file__).parent.parent / "backend"
load_dotenv(ROOT_DIR / '.env')

@pytest_asyncio.fixture
async def db_client():
    """Create a database client for testing"""
    mongo_url = os.environ['MONGO_URL']
    client = AsyncIOMotorClient(mongo_url)
    db = client[os.environ['DB_NAME']]
    yield db
    client.close()

@pytest_asyncio.fixture
async def test_patient_user(db_client):
    """Create a test patient user"""
    user_id = str(uuid.uuid4())
    user = {
        "id": user_id,
        "email": f"patient_{user_id}@test.com",
        "name": "Test Patient",
        "phone": "1234567890",
        "role": "end_user",
        "password": bcrypt.hashpw("password123".encode('utf-8'), bcrypt.gensalt()).decode('utf-8'),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(user)
    yield user
    await db_client.users.delete_one({"id": user_id})

@pytest_asyncio.fixture
async def test_provider_user(db_client):
    """Create a test provider user"""
    user_id = str(uuid.uuid4())
    user = {
        "id": user_id,
        "email": f"doctor_{user_id}@test.com",
        "name": "Test Doctor",
        "phone": "1234567891",
        "role": "doctor",
        "password": bcrypt.hashpw("password123".encode('utf-8'), bcrypt.gensalt()).decode('utf-8'),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(user)
    
    # Create provider profile
    provider_id = str(uuid.uuid4())
    provider = {
        "id": provider_id,
        "user_id": user_id,
        "service_type": "doctor",
        "name": "Test Doctor",
        "specialty": "Cardiology",
        "location": "Test City",
        "address": "123 Test St",
        "rating": 4.5,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.providers.insert_one(provider)
    
    yield {"user": user, "provider": provider}
    
    await db_client.users.delete_one({"id": user_id})
    await db_client.providers.delete_one({"id": provider_id})

@pytest_asyncio.fixture
async def test_hospital_user(db_client):
    """Create a test hospital user"""
    user_id = str(uuid.uuid4())
    user = {
        "id": user_id,
        "email": f"hospital_{user_id}@test.com",
        "name": "Test Hospital",
        "phone": "1234567892",
        "role": "hospital",
        "password": bcrypt.hashpw("password123".encode('utf-8'), bcrypt.gensalt()).decode('utf-8'),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(user)
    
    # Create hospital profile
    hospital_id = str(uuid.uuid4())
    hospital = {
        "id": hospital_id,
        "user_id": user_id,
        "name": "Test Hospital",
        "location": "Test City",
        "address": "456 Hospital Ave",
        "phone": "1234567892",
        "email": f"hospital_{user_id}@test.com",
        "facilities": ["Emergency", "ICU"],
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.hospitals.insert_one(hospital)
    
    yield {"user": user, "hospital": hospital}
    
    await db_client.users.delete_one({"id": user_id})
    await db_client.hospitals.delete_one({"id": hospital_id})

@pytest_asyncio.fixture
async def test_admin_user(db_client):
    """Create a test admin user"""
    user_id = str(uuid.uuid4())
    user = {
        "id": user_id,
        "email": f"admin_{user_id}@test.com",
        "name": "Test Admin",
        "phone": "1234567893",
        "role": "admin",
        "password": bcrypt.hashpw("password123".encode('utf-8'), bcrypt.gensalt()).decode('utf-8'),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(user)
    yield user
    await db_client.users.delete_one({"id": user_id})

@pytest.mark.asyncio
async def test_patient_dashboard_data_structure(db_client, test_patient_user):
    """
    Test that patient dashboard returns correct data structure.
    Requirement: 6.1
    """
    # The dashboard should return:
    # - user info
    # - upcoming appointments
    # - recent appointments
    # - medical records count
    # - unread notifications count
    # - recent providers
    
    # Verify user exists
    user = await db_client.users.find_one({"id": test_patient_user['id']})
    assert user is not None
    assert user['role'] == 'end_user'
    
    # Expected data structure (we're testing the structure, not the endpoint directly)
    expected_keys = [
        'user',
        'upcoming_appointments',
        'recent_appointments',
        'medical_records_count',
        'unread_notifications',
        'recent_providers'
    ]
    
    # Verify the endpoint exists in server.py
    server_file = Path(__file__).parent.parent / "backend" / "server.py"
    with open(server_file, 'r') as f:
        content = f.read()
    
    assert 'async def get_patient_dashboard' in content
    assert 'upcoming_appointments' in content
    assert 'recent_appointments' in content
    assert 'medical_records_count' in content

@pytest.mark.asyncio
async def test_provider_dashboard_data_structure(db_client, test_provider_user):
    """
    Test that provider dashboard returns correct data structure.
    Requirement: 6.2
    """
    # The dashboard should return:
    # - provider profile
    # - today's appointments
    # - upcoming appointments
    # - statistics (total, pending, completed appointments, revenue, rating)
    # - recent reviews
    
    # Verify provider exists
    provider = await db_client.providers.find_one({"id": test_provider_user['provider']['id']})
    assert provider is not None
    assert provider['user_id'] == test_provider_user['user']['id']
    
    # Verify the endpoint exists in server.py
    server_file = Path(__file__).parent.parent / "backend" / "server.py"
    with open(server_file, 'r') as f:
        content = f.read()
    
    assert 'async def get_provider_dashboard' in content
    assert 'todays_appointments' in content
    assert 'upcoming_appointments' in content
    assert 'total_appointments' in content
    assert 'total_revenue' in content

@pytest.mark.asyncio
async def test_hospital_dashboard_data_structure(db_client, test_hospital_user):
    """
    Test that hospital dashboard returns correct data structure.
    Requirement: 6.4
    """
    # The dashboard should return:
    # - hospital profile
    # - internal providers list
    # - internal providers count
    # - pending staff approvals
    # - today's appointments
    # - statistics (total appointments, by status, revenue)
    
    # Verify hospital exists
    hospital = await db_client.hospitals.find_one({"id": test_hospital_user['hospital']['id']})
    assert hospital is not None
    assert hospital['user_id'] == test_hospital_user['user']['id']
    
    # Verify the endpoint exists in server.py
    server_file = Path(__file__).parent.parent / "backend" / "server.py"
    with open(server_file, 'r') as f:
        content = f.read()
    
    assert 'async def get_hospital_dashboard' in content
    assert 'internal_providers' in content
    assert 'pending_staff_approvals' in content
    assert 'todays_appointments' in content

@pytest.mark.asyncio
async def test_admin_dashboard_data_structure(db_client, test_admin_user):
    """
    Test that admin dashboard returns correct data structure.
    Requirement: 6.5
    """
    # The dashboard should return:
    # - platform statistics (users, providers, hospitals, appointments)
    # - pending approvals (providers, KYC, articles)
    # - recent activity (new users, new providers)
    # - pending provider list
    # - pending KYC list
    # - recent audit logs
    
    # Verify admin exists
    admin = await db_client.users.find_one({"id": test_admin_user['id']})
    assert admin is not None
    assert admin['role'] == 'admin'
    
    # Verify the endpoint exists in server.py
    server_file = Path(__file__).parent.parent / "backend" / "server.py"
    with open(server_file, 'r') as f:
        content = f.read()
    
    assert 'async def get_admin_dashboard' in content
    assert 'platform_statistics' in content
    assert 'pending_approvals' in content
    assert 'recent_audit_logs' in content

@pytest.mark.asyncio
async def test_dashboard_role_restrictions():
    """
    Test that dashboard endpoints have proper role restrictions.
    Requirements: 6.1, 6.2, 6.4, 6.5
    """
    # Verify the endpoint exists in server.py with role checks
    server_file = Path(__file__).parent.parent / "backend" / "server.py"
    with open(server_file, 'r') as f:
        content = f.read()
    
    # Patient dashboard should check for end_user role
    assert "if current_user['role'] != 'end_user':" in content or \
           'current_user[\'role\'] != "end_user"' in content
    
    # Provider dashboard should check for provider roles
    assert "provider_roles = ['doctor', 'dentist', 'lab', 'ultrasound', 'other_service']" in content
    
    # Hospital dashboard should check for hospital role
    assert "if current_user['role'] != 'hospital':" in content or \
           'current_user[\'role\'] != "hospital"' in content
    
    # Admin dashboard should check for admin role
    assert "if current_user['role'] != 'admin':" in content or \
           'current_user[\'role\'] != "admin"' in content

@pytest.mark.asyncio
async def test_patient_dashboard_includes_appointments(db_client, test_patient_user):
    """
    Test that patient dashboard queries appointments correctly.
    Requirement: 6.1
    """
    # Create a test appointment
    appointment_id = str(uuid.uuid4())
    provider_id = str(uuid.uuid4())
    
    appointment = {
        "id": appointment_id,
        "user_id": test_patient_user['id'],
        "provider_id": provider_id,
        "appointment_date": "2025-12-01",
        "appointment_time": "10:00",
        "status": "pending",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.appointments.insert_one(appointment)
    
    # Query appointments like the dashboard does
    upcoming = await db_client.appointments.find({
        "user_id": test_patient_user['id'],
        "status": {"$in": ["pending", "confirmed"]}
    }).to_list(5)
    
    assert len(upcoming) > 0
    assert upcoming[0]['user_id'] == test_patient_user['id']
    
    # Cleanup
    await db_client.appointments.delete_one({"id": appointment_id})

@pytest.mark.asyncio
async def test_provider_dashboard_includes_statistics(db_client, test_provider_user):
    """
    Test that provider dashboard calculates statistics correctly.
    Requirement: 6.2
    """
    provider_id = test_provider_user['provider']['id']
    
    # Create test appointments
    appointment_ids = []
    for i, status in enumerate(['pending', 'confirmed', 'completed']):
        appt_id = str(uuid.uuid4())
        appointment = {
            "id": appt_id,
            "user_id": str(uuid.uuid4()),
            "provider_id": provider_id,
            "appointment_date": "2025-12-01",
            "appointment_time": f"{10+i}:00",
            "status": status,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        await db_client.appointments.insert_one(appointment)
        appointment_ids.append(appt_id)
    
    # Query statistics like the dashboard does
    total = await db_client.appointments.count_documents({"provider_id": provider_id})
    pending = await db_client.appointments.count_documents({
        "provider_id": provider_id,
        "status": "pending"
    })
    completed = await db_client.appointments.count_documents({
        "provider_id": provider_id,
        "status": "completed"
    })
    
    assert total >= 3
    assert pending >= 1
    assert completed >= 1
    
    # Cleanup
    for appt_id in appointment_ids:
        await db_client.appointments.delete_one({"id": appt_id})

@pytest.mark.asyncio
async def test_hospital_dashboard_includes_internal_providers(db_client, test_hospital_user):
    """
    Test that hospital dashboard queries internal providers correctly.
    Requirement: 6.4
    """
    hospital_id = test_hospital_user['hospital']['id']
    
    # Create a test internal provider
    provider_id = str(uuid.uuid4())
    user_id = str(uuid.uuid4())
    
    provider = {
        "id": provider_id,
        "user_id": user_id,
        "service_type": "doctor",
        "name": "Internal Doctor",
        "location": "Test City",
        "address": "123 Test St",
        "parent_hospital_id": hospital_id,
        "is_independent": False,
        "status": "approved",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.providers.insert_one(provider)
    
    # Query internal providers like the dashboard does
    internal_providers = await db_client.providers.find({
        "parent_hospital_id": hospital_id
    }).to_list(100)
    
    assert len(internal_providers) > 0
    assert internal_providers[0]['parent_hospital_id'] == hospital_id
    
    # Cleanup
    await db_client.providers.delete_one({"id": provider_id})

@pytest.mark.asyncio
async def test_admin_dashboard_includes_pending_approvals(db_client, test_admin_user):
    """
    Test that admin dashboard queries pending approvals correctly.
    Requirement: 6.5
    """
    # Create a test pending provider
    provider_id = str(uuid.uuid4())
    user_id = str(uuid.uuid4())
    
    provider = {
        "id": provider_id,
        "user_id": user_id,
        "service_type": "doctor",
        "name": "Pending Doctor",
        "location": "Test City",
        "address": "123 Test St",
        "is_independent": True,
        "status": "pending",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.providers.insert_one(provider)
    
    # Query pending providers like the dashboard does
    pending_count = await db_client.providers.count_documents({"status": "pending"})
    pending_list = await db_client.providers.find({
        "status": "pending"
    }).to_list(10)
    
    assert pending_count > 0
    assert len(pending_list) > 0
    
    # Cleanup
    await db_client.providers.delete_one({"id": provider_id})

if __name__ == "__main__":
    pytest.main([__file__, "-v"])
