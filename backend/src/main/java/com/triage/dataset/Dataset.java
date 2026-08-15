package com.triage.dataset;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "dataset")
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "source_type", nullable = false)
    private String sourceType;

    @Column(name = "repository_url")
    private String repositoryUrl;

    @Column(name = "total_records", nullable = false)
    private int totalRecords;

    @Column(name = "valid_records", nullable = false)
    private int validRecords;

    @Column(name = "quality_score", nullable = false)
    private double qualityScore;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Dataset() {}

    public Dataset(Long id, String name, String sourceType, String repositoryUrl, int totalRecords, int validRecords, double qualityScore, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.sourceType = sourceType;
        this.repositoryUrl = repositoryUrl;
        this.totalRecords = totalRecords;
        this.validRecords = validRecords;
        this.qualityScore = qualityScore;
        this.createdAt = createdAt != null ? createdAt : Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSourceType() { return sourceType; }
    public void setSourceType(String sourceType) { this.sourceType = sourceType; }

    public String getRepositoryUrl() { return repositoryUrl; }
    public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }

    public int getTotalRecords() { return totalRecords; }
    public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

    public int getValidRecords() { return validRecords; }
    public void setValidRecords(int validRecords) { this.validRecords = validRecords; }

    public double getQualityScore() { return qualityScore; }
    public void setQualityScore(double qualityScore) { this.qualityScore = qualityScore; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
