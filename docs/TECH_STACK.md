# Tech Stack

The guiding rule: **Java owns the business logic, Python owns the voice.** The Python agent is thin; every real rule lives in Spring Boot.

## 1. Overview
| Layer | Choice | Why | Cost |
|---|---|---|---|
| Voice agent | **Python 3.11+, Pipecat** | Real-time pipeline: streaming audio, VAD, interruptions, turn-taking | Free (OSS) |
| Speech-to-text | **Sarvam STT (streaming)** | Trained on Indian accents and Hindi-English mix | ₹30/hour audio (~₹0.5/min) |
| Text-to-speech | **Sarvam Bulbul** | Natural Indian voices | ₹15–30 per 10K chars |
| LLM | **Gemini Flash** (fallback: Sarvam chat model) | Fast first token, good function calling, free tier | Free tier for dev |
| Voice activity detection | **Silero VAD** (bundled with Pipecat) | Detects start/end of speech | Free |
| Business backend | **Java 17, Spring Boot 3, Spring Data JPA, Spring Security (JWT), Flyway** | Developer's strongest stack | Free |
| Database | **PostgreSQL** (Supabase free tier as hosted Postgres; local Docker for dev) | Relational data, exclusion constraints for no double-booking | Free |
| Dashboard | **Next.js (App Router) + TypeScript + Tailwind + shadcn/ui + TanStack Query** | Fast, professional UI; mobile-friendly | Free |
| WhatsApp | **Meta WhatsApp Cloud API** (direct, no reseller), called from Spring Boot | Cheapest; test number free in dev | ~₹0.145 per utility template (India) |
| Telephony (Beta) | **Exotel or Twilio** media-stream WebSocket → Pipecat transport | Pipecat supports telephony transports | Trial credits; paid later |
| Containers | **Docker + docker-compose** | One command to run everything | Free |
| Tunnelling (dev) | **ngrok / cloudflared** | Expose webhooks locally | Free |

## 2. Repository layout (monorepo)
```
hindi-ai-receptionist/
├── docs/                  # PRD, TECH_STACK, DESIGN, FEATURES, TASKS
├── backend/               # Spring Boot (Maven or Gradle)
│   └── src/main/java/.../
│       ├── business/      # Business, Service, WorkingHours, Holidays
│       ├── booking/       # Availability, Appointment, BookingService
│       ├── calls/         # CallLog, transcripts
│       ├── notify/        # WhatsAppClient, templates
│       ├── auth/          # JWT for owners, API key for agent
│       └── common/
├── agent/                 # Python voice agent
│   ├── bot.py             # Pipecat pipeline
│   ├── prompts/           # Hindi system prompt + examples
│   ├── tools.py           # Function definitions → HTTP calls to backend
│   ├── backend_client.py  # httpx client
│   └── tests/             # Prompt/tool tests with recorded audio
├── dashboard/             # Next.js
├── infra/
│   └── docker-compose.yml # postgres, backend, agent (dashboard runs on Vercel)
└── README.md
```

## 3. Key libraries
**Backend**
- `spring-boot-starter-web`, `-data-jpa`, `-validation`, `-security`
- `flyway-core`, `postgresql`
- `jjwt` (or Spring OAuth2 resource server) for owner JWT
- `springdoc-openapi` for Swagger docs (useful for the agent tool contract)
- Testcontainers for Postgres integration tests

**Agent**
- `pipecat-ai` with Sarvam, Google (Gemini) and Silero extras (check current extras names in the Pipecat docs)
- `httpx` (async HTTP to backend)
- `python-dotenv`, `pydantic`
- Browser transport for Alpha (Pipecat's WebRTC/Daily transport), telephony transport for Beta

**Dashboard**
- `next`, `react`, `typescript`, `tailwindcss`, `shadcn/ui`
- `@tanstack/react-query`, `zod`, `date-fns` (IST handling)

## 4. Environment variables
```
# backend
DB_URL, DB_USER, DB_PASSWORD
JWT_SECRET
AGENT_API_KEY                 # shared secret, agent → backend
WA_PHONE_NUMBER_ID, WA_ACCESS_TOKEN, WA_TEMPLATE_CONFIRM

# agent
SARVAM_API_KEY
GOOGLE_API_KEY                # Gemini
BACKEND_BASE_URL, AGENT_API_KEY
BUSINESS_ID                   # Alpha: one business; later resolved from called number

# dashboard
NEXT_PUBLIC_API_BASE_URL
```

## 5. Hosting
| Stage | Where | Cost |
|---|---|---|
| Dev | Everything local via docker-compose + ngrok | ₹0 |
| Alpha demo | Dashboard on Vercel; backend + agent on Oracle Cloud Always Free ARM VM (Docker) | ₹0 (card needed for verification only) |
| Fallback | Render/Koyeb free tier (sleeps when idle, fine for demos only) | ₹0 |
| DB | Supabase free Postgres | ₹0 |

## 6. Budget (until first paying customer)
| Item | Estimate |
|---|---|
| Sarvam | ₹100 free credits + optional ₹200 top-up |
| Gemini | Free tier |
| WhatsApp | Test number free; ~₹0.15/message after |
| Telephony | Free trial only |
| Domain (optional) | ~₹100–800/year |
| **Total** | **₹0–500** |

## 7. Swappability
Keep STT, TTS, LLM and WhatsApp behind small interfaces so a price change or a better Hindi model is a config change, not a rewrite:
- Pipecat already treats STT/TTS/LLM as pluggable services.
- Backend: `NotificationSender` interface → `WhatsAppCloudSender` (later: SMS fallback).
