# ROUTE-X — Intelligent Payment Traffic Router & Reliability Platform

ROUTE-X is a high-throughput payment traffic routing and reliability engine built with **Java 17**, **Spring Boot 3**, **PostgreSQL**, **Redis**, and **Docker**. It dynamically selects optimal upstream payment providers using live success rates, EWMA latency, availability, and configurable routing weights, with a target routing decision overhead below **15 ms**.

## Key Features

- **Multiple Routing Strategies:**
  - `INTELLIGENT` — Composite score combining rolling success rate, normalized latency, and configured weight.
  - `WEIGHTED` — Smooth weighted selection proportional to provider traffic weights.
  - `ROUND_ROBIN` — Lock-free atomic round-robin rotation across healthy providers.
  - `LATENCY_BASED` — Picks the healthy provider with the lowest exponentially weighted moving average (EWMA) latency.
- **Fault Tolerance & Automatic Failover:** Per-provider thread-safe circuit breakers (`CLOSED`, `OPEN`, `HALF_OPEN`), jittered exponential-backoff retries, and automatic failover to the next highest-ranked healthy provider.
- **Health Checks:** Scheduled asynchronous health probes update provider availability status and feed recovery metrics.
- **Idempotency & Attempt Tracking:** Stores `Idempotency-Key` payloads with `SHA-256` verification and records every `ProviderAttempt` (`latencyMs`, `attemptNumber`, `success`, `errorMessage`) in PostgreSQL.
- **Redis Rate Limiting:** Enforces per-client atomic token-bucket rate limiting via a Lua script (`X-RateLimit-Remaining`).
- **Low-Overhead Benchmarking:** Includes a k6 load test (`load-test/routex-load-test.js`) targeting **5,000+ requests/sec** and verifying `routingOverheadMs < 15 ms` at p95.

## Architecture Overview

```text
Incoming Payment Request (Idempotency-Key)
       │
       ▼
RateLimitFilter (Redis Lua Token Bucket)
       │
       ▼
RoutingController ──► RoutingOrchestratorService
                             │
                             ├──► IdempotencyService (PostgreSQL + SHA-256)
                             ├──► ProviderMetricsTracker (Sliding Window + EWMA Latency)
                             ├──► RoutingStrategy (INTELLIGENT | WEIGHTED | ROUND_ROBIN | LATENCY_BASED)
                             ├──► ProviderCircuitBreaker (Per-Provider State Machine)
                             ├──► ExponentialBackoffRetry (Jittered Backoff)
                             └──► ProviderAttempt Persistence + Automatic Failover
```

## Tech Stack

- **Language & Framework:** Java 17, Spring Boot 3.3.4, Spring Data JPA, Spring Data Redis
- **Database & Migrations:** PostgreSQL 16, Flyway
- **Observability:** Spring Actuator, Prometheus metrics, Springdoc OpenAPI (Swagger UI)
- **Containerization & Testing:** Docker, Docker Compose, JUnit 5, Mockito, k6

## Quick Start

### 1. Start with Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

Services started:
- **ROUTE-X API:** `http://localhost:8081`
- **Swagger UI:** `http://localhost:8081/swagger-ui.html`
- **Actuator Health:** `http://localhost:8081/actuator/health`
- **PostgreSQL:** `localhost:5432`
- **Redis:** `localhost:6379`

### 2. Run Locally

```bash
docker compose up -d postgres redis
mvn spring-boot:run
```

### 3. Run Unit Tests

```bash
mvn test
```

## Seeded Payment Providers

On initial startup, Flyway seeds three simulated Indian PSPs:
- `RAZORPAY` (weight `50`, base latency `45 ms`)
- `CASHFREE` (weight `30`, base latency `60 ms`)
- `PAYU` (weight `20`, base latency `75 ms`)

## Core API Endpoints

| Method | Endpoint | Header | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/route/payments` | `Idempotency-Key` | Route a payment with retries & failover |
| `GET` | `/api/v1/route/transactions/{txId}/attempts` | — | List all provider attempts for a transaction |
| `GET` | `/api/v1/providers` | — | List providers with weights, health & circuit state |
| `POST` | `/api/v1/providers` | — | Register a new upstream payment provider |
| `PATCH` | `/api/v1/providers/{code}/weight` | — | Dynamically update routing weight |
| `GET` | `/api/v1/metrics/routing` | — | View live success rates, EWMA latencies & circuit states |

## Sample Request

```bash
curl -s -X POST http://localhost:8081/api/v1/route/payments \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: rtx-001" \
  -d '{
    "amount": 1499.00,
    "currency": "INR",
    "paymentMethod": "UPI",
    "strategy": "INTELLIGENT"
  }'
```

## Load Testing

```bash
k6 run load-test/routex-load-test.js
```

## Author

**Sanatan Sharma** — [GitHub](https://github.com/sanatan0x9) · [LinkedIn](https://www.linkedin.com/in/sanatan-sharma-20171434b)
