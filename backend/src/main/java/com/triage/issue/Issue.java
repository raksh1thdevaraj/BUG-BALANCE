package com.triage.issue;

import com.triage.developer.Developer;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "issue")
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_id")
    private String externalId;

    @Column(length = 50)
    private String source = "GITHUB";

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "component_id")
    private Component component;

    @Column(nullable = false, length = 50)
    private String status = "OPEN";

    @Column(length = 50)
    private String priority = "MEDIUM";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "closed_at")
    private Instant closedAt;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actual_fixer_id")
    private Developer actualFixer;

    @Column(name = "issue_type", length = 50)
    private String issueType = "BUG";

    @Column(name = "issue_type_confidence")
    private Double issueTypeConfidence = 0.0;

    @Column(name = "priority_confidence")
    private Double priorityConfidence = 0.0;

    @Column(name = "overall_confidence")
    private Double overallConfidence = 0.0;

    @Column(name = "triage_status", length = 50)
    private String triageStatus = "AUTO_TRIAGED";

    public Issue() {}

    public Issue(Long id, String externalId, String source, String title, String description,
                 Component component, String status, String priority, Instant createdAt,
                 Instant closedAt, Developer actualFixer) {
        this.id = id;
        this.externalId = externalId;
        this.source = source != null ? source : "GITHUB";
        this.title = title;
        this.description = description;
        this.component = component;
        this.status = status != null ? status : "OPEN";
        this.priority = priority != null ? priority : "MEDIUM";
        this.createdAt = createdAt != null ? createdAt : Instant.now();
        this.closedAt = closedAt;
        this.actualFixer = actualFixer;
    }

    public static IssueBuilder builder() {
        return new IssueBuilder();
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

    public Developer getActualFixer() { return actualFixer; }
    public void setActualFixer(Developer actualFixer) { this.actualFixer = actualFixer; }

    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }

    public Double getIssueTypeConfidence() { return issueTypeConfidence; }
    public void setIssueTypeConfidence(Double issueTypeConfidence) { this.issueTypeConfidence = issueTypeConfidence; }

    public Double getPriorityConfidence() { return priorityConfidence; }
    public void setPriorityConfidence(Double priorityConfidence) { this.priorityConfidence = priorityConfidence; }

    public Double getOverallConfidence() { return overallConfidence; }
    public void setOverallConfidence(Double overallConfidence) { this.overallConfidence = overallConfidence; }

    public String getTriageStatus() { return triageStatus; }
    public void setTriageStatus(String triageStatus) { this.triageStatus = triageStatus; }

    public static class IssueBuilder {
        private Long id;
        private String externalId;
        private String source = "GITHUB";
        private String title;
        private String description;
        private Component component;
        private String status = "OPEN";
        private String priority = "MEDIUM";
        private Instant createdAt = Instant.now();
        private Instant closedAt;
        private Developer actualFixer;

        IssueBuilder() {}

        public IssueBuilder id(Long id) { this.id = id; return this; }
        public IssueBuilder externalId(String externalId) { this.externalId = externalId; return this; }
        public IssueBuilder source(String source) { this.source = source; return this; }
        public IssueBuilder title(String title) { this.title = title; return this; }
        public IssueBuilder description(String description) { this.description = description; return this; }
        public IssueBuilder component(Component component) { this.component = component; return this; }
        public IssueBuilder status(String status) { this.status = status; return this; }
        public IssueBuilder priority(String priority) { this.priority = priority; return this; }
        public IssueBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public IssueBuilder closedAt(Instant closedAt) { this.closedAt = closedAt; return this; }
        public IssueBuilder actualFixer(Developer actualFixer) { this.actualFixer = actualFixer; return this; }

        public Issue build() {
            return new Issue(id, externalId, source, title, description, component, status, priority, createdAt, closedAt, actualFixer);
        }
    }
}
