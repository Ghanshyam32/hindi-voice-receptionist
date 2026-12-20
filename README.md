<div align="center">

# 📞 Hindi Voice Receptionist

### An AI receptionist that picks up the phone, talks in everyday Hindi, and books real appointments.

_Built for the clinic, salon and kirana shop down the street, whose customers just want to call and say "कल शाम को टाइम है?"_

<br/>

![Status](https://img.shields.io/badge/status-voice%20agent%20working-brightgreen?style=for-the-badge)
![Hindi](https://img.shields.io/badge/speaks-हिंदी%20%2B%20Hinglish-FF9933?style=for-the-badge)

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Python](https://img.shields.io/badge/Python-3.12-3776AB?style=flat-square&logo=python&logoColor=white)
![Pipecat](https://img.shields.io/badge/Pipecat-real--time%20voice-8A2BE2?style=flat-square)
![Gemini](https://img.shields.io/badge/Gemini-function%20calling-4285F4?style=flat-square&logo=googlegemini&logoColor=white)
![Sarvam AI](https://img.shields.io/badge/Sarvam%20AI-Hindi%20STT%20%2B%20TTS-000000?style=flat-square)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)

<br/>

<!-- 🎬 Gonna add demo GIF / video -->
<!-- ![Demo](docs/assets/demo.gif) -->

**🎬 [Watch the demo](#)** · **[How it works](#-how-it-works)** · **[Run it yourself](#-run-it-locally)** · **[Roadmap](#-roadmap)**

</div>

---

## 💡 Why this exists

Every day, small Indian businesses lose customers to a phone nobody picked up.

The dentist is with a patient. The salon owner has scissors in hand. The phone rings, nobody answers, and the customer calls the next shop. A receptionist costs **₹10–15k a month**, more than most of them can spare.

Their customers don't want an app, a booking link or "press 1 for Hindi". **They want to call and talk.**

So this project gives every small shop a receptionist that:

- 🗣️ **talks like a real person**, in everyday Hindi, not textbook Hindi and not robotic IVR
- 📅 **books, checks and cancels** real appointments in a real database
- ⏱️ **never misses a call**, at a cost of about **₹2–3 per call**

---

## 🎧 Hear it in action

A real conversation with the voice agent (spoken, not typed):

> 🤖 **प्रिया:** नमस्ते! शर्मा क्लीनिक में आपका स्वागत है। बताइए आपकी क्या मदद करूँ?
>
> 🧑 **Caller:** शाम को दांत की जांच के लिए टाइम है?
>
> 🤖 **प्रिया:** जी, किस दिन आना चाहेंगे? आज तो इतवार को क्लीनिक बंद रहता है।
>
> 🧑 **Caller:** कल।
>
> 🤖 **प्रिया:** कल सोमवार शाम को साढ़े पाँच या छह बजे का टाइम ख़ाली है। कौन सा ठीक रहेगा?
>
> 🧑 **Caller:** छह बजे। नाम घनश्याम।
>
> 🤖 **प्रिया:** तो मैं confirm कर दूँ — घनश्याम जी, कल सोमवार शाम 6 बजे, दाँत की जाँच — ठीक है?
>
> 🧑 **Caller:** जी।
>
> 🤖 **प्रिया:** हो गया जी, आपका appointment book कर दिया है। 📞 _(hangs up)_

Behind those few seconds, she:

- ✅ knew **today is Sunday and the clinic is closed**
- ✅ worked out what **"कल"** means as an actual date
- ✅ checked **real free slots** from the database (never guessed)
- ✅ said times the way people say them: **"साढ़े पाँच"**, not "17:30"
- ✅ **read the booking back** and waited for a clear yes
- ✅ booked it, then **hung up politely** on her own

---

## ✨ What makes it different

|                    | Typical voice bot              | This project                                           |
| ------------------ | ------------------------------ | ------------------------------------------------------ |
| **Language**       | English, or stiff shuddh Hindi | Everyday Hindi + Hinglish, the way shops actually talk |
| **Booking**        | "Let me transfer you"          | Checks real availability and books in the database     |
| **Double booking** | Possible under load            | **Impossible**: enforced by PostgreSQL itself          |
| **Confirming**     | Books on "hmm"                 | Books only on a clear **"हाँ"**; asks again on "hmm"   |
| **Silence**        | Waits forever                  | "हैलो? आप सुन पा रहे हैं?" → asks again → hangs up     |
| **Honesty**        | Pretends to be human           | Says it's the shop's assistant if asked                |

---

## 🧠 How it works

```mermaid
flowchart LR
    C["🧑 Caller<br/>(browser mic → phone soon)"] -->|audio| P

    subgraph P["🐍 Voice Agent · Python + Pipecat"]
        direction LR
        STT["👂 Sarvam STT<br/>saaras:v4"] --> LLM["🧠 Gemini<br/>+ booking tools"]
        LLM --> TTS["👄 Sarvam TTS<br/>bulbul:v3 · Kavya"]
    end

    TTS -->|audio| C
    LLM -->|"tool calls (REST + API key)"| B["☕ Booking API<br/>Spring Boot 4"]
    B --> DB[("🐘 PostgreSQL")]
```

### The key design decision: a thin AI, a smart backend

The Python agent **never touches the database** and **never decides whether a slot is free**. It only does what AI is good at: understanding speech and holding a conversation.

Every real decision goes through the **Spring Boot API** using LLM tools:

| When the caller says…     | Gemini calls…          | Which hits…                                |
| ------------------------- | ---------------------- | ------------------------------------------ |
| "कल शाम को टाइम है?"      | `check_availability`   | `GET /agent/.../availability`              |
| "हाँ, 6 बजे book कर दो"   | `book_appointment`     | `POST /agent/.../appointments`             |
| "मेरा appointment कब है?" | `find_my_appointments` | `GET /agent/.../appointments?phone=`       |
| "cancel कर दो"            | `cancel_appointment`   | `POST /agent/.../appointments/{id}/cancel` |
| "बस, धन्यवाद"             | `end_call`             | _(ends the call)_                          |

**Why this matters:** an LLM can misunderstand, but it can't double-book, book a closed day, or invent a free slot, because the Java backend checks every request. The voice layer stays swappable; the business rules live in one tested place.

### A call, step by step

```mermaid
sequenceDiagram
    participant C as 🧑 Caller
    participant A as 🤖 Voice Agent
    participant B as ☕ Spring Boot
    participant D as 🐘 PostgreSQL

    A->>B: GET /context (shop, services, hours, today's date)
    A->>C: "नमस्ते, शर्मा क्लीनिक से..."
    C->>A: "कल शाम को टाइम है?"
    A->>B: check_availability(2026-12-21)
    B->>D: working hours − bookings
    B-->>A: [17:30, 18:00]
    A->>C: "साढ़े पाँच या छह बजे?"
    C->>A: "छह, नाम घनश्याम... हाँ"
    A->>B: book_appointment(18:00)
    B->>D: INSERT (exclusion constraint checks overlap)
    B-->>A: 201 BOOKED
    A->>C: "हो गया जी!" + hang up
```

---

## 🛡️ Engineering highlights

<details>
<summary><b>🚫 Double booking is impossible, not just unlikely</b></summary>
<br/>

Two people calling at the **same second** for the same slot is a race condition that Java alone can't stop. So the rule lives in PostgreSQL:

```sql
CONSTRAINT no_double_booking EXCLUDE USING gist (
    business_id WITH =,
    tstzrange(starts_at, ends_at) WITH &&
) WHERE (status = 'BOOKED')
```

Booking is checked twice:

1. **Java:** is this exact time one of the free slots? (clear error message: `SLOT_NOT_AVAILABLE`)
2. **Database:** the exclusion constraint, the safety net for the same-second case (`SLOT_TAKEN`)

Even inserting directly with SQL, bypassing all Java code, gets rejected.

</details>

<details>
<summary><b>📅 A pure, unit-tested availability engine</b></summary>
<br/>

Slot calculation is a pure function (`SlotCalculator`) with no database and no Spring, so it's tested in milliseconds:

- split working days (10–1 and 5–8, typical for Indian clinics)
- appointments must **finish** before closing
- same-day bookings need 30 minutes' notice
- calculated in the **shop's timezone**, not the server's
- times as minutes-of-day to avoid the `LocalTime` midnight-wraparound trap
</details>

<details>
<summary><b>🗣️ Hindi that sounds human</b></summary>
<br/>

The system prompt is written **in Hindi** (the model copies the style of its instructions) with explicit rules:

- short turns, one question at a time
- "खाली है", not "उपलब्ध है"; "बता दीजिए", not "कृपया"
- times spoken naturally: सवा, साढ़े, पौने, डेढ़, ढाई
- English words people actually use: appointment, time, confirm
- male/female verb forms kept consistent with the voice

Phase 0 tested **6 TTS voices** and **STT on simulated 8 kHz phone audio** before writing any product code.

</details>

<details>
<summary><b>☎️ Real call behaviour</b></summary>
<br/>

- **Barge-in:** the caller can interrupt mid-sentence
- **Silence handling:** 8 s → "हैलो?", again → "आवाज़ नहीं आ रही", again → polite goodbye and hang up
- **Clean hang-up:** an `end_call` tool, so the agent ends the call itself
- **Confirmation rules:** "hmm" is never treated as "yes"
- **Read-back:** names are confirmed aloud, since rare names are STT's weak spot
</details>

<details>
<summary><b>🔐 A separate, protected API for the agent</b></summary>
<br/>

`/agent/**` routes require an `X-Agent-Key` header, checked by a servlet filter with a constant-time comparison (`MessageDigest.isEqual`). One `/context` call gives the AI everything: shop details, services with Hindi names, timetable, and **today's date and weekday in Hindi**, so it can work out "कल" and "परसों".

</details>

---

## 🧰 Tech stack

| Layer                 | Tech                                                                                            |
| --------------------- | ----------------------------------------------------------------------------------------------- |
| 🎙️ **Voice pipeline** | Python 3.12, [Pipecat](https://github.com/pipecat-ai/pipecat) 1.x, WebRTC                       |
| 👂 **Speech-to-text** | [Sarvam AI](https://www.sarvam.ai/) `saaras:v4`, built for Indian accents and code-mixed speech |
| 👄 **Text-to-speech** | Sarvam AI `bulbul:v3`, voice _Kavya_                                                            |
| 🧠 **LLM**            | Google Gemini Flash with function calling                                                       |
| ☕ **Backend**        | Java 21, Spring Boot 4, Spring Data JPA, Bean Validation, Flyway                                |
| 🐘 **Database**       | PostgreSQL 16 (exclusion constraints, `TIMESTAMPTZ`)                                            |
| 🧪 **Testing**        | JUnit 5, AssertJ, Postman                                                                       |
| 🐳 **Infra**          | Docker, docker-compose                                                                          |
| 🔜 **Coming**         | Next.js dashboard, WhatsApp Cloud API, Exotel/Twilio telephony                                  |

---

## 📁 Project structure

```
hindi-voice-receptionist/
├── 📄 docs/                    PRD, tech stack, design, features, tasks
├── ☕ receptionist/             Spring Boot booking API
│   └── src/main/
│       ├── java/.../
│       │   ├── business/       shops
│       │   ├── catalog/        services (name, Hindi name, duration, price)
│       │   ├── schedule/       weekly timetable with split shifts
│       │   ├── booking/        availability engine, appointments, customers
│       │   └── agent/          AI-facing API + API-key filter
│       └── resources/db/migration/   Flyway V1–V4
├── 🐍 agent/
│   ├── spikes/phase0/          voice evaluation (TTS voices, STT on phone audio)
│   ├── app/                    text-mode agent (type Hinglish, Gemini books)
│   └── voice/server/           🎙️ the real-time voice agent (Pipecat)
├── 🐳 infra/                   docker-compose (PostgreSQL)
└── 📮 postman/                 API collection
```

---

## 🚀 Run it locally

**You'll need:** Java 21 · Maven · Docker Desktop · Python 3.12 · [uv](https://docs.astral.sh/uv/) · a [Sarvam AI](https://dashboard.sarvam.ai) key · a [Gemini](https://aistudio.google.com) key

### 1️⃣ Database

```bash
cd infra
docker compose up -d          # PostgreSQL on port 5433
```

### 2️⃣ Booking backend

```bash
cd receptionist
mvn spring-boot:run           # API on http://localhost:8080
```

Flyway creates all tables automatically. Then create a business, its services and its working hours (see the Postman collection in `postman/`).

### 3️⃣ Voice agent

```bash
cd agent/voice/server
uv sync
```

Create `agent/voice/server/.env`:

```env
SARVAM_API_KEY=your_sarvam_key
GOOGLE_API_KEY=your_gemini_key
GEMINI_MODEL=gemini-flash-latest
BACKEND_URL=http://localhost:8080
AGENT_API_KEY=dev-agent-key-change-me
BUSINESS_ID=<your business id>
```

```bash
uv run bot.py
```

### 4️⃣ Talk to her 🎉

Open **http://localhost:7860/client**, click **Connect**, allow the mic, and say:

> _"कल शाम को दाँत की जाँच के लिए टाइम है?"_

<details>
<summary>💬 Prefer typing? Run the text-mode agent</summary>

```bash
cd agent/app
python -m venv .venv && .venv\Scripts\activate   # macOS/Linux: source .venv/bin/activate
pip install google-genai requests python-dotenv
python chat.py
```

Type in Hinglish: `kal shaam ko daant ki jaanch ke liye time hai?`

</details>

---

## 🗺️ Roadmap

- [x] **Phase 0 · Voice evaluation:** 6 TTS voices compared; STT tested on 8 kHz phone audio
- [x] **Phase 1 · Booking backend:** businesses, services, split timetables, availability engine, DB-enforced no double booking
- [x] **Phase 2 · Agent API:** protected `/agent/**` routes and one-call context
- [x] **Phase 3 · Text agent:** Hindi prompt, Gemini tools, confirmation rules
- [x] **Phase 4 · Real-time voice:** Pipecat + Sarvam + Gemini, barge-in, silence handling, self hang-up
- [ ] **Phase 5 · WhatsApp confirmations** right after booking
- [ ] **Phase 6 · Owner dashboard:** today's bookings and call transcripts, mobile-first
- [ ] **Phase 7 · User testing:** 20 non-technical Hindi speakers, target ≥ 80% booking completion
- [ ] **Phase 8 · Real phone calls:** Exotel/Twilio, caller ID, pilot with a real shop

---

## 💸 What it costs to run

Designed to run on free tiers during development.

| Per 3-minute call                  | Approx.    |
| ---------------------------------- | ---------- |
| Speech-to-text (₹30/hour of audio) | ~₹1.5      |
| Text-to-speech                     | ~₹1        |
| LLM (Gemini free tier)             | ~₹0        |
| **Total**                          | **≈ ₹2–3** |

Versus **₹10–15k/month** for a human receptionist.

---

## 📚 Docs

|                                     |                                                     |
| ----------------------------------- | --------------------------------------------------- |
| 📋 [PRD](docs/PRD.md)               | Problem, users, goals, metrics, risks               |
| 🧰 [Tech stack](docs/TECH_STACK.md) | Choices and reasoning                               |
| 🏗️ [Design](docs/DESIGN.md)         | Architecture, data model, APIs, Hindi persona guide |
| ✅ [Features](docs/FEATURES.md)     | Prioritised features with acceptance criteria       |
| 🗓️ [Tasks](docs/TASKS.md)           | Phase-by-phase build plan                           |

---

<div align="center">

### Built by **Ghanshyam Mishra**

Full-stack engineer · Java · Spring Boot · React · AI

[![LinkedIn](https://img.shields.io/badge/LinkedIn-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/ghanshyam-mishra-se/)
[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Ghanshyam32)

_If this project made you smile, drop a ⭐. It helps a lot!_

</div>
