# Smart Inventory & Procurement Management System

An enterprise inventory and procurement platform designed to centralize stock tracking, supplier management, purchase requests, manager approvals, goods receipts, stock movements, and low-stock reporting—extended with an independent Python AI/ML microservice for future intelligent insights, demand forecasting, and restocking recommendations.

## Problem Statement

Manual or fragmented inventory tracking makes it difficult for teams to maintain accurate stock levels, coordinate supplier procurement, enforce approval workflows, and anticipate upcoming shortages. This system provides a single, role-secured source of truth for inventory and procurement operations, while separating future AI/ML analytics into a dedicated microservice so core business operations remain reliable, auditable, and strictly under backend control.

## Overall Architecture

```mermaid
flowchart LR
    UI["Frontend\n(Next.js + TypeScript)"]
    API["Main Backend\n(Java Spring Boot)"]
    DB[("PostgreSQL\n(Single Source of Truth)")]
    AI["AI/ML Microservice\n(Python FastAPI)"]

    UI <-->|"REST API"| API
    API <-->|"Spring Data JPA / Flyway"| DB
    API <-->|"Secured Backend Requests\n(Required Inventory Data Only)"| AI
```

### Architecture Principles

- **Next.js** communicates with **Java Spring Boot** (not directly with PostgreSQL or the Python AI service).
- **Java Spring Boot** communicates with the **Python FastAPI** service using secured backend-to-backend requests, sharing only the inventory data required for analysis.
- **PostgreSQL** remains the single primary database; no second database is created for the Python service.
- **AI-generated recommendations must never automatically approve purchases or modify inventory.** All approvals, orders, and stock updates are enforced by Java Spring Boot.

## Component Responsibilities

### Frontend (Planned)
- Built with **Next.js** and **TypeScript**
- Provides role-based user interfaces for inventory staff, purchase staff, managers, and administrators
- Communicates solely with the Java Spring Boot backend

### Main Backend (Java Spring Boot)
- Primary system of record for business logic and workflows
- Handles authentication, authorization, and role-based access control (Spring Security)
- Manages products, suppliers, purchase requests, approvals, purchase orders, goods receipts, stock movements, and low-stock reporting
- Owns PostgreSQL schema migrations (Flyway) and persistence (Spring Data JPA)
- Coordinates secured calls to the Python AI/ML service

### AI/ML Backend (Python FastAPI — Foundation Setup)
- Runs as an independent microservice in `ai-service/`
- Prepares the modular foundation for future AI/ML features:
  - **AI Inventory Assistant:** Natural-language inventory queries, stock insights, low-stock explanations, and restocking suggestions (future LLM API integration)
  - **Demand Forecasting:** Historical consumption analysis and demand predictions using Pandas, NumPy, and Scikit-learn
  - **Smart Restocking Recommendations:** Restock alerts and suggested purchase quantities computed from real inventory data supplied by Spring Boot
- Does **not** own a database, perform authentication for end users, approve purchases, or mutate inventory

## Tech Stack

- **Frontend (Planned):** Next.js, TypeScript
- **Main Backend:** Java 17+, Spring Boot 3.4.3, Spring Security, Spring Data JPA, Bean Validation
- **AI/ML Backend:** Python, FastAPI, Uvicorn, Pandas, NumPy, Scikit-learn, Pydantic, python-dotenv, Requests (LLM API integration planned later)
- **Database:** PostgreSQL, Flyway
- **API Documentation:** OpenAPI (Springdoc Swagger UI for Java; built-in Swagger UI / ReDoc for FastAPI)
- **Testing:** JUnit 5, Spring Boot Test, MockMvc
- **Build Tool:** Maven (Java), pip + venv (Python)
- **Version Control:** Git & GitHub

## Project Structure

```text
├── src/
│   ├── main/
│   │   ├── java/com/inventory/
│   │   │   ├── SmartInventoryApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   │   ├── HealthController.java
│   │   │   │   ├── ProductController.java
│   │   │   │   └── SupplierController.java
│   │   │   ├── service/
│   │   │   │   ├── ProductService.java
│   │   │   │   └── SupplierService.java
│   │   │   ├── repository/
│   │   │   │   ├── ProductRepository.java
│   │   │   │   └── SupplierRepository.java
│   │   │   ├── entity/
│   │   │   │   ├── Product.java
│   │   │   │   └── Supplier.java
│   │   │   ├── dto/
│   │   │   │   ├── ProductRequest.java
│   │   │   │   ├── ProductResponse.java
│   │   │   │   ├── SupplierRequest.java
│   │   │   │   └── SupplierResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── DuplicateSkuException.java
│   │   │   │   ├── DuplicateSupplierEmailException.java
│   │   │   │   ├── GlobalExceptionHandler.java
│   │   │   │   ├── InvalidProductException.java
│   │   │   │   ├── InvalidSupplierException.java
│   │   │   │   ├── ProductNotFoundException.java
│   │   │   │   └── SupplierNotFoundException.java
│   │   │   └── security/
│   │   │       └── SecurityConfig.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   │           ├── V1__create_products_table.sql
│   │           └── V2__create_suppliers_table.sql
│   └── test/
│       └── java/com/inventory/
│           ├── controller/
│           │   ├── HealthControllerTest.java
│           │   ├── ProductControllerTest.java
│           │   └── SupplierControllerTest.java
│           └── service/
│               ├── ProductServiceTest.java
│               └── SupplierServiceTest.java
├── ai-service/
│   ├── app/
│   │   ├── __init__.py
│   │   ├── main.py
│   │   ├── routes/
│   │   │   └── __init__.py
│   │   ├── services/
│   │   │   └── __init__.py
│   │   ├── models/
│   │   │   └── __init__.py
│   │   └── schemas/
│   │       └── __init__.py
│   ├── requirements.txt
│   ├── .env.example
│   └── README.md
├── .gitignore
├── README.md
└── pom.xml
```

## Planned Roles

| Role | Responsibilities |
| --- | --- |
| Admin | Manage users, products, and suppliers |
| Inventory Staff | Monitor stock and create purchase requests |
| Manager | Approve or reject purchase requests |
| Purchase Staff | Manage purchase orders and goods receipts |

## Environment Configuration

No secrets or database passwords are hardcoded. Configure the following environment variables before starting the application against PostgreSQL:

| Variable | Description | Default |
| --- | --- | --- |
| `SERVER_PORT` | HTTP server port | `8080` |
| `DB_URL` | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/smart_inventory` |
| `DB_USERNAME` | PostgreSQL username | `postgres` |
| `DB_PASSWORD` | PostgreSQL password | *(empty — must be set)* |
| `FLYWAY_ENABLED` | Enable/disable Flyway migrations | `true` |

### Example (PowerShell)

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/smart_inventory"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your-local-password"
```

## Getting Started

### Build & Test

```bash
mvn clean test
```

### Run the Application

```bash
mvn spring-boot:run
```

### Verify Health Endpoint

```bash
curl http://localhost:8080/api/health
```

Expected response:

```json
{
  "status": "UP",
  "message": "Smart Inventory System is running"
}
```

### API Documentation (OpenAPI / Swagger UI)

Once running, open:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Product Management APIs

Flyway migration `V1__create_products_table.sql` automatically creates the `products` table with unique SKU, non-negative price/quantity/minimum-stock constraints, and audit timestamps (`created_at`, `updated_at`).

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| `POST` | `/api/products` | Create a new product | `201 Created` |
| `GET` | `/api/products` | Get all products | `200 OK` |
| `GET` | `/api/products/{id}` | Get a product by ID | `200 OK` |
| `PUT` | `/api/products/{id}` | Update an existing product | `200 OK` |
| `DELETE` | `/api/products/{id}` | Delete a product by ID | `204 No Content` |
| `GET` | `/api/products/low-stock` | Get products with `quantity < minimum_stock_level` | `200 OK` |

### Sample Request Payload (`POST` / `PUT`)

```json
{
  "name": "Thermal Printer",
  "description": "Desktop label printer",
  "sku": "PRT-100",
  "price": 149.99,
  "quantity": 10,
  "minimumStockLevel": 5
}
```

### Error Handling

Centralized via `GlobalExceptionHandler` (`@RestControllerAdvice`):

- `404 Not Found` — Product ID does not exist (`ProductNotFoundException`)
- `409 Conflict` — Duplicate SKU (`DuplicateSkuException` or database unique constraint violation)
- `400 Bad Request` — Invalid product data (`InvalidProductException`), Bean Validation field errors, malformed JSON, or invalid path parameter types
- `500 Internal Server Error` — Unexpected errors without leaking internal details

### Security Note

`SecurityConfig` keeps Spring Security enabled with `.anyRequest().authenticated()` and default CSRF protection. Until authentication is implemented, unauthenticated requests to `/api/products/**` return `403 Forbidden`. Automated tests use `@WithMockUser` and `.with(csrf())` in `MockMvc` without weakening the committed security configuration.

## Supplier Management APIs

Flyway migration `V2__create_suppliers_table.sql` automatically creates the `suppliers` table with a non-blank name check, optional email format validation, a partial unique case-insensitive index (`uk_suppliers_email_lower`) allowing multiple `NULL` emails while preventing duplicate non-blank email addresses, and audit timestamps (`created_at`, `updated_at`).

| Method | Endpoint | Description | Success Status |
| --- | --- | --- | --- |
| `POST` | `/api/suppliers` | Create a new supplier (`Location` header included) | `201 Created` |
| `GET` | `/api/suppliers` | Get all suppliers | `200 OK` |
| `GET` | `/api/suppliers/{id}` | Get a supplier by ID | `200 OK` |
| `PUT` | `/api/suppliers/{id}` | Update an existing supplier | `200 OK` |
| `DELETE` | `/api/suppliers/{id}` | Delete a supplier by ID | `204 No Content` |

### Sample Request Payload (`POST` / `PUT`)

```json
{
  "name": "Acme Industrial Supply",
  "contactPerson": "Jane Doe",
  "email": "sales@acme.com",
  "phone": "+1 555-0100",
  "address": "100 Supply Road, Austin, TX"
}
```

### Validation Rules

- `name`: Required, non-blank, max 150 characters (trimmed before persistence)
- `contactPerson`: Optional, max 150 characters (blank values stored as `null`)
- `email`: Optional, max 255 characters, valid email format with domain extension (trimmed, lowercased, blank values stored as `null`, unique across non-blank emails case-insensitively)
- `phone`: Optional, max 20 characters (blank values stored as `null`)
- `address`: Optional, max 2000 characters (blank values stored as `null`)

### Error Response Examples

Centralized via `GlobalExceptionHandler` (`@RestControllerAdvice`):

- `404 Not Found` (`SupplierNotFoundException`):
  ```json
  {
    "timestamp": "2026-12-31T08:00:00Z",
    "status": 404,
    "error": "Not Found",
    "message": "Supplier not found with id: 99",
    "path": "/api/suppliers/99",
    "validationErrors": null
  }
  ```
- `409 Conflict` (`DuplicateSupplierEmailException` or unique index violation):
  ```json
  {
    "timestamp": "2026-12-31T08:00:00Z",
    "status": 409,
    "error": "Conflict",
    "message": "Supplier with email already exists: sales@acme.com",
    "path": "/api/suppliers",
    "validationErrors": null
  }
  ```
- `400 Bad Request` (Bean Validation / `InvalidSupplierException`):
  ```json
  {
    "timestamp": "2026-12-31T08:00:00Z",
    "status": 400,
    "error": "Bad Request",
    "message": "Validation failed for one or more fields",
    "path": "/api/suppliers",
    "validationErrors": {
      "name": "Supplier name is required",
      "email": "Email format is invalid"
    }
  }
  ```

### Security Note (Suppliers)

As with Product Management, `/api/suppliers/**` remains protected by `SecurityConfig` (`.anyRequest().authenticated()` and default CSRF protection). Unauthenticated requests return `403 Forbidden`. Automated tests use `@WithMockUser` and `.with(csrf())` without weakening security.

## Running the Python AI/ML Service

See [ai-service/README.md](ai-service/README.md) for full details.

### Create Virtual Environment & Install Dependencies (PowerShell)

```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
```

### Start the FastAPI Service

```powershell
uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
```

### Verify AI Service Health Endpoint

```powershell
curl.exe http://127.0.0.1:8000/api/ai/health
```

Expected response:

```json
{
  "status": "UP",
  "message": "Smart Inventory AI Service is running"
}
```

### AI Service API Documentation (Swagger UI)

Once running, open:

- Swagger UI: `http://127.0.0.1:8000/docs`
- ReDoc: `http://127.0.0.1:8000/redoc`
- OpenAPI JSON: `http://127.0.0.1:8000/openapi.json`

## Running Both Backend Services Together

1. **Terminal 1 — Java Spring Boot (`http://localhost:8080`):**
   Set the PostgreSQL environment variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) and run:
   ```bash
   mvn spring-boot:run
   ```
2. **Terminal 2 — Python FastAPI (`http://127.0.0.1:8000`):**
   Activate the virtual environment inside `ai-service/` and run:
   ```powershell
   uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
   ```
