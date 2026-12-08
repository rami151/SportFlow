package com.sportflow.club.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CoachRequest(
        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotBlank(message = "Specialty is required")
        String specialty,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email
) {}
