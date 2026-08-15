package com.triage.github;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GitHubSyncHistoryRepository extends JpaRepository<GitHubSyncHistory, Long> {
    List<GitHubSyncHistory> findByRepositoryIdOrderByStartedAtDesc(Long repositoryId);
}
