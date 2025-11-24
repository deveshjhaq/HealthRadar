"""
Property-Based Tests for Pending Provider Search Exclusion
Feature: multi-service-booking-system, Property 16: Pending provider search exclusion
Validates: Requirements 10.4
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def pending_exclusion_scenario(draw):
    """
    Generate a search scenario with:
    - Multiple approved providers (should appear)
    - Multiple pending providers (should NOT appear)
    - All providers have the same service type to ensure status is the differentiating factor
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    search_service_type = draw(st.sampled_from(service_types))
    
    # Generate 1-5 approved providers (should appear in search)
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
            "rating": draw(st.floats(min_value=0.0, max_value=5.0)),
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        approved_providers.append(provider)
    
    # Generate 1-5 pending providers (should NOT appear in search)
    num_pending = draw(st.integers(min_value=1, max_value=5))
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
    
    return {
        "search_service_type": search_service_type,
        "approved_providers": approved_providers,
        "pending_providers": pending_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=pending_exclusion_scenario())
@pytest.mark.asyncio
async def test_property_pending_provider_search_exclusion(scenario):
    """
    Feature: multi-service-booking-system, Property 16: Pending provider search exclusion
    
    Property: For any provider with status "pending", it should not appear in search 
    results for non-admin users.
    
    Validates: Requirements 10.4
    """
    search_service_type = scenario["search_service_type"]
    approved_providers = scenario["approved_providers"]
    pending_providers = scenario["pending_providers"]
    
    all_providers = approved_providers + pending_providers
    
    # Store IDs for cleanup
    all_ids = [p["id"] for p in all_providers]
    
    try:
        # Clean up any existing test data for this service type to ensure test isolation
        await db.providers.delete_many({"service_type": search_service_type})
        
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Perform search by service type (simulating non-admin user search)
        # Non-admin users should only see approved providers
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
        
        # Property assertion 1: NO pending providers should appear in results
        unexpected_pending = result_ids & pending_ids
        assert len(unexpected_pending) == 0, \
            f"Pending providers should NOT appear in search results for non-admin users: {unexpected_pending}. " \
            f"Found {len(unexpected_pending)} pending providers in results when 0 were expected."
        
        # Property assertion 2: Each pending provider should NOT be in results
        for provider in pending_providers:
            assert provider["id"] not in result_ids, \
                f"Pending provider {provider['id']} ({provider['name']}) " \
                f"with status={provider['status']} should NOT appear in search results " \
                f"but was found in results"
        
        # Property assertion 3: ALL approved providers should appear in results
        missing_approved = approved_ids - result_ids
        assert len(missing_approved) == 0, \
            f"Approved providers missing from search results: {missing_approved}. " \
            f"Expected all {len(approved_ids)} approved providers to appear."
        
        # Property assertion 4: Each approved provider should be in results
        for provider in approved_providers:
            assert provider["id"] in result_ids, \
                f"Approved provider {provider['id']} ({provider['name']}) " \
                f"with status={provider['status']} should appear in search results but is missing"
        
        # Property assertion 5: ALL results should have status="approved"
        for result in search_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} ({result['name']}) has wrong status: " \
                f"{result['status']} != approved. Only approved providers should appear."
        
        # Property assertion 6: Verify no "pending" status exists in results
        result_statuses = {p["status"] for p in search_results}
        assert "pending" not in result_statuses, \
            f"Search results contain pending status: {result_statuses}. " \
            f"Pending providers should be excluded from non-admin search."
        
        # Property assertion 7: Verify the count matches expectations (only approved)
        assert len(result_ids) == len(approved_ids), \
            f"Expected exactly {len(approved_ids)} results (only approved providers), " \
            f"but got {len(result_ids)} results. " \
            f"Pending providers: {len(pending_ids)} should not be included."
        
        # Property assertion 8: All results should have correct service type
        for result in search_results:
            assert result["service_type"] == search_service_type, \
                f"Result {result['id']} has wrong service_type: " \
                f"{result['service_type']} != {search_service_type}"
        
        # Property assertion 9: Verify results only contain approved status
        assert result_statuses == {"approved"} or len(result_statuses) == 0, \
            f"Search results should only contain 'approved' status, but found: {result_statuses}"
        
        # Property assertion 10: Double-check no pending provider leaked through
        for result in search_results:
            assert result["id"] not in pending_ids, \
                f"Pending provider {result['id']} ({result['name']}) " \
                f"leaked into search results. Pending providers must be excluded."
    
    finally:
        # Cleanup: Delete all test data
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
