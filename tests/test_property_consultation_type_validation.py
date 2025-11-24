"""
Property-Based Tests for Consultation Type Validation
Feature: multi-service-booking-system, Property 25: Consultation type validation
Validates: Requirements 18.5
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db, Appointment, AppointmentCreate
from pydantic import ValidationError
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def valid_appointment_data(draw):
    """Generate random appointment data with valid consultation types"""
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
        "consultation_type": draw(st.sampled_from(["in-person", "video"])),  # Only valid types
        "status": "pending",
        "notes": draw(st.one_of(st.none(), st.text(min_size=0, max_size=200))),
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@st.composite
def invalid_consultation_types(draw):
    """Generate invalid consultation types for testing rejection"""
    invalid_types = [
        "phone", "email", "chat", "telehealth", "remote", "online", 
        "offline", "physical", "virtual", "face-to-face", "call",
        "IN-PERSON", "VIDEO", "In-Person", "Video", "PHONE",
        "", " ", "  ", "\t", "\n", "null", "undefined", "none",
        "123", "0", "1", "true", "false", "yes", "no",
        "in person", "in_person", "video_call", "video-call"
    ]
    return draw(st.sampled_from(invalid_types))


@st.composite
def appointment_create_data(draw):
    """Generate AppointmentCreate data for testing"""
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
@given(appointment=valid_appointment_data())
@pytest.mark.asyncio
async def test_property_consultation_type_validation_valid_types(appointment):
    """
    Feature: multi-service-booking-system, Property 25: Consultation type validation
    
    Property: For any appointment, the consultation_type should be either "in-person" or "video" and no other values.
    This test verifies that valid consultation types are accepted.
    
    Validates: Requirements 18.5
    """
    try:
        # Property assertion 1: Valid consultation types should be accepted by Appointment model
        appointment_obj = Appointment(**appointment)
        assert appointment_obj.consultation_type in ["in-person", "video"], \
            f"Valid consultation_type was not accepted: {appointment_obj.consultation_type}"
        
        # Property assertion 2: Valid consultation types should be stored in database
        await db.appointments.insert_one(appointment)
        
        # Retrieve and verify
        retrieved = await db.appointments.find_one({"id": appointment["id"]}, {"_id": 0})
        assert retrieved is not None, "Appointment was not stored in database"
        assert retrieved["consultation_type"] in ["in-person", "video"], \
            f"Invalid consultation_type found in database: {retrieved['consultation_type']}"
        
        # Property assertion 3: consultation_type should match exactly what was stored
        assert retrieved["consultation_type"] == appointment["consultation_type"], \
            f"consultation_type mismatch: expected {appointment['consultation_type']}, got {retrieved['consultation_type']}"
    
    finally:
        # Cleanup
        await db.appointments.delete_one({"id": appointment["id"]})


@settings(max_examples=100)
@given(
    appointment_data=appointment_create_data(),
    invalid_type=invalid_consultation_types()
)
@pytest.mark.asyncio
async def test_property_consultation_type_validation_invalid_types(appointment_data, invalid_type):
    """
    Feature: multi-service-booking-system, Property 25: Consultation type validation
    
    Property: For any appointment, the consultation_type should be either "in-person" or "video" and no other values.
    This test verifies that invalid consultation types are rejected.
    
    Validates: Requirements 18.5
    """
    # Set the invalid consultation type
    appointment_data["consultation_type"] = invalid_type
    
    # Property assertion 1: Invalid consultation types should be rejected by AppointmentCreate model
    with pytest.raises(ValidationError) as exc_info:
        AppointmentCreate(**appointment_data)
    
    # Verify the error message mentions consultation_type validation
    error_str = str(exc_info.value)
    assert "consultation_type" in error_str.lower(), \
        f"ValidationError should mention consultation_type, but got: {error_str}"
    
    # Property assertion 2: Invalid consultation types should be rejected by Appointment model
    appointment_data_full = {
        **appointment_data,
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "status": "pending",
        "created_at": datetime.now(timezone.utc)
    }
    
    with pytest.raises(ValidationError) as exc_info:
        Appointment(**appointment_data_full)
    
    # Verify the error message mentions consultation_type validation
    error_str = str(exc_info.value)
    assert "consultation_type" in error_str.lower(), \
        f"ValidationError should mention consultation_type, but got: {error_str}"


@settings(max_examples=50)
@given(appointment_data=appointment_create_data())
@pytest.mark.asyncio
async def test_property_consultation_type_validation_default_value(appointment_data):
    """
    Feature: multi-service-booking-system, Property 25: Consultation type validation
    
    Property: For any appointment, the consultation_type should be either "in-person" or "video" and no other values.
    This test verifies that the default value is valid.
    
    Validates: Requirements 18.5
    """
    # Remove consultation_type to test default behavior
    if "consultation_type" in appointment_data:
        del appointment_data["consultation_type"]
    
    # Property assertion 1: Default consultation_type should be valid
    appointment_create = AppointmentCreate(**appointment_data)
    assert appointment_create.consultation_type in ["in-person", "video"], \
        f"Default consultation_type is invalid: {appointment_create.consultation_type}"
    
    # Property assertion 2: Default should be "in-person" as specified in the model
    assert appointment_create.consultation_type == "in-person", \
        f"Default consultation_type should be 'in-person', got: {appointment_create.consultation_type}"


@settings(max_examples=50)
@given(appointment=valid_appointment_data())
@pytest.mark.asyncio
async def test_property_consultation_type_validation_case_sensitivity(appointment):
    """
    Feature: multi-service-booking-system, Property 25: Consultation type validation
    
    Property: For any appointment, the consultation_type should be either "in-person" or "video" and no other values.
    This test verifies that validation is case-sensitive.
    
    Validates: Requirements 18.5
    """
    # Test case variations that should be rejected
    case_variations = [
        "IN-PERSON", "In-Person", "In-person", "in-Person", "IN-person",
        "VIDEO", "Video", "video ", " video", " in-person", "in-person "
    ]
    
    for invalid_case in case_variations:
        appointment_data = appointment.copy()
        appointment_data["consultation_type"] = invalid_case
        appointment_data["id"] = str(uuid.uuid4())  # New ID for each test
        
        # Property assertion: Case variations should be rejected
        with pytest.raises(ValidationError):
            Appointment(**appointment_data)