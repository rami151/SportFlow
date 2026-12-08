package com.sportflow.notificationstats;

import com.sportflow.notificationstats.entity.Notification;
import com.sportflow.notificationstats.entity.NotificationType;
import com.sportflow.notificationstats.entity.Statistics;
import com.sportflow.notificationstats.repository.NotificationRepository;
import com.sportflow.notificationstats.repository.StatisticsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
class NotificationStatsIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_notifications_stats_db")
            .withUsername("test")
            .withPassword("test");

    @Container
    static RabbitMQContainer rabbitmq = new RabbitMQContainer("rabbitmq:3-management-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.enabled", () -> "true");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");

        registry.add("spring.rabbitmq.host", rabbitmq::getHost);
        registry.add("spring.rabbitmq.port", rabbitmq::getAmqpPort);
        registry.add("spring.rabbitmq.username", rabbitmq::getAdminUsername);
        registry.add("spring.rabbitmq.password", rabbitmq::getAdminPassword);
    }

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private StatisticsRepository statisticsRepository;

    @Autowired
    private MockMvc mockMvc;

    @BeforeEach
    void cleanDb() {
        notificationRepository.deleteAll();
        statisticsRepository.save(new Statistics(Statistics.SINGLETON_ID, 0, 0, 0, 0, Instant.now()));
        // Drain DLQ before each test
        while (rabbitTemplate.receive("notification.dlq", 100) != null) {
            // drain
        }
    }

    @Test
    @DisplayName("Consumes all 4 event types from RabbitMQ, handles duplicate idempotently, and serves REST API")
    void endToEndConsumeAndRestEndpoints() throws Exception {
        sendJson("competition.created", """
                {
                  "competitionId": "comp-5501-44bb-9901",
                  "name": "Tunis Judo Open 2026",
                  "date": "2026-12-15T09:00:00Z",
                  "timestamp": "2026-11-27T10:15:40Z"
                }
                """);

        String regCreatedPayload = """
                {
                  "registrationId": "reg-9821-4b12-a2df",
                  "athleteId": "ath-1102-45e1-8899",
                  "competitionId": "comp-5501-44bb-9901",
                  "status": "PENDING",
                  "timestamp": "2026-11-27T10:15:30Z"
                }
                """;
        sendJson("registration.created", regCreatedPayload);
        // Send duplicate registration.created to test idempotency
        sendJson("registration.created", regCreatedPayload);

        sendJson("registration.rejected", """
                {
                  "registrationId": "reg-9821-4b12-a2df",
                  "athleteId": "ath-1102-45e1-8899",
                  "competitionId": "comp-5501-44bb-9901",
                  "reason": "WEIGHT_OUT_OF_RANGE",
                  "timestamp": "2026-11-27T10:15:35Z"
                }
                """);

        sendJson("match.finished", """
                {
                  "competitionId": "comp-5501-44bb-9901",
                  "scoreA": 10,
                  "scoreB": 0,
                  "winner": "ath-1102-45e1-8899",
                  "timestamp": "2026-11-27T11:45:10Z"
                }
                """);

        // Wait up to 10 seconds for all 4 unique notifications to be stored
        awaitCount(4, 10);

        // Give any duplicate redelivery a brief window to settle
        TimeUnit.MILLISECONDS.sleep(400);

        List<Notification> stored = notificationRepository.findAll();
        assertThat(stored).hasSize(4);

        Statistics stats = statisticsRepository.findById(Statistics.SINGLETON_ID).orElseThrow();
        assertThat(stats.getCompetitionsCreated()).isEqualTo(1L);
        assertThat(stats.getRegistrationsCreated()).isEqualTo(1L);
        assertThat(stats.getRegistrationsRejected()).isEqualTo(1L);
        assertThat(stats.getMatchesFinished()).isEqualTo(1L);

        // Verify GET /api/notifications with pagination and filter
        mockMvc.perform(get("/api/notifications").param("type", "REGISTRATION_REJECTED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].routingKey").value("registration.rejected"))
                .andExpect(jsonPath("$.content[0].read").value(false));

        // Verify PATCH /api/notifications/{id}/read
        Notification target = stored.stream()
                .filter(n -> n.getType() == NotificationType.COMPETITION_CREATED)
                .findFirst()
                .orElseThrow();

        mockMvc.perform(patch("/api/notifications/{id}/read", target.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.read").value(true));

        // Verify GET /api/stats
        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.competitionsCreated").value(1))
                .andExpect(jsonPath("$.registrationsCreated").value(1))
                .andExpect(jsonPath("$.registrationsRejected").value(1))
                .andExpect(jsonPath("$.matchesFinished").value(1));
    }

    @Test
    @DisplayName("Failing malformed message is retried and routed to dead-letter queue notification.dlq")
    void malformedMessageGoesToDeadLetterQueue() {
        sendJson("registration.created", "{not-valid-json");

        Message dlqMessage = rabbitTemplate.receive("notification.dlq", 10_000);
        assertThat(dlqMessage).isNotNull();
        assertThat(new String(dlqMessage.getBody(), StandardCharsets.UTF_8)).isEqualTo("{not-valid-json");
        assertThat(notificationRepository.count()).isZero();
    }

    private void sendJson(String routingKey, String jsonBody) {
        Message message = MessageBuilder
                .withBody(jsonBody.getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding("UTF-8")
                .setHeader("__TypeId__", "com.sportflow.external.producer.SomeEvent")
                .build();
        rabbitTemplate.send("sportflow.events", routingKey, message);
    }

    private void awaitCount(long expected, int timeoutSeconds) throws InterruptedException {
        long deadline = System.currentTimeMillis() + timeoutSeconds * 1000L;
        while (System.currentTimeMillis() < deadline) {
            if (notificationRepository.count() >= expected) {
                return;
            }
            TimeUnit.MILLISECONDS.sleep(100);
        }
        assertThat(notificationRepository.count()).isEqualTo(expected);
    }
}
