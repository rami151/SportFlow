package com.sportflow.live.event;

import java.time.Instant;

public record MatchFinishedEvent(
        String competitionId,
        int scoreA,
        int scoreB,
        String winner,
        Instant timestamp
) {}
