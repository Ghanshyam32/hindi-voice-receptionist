<div align="center">

# Hindi Voice Receptionist

**A real-time Hindi voice AI that answers calls for small businesses, books appointments, and sends WhatsApp confirmations.**

![Status](https://img.shields.io/badge/status-in%20development-orange)
![Java](https://img.shields.io/badge/Java-17-red)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3-6DB33F)
![Python](https://img.shields.io/badge/Python-3.11+-3776AB)
![Next.js](https://img.shields.io/badge/Next.js-TypeScript-black)

</div>

---

## The problem

Small clinics, salons, gyms and shops in India miss calls every day. The owner is busy with a customer, the phone rings, and the booking goes to the shop down the road. A full-time receptionist costs ₹10–15k a month, which most small businesses can't afford.

Their customers mostly speak everyday Hindi, many aren't comfortable with apps or online booking forms, and they prefer to **just call**.

## The solution

An AI receptionist that picks up the call and talks like a polite local receptionist, in natural Hindi:

> **Caller:** हाँ जी, कल शाम को टाइम मिलेगा क्या?
> **Receptionist:** जी, एक सेकंड देख लेती हूँ… कल शाम साढ़े चार और पाँच बजे का time खाली है। कौन सा ठीक रहेगा?
> **Caller:** पाँच बजे।
> **Receptionist:** ठीक है। आपका नाम बता दीजिए?
> **Caller:** राहुल शर्मा।
> **Receptionist:** तो मैं confirm कर दूँ — राहुल जी, कल शाम पाँच बजे — ठीक है?
> **Caller:** हाँ।
> **Receptionist:** हो गया जी, WhatsApp पर confirmation आ जाएगा। धन्यवाद!

The customer gets a WhatsApp confirmation, and the owner sees every booking and call transcript on a mobile-friendly dashboard.

### Design principles
- **Sounds like a person, not an IVR:** everyday Hindi (with the English words people actually use), short turns, one question at a time
- **Fast:** target ≤ 1.5 s from the end of the caller's speech to the agent's reply
- **Interruptible:** stops talking the moment the caller speaks
- **Never books silently:** reads the name, date and time back before confirming
- **Honest:** never claims to be human; hands over to the owner when it can't help

## Features

| Area | Features |
|---|---|
| **Voice agent** | Hindi/Hinglish conversation, streaming STT/TTS, barge-in, FAQ answers (hours, prices, address), slot lookup, booking, cancellation, filler lines during lookups, silence and confusion handling |
| **Booking engine** | Services with durations, split working hours, holidays and blocked time, availability calculation, **no double booking enforced at the database level** |
| **WhatsApp** | Booking confirmations via Meta Cloud API, retries, delivery status |
| **Owner dashboard** | Today's appointments, booking management, call logs with transcripts, business settings, "talk to your receptionist" test button |
| **Telephony** *(planned)* | Real inbound calls via Exotel / Twilio, caller ID, transfer to owner |

## Architecture

```mermaid
flowchart TD
    C[Caller<br/>browser mic now, phone later] -->|audio stream| A

    subgraph A[Voice Agent - Python + Pipecat]
        VAD[Silero VAD] --> STT[Sarvam STT<br/>Hindi]
        STT --> LLM[Gemini<br/>function calling]
        LLM --> TTS[Sarvam Bulbul TTS]
    end

    A -->|tool calls over REST| B[Booking API<br/>Java 17 + Spring Boot]
    B --> DB[(PostgreSQL)]
    B --> W[WhatsApp Cloud API]
    D[Owner Dashboard<br/>Next.js + TypeScript] -->|REST + JWT| B
```

**Key design decision:** the Python agent is deliberately thin. It handles only real-time audio and conversation. It never touches the database or decides whether a slot is free; it calls the Spring Boot API through LLM tools (`check_availability`, `book_appointment`, `cancel_appointment`, …). All business rules live in one well-tested Java service, and the voice layer stays swappable.

### Latency budget (target ≤ 1.5 s)
| Stage | Budget |
|---|---|
| End-of-speech detection (VAD) | 500 ms |
| Streaming STT final transcript | 200 ms |
| LLM first sentence | 500 ms |
| TTS first audio chunk | 250 ms |
| Network | 100 ms |

Replies are sent to TTS one sentence at a time, and a short filler line ("जी, एक सेकंड…") covers tool-call latency.

### No double booking
Appointments use a PostgreSQL exclusion constraint, so two overlapping bookings can't exist even under concurrent requests:

```sql
EXCLUDE USING gist (
  business_id WITH =,
  tstzrange(starts_at, ends_at) WITH &&
) WHERE (status = 'BOOKED')
```

On a conflict the API returns `409 SLOT_TAKEN` with the nearest alternatives, and the agent offers those to the caller.

## Tech stack

| Layer | Technology |
|---|---|
| Voice pipeline | Python, Pipecat, Silero VAD |
| Speech-to-text | Sarvam AI (Saaras), tuned for Indian accents and code-mixed speech |
| Text-to-speech | Sarvam AI (Bulbul) |
| LLM | Google Gemini Flash (function calling) |
| Backend | Java 17, Spring Boot 3, Spring Data JPA, Spring Security (JWT), Flyway |
| Database | PostgreSQL |
| Dashboard | Next.js, TypeScript, Tailwind CSS, shadcn/ui, TanStack Query |
| Messaging | WhatsApp Cloud API |
| Telephony *(planned)* | Exotel / Twilio media streams |
| Infra | Docker, docker-compose |

## Repository structure

```
hindi-voice-receptionist/
├── docs/                 # Product and engineering docs
│   ├── PRD.md
│   ├── TECH_STACK.md
│   ├── DESIGN.md
│   ├── FEATURES.md
│   └── TASKS.md
├── agent/                # Python voice agent
│   └── spikes/phase0/    # Hindi STT/TTS evaluation scripts
├── backend/              # Spring Boot booking API        (in progress)
├── dashboard/            # Next.js owner dashboard        (planned)
└── infra/                # docker-compose                 (planned)
```

## Roadmap

- [x] **Phase 0: Voice evaluation.** Hindi TTS voice comparison, STT accuracy on clean vs phone-quality (8 kHz) audio
- [ ] **Phase 1: Booking backend.** Spring Boot API, availability engine, exclusion constraint, agent API
- [ ] **Phase 2: Agent (text mode).** Hindi system prompt, tools, 30-scenario automated conversation tests
- [ ] **Phase 3: Real-time voice.** Pipecat pipeline in the browser, barge-in, p50 latency ≤ 1.5 s
- [ ] **Phase 4: Owner dashboard.** Next.js, mobile-first
- [ ] **Phase 5: WhatsApp confirmations**
- [ ] **Phase 6: User testing.** 20 non-technical Hindi-speaking callers, target ≥ 80% booking completion
- [ ] **Phase 7: Pilot.** Real phone number for one local business

Detailed tasks are in [`docs/TASKS.md`](docs/TASKS.md).

## Getting started

> The project is in early development. Right now you can run the Phase 0 voice scripts.

**Prerequisites:** Python 3.11+, [ffmpeg](https://ffmpeg.org/), a [Sarvam AI](https://dashboard.sarvam.ai) API key

```bash
git clone https://github.com/Ghanshyam32/hindi-voice-receptionist.git
cd hindi-voice-receptionist/agent/spikes/phase0

python -m venv .venv
source .venv/bin/activate        # Windows: .venv\Scripts\activate
pip install requests python-dotenv

echo "SARVAM_API_KEY=your_key_here" > .env
```

```bash
python hello_tts.py              # speak one Hindi line → hello.wav
python compare_voices.py         # same lines in 6 voices → out/voices/index.html
python hello_stt.py clips/test1.ogg   # transcribe your own Hindi recording
```

Backend, agent and dashboard setup will be added here as each phase lands.

## Running cost

Built to run on free tiers during development. Estimated AI cost per 3-minute call:

| Item | Cost |
|---|---|
| Speech-to-text (₹30 / hour of audio) | ~₹1.5 |
| Text-to-speech | ~₹1 |
| LLM | ~₹0 (free tier) |
| WhatsApp utility message | ~₹0.15 |
| **Total** | **≈ ₹2–3 per call** |

Telephony costs are extra and depend on the provider.

## Documentation

| Doc | What's inside |
|---|---|
| [PRD](docs/PRD.md) | Problem, users, goals, success metrics, risks |
| [Tech Stack](docs/TECH_STACK.md) | Choices, reasoning, environment, hosting, budget |
| [Design](docs/DESIGN.md) | Architecture, call flow, data model, APIs, agent design, Hindi persona guide |
| [Features](docs/FEATURES.md) | Prioritised features with acceptance criteria |
| [Tasks](docs/TASKS.md) | Phase-by-phase build plan |

## Author

**Ghanshyam Mishra**, Full-stack engineer (Java · Spring Boot · React · AI)
[LinkedIn](https://www.linkedin.com/in/ghanshyam-mishra-se/) · [GitHub](https://github.com/Ghanshyam32)
