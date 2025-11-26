#!/usr/bin/env python3
"""
Quick test script to verify backend setup
Run this before starting the server to check for common issues
"""

import sys
import os

def test_imports():
    """Test if all required modules can be imported"""
    print("🔍 Testing Python imports...")
    
    required_modules = [
        'fastapi',
        'motor',
        'bcrypt',
        'jwt',
        'cloudinary',
        'httpx',
        'aiofiles',
        'pydantic',
        'dotenv'
    ]
    
    missing = []
    for module in required_modules:
        try:
            __import__(module)
            print(f"  ✅ {module}")
        except ImportError:
            print(f"  ❌ {module} - NOT FOUND")
            missing.append(module)
    
    if missing:
        print(f"\n⚠️  Missing modules: {', '.join(missing)}")
        print("Run: pip install -r backend/requirements.txt")
        return False
    
    print("✅ All required modules found!\n")
    return True

def test_env_file():
    """Test if .env file exists and has required variables"""
    print("🔍 Testing environment configuration...")
    
    env_path = os.path.join('backend', '.env')
    if not os.path.exists(env_path):
        print(f"  ❌ {env_path} not found!")
        return False
    
    print(f"  ✅ {env_path} exists")
    
    required_vars = [
        'MONGO_URL',
        'DB_NAME',
        'JWT_SECRET',
        'FAST2SMS_API_KEY',
        'CASHFREE_APP_ID',
        'CASHFREE_SECRET_KEY'
    ]
    
    from dotenv import load_dotenv
    load_dotenv(env_path)
    
    missing = []
    for var in required_vars:
        value = os.getenv(var)
        if not value:
            print(f"  ❌ {var} - NOT SET")
            missing.append(var)
        else:
            print(f"  ✅ {var}")
    
    if missing:
        print(f"\n⚠️  Missing environment variables: {', '.join(missing)}")
        return False
    
    print("✅ All required environment variables set!\n")
    return True

def test_backend_structure():
    """Test if backend directory structure is correct"""
    print("🔍 Testing backend structure...")
    
    required_files = [
        'backend/server.py',
        'backend/__init__.py',
        'backend/services/__init__.py',
        'backend/services/payment_service.py',
        'backend/services/sms_service.py',
        'backend/services/cloudinary_service.py',
        'backend/services/imagekit_service.py',
        'backend/services/appwrite_service.py'
    ]
    
    missing = []
    for file_path in required_files:
        if os.path.exists(file_path):
            print(f"  ✅ {file_path}")
        else:
            print(f"  ❌ {file_path} - NOT FOUND")
            missing.append(file_path)
    
    if missing:
        print(f"\n⚠️  Missing files: {', '.join(missing)}")
        return False
    
    print("✅ Backend structure is correct!\n")
    return True

def test_server_import():
    """Test if server.py can be imported"""
    print("🔍 Testing server import...")
    
    try:
        sys.path.insert(0, os.getcwd())
        from backend import server
        print("  ✅ backend.server imported successfully")
        print("✅ Server module is ready!\n")
        return True
    except Exception as e:
        print(f"  ❌ Failed to import server: {e}")
        return False

def main():
    print("=" * 60)
    print("🏥 HealthRadar Backend Test Suite")
    print("=" * 60)
    print()
    
    tests = [
        ("Python Imports", test_imports),
        ("Environment Configuration", test_env_file),
        ("Backend Structure", test_backend_structure),
        ("Server Import", test_server_import)
    ]
    
    results = []
    for name, test_func in tests:
        try:
            result = test_func()
            results.append((name, result))
        except Exception as e:
            print(f"❌ {name} failed with error: {e}\n")
            results.append((name, False))
    
    print("=" * 60)
    print("📊 Test Results Summary")
    print("=" * 60)
    
    passed = sum(1 for _, result in results if result)
    total = len(results)
    
    for name, result in results:
        status = "✅ PASS" if result else "❌ FAIL"
        print(f"{status} - {name}")
    
    print()
    print(f"Total: {passed}/{total} tests passed")
    
    if passed == total:
        print("\n🎉 All tests passed! Backend is ready to run.")
        print("\nTo start the server, run:")
        print("  python -m uvicorn backend.server:app --reload --port 8000")
        return 0
    else:
        print("\n⚠️  Some tests failed. Please fix the issues above.")
        return 1

if __name__ == "__main__":
    sys.exit(main())
