"""
Property-Based Tests for Linked Service Filtering
Feature: multi-service-booking-system, Property 7: Linked service filtering
Validates: Requirements 4.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def linked_service_scenario(draw):
    """
    Generate a scenario with:
    - A primary provider (e.g., a doctor)
    - Multiple linked providers of a specific type (e.g., labs)
    - Multiple non-linked providers of the same type (should be filtered out)
    - Providers of different types (should not appear)
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    
    # Primary provider (the one making referrals)
    primary_service_type = draw(st.sampled_from(service_types))
    primary_provider = {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "service_type": primary_service_type,
        "name": f"Primary {primary_service_type} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
        "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "address": draw(st.text(min_size=10, max_size=100)),
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Choose a service type for linked services (different from primary)
    linked_service_type = draw(st.sampled_from([t for t in service_types if t != primary_service_type]))
    
    # Generate 1-5 linked providers of the chosen type
    num_linked = draw(st.integers(min_value=1, max_value=5))
    linked_providers = []
    linked_service_relationships = []
    
    for i in range(num_linked):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": linked_service_type,
            "name": f"Linked {linked_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        linked_providers.append(provider)
        
        # Create linked service relationship
        relationship = {
            "id": str(uuid.uuid4()),
            "primary_provider_id": primary_provider["id"],
            "linked_provider_id": provider["id"],
            "service_type": linked_service_type,
            "is_exclusive": draw(st.booleans()),
            "restrictions": {
                "only_through_referral": draw(st.booleans()),
                "visible_in_search": draw(st.booleans())
            },
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        linked_service_relationships.append(relationship)
    
    # Generate 1-5 non-linked providers of the SAME type (should be filtered out)
    num_non_linked = draw(st.integers(min_value=1, max_value=5))
    non_linked_providers = []
    
    for i in range(num_non_linked):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": linked_service_type,  # Same type as linked providers
            "name": f"Non-Linked {linked_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        non_linked_providers.append(provider)
    
    # Generate 0-3 providers of different types (should not appear)
    num_other_type = draw(st.integers(min_value=0, max_value=3))
    other_type_providers = []
    
    for i in range(num_other_type):
        other_type = draw(st.sampled_from([t for t in service_types if t not in [primary_service_type, linked_service_type]]))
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
    
    return {
        "primary_provider": primary_provider,
        "linked_service_type": linked_service_type,
        "linked_providers": linked_providers,
        "linked_service_relationships": linked_service_relationships,
        "non_linked_providers": non_linked_providers,
        "other_type_providers": other_type_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=linked_service_scenario())
@pytest.mark.asyncio
async def test_property_linked_service_filtering(scenario):
    """
    Feature: multi-service-booking-system, Property 7: Linked service filtering
    
    Property: For any provider with linked services, booking flow should display 
    only those linked services and exclude other providers of the same type.
    
    Validates: Requirements 4.2
    """
    primary_provider = scenario["primary_provider"]
    linked_service_type = scenario["linked_service_type"]
    linked_providers = scenario["linked_providers"]
    linked_service_relationships = scenario["linked_service_relationships"]
    non_linked_providers = scenario["non_linked_providers"]
    other_type_providers = scenario["other_type_providers"]
    
    all_providers = [primary_provider] + linked_providers + non_linked_providers + other_type_providers
    
    try:
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Insert linked service relationships
        if linked_service_relationships:
            await db.linked_services.insert_many(linked_service_relationships)
        
        # Simulate the booking flow: Get providers for booking context
        # This simulates the endpoint: GET /api/providers/booking-context/{primary_provider_id}
        query = {"primary_provider_id": primary_provider["id"]}
        
        # Get all linked service relationships for this primary provider
        linked_services = await db.linked_services.find(query, {"_id": 0}).to_list(1000)
        
        # Get the linked provider IDs
        linked_provider_ids = [ls['linked_provider_id'] for ls in linked_services]
        
        # Fetch only the linked providers (filtering out non-linked providers)
        provider_query = {
            "id": {"$in": linked_provider_ids},
            "status": "approved"
        }
        
        booking_results = await db.providers.find(provider_query, {"_id": 0}).to_list(1000)
        
        # Extract IDs for comparison
        result_ids = {p["id"] for p in booking_results}
        linked_ids = {p["id"] for p in linked_providers}
        non_linked_ids = {p["id"] for p in non_linked_providers}
        other_type_ids = {p["id"] for p in other_type_providers}
        
        # Property assertion 1: ALL linked providers should appear in booking results
        missing_linked = linked_ids - result_ids
        assert len(missing_linked) == 0, \
            f"Linked providers missing from booking results: {missing_linked}. " \
            f"Expected all {len(linked_ids)} linked providers to appear in booking flow."
        
        # Property assertion 2: Each linked provider should be in results
        for provider in linked_providers:
            assert provider["id"] in result_ids, \
                f"Linked provider {provider['id']} ({provider['name']}) " \
                f"should appear in booking flow but is missing"
        
        # Property assertion 3: NON-LINKED providers of the SAME type should NOT appear
        unexpected_non_linked = result_ids & non_linked_ids
        assert len(unexpected_non_linked) == 0, \
            f"Non-linked providers of type {linked_service_type} should NOT appear in booking flow: {unexpected_non_linked}. " \
            f"Only linked providers should be shown."
        
        # Property assertion 4: Providers of OTHER types should NOT appear
        unexpected_other_types = result_ids & other_type_ids
        assert len(unexpected_other_types) == 0, \
            f"Providers of other service types should not appear in booking flow: {unexpected_other_types}"
        
        # Property assertion 5: Result count should equal linked provider count
        assert len(result_ids) == len(linked_ids), \
            f"Booking flow should show exactly {len(linked_ids)} linked providers, " \
            f"but got {len(result_ids)} providers"
        
        # Property assertion 6: All results should be approved
        for result in booking_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} has wrong status: {result['status']} != approved"
        
        # Property assertion 7: All results should have the correct service type
        for result in booking_results:
            assert result["service_type"] == linked_service_type, \
                f"Result {result['id']} has wrong service_type: {result['service_type']} != {linked_service_type}"
        
        # Property assertion 8: Test with service_type filter
        # Simulate: GET /api/providers/booking-context/{primary_provider_id}?service_type={linked_service_type}
        query_with_type = {
            "primary_provider_id": primary_provider["id"],
            "service_type": linked_service_type
        }
        
        linked_services_filtered = await db.linked_services.find(query_with_type, {"_id": 0}).to_list(1000)
        linked_provider_ids_filtered = [ls['linked_provider_id'] for ls in linked_services_filtered]
        
        provider_query_filtered = {
            "id": {"$in": linked_provider_ids_filtered},
            "status": "approved"
        }
        
        booking_results_filtered = await db.providers.find(provider_query_filtered, {"_id": 0}).to_list(1000)
        result_ids_filtered = {p["id"] for p in booking_results_filtered}
        
        # With service_type filter, results should be the same (since all linked providers are of the same type)
        assert result_ids_filtered == result_ids, \
            f"Filtering by service_type should return the same results when all linked providers are of that type"
        
        # Property assertion 9: Verify linked service relationships exist
        for linked_provider in linked_providers:
            relationship = await db.linked_services.find_one({
                "primary_provider_id": primary_provider["id"],
                "linked_provider_id": linked_provider["id"]
            }, {"_id": 0})
            
            assert relationship is not None, \
                f"Linked service relationship should exist for provider {linked_provider['id']}"
            assert relationship["service_type"] == linked_service_type, \
                f"Relationship service_type should match: {relationship['service_type']} != {linked_service_type}"
    
    finally:
        # Cleanup: Delete all test data
        all_ids = [p["id"] for p in all_providers]
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
        
        relationship_ids = [r["id"] for r in linked_service_relationships]
        if relationship_ids:
            await db.linked_services.delete_many({"id": {"$in": relationship_ids}})
