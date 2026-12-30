# Smart Inventory AI Service

An independent Python microservice built with **FastAPI** to provide future Artificial Intelligence and Machine Learning capabilities for the **Smart Inventory & Procurement Management System**.

Java Spring Boot remains the primary backend and single owner of PostgreSQL, authentication, authorization, inventory updates, and procurement approvals. This service will only receive the required inventory data through secured backend-to-backend communication and return insights or recommendations.

## Current Status

Foundation setup only:
- FastAPI application initialized with Swagger UI enabled
- Health-check endpoint available at `GET /api/ai/health`
- Modular package layout prepared for future AI/ML features
- No PostgreSQL database of its own (PostgreSQL remains owned exclusively by Java Spring Boot)

## Folder Structure

```text
ai-service/
├── app/
│   ├── __init__.py
│   ├── main.py          # FastAPI app initialization and health endpoint
│   ├── routes/          # Future API route modules
│   │   └── __init__.py
│   ├── services/        # Future AI/ML and analytics services
│   │   └── __init__.py
│   ├── models/          # Future ML model definitions and artifacts
│   │   └── __init__.py
│   └── schemas/         # Future Pydantic request/response schemas
│       └── __init__.py
├── requirements.txt
├── .env.example
└── README.md
```

## Planned Features (Not Yet Implemented)

1. **AI Inventory Assistant**
   - Answer natural-language questions about inventory
   - Provide stock insights and explain low-stock conditions
   - Suggest products that may need restocking
2. **Demand Forecasting**
   - Analyze historical inventory consumption
   - Predict future product demand using Pandas, NumPy, and Scikit-learn
3. **Smart Restocking Recommendations**
   - Identify products that require restocking
   - Suggest purchase quantities using real inventory data

> **Guardrail:** AI-generated recommendations must never automatically approve purchases or modify inventory. All approvals and stock updates stay in Java Spring Boot.

## Environment Configuration

Copy `.env.example` to `.env` if you want local overrides (never commit `.env` or real secrets):

| Variable | Description | Default / Example |
| --- | --- | --- |
| `APP_ENV` | Runtime environment name | `development` |
| `AI_SERVICE_HOST` | Host address for Uvicorn | `127.0.0.1` |
| `AI_SERVICE_PORT` | Port for the FastAPI service | `8000` |
| `SPRING_BOOT_BASE_URL` | Base URL of the Java Spring Boot backend | `http://localhost:8080` |
| `INTERNAL_API_KEY` | Placeholder for future service-to-service auth | *(empty)* |
| `LLM_API_KEY` | Placeholder for future LLM integration | *(empty)* |
| `LLM_MODEL` | Placeholder for future LLM model name | *(empty)* |

## Setup & Run (Windows PowerShell)

From the project root:

```powershell
cd ai-service
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r requirements.txt
```

If PowerShell blocks script activation for the current terminal session:

```powershell
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope Process
.\.venv\Scripts\Activate.ps1
```

Optional — create a local `.env` file from the template:

```powershell
Copy-Item .env.example .env
```

Start the FastAPI service:

```powershell
uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
```

### Verify Health Endpoint

```powershell
Invoke-RestMethod -Uri http://127.0.0.1:8000/api/ai/health
```

Or with `curl.exe`:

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

### API Documentation (Swagger UI)

Once running, open:

- Swagger UI: `http://127.0.0.1:8000/docs`
- ReDoc: `http://127.0.0.1:8000/redoc`
- OpenAPI JSON: `http://127.0.0.1:8000/openapi.json`

### Deactivate Virtual Environment

```powershell
deactivate
```
