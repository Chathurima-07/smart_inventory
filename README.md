# Smart Inventory & Procurement Management System

An enterprise Java backend application built with Spring Boot to centralize inventory tracking, supplier management, purchase requests, manager approvals, goods receipts, stock movements, and low-stock reporting.

## Tech Stack

- **Backend:** Java 17+, Spring Boot 3.4.3, Spring Security, Spring Data JPA, Bean Validation
- **Database:** PostgreSQL, Flyway
- **API Documentation:** OpenAPI (Springdoc Swagger UI)
- **Testing:** JUnit 5, Spring Boot Test, MockMvc
- **Build Tool:** Maven
- **Version Control:** Git & GitHub

## Project Structure

```text
├── src/
│   ├── main/
│   │   ├── java/com/inventory/
│   │   │   ├── SmartInventoryApplication.java
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   │   └── HealthController.java
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   ├── entity/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   └── security/
│   │   │       └── SecurityConfig.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   └── test/
│       └── java/com/inventory/
│           └── controller/
│               └── HealthControllerTest.java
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
