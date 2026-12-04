package com.sportflow.notificationstats.controller;

import com.sportflow.notificationstats.dto.NotificationResponse;
import com.sportflow.notificationstats.dto.StatisticsResponse;
import com.sportflow.notificationstats.entity.NotificationType;
import com.sportflow.notificationstats.service.NotificationStatsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class NotificationStatsController {

    private final NotificationStatsService notificationStatsService;

    public NotificationStatsController(NotificationStatsService notificationStatsService) {
        this.notificationStatsService = notificationStatsService;
    }

    @GetMapping("/notifications")
    public ResponseEntity<Page<NotificationResponse>> getNotifications(
            @RequestParam(required = false) NotificationType type,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(notificationStatsService.getNotifications(type, pageable));
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable UUID id) {
        return ResponseEntity.ok(notificationStatsService.markAsRead(id));
    }

    @GetMapping("/stats")
    public ResponseEntity<StatisticsResponse> getStats() {
        return ResponseEntity.ok(notificationStatsService.getStats());
    }
}
