package com.sportflow.user.dto;

import com.sportflow.user.entity.Role;

public record AuthResponse(
        String token,
        String tokenType,
        String username,
        String email,
        Role role
) {
    public AuthResponse(String token, String username, String email, Role role) {
        this(token, "Bearer", username, email, role);
    }
}
