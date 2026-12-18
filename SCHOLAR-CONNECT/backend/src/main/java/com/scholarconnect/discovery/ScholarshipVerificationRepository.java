package com.scholarconnect.discovery;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScholarshipVerificationRepository extends JpaRepository<ScholarshipVerification, Long> {
    Optional<ScholarshipVerification> findByScholarshipId(Long scholarshipId);
    List<ScholarshipVerification> findByVerificationStatus(VerificationStatus status);
}
