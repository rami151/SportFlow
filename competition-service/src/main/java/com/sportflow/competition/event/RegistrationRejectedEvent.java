package com.sportflow.competition.event;

import java.time.Instant;
import java.util.UUID;

public record RegistrationRejectedEvent(
        UUID registrationId,
        UUID athleteId,
        UUID competitionId,
        String reason,
        Instant timestamp
) {}
