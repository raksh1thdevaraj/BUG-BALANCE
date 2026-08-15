package com.triage.dataset;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "dataset_record")
public class DatasetRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dataset_id", nullable = false)
    private Dataset dataset;

    @Column(name = "external_id", nullable = false)
    private String externalId;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "component")
    private String component;

    @Column(name = "priority")
    private String priority;

    @Column(name = "severity")
    private String severity;

    @Column(name = "status")
    private String status;

    @Column(name = "assignee")
    private String assignee;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "is_valid", nullable = false)
    private Boolean isValid = true;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    public DatasetRecord() {}

    public DatasetRecord(Long id, Dataset dataset, String externalId, String title, String description, String component, String priority, String severity, String status, String assignee, Instant createdAt, Instant closedAt, Boolean isValid, String rejectionReason) {
        this.id = id;
        this.dataset = dataset;
        this.externalId = externalId;
        this.title = title;
        this.description = description;
        this.component = component;
        this.priority = priority;
        this.severity = severity;
        this.status = status;
        this.assignee = assignee;
        this.createdAt = createdAt;
        this.closedAt = closedAt;
        this.isValid = isValid != null ? isValid : true;
        this.rejectionReason = rejectionReason;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Dataset getDataset() { return dataset; }
    public void setDataset(Dataset dataset) { this.dataset = dataset; }

    public String getExternalId() { return externalId; }
    public void setExternalId(String externalId) { this.externalId = externalId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getComponent() { return component; }
    public void setComponent(String component) { this.component = component; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAssignee() { return assignee; }
    public void setAssignee(String assignee) { this.assignee = assignee; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getClosedAt() { return closedAt; }
    public void setClosedAt(Instant closedAt) { this.closedAt = closedAt; }

    public Boolean getIsValid() { return isValid; }
    public void setIsValid(Boolean isValid) { this.isValid = isValid; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
