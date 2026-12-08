package com.sportflow.gateway.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private static final String SECRET = "SportFlowTestJwtSecretKeyMustBeAtLeast32BytesLong2026";
    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
    private final JwtService jwtService = new JwtService(SECRET);

    @Test
    @DisplayName("Valid token parses subject, role, and email claims")
    void parseAndValidate_ValidToken() {
        String token = Jwts.builder()
                .subject("rami")
                .claim("role", "ADMIN")
                .claim("email", "rami@sportflow.tn")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(key)
                .compact();

        Claims claims = jwtService.parseAndValidate(token);

        assertThat(claims.getSubject()).isEqualTo("rami");
        assertThat(claims.get("role", String.class)).isEqualTo("ADMIN");
        assertThat(claims.get("email", String.class)).isEqualTo("rami@sportflow.tn");
    }

    @Test
    @DisplayName("Expired token is rejected")
    void parseAndValidate_ExpiredToken() {
        String expired = Jwts.builder()
                .subject("rami")
                .issuedAt(new Date(System.currentTimeMillis() - 120_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(key)
                .compact();

        assertThatThrownBy(() -> jwtService.parseAndValidate(expired))
                .isInstanceOf(JwtException.class);
    }

    @Test
    @DisplayName("Token signed with another secret is rejected")
    void parseAndValidate_WrongSignature() {
        SecretKey otherKey = Keys.hmacShaKeyFor("AnotherCompletelyDifferentSecretKey32BytesMin2026".getBytes(StandardCharsets.UTF_8));
        String forged = Jwts.builder()
                .subject("hacker")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(otherKey)
                .compact();

        assertThatThrownBy(() -> jwtService.parseAndValidate(forged))
                .isInstanceOf(JwtException.class);
    }
}
