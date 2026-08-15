package com.triage.feature;

import com.triage.issue.Issue;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "issue_feature_vector")
public class IssueFeatureVector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issue_id", nullable = false, unique = true)
    private Issue issue;

    @Column(name = "vector_json", nullable = false, columnDefinition = "TEXT")
    private String vectorJson;

    @Column(name = "computed_at", nullable = false)
    private Instant computedAt = Instant.now();

    public IssueFeatureVector() {}

    public IssueFeatureVector(Long id, Issue issue, String vectorJson, Instant computedAt) {
        this.id = id;
        this.issue = issue;
        this.vectorJson = vectorJson;
        this.computedAt = computedAt != null ? computedAt : Instant.now();
    }

    public static IssueFeatureVectorBuilder builder() {
        return new IssueFeatureVectorBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Issue getIssue() { return issue; }
    public void setIssue(Issue issue) { this.issue = issue; }

    public String getVectorJson() { return vectorJson; }
    public void setVectorJson(String vectorJson) { this.vectorJson = vectorJson; }

    public Instant getComputedAt() { return computedAt; }
    public void setComputedAt(Instant computedAt) { this.computedAt = computedAt; }

    public static class IssueFeatureVectorBuilder {
        private Long id;
        private Issue issue;
        private String vectorJson;
        private Instant computedAt = Instant.now();

        IssueFeatureVectorBuilder() {}

        public IssueFeatureVectorBuilder id(Long id) { this.id = id; return this; }
        public IssueFeatureVectorBuilder issue(Issue issue) { this.issue = issue; return this; }
        public IssueFeatureVectorBuilder vectorJson(String vectorJson) { this.vectorJson = vectorJson; return this; }
        public IssueFeatureVectorBuilder computedAt(Instant computedAt) { this.computedAt = computedAt; return this; }

        public IssueFeatureVector build() {
            return new IssueFeatureVector(id, issue, vectorJson, computedAt);
        }
    }
}
