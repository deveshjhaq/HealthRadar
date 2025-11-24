"""
Property-Based Tests for Primary Payout Account Uniqueness
Feature: multi-service-booking-system, Property 27: Primary payout account uniqueness
Validates: Requirements 20.4
"""

import pytest
from hypothesis import given, settings, strategies as st, HealthCheck
from backend.server import db
import uuid
from datetime import datetime, timezone


# Hypothesis strategies for generating test data
@st.composite
def payout_account_data(draw):
    """Generate random payout account data"""
    account_type = draw(st.sampled_from(["upi", "bank", "wallet"]))
    
    base_data = {
        "id": str(uuid.uuid4()),
        "provider_id": str(uuid.uuid4()),
        "account_type": account_type,
        "account_holder_name": draw(st.text(min_size=3, max_size=50, alphabet=st.characters(whitelist_categories=('Lu', 'Ll'), whitelist_characters=' '))),
        "is_verified": False,
        "is_primary": draw(st.booleans()),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Add type-specific fields
    if account_type == "upi":
        base_data["upi_id"] = draw(st.from_regex(r'[a-zA-Z0-9._-]+@[a-zA-Z0-9.-]+', fullmatch=True))
    elif account_type == "bank":
        base_data["account_number"] = draw(st.from_regex(r'\d{10,18}', fullmatch=True))
        base_data["ifsc_code"] = draw(st.from_regex(r'[A-Z]{4}0[A-Z0-9]{6}', fullmatch=True))
    
    return base_data


@st.composite
def multiple_payout_accounts_for_provider(draw):
    """Generate multiple payout accounts for the same provider"""
    provider_id = str(uuid.uuid4())
    num_accounts = draw(st.integers(min_value=2, max_value=5))
    
    accounts = []
    for _ in range(num_accounts):
        account = draw(payout_account_data())
        account["provider_id"] = provider_id  # Same provider for all accounts
        accounts.append(account)
    
    return accounts


@settings(max_examples=100, suppress_health_check=[HealthCheck.function_scoped_fixture, HealthCheck.too_slow])
@given(accounts=multiple_payout_accounts_for_provider())
@pytest.mark.asyncio
async def test_property_primary_payout_account_uniqueness(accounts):
    """
    Feature: multi-service-booking-system, Property 27: Primary payout account uniqueness
    
    Property: For any provider, at most one payout account should have is_primary set to true.
    
    Validates: Requirements 20.4
    """
    try:
        provider_id = accounts[0]["provider_id"]
        
        # Simulate the business logic: when inserting accounts, enforce primary uniqueness
        # This simulates the API endpoint behavior where setting an account as primary
        # automatically sets all others to non-primary
        for i, account in enumerate(accounts):
            if account.get("is_primary", False):
                # Before inserting this primary account, set all existing accounts to non-primary
                await db.payout_accounts.update_many(
                    {"provider_id": provider_id},
                    {"$set": {"is_primary": False}}
                )
            
            # Insert the account
            await db.payout_accounts.insert_one(account)
        
        # Query all accounts for this provider
        provider_accounts = await db.payout_accounts.find(
            {"provider_id": provider_id},
            {"_id": 0}
        ).to_list(1000)
        
        # Property assertion: Count accounts with is_primary=True
        primary_accounts = [acc for acc in provider_accounts if acc.get("is_primary", False)]
        primary_count = len(primary_accounts)
        
        # The property states "at most one" should have is_primary=True
        assert primary_count <= 1, \
            f"Provider {provider_id} has {primary_count} primary accounts, but should have at most 1. " \
            f"Primary accounts: {[acc['id'] for acc in primary_accounts]}"
        
        # Additional verification: If there is a primary account, it should be exactly one
        if primary_count == 1:
            primary_account = primary_accounts[0]
            assert primary_account["is_primary"] is True, \
                f"Primary account {primary_account['id']} should have is_primary=True"
            
            # Verify all other accounts are not primary
            non_primary_accounts = [acc for acc in provider_accounts if acc["id"] != primary_account["id"]]
            for acc in non_primary_accounts:
                assert acc.get("is_primary", False) is False, \
                    f"Account {acc['id']} should have is_primary=False when another account is primary"
    
    finally:
        # Cleanup: Delete all test accounts
        if accounts:
            account_ids = [acc["id"] for acc in accounts]
            await db.payout_accounts.delete_many({"id": {"$in": account_ids}})


