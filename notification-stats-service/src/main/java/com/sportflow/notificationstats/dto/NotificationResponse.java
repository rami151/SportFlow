package com.sportflow.notificationstats.dto;

import com.sportflow.notificationstats.entity.NotificationType;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(
        UUID id,
        NotificationType type,
        String routingKey,
        String message,
        String payload,
        Instant createdAt,
        boolean read
) {}
