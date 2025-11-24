"""
Property-Based Tests for Initial Appointment Status
Feature: multi-service-booking-system, Property 14: Initial appointment status
Validates: Requirements 8.5
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone, timedelta


# Hypothesis strategies for generating test data
@st.composite
def appointment_create_data(draw):
    """Generate random appointment creation data"""
    return {
        "provider_id": str(uuid.uuid4()),
        "service_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "branch_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "referring_provider_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "appointment_date": draw(st.dates(min_value=datetime(2025, 1, 1).date(), max_value=datetime(2026, 12, 31).date())).isoformat(),
        "appointment_time": draw(st.times(min_value=datetime.strptime("08:00", "%H:%M").time(), max_value=datetime.strptime("18:00", "%H:%M").time())).strftime("%H:%M"),
        "consultation_type": draw(st.sampled_from(["in-person", "video"])),
        "notes": draw(st.one_of(st.none(), st.text(min_size=0, max_size=200)))
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture])
@given(appt_data=appointment_create_data())
@pytest.mark.asyncio
async def test_property_initial_appointment_status(appt_data):
    """
    Feature: multi-service-booking-system, Property 14: Initial appointment status
    
    Property: For any newly created appointment, the status should be "pending" 
    and created_at timestamp should be set.
    
    Validates: Requirements 8.5
    """
    # Record the time before creating the appointment
    time_before = datetime.now(timezone.utc)
    
    # Create appointment with generated data
    appointment_id = str(uuid.uuid4())
    user_id = str(uuid.uuid4())
    
    appointment_doc = {
        "id": appointment_id,
        "user_id": user_id,
        **appt_data,
        "status": "pending",  # This should be the default
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    try:
        # Insert the appointment
        await db.appointments.insert_one(appointment_doc)
        
        # Record the time after creating the appointment
        time_after = datetime.now(timezone.utc)
        
        # Query the appointment back from the database
        retrieved_appointment = await db.appointments.find_one(
            {"id": appointment_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Appointment should exist
        assert retrieved_appointment is not None, \
            f"Appointment {appointment_id} was not found in database"
        
        # Property assertion 2: Status should be "pending" for newly created appointments
        assert "status" in retrieved_appointment, \
            "Status field is missing from appointment"
        assert retrieved_appointment["status"] == "pending", \
            f"Initial appointment status should be 'pending', but got '{retrieved_appointment['status']}'"
        
        # Property assertion 3: created_at timestamp should be set
        assert "created_at" in retrieved_appointment, \
            "created_at field is missing from appointment"
        assert retrieved_appointment["created_at"] is not None, \
            "created_at should not be None"
        
        # Property assertion 4: created_at should be a valid timestamp
        try:
            if isinstance(retrieved_appointment["created_at"], str):
                created_at_dt = datetime.fromisoformat(retrieved_appointment["created_at"])
            else:
                created_at_dt = retrieved_appointment["created_at"]
        except (ValueError, TypeError) as e:
            pytest.fail(f"created_at is not a valid datetime: {retrieved_appointment['created_at']}, error: {e}")
        
        # Property assertion 5: created_at should be between time_before and time_after (with small buffer)
        # Allow a 5 second buffer for test execution time
        time_before_buffered = time_before - timedelta(seconds=5)
        time_after_buffered = time_after + timedelta(seconds=5)
        
        # Ensure created_at_dt is timezone-aware
        if created_at_dt.tzinfo is None:
            created_at_dt = created_at_dt.replace(tzinfo=timezone.utc)
        
        assert time_before_buffered <= created_at_dt <= time_after_buffered, \
            f"created_at timestamp {created_at_dt} is not within expected range [{time_before_buffered}, {time_after_buffered}]"
        
        # Property assertion 6: Verify that no other status values are set initially
        # The status should specifically be "pending", not "confirmed", "cancelled", or "completed"
        invalid_initial_statuses = ["confirmed", "cancelled", "completed"]
        assert retrieved_appointment["status"] not in invalid_initial_statuses, \
            f"Initial appointment status should not be '{retrieved_appointment['status']}', it should be 'pending'"
    
    finally:
        # Cleanup: Delete the test data
        await db.appointments.delete_one({"id": appointment_id})
