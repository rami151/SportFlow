package com.sportflow.notificationstats.mapper;

import com.sportflow.notificationstats.dto.NotificationResponse;
import com.sportflow.notificationstats.dto.StatisticsResponse;
import com.sportflow.notificationstats.entity.Notification;
import com.sportflow.notificationstats.entity.Statistics;
import org.springframework.stereotype.Component;

@Component
public class NotificationMapper {

    public NotificationResponse toNotificationResponse(Notification entity) {
        return new NotificationResponse(
                entity.getId(),
                entity.getType(),
                entity.getRoutingKey(),
                entity.getMessage(),
                entity.getPayload(),
                entity.getCreatedAt(),
                entity.isRead()
        );
    }

    public StatisticsResponse toStatisticsResponse(Statistics entity) {
        return new StatisticsResponse(
                entity.getCompetitionsCreated(),
                entity.getRegistrationsCreated(),
                entity.getRegistrationsRejected(),
                entity.getMatchesFinished(),
                entity.getUpdatedAt()
        );
    }
}
