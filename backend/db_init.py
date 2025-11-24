"""
Database initialization and migration script for Multi-Service Healthcare Booking System.
This script creates necessary indexes for optimized queries.

Requirements covered:
- 2.2: Hospital-provider relationships (parent_hospital_id index)
- 3.1: Independent provider flag
- 4.1: LinkedService collection for Case 3 relationships
"""

import asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path

ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

async def create_indexes():
    """Create database indexes for optimized queries"""
    
    # Connect to MongoDB
    mongo_url = os.environ['MONGO_URL']
    client = AsyncIOMotorClient(mongo_url)
    db = client[os.environ['DB_NAME']]
    
    print("Creating database indexes...")
    
    # Providers collection indexes
    print("Creating providers indexes...")
    
    # Compound index for search optimization (Requirement 7.5)
    # Supports multi-filter searches by status, service_type, and location
    await db.providers.create_index([
        ("status", 1),
        ("service_type", 1),
        ("location", 1)
    ], name="idx_provider_search")
    print("  ✓ Created compound index: status + service_type + location")
    
    # Index for hospital-provider relationships (Requirement 2.2)
    await db.providers.create_index([("parent_hospital_id", 1)], name="idx_parent_hospital")
    print("  ✓ Created index: parent_hospital_id")
    
    # Index for independent provider queries (Requirement 3.1)
    await db.providers.create_index([("is_independent", 1)], name="idx_is_independent")
    print("  ✓ Created index: is_independent")
    
    # Text index for name and specialty search (Requirement 7.3, 7.4)
    await db.providers.create_index([
        ("name", "text"),
        ("specialty", "text")
    ], name="idx_provider_text_search")
    print("  ✓ Created text index: name + specialty")
    
    # Appointments collection indexes
    print("Creating appointments indexes...")
    
    # Compound index for user appointments with status and date
    await db.appointments.create_index([
        ("user_id", 1),
        ("status", 1),
        ("appointment_date", 1)
    ], name="idx_user_appointments")
    print("  ✓ Created compound index: user_id + status + appointment_date")
    
    # Index for provider appointments
    await db.appointments.create_index([("provider_id", 1)], name="idx_provider_appointments")
    print("  ✓ Created index: provider_id")
    
    # Index for hospital appointments (Case 1)
    await db.appointments.create_index([("hospital_id", 1)], name="idx_hospital_appointments")
    print("  ✓ Created index: hospital_id")
    
    # Index for branch appointments
    await db.appointments.create_index([("branch_id", 1)], name="idx_branch_appointments")
    print("  ✓ Created index: branch_id")
    
    # Index for referring provider (Case 3 - linked services)
    await db.appointments.create_index([("referring_provider_id", 1)], name="idx_referring_provider")
    print("  ✓ Created index: referring_provider_id")
    
    # LinkedService collection indexes (Case 3 - Requirement 4.1)
    print("Creating linked_services indexes...")
    
    # Index for finding linked services by primary provider
    await db.linked_services.create_index([("primary_provider_id", 1)], name="idx_primary_provider")
    print("  ✓ Created index: primary_provider_id")
    
    # Index for finding which providers link to a service
    await db.linked_services.create_index([("linked_provider_id", 1)], name="idx_linked_provider")
    print("  ✓ Created index: linked_provider_id")
    
    # Compound index for exclusive service filtering
    await db.linked_services.create_index([
        ("linked_provider_id", 1),
        ("is_exclusive", 1)
    ], name="idx_exclusive_services")
    print("  ✓ Created compound index: linked_provider_id + is_exclusive")
    
    # Branches collection indexes
    print("Creating branches indexes...")
    
    # Index for provider branches
    await db.branches.create_index([("provider_id", 1)], name="idx_provider_branches")
    print("  ✓ Created index: provider_id")
    
    # Services collection indexes
    print("Creating services indexes...")
    
    # Index for provider services
    await db.services.create_index([("provider_id", 1)], name="idx_provider_services")
    print("  ✓ Created index: provider_id")
    
    # Reviews collection indexes
    print("Creating reviews indexes...")
    
    # Compound index for duplicate review prevention (Requirement 13.2)
    await db.reviews.create_index([
        ("user_id", 1),
        ("provider_id", 1)
    ], unique=True, name="idx_unique_user_provider_review")
    print("  ✓ Created unique compound index: user_id + provider_id")
    
    # Index for provider reviews
    await db.reviews.create_index([("provider_id", 1)], name="idx_provider_reviews")
    print("  ✓ Created index: provider_id")
    
    # Notifications collection indexes
    print("Creating notifications indexes...")
    
    # Compound index for user notifications with read status and timestamp
    await db.notifications.create_index([
        ("user_id", 1),
        ("is_read", 1),
        ("created_at", -1)
    ], name="idx_user_notifications")
    print("  ✓ Created compound index: user_id + is_read + created_at (desc)")
    
    # Medical Records collection indexes
    print("Creating medical_records indexes...")
    
    # Index for patient records
    await db.medical_records.create_index([("patient_id", 1)], name="idx_patient_records")
    print("  ✓ Created index: patient_id")
    
    # Index for provider records
    await db.medical_records.create_index([("provider_id", 1)], name="idx_provider_records")
    print("  ✓ Created index: provider_id")
    
    # Index for appointment records
    await db.medical_records.create_index([("appointment_id", 1)], name="idx_appointment_records")
    print("  ✓ Created index: appointment_id")
    
    # Chat Messages collection indexes
    print("Creating chat_messages indexes...")
    
    # Index for appointment messages
    await db.chat_messages.create_index([
        ("appointment_id", 1),
        ("created_at", 1)
    ], name="idx_appointment_messages")
    print("  ✓ Created compound index: appointment_id + created_at")
    
    # Payout Accounts collection indexes
    print("Creating payout_accounts indexes...")
    
    # Index for provider payout accounts
    await db.payout_accounts.create_index([("provider_id", 1)], name="idx_provider_payouts")
    print("  ✓ Created index: provider_id")
    
    # Compound index for primary account queries
    await db.payout_accounts.create_index([
        ("provider_id", 1),
        ("is_primary", 1)
    ], name="idx_primary_payout")
    print("  ✓ Created compound index: provider_id + is_primary")
    
    # Users collection indexes
    print("Creating users indexes...")
    
    # Unique index for email
    await db.users.create_index([("email", 1)], unique=True, name="idx_unique_email")
    print("  ✓ Created unique index: email")
    
    # Index for role-based queries
    await db.users.create_index([("role", 1)], name="idx_user_role")
    print("  ✓ Created index: role")
    
    # Hospitals collection indexes
    print("Creating hospitals indexes...")
    
    # Index for hospital user
    await db.hospitals.create_index([("user_id", 1)], name="idx_hospital_user")
    print("  ✓ Created index: user_id")
    
    # Index for location-based hospital search
    await db.hospitals.create_index([("location", 1)], name="idx_hospital_location")
    print("  ✓ Created index: location")
    
    # Documents (KYC) collection indexes
    print("Creating documents indexes...")
    
    # Index for provider documents
    await db.documents.create_index([("provider_id", 1)], name="idx_provider_documents")
    print("  ✓ Created index: provider_id")
    
    # Compound index for document status queries
    await db.documents.create_index([
        ("provider_id", 1),
        ("status", 1)
    ], name="idx_provider_doc_status")
    print("  ✓ Created compound index: provider_id + status")
    
    # Refunds collection indexes
    print("Creating refunds indexes...")
    
    # Index for appointment refunds
    await db.refunds.create_index([("appointment_id", 1)], name="idx_appointment_refunds")
    print("  ✓ Created index: appointment_id")
    
    # Index for refund status queries
    await db.refunds.create_index([("status", 1)], name="idx_refund_status")
    print("  ✓ Created index: status")
    
    # Audit Logs collection indexes
    print("Creating audit_logs indexes...")
    
    # Compound index for user audit trail
    await db.audit_logs.create_index([
        ("user_id", 1),
        ("timestamp", -1)
    ], name="idx_user_audit")
    print("  ✓ Created compound index: user_id + timestamp (desc)")
    
    # Index for resource audit queries
    await db.audit_logs.create_index([
        ("resource_type", 1),
        ("resource_id", 1)
    ], name="idx_resource_audit")
    print("  ✓ Created compound index: resource_type + resource_id")
    
    print("\n✅ All indexes created successfully!")
    
    # Close connection
    client.close()

async def verify_collections():
    """Verify that all required collections exist"""
    
    mongo_url = os.environ['MONGO_URL']
    client = AsyncIOMotorClient(mongo_url)
    db = client[os.environ['DB_NAME']]
    
    print("\nVerifying collections...")
    
    required_collections = [
        'users',
        'providers',
        'hospitals',
        'services',
        'availability',
        'appointments',
        'branches',
        'linked_services',  # Case 3: Linked and restricted services
        'reviews',
        'notifications',
        'medical_records',
        'chat_messages',
        'payout_accounts',
        'documents',
        'refunds',
        'audit_logs',
        'offers',
        'banners',
        'articles'
    ]
    
    existing_collections = await db.list_collection_names()
    
    for collection in required_collections:
        if collection in existing_collections:
            print(f"  ✓ {collection} exists")
        else:
            print(f"  ℹ {collection} will be created on first insert")
    
    client.close()

async def main():
    """Main function to run database initialization"""
    print("=" * 60)
    print("Multi-Service Healthcare Booking System")
    print("Database Initialization and Migration")
    print("=" * 60)
    print()
    
    try:
        await verify_collections()
        print()
        await create_indexes()
        print()
        print("=" * 60)
        print("Database initialization completed successfully!")
        print("=" * 60)
    except Exception as e:
        print(f"\n❌ Error during database initialization: {e}")
        raise

if __name__ == "__main__":
    asyncio.run(main())
