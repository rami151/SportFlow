package com.sportflow.athlete.dto;

import com.sportflow.athlete.entity.AgeCategory;
import com.sportflow.athlete.entity.WeightCategory;
import java.time.Instant;

public record AthleteResponse(
        Long id,
        String firstName,
        String lastName,
        int age,
        double weight,
        String licenseNumber,
        Long clubId,
        AgeCategory ageCategory,
        WeightCategory weightCategory,
        Instant createdAt
) {}
