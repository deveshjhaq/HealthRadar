"""
Property-Based Tests for Medical Record Initial Sharing State
Feature: multi-service-booking-system, Property 23: Medical record initial sharing state
Validates: Requirements 16.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import MedicalRecord, MedicalRecordCreate
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def medical_record_create_data(draw):
    """Generate random medical record creation data"""
    return {
        "patient_id": str(uuid.uuid4()),
        "document_ids": draw(st.lists(st.just(str(uuid.uuid4())), min_size=0, max_size=5)),
        "diagnosis": draw(st.one_of(st.none(), st.text(min_size=1, max_size=500))),
        "prescription": draw(st.one_of(st.none(), st.text(min_size=1, max_size=500))),
        "notes": draw(st.one_of(st.none(), st.text(min_size=1, max_size=1000))),
        "appointment_id": draw(st.one_of(st.none(), st.just(str(uuid.uuid4()))))
    }


@settings(max_examples=100)
@given(record_data=medical_record_create_data())
def test_property_medical_record_initial_sharing_state(record_data):
    """
    Feature: multi-service-booking-system, Property 23: Medical record initial sharing state
    
    Property: For any newly created medical record, is_shared should be false 
    and shared_with should be an empty list.
    
    Validates: Requirements 16.2
    """
    # Create medical record with generated data
    provider_id = str(uuid.uuid4())
    
    # Create MedicalRecord instance using the model
    medical_record = MedicalRecord(provider_id=provider_id, **record_data)
    
    # Property assertion 1: is_shared should be False for newly created records
    assert hasattr(medical_record, 'is_shared'), \
        "is_shared field is missing from medical record model"
    assert medical_record.is_shared is False, \
        f"Initial medical record is_shared should be False, but got '{medical_record.is_shared}'"
    
    # Property assertion 2: shared_with should be an empty list
    assert hasattr(medical_record, 'shared_with'), \
        "shared_with field is missing from medical record model"
    assert isinstance(medical_record.shared_with, list), \
        f"shared_with should be a list, but got {type(medical_record.shared_with)}"
    assert len(medical_record.shared_with) == 0, \
        f"Initial medical record shared_with should be empty list, but got {medical_record.shared_with}"
    
    # Property assertion 3: Verify that is_shared is specifically False, not just falsy
    assert medical_record.is_shared is False, \
        f"is_shared should be exactly False (boolean), not just falsy. Got: {medical_record.is_shared} (type: {type(medical_record.is_shared)})"
    
    # Property assertion 4: Verify that shared_with is exactly an empty list, not None or other falsy value
    assert medical_record.shared_with == [], \
        f"shared_with should be exactly an empty list [], not {medical_record.shared_with}"
    
    # Property assertion 5: Verify all other required fields are present and properly set
    assert hasattr(medical_record, 'id'), \
        "id field is missing from medical record model"
    assert medical_record.id is not None, \
        "id field should not be None"
    
    assert hasattr(medical_record, 'provider_id'), \
        "provider_id field is missing from medical record model"
    assert medical_record.provider_id == provider_id, \
        f"provider_id should be {provider_id}, but got {medical_record.provider_id}"
    
    assert hasattr(medical_record, 'patient_id'), \
        "patient_id field is missing from medical record model"
    assert medical_record.patient_id == record_data['patient_id'], \
        f"patient_id should be {record_data['patient_id']}, but got {medical_record.patient_id}"
    
    assert hasattr(medical_record, 'created_at'), \
        "created_at field is missing from medical record model"
    assert medical_record.created_at is not None, \
        "created_at field should not be None"
    
    # Property assertion 6: Verify that the model can be serialized (important for database storage)
    try:
        serialized = medical_record.model_dump()
        assert isinstance(serialized, dict), \
            "Medical record should be serializable to dict"
        assert 'is_shared' in serialized, \
            "Serialized medical record should contain is_shared field"
        assert 'shared_with' in serialized, \
            "Serialized medical record should contain shared_with field"
        assert serialized['is_shared'] is False, \
            f"Serialized is_shared should be False, but got {serialized['is_shared']}"
        assert serialized['shared_with'] == [], \
            f"Serialized shared_with should be empty list, but got {serialized['shared_with']}"
    except Exception as e:
        pytest.fail(f"Medical record model serialization failed: {e}")