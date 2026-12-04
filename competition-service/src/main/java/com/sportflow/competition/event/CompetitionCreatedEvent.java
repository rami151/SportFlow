package com.sportflow.competition.event;

import java.time.Instant;
import java.util.UUID;

public record CompetitionCreatedEvent(
        UUID competitionId,
        String name,
        Instant date,
        Instant timestamp
) {}
