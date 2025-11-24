"""
Property-Based Tests for Appointment Data Completeness
Feature: multi-service-booking-system, Property 13: Appointment data completeness
Validates: Requirements 8.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def appointment_data(draw):
    """Generate random appointment data with all required fields"""
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "provider_id": str(uuid.uuid4()),
        "service_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
        "branch_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4())))),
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
@given(appointment=appointment_data())
@pytest.mark.asyncio
async def test_property_appointment_data_completeness(appointment):
    """
    Feature: multi-service-booking-system, Property 13: Appointment data completeness
    
    Property: For any appointment creation, all required fields (user_id, provider_id, 
    appointment_date, appointment_time) should be stored and retrievable.
    
    Validates: Requirements 8.1
    """
    try:
        # Insert the appointment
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
        
        # Property assertion 2: All required fields must be present and match
        # According to Requirement 8.1: user_id, provider_id, service_id, branch_id, 
        # appointment_date, appointment_time, consultation_type, and notes
        
        required_fields = [
            "user_id", 
            "provider_id", 
            "appointment_date", 
            "appointment_time"
        ]
        
        for field in required_fields:
            assert field in retrieved_appointment, \
                f"Required field '{field}' is missing from appointment"
            assert retrieved_appointment[field] == appointment[field], \
                f"Field '{field}' mismatch: expected {appointment[field]}, got {retrieved_appointment[field]}"
        
        # Property assertion 3: Optional fields should be stored if provided
        optional_fields = [
            "service_id",
            "branch_id", 
            "consultation_type",
            "notes"
        ]
        
        for field in optional_fields:
            if field in appointment:
                assert field in retrieved_appointment, \
                    f"Field '{field}' is missing from retrieved appointment"
                assert retrieved_appointment[field] == appointment[field], \
                    f"Field '{field}' mismatch: expected {appointment[field]}, got {retrieved_appointment[field]}"
        
        # Property assertion 4: Verify user_id and provider_id are valid UUID strings
        for id_field in ["user_id", "provider_id"]:
            try:
                uuid.UUID(retrieved_appointment[id_field])
            except (ValueError, TypeError, AttributeError):
                pytest.fail(f"{id_field} is not a valid UUID: {retrieved_appointment[id_field]}")
        
        # Property assertion 5: Verify appointment_date is in valid ISO format (YYYY-MM-DD)
        try:
            datetime.fromisoformat(retrieved_appointment["appointment_date"])
        except (ValueError, TypeError):
            pytest.fail(f"appointment_date is not in valid ISO format: {retrieved_appointment['appointment_date']}")
        
        # Property assertion 6: Verify appointment_time is in valid HH:MM format
        try:
            datetime.strptime(retrieved_appointment["appointment_time"], "%H:%M")
        except (ValueError, TypeError):
            pytest.fail(f"appointment_time is not in valid HH:MM format: {retrieved_appointment['appointment_time']}")
        
        # Property assertion 7: Verify consultation_type is valid
        if "consultation_type" in retrieved_appointment:
            assert retrieved_appointment["consultation_type"] in ["in-person", "video"], \
                f"Invalid consultation_type: {retrieved_appointment['consultation_type']}"
    
    finally:
        # Cleanup: Delete the test data
        await db.appointments.delete_one({"id": appointment["id"]})
