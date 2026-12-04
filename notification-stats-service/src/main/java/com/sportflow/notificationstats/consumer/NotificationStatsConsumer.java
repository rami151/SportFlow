package com.sportflow.notificationstats.consumer;

import com.sportflow.notificationstats.service.NotificationStatsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class NotificationStatsConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationStatsConsumer.class);

    private final NotificationStatsService notificationStatsService;

    public NotificationStatsConsumer(NotificationStatsService notificationStatsService) {
        this.notificationStatsService = notificationStatsService;
    }

    @RabbitListener(
            queues = "${sportflow.rabbitmq.queue:notification.queue}",
            containerFactory = "rabbitListenerContainerFactory"
    )
    public void handleEvent(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);
        log.info("Received event from RabbitMQ [routingKey={}]: {}", routingKey, payload);
        notificationStatsService.handleEvent(routingKey, payload);
    }
}
