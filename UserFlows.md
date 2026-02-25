# StayTrack – User Flows

This document visualizes the primary user journeys within StayTrack, from login through to accessing core features, using Mermaid flowcharts.

---

## 🔑 1. Authentication & Routing Flow
Both Admins and Tenants share a login portal, but the system routes them to different dashboards based on their role.

```mermaid
graph TD
    A[Login Page] -->|Enter Credentials| B{Authentication Service}
    B -->|Success & Role=Admin| C[Admin Dashboard]
    B -->|Success & Role=Tenant| D[Tenant Dashboard]
    B -->|Failure| E[Show Error Message]
    E --> A
```

---

## 👨‍💼 2. Admin User Flow

The Admin has full access to manage properties, rooms, tenants, finances, and resolutions.

```mermaid
graph TD
    A[Admin Dashboard]
    
    %% Hostel & Room Management
    A --> B{Manage Property}
    B --> B1[View All Hostels/Rooms]
    B --> B2[Add New Hostel/Room]
    B --> B3[Edit/Delete Details]
    
    %% Tenant Management & Onboarding
    A --> C{Manage Tenants}
    C --> C1[Register New Tenant]
    C --> C2[View Tenant Profiles]
    C --> C3[Vacate Tenant]
    C1 --> C4(Assign to Room)
    
    %% Booking Approvals
    A --> D{Manage Bookings}
    D --> D1[View Pending Requests]
    D1 --> D2{Decision}
    D2 -->|Approve| D3[Update Occupancy & Assign]
    D2 -->|Reject| D4[Notify User]
    
    %% Financial Management
    A --> E{Manage Finances}
    E --> E1[Generate Monthly Rent]
    E --> E2[Record Incoming Payments]
    E --> E3[Mark Overdue Accounts]
    
    %% Issue Resolution
    A --> F{Manage Resolutions}
    F --> F1[View Open Complaints]
    F1 --> F2(Mark In Progress / Resolved)
    F --> F3[View Lost/Found Claims]
    F3 --> F4(Approve Claims)
```

---

## 👤 3. Tenant User Flow

The Tenant has restricted access, focused solely on their own interactions with the property and management.

```mermaid
graph TD
    A[Tenant Dashboard]
    
    %% Booking Flow
    A --> B{Room Booking}
    B --> B1[View Available Rooms]
    B1 --> B2[Submit Booking Request]
    B2 --> B3[View Booking Status]
    
    %% Rent & Payments
    A --> C{Rent & Payments}
    C --> C1[View Current Due Amount]
    C --> C2[View Payment History]
    
    %% Complaints
    A --> D{Complaints}
    D --> D1[Raise Maintenance Issue]
    D --> D2[Track Resolution Status]
    
    %% Lost and Found
    A --> E{Lost & Found}
    E --> E1[Report Lost Item]
    E --> E2[View Found Items]
    E2 --> E3(Raise Claim Request)
```

---

## 📝 4. Detailed Flow: Booking to Assignment
This flowchart details the specific sequence of actions required to successfully book a room and assign a tenant.

```mermaid
sequenceDiagram
    participant T as Tenant
    participant DB as Dashboard
    participant API as StayTrack API
    participant A as Admin

    T->>DB: Views Available Rooms
    DB->>API: GET /api/v1/rooms/available
    API-->>DB: Returns Rooms
    T->>DB: Selects Room & Books
    DB->>API: POST /api/v1/bookings
    API-->>DB: Status: PENDING

    Note over DB,API: Admin Action Required

    A->>DB: Views Pending Bookings
    DB->>API: GET /api/v1/bookings/pending
    API-->>DB: Returns Bookings
    A->>DB: Clicks "Approve"
    DB->>API: POST /api/v1/bookings/{id}/approve
    
    Note over API: Transaction Begins
    Note over API: 1. Validate Room capacity
    Note over API: 2. Mark Booking APPROVED
    Note over API: 3. Assign Tenant to Room
    Note over API: 4. Increment Room Occupancy
    Note over API: Transaction Commits

    API-->>DB: Approval Success
```
