package com.sportflow.competition.event;

import com.sportflow.competition.config.RabbitMQConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class RabbitEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    private RabbitEventPublisher eventPublisher;
    private Jackson2JsonMessageConverter converter;

    @BeforeEach
    void setUp() {
        eventPublisher = new RabbitEventPublisher(rabbitTemplate, "sportflow.events");
        converter = new RabbitMQConfig().jackson2JsonMessageConverter();
    }

    @Test
    @DisplayName("publishCompetitionCreated sends event with routing key competition.created")
    void publishCompetitionCreated() {
        CompetitionCreatedEvent event = new CompetitionCreatedEvent(
                UUID.randomUUID(), "Tunis Open", Instant.parse("2026-12-15T09:00:00Z"), Instant.parse("2026-11-27T10:15:40Z")
        );

        eventPublisher.publishCompetitionCreated(event);

        verify(rabbitTemplate).convertAndSend("sportflow.events", "competition.created", event);
    }

    @Test
    @DisplayName("publishRegistrationCreated sends event with routing key registration.created")
    void publishRegistrationCreated() {
        RegistrationCreatedEvent event = new RegistrationCreatedEvent(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "PENDING", Instant.parse("2026-11-27T10:15:30Z")
        );

        eventPublisher.publishRegistrationCreated(event);

        verify(rabbitTemplate).convertAndSend("sportflow.events", "registration.created", event);
    }

    @Test
    @DisplayName("publishRegistrationRejected sends event with routing key registration.rejected")
    void publishRegistrationRejected() {
        RegistrationRejectedEvent event = new RegistrationRejectedEvent(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "WEIGHT_OUT_OF_RANGE", Instant.parse("2026-11-27T10:15:35Z")
        );

        eventPublisher.publishRegistrationRejected(event);

        verify(rabbitTemplate).convertAndSend("sportflow.events", "registration.rejected", event);
    }

    @Test
    @DisplayName("RabbitMQ failure is logged and swallowed without breaking the caller transaction")
    void publishFailureDoesNotPropagate() {
        RegistrationCreatedEvent event = new RegistrationCreatedEvent(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "PENDING", Instant.now()
        );

        doThrow(new AmqpConnectException(new RuntimeException("Broker unavailable")))
                .when(rabbitTemplate).convertAndSend(eq("sportflow.events"), eq("registration.created"), any(Object.class));

        assertThatCode(() -> eventPublisher.publishRegistrationCreated(event))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Jackson2JsonMessageConverter serializes timestamps as ISO-8601 UTC strings")
    void jsonConverterSerializesIso8601UtcTimestamps() {
        CompetitionCreatedEvent event = new CompetitionCreatedEvent(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "Tunis Judo Open 2026",
                Instant.parse("2026-12-15T09:00:00Z"),
                Instant.parse("2026-11-27T10:15:40Z")
        );

        Message msg = converter.toMessage(event, new MessageProperties());
        String json = new String(msg.getBody(), StandardCharsets.UTF_8);

        assertThat(msg.getMessageProperties().getContentType()).isEqualTo("application/json");
        assertThat(json).contains("\"competitionId\":\"11111111-1111-1111-1111-111111111111\"");
        assertThat(json).contains("\"date\":\"2026-12-15T09:00:00Z\"");
        assertThat(json).contains("\"timestamp\":\"2026-11-27T10:15:40Z\"");
    }
}
