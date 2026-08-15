package com.triage.github;

import com.triage.developer.Developer;
import com.triage.issue.Issue;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "triage_prediction_record")
public class TriagePredictionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "issue_id", nullable = false)
    private Issue issue;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "predicted_developer_id")
    private Developer predictedDeveloper;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "actual_fixer_id")
    private Developer actualFixer;

    @Column(name = "confidence_score", nullable = false)
    private double confidenceScore;

    @Column(name = "is_correct")
    private Boolean isCorrect;

    @Column(name = "prediction_timestamp", nullable = false)
    private Instant predictionTimestamp = Instant.now();

    @Column(name = "resolution_timestamp")
    private Instant resolutionTimestamp;

    @Column(name = "predicted_issue_type", length = 50)
    private String predictedIssueType;

    @Column(name = "predicted_priority", length = 50)
    private String predictedPriority;

    @Column(name = "issue_type_confidence")
    private Double issueTypeConfidence = 0.0;

    @Column(name = "priority_confidence")
    private Double priorityConfidence = 0.0;

    @Column(name = "overall_confidence")
    private Double overallConfidence = 0.0;

    @Column(name = "triage_status", length = 50)
    private String triageStatus;

    @Column(name = "developer_match_score")
    private Double developerMatchScore = 0.0;

    @Column(name = "developer_ranking_json", columnDefinition = "TEXT")
    private String developerRankingJson;

    public TriagePredictionRecord() {}

    public TriagePredictionRecord(Long id, Issue issue, Developer predictedDeveloper, Developer actualFixer, double confidenceScore, Boolean isCorrect, Instant predictionTimestamp, Instant resolutionTimestamp) {
        this.id = id;
        this.issue = issue;
        this.predictedDeveloper = predictedDeveloper;
        this.actualFixer = actualFixer;
        this.confidenceScore = confidenceScore;
        this.isCorrect = isCorrect;
        this.predictionTimestamp = predictionTimestamp != null ? predictionTimestamp : Instant.now();
        this.resolutionTimestamp = resolutionTimestamp;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Issue getIssue() { return issue; }
    public void setIssue(Issue issue) { this.issue = issue; }

    public Developer getPredictedDeveloper() { return predictedDeveloper; }
    public void setPredictedDeveloper(Developer predictedDeveloper) { this.predictedDeveloper = predictedDeveloper; }

    public Developer getActualFixer() { return actualFixer; }
    public void setActualFixer(Developer actualFixer) { this.actualFixer = actualFixer; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }

    public Instant getPredictionTimestamp() { return predictionTimestamp; }
    public void setPredictionTimestamp(Instant predictionTimestamp) { this.predictionTimestamp = predictionTimestamp; }

    public Instant getResolutionTimestamp() { return resolutionTimestamp; }
    public void setResolutionTimestamp(Instant resolutionTimestamp) { this.resolutionTimestamp = resolutionTimestamp; }

    public String getPredictedIssueType() { return predictedIssueType; }
    public void setPredictedIssueType(String predictedIssueType) { this.predictedIssueType = predictedIssueType; }

    public String getPredictedPriority() { return predictedPriority; }
    public void setPredictedPriority(String predictedPriority) { this.predictedPriority = predictedPriority; }

    public Double getIssueTypeConfidence() { return issueTypeConfidence; }
    public void setIssueTypeConfidence(Double issueTypeConfidence) { this.issueTypeConfidence = issueTypeConfidence; }

    public Double getPriorityConfidence() { return priorityConfidence; }
    public void setPriorityConfidence(Double priorityConfidence) { this.priorityConfidence = priorityConfidence; }

    public Double getOverallConfidence() { return overallConfidence; }
    public void setOverallConfidence(Double overallConfidence) { this.overallConfidence = overallConfidence; }

    public String getTriageStatus() { return triageStatus; }
    public void setTriageStatus(String triageStatus) { this.triageStatus = triageStatus; }

    public Double getDeveloperMatchScore() { return developerMatchScore; }
    public void setDeveloperMatchScore(Double developerMatchScore) { this.developerMatchScore = developerMatchScore; }

    public String getDeveloperRankingJson() { return developerRankingJson; }
    public void setDeveloperRankingJson(String developerRankingJson) { this.developerRankingJson = developerRankingJson; }
}
