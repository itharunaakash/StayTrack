# StayTrack – Database Schema

This document details the precise PostgreSQL database table structures, relationships, and constraints for the StayTrack system.

---

## 🏗 High-Level Entity Relationship

```mermaid
erDiagram
    USER ||--|{ TENANT : "is profile for"
    HOSTEL ||--o{ ROOM : contains
    HOSTEL ||--o{ COMPLAINT : "has (via tenants)"
    ROOM ||--o{ TENANT : houses
    TENANT ||--o{ BOOKING : requests
    TENANT ||--o{ PAYMENT : makes
    TENANT ||--o{ COMPLAINT : raises
    TENANT ||--o{ LOST_ITEM : reports/claims
    ROOM }o--o{ BOOKING : "requested for"

    HOSTEL {
        UUID id PK
        VARCHAR name UK
        VARCHAR address
    }
    ROOM {
        UUID id PK
        VARCHAR room_number
        VARCHAR type
        INT capacity
        INT current_occupancy
        VARCHAR status
        UUID hostel_id FK
    }
    USER {
        UUID id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR role
    }
    TENANT {
        UUID id PK
        UUID user_id FK
        VARCHAR name
        VARCHAR phone UK
        DATE check_in_date
        DATE check_out_date
        VARCHAR status
        UUID room_id FK
    }
    BOOKING {
        UUID id PK
        VARCHAR status
        TIMESTAMP request_date
        UUID tenant_id FK
        UUID requested_room_id FK
    }
    PAYMENT {
        UUID id PK
        DECIMAL amount
        DATE due_date
        DATE paid_date
        VARCHAR status
        UUID tenant_id FK
    }
    COMPLAINT {
        UUID id PK
        TEXT description
        VARCHAR status
        TIMESTAMP created_at
        TIMESTAMP resolved_at
        UUID tenant_id FK
    }
    LOST_ITEM {
        UUID id PK
        VARCHAR item_name
        TEXT description
        VARCHAR status
        TIMESTAMP created_at
        UUID reported_by_tenant_id FK
        UUID claimed_by_tenant_id FK
    }
```

---

## 🗄 Table Definitions

*Note: All tables will include audit columns: `created_at` (TIMESTAMP) and `updated_at` (TIMESTAMP).*

### 0. `users`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `email` | VARCHAR(100) | NOT NULL, UNIQUE | Login email |
| `password_hash` | VARCHAR(255) | NOT NULL | BCrypt hash |
| `role` | VARCHAR(20) | NOT NULL | `ADMIN`, `TENANT` |

### 1. `hostels`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `name` | VARCHAR(100) | NOT NULL, UNIQUE | Name of the property |
| `address` | TEXT | NOT NULL | Physical address |

### 2. `rooms`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `room_number` | VARCHAR(20) | NOT NULL | E.g., "101A" |
| `type` | VARCHAR(20) | NOT NULL | `SINGLE`, `DOUBLE`, `TRIPLE` |
| `capacity` | INT | NOT NULL, > 0 | Max allowed tenants |
| `current_occupancy` | INT | NOT NULL, Default 0 | Current number of tenants |
| `status` | VARCHAR(20) | NOT NULL | `AVAILABLE`, `OCCUPIED`, `MAINTENANCE` |
| `hostel_id` | UUID | FOREIGN KEY, NOT NULL | References `hostels(id)` |

*Constraint:* `UNIQUE(room_number, hostel_id)` to prevent duplicate rooms within the same property.
*Check Constraint:* `current_occupancy <= capacity`.

### 3. `tenants`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `user_id` | UUID | FOREIGN KEY, NOT NULL, UNIQUE | References `users(id)` |
| `name` | VARCHAR(100) | NOT NULL | Full name |
| `phone` | VARCHAR(20) | NOT NULL, UNIQUE | Contact phone number |
| `check_in_date` | DATE | NULL | Set upon room assignment |
| `check_out_date` | DATE | NULL | Set upon vacating |
| `status` | VARCHAR(20) | NOT NULL | `ACTIVE`, `VACATED` |
| `room_id` | UUID | FOREIGN KEY, NULL | References `rooms(id)`. Null if PENDING. |

### 4. `bookings`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `tenant_id` | UUID | FOREIGN KEY, NOT NULL | References `tenants(id)` |
| `requested_room_id`| UUID | FOREIGN KEY, NOT NULL | References `rooms(id)` |
| `status` | VARCHAR(20) | NOT NULL | `PENDING`, `APPROVED`, `REJECTED` |
| `request_date` | TIMESTAMP | NOT NULL, Default NOW()| When the request was made |

### 5. `payments`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `tenant_id` | UUID | FOREIGN KEY, NOT NULL | References `tenants(id)` |
| `amount` | DECIMAL(10,2) | NOT NULL, > 0 | Rent amount due |
| `due_date` | DATE | NOT NULL | Payment deadline |
| `paid_date` | DATE | NULL | When payment was recorded |
| `status` | VARCHAR(20) | NOT NULL | `PAID`, `PENDING`, `OVERDUE` |

### 6. `complaints`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `tenant_id` | UUID | FOREIGN KEY, NOT NULL | References `tenants(id)` |
| `description` | TEXT | NOT NULL | Issue details |
| `status` | VARCHAR(20) | NOT NULL | `OPEN`, `IN_PROGRESS`, `RESOLVED` |
| `resolved_at` | TIMESTAMP | NULL | Populated when resolved |

### 7. `lost_items`
| Column Name | Data Type | Constraints | Description |
| :--- | :--- | :--- | :--- |
| `id` | UUID | PRIMARY KEY | Unique identifier |
| `item_name` | VARCHAR(100) | NOT NULL | Short name format |
| `description` | TEXT | NOT NULL | Detailed description |
| `reported_by_tenant_id`| UUID | FOREIGN KEY | References `tenants(id)` |
| `claimed_by_tenant_id`| UUID | FOREIGN KEY, NULL | References `tenants(id)` |
| `status` | VARCHAR(20) | NOT NULL | `LOST`, `FOUND`, `CLAIMED` |

---

## 🚫 Referential Integrity & Deletion Rules
- **Hostel Deletion:** Prevented (RESTRICT) if rooms exist.
- **Room Deletion:** Prevented (RESTRICT) if active tenants exist.
- **Tenant Deletion:** Soft delete recommended (change `status` to `VACATED`), or prevent deletion entirely if financial records (`payments`) exist.

## 🚀 Recommended Indexes
For query performance on large data volumes:
1. `CREATE INDEX idx_room_hostel ON rooms(hostel_id);`
2. `CREATE INDEX idx_tenant_room ON tenants(room_id);`
3. `CREATE INDEX idx_booking_status ON bookings(status);`
4. `CREATE INDEX idx_payment_tenant ON payments(tenant_id);`
5. `CREATE INDEX idx_payment_status ON payments(status);`
