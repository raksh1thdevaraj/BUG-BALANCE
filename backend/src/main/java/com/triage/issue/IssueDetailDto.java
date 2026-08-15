package com.triage.issue;

import java.time.Instant;

public class IssueDetailDto {

    private Long id;
    private String externalId;
    private String source;
    private String title;
    private String description;
    private Component component;
    private String status;
    private String priority;
    private Instant createdAt;
    private Instant closedAt;
    private Long actualFixerId;
    private String actualFixerName;

    public IssueDetailDto() {}

    public IssueDetailDto(Long id, String externalId, String source, String title, String description,
                          Component component, String status, String priority, Instant createdAt,
                          Instant closedAt, Long actualFixerId, String actualFixerName) {
        this.id = id;
        this.externalId = externalId;
        this.source = source;
        this.title = title;
        this.description = description;
        this.component = component;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.actualFixerId = actualFixerId;
        this.actualFixerName = actualFixerName;
    }

    public static IssueDetailDto fromEntity(Issue issue) {
        return new IssueDetailDto(
                issue.getId(),
                issue.getExternalId(),
                issue.getSource(),
                issue.getTitle(),
                issue.getDescription(),
                issue.getComponent(),
                issue.getStatus(),
                issue.getPriority(),
                issue.getCreatedAt(),
                issue.getClosedAt(),
                issue.getActualFixer() != null ? issue.getActualFixer().getId() : null,
                issue.getActualFixer() != null ? issue.getActualFixer().getDisplayName() : null
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Component getComponent() { return component; }
    public void setComponent(Component component) { this.component = component; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }

    public Long getActualFixerId() { return actualFixerId; }
    public void setActualFixerId(Long actualFixerId) { this.actualFixerId = actualFixerId; }

    public String getActualFixerName() { return actualFixerName; }
    public void setActualFixerName(String actualFixerName) { this.actualFixerName = actualFixerName; }
}
