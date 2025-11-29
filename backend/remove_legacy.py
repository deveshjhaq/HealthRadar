import asyncio
import os
from motor.motor_asyncio import AsyncIOMotorClient
from dotenv import load_dotenv
from pathlib import Path

# Setup
ROOT_DIR = Path(__file__).parent
load_dotenv(ROOT_DIR / '.env')

async def remove_legacy_ids():
    try:
        # Connect to Local Database
        mongo_url = os.environ.get('MONGO_URL', 'mongodb://localhost:27017')
        client = AsyncIOMotorClient(mongo_url)
        db = client[os.environ.get('DB_NAME', 'healthradar')]
        
        print(f"Connected to: {db.name}")
        print("Cleaning database...")
        
        # $unset command field ko delete kar deti hai
        result = await db.users.update_many(
            {}, 
            {"$unset": {"legacy_id": ""}} 
        )
        
        print(f"✅ Success! Removed 'legacy_id' from {result.modified_count} users.")
        
    except Exception as e:
        print(f"❌ Error: {e}")
    finally:
        client.close()

if __name__ == "__main__":
    asyncio.run(remove_legacy_ids())