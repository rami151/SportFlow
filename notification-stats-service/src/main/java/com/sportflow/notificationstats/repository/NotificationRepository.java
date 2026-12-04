package com.sportflow.notificationstats.repository;

import com.sportflow.notificationstats.entity.Notification;
import com.sportflow.notificationstats.entity.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    Page<Notification> findByType(NotificationType type, Pageable pageable);
    boolean existsByEventKey(String eventKey);
}
