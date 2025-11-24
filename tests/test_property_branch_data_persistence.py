"""
Property-Based Tests for Branch Data Persistence
Feature: multi-service-booking-system, Property 9: Branch data persistence
Validates: Requirements 5.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def branch_data(draw):
    """Generate random branch data with all required fields"""
    return {
        "id": str(uuid.uuid4()),
        "provider_id": str(uuid.uuid4()),
        "name": draw(st.text(min_size=5, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll', 'Nd'), whitelist_characters=' '))),
        "location": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "address": draw(st.text(min_size=10, max_size=100)),
        "phone": draw(st.from_regex(r'\d{10}', fullmatch=True)),
        "email": draw(st.one_of(
            st.none(),
            st.emails().map(lambda e: e if '@' in e else f"test{draw(st.integers(min_value=1000, max_value=9999))}@example.com")
        )),
        "is_main": draw(st.booleans()),
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(branch=branch_data())
@pytest.mark.asyncio
async def test_property_branch_data_persistence(branch):
    """
    Feature: multi-service-booking-system, Property 9: Branch data persistence
    
    Property: For any branch creation, all provided fields (name, location, address, 
    phone, email, is_main) should be retrievable from the database.
    
    Validates: Requirements 5.1
    """
    try:
        # Insert the branch
        await db.branches.insert_one(branch)
        branch_id = branch["id"]
        
        # Query the branch back from the database
        retrieved_branch = await db.branches.find_one(
            {"id": branch_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Branch should exist
        assert retrieved_branch is not None, \
            f"Branch {branch_id} was not found in database"
        
        # Property assertion 2: All required fields should be persisted correctly
        assert retrieved_branch["id"] == branch["id"], \
            f"Branch id mismatch: expected {branch['id']}, got {retrieved_branch['id']}"
        
        assert retrieved_branch["provider_id"] == branch["provider_id"], \
            f"Branch provider_id mismatch: expected {branch['provider_id']}, got {retrieved_branch['provider_id']}"
        
        assert retrieved_branch["name"] == branch["name"], \
            f"Branch name mismatch: expected {branch['name']}, got {retrieved_branch['name']}"
        
        assert retrieved_branch["location"] == branch["location"], \
            f"Branch location mismatch: expected {branch['location']}, got {retrieved_branch['location']}"
        
        assert retrieved_branch["address"] == branch["address"], \
            f"Branch address mismatch: expected {branch['address']}, got {retrieved_branch['address']}"
        
        assert retrieved_branch["phone"] == branch["phone"], \
            f"Branch phone mismatch: expected {branch['phone']}, got {retrieved_branch['phone']}"
        
        assert retrieved_branch["email"] == branch["email"], \
            f"Branch email mismatch: expected {branch['email']}, got {retrieved_branch['email']}"
        
        assert retrieved_branch["is_main"] == branch["is_main"], \
            f"Branch is_main mismatch: expected {branch['is_main']}, got {retrieved_branch['is_main']}"
        
        # Property assertion 3: created_at should be persisted
        assert "created_at" in retrieved_branch, \
            "Branch created_at field is missing"
        
        # Normalize created_at for comparison (handle both string and datetime)
        expected_created_at = branch["created_at"]
        actual_created_at = retrieved_branch["created_at"]
        
        if isinstance(actual_created_at, datetime):
            actual_created_at = actual_created_at.isoformat()
        
        assert actual_created_at == expected_created_at, \
            f"Branch created_at mismatch: expected {expected_created_at}, got {actual_created_at}"
    
    finally:
        # Cleanup: Delete the test data
        await db.branches.delete_one({"id": branch["id"]})
