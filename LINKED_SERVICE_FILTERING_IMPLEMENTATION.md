# Linked Service Filtering Implementation

## Task 4.2: Implement linked service filtering in booking flow

**Requirement 4.2**: When booking with a primary provider, show only linked services and filter out non-linked providers of same type.

## Implementation Summary

This implementation adds the ability to filter providers in the booking flow based on linked service relationships. When a user books an appointment through a primary provider, the system now shows only the providers that are explicitly linked to that primary provider, filtering out all non-linked providers of the same service type.

## Backend Changes

### 1. New API Endpoint

**Endpoint**: `GET /api/providers/booking-context/{primary_provider_id}`

**Query Parameters**:
- `service_type` (optional): Filter linked providers by service type (doctor, lab, dentist, ultrasound, other)

**Description**: Returns a filtered list of providers that are linked to the specified primary provider. This endpoint:
- Queries the `linked_services` collection for relationships where `primary_provider_id` matches
- Optionally filters by `service_type` if provided
- Fetches only the linked provider details
- Returns only providers with `status="approved"`
- Filters out all non-linked providers

**Example Usage**:
```javascript
// Get all linked services for a primary provider
GET /api/providers/booking-context/provider_123

// Get only linked lab services
GET /api/providers/booking-context/provider_123?service_type=lab
```

**Response**:
```json
[
  {
    "id": "linked_provider_1",
    "name": "City Lab Services",
    "service_type": "lab",
    "location": "Downtown",
    "status": "approved",
    ...
  }
]
```

### 2. Updated Appointment Model

**File**: `backend/server.py`

Added `referring_provider_id` field to `AppointmentCreate` model to track which provider referred the linked service (Requirement 4.5):

```python
class AppointmentCreate(BaseModel):
    provider_id: str
    service_id: Optional[str] = None
    branch_id: Optional[str] = None
    referring_provider_id: Optional[str] = None  # For Case 3: Linked services
    appointment_date: str
    appointment_time: str
    consultation_type: Optional[str] = "in-person"
    notes: Optional[str] = None
```

## Frontend Changes

### 1. LinkedServicesSelector Component

**File**: `frontend/src/components/LinkedServicesSelector.jsx`

A new React component that displays linked service providers in the booking flow:

**Features**:
- Fetches linked providers using the new API endpoint
- Displays providers in a selectable card format
- Shows provider details (name, specialty, location, rating, fees)
- Highlights selected provider
- Supports service type filtering
- Shows loading and empty states

**Props**:
- `primaryProviderId`: ID of the primary provider
- `serviceType`: Optional service type filter
- `onSelectProvider`: Callback when a provider is selected

**Usage**:
```jsx
<LinkedServicesSelector
  primaryProviderId={primaryProviderId}
  serviceType="lab"
  onSelectProvider={(provider) => setSelectedProvider(provider)}
/>
```

### 2. LinkedServiceBooking Page

**File**: `frontend/src/pages/LinkedServiceBooking.jsx`

A new page for booking appointments with linked services:

**Route**: `/book-linked/:primaryProviderId?service_type=lab`

**Features**:
- Shows the primary provider context (who is referring)
- Displays linked service providers using LinkedServicesSelector
- Allows date and time selection
- Supports consultation type selection (in-person/video)
- Creates appointments with `referring_provider_id` field
- Integrates with payment gateway
- Shows booking summary with referral information

**Flow**:
1. User selects a linked service provider
2. User selects date, time, and consultation type
3. User adds optional notes
4. System creates appointment with referring_provider_id
5. If fees apply, user proceeds to payment
6. Appointment is confirmed

### 3. App Routing Update

**File**: `frontend/src/App.js`

Added new route for linked service booking:

```javascript
<Route 
  path="/book-linked/:primaryProviderId" 
  element={user ? <LinkedServiceBooking /> : <Navigate to="/auth/patient" />} 
/>
```

## How It Works

### Scenario: Doctor refers patient to a linked lab

1. **Primary Provider Context**: Doctor (primary provider) has linked relationships with specific labs

2. **User Initiates Booking**: User navigates to `/book-linked/doctor_123?service_type=lab`

3. **System Filters Providers**: 
   - Backend queries `linked_services` collection for `primary_provider_id=doctor_123` and `service_type=lab`
   - Returns only the linked lab providers
   - Non-linked labs are completely filtered out

4. **User Selects Provider**: User sees only the linked labs and selects one

5. **Appointment Creation**: System creates appointment with:
   - `provider_id`: Selected linked lab ID
   - `referring_provider_id`: Doctor's ID (primary provider)
   - Other appointment details

6. **Result**: Appointment is created with proper referral tracking

## Key Benefits

1. **Controlled Referrals**: Primary providers can control which services they refer to
2. **Quality Assurance**: Providers can ensure patients go to trusted partners
3. **Referral Tracking**: System tracks which provider made the referral
4. **Filtered Experience**: Users only see relevant linked services, not all available providers
5. **Business Relationships**: Supports exclusive partnerships between providers

## Testing

### Manual Testing

Run the manual test script:

```bash
# Start the backend server first
cd backend
python server.py

# In another terminal, run the test
python test_linked_filtering_manual.py
```

### Integration Testing

1. Create a primary provider (e.g., a doctor)
2. Create linked service providers (e.g., labs)
3. Create linked service relationships using POST `/api/linked-services`
4. Navigate to `/book-linked/{primary_provider_id}?service_type=lab`
5. Verify only linked labs appear
6. Complete a booking and verify `referring_provider_id` is set

## Database Schema

### linked_services Collection

```javascript
{
  "id": "uuid",
  "primary_provider_id": "uuid",  // The referring provider
  "linked_provider_id": "uuid",   // The linked service provider
  "service_type": "lab",
  "is_exclusive": false,
  "restrictions": {
    "only_through_referral": false,
    "visible_in_search": true
  },
  "created_at": "ISO datetime"
}
```

### appointments Collection (Updated)

```javascript
{
  "id": "uuid",
  "user_id": "uuid",
  "provider_id": "uuid",           // The linked service provider
  "referring_provider_id": "uuid", // NEW: The primary provider who referred
  "appointment_date": "YYYY-MM-DD",
  "appointment_time": "HH:MM",
  ...
}
```

## Requirements Validation

✅ **Requirement 4.2**: When booking with a primary provider, show only linked services
- Implemented via `/api/providers/booking-context/{primary_provider_id}` endpoint
- Filters out non-linked providers of the same type
- Only returns providers explicitly linked to the primary provider

✅ **Requirement 4.5**: When a linked service appointment is created, record the referring provider's ID
- Added `referring_provider_id` field to AppointmentCreate model
- Field is populated during linked service booking
- Tracks which provider made the referral

## Files Modified

### Backend
- `backend/server.py`: Added endpoint and updated model

### Frontend
- `frontend/src/components/LinkedServicesSelector.jsx`: New component
- `frontend/src/pages/LinkedServiceBooking.jsx`: New page
- `frontend/src/App.js`: Added route

### Documentation
- `LINKED_SERVICE_FILTERING_IMPLEMENTATION.md`: This file
- `test_linked_filtering_manual.py`: Manual test script

## Next Steps

The following related tasks can now be implemented:

- **Task 4.3**: Write property test for linked service filtering
- **Task 4.4**: Implement restricted service exclusion from general search
- **Task 4.5**: Write property test for restricted services exclusion

## Conclusion

This implementation successfully adds linked service filtering to the booking flow, ensuring that when users book through a primary provider, they only see the services that provider has explicitly linked. This supports Case 3 of the multi-service booking system architecture and enables controlled referral relationships between healthcare providers.
