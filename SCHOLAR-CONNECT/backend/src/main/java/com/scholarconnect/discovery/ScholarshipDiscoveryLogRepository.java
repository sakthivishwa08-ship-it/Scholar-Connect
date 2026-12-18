package com.scholarconnect.discovery;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScholarshipDiscoveryLogRepository extends JpaRepository<ScholarshipDiscoveryLog, Long> {
    List<ScholarshipDiscoveryLog> findTop30ByOrderByStartedAtDesc();
}
