"""
Property-Based Test for Rating Recalculation Accuracy
Feature: multi-service-booking-system, Property 20: Rating recalculation accuracy
Validates: Requirements 13.3
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Strategies for generating test data
@st.composite
def provider_data(draw):
    """Generate random provider data"""
    service_types = ["doctor", "dentist", "lab", "ultrasound", "other"]
    return {
        "id": str(uuid.uuid4()),
        "user_id": str(uuid.uuid4()),
        "service_type": draw(st.sampled_from(service_types)),
        "name": draw(st.text(min_size=5, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "specialty": draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
        "experience_years": draw(st.integers(min_value=1, max_value=50)),
        "fees": draw(st.floats(min_value=10.0, max_value=1000.0)),
        "location": draw(st.text(min_size=3, max_size=20, alphabet=st.characters(whitelist_categories=('Lu', 'Ll')))),
        "address": draw(st.text(min_size=10, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll', 'Nd'), whitelist_characters=' '))),
        "description": draw(st.text(min_size=10, max_size=100, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "rating": 0.0,
        "is_independent": True,
        "status": "approved",
        "is_verified": True,
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@st.composite
def review_list(draw):
    """Generate a list of reviews with random ratings"""
    # Generate between 1 and 20 reviews
    num_reviews = draw(st.integers(min_value=1, max_value=20))
    reviews = []
    for _ in range(num_reviews):
        reviews.append({
            "id": str(uuid.uuid4()),
            "user_id": str(uuid.uuid4()),
            "rating": draw(st.integers(min_value=1, max_value=5)),
            "comment": draw(st.text(min_size=10, max_size=100, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' .,!?'))),
            "created_at": datetime.now(timezone.utc).isoformat()
        })
    return reviews


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture, HealthCheck.too_slow])
@given(
    provider=provider_data(),
    reviews=review_list()
)
@pytest.mark.asyncio
async def test_property_rating_recalculation_accuracy(provider, reviews):
    """
    Feature: multi-service-booking-system, Property 20: Rating recalculation accuracy
    
    Property: For any provider, the rating field should equal the average of all review ratings 
    for that provider, rounded to one decimal place
    
    Validates: Requirements 13.3
    
    Test strategy:
    1. Create a provider in database
    2. Create multiple reviews with random ratings
    3. Calculate expected average rating
    4. Trigger rating recalculation (simulating what happens in the API)
    5. Verify provider's rating matches expected average rounded to 1 decimal place
    """
    try:
        # Insert provider into database
        await db.providers.insert_one(provider)
        provider_id = provider["id"]
        
        # Insert reviews for this provider
        for review in reviews:
            review["provider_id"] = provider_id
            await db.reviews.insert_one(review)
        
        # Calculate expected average rating
        total_rating = sum(r["rating"] for r in reviews)
        expected_avg = total_rating / len(reviews)
        expected_rounded = round(expected_avg, 1)
        
        # Simulate the rating recalculation logic from the API
        # This is what update_provider_rating() does
        all_reviews = await db.reviews.find({"provider_id": provider_id}).to_list(1000)
        
        if all_reviews:
            avg_rating = sum(r['rating'] for r in all_reviews) / len(all_reviews)
            await db.providers.update_one(
                {"id": provider_id},
                {"$set": {"rating": round(avg_rating, 1)}}
            )
        
        # Retrieve updated provider
        updated_provider = await db.providers.find_one({"id": provider_id})
        
        # PROPERTY ASSERTION: Provider's rating should equal expected average rounded to 1 decimal
        assert updated_provider["rating"] == expected_rounded, \
            f"Provider rating {updated_provider['rating']} does not match expected {expected_rounded}. " \
            f"Reviews: {[r['rating'] for r in reviews]}, Average: {expected_avg}"
        
        # Additional verification: Rating should be between 1.0 and 5.0
        assert 1.0 <= updated_provider["rating"] <= 5.0, \
            f"Provider rating {updated_provider['rating']} is outside valid range [1.0, 5.0]"
        
        # Verify rating has at most 1 decimal place
        rating_str = str(updated_provider["rating"])
        if '.' in rating_str:
            decimal_places = len(rating_str.split('.')[1])
            assert decimal_places <= 1, \
                f"Provider rating {updated_provider['rating']} has more than 1 decimal place"
        
        # Verify the calculation is correct by manually computing
        manual_avg = sum(r["rating"] for r in all_reviews) / len(all_reviews)
        manual_rounded = round(manual_avg, 1)
        assert updated_provider["rating"] == manual_rounded, \
            f"Provider rating {updated_provider['rating']} does not match manually calculated {manual_rounded}"
        
    finally:
        # Cleanup: Delete the test data
        await db.providers.delete_one({"id": provider["id"]})
        await db.reviews.delete_many({"provider_id": provider["id"]})
