# StayTrack – REST API Design

This document details the RESTful endpoints for the StayTrack backend system. It strictly enforces resource-based URLs, standard HTTP methods, and conventional status codes based on the PRD.

---

## 🏗 Global API Conventions

### Base URL
All API endpoints will be prefixed with: `/api/v1`

### Standard Response Format
To maintain consistency, all successful responses (except 204 No Content) will be wrapped in a standard object:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... } // Or an array [...]
}
```

### Standard Error Format
All errors will follow this structure:
```json
{
  "timestamp": "2026-02-25T12:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Occupancy cannot exceed room capacity."
}
```

### HTTP Status Codes
- `200 OK`: Successful GET or PUT/PATCH.
- `201 Created`: Successful POST (resource created).
- `204 No Content`: Successful DELETE.
- `400 Bad Request`: Validation failure or business rule violation.
- `401 Unauthorized`: Missing or invalid JWT token.
- `403 Forbidden`: User does not have the required Role (e.g. Tenant calling Admin endpoint).
- `404 Not Found`: Resource does not exist.
- `409 Conflict`: Data integrity issue (e.g., duplicate unique name).

### 🛡️ Access Control Policy
- **Admin Only Routes:** Creating, Updating, or Deleting Hostels/Rooms. Generating global payment demands. Approving bookings. Resolving complaints. Approving claim transfers.
- **Tenant Limited Routes:** Fetching their specific `/tenant/{id}` endpoints. Submitting raw booking requests. Raising complaints. Raising a lost/found claim.
- **Shared Routes:** Viewing available rooms. Exploring public lists (like all found items).

---

## 🔐 Module 0: Auth & Identity Management (`/auth`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Register new user account | `{ email, password, role, name, phone }` | `201 Created` |
| `POST` | `/api/v1/auth/login` | Authenticate user | `{ email, password }` | `200 OK` (Token) |

---

## 🏢 Module 1: Hostel Management (`/hostels`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/hostels` | Create a new hostel | `{ name, address }` | `201 Created` |
| `GET` | `/api/v1/hostels` | Get all hostels | - | `200 OK` (Array of Hostels) |
| `GET` | `/api/v1/hostels/{id}` | Get hostel by ID | - | `200 OK` (Hostel object) |
| `PUT` | `/api/v1/hostels/{id}` | Update hostel details | `{ name, address }` | `200 OK` |
| `DELETE` | `/api/v1/hostels/{id}` | Delete a hostel | - | `204 No Content` / `400` (if rooms exist) |

---

## 🛏 Module 2: Room Management (`/rooms`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/rooms` | Add a room | `{ roomNumber, type, capacity, hostelId }` | `201 Created` |
| `GET` | `/api/v1/rooms/hostel/{hostelId}` | Get rooms by hostel | - | `200 OK` (Array of Rooms) |
| `GET` | `/api/v1/rooms/available` | Get available rooms | `?hostelId={id}` (optional) | `200 OK` (Array of Rooms) |
| `GET` | `/api/v1/rooms/{id}` | Get room by ID | - | `200 OK` |
| `PUT` | `/api/v1/rooms/{id}` | Update room details | `{ type, capacity }` | `200 OK` |
| `DELETE` | `/api/v1/rooms/{id}` | Delete a room | - | `204 No Content` / `400` (if tenants exist) |

---

## 👤 Module 3: Tenant Management (`/tenants`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/tenants` | Register a new tenant | `{ name, email, phone }` | `201 Created` |
| `GET` | `/api/v1/tenants/{id}` | Get tenant details | - | `200 OK` |
| `GET` | `/api/v1/tenants/room/{roomId}` | Get tenants by room | - | `200 OK` (Array of Tenants) |
| `PUT` | `/api/v1/tenants/{id}` | Update tenant profile | `{ name, phone, email }` | `200 OK` |
| `POST` | `/api/v1/tenants/{id}/assign`| Assign tenant to room | `{ roomId, checkInDate }` | `200 OK` (Occupancy +1) |
| `POST` | `/api/v1/tenants/{id}/vacate`| Vacate tenant | `{ checkOutDate }` | `200 OK` (Occupancy -1) |

---

## 📅 Module 4: Booking & Room Allocation (`/bookings`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/bookings` | Submit a booking request | `{ tenantId, requestedRoomId }` | `201 Created` (Status: PENDING) |
| `GET` | `/api/v1/bookings/tenant/{tenantId}`| Get tenant's bookings | - | `200 OK` |
| `GET` | `/api/v1/bookings/pending` | Get all pending bookings | - | `200 OK` (Array of Bookings) |
| `POST` | `/api/v1/bookings/{id}/approve` | Approve a booking | - | `200 OK` (Triggers Assignment) |
| `POST` | `/api/v1/bookings/{id}/reject` | Reject a booking | `{ reason }` (Optional) | `200 OK` |

---

## 💰 Module 5: Payments Management (`/payments`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/payments/generate` | Generate bulk rent records | `{ month, year }` | `201 Created` (Admin only) |
| `GET` | `/api/v1/payments/tenant/{tenantId}`| Get payment history | - | `200 OK` |
| `GET` | `/api/v1/payments/pending` | Track pending payments | - | `200 OK` |
| `POST` | `/api/v1/payments/{id}/pay` | Record a payment | `{ paidDate, paymentMethod }` | `200 OK` |
| `POST` | `/api/v1/payments/mark-overdue`| Mark past-due rent as OVERDUE | - | `200 OK` (Batch operation) |

---

## 🛠 Module 6: Complaint Management (`/complaints`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/complaints` | Raise a complaint | `{ tenantId, description }` | `201 Created` (Status: OPEN) |
| `GET` | `/api/v1/complaints/tenant/{tenantId}` | View tenant's complaints | - | `200 OK` |
| `GET` | `/api/v1/complaints/hostel/{hostelId}` | View complaints by hostel | - | `200 OK` |
| `PUT` | `/api/v1/complaints/{id}/status` | Update complaint status | `{ status: "IN_PROGRESS"/"RESOLVED", notes }` | `200 OK` |

---

## 🎒 Module 7: Lost & Found (`/lost-found`)

| Method | Endpoint | Description | Request Body | Response (Status) |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/lost-found/report` | Report lost/found item | `{ itemName, description, reportedByTenantId, status }` | `201 Created` |
| `GET` | `/api/v1/lost-found/found` | View all FOUND items | - | `200 OK` |
| `POST` | `/api/v1/lost-found/{id}/claim` | Raise claim request | `{ claimedByTenantId }` | `200 OK` |
| `POST` | `/api/v1/lost-found/{id}/approve`| Approve claim and close | - | `200 OK` (Status: CLAIMED) |

---

## 🔐 Design Notes
1. **Verb Usage in Endpoints:** Verbs are strictly avoided in resource paths (`/rooms`, not `/getRooms`). Verbs are only used as sub-resources for specific state transitions (e.g., `/approve`, `/pay`, `/claim`) as per REST best practices for complex actions.
2. **Assignments:** Tenant assignment to a room and room booking approvals are modeled as separate actions because they act as complex transaction triggers affecting multiple modules.
