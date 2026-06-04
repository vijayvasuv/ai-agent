# Voice CX Agent — Late Fee Waiver Pilot

AI customer-support agent using **Google Customer Engagement Suite (CES)**, **Spring Boot** tool APIs, and **Apigee** as the public gateway. The LLM follows instructions and calls four REST tools; responses come only from the backend (no invented account data).

## Live endpoints

| Layer | Base URL |
|-------|----------|
| **Apigee (gateway)** | `https://8.233.217.138.nip.io/v1/cx-tools` |
| **Cloud Run (backend)** | `https://voice-cx-backend-533107633692.us-central1.run.app/v1/cx-tools` |

```bash
curl "https://8.233.217.138.nip.io/v1/cx-tools/customers?phone=%2B15551234567"
# → {"customerId":"cust-001","displayName":"Alice Johnson",...}
```

API index: [https://8.233.217.138.nip.io/v1/cx-tools](https://8.233.217.138.nip.io/v1/cx-tools)

> **Security:** This repo contains **no API keys or secrets**. CES auth uses service-agent tokens; 

## Architecture

```text
User (CES web widget / simulator)
    →  CES (LLM + instructions + OpenAPI tools)
    →  Apigee  (eval: 8.233.217.138.nip.io)
    →  Cloud Run  (Spring Boot)
    →  H2 in-memory demo data
```

## Repository layout

| Path | Purpose |
|------|---------|
| [`backend/voice-cx-backend/`](backend/voice-cx-backend/) | Spring Boot — implements `/v1/cx-tools/*` |
| [`openapi/`](openapi/) | API contract + per-tool YAML for CES import |
| [`cx-agent-studio/`](cx-agent-studio/) | Agent instructions + optional widget test page |

## Demo data

Loaded on startup by [`DemoDataLoader.java`](backend/voice-cx-backend/src/main/java/com/voicecx/config/DemoDataLoader.java) into **H2 in-memory** (resets when the app restarts).

| Phone | Customer | Scenario |
|-------|----------|----------|
| `+15551234567` | Alice (`cust-001`) | Card **4242** — eligible $35 waiver |
| `+15559876543` | Bob (`cust-002`) | Card **9999** — eligible $25 waiver |

## API (implemented in Java)

Controller: [`CxToolsController.java`](backend/voice-cx-backend/src/main/java/com/voicecx/api/CxToolsController.java)

| Tool | Method | Path |
|------|--------|------|
| Customer by phone | `GET` | `/customers?phone={E.164}` |
| List cards | `GET` | `/customers/{customerId}/cards` |
| Waiver eligibility | `GET` | `/customers/{customerId}/cards/{cardId}/late-fee-waiver/eligibility` |
| Apply waiver | `POST` | `/customers/{customerId}/cards/{cardId}/late-fee-waiver` |

OpenAPI: [`openapi/cx-tools-api.yaml`](openapi/cx-tools-api.yaml) · CES tools: [`openapi/tools/`](openapi/tools/) (one operation per file)

## Run locally

```bash
cd backend/voice-cx-backend
mvn spring-boot:run
curl "http://localhost:8080/v1/cx-tools/customers?phone=%2B15551234567"
```

## Deploy backend (Cloud Run)

```bash
cd backend/voice-cx-backend
gcloud run deploy voice-cx-backend --source . --region us-central1 --port 8080 --allow-unauthenticated
```

## CES agent (configured in cloud, not in this repo)

Configured in cloud, not in this repo

## Apigee (pilot)

- Proxy: `cx-tools-v1`, base path `/v1/cx-tools`
- Target: `https://voice-cx-backend-533107633692.us-central1.run.app/v1/cx-tools` (target must include `/v1/cx-tools` because Apigee strips the proxy base path)
- Environment: `eval` on hostname `8.233.217.138.nip.io`

## Tech stack

Spring Boot 3 · Java 17 · JPA · H2 · Google CES · Apigee · Cloud Run


