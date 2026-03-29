# 🎟️ SeatSync

**Real-time event ticket booking platform with distributed seat locking**

Built with Java 17, Spring Boot 3.2, Redis, Kafka, Razorpay, and Spring AI.

---

## Architecture

```
┌──────────────┐     ┌─────────────────────────────────────────────┐
│  Next.js UI  │────▶│            Spring Boot REST API             │
│  (port 3000) │     │              (port 8080)                    │
└──────────────┘     │                                             │
                     │  ┌───────────┐  ┌───────────┐  ┌────────┐  │
                     │  │  Auth/JWT │  │  Booking  │  │ Events │  │
                     │  └───────────┘  └─────┬─────┘  └────────┘  │
                     │                       │                     │
                     │         ┌─────────────┼─────────────┐       │
                     │         ▼             ▼             ▼       │
                     │  ┌───────────┐ ┌───────────┐ ┌──────────┐  │
                     │  │   Redis   │ │ PostgreSQL│ │  Kafka   │  │
                     │  │  (Locks)  │ │   (Data)  │ │ (Events) │  │
                     │  └───────────┘ └───────────┘ └──────────┘  │
                     │                                             │
                     │  ┌───────────┐  ┌───────────┐              │
                     │  │ Razorpay  │  │ Spring AI │              │
                     │  │ (Payment) │  │ (ChatBot) │              │
                     │  └───────────┘  └───────────┘              │
                     └─────────────────────────────────────────────┘
```

## Key Features

- **Concurrent Seat Booking** — Redis distributed locks + DB optimistic locking
- **Real-time Seat Map** — Live seat availability with row/category grouping
- **Payment Integration** — Razorpay test mode (create order → verify signature)
- **Event-Driven Notifications** — Kafka topics for booking confirmed/cancelled/failed
- **AI Recommendations** — Spring AI chatbot suggests events based on user preferences
- **JWT Authentication** — Stateless auth with BCrypt password hashing
- **Scheduled Cleanup** — Auto-expires stale PENDING bookings every minute
- **YAML Profiles** — Separate dev/prod configurations

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.5 |
| Database | PostgreSQL 16 |
| Cache/Locking | Redis 7 |
| Messaging | Apache Kafka |
| Payments | Razorpay Java SDK |
| AI | Spring AI (OpenAI/Groq) |
| Auth | JWT (jjwt 0.12.5) |
| API Docs | SpringDoc OpenAPI (Swagger) |
| Frontend | Next.js + Tailwind CSS |
| Containers | Docker Compose |

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker Desktop

### 1. Start infrastructure
```bash
docker-compose up -d
```
This starts PostgreSQL, Redis, Kafka, and Zookeeper.

### 2. Run the backend
```bash
mvn spring-boot:run -s .mvn/settings.xml
```
- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/api/v1/swagger-ui.html

### 3. Run the frontend
```bash
cd frontend
npm install
npm run dev
```
- UI: http://localhost:3000

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register new user |
| POST | `/api/v1/auth/login` | Login → JWT token |

### Events (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/events` | Search events (paginated) |
| GET | `/api/v1/events/{id}` | Event details |
| GET | `/api/v1/events/{id}/seats` | Seat map |
| POST | `/api/v1/events` | Create event (admin) |

### Bookings (authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/bookings/hold` | Hold seats (5-min lock) |
| POST | `/api/v1/bookings/confirm` | Confirm after payment |
| GET | `/api/v1/bookings/{ref}` | Booking details |
| GET | `/api/v1/bookings/user/{id}` | User's bookings |
| DELETE | `/api/v1/bookings/{ref}` | Cancel booking |

### Payments (authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/payments/create-order` | Create Razorpay order |
| POST | `/api/v1/payments/verify` | Verify payment |

### AI (authenticated)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/ai/recommend` | AI event suggestions |

## Booking Flow

```
User selects seats
       │
       ▼
POST /bookings/hold ──▶ Redis Lock (5-min TTL)
       │                       +
       │                 DB: AVAILABLE → LOCKED
       ▼
POST /payments/create-order ──▶ Razorpay Order
       │
       ▼
User pays via Razorpay Checkout
       │
       ▼
POST /payments/verify ──▶ Signature Check
       │                       +
       │                 DB: LOCKED → BOOKED
       │                       +
       │                 Kafka: booking.confirmed
       ▼
  Booking Confirmed ──▶ Notification saved
```

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `RAZORPAY_KEY_ID` | `rzp_test_placeholder` | Razorpay test key |
| `RAZORPAY_KEY_SECRET` | `placeholder_secret` | Razorpay test secret |
| `OPENAI_API_KEY` | `sk-placeholder` | OpenAI/Groq API key |
| `OPENAI_BASE_URL` | `https://api.openai.com` | AI API base URL |
| `AI_MODEL` | `gpt-3.5-turbo` | AI model name |
| `JWT_SECRET` | (dev default) | JWT signing key (Base64) |

## License

MIT
