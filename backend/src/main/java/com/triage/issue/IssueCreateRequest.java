package com.triage.issue;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class IssueCreateRequest {

    @NotBlank(message = "Issue title is required")
    private String title;

    private String description;

    @NotNull(message = "Component ID is required")
    private Long componentId;

    private String priority = "MEDIUM";

    public IssueCreateRequest() {}

    public IssueCreateRequest(String title, String description, Long componentId, String priority) {
        this.title = title;
        this.description = description;
        this.componentId = componentId;
        this.priority = priority != null ? priority : "MEDIUM";
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getComponentId() { return componentId; }
    public void setComponentId(Long componentId) { this.componentId = componentId; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
}
