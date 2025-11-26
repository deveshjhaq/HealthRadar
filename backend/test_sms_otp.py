import asyncio
from backend.services.sms_service import Fast2SMSService

async def test_send_otp():
    service = Fast2SMSService()
    phone = input('Enter test phone number: ')
    otp = '123456'
    print(f'Sending OTP {otp} to {phone}...')
    result = await service.send_otp(phone, otp)
    print('Result:', result)

if __name__ == "__main__":
    asyncio.run(test_send_otp())
