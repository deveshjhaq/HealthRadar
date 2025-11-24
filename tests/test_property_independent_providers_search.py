"""
Property-Based Tests for Independent Providers in Search
Feature: multi-service-booking-system, Property 6: Independent providers in search
Validates: Requirements 3.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def search_scenario(draw):
    """
    Generate a search scenario with:
    - A service type to search for
    - Multiple independent providers of that type (approved)
    - Multiple hospital-affiliated providers of that type (approved)
    - Some providers of different types (should not appear)
    - Some pending/rejected providers (should not appear)
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    search_service_type = draw(st.sampled_from(service_types))
    
    # Generate 1-5 independent providers of the search type (approved)
    num_independent = draw(st.integers(min_value=1, max_value=5))
    independent_providers = []
    
    for i in range(num_independent):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Independent {search_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        independent_providers.append(provider)
    
    # Generate 0-3 hospital-affiliated providers of the search type (approved)
    num_hospital = draw(st.integers(min_value=0, max_value=3))
    hospital_providers = []
    
    for i in range(num_hospital):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Hospital {search_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": str(uuid.uuid4()),
            "is_independent": False,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        hospital_providers.append(provider)
    
    # Generate 0-2 providers of different types (should not appear in search)
    num_other_type = draw(st.integers(min_value=0, max_value=2))
    other_type_providers = []
    
    for i in range(num_other_type):
        other_type = draw(st.sampled_from([t for t in service_types if t != search_service_type]))
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": other_type,
            "name": f"Other Type {other_type} {i}",
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        other_type_providers.append(provider)
    
    # Generate 0-2 pending/rejected providers of the search type (should not appear)
    num_non_approved = draw(st.integers(min_value=0, max_value=2))
    non_approved_providers = []
    
    for i in range(num_non_approved):
        status = draw(st.sampled_from(["pending", "rejected"]))
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Non-Approved {search_service_type} {i}",
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": status,
            "is_verified": False,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        non_approved_providers.append(provider)
    
    return {
        "search_service_type": search_service_type,
        "independent_providers": independent_providers,
        "hospital_providers": hospital_providers,
        "other_type_providers": other_type_providers,
        "non_approved_providers": non_approved_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=search_scenario())
@pytest.mark.asyncio
async def test_property_independent_providers_in_search(scenario):
    """
    Feature: multi-service-booking-system, Property 6: Independent providers in search
    
    Property: For any search by service type, all independent providers of that type 
    with approved status should appear in results.
    
    Validates: Requirements 3.2
    """
    search_service_type = scenario["search_service_type"]
    independent_providers = scenario["independent_providers"]
    hospital_providers = scenario["hospital_providers"]
    other_type_providers = scenario["other_type_providers"]
    non_approved_providers = scenario["non_approved_providers"]
    
    all_providers = (
        independent_providers + 
        hospital_providers + 
        other_type_providers + 
        non_approved_providers
    )
    
    try:
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Perform search by service type (simulating the search endpoint)
        search_results = await db.providers.find(
            {
                "service_type": search_service_type,
                "status": "approved"
            },
            {"_id": 0}
        ).to_list(1000)
        
        # Extract IDs for comparison
        result_ids = {p["id"] for p in search_results}
        independent_ids = {p["id"] for p in independent_providers}
        hospital_ids = {p["id"] for p in hospital_providers}
        other_type_ids = {p["id"] for p in other_type_providers}
        non_approved_ids = {p["id"] for p in non_approved_providers}
        
        # Property assertion 1: ALL independent providers of the search type should appear
        missing_independent = independent_ids - result_ids
        assert len(missing_independent) == 0, \
            f"Independent providers missing from search results: {missing_independent}. " \
            f"Expected all {len(independent_ids)} independent providers to appear."
        
        # Property assertion 2: All independent providers should be in results
        for provider in independent_providers:
            assert provider["id"] in result_ids, \
                f"Independent provider {provider['id']} ({provider['name']}) " \
                f"with service_type={provider['service_type']} and status={provider['status']} " \
                f"should appear in search results but is missing"
        
        # Property assertion 3: Hospital-affiliated providers should also appear (they're approved too)
        for provider in hospital_providers:
            assert provider["id"] in result_ids, \
                f"Hospital-affiliated provider {provider['id']} should also appear in search results"
        
        # Property assertion 4: Providers of other types should NOT appear
        unexpected_other_types = result_ids & other_type_ids
        assert len(unexpected_other_types) == 0, \
            f"Providers of other service types should not appear: {unexpected_other_types}"
        
        # Property assertion 5: Non-approved providers should NOT appear
        unexpected_non_approved = result_ids & non_approved_ids
        assert len(unexpected_non_approved) == 0, \
            f"Non-approved providers should not appear: {unexpected_non_approved}"
        
        # Property assertion 6: All results should have correct service type
        for result in search_results:
            assert result["service_type"] == search_service_type, \
                f"Result {result['id']} has wrong service_type: {result['service_type']} != {search_service_type}"
        
        # Property assertion 7: All results should be approved
        for result in search_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} has wrong status: {result['status']} != approved"
        
        # Property assertion 8: Verify is_independent flag is correct for independent providers
        for result in search_results:
            if result["id"] in independent_ids:
                assert result["is_independent"] is True, \
                    f"Independent provider {result['id']} should have is_independent=True"
                assert result["parent_hospital_id"] is None, \
                    f"Independent provider {result['id']} should have parent_hospital_id=None"
    
    finally:
        # Cleanup: Delete all test data
        all_ids = [p["id"] for p in all_providers]
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
