package com.sportflow.competition.event;

import com.sportflow.competition.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class RabbitEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitEventPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;

    public RabbitEventPublisher(RabbitTemplate rabbitTemplate,
                                @Value("${sportflow.rabbitmq.exchange:sportflow.events}") String exchangeName) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
    }

    @Override
    public void publishCompetitionCreated(CompetitionCreatedEvent event) {
        publishAfterCommitOrNow(RabbitMQConfig.ROUTING_KEY_COMPETITION_CREATED, event);
    }

    @Override
    public void publishRegistrationCreated(RegistrationCreatedEvent event) {
        publishAfterCommitOrNow(RabbitMQConfig.ROUTING_KEY_REGISTRATION_CREATED, event);
    }

    @Override
    public void publishRegistrationRejected(RegistrationRejectedEvent event) {
        publishAfterCommitOrNow(RabbitMQConfig.ROUTING_KEY_REGISTRATION_REJECTED, event);
    }

    private void publishAfterCommitOrNow(String routingKey, Object payload) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendSafely(routingKey, payload);
                }
            });
        } else {
            sendSafely(routingKey, payload);
        }
    }

    private void sendSafely(String routingKey, Object payload) {
        try {
            rabbitTemplate.convertAndSend(exchangeName, routingKey, payload);
            log.info("Published event [{}] to exchange [{}]: {}", routingKey, exchangeName, payload);
        } catch (Exception ex) {
            log.error("Failed to publish event [{}] to exchange [{}] (transaction preserved): {}",
                    routingKey, exchangeName, ex.getMessage(), ex);
        }
    }
}
