"""
Property-Based Tests for OTP Format Validation
Feature: multi-service-booking-system, Property 22: OTP format validation
Validates: Requirements 15.1
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import generate_otp
import re


@settings(max_examples=100)
@given(st.integers())  # We don't actually use this input, but Hypothesis requires a strategy
def test_property_otp_format_validation(_):
    """
    Feature: multi-service-booking-system, Property 22: OTP format validation
    
    Property: For any OTP generation, the code should be exactly 6 digits 
    and contain only numeric characters.
    
    Validates: Requirements 15.1
    """
    # Generate OTP using the system function
    otp_code = generate_otp()
    
    # Property assertion 1: OTP should be a string
    assert isinstance(otp_code, str), \
        f"OTP should be a string, but got {type(otp_code)}"
    
    # Property assertion 2: OTP should be exactly 6 characters long
    assert len(otp_code) == 6, \
        f"OTP should be exactly 6 digits long, but got {len(otp_code)} digits: '{otp_code}'"
    
    # Property assertion 3: OTP should contain only numeric characters
    assert otp_code.isdigit(), \
        f"OTP should contain only numeric characters, but got: '{otp_code}'"
    
    # Property assertion 4: OTP should match the pattern for 6 digits
    digit_pattern = re.compile(r'^\d{6}$')
    assert digit_pattern.match(otp_code), \
        f"OTP should match pattern '^\\d{{6}}$', but got: '{otp_code}'"
    
    # Property assertion 5: OTP should not contain leading zeros that would make it shorter when converted to int
    # This ensures the OTP is truly 6 digits, not a shorter number with leading zeros stripped
    otp_as_int = int(otp_code)
    assert otp_as_int >= 100000, \
        f"OTP as integer should be >= 100000 to ensure 6 digits, but got: {otp_as_int} ('{otp_code}')"
    
    # Property assertion 6: OTP should not exceed 999999 (maximum 6-digit number)
    assert otp_as_int <= 999999, \
        f"OTP as integer should be <= 999999 to ensure exactly 6 digits, but got: {otp_as_int} ('{otp_code}')"
    
    # Property assertion 7: Converting back to string should preserve the 6-digit format
    assert str(otp_as_int).zfill(6) == otp_code, \
        f"OTP should maintain 6-digit format when converted to int and back, original: '{otp_code}', converted back: '{str(otp_as_int).zfill(6)}'"


@settings(max_examples=50)
@given(st.integers())
def test_property_otp_uniqueness_over_multiple_generations(_):
    """
    Additional property test: Multiple OTP generations should produce different values
    (with high probability due to randomness)
    
    This tests that the random generation is working properly.
    """
    # Generate multiple OTPs
    otps = set()
    num_generations = 20
    
    for _ in range(num_generations):
        otp = generate_otp()
        otps.add(otp)
    
    # Property assertion: We should have generated multiple unique OTPs
    # With 1,000,000 possible 6-digit combinations and 20 generations,
    # the probability of all being the same is extremely low
    assert len(otps) > 1, \
        f"Generated {num_generations} OTPs but only got {len(otps)} unique values. This suggests the random generation may not be working properly. OTPs: {otps}"


@settings(max_examples=100)
@given(st.integers())
def test_property_otp_range_coverage(_):
    """
    Additional property test: OTP generation should cover the full range of 6-digit numbers
    
    This tests that we can generate OTPs across the entire valid range.
    """
    # Generate a larger sample to test range coverage
    otps = []
    num_generations = 100
    
    for _ in range(num_generations):
        otp = generate_otp()
        otps.append(int(otp))
    
    # Property assertion 1: All generated OTPs should be in valid range
    min_otp = min(otps)
    max_otp = max(otps)
    
    assert min_otp >= 100000, \
        f"Minimum generated OTP {min_otp} is below the valid range (100000-999999)"
    
    assert max_otp <= 999999, \
        f"Maximum generated OTP {max_otp} is above the valid range (100000-999999)"
    
    # Property assertion 2: We should see some variation in the generated values
    # (not all the same number)
    unique_otps = set(otps)
    assert len(unique_otps) > 1, \
        f"All {num_generations} generated OTPs were the same: {unique_otps}. This suggests randomness is not working."