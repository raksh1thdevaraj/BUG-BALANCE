package com.triage.github;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "github_webhook_event")
public class GitHubWebhookEventRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true)
    private String eventId;

    @Column(name = "event_type", nullable = false)
    private String eventType;

    @Column(name = "repository_full_name", nullable = false)
    private String repositoryFullName;

    @Column(name = "issue_number")
    private Integer issueNumber;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt = Instant.now();

    public GitHubWebhookEventRecord() {}

    public GitHubWebhookEventRecord(Long id, String eventId, String eventType, String repositoryFullName, Integer issueNumber, Instant processedAt) {
        this.id = id;
        this.eventId = eventId;
        this.eventType = eventType;
        this.repositoryFullName = repositoryFullName;
        this.issueNumber = issueNumber;
        this.processedAt = processedAt != null ? processedAt : Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }

    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }

    public String getRepositoryFullName() { return repositoryFullName; }
    public void setRepositoryFullName(String repositoryFullName) { this.repositoryFullName = repositoryFullName; }

    public Integer getIssueNumber() { return issueNumber; }
    public void setIssueNumber(Integer issueNumber) { this.issueNumber = issueNumber; }

    public Instant getProcessedAt() { return processedAt; }
    public void setProcessedAt(Instant processedAt) { this.processedAt = processedAt; }
}
