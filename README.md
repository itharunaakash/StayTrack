# StayTrack - Hostel & PG Management System

StayTrack is a centralized REST-driven management system designed to streamline hostel and PG operations, including tracking residents, rooms, payments, complaints, and lost items.

## 📚 Documentation
Detailed planning documents for the engineering team can be found in the root directory:
- [Product Requirements Document (PRD)](PRD.md): Vision, functional modules, and business rules.
- [System Architecture](Architecture.md): Folder structure, RBAC security design, and domain design.
- [Database Schema](DatabaseSchema.md): PostgreSQL ER diagrams, table schemas, and indexing.
- [REST API Design](API_Design.md): Endpoints, JSON payloads, and HTTP status codes.
- `USERFLOW/`: Contains high-resolution Mermaid diagrams mapping Admin and Tenant user journeys.

## 🏗 Repository Structure
- `Backend/`: The core Spring Boot 3.x Java application implementing our Layered Monolithic Architecture.
- `frontend/`: (Currently Empty) Will contain the client-facing Web application.

## 🚀 Quick Start (Backend)
1. Ensure Java 21+ and PostgreSQL are installed.
2. Navigate to the backend directory:
   ```bash
   cd Backend
   ```
3. Run the application via the Maven wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
