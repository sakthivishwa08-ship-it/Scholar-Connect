package com.scholarconnect.repository;

import com.scholarconnect.entity.ScholarshipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ScholarshipApplicationRepository extends JpaRepository<ScholarshipApplication, Long> {
    Optional<ScholarshipApplication> findByStudentEmailAndScholarshipId(String studentEmail, Long scholarshipId);
    List<ScholarshipApplication> findByStudentEmail(String studentEmail);
}
