#!/usr/bin/env python3
"""Test script for consultation type validation"""

import sys
import os
sys.path.append(os.path.join(os.path.dirname(__file__), 'backend'))

from pydantic import BaseModel, Field, ValidationError, field_validator
from typing import Optional
import uuid
from datetime import datetime, timezone

class AppointmentCreate(BaseModel):
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    referring_provider_id: Optional[str] = None  # For Case 3: Linked services
    appointment_date: str
    appointment_time: str
    consultation_type: Optional[str] = "in-person"  # in-person, video
    notes: Optional[str] = None
    
    @field_validator('consultation_type')
    @classmethod
    def validate_consultation_type(cls, v):
        """Validate consultation_type is either 'in-person' or 'video' (Requirement 18.5)"""
        if v is not None and v not in ["in-person", "video"]:
            raise ValueError("consultation_type must be either 'in-person' or 'video'")
        return v

class Appointment(BaseModel):
    id: str = Field(default_factory=lambda: str(uuid.uuid4()))
    user_id: str
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    hospital_id: Optional[str] = None  # For Case 1: Hospital-integrated services
    referring_provider_id: Optional[str] = None  # For Case 3: Linked services
    appointment_date: str  # YYYY-MM-DD
    appointment_time: str  # HH:MM
    consultation_type: str = "in-person"  # in-person, video
    status: str = "pending"  # pending, confirmed, cancelled, completed
    notes: Optional[str] = None
    created_at: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    
    @field_validator('consultation_type')
    @classmethod
    def validate_consultation_type(cls, v):
        """Validate consultation_type is either 'in-person' or 'video' (Requirement 18.5)"""
        if v not in ["in-person", "video"]:
            raise ValueError("consultation_type must be either 'in-person' or 'video'")
        return v

def test_consultation_type_validation():
    print("Testing consultation type validation...")
    
    # Test valid consultation types
    try:
        appt1 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type='in-person'
        )
        print('✓ Valid consultation_type "in-person" accepted')
    except Exception as e:
        print(f'✗ Error with "in-person": {e}')

    try:
        appt2 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type='video'
        )
        print('✓ Valid consultation_type "video" accepted')
    except Exception as e:
        print(f'✗ Error with "video": {e}')

    # Test default value (None should default to "in-person")
    try:
        appt3 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00'
        )
        print('✓ Default consultation_type accepted')
    except Exception as e:
        print(f'✗ Error with default: {e}')

    # Test invalid consultation type
    try:
        appt4 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type='invalid'
        )
        print('✗ Invalid consultation_type should have been rejected')
    except ValidationError as e:
        print('✓ Invalid consultation_type correctly rejected')
    except Exception as e:
        print(f'✗ Unexpected error: {e}')

    # Test Appointment model
    try:
        appt5 = Appointment(
            user_id='test',
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type='invalid'
        )
        print('✗ Invalid consultation_type in Appointment should have been rejected')
    except ValidationError as e:
        print('✓ Invalid consultation_type in Appointment correctly rejected')
    except Exception as e:
        print(f'✗ Unexpected error in Appointment: {e}')

    # Test edge cases
    try:
        appt6 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type='IN-PERSON'  # Wrong case
        )
        print('✗ Case-sensitive validation should have rejected "IN-PERSON"')
    except ValidationError as e:
        print('✓ Case-sensitive validation correctly rejected "IN-PERSON"')
    except Exception as e:
        print(f'✗ Unexpected error with case: {e}')

    try:
        appt7 = AppointmentCreate(
            provider_id='test',
            appointment_date='2025-01-01',
            appointment_time='10:00',
            consultation_type=''  # Empty string
        )
        print('✗ Empty string should have been rejected')
    except ValidationError as e:
        print('✓ Empty string correctly rejected')
    except Exception as e:
        print(f'✗ Unexpected error with empty string: {e}')

if __name__ == "__main__":
    test_consultation_type_validation()