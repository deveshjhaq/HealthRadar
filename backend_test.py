#!/usr/bin/env python3

import requests
import sys
import json
from datetime import datetime, timedelta

class HealthRadarAPITester:
    def __init__(self, base_url="http://localhost:8000"):
        self.base_url = base_url
        self.api_url = f"{base_url}/api"
        self.token = None
        self.user_id = None
        self.tests_run = 0
        self.tests_passed = 0
        self.test_results = []

    def log_test(self, name, success, details=""):
        """Log test result"""
        self.tests_run += 1
        if success:
            self.tests_passed += 1
            print(f"✅ {name} - PASSED")
        else:
            print(f"❌ {name} - FAILED: {details}")
        
        self.test_results.append({
            "test": name,
            "success": success,
            "details": details
        })

    def run_test(self, name, method, endpoint, expected_status, data=None, headers=None):
        """Run a single API test"""
        url = f"{self.api_url}/{endpoint}"
        test_headers = {'Content-Type': 'application/json'}
        
        if self.token:
            test_headers['Authorization'] = f'Bearer {self.token}'
        
        if headers:
            test_headers.update(headers)

        try:
            if method == 'GET':
                response = requests.get(url, headers=test_headers, timeout=10)
            elif method == 'POST':
                response = requests.post(url, json=data, headers=test_headers, timeout=10)
            elif method == 'PATCH':
                response = requests.patch(url, json=data, headers=test_headers, timeout=10)

            success = response.status_code == expected_status
            details = f"Status: {response.status_code}"
            
            if not success:
                details += f" (Expected: {expected_status})"
                try:
                    error_data = response.json()
                    details += f" - {error_data.get('detail', 'Unknown error')}"
                except:
                    details += f" - {response.text[:100]}"

            self.log_test(name, success, details)
            
            if success:
                try:
                    return True, response.json()
                except:
                    return True, {}
            else:
                return False, {}

        except Exception as e:
            self.log_test(name, False, f"Exception: {str(e)}")
            return False, {}

    def test_root_endpoint(self):
        """Test root API endpoint"""
        return self.run_test("Root API", "GET", "", 200)

    def test_user_registration(self):
        """Test user registration"""
        timestamp = datetime.now().strftime('%H%M%S')
        user_data = {
            "name": f"Test User {timestamp}",
            "email": f"test{timestamp}@healthradar.com",
            "phone": "+91 9876543210",
            "password": "TestPass123!",
            "role": "end_user"
        }
        
        success, response = self.run_test("User Registration", "POST", "auth/register", 200, user_data)
        
        if success and 'token' in response:
            self.token = response['token']
            self.user_id = response['user']['id']
            return True, response
        return False, {}

    def test_user_login(self, email, password):
        """Test user login"""
        login_data = {"email": email, "password": password}
        success, response = self.run_test("User Login", "POST", "auth/login", 200, login_data)
        
        if success and 'token' in response:
            self.token = response['token']
            self.user_id = response['user']['id']
            return True, response
        return False, {}

    def test_get_current_user(self):
        """Test get current user"""
        return self.run_test("Get Current User", "GET", "auth/me", 200)

    def test_create_provider(self):
        """Test provider creation"""
        provider_data = {
            "service_type": "doctor",
            "name": "Dr. Test Provider",
            "specialty": "General Medicine",
            "experience_years": 10,
            "fees": 500.0,
            "location": "Mumbai",
            "address": "123 Test Street, Mumbai",
            "description": "Experienced general practitioner"
        }
        
        success, response = self.run_test("Create Provider", "POST", "providers", 200, provider_data)
        
        if success and 'id' in response:
            return True, response['id']
        return False, None

    def test_get_providers(self):
        """Test get all providers"""
        return self.run_test("Get All Providers", "GET", "providers", 200)

    def test_get_provider_by_id(self, provider_id):
        """Test get provider by ID"""
        return self.run_test("Get Provider by ID", "GET", f"providers/{provider_id}", 200)

    def test_search_providers(self):
        """Test provider search"""
        search_data = {
            "service_type": "doctor",
            "location": "Mumbai"
        }
        return self.run_test("Search Providers", "POST", "providers/search", 200, search_data)

    def test_create_appointment(self, provider_id):
        """Test appointment creation"""
        tomorrow = (datetime.now() + timedelta(days=1)).strftime('%Y-%m-%d')
        appointment_data = {
            "provider_id": provider_id,
            "appointment_date": tomorrow,
            "appointment_time": "10:00",
            "notes": "Regular checkup"
        }
        
        success, response = self.run_test("Create Appointment", "POST", "appointments", 200, appointment_data)
        
        if success and 'id' in response:
            return True, response['id']
        return False, None

    def test_get_user_appointments(self):
        """Test get user appointments"""
        return self.run_test("Get User Appointments", "GET", "appointments/user", 200)

    def test_update_appointment_status(self, appointment_id):
        """Test update appointment status"""
        return self.run_test("Update Appointment Status", "PATCH", f"appointments/{appointment_id}/status?status=confirmed", 200)

    def test_create_hospital(self):
        """Test hospital creation (requires hospital role)"""
        # First register a hospital user
        timestamp = datetime.now().strftime('%H%M%S')
        hospital_user_data = {
            "name": f"Test Hospital {timestamp}",
            "email": f"hospital{timestamp}@healthradar.com",
            "phone": "+91 9876543211",
            "password": "TestPass123!",
            "role": "hospital"
        }
        
        success, response = self.run_test("Hospital User Registration", "POST", "auth/register", 200, hospital_user_data)
        
        if success and 'token' in response:
            old_token = self.token
            self.token = response['token']
            
            hospital_data = {
                "name": "Test Hospital",
                "location": "Delhi",
                "address": "456 Hospital Street, Delhi",
                "phone": "+91 11 12345678",
                "email": "info@testhospital.com",
                "description": "Multi-specialty hospital",
                "facilities": ["ICU", "Emergency", "Surgery"]
            }
            
            success, response = self.run_test("Create Hospital", "POST", "hospitals", 200, hospital_data)
            
            # Restore original token
            self.token = old_token
            
            if success and 'id' in response:
                return True, response['id']
        
        return False, None

    def test_get_hospitals(self):
        """Test get all hospitals"""
        return self.run_test("Get All Hospitals", "GET", "hospitals", 200)

    def run_comprehensive_test(self):
        """Run all tests in sequence"""
        print("🚀 Starting HealthRadar API Comprehensive Testing")
        print("=" * 60)
        
        # Test 1: Root endpoint
        self.test_root_endpoint()
        
        # Test 2: User registration and authentication
        success, user_data = self.test_user_registration()
        if not success:
            print("❌ Registration failed, stopping tests")
            return self.generate_report()
        
        # Test 3: Get current user
        self.test_get_current_user()
        
        # Test 4: Provider operations
        success, provider_id = self.test_create_provider()
        if success:
            self.test_get_providers()
            self.test_get_provider_by_id(provider_id)
            self.test_search_providers()
            
            # Test 5: Appointment operations
            success, appointment_id = self.test_create_appointment(provider_id)
            if success:
                self.test_get_user_appointments()
                self.test_update_appointment_status(appointment_id)
        
        # Test 6: Hospital operations
        self.test_create_hospital()
        self.test_get_hospitals()
        
        # Test 7: Login with existing user
        if user_data and 'user' in user_data:
            email = user_data['user']['email']
            self.test_user_login(email, "TestPass123!")
        
        return self.generate_report()

    def generate_report(self):
        """Generate test report"""
        print("\n" + "=" * 60)
        print("📊 TEST SUMMARY")
        print("=" * 60)
        print(f"Total Tests: {self.tests_run}")
        print(f"Passed: {self.tests_passed}")
        print(f"Failed: {self.tests_run - self.tests_passed}")
        print(f"Success Rate: {(self.tests_passed/self.tests_run*100):.1f}%" if self.tests_run > 0 else "0%")
        
        failed_tests = [test for test in self.test_results if not test['success']]
        if failed_tests:
            print("\n❌ FAILED TESTS:")
            for test in failed_tests:
                print(f"  - {test['test']}: {test['details']}")
        
        return {
            "total_tests": self.tests_run,
            "passed_tests": self.tests_passed,
            "failed_tests": self.tests_run - self.tests_passed,
            "success_rate": (self.tests_passed/self.tests_run*100) if self.tests_run > 0 else 0,
            "failed_test_details": failed_tests
        }

def main():
    tester = HealthRadarAPITester()
    report = tester.run_comprehensive_test()
    
    # Return appropriate exit code
    return 0 if report['failed_tests'] == 0 else 1

if __name__ == "__main__":
    sys.exit(main())