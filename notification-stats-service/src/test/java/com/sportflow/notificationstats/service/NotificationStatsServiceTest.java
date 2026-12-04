package com.sportflow.notificationstats.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationStatsServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private StatisticsRepository statisticsRepository;

    private NotificationStatsService service;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        service = new NotificationStatsService(
                notificationRepository,
                statisticsRepository,
                new NotificationMapper(),
                objectMapper
        );
    }

    @Nested
    @DisplayName("Event Consumer Handlers & Stats Updates")
    class ConsumerHandlers {

        @Test
        @DisplayName("competition.created stores notification and increments competitionsCreated")
        void handleCompetitionCreated() {
            String payload = """
                    {
                      "competitionId": "comp-5501-44bb-9901",
                      "name": "Tunis Judo Open 2026",
                      "date": "2026-12-15T09:00:00Z",
                      "timestamp": "2026-11-27T10:15:40Z"
                    }
                    """;

            when(notificationRepository.existsByEventKey("competition.created:comp-5501-44bb-9901:2026-11-27T10:15:40Z"))
                    .thenReturn(false);
            when(statisticsRepository.incrementCompetitionsCreated(any())).thenReturn(1);

            service.handleEvent("competition.created", payload);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).saveAndFlush(captor.capture());

            Notification saved = captor.getValue();
            assertThat(saved.getType()).isEqualTo(NotificationType.COMPETITION_CREATED);
            assertThat(saved.getRoutingKey()).isEqualTo("competition.created");
            assertThat(saved.getMessage()).contains("Tunis Judo Open 2026");
            assertThat(saved.isRead()).isFalse();

            verify(statisticsRepository).incrementCompetitionsCreated(any());
        }

        @Test
        @DisplayName("registration.created stores notification and increments registrationsCreated")
        void handleRegistrationCreated() {
            String payload = """
                    {
                      "registrationId": "reg-9821-4b12-a2df",
                      "athleteId": "ath-1102-45e1-8899",
                      "competitionId": "comp-5501-44bb-9901",
                      "status": "PENDING",
                      "timestamp": "2026-11-27T10:15:30Z"
                    }
                    """;

            when(notificationRepository.existsByEventKey("registration.created:reg-9821-4b12-a2df:2026-11-27T10:15:30Z"))
                    .thenReturn(false);
            when(statisticsRepository.incrementRegistrationsCreated(any())).thenReturn(1);

            service.handleEvent("registration.created", payload);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).saveAndFlush(captor.capture());

            Notification saved = captor.getValue();
            assertThat(saved.getType()).isEqualTo(NotificationType.REGISTRATION_CREATED);
            assertThat(saved.getRoutingKey()).isEqualTo("registration.created");
            assertThat(saved.getMessage()).contains("ath-1102-45e1-8899").contains("PENDING");

            verify(statisticsRepository).incrementRegistrationsCreated(any());
        }

        @Test
        @DisplayName("registration.rejected stores notification and increments registrationsRejected")
        void handleRegistrationRejected() {
            String payload = """
                    {
                      "registrationId": "reg-9821-4b12-a2df",
                      "athleteId": "ath-1102-45e1-8899",
                      "competitionId": "comp-5501-44bb-9901",
                      "reason": "WEIGHT_OUT_OF_RANGE",
                      "timestamp": "2026-11-27T10:15:35Z"
                    }
                    """;

            when(notificationRepository.existsByEventKey("registration.rejected:reg-9821-4b12-a2df:2026-11-27T10:15:35Z"))
                    .thenReturn(false);
            when(statisticsRepository.incrementRegistrationsRejected(any())).thenReturn(1);

            service.handleEvent("registration.rejected", payload);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).saveAndFlush(captor.capture());

            Notification saved = captor.getValue();
            assertThat(saved.getType()).isEqualTo(NotificationType.REGISTRATION_REJECTED);
            assertThat(saved.getRoutingKey()).isEqualTo("registration.rejected");
            assertThat(saved.getMessage()).contains("WEIGHT_OUT_OF_RANGE");

            verify(statisticsRepository).incrementRegistrationsRejected(any());
        }

        @Test
        @DisplayName("match.finished stores notification and increments matchesFinished")
        void handleMatchFinished() {
            String payload = """
                    {
                      "competitionId": "comp-5501-44bb-9901",
                      "scoreA": 10,
                      "scoreB": 0,
                      "winner": "ath-1102-45e1-8899",
                      "timestamp": "2026-11-27T11:45:10Z"
                    }
                    """;

            when(notificationRepository.existsByEventKey("match.finished:comp-5501-44bb-9901:2026-11-27T11:45:10Z"))
                    .thenReturn(false);
            when(statisticsRepository.incrementMatchesFinished(any())).thenReturn(1);

            service.handleEvent("match.finished", payload);

            ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
            verify(notificationRepository).saveAndFlush(captor.capture());

            Notification saved = captor.getValue();
            assertThat(saved.getType()).isEqualTo(NotificationType.MATCH_FINISHED);
            assertThat(saved.getRoutingKey()).isEqualTo("match.finished");
            assertThat(saved.getMessage()).contains("10 - 0").contains("ath-1102-45e1-8899");

            verify(statisticsRepository).incrementMatchesFinished(any());
        }

        @Test
        @DisplayName("Duplicate event is ignored idempotently without updating stats")
        void duplicateEventIsIdempotent() {
            String payload = """
                    {
                      "competitionId": "comp-5501-44bb-9901",
                      "name": "Tunis Judo Open 2026",
                      "date": "2026-12-15T09:00:00Z",
                      "timestamp": "2026-11-27T10:15:40Z"
                    }
                    """;

            when(notificationRepository.existsByEventKey("competition.created:comp-5501-44bb-9901:2026-11-27T10:15:40Z"))
                    .thenReturn(true);

            service.handleEvent("competition.created", payload);

            verify(notificationRepository, never()).saveAndFlush(any());
            verifyNoInteractions(statisticsRepository);
        }

        @Test
        @DisplayName("Malformed JSON throws InvalidEventException for retry/DLQ")
        void malformedJsonThrowsInvalidEvent() {
            assertThatThrownBy(() -> service.handleEvent("competition.created", "{invalid-json"))
                    .isInstanceOf(InvalidEventException.class)
                    .hasMessageContaining("Malformed JSON");

            verifyNoInteractions(notificationRepository, statisticsRepository);
        }

        @Test
        @DisplayName("Missing required field throws InvalidEventException")
        void missingFieldThrowsInvalidEvent() {
            String payload = """
                    {
                      "competitionId": "comp-5501-44bb-9901"
                    }
                    """;

            assertThatThrownBy(() -> service.handleEvent("competition.created", payload))
                    .isInstanceOf(InvalidEventException.class)
                    .hasMessageContaining("Missing or blank field");
        }

        @Test
        @DisplayName("Unsupported routing key throws InvalidEventException")
        void unsupportedRoutingKeyThrowsInvalidEvent() {
            assertThatThrownBy(() -> service.handleEvent("unknown.event", "{\"id\":\"1\"}"))
                    .isInstanceOf(InvalidEventException.class)
                    .hasMessageContaining("Unsupported routing key");
        }
    }

    @Nested
    @DisplayName("Query & Read Operations")
    class QueryOperations {

        @Test
        @DisplayName("getNotifications returns all notifications when type filter is null")
        void getAllNotifications() {
            Pageable pageable = PageRequest.of(0, 10);
            Notification entity = new Notification(
                    UUID.randomUUID(), "key-1", NotificationType.COMPETITION_CREATED,
                    "competition.created", "Created", "{}", Instant.now(), false
            );
            when(notificationRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(entity)));

            Page<NotificationResponse> result = service.getNotifications(null, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).type()).isEqualTo(NotificationType.COMPETITION_CREATED);
            verify(notificationRepository).findAll(pageable);
        }

        @Test
        @DisplayName("getNotifications filters by NotificationType when provided")
        void getNotificationsFilteredByType() {
            Pageable pageable = PageRequest.of(0, 10);
            Notification entity = new Notification(
                    UUID.randomUUID(), "key-2", NotificationType.MATCH_FINISHED,
                    "match.finished", "Match finished", "{}", Instant.now(), false
            );
            when(notificationRepository.findByType(NotificationType.MATCH_FINISHED, pageable))
                    .thenReturn(new PageImpl<>(List.of(entity)));

            Page<NotificationResponse> result = service.getNotifications(NotificationType.MATCH_FINISHED, pageable);

            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getContent().get(0).type()).isEqualTo(NotificationType.MATCH_FINISHED);
            verify(notificationRepository).findByType(NotificationType.MATCH_FINISHED, pageable);
        }

        @Test
        @DisplayName("markAsRead sets read=true and returns updated NotificationResponse")
        void markAsReadSuccess() {
            UUID id = UUID.randomUUID();
            Notification entity = new Notification(
                    id, "key-3", NotificationType.REGISTRATION_CREATED,
                    "registration.created", "Registered", "{}", Instant.now(), false
            );
            when(notificationRepository.findById(id)).thenReturn(Optional.of(entity));
            when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

            NotificationResponse response = service.markAsRead(id);

            assertThat(response.read()).isTrue();
            verify(notificationRepository).save(entity);
        }

        @Test
        @DisplayName("markAsRead throws ResourceNotFoundException when id does not exist")
        void markAsReadNotFound() {
            UUID id = UUID.randomUUID();
            when(notificationRepository.findById(id)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.markAsRead(id))
                    .isInstanceOf(ResourceNotFoundException.class);
        }

        @Test
        @DisplayName("getStats returns current counters")
        void getStatsSuccess() {
            Statistics stats = new Statistics(1L, 3L, 8L, 2L, 4L, Instant.now());
            when(statisticsRepository.findById(Statistics.SINGLETON_ID)).thenReturn(Optional.of(stats));

            StatisticsResponse response = service.getStats();

            assertThat(response.competitionsCreated()).isEqualTo(3L);
            assertThat(response.registrationsCreated()).isEqualTo(8L);
            assertThat(response.registrationsRejected()).isEqualTo(2L);
            assertThat(response.matchesFinished()).isEqualTo(4L);
        }
    }
}
