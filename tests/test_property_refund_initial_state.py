"""
Property-Based Tests for Refund Initial State
Feature: multi-service-booking-system, Property 18: Refund initial state
Validates: Requirements 12.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db, Refund
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def refund_request_data(draw):
    """Generate random refund request data"""
    return {
        "payment_id": str(uuid.uuid4()),
        "appointment_id": str(uuid.uuid4()),
        "amount": draw(st.floats(min_value=100.0, max_value=10000.0)),
        "reason": draw(st.text(min_size=10, max_size=500, alphabet=st.characters(whitelist_categories=('L', 'N', 'P', 'Z'))))
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(refund_data=refund_request_data())
@pytest.mark.asyncio
async def test_property_refund_initial_state(refund_data):
    """
    Feature: multi-service-booking-system, Property 18: Refund initial state
    
    Property: For any refund request creation, the status should be "pending" and 
    all required fields (payment_id, appointment_id, amount, reason) should be stored.
    
    Validates: Requirements 12.1
    """
    # Create test user
    user_id = str(uuid.uuid4())
    
    # Create a refund using the Refund model
    refund = Refund(
        requested_by=user_id,
        **refund_data
    )
    
    # Convert to dict for database insertion
    refund_doc = refund.model_dump()
    refund_doc['created_at'] = refund_doc['created_at'].isoformat()
    
    try:
        # Insert the refund
        await db.refunds.insert_one(refund_doc)
        
        # Query the refund back from the database
        retrieved_refund = await db.refunds.find_one(
            {"id": refund.id},
            {"_id": 0}
        )
        
        # Property assertion 1: Refund should exist
        assert retrieved_refund is not None, \
            f"Refund {refund.id} was not found in database"
        
        # Property assertion 2: Status should be "pending" for newly created refunds
        assert "status" in retrieved_refund, \
            "Status field is missing from refund"
        assert retrieved_refund["status"] == "pending", \
            f"Initial refund status should be 'pending', but got '{retrieved_refund['status']}'"
        
        # Property assertion 3: All required fields should be stored
        required_fields = ["payment_id", "appointment_id", "amount", "reason"]
        for field in required_fields:
            assert field in retrieved_refund, \
                f"Required field '{field}' is missing from refund"
            assert retrieved_refund[field] is not None, \
                f"Required field '{field}' should not be None"
        
        # Property assertion 4: payment_id should match
        assert retrieved_refund["payment_id"] == refund_data["payment_id"], \
            f"payment_id should match: expected {refund_data['payment_id']}, got {retrieved_refund['payment_id']}"
        
        # Property assertion 5: appointment_id should match
        assert retrieved_refund["appointment_id"] == refund_data["appointment_id"], \
            f"appointment_id should match: expected {refund_data['appointment_id']}, got {retrieved_refund['appointment_id']}"
        
        # Property assertion 6: amount should match (with floating point tolerance)
        assert abs(retrieved_refund["amount"] - refund_data["amount"]) < 0.01, \
            f"amount should match: expected {refund_data['amount']}, got {retrieved_refund['amount']}"
        
        # Property assertion 7: reason should match
        assert retrieved_refund["reason"] == refund_data["reason"], \
            f"reason should match: expected '{refund_data['reason']}', got '{retrieved_refund['reason']}'"
        
        # Property assertion 8: requested_by should be set
        assert "requested_by" in retrieved_refund, \
            "requested_by field is missing from refund"
        assert retrieved_refund["requested_by"] == user_id, \
            f"requested_by should match: expected {user_id}, got {retrieved_refund['requested_by']}"
        
        # Property assertion 9: created_at timestamp should be set
        assert "created_at" in retrieved_refund, \
            "created_at field is missing from refund"
        assert retrieved_refund["created_at"] is not None, \
            "created_at should not be None"
        
        # Property assertion 10: Verify created_at is a valid timestamp
        try:
            if isinstance(retrieved_refund["created_at"], str):
                created_at_dt = datetime.fromisoformat(retrieved_refund["created_at"])
            else:
                created_at_dt = retrieved_refund["created_at"]
        except (ValueError, TypeError) as e:
            pytest.fail(f"created_at is not a valid datetime: {retrieved_refund['created_at']}, error: {e}")
        
        # Property assertion 11: approved_by should be None initially
        assert retrieved_refund.get("approved_by") is None, \
            "approved_by should be None for newly created refunds"
        
        # Property assertion 12: processed_at should be None initially
        assert retrieved_refund.get("processed_at") is None, \
            "processed_at should be None for newly created refunds"
        
        # Property assertion 13: Verify status is not in invalid initial states
        invalid_initial_statuses = ["approved", "rejected", "completed"]
        assert retrieved_refund["status"] not in invalid_initial_statuses, \
            f"Initial refund status should not be '{retrieved_refund['status']}', it should be 'pending'"
    
    finally:
        # Cleanup: Delete the test data
        await db.refunds.delete_one({"id": refund.id})
