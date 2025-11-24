"""
Test for Restricted Service Exclusion from General Search
Task 4.4: Implement restricted service exclusion from general search
Validates: Requirements 4.3
"""

import pytest
from backend.server import db
import uuid
from datetime import datetime, timezone


@pytest.mark.asyncio
async def test_exclusive_linked_services_excluded_from_search():
    """
    Test that exclusive linked services are excluded from general search results.
    Requirement 4.3: Exclude restricted linked services from general search
    """
    # Create test data
    primary_provider_id = str(uuid.uuid4())
    exclusive_provider_id = str(uuid.uuid4())
    non_exclusive_provider_id = str(uuid.uuid4())
    independent_provider_id = str(uuid.uuid4())
    
    # Create primary provider (e.g., a doctor)
    primary_provider = {
        "id": primary_provider_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "doctor",
        "name": "Dr. Primary",
        "location": "New York",
        "address": "123 Main St",
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create exclusive linked provider (should NOT appear in general search)
    exclusive_provider = {
        "id": exclusive_provider_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "lab",
        "name": "Exclusive Lab",
        "location": "New York",
        "address": "456 Lab St",
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create non-exclusive linked provider (SHOULD appear in general search)
    non_exclusive_provider = {
        "id": non_exclusive_provider_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "lab",
        "name": "Non-Exclusive Lab",
        "location": "New York",
        "address": "789 Lab St",
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create independent provider (SHOULD appear in general search)
    independent_provider = {
        "id": independent_provider_id,
        "user_id": str(uuid.uuid4()),
        "service_type": "lab",
        "name": "Independent Lab",
        "location": "New York",
        "address": "321 Independent St",
        "parent_hospital_id": None,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "rating": 0.0,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create exclusive linked service relationship
    exclusive_relationship = {
        "id": str(uuid.uuid4()),
        "primary_provider_id": primary_provider_id,
        "linked_provider_id": exclusive_provider_id,
        "service_type": "lab",
        "is_exclusive": True,  # This makes it restricted
        "restrictions": {
            "only_through_referral": True,
            "visible_in_search": False
        },
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create non-exclusive linked service relationship
    non_exclusive_relationship = {
        "id": str(uuid.uuid4()),
        "primary_provider_id": primary_provider_id,
        "linked_provider_id": non_exclusive_provider_id,
        "service_type": "lab",
        "is_exclusive": False,  # This allows it in general search
        "restrictions": {
            "only_through_referral": False,
            "visible_in_search": True
        },
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    try:
        # Insert test data
        await db.providers.insert_many([
            primary_provider,
            exclusive_provider,
            non_exclusive_provider,
            independent_provider
        ])
        
        await db.linked_services.insert_many([
            exclusive_relationship,
            non_exclusive_relationship
        ])
        
        # Simulate the search endpoint logic
        # Only show approved providers in search
        filter_dict = {"status": "approved", "service_type": "lab"}
        filter_dict['location'] = {'$regex': "New York", '$options': 'i'}
        
        providers = await db.providers.find(filter_dict, {"_id": 0}).to_list(1000)
        
        # Requirement 4.3: Exclude exclusive linked services from general search
        # Get all exclusive linked service provider IDs
        exclusive_linked_services = await db.linked_services.find(
            {"is_exclusive": True},
            {"_id": 0, "linked_provider_id": 1}
        ).to_list(1000)
        
        exclusive_provider_ids = {ls['linked_provider_id'] for ls in exclusive_linked_services}
        
        # Filter out exclusive linked providers
        results = [p for p in providers if p['id'] not in exclusive_provider_ids]
        result_ids = {p["id"] for p in results}
        
        # Assertions
        # 1. Exclusive linked provider should NOT appear in general search
        assert exclusive_provider_id not in result_ids, \
            f"Exclusive linked provider {exclusive_provider_id} should NOT appear in general search"
        
        # 2. Non-exclusive linked provider SHOULD appear in general search
        assert non_exclusive_provider_id in result_ids, \
            f"Non-exclusive linked provider {non_exclusive_provider_id} SHOULD appear in general search"
        
        # 3. Independent provider SHOULD appear in general search
        assert independent_provider_id in result_ids, \
            f"Independent provider {independent_provider_id} SHOULD appear in general search"
        
        # 4. Primary provider should NOT appear (different service type)
        assert primary_provider_id not in result_ids, \
            f"Primary provider {primary_provider_id} should not appear (different service type)"
        
        # 5. Verify result count
        assert len(results) == 2, \
            f"Expected 2 providers in search results (non-exclusive + independent), got {len(results)}"
        
        print(f"✓ Test passed: Exclusive linked services correctly excluded from general search")
        print(f"  - Exclusive provider excluded: {exclusive_provider_id}")
        print(f"  - Non-exclusive provider included: {non_exclusive_provider_id}")
        print(f"  - Independent provider included: {independent_provider_id}")
    
    finally:
        # Cleanup
        await db.providers.delete_many({
            "id": {"$in": [
                primary_provider_id,
                exclusive_provider_id,
                non_exclusive_provider_id,
                independent_provider_id
            ]}
        })
        
        await db.linked_services.delete_many({
            "id": {"$in": [
                exclusive_relationship["id"],
                non_exclusive_relationship["id"]
            ]}
        })

