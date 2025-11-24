# Implementation Plan

- [x] 1. Database schema updates and migrations
  - Add new fields to existing Provider model (is_independent, parent_hospital_id)
  - Create LinkedService collection for Case 3 relationships
  - Create indexes for optimized queries
  - _Requirements: 2.2, 3.1, 4.1_

- [x] 2. Hospital-integrated services (Case 1)




- [x] 2.1 Implement hospital-provider linking


  - Update provider creation to accept parent_hospital_id
  - Add validation to ensure hospital exists before linking
  - _Requirements: 2.2_

- [x] 2.2 Implement hospital internal services query
  - Create endpoint to fetch all providers for a hospital
  - Filter providers by parent_hospital_id
  - _Requirements: 2.3_

- [x] 2.3 Write property test for hospital-provider linkage





















  - **Property 3: Hospital-provider linkage**
  - **Validates: Requirements 2.2**

- [x] 2.4 Write property test for hospital internal services display


  - **Property 4: Hospital internal services display**
  - **Validates: Requirements 2.3**

- [x] 2.5 Update appointment model to store hospital_id


  - Add hospital_id field to Appointment model
  - Update appointment creation to capture hospital context
  - _Requirements: 2.4_

- [x] 3. Independent service providers (Case 2)

- [x] 3.1 Implement independent provider flag
  - Set is_independent=true when parent_hospital_id is null
  - Add logic in provider creation endpoint
  - _Requirements: 3.1_

- [x] 3.2 Write property test for independent provider flag





  - **Property 5: Independent provider flag**
  - **Validates: Requirements 3.1**

- [x] 3.3 Update search to include independent providers
  - Modify search query to include providers with is_independent=true
  - Ensure independent providers appear in type-based searches
  - _Requirements: 3.2_

- [x] 3.4 Write property test for independent providers in search





  - **Property 6: Independent providers in search**
  - **Validates: Requirements 3.2**


- [x] 4. Linked and restricted services (Case 3)

- [x] 4.1 Create LinkedService model and endpoints
  - Define LinkedService schema with primary_provider_id and linked_provider_id
  - Create POST endpoint to establish linked service relationships
  - Create GET endpoint to fetch linked services for a provider
  - _Requirements: 4.1_

- [x] 4.2 Implement linked service filtering in booking flow



  - When booking with a primary provider, show only linked services
  - Filter out non-linked providers of same type
  - _Requirements: 4.2_

- [x] 4.3 Write property test for linked service filtering





  - **Property 7: Linked service filtering**
  - **Validates: Requirements 4.2**
-

- [x] 4.4 Implement restricted service exclusion from general search




  - Add is_exclusive flag to LinkedService
  - Exclude exclusive linked services from general search results
  - _Requirements: 4.3_

- [x] 4.5 Write property test for restricted services exclusion





  - **Property 8: Restricted services exclusion**
  - **Validates: Requirements 4.3**

- [x] 4.6 Update appointment model to store referring_provider_id
  - Add referring_provider_id field for Case 3 appointments
  - Track which provider referred the linked service
  - _Requirements: 4.5_

- [x] 5. Multi-branch management
- [x] 5.1 Implement branch CRUD operations
  - Create Branch model with all required fields
  - Implement POST /branches endpoint
  - Implement GET /branches/provider/{provider_id} endpoint
  - Implement DELETE /branches/{branch_id} endpoint
  - _Requirements: 5.1, 5.5_

- [x] 5.2 Write property test for branch data persistence


  - **Property 9: Branch data persistence**
  - **Validates: Requirements 5.1**

- [x] 5.3 Update provider profile to display branches




  - Fetch and display all branches when viewing provider
  - Show branch locations on map (if applicable)
  - _Requirements: 5.2_

- [x] 5.4 Implement branch selection in appointment booking
  - Add branch_id field to appointment creation
  - Allow users to select branch during booking
  - _Requirements: 5.3_

- [x] 5.5 Write property test for branch selection in appointments





  - **Property 10: Branch selection in appointments**
  - **Validates: Requirements 5.3**

- [x] 6. Enhanced search and filtering
- [x] 6.1 Implement multi-filter search logic
  - Support simultaneous filtering by type, location, specialty, name
  - Implement AND logic for multiple filters
  - _Requirements: 7.5_
-

- [x] 6.2 Write property test for multi-filter AND logic




  - **Property 11: Multi-filter AND logic**
  - **Validates: Requirements 7.5**

- [x] 6.3 Implement approved-only provider filtering
  - Ensure non-admin users only see approved providers
  - Add status check in search queries
  - _Requirements: 7.6_
-

- [x] 6.4 Write property test for approved providers only in search







  - **Property 12: Approved providers only in search**
  - **Validates: Requirements 7.6**

- [x] 6.5 Write property test for pending provider search exclusion












  - **Property 16: Pending provider search exclusion**
  - **Validates: Requirements 10.4**
-

- [x] 7. Role-based access control enhancements






-

- [x] 7.1 Implement role-specific dashboard endpoints





  - Create /dashboard/patient endpoint with patient-specific data
  - Create /dashboard/provider endpoint with provider-specific data
  - Create /dashboard/hospital endpoint with hospital-specific data
  - Create /dashboard/admin endpoint with admin-specific data
  - _Requirements: 6.1, 6.2, 6.3, 6.4, 6.5_

- [x] 7.2 Implement employee role with limited permissions






  - Add employee role to UserRole enum
  - Restrict employee access to basic operations only
  - Prevent employees from accessing financial data and settings
  - _Requirements: 6.6_

- [x] 7.3 Implement permission checking middleware







  - Create decorator for role-based endpoint protection
  - Validate user role before allowing access to resources
  - _Requirements: 6.1-6.7_

- [x] 8. Appointment enhancements
- [x] 8.1 Ensure appointment data completeness
  - Validate all required fields in appointment creation
  - Store all appointment details correctly
  - _Requirements: 8.1_
-

- [x] 8.2 Write property test for appointment data completeness




  - **Property 13: Appointment data completeness**
  - **Validates: Requirements 8.1**

- [x] 8.3 Implement initial appointment status logic
  - Set status to "pending" on creation
  - Record created_at timestamp



  - _Requirements: 8.5_


- [x] 8.4 Write property test for initial appointment status
  - **Property 14: Initial appointment status**
  - **Validates: Requirements 8.5**

- [x] 9. Service and provider data integrity

- [x] 9.1 Implement service-provider relationship validation
  - Ensure each service has exactly one provider
  - Validate provider exists when creating service
  - _Requirements: 9.5_

- [x] 9.2 Write property test for service-provider one-to-one relationship
  - **Property 15: Service-provider one-to-one relationship**
  - **Validates: Requirements 9.5**
-

- [x] 10. Payment and refund enhancements



- [x] 10.1 Implement payment success handler







  - Update appointment status to "confirmed" on successful payment
  - Store payment transaction details
  - _Requirements: 11.2_
-

- [x] 10.2 Write property test for payment success triggers confirmation






  - **Property 17: Payment success triggers confirmation**
  - **Validates: Requirements 11.2**
-

- [x] 10.3 Implement refund request creation






  - Create refund with initial status "pending"
  - Store all required refund details
  - _Requirements: 12.1_
-

- [x] 10.4 Write property test for refund initial state






  - **Property 18: Refund initial state**
  - **Validates: Requirements 12.1**
-

- [x] 11. Reviews and ratings



- [x] 11.1 Implement duplicate review prevention







  - Check if user already reviewed provider before allowing new review
  - Return error if duplicate review attempted
  - _Requirements: 13.2_

- [x] 11.2 Write property test for duplicate review prevention







  - **Property 19: Duplicate review prevention**
  - **Validates: Requirements 13.2**
-

- [x] 11.3 Implement rating recalculation






  - Calculate average rating when new review is submitted
  - Update provider's rating field
  - Round to one decimal place
  - _Requirements: 13.3_
-

- [x] 11.4 Write property test for rating recalculation accuracy






  - **Property 20: Rating recalculation accuracy**
  - **Validates: Requirements 13.3**

- [x] 12. Notifications enhancements
- [x] 12.1 Implement notification ordering
  - Sort notifications by created_at in descending order
  - Return newest notifications first
  - _Requirements: 14.2_
-

- [x] 12.2 Write property test for notification chronological ordering




  - **Property 21: Notification chronological ordering**
  - **Validates: Requirements 14.2**

- [x] 13. SMS and OTP






- [x] 13.1 Implement OTP generation



  - Generate random 6-digit numeric code
  - Send via Fast2SMS service
  - _Requirements: 15.1_


- [x] 13.2 Write property test for OTP format validation







  - **Property 22: OTP format validation**
  - **Validates: Requirements 15.1**

-

- [x] 14. Medical records


- [x] 14.1 Implement medical record initial state








  - Set is_shared to false on creation
  - Initialize empty shared_with list
  - _Requirements: 16.2_

-

- [x] 14.2 Write property test for medical record initial sharing state



  - **Property 23: Medical record initial sharing state**
  - **Validates: Requirements 16.2**



- [x] 15. Chat and messaging



- [x] 15.1 Implement message-appointment association validation







  - Ensure each message has exactly one appointment_id
  - Validate appointment exists when creating message
  - _Requirements: 17.4_

-

- [x] 15.2 Write property test for message-appointment association




  - **Property 24: Message-appointment association**
  - **Validates: Requirements 17.4**

- [x] 16. Video consultation








-

- [x] 16.1 Implement consultation type validation






  - Validate consultation_type is either "in-person" or "video"
  - Reject invalid consultation types
  - _Requirements: 18.5_

-

- [x] 16.2 Write property test for consultation type validation




  - **Property 25: Consultation type validation**
  - **Validates: Requirements 18.5**
-

- [x] 17. Revenue analytics







- [x] 17.1 Implement revenue calculation












  - Sum service prices for completed appointments
  - Filter by date range if provided
  - _Requirements: 19.4_
 



- [x] 17.2 Write property test for revenue calculation accuracy







  - **Property 26: Revenue calculation accuracy**

  - **Validates: Requirements 19.4**


- [x] 18. Payout accounts

- [x] 18.1 Implement primary account uniqueness
  - When setting account as primary, set all others to false
  - Ensure only one primary account per provider
  - _Requirements: 20.4_

- [x] 18.2 Write property test for primary payout account uniqueness
  - **Property 27: Primary payout account uniqueness**
  - **Validates: Requirements 20.4**

- [x] 19. Authentication and authorization tests
- [x] 19.1 Implement password encryption validation
  - Verify passwords are encrypted using bcrypt
  - Ensure passwords can be verified correctly
  - _Requirements: 1.1_

- [x] 19.2 Write property test for password encryption




  - **Property 1: Password encryption for all users**
  - **Validates: Requirements 1.1**

- [x] 19.3 Implement JWT token expiration
  - Verify tokens expire after 72 hours
  - Test token validation logic
  - _Requirements: 1.2_

- [x] 19.4 Write property test for JWT token expiration





  - **Property 2: JWT token expiration**
  - **Validates: Requirements 1.2**
-

- [x] 20. Coming Soon Services Management


- [x] 20.1 Create ComingSoonService model and endpoints



  - Define ComingSoonService schema with name, description, icon, expected_launch_date, category
  - Create POST /coming-soon-services endpoint (admin only)
  - Create GET /coming-soon-services endpoint (public)
  - Create PATCH /coming-soon-services/{id} endpoint (admin only)
  - CREATE DELETE /coming-soon-services/{id} endpoint (admin only)
  - _Requirements: 35.1, 35.4_

- [x] 20.2 Implement service activation workflow



  - Create POST /coming-soon-services/{id}/activate endpoint
  - Move service from coming soon to active status
  - _Requirements: 35.2_

- [x] 20.3 Implement user interest tracking



  - Create ServiceInterest model with user_id, service_id, notified flag
  - Create POST /coming-soon-services/{id}/notify-me endpoint
  - Track user interest for each coming soon service
  - _Requirements: 21.3, 35.5_

- [x] 20.4 Implement launch notification system



  - Create notification trigger when service is activated
  - Send notifications to all interested users
  - Mark users as notified in ServiceInterest
  - _Requirements: 35.3_

- [x] 21. Coming Soon Services UI


- [x] 21.1 Create services page with navigation tabs
  - Create new ServicesPage component in frontend/src/pages
  - Add navigation tabs for all service categories (Doctors, Labs, Dentists, Ultrasound, Other Services)
  - Display both active and coming soon services in each category
  - Implement consistent grid layout for service cards
  - Add route for /services in App.js
  - _Requirements: 36.1, 36.5, 36.6_

- [x] 21.2 Implement coming soon service cards
  - Create ServiceCard component for displaying services
  - Add "Coming Soon" badge for inactive services
  - Display service icon, name, and brief description
  - Make cards clickable to open modal for coming soon services
  - Style active vs coming soon services differently
  - _Requirements: 36.1, 36.5, 36.6_

- [x] 21.3 Implement coming soon modal
  - Create ComingSoonModal component
  - Display full service description and expected launch date
  - Add "Notify Me" button with API integration to /coming-soon-services/{id}/notify-me
  - Show success message when user subscribes
  - Handle already subscribed state
  - _Requirements: 36.3, 36.4_

- [x] 21.4 Add hover tooltips for coming soon services
  - Implement tooltip component using shadcn/ui Tooltip
  - Show brief service information on hover
  - Display expected launch date in tooltip
  - _Requirements: 36.7_

- [x] 21.5 Update LandingPage to link to services page
  - Update "Coming Soon" section to link to new services page
  - Update service category buttons to navigate to services page with category filter
  - Ensure consistent navigation across the app
  - _Requirements: 36.1_

- [x] 22. Checkpoint - All features complete



  - Ensure all tests pass, ask the user if questions arise.


