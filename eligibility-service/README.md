# Eligibility Service

Stateless gRPC microservice evaluating athlete eligibility rules for SportFlow competitions.

## Ports
- **gRPC Server:** `9096` (reflection enabled)
- **HTTP (Actuator Health / Info):** `8086`

## Environment Variables

| Variable | Description | Default |
|---|---|---|
| `PORT` | HTTP Actuator port | `8086` |
| `GRPC_PORT` | gRPC server port | `9096` |

Configurable rule thresholds in `src/main/resources/application.yml` (`eligibility.rules.*`):
- `min-age`: `6`, `max-age`: `80`
- `min-weight`: `20.0`, `max-weight`: `200.0`
- `junior-max-age`: `17`, `senior-min-age`: `18`, `senior-max-age`: `35`, `veteran-min-age`: `36`

## How to Run

### Locally (Maven)
```bash
cd eligibility-service
mvn spring-boot:run
```

### Docker (must use repo root as build context for `../contracts/proto`)
```bash
# From repo root
docker build -t sportflow-eligibility-service -f eligibility-service/Dockerfile .
docker run --rm -p 8086:8086 -p 9096:9096 sportflow-eligibility-service
```

## Endpoints & RPCs

### gRPC (`contracts/proto/eligibility.proto`)
- Service: `sportflow.eligibility.EligibilityService`
- RPC: `CheckEligibility(EligibilityRequest) returns (EligibilityResponse)`
- Returned reasons:
  - `OK` (`eligible: true`)
  - `LICENSE_INVALID` (blank/missing license format)
  - `AGE_OUT_OF_RANGE` (outside `[6, 80]`)
  - `WEIGHT_OUT_OF_RANGE` (outside `[20.0, 200.0]` kg)
  - `CATEGORY_MISMATCH` (unknown category or age incompatible with `JUNIOR < 18`, `SENIOR 18-35`, `VETERAN > 35`; supports `*_LIGHTWEIGHT`, `*_MIDDLEWEIGHT`, `*_HEAVYWEIGHT` variants)

### HTTP Actuator
- `GET /actuator/health`
- `GET /actuator/info`

## How to Test
```bash
cd eligibility-service
mvn clean test
```

## Example Calls

### Health Check
```bash
curl -s http://localhost:8086/actuator/health
```

### gRPC Reflection & CheckEligibility (`grpcurl`)
```bash
grpcurl -plaintext localhost:9096 list

grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 25,
  "athlete_weight": 73.5,
  "license_number": "VALID-TUN-001",
  "category": "SENIOR"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```
See [`docs/grpcurl.md`](../docs/grpcurl.md) for all valid and failing test payloads.
