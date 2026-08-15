package com.triage.assignment;

import java.time.Instant;

public class AssignmentDto {

    private Long id;
    private Long issueId;
    private String issueTitle;
    private Long developerId;
    private String developerName;
    private Boolean matchedTopSuggestion;
    private String decidedByEmail;
    private Instant decidedAt;

    public AssignmentDto() {}

    public AssignmentDto(Long id, Long issueId, String issueTitle, Long developerId, String developerName, Boolean matchedTopSuggestion, String decidedByEmail, Instant decidedAt) {
        this.id = id;
        this.issueId = issueId;
        this.issueTitle = issueTitle;
        this.developerId = developerId;
        this.developerName = developerName;
        this.matchedTopSuggestion = matchedTopSuggestion;
        this.decidedByEmail = decidedByEmail;
        this.decidedAt = decidedAt;
    }

    public static AssignmentDto fromEntity(Assignment assignment) {
        return new AssignmentDto(
                assignment.getId(),
                assignment.getIssue() != null ? assignment.getIssue().getId() : null,
                assignment.getIssue() != null ? assignment.getIssue().getTitle() : null,
                assignment.getDeveloper() != null ? assignment.getDeveloper().getId() : null,
                assignment.getDeveloper() != null ? assignment.getDeveloper().getDisplayName() : null,
                assignment.getMatchedTopSuggestion(),
                assignment.getDecidedBy() != null ? assignment.getDecidedBy().getEmail() : "System",
                assignment.getDecidedAt()
        );
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIssueId() { return issueId; }
    public void setIssueId(Long issueId) { this.issueId = issueId; }

    public String getIssueTitle() { return issueTitle; }
    public void setIssueTitle(String issueTitle) { this.issueTitle = issueTitle; }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public String getDeveloperName() { return developerName; }
    public void setDeveloperName(String developerName) { this.developerName = developerName; }

    public Boolean getMatchedTopSuggestion() { return matchedTopSuggestion; }
    public void setMatchedTopSuggestion(Boolean matchedTopSuggestion) { this.matchedTopSuggestion = matchedTopSuggestion; }

    public String getDecidedByEmail() { return decidedByEmail; }
    public void setDecidedByEmail(String decidedByEmail) { this.decidedByEmail = decidedByEmail; }

    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }
}
