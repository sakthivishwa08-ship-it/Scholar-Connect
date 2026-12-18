package com.scholarconnect.repository;

import com.scholarconnect.entity.SavedScholarship;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SavedScholarshipRepository extends JpaRepository<SavedScholarship, Long> {
    Optional<SavedScholarship> findByStudentEmailAndScholarshipId(String studentEmail, Long scholarshipId);
    List<SavedScholarship> findByStudentEmail(String studentEmail);
}
