---
version: 1
slug: "frontend-src-app-tsx"
primary_target: "frontend/src/App.tsx"
related_targets: ["frontend/src/pages/OverviewPage.tsx","frontend/src/pages/CompetitionsPage.tsx","frontend/src/pages/CompetitionDetailPage.tsx","frontend/src/pages/LiveMatchPage.tsx","frontend/src/pages/ClubsPage.tsx","frontend/src/pages/AthletesPage.tsx","frontend/src/pages/NotificationsPage.tsx"]
---

# Surface Brief — SportFlow Operational Workspace

- **Mode:** Operate
- **Scope:** Full React + Vite + TypeScript operational web workspace (`frontend/`) routed through `api-gateway` (`http://localhost:8080`).
- **Audience & Job:** Authenticated `ADMIN`, `ORGANIZER`, `COACH`, and `ATHLETE` users managing clubs, coaches, athletes, competitions, registrations (Federation SOAP + Eligibility gRPC), live match scoring (2s REST polling), and RabbitMQ notifications/statistics.
- **Constraints:** Keep backend completely untouched; adapt `athlete-service` Long IDs to deterministic UUIDs for registrations; handle `202` plain-text simulate response and `503 -> PENDING` registration fallback cleanly.

## Direction contract

- **THESIS:** SportFlow operates like an official Swiss Olympic Timing Ledger rather than a generic rounded SaaS admin template—exposing multi-service verification gates and live scoring in calm, high-contrast hairline tables.
- **OWN-WORLD:** Daylight chalk ground (`#F7F8F7`), mineral graphite sidebar rail (`#ECEFED`) with solid charcoal active selection (`#111615`), crisp white data sheets (`#FFFFFF`) anchored by `2px solid #111615` top ledger rules, `1px #D5DBD7` dividers, sharp `3px–4px` corners, `Public Sans` workhorse typography with `tabular-nums`, and one vermilion timing accent (`#C83E2B`) reserved for primary CTAs and live indicators.
- **STORY:** Authenticated operators land directly on live counters, active competitions, and recent verification/match events; every registration and match transition shows exact backend status and failure reasons without ambiguity.
- **FIRST VIEWPORT:** Left `228px` graphite rail with solid charcoal active link and vermilion status dot; `64px` top header with page title and primary vermilion action button (`New Competition`); 4-column hairline stats strip anchored by a `2px` ink rule; two-column workspace with the Open Competitions Ledger (`12 / 32` tabular capacity, `OPEN`/`CLOSED` tags) on the left and the Verification & Live Match Log rail on the right.
- **FORM:** Swiss Olympic Timing Ledger, position 1 (chosen pick from direction roll), `seed:fa7e45c05b3f632e`.
- **FINISH:** unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance
