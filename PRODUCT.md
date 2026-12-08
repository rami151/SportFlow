# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Stack

React + Vite + TypeScript

## Users

Unified operational web workspace serving all four SportFlow user roles defined in `user-service`:
- **ADMIN**: Platform governance, club/coach/athlete oversight, competition administration, notification/event monitoring, and federation license checks.
- **ORGANIZER**: Creating and managing competitions, monitoring participant capacity and registration outcomes, operating live match scoring/simulations, and tracking activity stats.
- **COACH**: Managing club rosters, registering athletes for open competitions, tracking eligibility/license verification results, and viewing live match progress.
- **ATHLETE**: Viewing competitions, registration statuses/rejection reasons, personal athlete profile details, live match histories/scores, and notifications.

## Product Purpose

SportFlow is a sports competition management platform built on a microservices architecture (`api-gateway` plus eight domain services). The web frontend provides a clean, single operational workspace over the platform's REST gateway (`http://localhost:8080`) so administrators, organizers, coaches, and athletes can authenticate, manage clubs, coaches, and athletes, run competition registrations with automated license and eligibility checks, operate and monitor live matches, and inspect event-driven notifications and statistics without using raw `curl`, `grpcurl`, or Postman scripts.

## Positioning

Unlike generic sports brackets or mock SaaS templates, SportFlow's interface exposes real multi-protocol orchestration across REST, SOAP license verification, gRPC eligibility evaluation, and RabbitMQ-backed audit notifications—making asynchronous registration states (`PENDING`, `ACCEPTED`, `REJECTED` with explicit reason codes like `LICENSE_EXPIRED` or `CATEGORY_MISMATCH`), live match timelines, and event statistics transparent in one minimal operational interface.

## Operating Context

- Desktop-first operational console used during club administration, competition setup, registration intake, and live match scoring, while remaining usable on tablets and mobile viewports.
- Connects exclusively through `api-gateway` (`http://localhost:8080`, proxied at `/api` in development) using Bearer JWT authentication issued by `/api/auth/login` and `/api/auth/register`.
- Backend stays untouched for this frontend phase:
  - Live match updates poll `GET /api/live/{competitionId}/history` rather than consuming native gRPC server-streaming (`9097`).
  - Athlete registration adapts `athlete-service` numeric `Long id` values to deterministic `UUID` identifiers in the frontend (with manual UUID entry still supported) so `competition-service` registration contracts remain unchanged.

## Capabilities and Constraints

- **Authentication**: Register (`ADMIN`, `ORGANIZER`, `COACH`, `ATHLETE`), login by username or email, and validate tokens via `/api/auth/**`. Note that downstream microservices do not yet enforce per-role authorization checks independently of gateway JWT validation, so role-based UI views must be treated as UX organization rather than hard backend security.
- **Clubs & Coaches**: Full CRUD for clubs (`name`, `city`, `sport`, `foundedYear >= 1850`, `email`) and club coaches (`firstName`, `lastName`, `specialty`, `email`).
- **Athletes**: Full CRUD with `clubId` filtering, client/server bounds (`age` 6–80, `weight` 20.0–200.0 kg), and display of server-computed `ageCategory` (`JUNIOR`, `SENIOR`, `VETERAN`) and `weightCategory` (`LIGHTWEIGHT`, `MIDDLEWEIGHT`, `HEAVYWEIGHT`).
- **Competitions & Registrations**: Competition CRUD (`OPEN`, `CLOSED`, `FINISHED`, `maxParticipants`, `currentParticipants`) and athlete registration with inline rule hints and explicit rendering of `PENDING`, `ACCEPTED`, `REJECTED`, and `503 Service Unavailable` (`ELIGIBILITY_SERVICE_UNAVAILABLE`) outcomes.
- **Live Match Center**: Start match, update scores, end match, trigger async simulation (`POST /api/live/{competitionId}/simulate`), and view chronological event timelines (`START`, `SCORE_UPDATE`, `END`).
- **Notifications & Statistics**: Paginated, type-filtered notifications (`COMPETITION_CREATED`, `REGISTRATION_CREATED`, `REGISTRATION_REJECTED`, `MATCH_FINISHED`), mark-as-read (`PATCH`), and global aggregated counters (`GET /api/stats`).
- **Constraints**: Minimalistic, professional, functional UI (Operate mode); zero backend modifications; no unverified/fabricated customer claims or decorative clutter.

## Evidence on Hand

- Verified architecture and contracts in [README.md](./README.md), [api-gateway/src/main/resources/application.yml](./api-gateway/src/main/resources/application.yml), service READMEs, `contracts/proto/*.proto`, `contracts/wsdl/federation.wsdl`, `contracts/events/events.md`, `docker-compose.yml`, and `docs/postman/*.json`.
- Seeded federation licenses in [federation-service/src/main/resources/data.sql](./federation-service/src/main/resources/data.sql): valid `LIC-1001`, `LIC-1002`; expired `EXPIRED-2001`, `EXPIRED-2002`.
- No existing UI code, logo files, or brand assets exist in the repository yet.

## Product Principles

1. **Task clarity over decoration**: Every screen prioritizes legible tables, clear status badges, explicit action buttons, and inline validation over decorative chrome.
2. **Make multi-service state transparent**: Surface registration verification steps, exact rejection reasons, and `503` fallback states plainly instead of hiding backend complexity behind vague spinners.
3. **Role-focused defaults without dead ends**: Adapt navigation and default views to `ADMIN`, `ORGANIZER`, `COACH`, or `ATHLETE` while keeping cross-role operational flows verifiable.
4. **Resilient contract boundaries**: Normalize backend quirks (numeric vs UUID athlete IDs, plain-text `simulate` response, paginated Spring `Page<T>`, REST polling for live streams) cleanly in one typed API layer.
