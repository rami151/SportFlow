package com.sportflow.notificationstats.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sportflow.notificationstats.dto.NotificationResponse;
import com.sportflow.notificationstats.dto.StatisticsResponse;
import com.sportflow.notificationstats.entity.Notification;
import com.sportflow.notificationstats.entity.NotificationType;
import com.sportflow.notificationstats.entity.Statistics;
import com.sportflow.notificationstats.exception.InvalidEventException;
import com.sportflow.notificationstats.exception.ResourceNotFoundException;
import com.sportflow.notificationstats.mapper.NotificationMapper;
import com.sportflow.notificationstats.repository.NotificationRepository;
import com.sportflow.notificationstats.repository.StatisticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@Transactional
public class NotificationStatsService {

    private static final Logger log = LoggerFactory.getLogger(NotificationStatsService.class);

    private final NotificationRepository notificationRepository;
    private final StatisticsRepository statisticsRepository;
    private final NotificationMapper mapper;
    private final ObjectMapper objectMapper;

    public NotificationStatsService(NotificationRepository notificationRepository,
                                    StatisticsRepository statisticsRepository,
                                    NotificationMapper mapper,
                                    ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.statisticsRepository = statisticsRepository;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    public void handleEvent(String routingKey, String rawPayload) {
        if (routingKey == null || routingKey.isBlank()) {
            throw new InvalidEventException("Missing routing key for incoming message");
        }
        if (rawPayload == null || rawPayload.isBlank()) {
            throw new InvalidEventException("Empty payload for routing key: " + routingKey);
        }

        JsonNode root = parseJson(rawPayload, routingKey);
        ParsedEvent parsed = parseByRoutingKey(routingKey, root);

        if (notificationRepository.existsByEventKey(parsed.eventKey())) {
            log.info("Duplicate event ignored (idempotent): eventKey={}", parsed.eventKey());
            return;
        }

        Instant now = Instant.now();
        Notification notification = new Notification(
                UUID.randomUUID(),
                parsed.eventKey(),
                parsed.type(),
                routingKey,
                parsed.message(),
                rawPayload,
                now,
                false
        );

        try {
            notificationRepository.saveAndFlush(notification);
        } catch (DataIntegrityViolationException ex) {
            log.info("Concurrent duplicate event ignored (idempotent): eventKey={}", parsed.eventKey());
            return;
        }

        incrementStatistic(parsed.type(), now);
        log.info("Stored notification [{}] and updated stats for routingKey={}", parsed.type(), routingKey);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(NotificationType type, Pageable pageable) {
        Page<Notification> page = (type != null)
                ? notificationRepository.findByType(type, pageable)
                : notificationRepository.findAll(pageable);
        return page.map(mapper::toNotificationResponse);
    }

    public NotificationResponse markAsRead(UUID id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + id));
        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return mapper.toNotificationResponse(saved);
    }

    public StatisticsResponse getStats() {
        Statistics stats = statisticsRepository.findById(Statistics.SINGLETON_ID)
                .orElseGet(() -> statisticsRepository.save(
                        new Statistics(Statistics.SINGLETON_ID, 0, 0, 0, 0, Instant.now())
                ));
        return mapper.toStatisticsResponse(stats);
    }

    private JsonNode parseJson(String rawPayload, String routingKey) {
        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            if (root == null || !root.isObject()) {
                throw new InvalidEventException("Payload must be a JSON object for routing key: " + routingKey);
            }
            return root;
        } catch (JsonProcessingException ex) {
            throw new InvalidEventException("Malformed JSON payload for routing key: " + routingKey, ex);
        }
    }

    private ParsedEvent parseByRoutingKey(String routingKey, JsonNode root) {
        return switch (routingKey) {
            case "competition.created" -> {
                String competitionId = requireText(root, "competitionId", routingKey);
                String name = requireText(root, "name", routingKey);
                String date = requireText(root, "date", routingKey);
                String timestamp = requireText(root, "timestamp", routingKey);
                String eventKey = routingKey + ":" + competitionId + ":" + timestamp;
                String msg = String.format("New competition created: %s (%s) scheduled for %s", name, competitionId, date);
                yield new ParsedEvent(NotificationType.COMPETITION_CREATED, eventKey, msg);
            }
            case "registration.created" -> {
                String registrationId = requireText(root, "registrationId", routingKey);
                String athleteId = requireText(root, "athleteId", routingKey);
                String competitionId = requireText(root, "competitionId", routingKey);
                String status = requireText(root, "status", routingKey);
                String timestamp = requireText(root, "timestamp", routingKey);
                String eventKey = routingKey + ":" + registrationId + ":" + timestamp;
                String msg = String.format("Athlete %s registered for competition %s (status: %s)", athleteId, competitionId, status);
                yield new ParsedEvent(NotificationType.REGISTRATION_CREATED, eventKey, msg);
            }
            case "registration.rejected" -> {
                String registrationId = requireText(root, "registrationId", routingKey);
                String athleteId = requireText(root, "athleteId", routingKey);
                String competitionId = requireText(root, "competitionId", routingKey);
                String reason = requireText(root, "reason", routingKey);
                String timestamp = requireText(root, "timestamp", routingKey);
                String eventKey = routingKey + ":" + registrationId + ":" + timestamp;
                String msg = String.format("Athlete %s registration rejected for competition %s (reason: %s)", athleteId, competitionId, reason);
                yield new ParsedEvent(NotificationType.REGISTRATION_REJECTED, eventKey, msg);
            }
            case "match.finished" -> {
                String competitionId = requireText(root, "competitionId", routingKey);
                int scoreA = requireInt(root, "scoreA", routingKey);
                int scoreB = requireInt(root, "scoreB", routingKey);
                String winner = requireText(root, "winner", routingKey);
                String timestamp = requireText(root, "timestamp", routingKey);
                String eventKey = routingKey + ":" + competitionId + ":" + timestamp;
                String msg = String.format("Match finished in competition %s (%d - %d, winner: %s)", competitionId, scoreA, scoreB, winner);
                yield new ParsedEvent(NotificationType.MATCH_FINISHED, eventKey, msg);
            }
            default -> throw new InvalidEventException("Unsupported routing key: " + routingKey);
        };
    }

    private String requireText(JsonNode root, String field, String routingKey) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull() || !node.isTextual() || node.asText().isBlank()) {
            throw new InvalidEventException("Missing or blank field '" + field + "' for routing key: " + routingKey);
        }
        return node.asText();
    }

    private int requireInt(JsonNode root, String field, String routingKey) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull() || !node.isNumber()) {
            throw new InvalidEventException("Missing or non-numeric field '" + field + "' for routing key: " + routingKey);
        }
        return node.asInt();
    }

    private void incrementStatistic(NotificationType type, Instant now) {
        int updated = applyIncrement(type, now);
        if (updated == 0) {
            statisticsRepository.saveAndFlush(new Statistics(Statistics.SINGLETON_ID, 0, 0, 0, 0, now));
            applyIncrement(type, now);
        }
    }

    private int applyIncrement(NotificationType type, Instant now) {
        return switch (type) {
            case COMPETITION_CREATED -> statisticsRepository.incrementCompetitionsCreated(now);
            case REGISTRATION_CREATED -> statisticsRepository.incrementRegistrationsCreated(now);
            case REGISTRATION_REJECTED -> statisticsRepository.incrementRegistrationsRejected(now);
            case MATCH_FINISHED -> statisticsRepository.incrementMatchesFinished(now);
        };
    }

    private record ParsedEvent(NotificationType type, String eventKey, String message) {}
}
