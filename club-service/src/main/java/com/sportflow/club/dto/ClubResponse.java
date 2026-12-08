package com.sportflow.club.dto;

import java.time.Instant;

public record ClubResponse(
        Long id,
        String name,
        String city,
        String sport,
        Integer foundedYear,
        String email,
        Instant createdAt
) {}
