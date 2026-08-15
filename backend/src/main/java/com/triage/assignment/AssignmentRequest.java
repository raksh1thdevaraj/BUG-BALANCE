package com.triage.assignment;

import jakarta.validation.constraints.NotNull;

public class AssignmentRequest {

    @NotNull(message = "Issue ID is required")
    private Long issueId;

    @NotNull(message = "Developer ID is required")
    private Long developerId;

    private Boolean matchedTopSuggestion = false;

    public AssignmentRequest() {}

    public AssignmentRequest(Long issueId, Long developerId, Boolean matchedTopSuggestion) {
        this.issueId = issueId;
        this.developerId = developerId;
        this.matchedTopSuggestion = matchedTopSuggestion != null ? matchedTopSuggestion : false;
    }

    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public Boolean getMatchedTopSuggestion() { return matchedTopSuggestion; }
    public void setMatchedTopSuggestion(Boolean matchedTopSuggestion) { this.matchedTopSuggestion = matchedTopSuggestion; }
}
