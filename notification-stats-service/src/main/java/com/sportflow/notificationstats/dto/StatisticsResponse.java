package com.sportflow.notificationstats.dto;

import java.time.Instant;

public record StatisticsResponse(
        long competitionsCreated,
        long registrationsCreated,
        long registrationsRejected,
        long matchesFinished,
        Instant updatedAt
) {}
