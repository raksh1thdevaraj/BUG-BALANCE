package com.triage.github;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "github_sync_history")
public class GitHubSyncHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repository_id", nullable = false)
    private GitHubRepository repository;

    @Column(name = "sync_type", nullable = false)
    private String syncType; // MANUAL or SCHEDULED

    @Column(name = "status", nullable = false)
    private String status; // SUCCESS, FAILED, RUNNING

    @Column(name = "issues_imported", nullable = false)
    private int issuesImported;

    @Column(name = "issues_updated", nullable = false)
    private int issuesUpdated;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt = Instant.now();

    @Column(name = "completed_at")
    private Instant completedAt;

    public GitHubSyncHistory() {}

    public GitHubSyncHistory(Long id, GitHubRepository repository, String syncType, String status, int issuesImported, int issuesUpdated, String errorMessage, Instant startedAt, Instant completedAt) {
        this.id = id;
        this.repository = repository;
        this.syncType = syncType;
        this.status = status;
        this.issuesImported = issuesImported;
        this.issuesUpdated = issuesUpdated;
        this.errorMessage = errorMessage;
        this.startedAt = startedAt != null ? startedAt : Instant.now();
        this.completedAt = completedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public GitHubRepository getRepository() { return repository; }
    public void setRepository(GitHubRepository repository) { this.repository = repository; }

    public String getSyncType() { return syncType; }
    public void setSyncType(String syncType) { this.syncType = syncType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getIssuesImported() { return issuesImported; }
    public void setIssuesImported(int issuesImported) { this.issuesImported = issuesImported; }

    public int getIssuesUpdated() { return issuesUpdated; }
    public void setIssuesUpdated(int issuesUpdated) { this.issuesUpdated = issuesUpdated; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
