package com.sportflow.notificationstats.controller;

import com.sportflow.notificationstats.dto.NotificationResponse;
import com.sportflow.notificationstats.dto.StatisticsResponse;
import com.sportflow.notificationstats.entity.NotificationType;
import com.sportflow.notificationstats.exception.ResourceNotFoundException;
import com.sportflow.notificationstats.service.NotificationStatsService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = NotificationStatsController.class)
class NotificationStatsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationStatsService notificationStatsService;

    @Test
    @DisplayName("GET /api/notifications returns paginated notifications")
    void getNotifications() throws Exception {
        NotificationResponse dto = new NotificationResponse(
                UUID.randomUUID(),
                NotificationType.COMPETITION_CREATED,
                "competition.created",
                "New competition created",
                "{}",
                Instant.now(),
                false
        );

        when(notificationStatsService.getNotifications(isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("COMPETITION_CREATED"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @DisplayName("GET /api/notifications?type=REGISTRATION_REJECTED filters by type")
    void getNotificationsFiltered() throws Exception {
        NotificationResponse dto = new NotificationResponse(
                UUID.randomUUID(),
                NotificationType.REGISTRATION_REJECTED,
                "registration.rejected",
                "Rejected",
                "{}",
                Instant.now(),
                false
        );

        when(notificationStatsService.getNotifications(eq(NotificationType.REGISTRATION_REJECTED), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/api/notifications")
                        .param("type", "REGISTRATION_REJECTED")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].type").value("REGISTRATION_REJECTED"));
    }

    @Test
    @DisplayName("GET /api/notifications with invalid type returns 400 JSON error")
    void getNotificationsInvalidType() throws Exception {
        mockMvc.perform(get("/api/notifications").param("type", "INVALID_TYPE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Invalid parameter 'type': INVALID_TYPE"));
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read marks notification as read")
    void markAsRead() throws Exception {
        UUID id = UUID.randomUUID();
        NotificationResponse dto = new NotificationResponse(
                id,
                NotificationType.REGISTRATION_CREATED,
                "registration.created",
                "Registered",
                "{}",
                Instant.now(),
                true
        );

        when(notificationStatsService.markAsRead(id)).thenReturn(dto);

        mockMvc.perform(patch("/api/notifications/{id}/read", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.read").value(true));
    }

    @Test
    @DisplayName("PATCH /api/notifications/{id}/read returns 404 when not found")
    void markAsReadNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(notificationStatsService.markAsRead(id))
                .thenThrow(new ResourceNotFoundException("Notification not found with id: " + id));

        mockMvc.perform(patch("/api/notifications/{id}/read", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("GET /api/stats returns aggregated counters")
    void getStats() throws Exception {
        StatisticsResponse stats = new StatisticsResponse(2L, 5L, 1L, 1L, Instant.now());
        when(notificationStatsService.getStats()).thenReturn(stats);

        mockMvc.perform(get("/api/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.competitionsCreated").value(2))
                .andExpect(jsonPath("$.registrationsCreated").value(5))
                .andExpect(jsonPath("$.registrationsRejected").value(1))
                .andExpect(jsonPath("$.matchesFinished").value(1));
    }
}
