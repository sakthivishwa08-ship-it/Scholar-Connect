package com.scholarconnect.scholarship;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ScholarshipRepository extends JpaRepository<Scholarship, Long> {
    List<Scholarship> findByPublishedTrueAndActiveTrueAndArchivedFalseOrderByApplicationDeadlineAscIdDesc();
    List<Scholarship> findByPublishedTrueAndActiveTrueOrderByApplicationDeadlineAscIdDesc();
    List<Scholarship> findByPublishedTrueAndLiveStatusInOrderByApplicationDeadlineAsc(List<LiveStatus> statuses);
    List<Scholarship> findByPublishedTrueAndExternallyDiscoveredTrueOrderByLastRetrievedAtDesc();
    List<Scholarship> findByApplicationDeadlineInAndActiveTrueAndPublishedTrue(List<LocalDate> deadlines);
    Optional<Scholarship> findByContentHash(String contentHash);
    Optional<Scholarship> findByOfficialWebsiteUrlAndTitleIgnoreCase(String officialWebsiteUrl, String title);
    long countByPublishedTrue();
    long countByPublishedTrueAndActiveTrueAndArchivedFalse();
}
