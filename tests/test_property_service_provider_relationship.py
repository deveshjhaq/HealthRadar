"""
Property-Based Tests for Service-Provider One-to-One Relationship
Feature: multi-service-booking-system, Property 15: Service-provider one-to-one relationship
Validates: Requirements 9.5
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def provider_data(draw):
    """Generate random provider data"""
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "service_type": draw(st.sampled_from(["doctor", "dentist", "lab", "ultrasound", "other"])),
        "name": draw(st.text(min_size=3, max_size=50, alphabet=st.characters(whitelist_categories=('L', 'N')))),
        "location": draw(st.text(min_size=3, max_size=50, alphabet=st.characters(whitelist_categories=('L', 'N')))),
        "address": draw(st.text(min_size=5, max_size=100, alphabet=st.characters(whitelist_categories=('L', 'N', 'P')))),
        "status": "approved",
        "is_independent": True,
        "rating": 0.0,
        "is_verified": False,
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@st.composite
def service_data(draw, provider_id):
    """Generate random service data with a specific provider_id"""
    return {
        "id": str(uuid.uuid4()),
        "provider_id": provider_id,
        "name": draw(st.text(min_size=3, max_size=50, alphabet=st.characters(whitelist_categories=('L', 'N')))),
        "description": draw(st.one_of(st.none(), st.text(min_size=0, max_size=200))),
        "price": draw(st.floats(min_value=10.0, max_value=10000.0, allow_nan=False, allow_infinity=False)),
        "duration_minutes": draw(st.integers(min_value=15, max_value=240)),
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(provider=provider_data(), service_gen=st.data())
@pytest.mark.asyncio
async def test_property_service_provider_one_to_one_relationship(provider, service_gen):
    """
    Feature: multi-service-booking-system, Property 15: Service-provider one-to-one relationship
    
    Property: For any service in the database, it should have exactly one provider_id 
    and that provider should exist.
    
    Validates: Requirements 9.5
    """
    provider_id = None
    service_id = None
    
    try:
        # Insert the provider first
        await db.providers.insert_one(provider)
        provider_id = provider["id"]
        
        # Generate service data with the provider_id
        service = service_gen.draw(service_data(provider_id))
        service_id = service["id"]
        
        # Insert the service
        await db.services.insert_one(service)
        
        # Query the service back from the database
        retrieved_service = await db.services.find_one(
            {"id": service_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Service should exist
        assert retrieved_service is not None, \
            f"Service {service_id} was not found in database"
        
        # Property assertion 2: Service must have exactly one provider_id field
        assert "provider_id" in retrieved_service, \
            "Service is missing provider_id field"
        
        assert retrieved_service["provider_id"] is not None, \
            "Service provider_id cannot be None"
        
        assert isinstance(retrieved_service["provider_id"], str), \
            f"Service provider_id must be a string, got {type(retrieved_service['provider_id'])}"
        
        # Property assertion 3: The provider_id should match the one we inserted
        assert retrieved_service["provider_id"] == provider_id, \
            f"Service provider_id mismatch: expected {provider_id}, got {retrieved_service['provider_id']}"
        
        # Property assertion 4: The provider referenced by provider_id must exist
        referenced_provider = await db.providers.find_one(
            {"id": retrieved_service["provider_id"]},
            {"_id": 0}
        )
        
        assert referenced_provider is not None, \
            f"Provider {retrieved_service['provider_id']} referenced by service does not exist"
        
        # Property assertion 5: Verify the provider_id is a valid UUID
        try:
            uuid.UUID(retrieved_service["provider_id"])
        except (ValueError, TypeError, AttributeError):
            pytest.fail(f"provider_id is not a valid UUID: {retrieved_service['provider_id']}")
        
        # Property assertion 6: Verify service has all required fields
        required_fields = ["id", "provider_id", "name", "price", "duration_minutes"]
        for field in required_fields:
            assert field in retrieved_service, \
                f"Required field '{field}' is missing from service"
        
        # Property assertion 7: Verify price is a valid number
        assert isinstance(retrieved_service["price"], (int, float)), \
            f"Service price must be a number, got {type(retrieved_service['price'])}"
        assert retrieved_service["price"] > 0, \
            f"Service price must be positive, got {retrieved_service['price']}"
        
        # Property assertion 8: Verify duration_minutes is a valid positive integer
        assert isinstance(retrieved_service["duration_minutes"], int), \
            f"Service duration_minutes must be an integer, got {type(retrieved_service['duration_minutes'])}"
        assert retrieved_service["duration_minutes"] > 0, \
            f"Service duration_minutes must be positive, got {retrieved_service['duration_minutes']}"
    
    finally:
        # Cleanup: Delete the test data
        if service_id:
            await db.services.delete_one({"id": service_id})
        if provider_id:
            await db.providers.delete_one({"id": provider_id})
