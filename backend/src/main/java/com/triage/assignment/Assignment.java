package com.triage.assignment;

import com.triage.developer.Developer;
import com.triage.issue.Issue;
import com.triage.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "assignment")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "issue_id", nullable = false, unique = true)
    private Issue issue;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Column(name = "matched_top_suggestion", nullable = false)
    private Boolean matchedTopSuggestion = false;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "decided_by")
    private User decidedBy;

    @Column(name = "decided_at", nullable = false)
    private Instant decidedAt = Instant.now();

    public Assignment() {}

    public Assignment(Long id, Issue issue, Developer developer, Boolean matchedTopSuggestion, User decidedBy, Instant decidedAt) {
        this.id = id;
        this.issue = issue;
        this.developer = developer;
        this.matchedTopSuggestion = matchedTopSuggestion != null ? matchedTopSuggestion : false;
        this.decidedBy = decidedBy;
        this.decidedAt = decidedAt != null ? decidedAt : Instant.now();
    }

    public static AssignmentBuilder builder() {
        return new AssignmentBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Issue getIssue() { return issue; }
    public void setIssue(Issue issue) { this.issue = issue; }

    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }

    public Boolean getMatchedTopSuggestion() { return matchedTopSuggestion; }
    public void setMatchedTopSuggestion(Boolean matchedTopSuggestion) { this.matchedTopSuggestion = matchedTopSuggestion; }

    public User getDecidedBy() { return decidedBy; }
    public void setDecidedBy(User decidedBy) { this.decidedBy = decidedBy; }

    public Instant getDecidedAt() { return decidedAt; }
    public void setDecidedAt(Instant decidedAt) { this.decidedAt = decidedAt; }

    public static class AssignmentBuilder {
        private Long id;
        private Issue issue;
        private Developer developer;
        private Boolean matchedTopSuggestion = false;
        private User decidedBy;
        private Instant decidedAt = Instant.now();

        AssignmentBuilder() {}

        public AssignmentBuilder id(Long id) { this.id = id; return this; }
        public AssignmentBuilder issue(Issue issue) { this.issue = issue; return this; }
        public AssignmentBuilder developer(Developer developer) { this.developer = developer; return this; }
        public AssignmentBuilder matchedTopSuggestion(Boolean matchedTopSuggestion) { this.matchedTopSuggestion = matchedTopSuggestion; return this; }
        public AssignmentBuilder decidedBy(User decidedBy) { this.decidedBy = decidedBy; return this; }
        public AssignmentBuilder decidedAt(Instant decidedAt) { this.decidedAt = decidedAt; return this; }

        public Assignment build() {
            return new Assignment(id, issue, developer, matchedTopSuggestion, decidedBy, decidedAt);
        }
    }
}
