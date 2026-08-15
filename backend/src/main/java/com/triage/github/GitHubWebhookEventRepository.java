package com.triage.github;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GitHubWebhookEventRepository extends JpaRepository<GitHubWebhookEventRecord, Long> {
    Optional<GitHubWebhookEventRecord> findByEventId(String eventId);
    boolean existsByEventId(String eventId);
    long countByRepositoryFullName(String repositoryFullName);
    Optional<GitHubWebhookEventRecord> findTopByRepositoryFullNameOrderByProcessedAtDesc(String repositoryFullName);
}
