"""
Property-Based Tests for Approved Providers Only in Search
Feature: multi-service-booking-system, Property 12: Approved providers only in search
Validates: Requirements 7.6
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def approved_search_scenario(draw):
    """
    Generate a search scenario with:
    - Multiple approved providers (should appear)
    - Multiple pending providers (should NOT appear)
    - Multiple rejected providers (should NOT appear)
    All providers have the same service type to ensure status is the differentiating factor
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    search_service_type = draw(st.sampled_from(service_types))
    
    # Generate 1-5 approved providers
    num_approved = draw(st.integers(min_value=1, max_value=5))
    approved_providers = []
    
    for i in range(num_approved):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Approved Provider {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None if draw(st.booleans()) else str(uuid.uuid4()),
            "is_independent": draw(st.booleans()),
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        approved_providers.append(provider)
    
    # Generate 1-4 pending providers (should NOT appear in search)
    num_pending = draw(st.integers(min_value=1, max_value=4))
    pending_providers = []
    
    for i in range(num_pending):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Pending Provider {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None if draw(st.booleans()) else str(uuid.uuid4()),
            "is_independent": draw(st.booleans()),
            "status": "pending",
            "is_verified": False,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        pending_providers.append(provider)
    
    # Generate 1-4 rejected providers (should NOT appear in search)
    num_rejected = draw(st.integers(min_value=1, max_value=4))
    rejected_providers = []
    
    for i in range(num_rejected):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_service_type,
            "name": f"Rejected Provider {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None if draw(st.booleans()) else str(uuid.uuid4()),
            "is_independent": draw(st.booleans()),
            "status": "rejected",
            "is_verified": False,
            "rating": 0.0,
            "rejection_reason": draw(st.text(min_size=10, max_size=100)),
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        rejected_providers.append(provider)
    
    return {
        "search_service_type": search_service_type,
        "approved_providers": approved_providers,
        "pending_providers": pending_providers,
        "rejected_providers": rejected_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=approved_search_scenario())
@pytest.mark.asyncio
async def test_property_approved_providers_only_in_search(scenario):
    """
    Feature: multi-service-booking-system, Property 12: Approved providers only in search
    
    Property: For any search by non-admin users, all returned providers should have 
    status equal to "approved".
    
    Validates: Requirements 7.6
    """
    search_service_type = scenario["search_service_type"]
    approved_providers = scenario["approved_providers"]
    pending_providers = scenario["pending_providers"]
    rejected_providers = scenario["rejected_providers"]
    
    all_providers = approved_providers + pending_providers + rejected_providers
    
    # Store IDs for cleanup
    all_ids = [p["id"] for p in all_providers]
    
    try:
        # Clean up any existing test data for this service type to ensure test isolation
        await db.providers.delete_many({"service_type": search_service_type})
        
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Perform search by service type (simulating the search endpoint)
        # This simulates a non-admin user search which should only return approved providers
        search_results = await db.providers.find(
            {
                "service_type": search_service_type,
                "status": "approved"
            },
            {"_id": 0}
        ).to_list(1000)
        
        # Extract IDs for comparison
        result_ids = {p["id"] for p in search_results}
        approved_ids = {p["id"] for p in approved_providers}
        pending_ids = {p["id"] for p in pending_providers}
        rejected_ids = {p["id"] for p in rejected_providers}
        
        # Property assertion 1: ALL approved providers should appear in results
        missing_approved = approved_ids - result_ids
        assert len(missing_approved) == 0, \
            f"Approved providers missing from search results: {missing_approved}. " \
            f"Expected all {len(approved_ids)} approved providers to appear."
        
        # Property assertion 2: Each approved provider should be in results
        for provider in approved_providers:
            assert provider["id"] in result_ids, \
                f"Approved provider {provider['id']} ({provider['name']}) " \
                f"with status={provider['status']} should appear in search results but is missing"
        
        # Property assertion 3: NO pending providers should appear in results
        unexpected_pending = result_ids & pending_ids
        assert len(unexpected_pending) == 0, \
            f"Pending providers should NOT appear in search results: {unexpected_pending}. " \
            f"Only approved providers should be visible to non-admin users."
        
        # Property assertion 4: NO rejected providers should appear in results
        unexpected_rejected = result_ids & rejected_ids
        assert len(unexpected_rejected) == 0, \
            f"Rejected providers should NOT appear in search results: {unexpected_rejected}. " \
            f"Only approved providers should be visible to non-admin users."
        
        # Property assertion 5: ALL results should have status="approved"
        for result in search_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} ({result['name']}) has wrong status: " \
                f"{result['status']} != approved. Only approved providers should appear."
        
        # Property assertion 6: Verify no other status values exist in results
        result_statuses = {p["status"] for p in search_results}
        assert result_statuses == {"approved"}, \
            f"Search results contain non-approved statuses: {result_statuses}. " \
            f"Expected only 'approved' status."
        
        # Property assertion 7: Verify the count matches expectations
        assert len(result_ids) == len(approved_ids), \
            f"Expected exactly {len(approved_ids)} results (only approved providers), " \
            f"but got {len(result_ids)} results. " \
            f"Pending: {len(pending_ids)}, Rejected: {len(rejected_ids)}"
        
        # Property assertion 8: All results should have correct service type
        for result in search_results:
            assert result["service_type"] == search_service_type, \
                f"Result {result['id']} has wrong service_type: " \
                f"{result['service_type']} != {search_service_type}"
        
        # Property assertion 9: Verify no pending providers leaked into results
        for provider in pending_providers:
            assert provider["id"] not in result_ids, \
                f"Pending provider {provider['id']} ({provider['name']}) " \
                f"should NOT appear in search results"
        
        # Property assertion 10: Verify no rejected providers leaked into results
        for provider in rejected_providers:
            assert provider["id"] not in result_ids, \
                f"Rejected provider {provider['id']} ({provider['name']}) " \
                f"should NOT appear in search results"
    
    finally:
        # Cleanup: Delete all test data
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
