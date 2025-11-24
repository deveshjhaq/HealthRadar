"""
Integration tests for employee role with limited permissions.
Tests for Task 7.2: Implement employee role with limited permissions

This test file verifies that:
1. Employee role is added to UserRole enum
2. Employees can only perform basic operations
3. Employees cannot access financial data
4. Employees cannot access high-level settings

Requirements covered: 6.6
"""

import pytest
import pytest_asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path
from datetime import datetime, timezone
import uuid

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
async def test_employee_user(db_client):
    """Create a test employee user"""
    user_id = str(uuid.uuid4())
    employee_user = {
        "id": user_id,
        "email": f"employee_{user_id}@test.com",
        "name": "Test Employee",
        "phone": "1234567890",
        "role": "employee",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(employee_user)
    yield employee_user
    # Cleanup
    await db_client.users.delete_one({"id": user_id})

@pytest_asyncio.fixture
async def test_doctor_user(db_client):
    """Create a test doctor user"""
    user_id = str(uuid.uuid4())
    doctor_user = {
        "id": user_id,
        "email": f"doctor_{user_id}@test.com",
        "name": "Test Doctor",
        "phone": "1234567891",
        "role": "doctor",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.users.insert_one(doctor_user)
    
    # Create provider profile for doctor
    provider_id = str(uuid.uuid4())
    provider = {
        "id": provider_id,
        "user_id": user_id,
        "service_type": "doctor",
        "name": "Test Doctor",
        "location": "Test City",
        "address": "123 Test St",
        "rating": 0.0,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db_client.providers.insert_one(provider)
    
    yield doctor_user, provider
    # Cleanup
    await db_client.users.delete_one({"id": user_id})
    await db_client.providers.delete_one({"id": provider_id})

@pytest.mark.asyncio
async def test_employee_role_in_database(db_client, test_employee_user):
    """
    Test that employee role can be stored and retrieved from database.
    Requirement: 6.6
    """
    # Retrieve the employee user
    user = await db_client.users.find_one({"id": test_employee_user['id']})
    
    assert user is not None
    assert user['role'] == 'employee'
    assert user['email'] == test_employee_user['email']

@pytest.mark.asyncio
async def test_employee_basic_operations_allowed(db_client, test_employee_user):
    """
    Test that employees can perform basic operations.
    Requirement: 6.6
    """
    # Import permission function
    from backend.server import can_perform_basic_operations
    
    # Employee should be able to perform basic operations
    assert can_perform_basic_operations(test_employee_user) == True

@pytest.mark.asyncio
async def test_employee_financial_access_denied(db_client, test_employee_user):
    """
    Test that employees cannot access financial data.
    Requirement: 6.6
    """
    # Import permission function
    from backend.server import can_access_financial_data
    
    # Employee should NOT have access to financial data
    assert can_access_financial_data(test_employee_user) == False

@pytest.mark.asyncio
async def test_employee_settings_access_denied(db_client, test_employee_user):
    """
    Test that employees cannot access high-level settings.
    Requirement: 6.6
    """
    # Import permission function
    from backend.server import can_access_settings
    
    # Employee should NOT have access to settings
    assert can_access_settings(test_employee_user) == False

@pytest.mark.asyncio
async def test_doctor_has_full_access(db_client, test_doctor_user):
    """
    Test that doctors have full access (for comparison with employees).
    Requirement: 6.6
    """
    # Import permission functions
    from backend.server import can_access_financial_data, can_access_settings, can_perform_basic_operations
    
    doctor_user, _ = test_doctor_user
    
    # Doctor should have full access
    assert can_perform_basic_operations(doctor_user) == True
    assert can_access_financial_data(doctor_user) == True
    assert can_access_settings(doctor_user) == True

@pytest.mark.asyncio
async def test_employee_vs_doctor_permissions(db_client, test_employee_user, test_doctor_user):
    """
    Test that employees have more restricted permissions than doctors.
    Requirement: 6.6
    """
    # Import permission functions
    from backend.server import can_access_financial_data, can_access_settings
    
    doctor_user, _ = test_doctor_user
    
    # Both can perform basic operations
    from backend.server import can_perform_basic_operations
    assert can_perform_basic_operations(test_employee_user) == True
    assert can_perform_basic_operations(doctor_user) == True
    
    # But employee cannot access financial data or settings
    assert can_access_financial_data(test_employee_user) == False
    assert can_access_financial_data(doctor_user) == True
    
    assert can_access_settings(test_employee_user) == False
    assert can_access_settings(doctor_user) == True

@pytest.mark.asyncio
async def test_employee_role_enum_value():
    """
    Test that employee role enum value is correctly defined.
    Requirement: 6.6
    """
    from backend.server import UserRole
    
    # Check that EMPLOYEE constant exists and has correct value
    assert hasattr(UserRole, 'EMPLOYEE')
    assert UserRole.EMPLOYEE == "employee"

if __name__ == "__main__":
    pytest.main([__file__, "-v"])
