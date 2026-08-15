package com.triage.issue;

import java.time.Instant;

public class IssueSummaryDto {

    private Long id;
    private String externalId;
    private String source;
    private String title;
    private String componentName;
    private Long componentId;
    private String status;
    private String priority;
    private Instant createdAt;
    private Instant closedAt;
    private String actualFixerName;

    public IssueSummaryDto() {}

    public IssueSummaryDto(Long id, String externalId, String source, String title,
                           String componentName, Long componentId, String status,
                           String priority, Instant createdAt, Instant closedAt, String actualFixerName) {
        this.id = id;
        this.externalId = externalId;
        this.source = source;
        this.title = title;
        this.componentName = componentName;
        this.componentId = componentId;
        this.status = status;
        this.priority = priority;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.actualFixerName = actualFixerName;
    }

    public static IssueSummaryDto fromEntity(Issue issue) {
        return new IssueSummaryDto(
                issue.getId(),
                issue.getExternalId(),
                issue.getSource(),
                issue.getTitle(),
                issue.getComponent() != null ? issue.getComponent().getName() : "Unassigned",
                issue.getComponent() != null ? issue.getComponent().getId() : null,
                issue.getStatus(),
                issue.getPriority(),
                issue.getCreatedAt(),
                issue.getClosedAt(),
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

    public String getComponentName() { return componentName; }
    public void setComponentName(String componentName) { this.componentName = componentName; }

    public Long getComponentId() { return componentId; }
    public void setComponentId(Long componentId) { this.componentId = componentId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }

    public String getActualFixerName() { return actualFixerName; }
    public void setActualFixerName(String actualFixerName) { this.actualFixerName = actualFixerName; }
}
