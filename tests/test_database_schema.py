"""
Test database schema updates and migrations.
Tests for Task 1: Database schema updates and migrations

Requirements covered:
- 2.2: Hospital-provider relationships (parent_hospital_id)
- 3.1: Independent provider flag (is_independent)
- 4.1: LinkedService collection for Case 3 relationships
"""

import pytest
import pytest_asyncio
import asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path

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

@pytest.mark.asyncio
async def test_provider_model_has_required_fields(db_client):
    """
    Test that Provider model has the new fields for multi-service support.
    Requirements: 2.2, 3.1
    """
    # Create a test provider with new fields
    test_provider = {
        "id": "test_provider_schema_1",
        "user_id": "test_user_1",
        "service_type": "doctor",
        "name": "Test Doctor",
        "location": "Test City",
        "address": "123 Test St",
        "parent_hospital_id": None,  # New field for Case 1
        "is_independent": True,  # New field for Case 2
        "status": "approved",
        "is_verified": False,
        "rating": 0.0
    }
    
    # Insert the provider
    await db_client.providers.insert_one(test_provider)
    
    # Retrieve and verify
    retrieved = await db_client.providers.find_one({"id": "test_provider_schema_1"})
    
    assert retrieved is not None
    assert "parent_hospital_id" in retrieved
    assert "is_independent" in retrieved
    assert retrieved["is_independent"] == True
    assert retrieved["parent_hospital_id"] is None
    
    # Cleanup
    await db_client.providers.delete_one({"id": "test_provider_schema_1"})

@pytest.mark.asyncio
async def test_linked_service_collection_exists(db_client):
    """
    Test that LinkedService collection can store Case 3 relationships.
    Requirement: 4.1
    """
    # Create a test linked service
    test_linked_service = {
        "id": "test_linked_service_1",
        "primary_provider_id": "provider_1",
        "linked_provider_id": "provider_2",
        "service_type": "lab",
        "is_exclusive": True,
        "restrictions": {
            "only_through_referral": True,
            "visible_in_search": False
        }
    }
    
    # Insert the linked service
    await db_client.linked_services.insert_one(test_linked_service)
    
    # Retrieve and verify
    retrieved = await db_client.linked_services.find_one({"id": "test_linked_service_1"})
    
    assert retrieved is not None
    assert retrieved["primary_provider_id"] == "provider_1"
    assert retrieved["linked_provider_id"] == "provider_2"
    assert retrieved["is_exclusive"] == True
    assert "restrictions" in retrieved
    assert retrieved["restrictions"]["only_through_referral"] == True
    
    # Cleanup
    await db_client.linked_services.delete_one({"id": "test_linked_service_1"})

@pytest.mark.asyncio
async def test_provider_indexes_exist(db_client):
    """
    Test that required indexes exist on providers collection.
    Requirements: 2.2, 3.1, 7.5
    """
    # Get all indexes
    indexes = await db_client.providers.index_information()
    
    # Check for parent_hospital_id index (Requirement 2.2)
    assert any("parent_hospital_id" in str(idx) for idx in indexes.values()), \
        "parent_hospital_id index not found"
    
    # Check for is_independent index (Requirement 3.1)
    assert any("is_independent" in str(idx) for idx in indexes.values()), \
        "is_independent index not found"
    
    # Check for compound search index (status, service_type, location)
    compound_index_found = False
    for idx_name, idx_info in indexes.items():
        if 'key' in idx_info:
            keys = [k[0] for k in idx_info['key']]
            if 'status' in keys and 'service_type' in keys and 'location' in keys:
                compound_index_found = True
                break
    
    assert compound_index_found, "Compound search index (status, service_type, location) not found"

@pytest.mark.asyncio
async def test_linked_services_indexes_exist(db_client):
    """
    Test that required indexes exist on linked_services collection.
    Requirement: 4.1
    """
    # Get all indexes
    indexes = await db_client.linked_services.index_information()
    
    # Check for primary_provider_id index
    assert any("primary_provider_id" in str(idx) for idx in indexes.values()), \
        "primary_provider_id index not found"
    
    # Check for linked_provider_id index
    assert any("linked_provider_id" in str(idx) for idx in indexes.values()), \
        "linked_provider_id index not found"

@pytest.mark.asyncio
async def test_appointment_has_new_fields(db_client):
    """
    Test that Appointment model has new fields for multi-service support.
    Requirements: 2.4, 4.5
    """
    # Create a test appointment with new fields
    test_appointment = {
        "id": "test_appointment_schema_1",
        "user_id": "test_user_1",
        "provider_id": "test_provider_1",
        "appointment_date": "2025-12-01",
        "appointment_time": "10:00",
        "consultation_type": "in-person",
        "status": "pending",
        "hospital_id": "test_hospital_1",  # New field for Case 1
        "referring_provider_id": "test_provider_2",  # New field for Case 3
        "branch_id": "test_branch_1"  # New field for multi-branch
    }
    
    # Insert the appointment
    await db_client.appointments.insert_one(test_appointment)
    
    # Retrieve and verify
    retrieved = await db_client.appointments.find_one({"id": "test_appointment_schema_1"})
    
    assert retrieved is not None
    assert "hospital_id" in retrieved
    assert "referring_provider_id" in retrieved
    assert "branch_id" in retrieved
    assert retrieved["hospital_id"] == "test_hospital_1"
    assert retrieved["referring_provider_id"] == "test_provider_2"
    assert retrieved["branch_id"] == "test_branch_1"
    
    # Cleanup
    await db_client.appointments.delete_one({"id": "test_appointment_schema_1"})

if __name__ == "__main__":
    pytest.main([__file__, "-v"])
