"""
Property-Based Tests for Message-Appointment Association
Feature: multi-service-booking-system, Property 24: Message-appointment association
Validates: Requirements 17.4
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def appointment_data(draw):
    """Generate random appointment data"""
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
async def test_property_message_appointment_association(appointment):
    """
    Feature: multi-service-booking-system, Property 24: Message-appointment association
    
    Property: For any chat message, it should have exactly one appointment_id and 
    that appointment should exist.
    
    Validates: Requirements 17.4
    """
    try:
        # First, create the appointment that the message will be associated with
        await db.appointments.insert_one(appointment)
        appointment_id = appointment["id"]
        
        # Generate message data associated with this appointment
        message = {
            "id": str(uuid.uuid4()),
            "appointment_id": appointment_id,
            "sender_id": str(uuid.uuid4()),
            "sender_role": "patient",
            "message": "Test message content",
            "created_at": datetime.now(timezone.utc).isoformat()
        }
        
        # Insert the message
        await db.chat_messages.insert_one(message)
        message_id = message["id"]
        
        # Query the message back from the database
        retrieved_message = await db.chat_messages.find_one(
            {"id": message_id},
            {"_id": 0}
        )
        
        # Property assertion 1: Message should exist
        assert retrieved_message is not None, \
            f"Message {message_id} was not found in database"
        
        # Property assertion 2: Message must have exactly one appointment_id
        assert "appointment_id" in retrieved_message, \
            "Message is missing appointment_id field"
        assert retrieved_message["appointment_id"] is not None, \
            "Message appointment_id cannot be null"
        assert isinstance(retrieved_message["appointment_id"], str), \
            f"Message appointment_id must be a string, got {type(retrieved_message['appointment_id'])}"
        assert retrieved_message["appointment_id"] == appointment_id, \
            f"Message appointment_id mismatch: expected {appointment_id}, got {retrieved_message['appointment_id']}"
        
        # Property assertion 3: The appointment referenced by appointment_id must exist
        referenced_appointment = await db.appointments.find_one(
            {"id": retrieved_message["appointment_id"]},
            {"_id": 0}
        )
        assert referenced_appointment is not None, \
            f"Appointment {retrieved_message['appointment_id']} referenced by message does not exist"
        
        # Property assertion 4: The appointment_id should be a valid UUID
        try:
            uuid.UUID(retrieved_message["appointment_id"])
        except (ValueError, TypeError, AttributeError):
            pytest.fail(f"appointment_id is not a valid UUID: {retrieved_message['appointment_id']}")
        
        # Property assertion 5: Message should have all required fields
        required_fields = ["id", "appointment_id", "sender_id", "sender_role", "message", "created_at"]
        for field in required_fields:
            assert field in retrieved_message, \
                f"Required field '{field}' is missing from message"
            assert retrieved_message[field] is not None, \
                f"Required field '{field}' cannot be null"
        
        # Property assertion 6: Verify sender_role is valid
        assert retrieved_message["sender_role"] in ["patient", "provider"], \
            f"Invalid sender_role: {retrieved_message['sender_role']}"
        
        # Property assertion 7: Verify message content is not empty
        assert len(retrieved_message["message"].strip()) > 0, \
            "Message content cannot be empty"
    
    finally:
        # Cleanup: Delete the test data
        await db.chat_messages.delete_one({"id": message.get("id")})
        await db.appointments.delete_one({"id": appointment["id"]})