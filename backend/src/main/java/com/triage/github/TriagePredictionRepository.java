package com.triage.github;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TriagePredictionRepository extends JpaRepository<TriagePredictionRecord, Long> {
    Optional<TriagePredictionRecord> findByIssueId(Long issueId);
}
