"""
Test permission checking middleware (Task 7.3)
Tests Requirements 6.1-6.7: Role-based access control
"""
import pytest
from backend.server import (
    can_access_financial_data,
    can_access_settings,
    can_perform_basic_operations,
    validate_role_access,
    check_resource_ownership,
    db
)
from datetime import datetime, timezone
import uuid

# Test data
TEST_USER_ID = str(uuid.uuid4())
TEST_ADMIN_ID = str(uuid.uuid4())
TEST_EMPLOYEE_ID = str(uuid.uuid4())
TEST_DOCTOR_ID = str(uuid.uuid4())
TEST_PROVIDER_ID = str(uuid.uuid4())
TEST_APPOINTMENT_ID = str(uuid.uuid4())


class TestPermissionFunctions:
    """Test permission checking functions (Requirement 6.6)"""
    
    def test_can_access_financial_data_employee_denied(self):
        """Test that employees cannot access financial data"""
        employee = {"role": "employee"}
        assert can_access_financial_data(employee) == False
    
    def test_can_access_financial_data_other_roles_allowed(self):
        """Test that non-employee roles can access financial data"""
        doctor = {"role": "doctor"}
        assert can_access_financial_data(doctor) == True
        
        admin = {"role": "admin"}
        assert can_access_financial_data(admin) == True
        
        hospital = {"role": "hospital"}
        assert can_access_financial_data(hospital) == True
    
    def test_can_access_settings_employee_denied(self):
        """Test that employees cannot access settings"""
        employee = {"role": "employee"}
        assert can_access_settings(employee) == False
    
    def test_can_access_settings_other_roles_allowed(self):
        """Test that non-employee roles can access settings"""
        doctor = {"role": "doctor"}
        assert can_access_settings(doctor) == True
        
        admin = {"role": "admin"}
        assert can_access_settings(admin) == True
        
        hospital = {"role": "hospital"}
        assert can_access_settings(hospital) == True
    
    def test_can_perform_basic_operations_all_roles(self):
        """Test that all authenticated users can perform basic operations"""
        employee = {"role": "employee"}
        assert can_perform_basic_operations(employee) == True
        
        user = {"role": "end_user"}
        assert can_perform_basic_operations(user) == True
        
        admin = {"role": "admin"}
        assert can_perform_basic_operations(admin) == True
        
        doctor = {"role": "doctor"}
        assert can_perform_basic_operations(doctor) == True


class TestValidateRoleAccess:
    """Test role validation function (Requirements 6.1-6.7)"""
    
    @pytest.mark.asyncio
    async def test_validate_role_access_single_role_match(self):
        """Test role validation with single allowed role - matching"""
        admin = {"role": "admin"}
        assert await validate_role_access(admin, ["admin"]) == True
    
    @pytest.mark.asyncio
    async def test_validate_role_access_single_role_no_match(self):
        """Test role validation with single allowed role - not matching"""
        admin = {"role": "admin"}
        assert await validate_role_access(admin, ["doctor"]) == False
    
    @pytest.mark.asyncio
    async def test_validate_role_access_multiple_roles_match(self):
        """Test role validation with multiple allowed roles - matching"""
        doctor = {"role": "doctor"}
        assert await validate_role_access(doctor, ["admin", "doctor", "hospital"]) == True
    
    @pytest.mark.asyncio
    async def test_validate_role_access_multiple_roles_no_match(self):
        """Test role validation with multiple allowed roles - not matching"""
        doctor = {"role": "doctor"}
        assert await validate_role_access(doctor, ["admin", "hospital"]) == False
    
    @pytest.mark.asyncio
    async def test_validate_role_access_employee_role(self):
        """Test employee role validation"""
        employee = {"role": "employee"}
        assert await validate_role_access(employee, ["employee"]) == True
        assert await validate_role_access(employee, ["admin", "doctor"]) == False
    
    @pytest.mark.asyncio
    async def test_validate_role_access_all_roles(self):
        """Test validation for all supported roles"""
        roles = ["end_user", "doctor", "dentist", "lab", "ultrasound", "other_service", "hospital", "admin", "employee"]
        
        for role in roles:
            user = {"role": role}
            # Should match when role is in allowed list
            assert await validate_role_access(user, [role]) == True
            # Should not match when role is not in allowed list
            assert await validate_role_access(user, ["nonexistent_role"]) == False


class TestResourceOwnership:
    """Test resource ownership validation (Requirements 6.1-6.7)"""
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_admin_has_access(self):
        """Test that admin has access to all resources"""
        # Setup test data
        await db.appointments.insert_one({
            "id": TEST_APPOINTMENT_ID,
            "user_id": TEST_USER_ID,
            "provider_id": TEST_PROVIDER_ID,
            "appointment_date": "2025-12-01",
            "appointment_time": "10:00",
            "consultation_type": "in-person",
            "status": "pending",
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        try:
            admin = {"id": TEST_ADMIN_ID, "role": "admin"}
            has_access = await check_resource_ownership(admin, "appointment", TEST_APPOINTMENT_ID)
            assert has_access == True
        finally:
            # Cleanup
            await db.appointments.delete_many({"id": TEST_APPOINTMENT_ID})
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_appointment_owner(self):
        """Test that appointment owner has access"""
        # Setup test data
        await db.appointments.insert_one({
            "id": TEST_APPOINTMENT_ID,
            "user_id": TEST_USER_ID,
            "provider_id": TEST_PROVIDER_ID,
            "appointment_date": "2025-12-01",
            "appointment_time": "10:00",
            "consultation_type": "in-person",
            "status": "pending",
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        try:
            user = {"id": TEST_USER_ID, "role": "end_user"}
            has_access = await check_resource_ownership(user, "appointment", TEST_APPOINTMENT_ID)
            assert has_access == True
        finally:
            # Cleanup
            await db.appointments.delete_many({"id": TEST_APPOINTMENT_ID})
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_appointment_unauthorized(self):
        """Test that unauthorized user does not have access"""
        # Setup test data
        await db.appointments.insert_one({
            "id": TEST_APPOINTMENT_ID,
            "user_id": TEST_USER_ID,
            "provider_id": TEST_PROVIDER_ID,
            "appointment_date": "2025-12-01",
            "appointment_time": "10:00",
            "consultation_type": "in-person",
            "status": "pending",
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        try:
            user = {"id": TEST_EMPLOYEE_ID, "role": "employee"}
            has_access = await check_resource_ownership(user, "appointment", TEST_APPOINTMENT_ID)
            assert has_access == False
        finally:
            # Cleanup
            await db.appointments.delete_many({"id": TEST_APPOINTMENT_ID})
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_provider_owner(self):
        """Test provider ownership validation"""
        # Setup test data
        await db.providers.insert_one({
            "id": TEST_PROVIDER_ID,
            "user_id": TEST_DOCTOR_ID,
            "service_type": "doctor",
            "name": "Test Doctor",
            "location": "Test City",
            "address": "123 Test St",
            "rating": 4.5,
            "is_independent": True,
            "status": "approved",
            "is_verified": True,
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        try:
            # Doctor owns the provider
            doctor = {"id": TEST_DOCTOR_ID, "role": "doctor"}
            has_access = await check_resource_ownership(doctor, "provider", TEST_PROVIDER_ID)
            assert has_access == True
            
            # Regular user does not own the provider
            user = {"id": TEST_USER_ID, "role": "end_user"}
            has_access = await check_resource_ownership(user, "provider", TEST_PROVIDER_ID)
            assert has_access == False
        finally:
            # Cleanup
            await db.providers.delete_many({"id": TEST_PROVIDER_ID})
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_nonexistent_resource(self):
        """Test that nonexistent resources return False"""
        user = {"id": TEST_USER_ID, "role": "end_user"}
        has_access = await check_resource_ownership(user, "appointment", "nonexistent-id")
        assert has_access == False
    
    @pytest.mark.asyncio
    async def test_check_resource_ownership_hospital(self):
        """Test hospital ownership validation"""
        hospital_id = str(uuid.uuid4())
        
        # Setup test data
        await db.hospitals.insert_one({
            "id": hospital_id,
            "user_id": TEST_ADMIN_ID,
            "name": "Test Hospital",
            "location": "Test City",
            "address": "123 Hospital St",
            "phone": "1234567890",
            "email": "hospital@test.com",
            "created_at": datetime.now(timezone.utc).isoformat()
        })
        
        try:
            # Hospital owner has access
            owner = {"id": TEST_ADMIN_ID, "role": "hospital"}
            has_access = await check_resource_ownership(owner, "hospital", hospital_id)
            assert has_access == True
            
            # Other user does not have access
            user = {"id": TEST_USER_ID, "role": "end_user"}
            has_access = await check_resource_ownership(user, "hospital", hospital_id)
            assert has_access == False
        finally:
            # Cleanup
            await db.hospitals.delete_many({"id": hospital_id})


class TestRoleBasedAccessIntegration:
    """Integration tests for role-based access control"""
    
    def test_employee_role_restrictions(self):
        """Test that employee role has proper restrictions (Requirement 6.6)"""
        employee = {"role": "employee"}
        
        # Employees cannot access financial data
        assert can_access_financial_data(employee) == False
        
        # Employees cannot access settings
        assert can_access_settings(employee) == False
        
        # Employees can perform basic operations
        assert can_perform_basic_operations(employee) == True
    
    def test_admin_role_permissions(self):
        """Test that admin role has full permissions"""
        admin = {"role": "admin"}
        
        # Admins can access financial data
        assert can_access_financial_data(admin) == True
        
        # Admins can access settings
        assert can_access_settings(admin) == True
        
        # Admins can perform basic operations
        assert can_perform_basic_operations(admin) == True
    
    def test_provider_role_permissions(self):
        """Test that provider roles have appropriate permissions"""
        for role in ["doctor", "dentist", "lab", "ultrasound", "other_service"]:
            provider = {"role": role}
            
            # Providers can access financial data
            assert can_access_financial_data(provider) == True
            
            # Providers can access settings
            assert can_access_settings(provider) == True
            
            # Providers can perform basic operations
            assert can_perform_basic_operations(provider) == True
    
    def test_hospital_role_permissions(self):
        """Test that hospital role has appropriate permissions"""
        hospital = {"role": "hospital"}
        
        # Hospitals can access financial data
        assert can_access_financial_data(hospital) == True
        
        # Hospitals can access settings
        assert can_access_settings(hospital) == True
        
        # Hospitals can perform basic operations
        assert can_perform_basic_operations(hospital) == True
    
    def test_end_user_role_permissions(self):
        """Test that end_user role has appropriate permissions"""
        user = {"role": "end_user"}
        
        # End users can access financial data (their own)
        assert can_access_financial_data(user) == True
        
        # End users can access settings (their own)
        assert can_access_settings(user) == True
        
        # End users can perform basic operations
        assert can_perform_basic_operations(user) == True
