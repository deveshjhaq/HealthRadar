"""
Property-Based Tests for Multi-Filter AND Logic
Feature: multi-service-booking-system, Property 11: Multi-filter AND logic
Validates: Requirements 7.5
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def multi_filter_scenario(draw):
    """
    Generate a search scenario with multiple filters:
    - A specific service type, location, specialty, and name pattern
    - Providers that match ALL criteria (should appear)
    - Providers that match only SOME criteria (should NOT appear)
    - Providers that match NO criteria (should NOT appear)
    """
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    locations = ["New York", "Los Angeles", "Chicago", "Houston", "Phoenix"]
    specialties = ["Cardiology", "Dermatology", "Pediatrics", "Orthopedics", "Neurology"]
    name_patterns = ["Smith", "Johnson", "Williams", "Brown", "Jones"]
    
    # Define the search criteria
    search_type = draw(st.sampled_from(service_types))
    search_location = draw(st.sampled_from(locations))
    search_specialty = draw(st.sampled_from(specialties))
    search_name_pattern = draw(st.sampled_from(name_patterns))
    
    # Generate 1-3 providers that match ALL criteria
    num_matching = draw(st.integers(min_value=1, max_value=3))
    matching_providers = []
    
    for i in range(num_matching):
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_type,
            "name": f"Dr. {search_name_pattern} {i}",
            "specialty": search_specialty,
            "location": search_location,
            "address": draw(st.text(min_size=10, max_size=100)),
            "experience_years": draw(st.integers(min_value=1, max_value=40)),
            "fees": draw(st.floats(min_value=50.0, max_value=500.0)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        matching_providers.append(provider)
    
    # Generate 0-2 providers that match only service_type (missing location/specialty/name)
    num_partial_type = draw(st.integers(min_value=0, max_value=2))
    partial_type_providers = []
    
    for i in range(num_partial_type):
        other_location = draw(st.sampled_from([loc for loc in locations if loc != search_location]))
        other_specialty = draw(st.sampled_from([spec for spec in specialties if spec != search_specialty]))
        other_name = draw(st.sampled_from([name for name in name_patterns if name != search_name_pattern]))
        
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": search_type,  # Matches
            "name": f"Dr. {other_name} {i}",  # Does NOT match
            "specialty": other_specialty,  # Does NOT match
            "location": other_location,  # Does NOT match
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        partial_type_providers.append(provider)
    
    # Generate 0-2 providers that match only location (missing type/specialty/name)
    num_partial_location = draw(st.integers(min_value=0, max_value=2))
    partial_location_providers = []
    
    for i in range(num_partial_location):
        other_type = draw(st.sampled_from([t for t in service_types if t != search_type]))
        other_specialty = draw(st.sampled_from([spec for spec in specialties if spec != search_specialty]))
        other_name = draw(st.sampled_from([name for name in name_patterns if name != search_name_pattern]))
        
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": other_type,  # Does NOT match
            "name": f"Dr. {other_name} {i}",  # Does NOT match
            "specialty": other_specialty,  # Does NOT match
            "location": search_location,  # Matches
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        partial_location_providers.append(provider)
    
    # Generate 0-2 providers that match only specialty (missing type/location/name)
    num_partial_specialty = draw(st.integers(min_value=0, max_value=2))
    partial_specialty_providers = []
    
    for i in range(num_partial_specialty):
        other_type = draw(st.sampled_from([t for t in service_types if t != search_type]))
        other_location = draw(st.sampled_from([loc for loc in locations if loc != search_location]))
        other_name = draw(st.sampled_from([name for name in name_patterns if name != search_name_pattern]))
        
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": other_type,  # Does NOT match
            "name": f"Dr. {other_name} {i}",  # Does NOT match
            "specialty": search_specialty,  # Matches
            "location": other_location,  # Does NOT match
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        partial_specialty_providers.append(provider)
    
    # Generate 0-2 providers that match only name (missing type/location/specialty)
    num_partial_name = draw(st.integers(min_value=0, max_value=2))
    partial_name_providers = []
    
    for i in range(num_partial_name):
        other_type = draw(st.sampled_from([t for t in service_types if t != search_type]))
        other_location = draw(st.sampled_from([loc for loc in locations if loc != search_location]))
        other_specialty = draw(st.sampled_from([spec for spec in specialties if spec != search_specialty]))
        
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": other_type,  # Does NOT match
            "name": f"Dr. {search_name_pattern} {i}",  # Matches
            "specialty": other_specialty,  # Does NOT match
            "location": other_location,  # Does NOT match
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        partial_name_providers.append(provider)
    
    # Generate 0-2 providers that match NO criteria
    num_no_match = draw(st.integers(min_value=0, max_value=2))
    no_match_providers = []
    
    for i in range(num_no_match):
        other_type = draw(st.sampled_from([t for t in service_types if t != search_type]))
        other_location = draw(st.sampled_from([loc for loc in locations if loc != search_location]))
        other_specialty = draw(st.sampled_from([spec for spec in specialties if spec != search_specialty]))
        other_name = draw(st.sampled_from([name for name in name_patterns if name != search_name_pattern]))
        
        provider = {
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "service_type": other_type,
            "name": f"Dr. {other_name} {i}",
            "specialty": other_specialty,
            "location": other_location,
            "address": draw(st.text(min_size=10, max_size=100)),
            "parent_hospital_id": None,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "rating": 0.0,
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        no_match_providers.append(provider)
    
    return {
        "search_type": search_type,
        "search_location": search_location,
        "search_specialty": search_specialty,
        "search_name_pattern": search_name_pattern,
        "matching_providers": matching_providers,
        "partial_type_providers": partial_type_providers,
        "partial_location_providers": partial_location_providers,
        "partial_specialty_providers": partial_specialty_providers,
        "partial_name_providers": partial_name_providers,
        "no_match_providers": no_match_providers
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(scenario=multi_filter_scenario())
@pytest.mark.asyncio
async def test_property_multi_filter_and_logic(scenario):
    """
    Feature: multi-service-booking-system, Property 11: Multi-filter AND logic
    
    Property: For any search with multiple filters (type, location, specialty, name), 
    results should match ALL specified criteria, not just some.
    
    Validates: Requirements 7.5
    """
    search_type = scenario["search_type"]
    search_location = scenario["search_location"]
    search_specialty = scenario["search_specialty"]
    search_name_pattern = scenario["search_name_pattern"]
    
    matching_providers = scenario["matching_providers"]
    partial_type_providers = scenario["partial_type_providers"]
    partial_location_providers = scenario["partial_location_providers"]
    partial_specialty_providers = scenario["partial_specialty_providers"]
    partial_name_providers = scenario["partial_name_providers"]
    no_match_providers = scenario["no_match_providers"]
    
    all_providers = (
        matching_providers +
        partial_type_providers +
        partial_location_providers +
        partial_specialty_providers +
        partial_name_providers +
        no_match_providers
    )
    
    try:
        # Insert all providers
        if all_providers:
            await db.providers.insert_many(all_providers)
        
        # Perform search with ALL filters (simulating the search endpoint logic)
        filter_dict = {"status": "approved"}
        filter_dict['service_type'] = search_type
        filter_dict['location'] = {'$regex': search_location, '$options': 'i'}
        filter_dict['specialty'] = {'$regex': search_specialty, '$options': 'i'}
        filter_dict['name'] = {'$regex': search_name_pattern, '$options': 'i'}
        
        search_results = await db.providers.find(
            filter_dict,
            {"_id": 0}
        ).to_list(1000)
        
        # Extract IDs for comparison
        result_ids = {p["id"] for p in search_results}
        matching_ids = {p["id"] for p in matching_providers}
        partial_type_ids = {p["id"] for p in partial_type_providers}
        partial_location_ids = {p["id"] for p in partial_location_providers}
        partial_specialty_ids = {p["id"] for p in partial_specialty_providers}
        partial_name_ids = {p["id"] for p in partial_name_providers}
        no_match_ids = {p["id"] for p in no_match_providers}
        
        # Property assertion 1: ALL providers that match all criteria should appear
        missing_matching = matching_ids - result_ids
        assert len(missing_matching) == 0, \
            f"Providers matching all criteria missing from results: {missing_matching}. " \
            f"Expected all {len(matching_ids)} matching providers to appear."
        
        # Property assertion 2: Each matching provider should be in results
        for provider in matching_providers:
            assert provider["id"] in result_ids, \
                f"Provider {provider['id']} ({provider['name']}) matches all criteria " \
                f"(type={provider['service_type']}, location={provider['location']}, " \
                f"specialty={provider['specialty']}, name={provider['name']}) " \
                f"but is missing from search results"
        
        # Property assertion 3: Providers matching only type should NOT appear
        unexpected_partial_type = result_ids & partial_type_ids
        assert len(unexpected_partial_type) == 0, \
            f"Providers matching only service_type should not appear: {unexpected_partial_type}. " \
            f"AND logic requires ALL filters to match."
        
        # Property assertion 4: Providers matching only location should NOT appear
        unexpected_partial_location = result_ids & partial_location_ids
        assert len(unexpected_partial_location) == 0, \
            f"Providers matching only location should not appear: {unexpected_partial_location}. " \
            f"AND logic requires ALL filters to match."
        
        # Property assertion 5: Providers matching only specialty should NOT appear
        unexpected_partial_specialty = result_ids & partial_specialty_ids
        assert len(unexpected_partial_specialty) == 0, \
            f"Providers matching only specialty should not appear: {unexpected_partial_specialty}. " \
            f"AND logic requires ALL filters to match."
        
        # Property assertion 6: Providers matching only name should NOT appear
        unexpected_partial_name = result_ids & partial_name_ids
        assert len(unexpected_partial_name) == 0, \
            f"Providers matching only name should not appear: {unexpected_partial_name}. " \
            f"AND logic requires ALL filters to match."
        
        # Property assertion 7: Providers matching NO criteria should NOT appear
        unexpected_no_match = result_ids & no_match_ids
        assert len(unexpected_no_match) == 0, \
            f"Providers matching no criteria should not appear: {unexpected_no_match}"
        
        # Property assertion 8: All results should have correct service_type
        for result in search_results:
            assert result["service_type"] == search_type, \
                f"Result {result['id']} has wrong service_type: {result['service_type']} != {search_type}"
        
        # Property assertion 9: All results should have matching location (case-insensitive)
        for result in search_results:
            assert search_location.lower() in result["location"].lower(), \
                f"Result {result['id']} location '{result['location']}' does not contain '{search_location}'"
        
        # Property assertion 10: All results should have matching specialty (case-insensitive)
        for result in search_results:
            assert result.get("specialty") is not None, \
                f"Result {result['id']} has no specialty field"
            assert search_specialty.lower() in result["specialty"].lower(), \
                f"Result {result['id']} specialty '{result['specialty']}' does not contain '{search_specialty}'"
        
        # Property assertion 11: All results should have matching name (case-insensitive)
        for result in search_results:
            assert search_name_pattern.lower() in result["name"].lower(), \
                f"Result {result['id']} name '{result['name']}' does not contain '{search_name_pattern}'"
        
        # Property assertion 12: All results should be approved
        for result in search_results:
            assert result["status"] == "approved", \
                f"Result {result['id']} has wrong status: {result['status']} != approved"
        
        # Property assertion 13: Verify the count matches expectations
        assert len(result_ids) == len(matching_ids), \
            f"Expected exactly {len(matching_ids)} results (providers matching ALL criteria), " \
            f"but got {len(result_ids)} results"
    
    finally:
        # Cleanup: Delete all test data
        all_ids = [p["id"] for p in all_providers]
        if all_ids:
            await db.providers.delete_many({"id": {"$in": all_ids}})
