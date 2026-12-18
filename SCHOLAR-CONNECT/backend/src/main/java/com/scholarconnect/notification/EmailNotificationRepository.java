package com.scholarconnect.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmailNotificationRepository extends JpaRepository<EmailNotification, Long> {
    boolean existsByDedupKey(String dedupKey);
    List<EmailNotification> findTop50ByOrderByCreatedAtDesc();
}
