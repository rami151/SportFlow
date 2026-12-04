# Competition Service

REST microservice managing sports competitions and athlete registrations. Integrates with Federation license verification (mock in Phase 2, SOAP in Phase 3), Eligibility gRPC verification, and RabbitMQ event publishing.

## Ports & Database
- **HTTP REST & Actuator:** `8084`
- **Database:** PostgreSQL (`competitions_db`, schema managed via Flyway `V1__init_competition_schema.sql`)

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `PORT` | HTTP server port | `8084` |
| `SPRING_PROFILES_ACTIVE` | Active profile (`mock` or `real`) | `mock` (via `spring.profiles.default`) |
| `POSTGRES_HOST` | PostgreSQL hostname | `localhost` |
| `POSTGRES_PORT` | PostgreSQL port | `5432` |
| `POSTGRES_DB` | Database name | `competitions_db` |
| `POSTGRES_USER` | Database user | `postgres` |
| `POSTGRES_PASSWORD` | Database password | `postgres` |
| `RABBITMQ_HOST` | RabbitMQ broker host | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ AMQP port | `5672` |
| `RABBITMQ_DEFAULT_USER` | RabbitMQ username | `guest` |
| `RABBITMQ_DEFAULT_PASS` | RabbitMQ password | `guest` |
| `RABBITMQ_EXCHANGE` | Topic exchange name | `sportflow.events` |
| `ELIGIBILITY_GRPC_HOST` | Eligibility gRPC host | `localhost` |
| `ELIGIBILITY_GRPC_PORT` | Eligibility gRPC port | `9096` |
| `FEDERATION_SOAP_URL` | Federation SOAP endpoint (Phase 3 `real` profile) | `http://localhost:8085/ws` |

## How to Run

### Locally (Maven)
Ensure PostgreSQL (`competitions_db`), RabbitMQ, and `eligibility-service` are running:
```bash
cd competition-service
mvn spring-boot:run
```

### Docker (must use repo root as build context for `../contracts/proto`)
```bash
# From repo root
docker build -t sportflow-competition-service -f competition-service/Dockerfile .
docker run --rm -p 8084:8084 \
  -e POSTGRES_HOST=host.docker.internal \
  -e RABBITMQ_HOST=host.docker.internal \
  -e ELIGIBILITY_GRPC_HOST=host.docker.internal \
  sportflow-competition-service
```

## Endpoints (Prefix `/api`)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/competitions` | List all competitions |
| `POST` | `/api/competitions` | Create competition & emit `competition.created` |
| `GET` | `/api/competitions/{id}` | Get competition details & participant count |
| `PUT` | `/api/competitions/{id}` | Update competition |
| `DELETE` | `/api/competitions/{id}` | Delete competition |
| `POST` | `/api/competitions/{id}/registrations` | Register athlete (Federation check -> Eligibility gRPC -> RabbitMQ events) |
| `GET` | `/api/competitions/{id}/registrations` | List registrations for a competition |
| `GET` | `/api/registrations/{id}` | Get registration by ID |
| `GET` | `/actuator/health` | Service health check |

### Registration Flow (Mock Profile)
1. Validate competition is `OPEN`, no duplicate athlete, and capacity `< maxParticipants`.
2. Persist registration as `PENDING` and publish `registration.created` (`PENDING`).
3. Verify license via `MockFederationClient` (`VALID*` -> valid, `EXPIRED*` -> `REJECTED: LICENSE_EXPIRED`, `UNKNOWN*`/other -> `REJECTED: LICENSE_NOT_FOUND`, skipping gRPC).
4. Call `EligibilityService/CheckEligibility` via gRPC -> `ACCEPTED` or `REJECTED` (publishes `registration.rejected`). If Eligibility is unreachable/times out, retains registration as `PENDING` and returns HTTP `503 Service Unavailable`.

## How to Test
Requires Docker running for the PostgreSQL Testcontainers repository test:
```bash
cd competition-service
mvn clean test
```

## Example Calls

### Create Competition
```bash
COMP_ID=$(curl -s -X POST http://localhost:8084/api/competitions \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Tunis Judo Open 2026",
    "sport": "Judo",
    "location": "Palais des Sports, Tunis",
    "date": "2026-12-15T09:00:00Z",
    "category": "SENIOR",
    "maxParticipants": 32
  }' | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "Created competition: $COMP_ID"
```

### Register Valid Athlete (`ACCEPTED`)
```bash
curl -s -X POST http://localhost:8084/api/competitions/$COMP_ID/registrations \
  -H "Content-Type: application/json" \
  -d '{
    "athleteId": "11111111-1111-1111-1111-111111111111",
    "athleteAge": 24,
    "athleteWeight": 73.0,
    "licenseNumber": "VALID-TUN-2026-001",
    "category": "SENIOR"
  }'
```

### Register Expired License (`REJECTED: LICENSE_EXPIRED`)
```bash
curl -s -X POST http://localhost:8084/api/competitions/$COMP_ID/registrations \
  -H "Content-Type: application/json" \
  -d '{
    "athleteId": "22222222-2222-2222-2222-222222222222",
    "athleteAge": 24,
    "athleteWeight": 73.0,
    "licenseNumber": "EXPIRED-001",
    "category": "SENIOR"
  }'
```
Postman collection: [`docs/postman/competition-service.postman_collection.json`](../docs/postman/competition-service.postman_collection.json)
