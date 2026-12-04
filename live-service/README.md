# Live Service

Real-time competition scoring and gRPC server-streaming microservice. Persists live match events in PostgreSQL (`live_db`), streams updates to concurrent subscribers, and publishes `match.finished` to RabbitMQ when a match ends.

## Ports & Database
- **HTTP REST & Actuator:** `8087`
- **gRPC Server (Server-Streaming):** `9097` (reflection enabled)
- **Database:** PostgreSQL (`live_db`, schema managed via Flyway `V1__init_live_schema.sql`)

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `PORT` | HTTP server port | `8087` |
| `GRPC_PORT` | gRPC server port | `9097` |
| `POSTGRES_HOST` | PostgreSQL hostname | `localhost` |
| `POSTGRES_PORT` | PostgreSQL port | `5432` |
| `POSTGRES_DB` | Database name | `live_db` |
| `POSTGRES_USER` | Database user | `postgres` |
| `POSTGRES_PASSWORD` | Database password | `postgres` |
| `RABBITMQ_HOST` | RabbitMQ broker host | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ AMQP port | `5672` |
| `RABBITMQ_DEFAULT_USER` | RabbitMQ username | `guest` |
| `RABBITMQ_DEFAULT_PASS` | RabbitMQ password | `guest` |
| `RABBITMQ_EXCHANGE` | Topic exchange name | `sportflow.events` |

## How to Run

### Locally (Maven)
```bash
cd live-service
mvn spring-boot:run
```

### With Auto-Simulator Profile
Automatically plays a full match (`START`, score updates every 2s, `END`) on startup (`sim-comp-001`):
```bash
cd live-service
mvn spring-boot:run -Dspring-boot.run.profiles=simulator
```

### Docker (must use repo root as build context for `../contracts/proto`)
```bash
# From repo root
docker build -t sportflow-live-service -f live-service/Dockerfile .
docker run --rm -p 8087:8087 -p 9097:9097 \
  -e POSTGRES_HOST=host.docker.internal \
  -e RABBITMQ_HOST=host.docker.internal \
  sportflow-live-service
```

## Endpoints & RPCs

### gRPC (`contracts/proto/live.proto`)
- Service: `sportflow.live.LiveCompetitionService`
- RPC: `Subscribe(SubscribeRequest) returns (stream LiveEvent)`
  - Replays existing history from `live_db` and streams live events to multiple concurrent subscribers until `END` (or client cancel).

### HTTP REST (Prefix `/api/live`)
| Method | Path | Description |
|---|---|---|
| `POST` | `/api/live/{competitionId}/start` | Emit & persist `START` event |
| `POST` | `/api/live/{competitionId}/score` | Emit & persist `SCORE_UPDATE` event |
| `POST` | `/api/live/{competitionId}/end` | Emit & persist `END` event, close streams, publish `match.finished` |
| `GET` | `/api/live/{competitionId}/history` | Fetch persisted events chronologically |
| `POST` | `/api/live/{competitionId}/simulate` | Trigger async match simulation (`202 Accepted`) |
| `GET` | `/actuator/health` | Service health check |

## How to Test
```bash
cd live-service
mvn clean test
```

## Example Calls

### Subscribe via `grpcurl` (Terminal 1)
```bash
grpcurl -plaintext -d '{"competition_id": "comp-1"}' \
  localhost:9097 sportflow.live.LiveCompetitionService/Subscribe
```
Or run the standalone Java test client (`LiveStreamClient`):
```bash
cd live-service
mvn exec:java -Dexec.mainClass="com.sportflow.live.client.LiveStreamClient" -Dexec.args="localhost 9097 comp-1"
```

### Produce Match Events via REST (Terminal 2)
```bash
curl -s -X POST http://localhost:8087/api/live/comp-1/start \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur"}'

curl -s -X POST http://localhost:8087/api/live/comp-1/score \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur", "scoreA": 1, "scoreB": 0}'

curl -s -X POST http://localhost:8087/api/live/comp-1/end \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur", "scoreA": 2, "scoreB": 0}'
```
See [`docs/grpcurl.md`](../docs/grpcurl.md) and [`docs/postman/live-service.postman_collection.json`](../docs/postman/live-service.postman_collection.json).
