# StayTrack – System Architecture & Module Design

This document outlines the architectural approach, folder structure, and detailed module design for the StayTrack backend system.

---

## 🏗 High-Level Architecture
StayTrack follows a standard **Layered Monolith Architecture**, built entirely using Spring Boot. The system is heavily REST-driven, prioritizing modularity grouped by feature (domain-driven packaging).

### The Layers
1. **Controller Layer:** Handles incoming REST API requests, validates inputs (`@Valid`), and routes payloads (DTOs) to the appropriate Service.
2. **Service Layer:** Contains the core business logic, strict validation of business rules, and manages `@Transactional` boundaries. Focuses heavily on CRUD logic.
3. **Repository Layer:** Interfaces with the PostgreSQL database using Spring Data JPA. Contains custom JPQL queries if necessary.
4. **Entity Layer:** Contains JPA Entities representing database tables with mappings (`@OneToMany`, `@ManyToOne`).
5. **DTO Layer:** Data Transfer Objects used to separate database models from API payloads, avoiding infinite recursion and accidental data exposure.

---

## 📂 Proposed Folder Structure (Domain-Driven)
Instead of a technical grouping (e.g., all controllers in one folder), we group by domain to keep related logic together.

```text
src/main/java/com/staytrack/
│
├── StaytrackApplication.java          # Main Application Class
│
├── config/                            # Global Configurations (CORS, Security context later)
│
├── exception/                         # Global Exception Handling
│   ├── GlobalExceptionHandler.java    # @ControllerAdvice
│   ├── ResourceNotFoundException.java # Custom runtime exceptions
│   ├── BusinessRuleException.java     # E.g., Occupancy exceeds capacity
│   └── ErrorResponse.java             # Standardized error payload
│
├── security/                          # Security Configurations
│   ├── SecurityConfig.java            # Spring Security setup
│   ├── JwtFilter.java                 # JWT verification filter
│   └── JwtUtil.java                   # Token generation utility
│
├── common/                            # Reusable base classes and enums
│   ├── dto/                           # Base API Response wrappers
│   └── enums/                         # Status Enums (e.g., RoomStatus, ComplaintStatus)
│
├── modules/                           # Feature Modules
│   │
│   ├── auth/                          # Authentication Module
│   │   ├── AuthController.java
│   │   ├── AuthService.java
│   │   └── dto/
│   │
│   ├── user/                          # User & Role Management
│   │   ├── UserController.java
│   │   ├── UserService.java
│   │   ├── UserRepository.java
│   │   ├── User.java                  # Entity (implements UserDetails)
│   │   ├── Role.java                  # Enum (ADMIN, TENANT)
│   │   └── dto/
│   │
│   ├── hostel/                        # Module 1: Hostel Management
│   │   ├── HostelController.java
│   │   ├── HostelService.java
│   │   ├── HostelRepository.java
│   │   ├── Hostel.java                # Entity
│   │   └── dto/                       # Request/Response DTOs
│   │
│   ├── room/                          # Module 2: Room Management
│   │   ├── RoomController.java
│   │   ├── RoomService.java
│   │   ├── RoomRepository.java
│   │   ├── Room.java                  # Entity
│   │   └── dto/                       # Request/Response DTOs
│   │
│   ├── tenant/                        # Module 3: Tenant Management
│   │   ├── TenantController.java
│   │   ├── TenantService.java
│   │   ├── TenantRepository.java
│   │   ├── Tenant.java                # Entity
│   │   └── dto/
│   │
│   ├── booking/                       # Module 4: Booking & Allocation
│   │   ├── BookingController.java
│   │   ├── BookingService.java
│   │   ├── BookingRepository.java
│   │   ├── Booking.java               # Entity
│   │   └── dto/
│   │
│   ├── payment/                       # Module 5: Payments Management
│   │   ├── PaymentController.java
│   │   ├── PaymentService.java
│   │   ├── PaymentRepository.java
│   │   ├── Payment.java               # Entity
│   │   └── dto/
│   │
│   ├── complaint/                     # Module 6: Complaint Management
│   │   ├── ComplaintController.java
│   │   ├── ComplaintService.java
│   │   ├── ComplaintRepository.java
│   │   ├── Complaint.java             # Entity
│   │   └── dto/
│   │
│   └── lostfound/                     # Module 7: Lost & Found
│       ├── LostItemController.java
│       ├── LostItemService.java
│       ├── LostItemRepository.java
│       ├── LostItem.java              # Entity
│       └── dto/
```

---

## ⚙️ Detailed Module Design

### 🔑 Auth & User Management (`/modules/auth`, `/modules/user`)
**Purpose:** Handles security, identity, and JWT token issuance.
- **Responsibilities:** Registering accounts, issuing login tokens, managing roles (Admin/Tenant).
- **Business Logic Hook:** Only authenticated users can access the API. Admins have global access, while Tenants can only access their specific identifiers.

### 🏢 Module 1: Hostel Management (`/modules/hostel`)
**Purpose:** Acts as the root entity for physical properties.
- **Responsibilities:** Creating and managing Hostel entities.
- **Key Constraints:** `HostelService` must check if `RoomRepository` contains any rooms mapped to the `hostelId` before allowing deletion to prevent orphan records.

### 🛏 Module 2: Room Management (`/modules/room`)
**Purpose:** Represents the fundamental unit of residence.
- **Responsibilities:** Managing rooms tied to specific Hostels. Tracking capacity vs. current occupancy.
- **Key Relationships:** `ManyToOne` to Hostel. `OneToMany` to Tenants.
- **Business Logic Hook:** When a Tenant is assigned or vacated, `RoomService` must be invoked to update the `currentOccupancy` tally. If `currentOccupancy` == `capacity`, the `status` automatically shifts from `AVAILABLE` to `OCCUPIED`.

### 👤 Module 3: Tenant Management (`/modules/tenant`)
**Purpose:** Represents the users residing in the property.
- **Responsibilities:** Storing tenant details and linking them to specific Rooms.
- **Key Relationships:** `ManyToOne` to Room. 
- **Business Logic Hook:** Assigning a room updates the tenant's `roomId` and calls `RoomService` to handle occupancy logic. Vacating a tenant changes their status to `VACATED` and decreases room occupancy.

### 📅 Module 4: Booking & Room Allocation (`/modules/booking`)
**Purpose:** Handles the bridging request before a Tenant is officially assigned a room.
- **Responsibilities:** Accepting booking requests, validating room availability, and handling approvals.
- **Key Relationships:** Relates to Tenant and Room.
- **Business Logic Hook:** The crucial logic lies in the `Approve` action. When a booking becomes `APPROVED`, `BookingService` wraps the transaction in `@Transactional`, marks the booking valid, and subsequently calls `TenantService` to officially assign the room (triggering the room occupancy update). If the room capacity has been reached between the request and the approval, this transaction must roll back with an error.

### 💰 Module 5: Payments Management (`/modules/payment`)
**Purpose:** Handles rent cycles.
- **Responsibilities:** Generating monthly rent expectations and tracking payments.
- **Key Relationships:** `ManyToOne` to Tenant.
- **Business Logic Hook:** Needs a mechanism (potentially a cron job via `@Scheduled` or manual admin action) to bulk-generate pending rent records on the 1st of the month for all `ACTIVE` tenants.

### 🛠 Module 6: Complaint Management (`/modules/complaint`)
**Purpose:** Service request tracking.
- **Responsibilities:** Allowing tenants to log issues and admins to resolve them.
- **Key Relationships:** `ManyToOne` to Tenant. Can traverse up to Hostel via Tenant -> Room -> Hostel for "View by Hostel" logic.
- **Business Logic Hook:** Simple state machine: `OPEN` -> `IN_PROGRESS` -> `RESOLVED`. Recording resolution timestamps.

### 🎒 Module 7: Lost & Found (`/modules/lostfound`)
**Purpose:** Tracking physical items on the property.
- **Responsibilities:** Logging items as lost or found and settling claims.
- **Key Relationships:** Optional links to Tenant (reportedBy, claimedBy).
- **Business Logic Hook:** Ensure items cannot be claimed twice. 

---

## 🛡 Cross-Cutting Concerns

1. **Transaction Management (`@Transactional`):**
   - Strictly applied at the Service layer. Operations affecting multiple entities (e.g., Booking Approval affecting Booking, Tenant, and Room) must succeed entirely or roll back cleanly.

2. **Global Exception Handling (`@ControllerAdvice`):**
   - We will standardise API responses when errors occur so the frontend always receives the same shape:
   ```json
   {
       "timestamp": "2026-02-25T12:00:00",
       "status": 400,
       "error": "Bad Request",
       "message": "Room occupancy cannot exceed capacity."
   }
   ```

3. **Data Transfer Objects (DTOs):**
   - MapStruct or manual mappers will convert between `RequestDTO` -> `Entity` and `Entity` -> `ResponseDTO`. Entities will never be returned directly in API responses.

4. **Role-Based Access Control (RBAC) & Security:**
   - **Endpoint Protection:** `SecurityConfig` and `JwtFilter` intercept every HTTP request. If a request lacks a valid JWT token, it is immediately rejected with `401 Unauthorized`.
   - **Role Enforcement:** Controller methods representing Admin actions (like deleting a room) will be annotated with `@PreAuthorize("hasRole('ADMIN')")`. If a Tenant makes the request, it is blocked with `403 Forbidden`.
   - **Data Privacy:** For endpoints where Tenants retrieve their own data, the Service Layer will decode the secure JWT, extract the exact User ID, and force the database query to filter against that exact ID, guaranteeing complete data isolation between tenants.
