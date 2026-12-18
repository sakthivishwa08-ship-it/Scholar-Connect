package com.scholarconnect.recommendation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationDocumentRepository extends JpaRepository<ApplicationDocument, Long> {
    List<ApplicationDocument> findByApplicationIdOrderByUploadedAtAsc(Long applicationId);
    Optional<ApplicationDocument> findByApplicationIdAndDocumentType(Long applicationId, String documentType);
}
