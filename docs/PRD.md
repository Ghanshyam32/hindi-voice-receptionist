# PRD — Hindi AI Receptionist (working name)

## 1. Problem
Small Indian businesses (clinics, salons, gyms, tutors, repair shops) miss calls all day. The owner is busy with a customer, the phone rings, and the booking goes to the shop down the road. Hiring a receptionist costs ₹10–15k/month, which most of them can't afford.

Their customers mostly speak everyday Hindi, many aren't comfortable with apps or online booking forms, and they prefer to just **call**.

## 2. Solution
A voice agent that picks up the shop's calls, talks like a polite local receptionist in natural Hindi, answers basic questions, and books, checks or cancels appointments. The customer gets a WhatsApp confirmation, and the owner sees every booking on a simple dashboard.

## 3. Users
| User | Who | What they want |
|---|---|---|
| **Caller** | Shop's customer. Any age, Hindi-speaking, often not tech-savvy, calling from a noisy place | Book quickly, feel understood, no confusing "press 1" menus |
| **Owner** | Shop/clinic owner or manager, uses WhatsApp daily, little else | Never miss a booking, see today's appointments on the phone, zero setup pain |
| **Admin (us)** | Builder/operator | Onboard a business in <15 min, debug bad calls from transcripts |

## 4. Goals (MVP)
1. Hold a natural Hindi conversation that most callers complete without confusion.
2. Book, check and cancel appointments correctly, with no double-bookings.
3. Send a WhatsApp confirmation after every booking.
4. Show bookings and call logs on an owner dashboard.
5. Keep total cost under ~₹500 until the first paying customer.

## 5. Non-goals (MVP)
- Payments, invoices, inventory
- Languages other than Hindi (Hinglish is in scope; English-only callers get a basic fallback)
- Outbound calling or marketing campaigns
- Multiple agents/personas per business
- Mobile app (the dashboard is a responsive web page)

## 6. User stories
**Caller**
- As a caller, I can ask "कल शाम को टाइम है क्या?" and hear the real free slots.
- As a caller, I can book by giving my name and preferred time, and the agent reads it back for me to confirm.
- As a caller, I can ask about timings, prices, address and services.
- As a caller, I can cancel or check my existing appointment.
- As a caller, I can interrupt the agent mid-sentence and it stops and listens.
- As a caller, if the agent can't help, I'm transferred to the owner (phase 2), or told the owner will call back.

**Owner**
- As an owner, I get every booking on the dashboard and (optionally) a WhatsApp alert.
- As an owner, I can set business hours, services, durations, prices and holidays.
- As an owner, I can read the transcript of any call.
- As an owner, I can block a time slot (lunch, personal work).

## 7. Conversation principles (non-negotiable)
- **Sound like a person:** short sentences, one question at a time, everyday Hindi with common English words (appointment, time, number).
- **Fast:** reply starts within ~1.5 s; filler lines ("जी, एक सेकंड देख लेती हूँ…") during lookups.
- **Interruptible:** stops talking when the caller speaks.
- **Always confirm** name, date and time out loud before booking.
- **Honest:** never claims to be human. If asked, it says it is the shop's assistant.
- **Graceful failure:** after 2 misunderstandings, offer the owner callback or transfer.

## 8. Success metrics
| Metric | MVP target |
|---|---|
| Booking completion in the user test (20 non-tech callers) | ≥ 80% |
| Callers who said it felt "normal/easy" | ≥ 70% |
| Response latency (end of caller speech → agent audio), p50 | ≤ 1.5 s |
| Wrong bookings (wrong time/name saved) | 0 in test set |
| Double bookings | 0 (enforced by DB) |
| AI cost per 3-min call | ≤ ₹3 |

## 9. Constraints
- Budget: a few hundred rupees until a business pays. Free tiers wherever possible.
- One developer, part-time (evenings/weekends).
- Phone audio quality (8 kHz, noisy), varied regional accents.

## 10. Release phases
| Phase | Deliverable | Who uses it |
|---|---|---|
| **Alpha** | Browser voice demo + dashboard + WhatsApp (test number) | Me, family, friends |
| **Beta** | Real phone number (Exotel/Twilio trial) for 1 pilot shop | One friendly local business |
| **v1** | Multi-business onboarding, paid plan | First paying customers |

## 11. Risks
| Risk | Mitigation |
|---|---|
| STT mishears names/numbers on phone audio | Read-back confirmation; use caller ID for phone number |
| Latency feels robotic | Streaming STT/TTS, sentence-level TTS, fast LLM, short prompt |
| LLM books wrong date ("parso", "agle somvar") | Inject today's date/weekday; backend validates; read-back |
| Free tiers change or run out | Keep providers swappable behind interfaces |
| Telephony cost | Postpone until a pilot customer exists; pass cost to customer |
| Callers feel tricked | Honesty rule; natural but not deceptive |
