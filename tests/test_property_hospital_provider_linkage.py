"""
Property-Based Tests for Hospital-Provider Linkage
Feature: multi-service-booking-system, Property 3: Hospital-provider linkage
Validates: Requirements 2.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def hospital_data(draw):
    """Generate random hospital data"""
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "name": draw(st.text(min_size=5, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll', 'Nd'), whitelist_characters=' '))),
        "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "address": draw(st.text(min_size=10, max_size=100)),
        "phone": draw(st.from_regex(r'\d{10}', fullmatch=True)),
        "email": f"test{draw(st.integers(min_value=1000, max_value=9999))}@hospital.com",
        "facilities": draw(st.lists(st.text(min_size=3, max_size=20), min_size=0, max_size=5)),
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(hospital=hospital_data())
@pytest.mark.asyncio
async def test_property_hospital_provider_linkage(hospital):
    """
    Feature: multi-service-booking-system, Property 3: Hospital-provider linkage
    
    Property: For any provider created with a parent_hospital_id, 
    querying that hospital's providers should include the newly created provider.
    
    Validates: Requirements 2.2
    """
    try:
        # Insert the hospital
        await db.hospitals.insert_one(hospital)
        hospital_id = hospital["id"]
        
        # Generate a provider linked to this hospital
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": "doctor",
            "name": "Test Provider",
            "location": "Test City",
            "address": "123 Test St",
            "parent_hospital_id": hospital_id,
            "is_independent": False,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        
        # Insert the provider
        await db.providers.insert_one(provider)
        provider_id = provider["id"]
        
        # Query the hospital's providers
        hospital_providers = await db.providers.find(
            {"parent_hospital_id": hospital_id},
            {"_id": 0}
        ).to_list(1000)
        
        # Property assertion: The newly created provider should be in the hospital's providers
        provider_ids = [p["id"] for p in hospital_providers]
        assert provider_id in provider_ids, \
            f"Provider {provider_id} with parent_hospital_id {hospital_id} not found in hospital's providers"
        
        # Additional assertion: All returned providers should have the correct parent_hospital_id
        for p in hospital_providers:
            assert p["parent_hospital_id"] == hospital_id, \
                f"Provider {p['id']} has incorrect parent_hospital_id: {p['parent_hospital_id']} != {hospital_id}"
    
    finally:
        # Cleanup: Delete the test data
        await db.hospitals.delete_one({"id": hospital["id"]})
        await db.providers.delete_many({"parent_hospital_id": hospital["id"]})
