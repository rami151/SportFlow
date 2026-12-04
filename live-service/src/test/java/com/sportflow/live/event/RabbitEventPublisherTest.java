package com.sportflow.live.event;

import com.sportflow.live.config.RabbitMQConfig;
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
    @DisplayName("publishMatchFinished sends event with routing key match.finished")
    void publishMatchFinished() {
        MatchFinishedEvent event = new MatchFinishedEvent(
                "comp-5501-44bb-9901", 10, 0, "ath-1102-45e1-8899", Instant.parse("2026-11-27T11:45:10Z")
        );

        eventPublisher.publishMatchFinished(event);

        verify(rabbitTemplate).convertAndSend("sportflow.events", "match.finished", event);
    }

    @Test
    @DisplayName("RabbitMQ failure is logged and swallowed without breaking match completion")
    void publishFailureDoesNotPropagate() {
        MatchFinishedEvent event = new MatchFinishedEvent(
                "comp-5501-44bb-9901", 10, 0, "ath-1102-45e1-8899", Instant.now()
        );

        doThrow(new AmqpConnectException(new RuntimeException("Broker unavailable")))
                .when(rabbitTemplate).convertAndSend(eq("sportflow.events"), eq("match.finished"), any(Object.class));

        assertThatCode(() -> eventPublisher.publishMatchFinished(event))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Jackson2JsonMessageConverter serializes MatchFinishedEvent with ISO-8601 UTC timestamp")
    void jsonConverterSerializesMatchFinished() {
        MatchFinishedEvent event = new MatchFinishedEvent(
                "comp-5501-44bb-9901", 10, 0, "ath-1102-45e1-8899", Instant.parse("2026-11-27T11:45:10Z")
        );

        Message msg = converter.toMessage(event, new MessageProperties());
        String json = new String(msg.getBody(), StandardCharsets.UTF_8);

        assertThat(msg.getMessageProperties().getContentType()).isEqualTo("application/json");
        assertThat(json).contains("\"competitionId\":\"comp-5501-44bb-9901\"");
        assertThat(json).contains("\"scoreA\":10");
        assertThat(json).contains("\"scoreB\":0");
        assertThat(json).contains("\"winner\":\"ath-1102-45e1-8899\"");
        assertThat(json).contains("\"timestamp\":\"2026-11-27T11:45:10Z\"");
    }
}
