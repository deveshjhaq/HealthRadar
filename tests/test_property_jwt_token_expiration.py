"""
Property-Based Tests for JWT Token Expiration
Feature: multi-service-booking-system, Property 2: JWT token expiration
Validates: Requirements 1.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import create_token, decode_token, JWT_EXPIRATION_HOURS
import jwt
from datetime import datetime, timezone, timedelta
from fastapi import HTTPException


# Hypothesis strategies for generating test data
@st.composite
def user_credentials(draw):
    """Generate random user credentials for token creation"""
    user_id = draw(st.uuids()).hex
    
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
    
    # Generate random role
    role = draw(st.sampled_from([
        'end_user', 'doctor', 'dentist', 'lab', 
        'ultrasound', 'other_service', 'hospital', 'admin', 'employee'
    ]))
    
    return {
        "user_id": user_id,
        "email": email,
        "role": role
    }


@settings(
    max_examples=100,
    suppress_health_check=[HealthCheck.function_scoped_fixture],
    deadline=2000
)
@given(credentials=user_credentials())
@pytest.mark.asyncio
async def test_property_jwt_token_expiration(credentials):
    """
    Feature: multi-service-booking-system, Property 2: JWT token expiration
    
    Property: For any successful login, the generated JWT token should expire 
    exactly 72 hours after creation.
    
    Validates: Requirements 1.2
    """
    user_id = credentials["user_id"]
    email = credentials["email"]
    role = credentials["role"]
    
    # Record the time before token creation
    time_before_creation = datetime.now(timezone.utc)
    
    # Create JWT token using the system's token creation function
    token = create_token(user_id, email, role)
    
    # Record the time after token creation
    time_after_creation = datetime.now(timezone.utc)
    
    # Property assertion 1: Token should not be None or empty
    assert token is not None, \
        "JWT token should not be None"
    assert token != "", \
        "JWT token should not be empty string"
    
    # Property assertion 2: Token should be a string
    assert isinstance(token, str), \
        f"JWT token should be a string, but got {type(token)}"
    
    # Property assertion 3: Token should be decodable
    decoded_payload = decode_token(token)
    assert decoded_payload is not None, \
        "Decoded token payload should not be None"
    
    # Property assertion 4: Decoded payload should contain expected fields
    assert "user_id" in decoded_payload, \
        "Token payload should contain user_id"
    assert "email" in decoded_payload, \
        "Token payload should contain email"
    assert "role" in decoded_payload, \
        "Token payload should contain role"
    assert "exp" in decoded_payload, \
        "Token payload should contain expiration time (exp)"
    
    # Property assertion 5: Payload data should match input
    assert decoded_payload["user_id"] == user_id, \
        f"Token user_id should match input: expected {user_id}, got {decoded_payload['user_id']}"
    assert decoded_payload["email"] == email, \
        f"Token email should match input: expected {email}, got {decoded_payload['email']}"
    assert decoded_payload["role"] == role, \
        f"Token role should match input: expected {role}, got {decoded_payload['role']}"
    
    # Property assertion 6: Expiration time should be exactly 72 hours from creation
    exp_timestamp = decoded_payload["exp"]
    exp_datetime = datetime.fromtimestamp(exp_timestamp, tz=timezone.utc)
    
    # Calculate expected expiration time (72 hours from creation)
    # We use a range because token creation takes some time
    expected_exp_min = time_before_creation + timedelta(hours=JWT_EXPIRATION_HOURS)
    expected_exp_max = time_after_creation + timedelta(hours=JWT_EXPIRATION_HOURS)
    
    # Allow 1 second tolerance for timing differences
    tolerance = timedelta(seconds=1)
    
    assert expected_exp_min - tolerance <= exp_datetime <= expected_exp_max + tolerance, \
        f"Token expiration should be exactly {JWT_EXPIRATION_HOURS} hours from creation. " \
        f"Expected between {expected_exp_min} and {expected_exp_max}, " \
        f"but got {exp_datetime}"
    
    # Property assertion 7: Token should be valid immediately after creation
    try:
        decoded_again = decode_token(token)
        assert decoded_again is not None, \
            "Token should be valid immediately after creation"
    except HTTPException as e:
        pytest.fail(f"Token should be valid immediately after creation, but got error: {e.detail}")
    
    # Property assertion 8: Expiration should be exactly JWT_EXPIRATION_HOURS (72 hours)
    time_until_expiration = exp_datetime - time_after_creation
    hours_until_expiration = time_until_expiration.total_seconds() / 3600
    
    # Allow small tolerance for computation time (within 1 second = 0.0003 hours)
    assert abs(hours_until_expiration - JWT_EXPIRATION_HOURS) < 0.001, \
        f"Token should expire in exactly {JWT_EXPIRATION_HOURS} hours, " \
        f"but expires in {hours_until_expiration:.6f} hours"


@settings(
    max_examples=50,
    suppress_health_check=[HealthCheck.function_scoped_fixture],
    deadline=2000
)
@given(credentials=user_credentials())
@pytest.mark.asyncio
async def test_property_expired_token_rejection(credentials):
    """
    Additional property test: Expired tokens should be rejected
    
    This tests that tokens with past expiration times are properly rejected.
    """
    user_id = credentials["user_id"]
    email = credentials["email"]
    role = credentials["role"]
    
    # Import JWT library to create a token with custom expiration
    from backend.server import JWT_SECRET, JWT_ALGORITHM
    
    # Create a token that expired 1 hour ago
    past_time = datetime.now(timezone.utc) - timedelta(hours=1)
    payload = {
        'user_id': user_id,
        'email': email,
        'role': role,
        'exp': past_time
    }
    expired_token = jwt.encode(payload, JWT_SECRET, algorithm=JWT_ALGORITHM)
    
    # Property assertion 1: Expired token should raise HTTPException
    with pytest.raises(HTTPException) as exc_info:
        decode_token(expired_token)
    
    # Property assertion 2: Exception should have 401 status code
    assert exc_info.value.status_code == 401, \
        f"Expired token should return 401 status code, but got {exc_info.value.status_code}"
    
    # Property assertion 3: Exception detail should mention expiration
    assert "expired" in exc_info.value.detail.lower(), \
        f"Error message should mention token expiration, but got: {exc_info.value.detail}"


@settings(
    max_examples=50,
    suppress_health_check=[HealthCheck.function_scoped_fixture],
    deadline=2000
)
@given(credentials=user_credentials())
@pytest.mark.asyncio
async def test_property_token_expiration_consistency(credentials):
    """
    Additional property test: Multiple tokens should have consistent expiration behavior
    
    This tests that all tokens created for the same user have the same expiration duration.
    """
    user_id = credentials["user_id"]
    email = credentials["email"]
    role = credentials["role"]
    
    # Create multiple tokens for the same user
    token1 = create_token(user_id, email, role)
    token2 = create_token(user_id, email, role)
    
    # Decode both tokens
    payload1 = decode_token(token1)
    payload2 = decode_token(token2)
    
    # Property assertion 1: Both tokens should have expiration times
    assert "exp" in payload1, "First token should have expiration"
    assert "exp" in payload2, "Second token should have expiration"
    
    # Property assertion 2: Expiration times should be very close (within 1 second)
    exp1 = datetime.fromtimestamp(payload1["exp"], tz=timezone.utc)
    exp2 = datetime.fromtimestamp(payload2["exp"], tz=timezone.utc)
    
    time_difference = abs((exp1 - exp2).total_seconds())
    assert time_difference < 1, \
        f"Tokens created in quick succession should have similar expiration times, " \
        f"but differ by {time_difference} seconds"
    
    # Property assertion 3: Both tokens should be valid
    try:
        decode_token(token1)
        decode_token(token2)
    except HTTPException as e:
        pytest.fail(f"Both tokens should be valid, but got error: {e.detail}")
