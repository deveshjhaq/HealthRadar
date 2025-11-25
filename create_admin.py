"""
Script to create an admin user in MongoDB
Run this once to create your admin account
"""
import asyncio
from motor.motor_asyncio import AsyncIOMotorClient
from datetime import datetime, timezone
import uuid
import bcrypt

async def create_admin_user():
    # Connect to MongoDB
    client = AsyncIOMotorClient("mongodb://localhost:27017")
    db = client.healthradar
    
    # Admin user details
    admin_data = {
        "id": str(uuid.uuid4()),
        "name": "Admin",
        "email": "admin@healthradar.com",
        "password": "$2b$12$K3lidgqCxy6.0DzbwC1pV.liLHsnF1zyv3UstRd6RDqXHOgkpByoW",  # admin123
        "phone": "9999999999",
        "role": "admin",
        "profile_image": None,
        "suspended": False,
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    # Check if admin already exists
    existing = await db.users.find_one({"email": "admin@healthradar.com"})
    
    if existing:
        print("❌ Admin user already exists!")
        print(f"   Email: {existing['email']}")
        print(f"   Role: {existing['role']}")
    else:
        # Insert admin user
        await db.users.insert_one(admin_data)
        print("✅ Admin user created successfully!")
        print()
        print("📧 Login Credentials:")
        print("   Email: admin@healthradar.com")
        print("   Password: admin123")
        print()
        print("🔐 Please change the password after first login!")
    
    client.close()

if __name__ == "__main__":
    asyncio.run(create_admin_user())
