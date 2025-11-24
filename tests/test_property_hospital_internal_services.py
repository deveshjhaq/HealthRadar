"""
Property-Based Tests for Hospital Internal Services Display
Feature: multi-service-booking-system, Property 4: Hospital internal services display
Validates: Requirements 2.3
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def hospital_with_providers(draw):
    """Generate a hospital with multiple providers of different service types"""
    hospital_id = str(uuid.uuid4())
    
    hospital = {
        "id": hospital_id,
        "user_id": str(uuid.uuid4()),
        "name": draw(st.text(min_size=5, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll', 'Nd'), whitelist_characters=' '))),
        "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "address": draw(st.text(min_size=10, max_size=100)),
        "phone": draw(st.from_regex(r'\d{10}', fullmatch=True)),
        "email": f"test{draw(st.integers(min_value=1000, max_value=9999))}@hospital.com",
        "facilities": draw(st.lists(st.text(min_size=3, max_size=20), min_size=0, max_size=5)),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Generate multiple providers with different service types
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    num_providers = draw(st.integers(min_value=1, max_value=5))
    
    providers = []
    for i in range(num_providers):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": draw(st.sampled_from(service_types)),
            "name": f"Provider {i} " + draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": hospital["location"],
            "address": hospital["address"],
            "parent_hospital_id": hospital_id,
            "is_independent": False,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        providers.append(provider)
    
    return hospital, providers


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(data=hospital_with_providers())
@pytest.mark.asyncio
async def test_property_hospital_internal_services_display(data):
    """
    Feature: multi-service-booking-system, Property 4: Hospital internal services display
    
    Property: For any hospital with internal services, retrieving the hospital profile 
    should return all associated providers regardless of service type.
    
    Validates: Requirements 2.3
    """
    hospital, providers = data
    hospital_id = hospital["id"]
    
    try:
        # Insert the hospital
        await db.hospitals.insert_one(hospital)
        
        # Insert all providers
        if providers:
            await db.providers.insert_many(providers)
        
        # Query the hospital's providers (simulating the endpoint behavior)
        hospital_providers = await db.providers.find(
            {"parent_hospital_id": hospital_id},
            {"_id": 0}
        ).to_list(1000)
        
        # Property assertion 1: All inserted providers should be returned
        assert len(hospital_providers) == len(providers), \
            f"Expected {len(providers)} providers, but got {len(hospital_providers)}"
        
        # Property assertion 2: All returned providers should have the correct parent_hospital_id
        for p in hospital_providers:
            assert p["parent_hospital_id"] == hospital_id, \
                f"Provider {p['id']} has incorrect parent_hospital_id: {p['parent_hospital_id']} != {hospital_id}"
        
        # Property assertion 3: All service types should be included (no filtering by service type)
        returned_provider_ids = {p["id"] for p in hospital_providers}
        expected_provider_ids = {p["id"] for p in providers}
        
        assert returned_provider_ids == expected_provider_ids, \
            f"Mismatch in provider IDs. Expected: {expected_provider_ids}, Got: {returned_provider_ids}"
        
        # Property assertion 4: Verify all service types are represented
        returned_service_types = {p["service_type"] for p in hospital_providers}
        expected_service_types = {p["service_type"] for p in providers}
        
        assert returned_service_types == expected_service_types, \
            f"Service types mismatch. Expected: {expected_service_types}, Got: {returned_service_types}"
    
    finally:
        # Cleanup: Delete the test data
        await db.hospitals.delete_one({"id": hospital_id})
        await db.providers.delete_many({"parent_hospital_id": hospital_id})
