"""Entry point for the Smart Inventory AI Service (FastAPI microservice)."""

from dotenv import load_dotenv
from fastapi import FastAPI

# Load environment variables from a local .env file when present.
load_dotenv()

app = FastAPI(
    title="Smart Inventory AI Service",
    description=(
        "AI/ML microservice for the Smart Inventory & Procurement Management System. "
        "Provides the foundation for future inventory insights, demand forecasting, "
        "and restocking recommendations."
    ),
    version="0.1.0",
    docs_url="/docs",
    redoc_url="/redoc",
    openapi_url="/openapi.json",
)


@app.get("/api/ai/health", tags=["Health"], summary="Service health check")
def health_check() -> dict[str, str]:
    """Return the operational status of the Smart Inventory AI Service."""
    return {
        "status": "UP",
        "message": "Smart Inventory AI Service is running",
    }


# Future feature routers from app.routes will be registered here via app.include_router(...):
# - AI Inventory Assistant
# - Demand Forecasting
# - Smart Restocking Recommendations
