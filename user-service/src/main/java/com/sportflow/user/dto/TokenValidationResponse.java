package com.sportflow.user.dto;

public record TokenValidationResponse(
        boolean valid,
        String username,
        String role
) {}
