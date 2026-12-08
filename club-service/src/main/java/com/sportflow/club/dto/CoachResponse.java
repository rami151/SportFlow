package com.sportflow.club.dto;

import java.time.Instant;

public record CoachResponse(
        Long id,
        String firstName,
        String lastName,
        String specialty,
        String email,
        Long clubId,
        String clubName,
        Instant createdAt
) {}
