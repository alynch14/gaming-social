package com.gamingsocial.repository;

import com.gamingsocial.model.GameSubmission;
import com.gamingsocial.model.User;
import com.gamingsocial.model.enums.SubmissionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GameSubmissionRepository extends JpaRepository<GameSubmission, Long> {
    Page<GameSubmission> findByStatus(SubmissionStatus status, Pageable pageable);
    Page<GameSubmission> findBySubmittedByOrderByCreatedAtDesc(User user, Pageable pageable);
    long countByStatus(SubmissionStatus status);
}
