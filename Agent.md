# SeatSync — Agent Notes

## Project Overview
**SeatSync** — Real-time event ticket booking platform with distributed seat locking.

## Tech Stack
- **Backend:** Java 17, Spring Boot 3.2, Spring Data JPA, Spring Data Redis, Spring Kafka, Spring AI
- **Database:** PostgreSQL 16
- **Cache/Locking:** Redis 7
- **Messaging:** Apache Kafka (Confluent)
- **Payments:** Razorpay (test mode)
- **Frontend:** Next.js 14 (App Router) + Tailwind CSS
- **Config:** YAML profiles (dev/prod)
- **Containerization:** Docker Compose

## Package Structure
```
com.seatsync
├── config/          # Kafka, Redis, Security configs
├── entity/          # JPA entities
├── repository/      # Spring Data repositories
├── service/         # Business logic
├── controller/      # REST controllers
├── dto/             # Request/Response DTOs
├── exception/       # Custom exceptions + global handler
├── kafka/           # Kafka producers & consumers
├── ai/              # Spring AI chatbot
└── payment/         # Razorpay integration
```

## Key Design Decisions
- Redis TTL-based distributed lock for seat holding (5-min expiry)
- Optimistic locking (@Version) on Seat entity for DB-level concurrency
- Kafka for async booking confirmation notifications
- Spring AI with function calling for event recommendations

## API Base
- Backend: `http://localhost:8080/api/v1`
- Frontend: `http://localhost:3000`

## Frontend Structure
```
frontend/src/app/
├── layout.tsx          # Nav bar + global layout
├── page.tsx            # Event listing (home)
├── globals.css         # Tailwind base styles
├── login/page.tsx      # Login / Register
├── events/[id]/page.tsx # Event detail + seat map
├── booking/[ref]/page.tsx # Booking detail + pay/cancel
├── bookings/page.tsx   # My bookings list
└── chat/page.tsx       # AI event assistant
frontend/src/lib/
└── api.ts              # API client (fetch + JWT auth header)
```

