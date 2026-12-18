package com.scholarconnect.recommendation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUserIdOrderBySubmittedAtDesc(Long userId);
    Optional<Application> findByUserIdAndScholarshipId(Long userId, Long scholarshipId);
    long countByStatus(String status);
}
