# Features

Priority: **P0** = MVP (Alpha), **P1** = pilot (Beta), **P2** = later.

## A. Voice agent
| # | Feature | Priority | Acceptance criteria |
|---|---|---|---|
| A1 | Hindi greeting with business name | P0 | Greets within 1 s of connect using the configured name and greeting |
| A2 | Natural Hindi conversation | P0 | Follows the style guide: short turns, everyday Hindi, no list-speak; passes the 30-script text test |
| A3 | Streaming STT + TTS | P0 | p50 response latency ≤ 1.5 s on browser audio |
| A4 | Interruption (barge-in) | P0 | Agent stops speaking within ~300 ms when the caller talks |
| A5 | Answer business FAQs | P0 | Correct hours, prices, address and services from the business config; no made-up prices |
| A6 | Check availability | P0 | Understands कल / परसों / weekday names / सुबह-दोपहर-शाम; offers max 3 real free slots |
| A7 | Book appointment | P0 | Collects service, time, name (+ phone in browser mode); reads back; books only after "हाँ" |
| A8 | Handle slot conflict | P0 | On `SLOT_TAKEN`, apologises and offers the alternatives |
| A9 | Cancel / check appointment | P0 | Finds by phone number, confirms, cancels |
| A10 | Filler lines during lookups | P0 | Speaks a short filler before any tool call longer than ~300 ms |
| A11 | Silence handling | P0 | Re-prompts after ~7 s, ends politely after repeated silence |
| A12 | Confusion fallback | P0 | After 2 failed understandings, offers callback; logged as `FAILED` with a callback flag |
| A13 | Honest identity answer | P0 | When asked if it's a human/AI, gives the configured honest line |
| A14 | Clean goodbye + hang-up | P0 | Ends with a closing line and `end_call` |
| A15 | Phone number from caller ID | P1 | On telephony, skips asking for the number; still confirms the last 4 digits |
| A16 | Transfer to owner | P1 | Forwards the call to the owner's number on request or on failure |
| A17 | Reschedule in one flow | P1 | Cancel + rebook without restarting the conversation |
| A18 | Voice/persona per business | P1 | Owner picks a voice and agent name in settings |
| A19 | Hinglish / basic English fallback | P2 | Switches to simple English if the caller speaks English |
| A20 | Other Indian languages | P2 | Language picked per business (Sarvam supports many) |

## B. Booking backend
| # | Feature | Priority | Acceptance criteria |
|---|---|---|---|
| B1 | Business profile + services | P0 | CRUD with Hindi service names, duration, price |
| B2 | Working hours (split shifts) | P0 | Multiple windows per day |
| B3 | Blocked time / holidays | P0 | Excluded from availability |
| B4 | Availability calculation | P0 | Unit-tested: closing time, overlaps, today/past, holidays |
| B5 | No double booking | P0 | Postgres exclusion constraint; concurrent test passes |
| B6 | Call logs + transcripts | P0 | Saved per call with outcome and latency |
| B7 | Agent API key auth | P0 | Requests without a valid key are rejected |
| B8 | Owner JWT auth, business scoping | P0 | An owner can never read another business's data |
| B9 | Multi-business (number → business mapping) | P1 | The incoming number decides the business |
| B10 | Reminders (WhatsApp, day before) | P1 | Scheduled job sends a reminder at ~6 PM the day before |
| B11 | Multi-staff calendars | P2 | Bookings per staff member |
| B12 | Subscription / billing | P2 | Plan limits, usage metering |

## C. WhatsApp
| # | Feature | Priority | Acceptance criteria |
|---|---|---|---|
| C1 | Booking confirmation to customer | P0 | Sent after commit, within ~10 s of booking; status stored |
| C2 | Retry + failure visibility | P0 | 3 retries; failures visible on the dashboard |
| C3 | Cancellation message | P1 | Sent on cancel |
| C4 | New-booking alert to owner | P1 | Optional toggle |
| C5 | Reply handling (customer replies "cancel") | P2 | Webhook parses replies |

## D. Owner dashboard
| # | Feature | Priority | Acceptance criteria |
|---|---|---|---|
| D1 | Login | P0 | Email + password (OTP later) |
| D2 | Today view | P0 | Today's appointments + stat cards, works well on mobile |
| D3 | Appointments list | P0 | Filter by date/status; manual booking; cancel |
| D4 | Call log + transcript viewer | P0 | Chat-style transcript, outcome badge |
| D5 | Settings | P0 | Profile, services, hours, blocked times, FAQ notes, greeting |
| D6 | "Talk to your receptionist" test button | P0 | Opens a browser voice session against this business |
| D7 | Failed calls / callback list | P1 | Shows calls needing a callback with tap-to-call |
| D8 | Hindi UI toggle | P1 | Dashboard labels in Hindi |
| D9 | Weekly summary on WhatsApp | P2 | Bookings, calls, missed opportunities |

## E. Telephony
| # | Feature | Priority | Acceptance criteria |
|---|---|---|---|
| E1 | Inbound calls via Exotel/Twilio | P1 | Real call reaches the agent; latency ≤ 2 s p50 on phone |
| E2 | Owner forwards the shop number on no-answer | P1 | Documented setup: forward-on-busy/no-answer to the virtual number |
| E3 | Recording disclosure | P1 | Greeting includes the disclosure line if recording is enabled |
