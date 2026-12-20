import os

from dotenv import load_dotenv
from google import genai
from google.genai import types

import backend
from prompt import build_system_prompt

load_dotenv()


# ---------- Tools: normal Python functions that Gemini can ask us to run ----------
# Gemini reads each function's NAME, PARAMETERS and DOCSTRING to decide when to use it,
# so the docstrings matter a lot.


def check_availability(date: str, service_id: str) -> list | dict:
    """Get free appointment slots for a service on a date.

    Args:
        date: Date in YYYY-MM-DD format, e.g. 2026-12-21.
        service_id: The service_id from the services list.
    """
    print(f"   [tool] check_availability({date}, {service_id[:8]}...)")
    return backend.get_availability(date, service_id)


def book_appointment(
    service_id: str, starts_at: str, customer_name: str, customer_phone: str
) -> dict:
    """Book an appointment. Only call after the caller clearly said yes to the read-back.

    Args:
        service_id: The service_id from the services list.
        starts_at: Exact 'start' value returned by check_availability, e.g. 2026-12-21T17:00:00+05:30.
        customer_name: Caller's name.
        customer_phone: Caller's phone number with country code, e.g. +919876543210.
    """
    print(f"   [tool] book_appointment({starts_at}, {customer_name})")
    return backend.book(service_id, starts_at, customer_name, customer_phone)


def find_my_appointments(customer_phone: str) -> list | dict:
    """Find the caller's upcoming appointments by phone number.

    Args:
        customer_phone: Phone number with country code, e.g. +919876543210.
    """
    print(f"   [tool] find_my_appointments({customer_phone})")
    return backend.find_by_phone(customer_phone)


def cancel_appointment(appointment_id: str) -> dict:
    """Cancel an appointment. Only call after the caller confirmed.

    Args:
        appointment_id: The id from find_my_appointments.
    """
    print(f"   [tool] cancel_appointment({appointment_id[:8]}...)")
    return backend.cancel(appointment_id)


# ---------- Start the conversation ----------


def main():
    ctx = backend.get_context()  # load shop info once, at the "start of the call"
    if "error" in ctx:
        raise SystemExit(f"Backend error: {ctx}. Is Spring Boot running?")

    client = genai.Client(api_key=os.getenv("GEMINI_API_KEY"))

    chat = client.chats.create(
        model=os.getenv("GEMINI_MODEL"),
        config=types.GenerateContentConfig(
            system_instruction=build_system_prompt(ctx),
            tools=[
                check_availability,
                book_appointment,
                find_my_appointments,
                cancel_appointment,
            ],
            temperature=0.4,  # lower = more consistent, less "creative" (good for bookings)
        ),
    )

    print(f"\n📞 Call connected to {ctx['businessName']}. Type 'bye' to end.\n")
    print(
        f"प्रिया: नमस्ते, {ctx['businessName']} से बोल रही हूँ, बताइए क्या मदद कर सकती हूँ?\n"
    )

    while True:
        user_text = input("आप: ").strip()
        if user_text.lower() in ("bye", "exit"):
            break
        if not user_text:
            continue

        response = chat.send_message(user_text)
        print(f"\nप्रिया: {response.text}\n")


if __name__ == "__main__":
    main()
