# Tasks

Estimates assume part-time work (evenings + weekends). Tick boxes as you go.

## Phase 0: De-risk the voice (2–3 days) ← START HERE
The riskiest question is "does it sound good in Hindi?", not "can I write a CRUD API". Answer it first.
- [ ] Create Sarvam account (₹100 free credits) and Gemini API key (AI Studio)
- [ ] Record 10 short Hindi clips on your phone: you, a parent, someone older, one noisy (market/traffic), one with a regional accent. Include names, times, "kal shaam 5 baje", "parso subah".
- [ ] Script: send each clip to Sarvam STT → print transcripts. Note what breaks (names? numbers?)
- [ ] Also test the same clips downsampled to 8 kHz (simulates phone audio)
- [ ] Script: generate the same 5 Hindi receptionist lines with every Bulbul voice → listen, shortlist 2 voices
- [ ] Ask 2–3 family members which voice sounds "normal". Pick one.
- [ ] Write findings in `docs/notes/phase0.md` (accuracy, voice choice, surprises)

**Exit:** you know the STT is good enough and you've picked a voice.

## Phase 1: Backend foundation (4–6 days)
- [ ] Init monorepo (`backend/`, `agent/`, `dashboard/`, `infra/`, `docs/`), git, README
- [ ] `infra/docker-compose.yml` with Postgres 16
- [ ] Spring Boot 3 project: web, data-jpa, validation, security, flyway, postgres, springdoc
- [ ] Flyway V1: `business`, `service`, `working_hours`, `blocked_time`, `customer`, `appointment` (+ `btree_gist` + exclusion constraint), `call_log`, `notification`
- [ ] Seed script: one demo business (e.g. "शर्मा क्लिनिक") with 3 services and split hours
- [ ] `AvailabilityService` + unit tests (closing time, overlap, holiday, today/past, split shift)
- [ ] `BookingService` with a transaction; map the constraint violation → `409 SLOT_TAKEN` + alternatives
- [ ] Testcontainers test: 10 concurrent bookings for the same slot → exactly 1 succeeds
- [ ] Agent API endpoints (`/agent/...`) + `X-Agent-Key` filter
- [ ] `/agent/businesses/{id}/context` returns today's date and weekday in IST plus Hindi labels
- [ ] Global error handler with `{code, message, alternatives}`
- [ ] Swagger UI working; export the OpenAPI JSON for reference

**Exit:** you can book/check/cancel via Swagger, and double booking is impossible.

## Phase 2: Agent, text mode first (3–4 days)
Get the brain right before adding ears and mouth.
- [ ] `agent/` Python project (uv or venv), `.env`, `backend_client.py` (httpx async)
- [ ] Write the Hindi system prompt: persona, style guide, business context, rules, 6–10 example dialogues
- [ ] Define tools: `check_availability`, `book_appointment`, `find_my_appointments`, `cancel_appointment`, `end_call`
- [ ] Text REPL: type Hindi, get Hindi replies, tools hit the real backend
- [ ] Write 30 test scripts (Hindi/Hinglish): booking, कल/परसों/weekday, vague time ("shaam ko kabhi bhi"), slot taken, cancel, FAQ, "aap AI ho?", rude/confused caller
- [ ] Automated runner: replay the scripts, assert the expected tool calls/args; iterate on the prompt until ≥ 90% pass

**Exit:** the text agent books correctly and sounds right on paper.

## Phase 3: Real-time voice in the browser (4–6 days)
- [ ] Pipecat pipeline: browser transport → Silero VAD → Sarvam STT (streaming, hi-IN) → Gemini → Sarvam TTS (chosen voice)
- [ ] Reuse the Phase 2 prompt and tools unchanged
- [ ] Barge-in working (interrupt the agent mid-sentence)
- [ ] Filler line before tool calls
- [ ] Silence re-prompt + polite end
- [ ] Log per-turn latency; tune VAD end-of-turn silence (start ~600 ms)
- [ ] Call log start/finish to backend with transcript + outcome
- [ ] Simple HTML test page (or Pipecat's prebuilt client) to talk to it
- [ ] Reach p50 ≤ 1.5 s

**Exit:** you can call it from the browser and book an appointment by voice.

## Phase 4: Owner dashboard (5–7 days)
- [ ] Next.js + TS + Tailwind + shadcn/ui scaffold, deploy to Vercel
- [ ] Owner auth in the backend (JWT, BCrypt) + login page
- [ ] Today view (stat cards + timeline), mobile-first
- [ ] Appointments page (list, filters, manual booking, cancel)
- [ ] Calls page + transcript viewer (chat bubbles)
- [ ] Settings: profile, services, hours, blocked times, greeting, FAQ notes
- [ ] "Talk to your receptionist" button embedding the browser voice client

**Exit:** a shop owner could manage everything from their phone.

## Phase 5: WhatsApp (2–3 days)
- [ ] Meta developer app + WhatsApp Cloud API test number; verify your own number as a recipient
- [ ] Create + submit the utility template `appointment_confirmation_hi`
- [ ] `WhatsAppCloudSender` (WebClient), `NotificationService` with `@TransactionalEventListener(AFTER_COMMIT)` + `@Async`
- [ ] Retry with backoff; save status in `notification`; show failures on the dashboard
- [ ] End-to-end: voice booking → WhatsApp on your phone

**Exit:** booking by voice triggers a real WhatsApp confirmation.

## Phase 6: Human test + polish (1 week)
- [ ] Deploy backend + agent to the Oracle Free VM (Docker), HTTPS via Caddy/cloudflared
- [ ] Run the 20-person test (non-tech callers, no instructions), recorded
- [ ] Score against PRD metrics; list the top 5 failure patterns
- [ ] Fix prompt/VAD/flows; re-test the failures
- [ ] Record a 60–90 s demo video (browser call → booking → dashboard → WhatsApp)

**Exit:** ≥ 80% booking completion; a demo video ready to pitch.

## Phase 7: Pilot with a real shop (Beta)
- [ ] Pitch 5–10 local clinics/salons with the demo video
- [ ] Exotel/Twilio trial: connect the media stream to the Pipecat telephony transport
- [ ] Map the called number → business (`phone_number` table)
- [ ] Caller ID → skip asking for the phone number (confirm the last 4 digits)
- [ ] Transfer-to-owner + recording disclosure
- [ ] Owner sets call-forward-on-busy/no-answer to the virtual number
- [ ] Run for 2 weeks; review every failed call weekly
- [ ] Decide pricing (cover telephony + AI cost + margin)

## Backlog (P2)
- Reminders the day before (P1, after the pilot)
- Multi-staff calendars
- Owner weekly WhatsApp summary
- Hindi dashboard UI
- Other Indian languages
- Subscription billing

## Rough timeline
| Week | Phases |
|---|---|
| 1 | Phase 0 + start Phase 1 |
| 2 | Finish Phase 1 + Phase 2 |
| 3 | Phase 3 |
| 4 | Phase 4 |
| 5 | Phase 5 + Phase 6 |
| 6+ | Phase 7 (pilot) |
