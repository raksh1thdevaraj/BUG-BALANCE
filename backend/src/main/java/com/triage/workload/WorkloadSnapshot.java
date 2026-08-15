package com.triage.workload;

import com.triage.developer.Developer;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "workload_snapshot")
public class WorkloadSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "developer_id", nullable = false)
    private Developer developer;

    @Column(name = "open_issue_count", nullable = false)
    private Integer openIssueCount = 0;

    @Column(name = "captured_at", nullable = false)
    private Instant capturedAt = Instant.now();

    public WorkloadSnapshot() {}

    public WorkloadSnapshot(Long id, Developer developer, Integer openIssueCount, Instant capturedAt) {
        this.id = id;
        this.developer = developer;
        this.openIssueCount = openIssueCount != null ? openIssueCount : 0;
        this.capturedAt = capturedAt != null ? capturedAt : Instant.now();
    }

    public static WorkloadSnapshotBuilder builder() {
        return new WorkloadSnapshotBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Developer getDeveloper() { return developer; }
    public void setDeveloper(Developer developer) { this.developer = developer; }

    public Integer getOpenIssueCount() { return openIssueCount; }
    public void setOpenIssueCount(Integer openIssueCount) { this.openIssueCount = openIssueCount; }

    public Instant getCapturedAt() { return capturedAt; }
    public void setCapturedAt(Instant capturedAt) { this.capturedAt = capturedAt; }

    public static class WorkloadSnapshotBuilder {
        private Long id;
        private Developer developer;
        private Integer openIssueCount = 0;
        private Instant capturedAt = Instant.now();

        WorkloadSnapshotBuilder() {}

        public WorkloadSnapshotBuilder id(Long id) { this.id = id; return this; }
        public WorkloadSnapshotBuilder developer(Developer developer) { this.developer = developer; return this; }
        public WorkloadSnapshotBuilder openIssueCount(Integer openIssueCount) { this.openIssueCount = openIssueCount; return this; }
        public WorkloadSnapshotBuilder capturedAt(Instant capturedAt) { this.capturedAt = capturedAt; return this; }

        public WorkloadSnapshot build() {
            return new WorkloadSnapshot(id, developer, openIssueCount, capturedAt);
        }
    }
}
