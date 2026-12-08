package com.sportflow.user.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportflow.user.config.SecurityConfig;
import com.sportflow.user.dto.AuthResponse;
import com.sportflow.user.dto.LoginRequest;
import com.sportflow.user.dto.RegisterRequest;
import com.sportflow.user.dto.TokenValidationResponse;
import com.sportflow.user.entity.Role;
import com.sportflow.user.exception.InvalidCredentialsException;
import com.sportflow.user.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AuthService authService;

    @Test
    @DisplayName("POST /api/auth/register returns 201 Created")
    void register() throws Exception {
        RegisterRequest req = new RegisterRequest("rami", "rami@sportflow.tn", "secret123", Role.ORGANIZER);
        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(new AuthResponse("jwt-token", "rami", "rami@sportflow.tn", Role.ORGANIZER));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.role").value("ORGANIZER"));
    }

    @Test
    @DisplayName("POST /api/auth/login returns 200 OK")
    void login() throws Exception {
        LoginRequest req = new LoginRequest("rami", "secret123");
        when(authService.login(any(LoginRequest.class)))
                .thenReturn(new AuthResponse("jwt-token", "rami", "rami@sportflow.tn", Role.ORGANIZER));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test
    @DisplayName("GET /api/auth/validate returns 401 on invalid token")
    void validateInvalid() throws Exception {
        when(authService.validateToken("Bearer bad"))
                .thenThrow(new InvalidCredentialsException("Invalid or expired JWT token"));

        mockMvc.perform(get("/api/auth/validate").header("Authorization", "Bearer bad"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @DisplayName("GET /api/auth/validate returns 200 on valid token")
    void validateValid() throws Exception {
        when(authService.validateToken("Bearer good"))
                .thenReturn(new TokenValidationResponse(true, "rami", "ADMIN"));

        mockMvc.perform(get("/api/auth/validate").header("Authorization", "Bearer good"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.username").value("rami"));
    }
}
