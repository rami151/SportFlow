package com.sportflow.gateway;

import com.sportflow.gateway.security.JwtAuthenticationGlobalFilter;
import com.sun.net.httpserver.HttpServer;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiGatewayIntegrationTest {

    private static final String TEST_SECRET = "SportFlowGatewayIntegrationTestSecretKey32Bytes2026";
    private static final SecretKey SIGNING_KEY = Keys.hmacShaKeyFor(TEST_SECRET.getBytes(StandardCharsets.UTF_8));

    private static HttpServer mockUpstreamServer;
    private static int mockPort;

    @Autowired
    private WebTestClient webTestClient;

    @BeforeAll
    static void startMockUpstream() throws IOException {
        mockUpstreamServer = HttpServer.create(new InetSocketAddress(0), 0);
        mockUpstreamServer.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String user = safeHeader(exchange.getRequestHeaders().getFirst(JwtAuthenticationGlobalFilter.HEADER_AUTH_USER));
            String role = safeHeader(exchange.getRequestHeaders().getFirst(JwtAuthenticationGlobalFilter.HEADER_AUTH_ROLE));
            String email = safeHeader(exchange.getRequestHeaders().getFirst(JwtAuthenticationGlobalFilter.HEADER_AUTH_EMAIL));

            String payload = String.format(
                    "{\"path\":\"%s\",\"user\":\"%s\",\"role\":\"%s\",\"email\":\"%s\"}",
                    path, user, role, email
            );
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        mockUpstreamServer.start();
        mockPort = mockUpstreamServer.getAddress().getPort();
    }

    @AfterAll
    static void stopMockUpstream() {
        if (mockUpstreamServer != null) {
            mockUpstreamServer.stop(0);
        }
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        String upstreamUrl = "http://localhost:" + mockPort;
        registry.add("USER_SERVICE_URL", () -> upstreamUrl);
        registry.add("CLUB_SERVICE_URL", () -> upstreamUrl);
        registry.add("ATHLETE_SERVICE_URL", () -> upstreamUrl);
        registry.add("COMPETITION_SERVICE_URL", () -> upstreamUrl);
        registry.add("FEDERATION_SERVICE_URL", () -> upstreamUrl);
        registry.add("LIVE_SERVICE_URL", () -> upstreamUrl);
        registry.add("NOTIFICATION_STATS_SERVICE_URL", () -> upstreamUrl);
        registry.add("JWT_SECRET", () -> TEST_SECRET);
    }

    private static String safeHeader(String value) {
        return value != null ? value : "";
    }

    private String validToken(String username, String role, String email) {
        return Jwts.builder()
                .subject(username)
                .claim("role", role)
                .claim("email", email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 300_000))
                .signWith(SIGNING_KEY)
                .compact();
    }

    @Test
    @DisplayName("Public auth route forwards without JWT and strips spoofed X-Auth headers")
    void publicAuthRoute_ForwardsWithoutJwt() {
        webTestClient.post()
                .uri("/api/auth/login")
                .header(JwtAuthenticationGlobalFilter.HEADER_AUTH_USER, "spoofed-user")
                .header(JwtAuthenticationGlobalFilter.HEADER_AUTH_ROLE, "ADMIN")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/auth/login")
                .jsonPath("$.user").isEqualTo("")
                .jsonPath("$.role").isEqualTo("");
    }

    @Test
    @DisplayName("Public GET WSDL route forwards without JWT")
    void publicWsdlRoute_ForwardsWithoutJwt() {
        webTestClient.get()
                .uri("/ws/federation.wsdl")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.path").isEqualTo("/ws/federation.wsdl");
    }

    @Test
    @DisplayName("Protected route without Authorization header returns 401 JSON")
    void protectedRoute_MissingToken_Returns401() {
        webTestClient.get()
                .uri("/api/clubs")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.status").isEqualTo(401)
                .jsonPath("$.message").isNotEmpty();
    }

    @Test
    @DisplayName("Protected route with malformed or expired JWT returns 401")
    void protectedRoute_InvalidToken_Returns401() {
        webTestClient.get()
                .uri("/api/athletes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid.jwt.token")
                .exchange()
                .expectStatus().isUnauthorized()
                .expectBody()
                .jsonPath("$.status").isEqualTo(401);
    }

    @Test
    @DisplayName("Protected route with valid JWT forwards and overwrites X-Auth identity headers")
    void protectedRoute_ValidToken_PropagatesVerifiedClaims() {
        String token = validToken("rami", "ORGANIZER", "rami@sportflow.tn");

        webTestClient.get()
                .uri("/api/competitions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .header(JwtAuthenticationGlobalFilter.HEADER_AUTH_USER, "attacker")
                .header(JwtAuthenticationGlobalFilter.HEADER_AUTH_ROLE, "SUPERUSER")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/competitions")
                .jsonPath("$.user").isEqualTo("rami")
                .jsonPath("$.role").isEqualTo("ORGANIZER")
                .jsonPath("$.email").isEqualTo("rami@sportflow.tn");
    }

    @Test
    @DisplayName("Protected live and stats routes forward cleanly with valid JWT")
    void protectedLiveAndStatsRoutes_WithValidJwt() {
        String token = validToken("dhia", "ATHLETE", "dhia@sportflow.tn");

        webTestClient.get()
                .uri("/api/live/101/history")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/live/101/history");

        webTestClient.get()
                .uri("/api/stats")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.path").isEqualTo("/api/stats");
    }

    @Test
    @DisplayName("Actuator health endpoint responds UP without authentication")
    void actuatorHealth_IsPublicAndUp() {
        webTestClient.get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }
}
