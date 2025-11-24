"""
Property-Based Test for Notification Chronological Ordering
Feature: multi-service-booking-system, Property 21: Notification chronological ordering
Validates: Requirements 14.2
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone, timedelta


# Strategies for generating test data
@st.composite
def user_data(draw):
    """Generate random user data"""
    unique_id = str(uuid.uuid4())
    return {
        "id": unique_id,
        "email": f"user_{unique_id[:8]}@test.com",
        "name": draw(st.text(min_size=3, max_size=30, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "phone": f"+1{draw(st.integers(min_value=1000000000, max_value=9999999999))}",
        "role": "end_user",
        "is_suspended": False,
        "created_at": datetime.now(timezone.utc).isoformat()
    }


@st.composite
def notification_data(draw):
    """Generate random notification data"""
    notification_types = ["info", "success", "warning", "error"]
    return {
        "id": str(uuid.uuid4()),
        "title": draw(st.text(min_size=5, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "message": draw(st.text(min_size=10, max_size=200, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' .,!?'))),
        "type": draw(st.sampled_from(notification_types)),
        "is_read": draw(st.booleans()),
        "link": None
    }


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture, HealthCheck.too_slow])
@given(
    user=user_data(),
    notification_count=st.integers(min_value=2, max_value=10),
    data=st.data()
)
@pytest.mark.asyncio
async def test_property_notification_chronological_ordering(user, notification_count, data):
    """
    Feature: multi-service-booking-system, Property 21: Notification chronological ordering
    
    Property: For any user's notification list, notifications should be ordered by created_at 
    timestamp in descending order (newest first)
    
    Validates: Requirements 14.2
    
    Test strategy:
    1. Create a user in database
    2. Create multiple notifications with different timestamps
    3. Retrieve notifications using the API logic (sort by created_at descending)
    4. Verify notifications are ordered from newest to oldest
    5. Verify each notification's created_at is >= the next notification's created_at
    """
    try:
        # Insert user into database
        await db.users.insert_one(user)
        user_id = user["id"]
        
        # Create multiple notifications with incrementing timestamps
        notifications = []
        base_time = datetime.now(timezone.utc)
        
        for i in range(notification_count):
            # Generate notification data using st.data()
            notif = data.draw(notification_data())
            
            # Create notification with specific timestamp
            # Add seconds to ensure different timestamps
            created_time = base_time + timedelta(seconds=i)
            
            notif_doc = {
                "id": notif["id"],
                "user_id": user_id,
                "title": notif["title"],
                "message": notif["message"],
                "type": notif["type"],
                "is_read": notif["is_read"],
                "link": notif["link"],
                "created_at": created_time.isoformat()
            }
            
            notifications.append(notif_doc)
            await db.notifications.insert_one(notif_doc)
        
        # Retrieve notifications using the same logic as the API endpoint
        # Sort by created_at in descending order (-1)
        retrieved_notifications = await db.notifications.find(
            {"user_id": user_id},
            {"_id": 0}
        ).sort("created_at", -1).to_list(100)
        
        # Convert string timestamps to datetime objects for comparison
        for n in retrieved_notifications:
            if isinstance(n['created_at'], str):
                n['created_at'] = datetime.fromisoformat(n['created_at'])
        
        # PROPERTY ASSERTION 1: Verify we got all notifications
        assert len(retrieved_notifications) == notification_count, \
            f"Expected {notification_count} notifications, got {len(retrieved_notifications)}"
        
        # PROPERTY ASSERTION 2: Verify chronological ordering (newest first)
        # Each notification's created_at should be >= the next notification's created_at
        for i in range(len(retrieved_notifications) - 1):
            current_time = retrieved_notifications[i]['created_at']
            next_time = retrieved_notifications[i + 1]['created_at']
            
            assert current_time >= next_time, \
                f"Notification at index {i} (created_at={current_time}) should be >= " \
                f"notification at index {i+1} (created_at={next_time}). " \
                f"Notifications are not in descending chronological order."
        
        # PROPERTY ASSERTION 3: Verify the first notification is the newest
        if len(retrieved_notifications) > 0:
            first_notif_time = retrieved_notifications[0]['created_at']
            for notif in retrieved_notifications[1:]:
                assert first_notif_time >= notif['created_at'], \
                    f"First notification (created_at={first_notif_time}) should be the newest, " \
                    f"but found notification with created_at={notif['created_at']}"
        
        # PROPERTY ASSERTION 4: Verify the last notification is the oldest
        if len(retrieved_notifications) > 0:
            last_notif_time = retrieved_notifications[-1]['created_at']
            for notif in retrieved_notifications[:-1]:
                assert notif['created_at'] >= last_notif_time, \
                    f"Last notification (created_at={last_notif_time}) should be the oldest, " \
                    f"but found notification with created_at={notif['created_at']}"
        
    finally:
        # Cleanup: Delete the test data
        await db.users.delete_one({"id": user["id"]})
        await db.notifications.delete_many({"user_id": user["id"]})
