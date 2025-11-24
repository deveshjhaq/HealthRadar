"""
Property-Based Tests for Payment Success Triggers Confirmation
Feature: multi-service-booking-system, Property 17: Payment success triggers confirmation
Validates: Requirements 11.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db, handle_payment_success
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def payment_data(draw):
    """Generate random payment data"""
    return {
        "order_id": f"ORD_{draw(st.integers(min_value=100000, max_value=999999))}",
        "appointment_id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "amount": draw(st.floats(min_value=100.0, max_value=10000.0)),
        "transaction_id": f"TXN_{draw(st.integers(min_value=100000, max_value=999999))}",
        "payment_method": draw(st.sampled_from(["upi", "card", "netbanking", "wallet"]))
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(payment_info=payment_data())
@pytest.mark.asyncio
async def test_property_payment_success_triggers_confirmation(payment_info):
    """
    Feature: multi-service-booking-system, Property 17: Payment success triggers confirmation
    
    Property: For any successful payment, the associated appointment status should 
    transition from "pending" to "confirmed".
    
    Validates: Requirements 11.2
    """
    # Create a test appointment with "pending" status
    appointment_doc = {
        "id": payment_info["appointment_id"],
        "user_id": payment_info["user_id"],
        "provider_id": str(uuid.uuid4()),
        "appointment_date": "2025-12-01",
        "appointment_time": "10:00",
        "status": "pending",  # Initial status
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Create a test payment with "pending" status
    payment_doc = {
        "id": str(uuid.uuid4()),
        "order_id": payment_info["order_id"],
        "appointment_id": payment_info["appointment_id"],
        "user_id": payment_info["user_id"],
        "amount": payment_info["amount"],
        "status": "pending",
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    try:
        # Insert test data
        await db.appointments.insert_one(appointment_doc)
        await db.payments.insert_one(payment_doc)
        
        # Verify initial state
        initial_appointment = await db.appointments.find_one(
            {"id": payment_info["appointment_id"]},
            {"_id": 0}
        )
        assert initial_appointment["status"] == "pending", \
            "Appointment should start with 'pending' status"
        
        # Handle payment success
        transaction_details = {
            "transaction_id": payment_info["transaction_id"],
            "payment_method": payment_info["payment_method"]
        }
        
        success = await handle_payment_success(
            payment_info["order_id"],
            transaction_details
        )
        
        # Property assertion 1: Payment success handler should return True
        assert success is True, \
            "Payment success handler should return True for valid payment"
        
        # Property assertion 2: Payment status should be updated to "completed"
        updated_payment = await db.payments.find_one(
            {"order_id": payment_info["order_id"]},
            {"_id": 0}
        )
        assert updated_payment is not None, \
            "Payment should exist in database"
        assert updated_payment["status"] == "completed", \
            f"Payment status should be 'completed' after success, but got '{updated_payment['status']}'"
        
        # Property assertion 3: Payment transaction details should be stored
        assert "paid_at" in updated_payment, \
            "Payment should have 'paid_at' timestamp"
        assert updated_payment["paid_at"] is not None, \
            "paid_at should not be None"
        
        if transaction_details.get("transaction_id"):
            assert "transaction_id" in updated_payment, \
                "Payment should have 'transaction_id' stored"
            assert updated_payment["transaction_id"] == payment_info["transaction_id"], \
                f"Transaction ID should match: expected {payment_info['transaction_id']}, got {updated_payment.get('transaction_id')}"
        
        if transaction_details.get("payment_method"):
            assert "payment_method" in updated_payment, \
                "Payment should have 'payment_method' stored"
            assert updated_payment["payment_method"] == payment_info["payment_method"], \
                f"Payment method should match: expected {payment_info['payment_method']}, got {updated_payment.get('payment_method')}"
        
        # Property assertion 4: Appointment status should transition to "confirmed"
        updated_appointment = await db.appointments.find_one(
            {"id": payment_info["appointment_id"]},
            {"_id": 0}
        )
        assert updated_appointment is not None, \
            "Appointment should exist in database"
        assert updated_appointment["status"] == "confirmed", \
            f"Appointment status should be 'confirmed' after successful payment, but got '{updated_appointment['status']}'"
        
        # Property assertion 5: Appointment should have payment_status set to "paid"
        assert "payment_status" in updated_appointment, \
            "Appointment should have 'payment_status' field"
        assert updated_appointment["payment_status"] == "paid", \
            f"Appointment payment_status should be 'paid', but got '{updated_appointment.get('payment_status')}'"
        
        # Property assertion 6: Verify the status transition is from "pending" to "confirmed"
        # This ensures we're testing the actual transition, not just the final state
        assert initial_appointment["status"] == "pending", \
            "Initial status should be 'pending'"
        assert updated_appointment["status"] == "confirmed", \
            "Final status should be 'confirmed'"
        assert initial_appointment["status"] != updated_appointment["status"], \
            "Status should have changed from initial to final state"
    
    finally:
        # Cleanup: Delete test data
        await db.appointments.delete_one({"id": payment_info["appointment_id"]})
        await db.payments.delete_one({"order_id": payment_info["order_id"]})
