package com.scholarconnect.discovery;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScholarshipSourceRepository extends JpaRepository<ScholarshipSource, Long> {
    List<ScholarshipSource> findByActiveTrue();
    Optional<ScholarshipSource> findBySourceUrl(String sourceUrl);
}
