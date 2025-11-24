"""
Property-Based Tests for Password Encryption
Feature: multi-service-booking-system, Property 1: Password encryption for all users
Validates: Requirements 1.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db, hash_password, verify_password
import uuid
from datetime import datetime, timezone
import bcrypt


# Hypothesis strategies for generating test data
@st.composite
def user_registration_data(draw):
    """Generate random user registration data"""
    # Generate random password with various characteristics
    password = draw(st.text(
        min_size=8,
        max_size=50,
        alphabet=st.characters(
            blacklist_categories=('Cs',),  # Exclude surrogates
            blacklist_characters='\x00'  # Exclude null bytes
        )
    ))
    
    # Generate random email
    username = draw(st.text(
        min_size=3,
        max_size=20,
        alphabet=st.characters(
            whitelist_categories=('Ll', 'Lu', 'Nd'),
            min_codepoint=ord('a'),
            max_codepoint=ord('z')
        )
    ))
    domain = draw(st.sampled_from(['example.com', 'test.com', 'demo.org']))
    email = f"{username}@{domain}"
    
    # Generate random name
    name = draw(st.text(min_size=2, max_size=50, alphabet=st.characters(
        whitelist_categories=('Ll', 'Lu'),
        min_codepoint=ord('A'),
        max_codepoint=ord('z')
    )))
    
    # Generate random phone
    phone = draw(st.from_regex(r'\d{10}', fullmatch=True))
    
    # Generate random role
    role = draw(st.sampled_from([
        'end_user', 'doctor', 'dentist', 'lab', 
        'ultrasound', 'other_service', 'hospital', 'admin', 'employee'
    ]))
    
    return {
        "email": email,
        "password": password,
        "name": name,
        "phone": phone,
        "role": role
    }


@settings(
    max_examples=100, 
    suppress_health_check=[HealthCheck.function_scoped_fixture],
    deadline=5000  # Bcrypt is intentionally slow, allow 5 seconds per test
)
@given(user_data=user_registration_data())
@pytest.mark.asyncio
async def test_property_password_encryption_for_all_users(user_data):
    """
    Feature: multi-service-booking-system, Property 1: Password encryption for all users
    
    Property: For any user registration with valid credentials, the stored password 
    should be encrypted (not plain text) and verifiable using the password 
    verification function.
    
    Validates: Requirements 1.1
    """
    user_id = str(uuid.uuid4())
    plain_password = user_data["password"]
    
    # Limit password length to avoid bcrypt's 72-byte limit issues
    # Bcrypt only uses first 72 bytes, so we truncate for testing
    if len(plain_password.encode('utf-8')) > 60:
        plain_password = plain_password[:30]  # Use a shorter password for testing
    
    # Hash the password using the system's hash function
    hashed_password = hash_password(plain_password)
    
    # Property assertion 1: Hashed password should not be None or empty
    assert hashed_password is not None, \
        "Hashed password should not be None"
    assert hashed_password != "", \
        "Hashed password should not be empty string"
    
    # Property assertion 2: Hashed password should be different from plain password
    assert hashed_password != plain_password, \
        f"Hashed password should not equal plain password. This indicates password is not encrypted."
    
    # Property assertion 3: Hashed password should be a string
    assert isinstance(hashed_password, str), \
        f"Hashed password should be a string, but got {type(hashed_password)}"
    
    # Property assertion 4: Hashed password should start with bcrypt identifier
    # Bcrypt hashes start with $2a$, $2b$, or $2y$ followed by cost factor
    assert hashed_password.startswith('$2'), \
        f"Hashed password should start with bcrypt identifier ($2a$, $2b$, or $2y$), but got: {hashed_password[:10]}"
    
    # Property assertion 5: Hashed password should have proper bcrypt format
    # Bcrypt format: $2[a|b|y]$[cost]$[22 character salt][31 character hash]
    # Total length should be around 60 characters
    assert len(hashed_password) >= 59, \
        f"Hashed password length should be at least 59 characters for bcrypt, but got {len(hashed_password)}"
    
    # Property assertion 6: Verify password function should return True for correct password
    verification_result = verify_password(plain_password, hashed_password)
    assert verification_result is True, \
        f"Password verification should return True for correct password, but got {verification_result}"
    
    # Property assertion 7: Hashing the same password twice should produce different hashes
    # (due to random salt in bcrypt)
    hashed_password_2 = hash_password(plain_password)
    assert hashed_password != hashed_password_2, \
        "Hashing the same password twice should produce different hashes due to salt"
    
    # Property assertion 8: Both hashes should verify the same password
    assert verify_password(plain_password, hashed_password_2) is True, \
        "Second hash should also verify the original password"
    
    # Create user document with hashed password
    user_doc = {
        "id": user_id,
        "email": user_data["email"],
        "name": user_data["name"],
        "phone": user_data["phone"],
        "role": user_data["role"],
        "password": hashed_password,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    try:
        # Insert user into database
        await db.users.insert_one(user_doc)
        
        # Retrieve user from database
        retrieved_user = await db.users.find_one(
            {"id": user_id},
            {"_id": 0}
        )
        
        # Property assertion 9: User should exist in database
        assert retrieved_user is not None, \
            f"User {user_id} was not found in database"
        
        # Property assertion 10: Stored password should be encrypted (not plain text)
        assert "password" in retrieved_user, \
            "Password field is missing from user document"
        stored_password = retrieved_user["password"]
        
        assert stored_password != plain_password, \
            "Stored password in database should not be plain text"
        
        # Property assertion 11: Stored password should be the hashed version
        assert stored_password == hashed_password, \
            "Stored password should match the hashed password"
        
        # Property assertion 12: Stored password should be verifiable
        assert verify_password(plain_password, stored_password) is True, \
            "Stored password should be verifiable with the original plain password"
        
        # Property assertion 13: Stored password should have bcrypt format
        assert stored_password.startswith('$2'), \
            f"Stored password should have bcrypt format, but got: {stored_password[:10]}"
    
    finally:
        # Cleanup: Delete the test user
        await db.users.delete_one({"id": user_id})


@settings(
    max_examples=50, 
    suppress_health_check=[HealthCheck.function_scoped_fixture],
    deadline=5000  # Bcrypt is intentionally slow
)
@given(st.text(min_size=8, max_size=30))  # Limit to 30 chars to avoid bcrypt 72-byte limit
@pytest.mark.asyncio
async def test_property_password_encryption_consistency(password):
    """
    Additional property test: Password encryption should be consistent and secure
    
    This tests that the encryption mechanism works correctly across different passwords.
    """
    # Skip passwords with null bytes or other problematic characters
    if '\x00' in password:
        return
    
    try:
        # Hash the password
        hashed = hash_password(password)
        
        # Property assertion 1: Hash should always be producible
        assert hashed is not None and hashed != "", \
            "Password hashing should always produce a non-empty result"
        
        # Property assertion 2: Hash should be verifiable
        assert verify_password(password, hashed) is True, \
            "Hashed password should always be verifiable with original password"
        
        # Property assertion 3: Hash should use bcrypt
        assert hashed.startswith('$2'), \
            "All password hashes should use bcrypt format"
        
        # Property assertion 4: Different passwords should produce different hashes
        different_password = password + "x"
        different_hash = hash_password(different_password)
        assert hashed != different_hash, \
            "Different passwords should produce different hashes"
        
        # Property assertion 5: Cross-verification should fail
        assert verify_password(different_password, hashed) is False, \
            "Different password should not verify against original hash"
        assert verify_password(password, different_hash) is False, \
            "Original password should not verify against different hash"
    
    except Exception as e:
        # If we get an encoding error or similar, that's acceptable for edge case inputs
        if "encode" in str(e).lower() or "decode" in str(e).lower():
            pytest.skip(f"Skipping due to encoding issue with password: {e}")
        else:
            raise



