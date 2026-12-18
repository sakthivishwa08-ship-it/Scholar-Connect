package com.scholarconnect.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentNotificationPreferenceRepository extends JpaRepository<StudentNotificationPreference, Long> {
    Optional<StudentNotificationPreference> findByUserId(Long userId);
}
