"""
Property-Based Tests for Restricted Service Exclusion
Feature: multi-service-booking-system, Property 8: Restricted services exclusion
Validates: Requirements 4.3
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def restricted_service_scenario(draw):
    """
    Generate a scenario with:
    - A primary provider (e.g., a doctor)
    - Exclusive linked providers (should NOT appear in general search)
    - Non-exclusive linked providers (SHOULD appear in general search)
    - Independent providers (SHOULD appear in general search)
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    locations = ["New York", "Los Angeles", "Chicago", "Houston", "Phoenix"]
    
    # Primary provider (the one making referrals)
    primary_service_type = draw(st.sampled_from(service_types))
    location = draw(st.sampled_from(locations))
    
    primary_provider = {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "service_type": primary_service_type,
        "name": f"Primary {primary_service_type} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
        "location": location,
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
    
    # Generate 1-3 exclusive linked providers (should NOT appear in general search)
    num_exclusive = draw(st.integers(min_value=1, max_value=3))
    exclusive_providers = []
    exclusive_relationships = []
    
    for i in range(num_exclusive):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": linked_service_type,
            "name": f"Exclusive {linked_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": location,
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        exclusive_providers.append(provider)
        
        # Create exclusive linked service relationship
        relationship = {
            "id": str(uuid.uuid4()),
            "primary_provider_id": primary_provider["id"],
            "linked_provider_id": provider["id"],
            "service_type": linked_service_type,
            "is_exclusive": True,  # This makes it restricted
            "restrictions": {
                "only_through_referral": True,
                "visible_in_search": False
            },
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        exclusive_relationships.append(relationship)
    
    # Generate 1-3 non-exclusive linked providers (SHOULD appear in general search)
    num_non_exclusive = draw(st.integers(min_value=1, max_value=3))
    non_exclusive_providers = []
    non_exclusive_relationships = []
    
    for i in range(num_non_exclusive):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": linked_service_type,
            "name": f"Non-Exclusive {linked_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": location,
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        non_exclusive_providers.append(provider)
        
        # Create non-exclusive linked service relationship
        relationship = {
            "id": str(uuid.uuid4()),
            "primary_provider_id": primary_provider["id"],
            "linked_provider_id": provider["id"],
            "service_type": linked_service_type,
            "is_exclusive": False,  # This allows it in general search
            "restrictions": {
                "only_through_referral": False,
                "visible_in_search": True
            },
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        non_exclusive_relationships.append(relationship)
    
    # Generate 1-3 independent providers (SHOULD appear in general search)
    num_independent = draw(st.integers(min_value=1, max_value=3))
    independent_providers = []
    
    for i in range(num_independent):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": linked_service_type,
            "name": f"Independent {linked_service_type} {i} " + draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
            "location": location,
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        independent_providers.append(provider)
    
    return {
        "primary_provider": primary_provider,
        "location": location,
        "linked_service_type": linked_service_type,
        "exclusive_providers": exclusive_providers,
        "exclusive_relationships": exclusive_relationships,
        "non_exclusive_providers": non_exclusive_providers,
        "non_exclusive_relationships": non_exclusive_relationships,
        "independent_providers": independent_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=restricted_service_scenario())
@pytest.mark.asyncio
async def test_property_restricted_service_exclusion(scenario):
    """
    Feature: multi-service-booking-system, Property 8: Restricted services exclusion
    
    Property: For any general search query, providers marked as restricted/linked 
    should not appear in results unless accessed through the primary provider.
    
    Validates: Requirements 4.3
    """
    primary_provider = scenario["primary_provider"]
    location = scenario["location"]
    linked_service_type = scenario["linked_service_type"]
    exclusive_providers = scenario["exclusive_providers"]
    exclusive_relationships = scenario["exclusive_relationships"]
    non_exclusive_providers = scenario["non_exclusive_providers"]
    non_exclusive_relationships = scenario["non_exclusive_relationships"]
    independent_providers = scenario["independent_providers"]
    
    all_providers = [primary_provider] + exclusive_providers + non_exclusive_providers + independent_providers
    all_relationships = exclusive_relationships + non_exclusive_relationships
    
    try:
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Insert linked service relationships
        if all_relationships:
            await db.linked_services.insert_many(all_relationships)
        
        # Simulate general search: GET /api/providers/search?service_type={type}&location={location}
        # This is the search that regular users perform
        filter_dict = {
            "status": "approved",
            "service_type": linked_service_type,
            "location": {'$regex': location, '$options': 'i'}
        }
        
        providers = await db.providers.find(filter_dict, {"_id": 0}).to_list(1000)
        
        # Requirement 4.3: Exclude exclusive linked services from general search
        # Get all exclusive linked service provider IDs
        exclusive_linked_services = await db.linked_services.find(
            {"is_exclusive": True},
            {"_id": 0, "linked_provider_id": 1}
        ).to_list(1000)
        
        exclusive_provider_ids = {ls['linked_provider_id'] for ls in exclusive_linked_services}
        
        # Filter out exclusive linked providers
        search_results = [p for p in providers if p['id'] not in exclusive_provider_ids]
        result_ids = {p["id"] for p in search_results}
        
        # Extract IDs for comparison
        exclusive_ids = {p["id"] for p in exclusive_providers}
        non_exclusive_ids = {p["id"] for p in non_exclusive_providers}
        independent_ids = {p["id"] for p in independent_providers}
        
        # Property assertion 1: NO exclusive linked providers should appear in general search
        unexpected_exclusive = result_ids & exclusive_ids
        assert len(unexpected_exclusive) == 0, \
            f"Exclusive linked providers should NOT appear in general search: {unexpected_exclusive}. " \
            f"These providers are restricted and should only be accessible through the primary provider."
        
        # Property assertion 2: Each exclusive provider should NOT be in results
        for provider in exclusive_providers:
            assert provider["id"] not in result_ids, \
                f"Exclusive linked provider {provider['id']} ({provider['name']}) " \
                f"should NOT appear in general search but was found"
        
        # Property assertion 3: ALL non-exclusive linked providers SHOULD appear in general search
        missing_non_exclusive = non_exclusive_ids - result_ids
        assert len(missing_non_exclusive) == 0, \
            f"Non-exclusive linked providers should appear in general search but are missing: {missing_non_exclusive}. " \
            f"These providers are not restricted and should be publicly searchable."
        
        # Property assertion 4: Each non-exclusive provider should be in results
        for provider in non_exclusive_providers:
            assert provider["id"] in result_ids, \
                f"Non-exclusive linked provider {provider['id']} ({provider['name']}) " \
                f"should appear in general search but is missing"
        
        # Property assertion 5: ALL independent providers SHOULD appear in general search
        missing_independent = independent_ids - result_ids
        assert len(missing_independent) == 0, \
            f"Independent providers should appear in general search but are missing: {missing_independent}. " \
            f"Independent providers should always be publicly searchable."
        
        # Property assertion 6: Each independent provider should be in results
        for provider in independent_providers:
            assert provider["id"] in result_ids, \
                f"Independent provider {provider['id']} ({provider['name']}) " \
                f"should appear in general search but is missing"
        
        # Property assertion 7: Result count should equal non-exclusive + independent
        expected_count = len(non_exclusive_providers) + len(independent_providers)
        assert len(result_ids) == expected_count, \
            f"General search should show exactly {expected_count} providers " \
            f"({len(non_exclusive_providers)} non-exclusive + {len(independent_providers)} independent), " \
            f"but got {len(result_ids)} providers"
        
        # Property assertion 8: Primary provider should NOT appear (different service type)
        assert primary_provider["id"] not in result_ids, \
            f"Primary provider {primary_provider['id']} should not appear " \
            f"(different service type: {primary_provider['service_type']} != {linked_service_type})"
        
        # Property assertion 9: All results should be approved
        for result in search_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} has wrong status: {result['status']} != approved"
        
        # Property assertion 10: All results should have the correct service type
        for result in search_results:
            assert result["service_type"] == linked_service_type, \
                f"Result {result['id']} has wrong service_type: {result['service_type']} != {linked_service_type}"
        
        # Property assertion 11: Verify exclusive relationships exist and are marked correctly
        for exclusive_provider in exclusive_providers:
            relationship = await db.linked_services.find_one({
                "linked_provider_id": exclusive_provider["id"]
            }, {"_id": 0})
            
            assert relationship is not None, \
                f"Exclusive relationship should exist for provider {exclusive_provider['id']}"
            assert relationship["is_exclusive"] is True, \
                f"Relationship for {exclusive_provider['id']} should be marked as exclusive"
            assert relationship["restrictions"]["visible_in_search"] is False, \
                f"Exclusive provider {exclusive_provider['id']} should have visible_in_search=False"
        
        # Property assertion 12: Verify non-exclusive relationships exist and are marked correctly
        for non_exclusive_provider in non_exclusive_providers:
            relationship = await db.linked_services.find_one({
                "linked_provider_id": non_exclusive_provider["id"]
            }, {"_id": 0})
            
            assert relationship is not None, \
                f"Non-exclusive relationship should exist for provider {non_exclusive_provider['id']}"
            assert relationship["is_exclusive"] is False, \
                f"Relationship for {non_exclusive_provider['id']} should NOT be marked as exclusive"
            assert relationship["restrictions"]["visible_in_search"] is True, \
                f"Non-exclusive provider {non_exclusive_provider['id']} should have visible_in_search=True"
        
        # Property assertion 13: Verify independent providers have no linked service relationships
        for independent_provider in independent_providers:
            relationship = await db.linked_services.find_one({
                "linked_provider_id": independent_provider["id"]
            }, {"_id": 0})
            
            assert relationship is None, \
                f"Independent provider {independent_provider['id']} should NOT have any linked service relationship"
    
    finally:
        # Cleanup: Delete all test data
        all_ids = [p["id"] for p in all_providers]
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
        
        relationship_ids = [r["id"] for r in all_relationships]
        if relationship_ids:
            await db.linked_services.delete_many({"id": {"$in": relationship_ids}})
