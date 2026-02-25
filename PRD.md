# StayTrack – Hostel & PG Management System

## Product Requirements Document (PRD)

---


### Tech Stack
- **Backend Framework:** Spring Boot 3.x
- **Database:** PostgreSQL
- **Architecture:** Layered monolith (Controller → Service → Repository)
- **POC:** CRUD REST service
- **REST API Development**
  - Controllers
  - Request mapping

---

## 1️⃣ Product Overview

**Product Name:** StayTrack  
**Product Type:** Web-based hostel & PG management platform  

**Vision:**  
StayTrack centralizes hostel and PG operations into a structured digital system that eliminates manual record-keeping, improves transparency, and enables structured tracking of residents, rooms, payments, complaints, and lost items.

**Core Problem:**  
Currently, most hostels and PGs manage operations inefficiently:
- Rooms are managed manually.
- Payments are tracked via spreadsheets.
- Complaints are handled informally.
- Lost items are reported via WhatsApp groups.

This leads to data inconsistency, revenue leakage, poor visibility, and operational inefficiency. StayTrack solves this with a centralized REST-driven backend system.

---

## 2️⃣ Target Users

**Primary Users:**
- Hostel Administrators
- Property Managers

**Secondary Users:**
- Residents / Tenants

---

## 3️⃣ System Scope

### In Scope (Phase 1)
- Authentication & RBAC (JWT-based)
- User management (Admin, Tenant)
- Hostel management
- Room management
- Tenant management
- Booking & allocation
- Payments tracking
- Complaint management
- Lost & Found system

### Out of Scope (Phase 1)
- Payment gateway integration
- SMS/Email notifications
- Biometric attendance
- Visitor management
- Mobile apps
- Analytics dashboards

---

## 4️⃣ Functional Modules

### 🏢 Module 1: Hostel Management
**Description:** Manage multiple hostels/properties under one system.
- **Features:** Create, Update, View all, View by ID, Delete (if no dependent rooms).
- **Data Fields:** `id`, `name`, `address`, `createdAt`, `updatedAt`
- **Business Rules:** 
  - Hostel name must be unique.
  - Cannot delete a hostel if rooms exist.

### 🛏 Module 2: Room Management
**Description:** Manage rooms within a hostel.
- **Features:** Add to hostel, Update, Delete, View by hostel, View available.
- **Data Fields:** `id`, `roomNumber`, `type` (SINGLE, DOUBLE, TRIPLE), `capacity`, `currentOccupancy`, `status` (AVAILABLE, OCCUPIED, MAINTENANCE), `hostelId`
- **Business Rules:** 
  - Occupancy cannot exceed capacity.
  - Room becomes `AVAILABLE` automatically when a vacancy exists.
  - Cannot delete a room if tenants are assigned.

### 👤 Module 3: Tenant Management
**Description:** Manage resident lifecycle.
- **Features:** Register, Update profile, Assign to room, Vacate, View by room, View details.
- **Data Fields:** `id`, `name`, `email`, `phone`, `checkInDate`, `checkOutDate`, `roomId`, `status` (ACTIVE, VACATED)
- **Business Rules:** 
  - One active room per tenant.
  - Auto-update room occupancy on assignment/vacation.

### 📅 Module 4: Booking & Room Allocation
**Description:** Handle booking requests before approval.
- **Features:** Submit request, Approve, Reject, Room change request, View status.
- **Data Fields:** `id`, `tenantId`, `requestedRoomId`, `status` (PENDING, APPROVED, REJECTED), `requestDate`
- **Business Rules:** 
  - Approval checks room availability.
  - Status transitions must be valid.
  - Approval triggers tenant-room mapping.

### 💰 Module 5: Payments Management
**Description:** Track rent payments.
- **Features:** Generate monthly record, Record payment, View history, Track pending, Mark overdue.
- **Data Fields:** `id`, `tenantId`, `amount`, `dueDate`, `paidDate`, `status` (PAID, PENDING, OVERDUE)
- **Business Rules:** 
  - One rent record per tenant per month.
  - Cannot mark paid twice.
  - Overdue auto-calculated after due date.

### 🛠 Module 6: Complaint Management
**Description:** Handle maintenance and issue tracking.
- **Features:** Raise complaint, Update status, Add resolution notes, View by tenant, View by hostel.
- **Data Fields:** `id`, `tenantId`, `description`, `status` (OPEN, IN_PROGRESS, RESOLVED), `createdAt`, `resolvedAt`
- **Business Rules:** 
  - Only admin can mark as resolved.
  - Complaint must belong to a valid tenant.

### 🎒 Module 7: Lost & Found
**Description:** Internal item tracking system.
- **Features:** Report lost, Report found, View found, Raise claim, Approve claim, Close case.
- **Data Fields:** `id`, `itemName`, `description`, `reportedByTenantId`, `claimedByTenantId`, `status` (LOST, FOUND, CLAIMED), `createdAt`
- **Business Rules:** 
  - Cannot claim an already claimed item.
  - Only admin approves claims.
  - Status must follow valid transitions.

---

## 5️⃣ User Roles & Security Rules (Phase 1)

**Admin:**
- Full system rights. Programmatically checked via `hasRole('ADMIN')`.
- Can manage properties, users, and financial data.
- Approves workflows (Bookings, Complaints, Claims).

**Tenant:**
- Restricted access. Verified programmatically via `hasRole('TENANT')`.
- **Data Isolation:** When a tenant queries their own data (e.g., getting their booking or payment history), the backend will extract their `user_id` securely from the JWT token and ensure they cannot access records belonging to other tenants.
- Can only request bookings, view their own history, raise complaints, and report lost/found items.

*(Note: Every incoming API request must contain a valid JWT in the `Authorization: Bearer <token>` header, verified automatically by Spring Security filters before any business logic executes.)*

---

## 6️⃣ Non-Functional Requirements

- **Architecture:** REST-based, Layered Monolith (Controller → Service → Repository).
- **Database:** PostgreSQL with Hibernate ORM.
- **Design Patterns:** DTO separation across layers.
- **Error Handling:** Global exception handling, Centralized error format, Proper HTTP status codes.
- **Validation:** Input validation on all endpoints.
- **Performance:** Should handle 1k–5k tenants without degradation.
- **Consistency:** ACID transactional integrity heavily required.

---

## 7️⃣ API Design Principles
- Resource-based URLs.
- No verbs in endpoints (e.g., `/api/hostels` instead of `/api/getHostels`).
- Proper HTTP response status codes.
- JSON request and response payloads.
- Centralized and predictable error format.

---

## 8️⃣ Future Enhancements (Phase 2)
- Payment gateway integration.
- Email/SMS notifications.
- Dashboard & analytics.
- Multi-property analytics.
- Audit logs.
- Search & filtering capabilities.
- Pagination for large list retrievals.
- Reporting exports (CSV/PDF).

---

## 9️⃣ Technical Architecture
- **Backend Engine:** Spring Boot 3.x
- **Data Access:** Spring Data JPA
- **Database:** PostgreSQL
- **API Interface:** REST API
- **ORM:** Hibernate
- **Structure:** Modular domain separation, Transaction-managed services.

---

## 🔟 Risks & Considerations
- Concurrency issues in room allocation.
- Payment duplication prevention.
- Data integrity constraints.
- Deletion cascading rules (preventing accidental record loss).
- Race conditions in booking approval.

---

## 1️⃣1️⃣ Success Criteria
- Admins can manage the entire hostel lifecycle fully via the API.
- No inconsistent room allocations (e.g., occupancy never exceeds capacity).
- Accurate and immutable rent tracking.
- Transparent and trackable complaint lifecycle.
- Lost item claims correctly and securely managed.

---

### 📌 Summary
StayTrack is a structured, transaction-heavy relational management system designed for centralized hostel operations. Phase 1 focuses heavily on robust CRUD operations with strictly enforced business rules.
