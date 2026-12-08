package com.sportflow.gateway.security;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Validates JWT Bearer tokens for protected API routes and propagates verified user identity headers.
 */
@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationGlobalFilter.class);

    public static final String HEADER_AUTH_USER = "X-Auth-User";
    public static final String HEADER_AUTH_ROLE = "X-Auth-Role";
    public static final String HEADER_AUTH_EMAIL = "X-Auth-Email";

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtService jwtService;
    private final ObjectMapper objectMapper;
    private final boolean jwtEnabled;

    public JwtAuthenticationGlobalFilter(JwtService jwtService,
                                         ObjectMapper objectMapper,
                                         @Value("${jwt.enabled:true}") boolean jwtEnabled) {
        this.jwtService = jwtService;
        this.objectMapper = objectMapper;
        this.jwtEnabled = jwtEnabled;
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // Always strip caller-supplied identity headers to prevent spoofing downstream services.
        ServerHttpRequest sanitizedRequest = request.mutate()
                .headers(headers -> {
                    headers.remove(HEADER_AUTH_USER);
                    headers.remove(HEADER_AUTH_ROLE);
                    headers.remove(HEADER_AUTH_EMAIL);
                })
                .build();

        if (!jwtEnabled || isPublicRequest(request)) {
            return chain.filter(exchange.mutate().request(sanitizedRequest).build());
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            log.warn("Missing or malformed Authorization header on {} {}",
                    request.getMethod(), request.getURI().getPath());
            return unauthorized(exchange, "Missing or invalid Authorization Bearer token");
        }

        String token = authHeader.substring(BEARER_PREFIX.length()).trim();
        if (token.isEmpty()) {
            return unauthorized(exchange, "Empty Bearer token");
        }

        Claims claims;
        try {
            claims = jwtService.parseAndValidate(token);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT validation failed on {} {}: {}",
                    request.getMethod(), request.getURI().getPath(), ex.getMessage());
            return unauthorized(exchange, "Invalid or expired JWT token");
        }

        ServerHttpRequest authenticatedRequest = sanitizedRequest.mutate()
                .headers(headers -> {
                    if (claims.getSubject() != null) {
                        headers.set(HEADER_AUTH_USER, claims.getSubject());
                    }
                    String role = claims.get("role", String.class);
                    if (role != null) {
                        headers.set(HEADER_AUTH_ROLE, role);
                    }
                    String email = claims.get("email", String.class);
                    if (email != null) {
                        headers.set(HEADER_AUTH_EMAIL, email);
                    }
                })
                .build();

        return chain.filter(exchange.mutate().request(authenticatedRequest).build());
    }

    private boolean isPublicRequest(ServerHttpRequest request) {
        if (request.getMethod() == HttpMethod.OPTIONS) {
            return true;
        }
        String path = request.getURI().getPath();
        if (path.startsWith("/api/auth/") || path.equals("/api/auth") || path.startsWith("/actuator/")) {
            return true;
        }
        return request.getMethod() == HttpMethod.GET && path.startsWith("/ws/");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = Map.of(
                "timestamp", Instant.now().toString(),
                "status", HttpStatus.UNAUTHORIZED.value(),
                "message", message,
                "details", List.of()
        );

        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (JsonProcessingException e) {
            bytes = ("{\"status\":401,\"message\":\"" + message + "\"}").getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }
}
