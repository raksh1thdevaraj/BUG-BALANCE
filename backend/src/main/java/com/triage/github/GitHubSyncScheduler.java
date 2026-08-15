package com.triage.github;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GitHubSyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(GitHubSyncScheduler.class);

    private final GitHubRepositoryRepository repositoryRepository;
    private final GitHubService gitHubService;

    public GitHubSyncScheduler(GitHubRepositoryRepository repositoryRepository, GitHubService gitHubService) {
        this.repositoryRepository = repositoryRepository;
        this.gitHubService = gitHubService;
    }

    @Scheduled(fixedRateString = "${GITHUB_SYNC_INTERVAL_MS:300000}") // Default 5 minutes
    public void executeScheduledSynchronization() {
        List<GitHubRepository> repositories = repositoryRepository.findAll();
        if (repositories.isEmpty()) return;

        log.info("Starting scheduled GitHub repository synchronization for {} connected repos...", repositories.size());

        for (GitHubRepository repo : repositories) {
            try {
                gitHubService.syncRepositoryIssues(repo.getId(), "SCHEDULED");
            } catch (Exception e) {
                log.error("Scheduled sync failed for repository {}: {}", repo.getFullName(), e.getMessage());
            }
        }
    }
}
