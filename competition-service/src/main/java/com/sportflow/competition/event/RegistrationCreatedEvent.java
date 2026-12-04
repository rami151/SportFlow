package com.sportflow.competition.event;

import java.time.Instant;
import java.util.UUID;

public record RegistrationCreatedEvent(
        UUID registrationId,
        UUID athleteId,
        UUID competitionId,
        String status,
        Instant timestamp
) {}
