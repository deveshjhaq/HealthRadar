"""
Create admin user account
"""
import asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path
import bcrypt
import uuid
from datetime import datetime, timezone

ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

def hash_password(password: str) -> str:
    return bcrypt.hashpw(password.encode('utf-8'), bcrypt.gensalt()).decode('utf-8')

async def create_admin_user():
    """Create admin user account"""
    
    # Admin credentials
    admin_email = "admin@healthradar.com"
    admin_password = "admin123"  # Change this after first login!
    admin_name = "System Admin"
    admin_phone = "9999999999"
    
    # Connect to MongoDB
    mongo_url = os.environ['MONGO_URL']
    client = AsyncIOMotorClient(mongo_url)
    db = client[os.environ['DB_NAME']]
    
    print("Creating admin user...")
    
    # Check if admin already exists
    existing_admin = await db.users.find_one({"email": admin_email})
    
    if existing_admin:
        print(f"❌ Admin user with email {admin_email} already exists!")
        client.close()
        return
    
    # Create admin user
    admin_user = {
        "id": str(uuid.uuid4()),
        "email": admin_email,
        "name": admin_name,
        "phone": admin_phone,
        "role": "admin",
        "password": hash_password(admin_password),
        "created_at": datetime.now(timezone.utc).isoformat()
    }
    
    await db.users.insert_one(admin_user)
    
    print("\n✅ Admin user created successfully!")
    print("=" * 60)
    print("Admin Login Credentials:")
    print("=" * 60)
    print(f"Email:    {admin_email}")
    print(f"Password: {admin_password}")
    print("=" * 60)
    print("\n⚠️  IMPORTANT: Please change the password after first login!")
    
    client.close()

if __name__ == "__main__":
    asyncio.run(create_admin_user())
