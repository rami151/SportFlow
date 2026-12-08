package com.sportflow.club.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record ClubRequest(
        @NotBlank(message = "Club name is required")
        String name,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Sport is required")
        String sport,

        @Min(value = 1850, message = "Founded year must be valid")
        Integer foundedYear,

        @Email(message = "Email must be valid")
        String email
) {}
