package com.scholarconnect.scholarship;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScholarshipTranslationRepository extends JpaRepository<ScholarshipTranslation, Long> {
    Optional<ScholarshipTranslation> findByScholarshipIdAndLanguageCode(Long scholarshipId, String languageCode);
    List<ScholarshipTranslation> findByScholarshipId(Long scholarshipId);
    List<ScholarshipTranslation> findByScholarshipIdInAndLanguageCode(List<Long> scholarshipIds, String languageCode);
}
