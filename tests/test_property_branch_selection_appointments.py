"""
Property-Based Tests for Branch Selection in Appointments
Feature: multi-service-booking-system, Property 10: Branch selection in appointments
Validates: Requirements 5.3
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def appointment_with_branch_data(draw):
    """Generate random appointment data with branch_id"""
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "provider_id": str(uuid.uuid4()),
        "service_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "branch_id": str(uuid.uuid4()),  # Always include branch_id for this test
        "hospital_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "referring_provider_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "appointment_date": draw(st.dates(min_value=datetime(2025, 1, 1).date(), max_value=datetime(2026, 12, 31).date())).isoformat(),
        "appointment_time": draw(st.times(min_value=datetime.strptime("08:00", "%H:%M").time(), max_value=datetime.strptime("18:00", "%H:%M").time())).strftime("%H:%M"),
        "consultation_type": draw(st.sampled_from(["in-person", "video"])),
        "status": "pending",
        "notes": draw(st.one_of(st.none(), st.text(min_size=0, max_size=200))),
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(appointment=appointment_with_branch_data())
@pytest.mark.asyncio
async def test_property_branch_selection_in_appointments(appointment):
    """
    Feature: multi-service-booking-system, Property 10: Branch selection in appointments
    
    Property: For any appointment created with a branch_id, retrieving that appointment 
    should return the same branch_id.
    
    Validates: Requirements 5.3
    """
    try:
        # Insert the appointment with branch_id
        await db.appointments.insert_one(appointment)
        appointment_id = appointment["id"]
        
        # Query the appointment back from the database
        retrieved_appointment = await db.appointments.find_one(
            {"id": appointment_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Appointment should exist
        assert retrieved_appointment is not None, \
            f"Appointment {appointment_id} was not found in database"
        
        # Property assertion 2: branch_id should be persisted correctly
        assert "branch_id" in retrieved_appointment, \
            "Appointment branch_id field is missing"
        
        assert retrieved_appointment["branch_id"] == appointment["branch_id"], \
            f"Branch ID mismatch: expected {appointment['branch_id']}, got {retrieved_appointment['branch_id']}"
        
        # Property assertion 3: Verify branch_id is not None (since we always provide it in this test)
        assert retrieved_appointment["branch_id"] is not None, \
            "Branch ID should not be None when provided during appointment creation"
        
        # Property assertion 4: Verify branch_id is a valid UUID string format
        try:
            uuid.UUID(retrieved_appointment["branch_id"])
        except (ValueError, TypeError, AttributeError):
            pytest.fail(f"Branch ID is not a valid UUID: {retrieved_appointment['branch_id']}")
    
    finally:
        # Cleanup: Delete the test data
        await db.appointments.delete_one({"id": appointment["id"]})
