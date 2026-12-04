# SportFlow gRPC Testing Guide (`grpcurl`)

Both `eligibility-service` (`9096`) and `live-service` (`9097`) run with gRPC server reflection enabled, so `grpcurl` works without passing `-proto` flags.

---

## 1. Eligibility Service (`localhost:9096`)

### List Services & Describe Contract
```bash
grpcurl -plaintext localhost:9096 list
grpcurl -plaintext localhost:9096 describe sportflow.eligibility.EligibilityService
```

### Valid Request (`eligible: true, reason: "OK"`)
```bash
grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 25,
  "athlete_weight": 73.5,
  "license_number": "VALID-TUN-001",
  "category": "SENIOR"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```

### Invalid — Blank License (`LICENSE_INVALID`)
```bash
grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 25,
  "athlete_weight": 73.5,
  "license_number": "   ",
  "category": "SENIOR"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```

### Invalid — Age Out of Range (`AGE_OUT_OF_RANGE`)
```bash
grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 85,
  "athlete_weight": 73.5,
  "license_number": "VALID-TUN-001",
  "category": "VETERAN"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```

### Invalid — Weight Out of Range (`WEIGHT_OUT_OF_RANGE`)
```bash
grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 25,
  "athlete_weight": 15.0,
  "license_number": "VALID-TUN-001",
  "category": "SENIOR"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```

### Invalid — Category Mismatch (`CATEGORY_MISMATCH`)
```bash
grpcurl -plaintext -d '{
  "athlete_id": "11111111-1111-1111-1111-111111111111",
  "competition_id": "22222222-2222-2222-2222-222222222222",
  "athlete_age": 16,
  "athlete_weight": 60.0,
  "license_number": "VALID-TUN-001",
  "category": "SENIOR"
}' localhost:9096 sportflow.eligibility.EligibilityService/CheckEligibility
```

---

## 2. Live Competition Service (`localhost:9097`)

### List Services & Describe Contract
```bash
grpcurl -plaintext localhost:9097 list
grpcurl -plaintext localhost:9097 describe sportflow.live.LiveCompetitionService
```

### Subscribe to Live Match Stream (Server-Streaming)
Run this in Terminal 1:
```bash
grpcurl -plaintext -d '{"competition_id": "comp-1"}' \
  localhost:9097 sportflow.live.LiveCompetitionService/Subscribe
```

Then produce events from Terminal 2 (`live-service` HTTP `8087`):
```bash
# Start match
curl -s -X POST http://localhost:8087/api/live/comp-1/start \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur"}'

# Update score
curl -s -X POST http://localhost:8087/api/live/comp-1/score \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur", "scoreA": 1, "scoreB": 0}'

# End match (completes all active gRPC streams + emits match.finished on RabbitMQ)
curl -s -X POST http://localhost:8087/api/live/comp-1/end \
  -H "Content-Type: application/json" \
  -d '{"athleteA": "Malek Jaziri", "athleteB": "Ons Jabeur", "scoreA": 2, "scoreB": 0}'
```

### Auto-Simulator Subscription
Start `live-service` with `-Dspring-boot.run.profiles=simulator`, or trigger on demand:
```bash
# Subscribe to sim-comp-001
grpcurl -plaintext -d '{"competition_id": "sim-comp-001"}' \
  localhost:9097 sportflow.live.LiveCompetitionService/Subscribe

# Or trigger an on-demand simulation on any competition ID
curl -s -X POST "http://localhost:8087/api/live/comp-sim-100/simulate?athleteA=Alice&athleteB=Bob"
```
