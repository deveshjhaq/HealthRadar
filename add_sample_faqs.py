"""
Script to add sample FAQs to database
"""
import asyncio
from motor.motor_asyncio import AsyncIOMotorClient
from datetime import datetime, timezone
import uuid

async def add_sample_faqs():
    client = AsyncIOMotorClient("mongodb://localhost:27017")
    db = client.healthradar
    
    sample_faqs = [
        {
            "id": str(uuid.uuid4()),
            "question": "How do I book an appointment?",
            "answer": "You can book an appointment by searching for doctors or hospitals, selecting a provider, choosing an available time slot, and completing the payment. You'll receive a confirmation via SMS and email.",
            "category": "appointment",
            "order": 1,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "What payment methods are accepted?",
            "answer": "We accept all major payment methods including credit/debit cards, UPI, net banking, and digital wallets through our secure Cashfree payment gateway.",
            "category": "payment",
            "order": 2,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "Can I cancel or reschedule my appointment?",
            "answer": "Yes, you can cancel or reschedule your appointment from your dashboard. Cancellations made 24 hours before the appointment are eligible for a full refund. Refunds are processed within 5-7 business days.",
            "category": "appointment",
            "order": 3,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "How do I verify my phone number?",
            "answer": "During registration, you'll receive a 6-digit OTP on your phone number. Enter this OTP to verify your account. This verification is mandatory for account security.",
            "category": "account",
            "order": 4,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "What types of healthcare services are available?",
            "answer": "HealthRadar offers doctor consultations, dental services, lab tests, ultrasound scans, hospital services, and more. You can browse all services from the homepage or services page.",
            "category": "services",
            "order": 5,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "Is my medical data secure?",
            "answer": "Yes, we take data security seriously. All your medical records and personal information are encrypted and stored securely. We comply with healthcare data protection standards and never share your data without consent.",
            "category": "security",
            "order": 6,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "How do video consultations work?",
            "answer": "For video consultations, you'll receive a video call link after booking. At your appointment time, click the link to join the consultation with your doctor through our secure ZegoCloud video platform.",
            "category": "consultation",
            "order": 7,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        },
        {
            "id": str(uuid.uuid4()),
            "question": "Can I get a refund if I cancel?",
            "answer": "Yes, cancellations made 24+ hours before the appointment receive a full refund. For late cancellations (less than 24 hours), you may be charged a cancellation fee. Refunds are processed within 5-7 business days.",
            "category": "payment",
            "order": 8,
            "is_active": True,
            "created_at": datetime.now(timezone.utc).isoformat(),
            "updated_at": datetime.now(timezone.utc).isoformat()
        }
    ]
    
    # Check if FAQs already exist
    existing_count = await db.faqs.count_documents({})
    
    if existing_count > 0:
        print(f"✅ Database already has {existing_count} FAQs")
    else:
        # Insert all FAQs
        await db.faqs.insert_many(sample_faqs)
        print(f"✅ Added {len(sample_faqs)} sample FAQs to database!")
        print("\nFAQs added:")
        for faq in sample_faqs:
            print(f"  - {faq['question']}")
    
    client.close()

if __name__ == "__main__":
    asyncio.run(add_sample_faqs())
