import os

import requests
from dotenv import load_dotenv

load_dotenv()

BASE = f"{os.getenv('BACKEND_URL')}/agent/businesses/{os.getenv('BUSINESS_ID')}"
HEADERS = {"X-Agent-Key": os.getenv("AGENT_API_KEY")}


def _call(method: str, path: str, **kwargs) -> dict | list:
    """One place for all HTTP calls. Returns JSON, or {"error": ...} if something failed."""
    response = requests.request(method, BASE + path, headers=HEADERS, timeout=10, **kwargs)
    if response.status_code >= 400:
        # Give the error text to the AI instead of crashing, so it can tell the caller politely
        return {"error": response.status_code, "message": response.json().get("message", response.text)}
    return response.json()


def get_context() -> dict:
    return _call("GET", "/context")


def get_availability(date: str, service_id: str) -> list | dict:
    return _call("GET", "/availability", params={"date": date, "serviceId": service_id})


def book(service_id: str, starts_at: str, name: str, phone: str) -> dict:
    return _call("POST", "/appointments", json={
        "serviceId": service_id,
        "startsAt": starts_at,
        "customerName": name,
        "customerPhone": phone,
    })


def find_by_phone(phone: str) -> list | dict:
    return _call("GET", "/appointments", params={"phone": phone})


def cancel(appointment_id: str) -> dict:
    return _call("POST", f"/appointments/{appointment_id}/cancel")