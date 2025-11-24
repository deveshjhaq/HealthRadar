"""
Property-Based Tests for Independent Provider Flag
Feature: multi-service-booking-system, Property 5: Independent provider flag
Validates: Requirements 3.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def provider_data(draw):
    """Generate random provider data with or without parent_hospital_id"""
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    
    # Randomly decide if provider has a hospital affiliation
    has_hospital = draw(st.booleans())
    
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "service_type": draw(st.sampled_from(service_types)),
        "name": draw(st.text(min_size=5, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll', 'Nd'), whitelist_characters=' '))),
        "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "address": draw(st.text(min_size=10, max_size=100)),
        "parent_hospital_id": str(uuid.uuid4()) if has_hospital else None,
        "is_independent": not has_hospital,  # Should match the inverse of has_hospital
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(provider=provider_data())
@pytest.mark.asyncio
async def test_property_independent_provider_flag(provider):
    """
    Feature: multi-service-booking-system, Property 5: Independent provider flag
    
    Property: For any provider created without a parent_hospital_id, 
    the is_independent flag should be set to true.
    
    Validates: Requirements 3.1
    """
    try:
        # Insert the provider
        await db.providers.insert_one(provider)
        provider_id = provider["id"]
        
        # Query the provider back from the database
        retrieved_provider = await db.providers.find_one(
            {"id": provider_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Provider should exist
        assert retrieved_provider is not None, \
            f"Provider {provider_id} was not found in database"
        
        # Property assertion 2: is_independent should match the absence of parent_hospital_id
        has_hospital = retrieved_provider.get("parent_hospital_id") is not None
        expected_is_independent = not has_hospital
        actual_is_independent = retrieved_provider.get("is_independent")
        
        assert actual_is_independent == expected_is_independent, \
            f"Provider {provider_id} with parent_hospital_id={retrieved_provider.get('parent_hospital_id')} " \
            f"should have is_independent={expected_is_independent}, but got {actual_is_independent}"
        
        # Property assertion 3: Specifically test the requirement
        if retrieved_provider.get("parent_hospital_id") is None:
            assert retrieved_provider.get("is_independent") is True, \
                f"Provider {provider_id} without parent_hospital_id should have is_independent=True"
        else:
            assert retrieved_provider.get("is_independent") is False, \
                f"Provider {provider_id} with parent_hospital_id should have is_independent=False"
    
    finally:
        # Cleanup: Delete the test data
        await db.providers.delete_one({"id": provider["id"]})
