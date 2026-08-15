package com.triage.github;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "github_repository")
public class GitHubRepository {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner", nullable = false)
    private String owner;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "full_name", nullable = false, unique = true, length = 500)
    private String fullName;

    @Column(name = "url", nullable = false, length = 500)
    private String url;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "stars_count", nullable = false)
    private int starsCount;

    @Column(name = "open_issues_count", nullable = false)
    private int openIssuesCount;

    @Column(name = "closed_issues_count", nullable = false)
    private int closedIssuesCount;

    @Column(name = "webhook_status", nullable = false)
    private String webhookStatus = "ACTIVE";

    @Column(name = "last_synced_at")
    private Instant lastSyncedAt;

    @Column(name = "last_webhook_at")
    private Instant lastWebhookAt;

    @Column(name = "last_error", columnDefinition = "TEXT")
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public GitHubRepository() {}

    public GitHubRepository(Long id, String owner, String name, String fullName, String url, String description, int starsCount, int openIssuesCount, int closedIssuesCount, String webhookStatus, Instant lastSyncedAt, Instant createdAt) {
        this.id = id;
        this.owner = owner;
        this.name = name;
        this.fullName = fullName;
        this.url = url;
        this.description = description;
        this.starsCount = starsCount;
        this.openIssuesCount = openIssuesCount;
        this.closedIssuesCount = closedIssuesCount;
        this.webhookStatus = webhookStatus != null ? webhookStatus : "ACTIVE";
        this.lastSyncedAt = lastSyncedAt;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getOwner() { return owner; }
    public void setOwner(String owner) { this.owner = owner; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getStarsCount() { return starsCount; }
    public void setStarsCount(int starsCount) { this.starsCount = starsCount; }

    public int getOpenIssuesCount() { return openIssuesCount; }
    public void setOpenIssuesCount(int openIssuesCount) { this.openIssuesCount = openIssuesCount; }

    public int getClosedIssuesCount() { return closedIssuesCount; }
    public void setClosedIssuesCount(int closedIssuesCount) { this.closedIssuesCount = closedIssuesCount; }

    public String getWebhookStatus() { return webhookStatus; }
    public void setWebhookStatus(String webhookStatus) { this.webhookStatus = webhookStatus; }

    public Instant getLastSyncedAt() { return lastSyncedAt; }
    public void setLastSyncedAt(Instant lastSyncedAt) { this.lastSyncedAt = lastSyncedAt; }

    public Instant getLastWebhookAt() { return lastWebhookAt; }
    public void setLastWebhookAt(Instant lastWebhookAt) { this.lastWebhookAt = lastWebhookAt; }

    public String getLastError() { return lastError; }
    public void setLastError(String lastError) { this.lastError = lastError; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
