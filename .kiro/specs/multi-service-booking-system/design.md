# Design Document

## Overview

The Multi-Service Healthcare Booking System extends the existing HealthRadar platform to support three distinct organizational models for healthcare service delivery. The system architecture enables hospital-integrated services (Case 1), independent standalone providers (Case 2), and linked/restricted service relationships (Case 3). The design implements role-based access control with dedicated admin panels, comprehensive appointment workflows, and intelligent service discovery that respects organizational boundaries and access restrictions.

## Architecture

### System Architecture

The system follows a three-tier architecture:

1. **Presentation Layer**: React-based frontend with role-specific dashboards
2. **Application Layer**: FastAPI backend with async operations using Motor (MongoDB async driver)
3. **Data Layer**: MongoDB for flexible document storage supporting complex relationships

### Key Architectural Patterns

- **Repository Pattern**: Data access abstraction for providers, hospitals, appointments
- **Service Layer**: Business logic encapsulation for booking, search, and authorization
- **Middleware Pattern**: JWT authentication and role-based authorization
- **Event-Driven**: Notification triggers on appointment status changes
- **Strategy Pattern**: Different search strategies for Case 1, 2, and 3 services

## Components and Interfaces

### 1. Service Discovery Engine

**Purpose**: Intelligent search and filtering that respects organizational models

**Components**:
- `SearchService`: Orchestrates search across different service types
- `HospitalServiceFilter`: Filters services within hospital context (Case 1)
- `IndependentServiceFilter`: Filters standalone services (Case 2)
- `LinkedServiceFilter`: Filters restricted services (Case 3)
- `SearchResultAggregator`: Combines and ranks results

**Interfaces**:
```python
class ISearchStrategy:
    async def search(query: SearchQuery, user_context: UserContext) -> List[Provider]
    async def apply_filters(providers: List[Provider], filters: Dict) -> List[Provider]
```

### 2. Appointment Management System

**Purpose**: Handle booking, scheduling, and appointment lifecycle

**Components**:
- `AppointmentService`: Core appointment operations
- `AvailabilityChecker`: Validates slot availability
- `AppointmentNotifier`: Triggers notifications on status changes
- `AppointmentValidator`: Validates booking rules and constraints

**Interfaces**:
```python
class IAppointmentService:
    async def create_appointment(data: AppointmentCreate, user: User) -> Appointment
    async def update_status(appointment_id: str, status: str, user: User) -> Appointment
    async def get_appointments(filters: AppointmentFilters) -> List[Appointment]
    async def check_availability(provider_id: str, date: str, time: str) -> bool
```

### 3. Role-Based Access Control (RBAC)

**Purpose**: Enforce permissions based on user roles

**Components**:
- `AuthorizationMiddleware`: Validates JWT and checks permissions
- `RolePermissionMapper`: Maps roles to allowed operations
- `ResourceAccessValidator`: Validates access to specific resources

**Interfaces**:
```python
class IAuthorizationService:
    async def check_permission(user: User, resource: str, action: str) -> bool
    async def get_user_capabilities(user: User) -> List[Capability]
    def require_role(roles: List[str]) -> Callable
```

### 4. Provider Relationship Manager

**Purpose**: Manage hospital-provider, provider-branch, and linked service relationships

**Components**:
- `HospitalProviderLinker`: Links providers to hospitals
- `BranchManager`: Manages multi-location providers
- `LinkedServiceManager`: Manages restricted service relationships

**Interfaces**:
```python
class IRelationshipManager:
    async def link_provider_to_hospital(provider_id: str, hospital_id: str) -> bool
    async def create_linked_service(primary_provider_id: str, linked_provider_id: str, restrictions: Dict) -> LinkedService
    async def get_linked_services(provider_id: str) -> List[Provider]
    async def is_service_accessible(service_id: str, user_context: UserContext) -> bool
```

### 5. Payment and Refund System

**Purpose**: Handle payment processing and refund workflows

**Components**:
- `CashfreePaymentService`: Integration with Cashfree gateway
- `RefundProcessor`: Manages refund requests and approvals
- `PaymentWebhookHandler`: Processes payment gateway callbacks

**Interfaces**:
```python
class IPaymentService:
    async def create_order(amount: float, customer: User, appointment: Appointment) -> PaymentOrder
    async def verify_payment(order_id: str) -> PaymentStatus
    async def process_refund(refund_request: RefundRequest) -> Refund
```

### 6. Notification System

**Purpose**: Multi-channel notifications (in-app, SMS, email)

**Components**:
- `NotificationDispatcher`: Routes notifications to appropriate channels
- `SMSService`: Fast2SMS integration
- `InAppNotificationService`: Database-backed notifications
- `NotificationTemplateEngine`: Generates notification content

**Interfaces**:
```python
class INotificationService:
    async def send_notification(user_id: str, notification: NotificationData) -> bool
    async def send_sms(phone: str, message: str) -> bool
    async def send_appointment_confirmation(appointment: Appointment) -> bool
```

## Data Models

### Core Entities

#### User
```python
{
    "id": "uuid",
    "email": "string",
    "name": "string",
    "phone": "string",
    "role": "end_user|doctor|dentist|lab|ultrasound|other_service|hospital|admin|employee",
    "is_suspended": "boolean",
    "created_at": "datetime"
}
```

#### Provider
```python
{
    "id": "uuid",
    "user_id": "uuid",
    "service_type": "doctor|dentist|lab|ultrasound|other",
    "name": "string",
    "specialty": "string?",
    "experience_years": "int?",
    "fees": "float?",
    "location": "string",
    "address": "string",
    "description": "string?",
    "rating": "float",
    "parent_hospital_id": "uuid?",  # Case 1: Hospital integration
    "is_independent": "boolean",     # Case 2: Independent service
    "status": "pending|approved|rejected",
    "is_verified": "boolean",
    "rejection_reason": "string?",
    "created_at": "datetime"
}
```

#### Hospital
```python
{
    "id": "uuid",
    "user_id": "uuid",
    "name": "string",
    "location": "string",
    "address": "string",
    "phone": "string",
    "email": "string",
    "description": "string?",
    "facilities": ["string"],
    "created_at": "datetime"
}
```

#### LinkedService (Case 3)
```python
{
    "id": "uuid",
    "primary_provider_id": "uuid",
    "linked_provider_id": "uuid",
    "service_type": "string",
    "is_exclusive": "boolean",
    "restrictions": {
        "only_through_referral": "boolean",
        "visible_in_search": "boolean"
    },
    "created_at": "datetime"
}
```

#### Branch
```python
{
    "id": "uuid",
    "provider_id": "uuid",
    "name": "string",
    "location": "string",
    "address": "string",
    "phone": "string",
    "email": "string?",
    "is_main": "boolean",
    "created_at": "datetime"
}
```

#### Appointment
```python
{
    "id": "uuid",
    "user_id": "uuid",
    "provider_id": "uuid",
    "service_id": "uuid?",
    "branch_id": "uuid?",
    "hospital_id": "uuid?",          # For Case 1
    "referring_provider_id": "uuid?", # For Case 3
    "appointment_date": "string",
    "appointment_time": "string",
    "consultation_type": "in-person|video",
    "status": "pending|confirmed|cancelled|completed",
    "notes": "string?",
    "created_at": "datetime"
}
```

### Relationship Models

#### Service
```python
{
    "id": "uuid",
    "provider_id": "uuid",
    "name": "string",
    "description": "string?",
    "price": "float",
    "duration_minutes": "int",
    "created_at": "datetime"
}
```

#### Availability
```python
{
    "id": "uuid",
    "provider_id": "uuid",
    "day_of_week": "int",  # 0-6
    "slots": [
        {
            "time": "string",  # HH:MM
            "available": "boolean"
        }
    ],
    "created_at": "datetime"
}
```

## C
orrectness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system-essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*



Property 1: Password encryption for all users
*For any* user registration with valid credentials, the stored password should be encrypted (not plain text) and verifiable using the password verification function
**Validates: Requirements 1.1**

Property 2: JWT token expiration
*For any* successful login, the generated JWT token should expire exactly 72 hours after creation
**Validates: Requirements 1.2**

Property 3: Hospital-provider linkage
*For any* provider created with a parent_hospital_id, querying that hospital's providers should include the newly created provider
**Validates: Requirements 2.2**

Property 4: Hospital internal services display
*For any* hospital with internal services, retrieving the hospital profile should return all associated providers regardless of service type
**Validates: Requirements 2.3**

Property 5: Independent provider flag
*For any* provider created without a parent_hospital_id, the is_independent flag should be set to true
**Validates: Requirements 3.1**

Property 6: Independent providers in search
*For any* search by service type, all independent providers of that type with approved status should appear in results
**Validates: Requirements 3.2**

Property 7: Linked service filtering
*For any* provider with linked services, booking flow should display only those linked services and exclude other providers of the same type
**Validates: Requirements 4.2**

Property 8: Restricted services exclusion
*For any* general search query, providers marked as restricted/linked should not appear in results unless accessed through the primary provider
**Validates: Requirements 4.3**

Property 9: Branch data persistence
*For any* branch creation, all provided fields (name, location, address, phone, email, is_main) should be retrievable from the database
**Validates: Requirements 5.1**

Property 10: Branch selection in appointments
*For any* appointment created with a branch_id, retrieving that appointment should return the same branch_id
**Validates: Requirements 5.3**

Property 11: Multi-filter AND logic
*For any* search with multiple filters (type, location, specialty), results should match ALL specified criteria, not just some
**Validates: Requirements 7.5**

Property 12: Approved providers only in search
*For any* search by non-admin users, all returned providers should have status equal to "approved"
**Validates: Requirements 7.6**

Property 13: Appointment data completeness
*For any* appointment creation, all required fields (user_id, provider_id, appointment_date, appointment_time) should be stored and retrievable
**Validates: Requirements 8.1**

Property 14: Initial appointment status
*For any* newly created appointment, the status should be "pending" and created_at timestamp should be set
**Validates: Requirements 8.5**

Property 15: Service-provider one-to-one relationship
*For any* service in the database, it should have exactly one provider_id and that provider should exist
**Validates: Requirements 9.5**

Property 16: Pending provider search exclusion
*For any* provider with status "pending", it should not appear in search results for non-admin users
**Validates: Requirements 10.4**

Property 17: Payment success triggers confirmation
*For any* successful payment, the associated appointment status should transition from "pending" to "confirmed"
**Validates: Requirements 11.2**

Property 18: Refund initial state
*For any* refund request creation, the status should be "pending" and all required fields (payment_id, appointment_id, amount, reason) should be stored
**Validates: Requirements 12.1**

Property 19: Duplicate review prevention
*For any* user and provider combination, attempting to create a second review should be rejected
**Validates: Requirements 13.2**

Property 20: Rating recalculation accuracy
*For any* provider, the rating field should equal the average of all review ratings for that provider, rounded to one decimal place
**Validates: Requirements 13.3**

Property 21: Notification chronological ordering
*For any* user's notification list, notifications should be ordered by created_at timestamp in descending order (newest first)
**Validates: Requirements 14.2**

Property 22: OTP format validation
*For any* OTP generation, the code should be exactly 6 digits and contain only numeric characters
**Validates: Requirements 15.1**

Property 23: Medical record initial sharing state
*For any* newly created medical record, is_shared should be false and shared_with should be an empty list
**Validates: Requirements 16.2**

Property 24: Message-appointment association
*For any* chat message, it should have exactly one appointment_id and that appointment should exist
**Validates: Requirements 17.4**

Property 25: Consultation type validation
*For any* appointment, the consultation_type should be either "in-person" or "video" and no other values
**Validates: Requirements 18.5**

Property 26: Revenue calculation accuracy
*For any* provider and date range, the calculated revenue should equal the sum of service prices for all completed appointments in that range
**Validates: Requirements 19.4**

Property 27: Primary payout account uniqueness
*For any* provider, at most one payout account should have is_primary set to true
**Validates: Requirements 20.4**

## Error Handling

### Error Categories

1. **Validation Errors** (400 Bad Request)
   - Invalid input data format
   - Missing required fields
   - Constraint violations (e.g., duplicate email)

2. **Authentication Errors** (401 Unauthorized)
   - Invalid or expired JWT token
   - Incorrect credentials
   - Missing authentication token

3. **Authorization Errors** (403 Forbidden)
   - Insufficient permissions for requested operation
   - Role-based access denial
   - Resource ownership violations

4. **Not Found Errors** (404 Not Found)
   - Requested resource doesn't exist
   - Invalid IDs in requests

5. **Business Logic Errors** (422 Unprocessable Entity)
   - Appointment slot already booked
   - Provider not approved
   - Service not available

6. **External Service Errors** (502/503)
   - Payment gateway failures
   - SMS service unavailable
   - Third-party API errors

### Error Response Format

```json
{
    "error": {
        "code": "ERROR_CODE",
        "message": "Human-readable error message",
        "details": {
            "field": "specific_field",
            "reason": "detailed_reason"
        }
    }
}
```

### Error Handling Strategies

1. **Graceful Degradation**: If SMS fails, continue with in-app notification
2. **Retry Logic**: Automatic retry for transient failures (payment webhooks, external APIs)
3. **Circuit Breaker**: Prevent cascading failures from external services
4. **Audit Logging**: Log all errors with context for debugging
5. **User-Friendly Messages**: Convert technical errors to understandable messages

## Testing Strategy

### Unit Testing

The system will use **pytest** for Python backend unit testing with the following focus areas:

1. **Model Validation Tests**
   - Test Pydantic model validation rules
   - Test field constraints and default values
   - Test model serialization/deserialization

2. **Business Logic Tests**
   - Test search filtering logic
   - Test appointment booking rules
   - Test rating calculation
   - Test role permission checks

3. **Integration Tests**
   - Test database operations with test MongoDB instance
   - Test API endpoints with FastAPI TestClient
   - Test authentication and authorization flows

4. **Edge Case Tests**
   - Empty search results
   - Boundary values (max appointments, rating limits)
   - Concurrent booking attempts
   - Invalid date/time formats

### Property-Based Testing

The system will use **Hypothesis** for Python property-based testing. Each correctness property will be implemented as a property-based test with minimum 100 iterations.

**Property Test Configuration**:
```python
from hypothesis import given, settings
import hypothesis.strategies as st

@settings(max_examples=100)
@given(user_data=st.builds(UserCreate))
async def test_password_encryption_property(user_data):
    # Test implementation
    pass
```

**Test Tagging Format**:
Each property-based test must include a comment with this exact format:
```python
# Feature: multi-service-booking-system, Property 1: Password encryption for all users
```

**Property Test Requirements**:
1. Each correctness property must be implemented as a single property-based test
2. Tests must run at least 100 iterations to cover input space
3. Tests must use Hypothesis strategies to generate random valid inputs
4. Tests must verify the property holds for all generated inputs
5. Property tests should be placed close to implementation to catch errors early

**Generator Strategies**:
- User data: random emails, names, phones, roles
- Provider data: random service types, locations, specialties
- Appointment data: random dates (future), times, consultation types
- Search queries: random combinations of filters
- Review data: random ratings (1-5), comments

### Frontend Testing

The React frontend will use **Jest** and **React Testing Library**:

1. **Component Tests**
   - Test role-specific dashboard rendering
   - Test form validation and submission
   - Test service card display (active vs coming soon)

2. **Integration Tests**
   - Test complete booking flow
   - Test search and filter interactions
   - Test authentication flow

3. **E2E Tests** (Optional)
   - Use Cypress or Playwright for critical user journeys
   - Test multi-step workflows (registration → search → booking → payment)

### Test Coverage Goals

- Backend: Minimum 80% code coverage
- Critical paths (booking, payment, auth): 95% coverage
- Property-based tests: Cover all 27 correctness properties

## Performance Considerations

### Database Optimization

1. **Indexes**
   - Compound index on `providers`: `{status: 1, service_type: 1, location: 1}`
   - Index on `appointments`: `{user_id: 1, status: 1, appointment_date: 1}`
   - Index on `providers`: `{parent_hospital_id: 1}` for hospital queries
   - Text index on `providers`: `{name: "text", specialty: "text"}` for search

2. **Query Optimization**
   - Use projection to fetch only required fields
   - Implement pagination for list endpoints (limit 50 items per page)
   - Cache frequently accessed data (provider profiles, hospital info)

3. **Connection Pooling**
   - Configure Motor with appropriate pool size (min: 10, max: 100)
   - Set connection timeout and retry logic

### API Performance

1. **Response Time Targets**
   - Search queries: < 500ms
   - Appointment creation: < 1s
   - Profile retrieval: < 200ms
   - Payment processing: < 3s (including gateway)

2. **Caching Strategy**
   - Cache approved provider list for 5 minutes
   - Cache hospital profiles for 10 minutes
   - Invalidate cache on updates

3. **Rate Limiting**
   - 100 requests per minute per user
   - 10 requests per minute for search endpoints
   - Separate limits for admin users (higher)

### Scalability

1. **Horizontal Scaling**
   - Stateless API design allows multiple backend instances
   - MongoDB replica set for read scaling
   - Load balancer for distributing requests

2. **Async Operations**
   - Use FastAPI async/await for I/O operations
   - Background tasks for notifications and emails
   - Queue system for heavy operations (analytics, reports)

## Security Considerations

### Authentication & Authorization

1. **JWT Security**
   - Use strong secret key (256-bit minimum)
   - Implement token refresh mechanism
   - Store tokens securely in httpOnly cookies (frontend)

2. **Password Security**
   - Bcrypt with salt rounds = 12
   - Enforce minimum password length (8 characters)
   - Implement password complexity rules

3. **Role-Based Access**
   - Validate user role on every protected endpoint
   - Implement resource ownership checks
   - Audit all admin actions

### Data Protection

1. **Sensitive Data**
   - Encrypt medical records at rest
   - Mask sensitive information in logs
   - Implement data retention policies

2. **API Security**
   - CORS configuration for allowed origins
   - Input validation and sanitization
   - SQL injection prevention (using MongoDB, but validate inputs)
   - XSS prevention in frontend

3. **Payment Security**
   - PCI DSS compliance through Cashfree
   - Never store card details
   - Verify webhook signatures
   - Use HTTPS for all payment communications

### Compliance

1. **HIPAA Considerations** (if applicable)
   - Audit logging of all data access
   - Encryption in transit and at rest
   - Access controls and authentication

2. **GDPR Compliance** (if applicable)
   - User data export functionality
   - Right to be forgotten (data deletion)
   - Consent management for data processing

## Deployment Architecture

### Development Environment

- Local MongoDB instance
- FastAPI development server with hot reload
- React development server (port 3000)
- Cashfree sandbox mode

### Production Environment

1. **Backend**
   - FastAPI with Gunicorn/Uvicorn workers
   - MongoDB Atlas or self-hosted replica set
   - Redis for caching (optional)
   - Nginx as reverse proxy

2. **Frontend**
   - React production build
   - Served via Nginx or CDN
   - Environment-specific configuration

3. **Infrastructure**
   - Docker containers for backend services
   - Kubernetes for orchestration (optional)
   - CI/CD pipeline (GitHub Actions, GitLab CI)
   - Monitoring (Prometheus, Grafana)

### Monitoring & Logging

1. **Application Monitoring**
   - API response times and error rates
   - Database query performance
   - Payment success/failure rates

2. **Logging**
   - Structured logging (JSON format)
   - Log levels: DEBUG, INFO, WARNING, ERROR
   - Centralized log aggregation (ELK stack)

3. **Alerts**
   - High error rates
   - Payment gateway failures
   - Database connection issues
   - Unusual traffic patterns

## Migration Strategy

### Phase 1: Core Features (Existing)
- User authentication
- Provider management
- Appointment booking
- Payment processing

### Phase 2: Multi-Service Enhancement (Current Spec)
- Hospital-integrated services (Case 1)
- Independent providers (Case 2)
- Linked services (Case 3)
- Multi-branch support
- Enhanced role-based access

### Phase 3: Coming Soon Services (Future)
- Medicines ordering
- Ambulance booking
- Telemedicine
- Home healthcare
- AI assistant (Sushruta+)
- Fitness tracking
- Meditation
- Blood bank

### Data Migration

1. **Existing Providers**
   - Add `is_independent` flag (default: true)
   - Add `parent_hospital_id` (default: null)
   - Migrate existing data without disruption

2. **Backward Compatibility**
   - Maintain existing API endpoints
   - Add new endpoints for enhanced features
   - Version API if breaking changes needed

## Future Enhancements

1. **AI/ML Features**
   - Symptom checker (Sushruta+ AI)
   - Personalized provider recommendations
   - Predictive appointment scheduling

2. **Advanced Analytics**
   - Provider performance dashboards
   - Patient health trends
   - Platform usage analytics

3. **Mobile Apps**
   - Native iOS and Android apps
   - Push notifications
   - Offline support

4. **Integrations**
   - Electronic Health Records (EHR) systems
   - Insurance claim automation
   - Pharmacy networks
   - Diagnostic lab integrations

5. **Telemedicine Enhancements**
   - AI-powered triage
   - Multi-party consultations
   - Screen sharing and annotations
   - Prescription e-signing
