package com.scholarconnect.feedback;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StudentFeedbackRepository extends JpaRepository<StudentFeedback, Long> {
    List<StudentFeedback> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<StudentFeedback> findAllByOrderByCreatedAtDesc();
}
