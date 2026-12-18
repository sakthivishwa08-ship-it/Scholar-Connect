package com.scholarconnect.scholarship;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScholarshipFavouriteRepository extends JpaRepository<ScholarshipFavourite, Long> {
    List<ScholarshipFavourite> findByUserId(Long userId);
    Optional<ScholarshipFavourite> findByUserIdAndScholarshipId(Long userId, Long scholarshipId);
    boolean existsByUserIdAndScholarshipId(Long userId, Long scholarshipId);
    void deleteByUserIdAndScholarshipId(Long userId, Long scholarshipId);
}
