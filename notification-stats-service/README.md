# Notification & Statistics Service

REST microservice and RabbitMQ consumer tracking SportFlow domain events (`competition.*`, `registration.*`, `match.*`) in PostgreSQL (`notifications_stats_db`). Includes idempotent deduplication, atomic counters, and Dead-Letter Queue (`notification.dlq`) recovery.

## Ports & Database
- **HTTP REST & Actuator:** `8088`
- **Database:** PostgreSQL (`notifications_stats_db`, schema managed via Flyway `V1__init_notifications_stats_schema.sql`)
- **RabbitMQ Topology:**
  - Exchange: `sportflow.events` (`topic`, `durable`)
  - Queue: `notification.queue` (`durable`, bindings: `registration.*`, `competition.*`, `match.*`)
  - Dead-Letter Exchange / Queue: `sportflow.dlx` -> `notification.dlq` (`3` retry attempts with exponential backoff)

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `PORT` | HTTP server port | `8088` |
| `POSTGRES_HOST` | PostgreSQL hostname | `localhost` |
| `POSTGRES_PORT` | PostgreSQL port | `5432` |
| `POSTGRES_DB` | Database name | `notifications_stats_db` |
| `POSTGRES_USER` | Database user | `postgres` |
| `POSTGRES_PASSWORD` | Database password | `postgres` |
| `RABBITMQ_HOST` | RabbitMQ broker host | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ AMQP port | `5672` |
| `RABBITMQ_DEFAULT_USER` | RabbitMQ username | `guest` |
| `RABBITMQ_DEFAULT_PASS` | RabbitMQ password | `guest` |
| `RABBITMQ_EXCHANGE` | Topic exchange name | `sportflow.events` |
| `RABBITMQ_QUEUE` | Consumer queue name | `notification.queue` |
| `RABBITMQ_DLX` | Dead-letter exchange name | `sportflow.dlx` |
| `RABBITMQ_DLQ` | Dead-letter queue name | `notification.dlq` |

## How to Run

### Locally (Maven)
Ensure PostgreSQL (`notifications_stats_db`) and RabbitMQ are running:
```bash
cd notification-stats-service
mvn spring-boot:run
```

### Docker (from repo root)
```bash
docker build -t sportflow-notification-stats-service -f notification-stats-service/Dockerfile .
docker run --rm -p 8088:8088 \
  -e POSTGRES_HOST=host.docker.internal \
  -e RABBITMQ_HOST=host.docker.internal \
  sportflow-notification-stats-service
```

## Endpoints (Prefix `/api`)

| Method | Path | Description |
|---|---|---|
| `GET` | `/api/notifications` | Paginated notifications (`?type=COMPETITION_CREATED\|REGISTRATION_CREATED\|REGISTRATION_REJECTED\|MATCH_FINISHED`, `page`, `size`, `sort`) |
| `PATCH` | `/api/notifications/{id}/read` | Mark a notification as `read=true` |
| `GET` | `/api/stats` | Aggregated event counters (`competitionsCreated`, `registrationsCreated`, `registrationsRejected`, `matchesFinished`) |
| `GET` | `/actuator/health` | Service health check |

## How to Test
Requires Docker running for PostgreSQL + RabbitMQ Testcontainers integration tests:
```bash
cd notification-stats-service
mvn clean test
```

## Example Calls

### List All Notifications (Paginated)
```bash
curl -s "http://localhost:8088/api/notifications?page=0&size=20"
```

### Filter by Type
```bash
curl -s "http://localhost:8088/api/notifications?type=REGISTRATION_REJECTED"
```

### Mark Notification as Read
```bash
curl -s -X PATCH "http://localhost:8088/api/notifications/<NOTIFICATION_ID>/read"
```

### Get Statistics
```bash
curl -s "http://localhost:8088/api/stats"
```
Postman collection: [`docs/postman/notification-stats-service.postman_collection.json`](../docs/postman/notification-stats-service.postman_collection.json)
