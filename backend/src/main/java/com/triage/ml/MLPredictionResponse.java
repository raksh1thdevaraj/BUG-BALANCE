package com.triage.ml;

public class MLPredictionResponse {
    private String issueType;
    private Double issueTypeConfidence;
    private String priority;
    private Double priorityConfidence;
    private Double overallConfidence;
    private String triageStatus;
    private String warning;

    public MLPredictionResponse() {}

    public MLPredictionResponse(String issueType, Double issueTypeConfidence, String priority,
                                Double priorityConfidence, Double overallConfidence,
                                String triageStatus, String warning) {
        this.issueType = issueType;
        this.issueTypeConfidence = issueTypeConfidence;
        this.priority = priority;
        this.priorityConfidence = priorityConfidence;
        this.overallConfidence = overallConfidence;
        this.triageStatus = triageStatus;
        this.warning = warning;
    }

    public String getIssueType() { return issueType; }
    public void setIssueType(String issueType) { this.issueType = issueType; }

    public Double getIssueTypeConfidence() { return issueTypeConfidence; }
    public void setIssueTypeConfidence(Double issueTypeConfidence) { this.issueTypeConfidence = issueTypeConfidence; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public Double getPriorityConfidence() { return priorityConfidence; }
    public void setPriorityConfidence(Double priorityConfidence) { this.priorityConfidence = priorityConfidence; }

    public Double getOverallConfidence() { return overallConfidence; }
    public void setOverallConfidence(Double overallConfidence) { this.overallConfidence = overallConfidence; }

    public String getTriageStatus() { return triageStatus; }
    public void setTriageStatus(String triageStatus) { this.triageStatus = triageStatus; }

    public String getWarning() { return warning; }
    public void setWarning(String warning) { this.warning = warning; }
}
