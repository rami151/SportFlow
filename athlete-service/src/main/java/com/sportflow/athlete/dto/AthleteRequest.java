package com.sportflow.athlete.dto;

import jakarta.validation.constraints.*;

public record AthleteRequest(
        @NotBlank(message = "First name is required")
        String firstName,

        @NotBlank(message = "Last name is required")
        String lastName,

        @NotNull(message = "Age is required")
        @Min(value = 6, message = "Age must be at least 6")
        @Max(value = 80, message = "Age must be at most 80")
        Integer age,

        @NotNull(message = "Weight is required")
        @DecimalMin(value = "20.0", message = "Weight must be at least 20.0 kg")
        @DecimalMax(value = "200.0", message = "Weight must be at most 200.0 kg")
        Double weight,

        @NotBlank(message = "License number is required")
        String licenseNumber,

        @NotNull(message = "Club ID is required")
        Long clubId
) {}
