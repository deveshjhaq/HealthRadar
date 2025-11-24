"""
Tests for hospital internal services query endpoint
Feature: multi-service-booking-system
Task: 2.2 Implement hospital internal services query
Requirements: 2.3
"""

import pytest
from fastapi.testclient import TestClient
from backend.server import app, db
import uuid
from datetime import datetime, timezone


@pytest.fixture
def client():
    """Create a test client"""
    return TestClient(app)


@pytest.fixture
async def cleanup_db():
    """Clean up test data after tests"""
    yield
    # Cleanup after tests
    await db.hospitals.delete_many({"name": {"$regex": "^Test Hospital"}})
    await db.providers.delete_many({"name": {"$regex": "^Test Provider"}})
    await db.users.delete_many({"email": {"$regex": "^test.*@hospital"}})


@pytest.mark.asyncio
async def test_get_hospital_providers_returns_linked_providers(client, cleanup_db):
    """
    Test that the endpoint returns all providers linked to a hospital
    Validates: Requirements 2.3
    """
    # Create a test hospital
    hospital_id = str(uuid.uuid4())
    hospital_data = {
        "id": hospital_id,
        "user_id": str(uuid.uuid4()),
        "name": "Test Hospital 1",
        "location": "Test City",
        "address": "123 Test St",
        "phone": "1234567890",
        "email": "test@hospital.com",
        "facilities": ["Emergency", "ICU"],
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.hospitals.insert_one(hospital_data)
    
    # Create providers linked to this hospital
    provider1_id = str(uuid.uuid4())
    provider1 = {
        "id": provider1_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "doctor",
        "name": "Test Provider Doctor",
        "location": "Test City",
        "address": "123 Test St",
        "parent_hospital_id": hospital_id,
        "is_independent": False,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(provider1)
    
    provider2_id = str(uuid.uuid4())
    provider2 = {
        "id": provider2_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "lab",
        "name": "Test Provider Lab",
        "location": "Test City",
        "address": "123 Test St",
        "parent_hospital_id": hospital_id,
        "is_independent": False,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(provider2)
    
    # Create an independent provider (should NOT be returned)
    independent_provider_id = str(uuid.uuid4())
    independent_provider = {
        "id": independent_provider_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "dentist",
        "name": "Test Provider Independent",
        "location": "Test City",
        "address": "456 Other St",
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(independent_provider)
    
    # Test the endpoint
    response = client.get(f"/api/hospitals/{hospital_id}/providers")
    
    assert response.status_code == 200
    providers = response.json()
    
    # Should return exactly 2 providers (the ones linked to the hospital)
    assert len(providers) == 2
    
    # Verify the returned providers are the correct ones
    provider_ids = [p["id"] for p in providers]
    assert provider1_id in provider_ids
    assert provider2_id in provider_ids
    assert independent_provider_id not in provider_ids
    
    # Verify all returned providers have the correct parent_hospital_id
    for provider in providers:
        assert provider["parent_hospital_id"] == hospital_id


@pytest.mark.asyncio
async def test_get_hospital_providers_empty_when_no_providers(client, cleanup_db):
    """
    Test that the endpoint returns empty list when hospital has no providers
    """
    # Create a test hospital with no providers
    hospital_id = str(uuid.uuid4())
    hospital_data = {
        "id": hospital_id,
        "user_id": str(uuid.uuid4()),
        "name": "Test Hospital Empty",
        "location": "Test City",
        "address": "123 Test St",
        "phone": "1234567890",
        "email": "test2@hospital.com",
        "facilities": [],
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.hospitals.insert_one(hospital_data)
    
    # Test the endpoint
    response = client.get(f"/api/hospitals/{hospital_id}/providers")
    
    assert response.status_code == 200
    providers = response.json()
    
    # Should return empty list
    assert len(providers) == 0


@pytest.mark.asyncio
async def test_get_hospital_providers_filters_by_parent_hospital_id(client, cleanup_db):
    """
    Test that the endpoint correctly filters providers by parent_hospital_id
    Validates: Requirements 2.3
    """
    # Create two hospitals
    hospital1_id = str(uuid.uuid4())
    hospital1_data = {
        "id": hospital1_id,
        "user_id": str(uuid.uuid4()),
        "name": "Test Hospital A",
        "location": "City A",
        "address": "123 A St",
        "phone": "1111111111",
        "email": "testa@hospital.com",
        "facilities": [],
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.hospitals.insert_one(hospital1_data)
    
    hospital2_id = str(uuid.uuid4())
    hospital2_data = {
        "id": hospital2_id,
        "user_id": str(uuid.uuid4()),
        "name": "Test Hospital B",
        "location": "City B",
        "address": "456 B St",
        "phone": "2222222222",
        "email": "testb@hospital.com",
        "facilities": [],
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.hospitals.insert_one(hospital2_data)
    
    # Create providers for hospital 1
    provider_h1_id = str(uuid.uuid4())
    provider_h1 = {
        "id": provider_h1_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "doctor",
        "name": "Test Provider H1",
        "location": "City A",
        "address": "123 A St",
        "parent_hospital_id": hospital1_id,
        "is_independent": False,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(provider_h1)
    
    # Create providers for hospital 2
    provider_h2_id = str(uuid.uuid4())
    provider_h2 = {
        "id": provider_h2_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "lab",
        "name": "Test Provider H2",
        "location": "City B",
        "address": "456 B St",
        "parent_hospital_id": hospital2_id,
        "is_independent": False,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    await db.providers.insert_one(provider_h2)
    
    # Test endpoint for hospital 1
    response1 = client.get(f"/api/hospitals/{hospital1_id}/providers")
    assert response1.status_code == 200
    providers1 = response1.json()
    assert len(providers1) == 1
    assert providers1[0]["id"] == provider_h1_id
    assert providers1[0]["parent_hospital_id"] == hospital1_id
    
    # Test endpoint for hospital 2
    response2 = client.get(f"/api/hospitals/{hospital2_id}/providers")
    assert response2.status_code == 200
    providers2 = response2.json()
    assert len(providers2) == 1
    assert providers2[0]["id"] == provider_h2_id
    assert providers2[0]["parent_hospital_id"] == hospital2_id
