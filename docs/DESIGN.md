# System Design

## 1. Architecture
```
            ┌──────────────────────────────┐
 Caller ───►│  Transport                   │  Alpha: browser WebRTC
            │                              │  Beta:  Exotel/Twilio media stream
            └──────────────┬───────────────┘
                           │ audio frames
            ┌──────────────▼───────────────┐
            │  Python Voice Agent (Pipecat)│
            │  VAD → STT → LLM → TTS       │
            │  tools = HTTP calls          │
            └──────────────┬───────────────┘
                           │ REST (X-Agent-Key)
            ┌──────────────▼───────────────┐      ┌──────────────┐
            │  Spring Boot API             │─────►│ PostgreSQL   │
            │  business, booking, calls,   │      └──────────────┘
            │  notifications               │─────► WhatsApp Cloud API
            └──────────────▲───────────────┘
                           │ REST (JWT)
            ┌──────────────┴───────────────┐
            │  Next.js Dashboard (owner)   │
            └──────────────────────────────┘
```

**Rule:** the agent never touches the DB and never decides whether a slot is free. It asks the backend.

## 2. Call flow
1. Call connects → agent loads business context (`GET /agent/businesses/{id}/context`) → `POST /agent/calls` creates a call log.
2. Agent greets: "नमस्ते, शर्मा क्लिनिक से बोल रही हूँ, बताइए क्या मदद कर सकती हूँ?"
3. Loop: caller speaks → VAD detects end of turn → STT → LLM (may call tools) → TTS streamed sentence by sentence.
4. On booking intent: collect service → date/time → `check_availability` → offer up to 2–3 options → collect name (+ phone in browser mode; caller ID on phone) → **read back** → on "हाँ" call `book_appointment`.
5. Backend saves the appointment (transaction + exclusion constraint) → publishes `AppointmentBooked` event → WhatsApp confirmation sent asynchronously.
6. Agent closes: "आपको WhatsApp पर confirmation आ जाएगा। धन्यवाद, आइएगा!"
7. On hangup: `PATCH /agent/calls/{id}` with transcript, outcome, duration.

## 3. Data model (PostgreSQL)
```
business
  id UUID PK, name, owner_name, phone, whatsapp_phone, address,
  timezone (default 'Asia/Kolkata'), agent_voice, agent_name,
  greeting, faq_notes TEXT, slot_granularity_min (default 15),
  created_at

service
  id UUID PK, business_id FK, name, name_hi, duration_min,
  price_inr, active BOOLEAN

working_hours
  id, business_id FK, day_of_week (1–7), open_time, close_time
  -- multiple rows per day allowed (e.g. 10–13 and 16–20)

blocked_time
  id, business_id FK, starts_at TIMESTAMPTZ, ends_at TIMESTAMPTZ, reason
  -- holidays, lunch, personal

customer
  id UUID PK, business_id FK, name, phone (E.164), created_at
  UNIQUE (business_id, phone)

appointment
  id UUID PK, business_id FK, service_id FK, customer_id FK,
  starts_at TIMESTAMPTZ, ends_at TIMESTAMPTZ,
  status ('BOOKED','CANCELLED','COMPLETED','NO_SHOW'),
  source ('VOICE','DASHBOARD'), call_id FK NULL, created_at
  -- No double booking, enforced by the DB:
  EXCLUDE USING gist (business_id WITH =, tstzrange(starts_at, ends_at) WITH &&)
    WHERE (status = 'BOOKED')            -- needs btree_gist extension

call_log
  id UUID PK, business_id FK, caller_phone NULL, started_at, ended_at,
  outcome ('BOOKED','CANCELLED','INFO_ONLY','TRANSFERRED','FAILED','ABANDONED'),
  transcript JSONB, latency_p50_ms, cost_estimate_inr

notification
  id, appointment_id FK, channel ('WHATSAPP'), status, provider_msg_id,
  error, created_at
```
Single-chair/single-staff businesses are assumed for MVP. Multi-staff later means adding a `staff` table and putting `staff_id` in the exclusion constraint.

## 4. Availability logic (backend)
`GET /agent/availability?businessId&date&serviceId`
1. Get working-hour windows for that weekday.
2. Subtract `blocked_time` and existing `BOOKED` appointments.
3. Slice the remaining free time by `slot_granularity_min`, keeping starts where `start + service.duration` fits.
4. Drop past times (if date = today, keep only times after now + 30 min).
5. Return slots in IST plus a Hindi-friendly label: `{"start":"2026-12-06T16:00:00+05:30","label":"शनिवार शाम 4 बजे"}`.

Booking re-checks inside a transaction. If the exclusion constraint fires (someone else got it first), return `409 SLOT_TAKEN` with the nearest alternatives, and the agent offers those.

## 5. API contracts

### Agent API (auth: `X-Agent-Key`)
| Method | Path | Purpose |
|---|---|---|
| GET | `/agent/businesses/{id}/context` | Name, services, hours, FAQ notes, today's date/weekday (IST) |
| GET | `/agent/availability` | Free slots for a date + service |
| POST | `/agent/appointments` | Book `{serviceId, startsAt, customerName, customerPhone, callId}` |
| GET | `/agent/appointments?phone=` | Caller's upcoming appointments |
| POST | `/agent/appointments/{id}/cancel` | Cancel |
| POST | `/agent/calls` | Start a call log |
| PATCH | `/agent/calls/{id}` | Finish: transcript, outcome, metrics |

### Dashboard API (auth: JWT)
| Method | Path |
|---|---|
| POST | `/auth/login` (phone + OTP later; email/password for MVP) |
| GET/PUT | `/businesses/me` |
| CRUD | `/services`, `/working-hours`, `/blocked-times` |
| GET | `/appointments?from&to&status` |
| POST | `/appointments` (manual booking), `/appointments/{id}/cancel` |
| GET | `/calls?from&to`, `/calls/{id}` (transcript) |
| GET | `/stats/summary` (today's bookings, calls, missed) |

Errors use one shape: `{"code":"SLOT_TAKEN","message":"...","alternatives":[...]}`. The agent turns codes into Hindi sentences; the backend never writes Hindi prose except slot labels.

## 6. Voice agent design

### Pipeline
```
transport.input → SileroVAD → SarvamSTT(streaming, hi-IN)
  → context aggregator → Gemini Flash (tools) → sentence aggregator
  → SarvamTTS(Bulbul, chosen voice) → transport.output
```
- Interruptions on: when the VAD detects caller speech, cancel TTS and the pending LLM output.
- End-of-turn silence ~500–700 ms (tune by testing; elderly callers pause more).
- Idle handling: 6–8 s of silence → "हैलो, आप सुन पा रहे हैं?"; 2 more → polite goodbye.

### Latency budget (target ≤ 1.5 s to first audio)
| Step | Budget |
|---|---|
| End-of-speech detection | 500 ms |
| STT final transcript (streaming) | 200 ms |
| LLM first sentence | 500 ms |
| TTS first audio chunk | 250 ms |
| Network | 100 ms |

Tool calls add ~100–300 ms, so play a filler line first.

### Tools (LLM function definitions)
| Tool | Args | Notes |
|---|---|---|
| `check_availability` | `date` (YYYY-MM-DD), `service_id`, `preferred_time?` | LLM converts "कल", "परसों", "अगले सोमवार" using the injected date |
| `book_appointment` | `service_id`, `starts_at`, `customer_name`, `customer_phone` | Only after explicit "हाँ" on the read-back |
| `find_my_appointments` | `customer_phone` | |
| `cancel_appointment` | `appointment_id` | Confirm first |
| `end_call` | `reason` | Agent hangs up cleanly |
| `transfer_to_owner` | — | Beta, telephony only |

Business info (hours, prices, address) goes **in the system prompt**, not a tool, which saves a round trip.

### Conversation state (soft, enforced by the prompt + backend validation)
```
GREET → UNDERSTAND_INTENT
  ├─ INFO → answer → ANYTHING_ELSE
  ├─ BOOK → SERVICE → DATE_TIME → OFFER_SLOTS → NAME → (PHONE) → READ_BACK → BOOKED
  ├─ CHECK/CANCEL → identify by phone → confirm → done
  └─ CONFUSED ×2 → OFFER_CALLBACK / TRANSFER
→ ANYTHING_ELSE → GOODBYE → end_call
```

### Persona and Hindi style guide (goes into the system prompt)
- Name: configurable per business (e.g. "प्रिया"). Female voice by default; owner can change it.
- Register: polite आप, warm, everyday Hindi. Use English for words people actually say: appointment, time, booking, number, confirm, cancel.
- Max ~20 words per turn. One question at a time.
- Numbers and times are spoken naturally: "शाम साढ़े चार बजे", not "16:30".
- Never use lists, bullets, emojis or markdown (everything is spoken).
- Backchannels: "जी", "अच्छा", "ठीक है", "हाँ जी बताइए".
- Read-back template: "तो मैं confirm कर दूँ — {नाम} जी, {दिन} {समय} बजे, {service} — ठीक है?"
- If asked "आप AI हो / इंसान हो?": "मैं {shop} की assistant हूँ, आपकी booking और जानकारी में मदद करती हूँ।" (Never claim to be human.)
- Out of scope (medical advice, prices not on the list, complaints): "ये मैं {owner} जी से confirm करवा के आपको बता दूँगी।" Then log it for a callback.
- The prompt contains 6–10 short example dialogues, the most effective way to set the tone.

**Bad vs good**
- ✗ "आपका अपॉइंटमेंट सफलतापूर्वक आरक्षित कर दिया गया है।"
- ✓ "ठीक है जी, आपका कल शाम 5 बजे का appointment book हो गया।"

### Identity of the business per call
- Alpha: `BUSINESS_ID` env var / query param.
- Beta: map the dialled number (Exotel/Twilio "To") → business in a `phone_number` table.

## 7. WhatsApp flow
- On `AppointmentBooked` (Spring `@TransactionalEventListener(AFTER_COMMIT)` + `@Async`): send the utility template `appointment_confirmation_hi` with params {name, business, day, time, service}.
- Example template: "नमस्ते {{1}} जी, {{2}} में आपका appointment {{3}} को {{4}} बजे confirm है। Cancel करने के लिए इसी नंबर पर call करें।"
- Store the result in `notification`; retry 3× with backoff; failures show on the dashboard.
- Dev: Meta test number, recipients must be pre-verified (max ~5).
- Optional: owner alert on each new booking (same template system).

## 8. Dashboard screens
1. **Login**
2. **Today:** stat cards (bookings today, calls today, failed calls) + timeline of today's appointments
3. **Appointments:** day/week list, filters, manual booking, cancel
4. **Calls:** list with outcome badges, click to open the transcript (chat-bubble view)
5. **Settings:** business profile, services (name, Hindi name, duration, price), working hours, blocked times, agent name/voice/greeting, FAQ notes
6. **Test call:** a "Talk to your receptionist" button that opens the browser voice session (also the sales-demo screen)

Mobile-first. Owners will check it on their phones.

## 9. Security and privacy
- Agent → backend: `X-Agent-Key` header, backend reachable only on a private network or behind HTTPS.
- Owner auth: JWT (Spring Security), BCrypt passwords, every query scoped by `business_id` from the token.
- Customer phone numbers are PII: never log them in plain app logs; transcripts are visible only to that business.
- Call recording/transcripts: say so in the greeting before Beta ("ये call quality के लिए record हो सकती है"), or store transcripts only. Decide before going live with a real shop.
- Secrets in env vars only, never committed.

## 10. Observability
- Per call: turn latencies (VAD end → first audio), tool-call durations, STT/TTS characters/seconds, estimated cost → saved in `call_log`.
- Pipecat metrics + structured JSON logs in the agent.
- Weekly review: read 10 failed calls, fix the prompt, re-run the test set.

## 11. Testing strategy
- **Backend:** unit tests for availability math (edge cases: closing time, overlapping, holidays, today/past), Testcontainers test for the exclusion constraint under concurrent bookings.
- **Agent, text mode:** run the LLM + tools without audio against ~30 scripted Hindi conversations (kal, parso, "shaam ko kabhi bhi", name spelling, cancel). Assert the tool calls.
- **Agent, audio mode:** a folder of recorded Hindi clips (different voices, noise, phone-quality 8 kHz) → STT accuracy check.
- **Human test:** 20 non-tech callers, recorded, scored against PRD metrics.
