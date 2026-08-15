package com.triage.dataset;

import java.util.Map;

public class DatasetQualityReportDto {

    private Long datasetId;
    private String datasetName;
    private int totalRecords;
    private int validRecords;
    private int rejectedRecords;
    private int resolvedRecords;
    private int unresolvedRecords;
    private int uniqueDevelopersCount;
    private double missingAssigneePercentage;
    private double missingDescriptionPercentage;
    private double duplicatePercentage;
    private double qualityScore;
    private Map<String, Integer> bugsPerDeveloper;
    private Map<String, Integer> bugsPerComponent;

    public DatasetQualityReportDto() {}

    public DatasetQualityReportDto(Long datasetId, String datasetName, int totalRecords, int validRecords, int rejectedRecords, int resolvedRecords, int unresolvedRecords, int uniqueDevelopersCount, double missingAssigneePercentage, double missingDescriptionPercentage, double duplicatePercentage, double qualityScore, Map<String, Integer> bugsPerDeveloper, Map<String, Integer> bugsPerComponent) {
        this.datasetId = datasetId;
        this.datasetName = datasetName;
        this.totalRecords = totalRecords;
        this.validRecords = validRecords;
        this.rejectedRecords = rejectedRecords;
        this.resolvedRecords = resolvedRecords;
        this.unresolvedRecords = unresolvedRecords;
        this.uniqueDevelopersCount = uniqueDevelopersCount;
        this.missingAssigneePercentage = missingAssigneePercentage;
        this.missingDescriptionPercentage = missingDescriptionPercentage;
        this.duplicatePercentage = duplicatePercentage;
        this.qualityScore = qualityScore;
        this.bugsPerDeveloper = bugsPerDeveloper;
        this.bugsPerComponent = bugsPerComponent;
    }

    public Long getDatasetId() { return datasetId; }
    public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }

    public String getDatasetName() { return datasetName; }
    public void setDatasetName(String datasetName) { this.datasetName = datasetName; }

    public int getTotalRecords() { return totalRecords; }
    public void setTotalRecords(int totalRecords) { this.totalRecords = totalRecords; }

    public int getValidRecords() { return validRecords; }
    public void setValidRecords(int validRecords) { this.validRecords = validRecords; }

    public int getRejectedRecords() { return rejectedRecords; }
    public void setRejectedRecords(int rejectedRecords) { this.rejectedRecords = rejectedRecords; }

    public int getResolvedRecords() { return resolvedRecords; }
    public void setResolvedRecords(int resolvedRecords) { this.resolvedRecords = resolvedRecords; }

    public int getUnresolvedRecords() { return unresolvedRecords; }
    public void setUnresolvedRecords(int unresolvedRecords) { this.unresolvedRecords = unresolvedRecords; }

    public int getUniqueDevelopersCount() { return uniqueDevelopersCount; }
    public void setUniqueDevelopersCount(int uniqueDevelopersCount) { this.uniqueDevelopersCount = uniqueDevelopersCount; }

    public double getMissingAssigneePercentage() { return missingAssigneePercentage; }
    public void setMissingAssigneePercentage(double missingAssigneePercentage) { this.missingAssigneePercentage = missingAssigneePercentage; }

    public double getMissingDescriptionPercentage() { return missingDescriptionPercentage; }
    public void setMissingDescriptionPercentage(double missingDescriptionPercentage) { this.missingDescriptionPercentage = missingDescriptionPercentage; }

    public double getDuplicatePercentage() { return duplicatePercentage; }
    public void setDuplicatePercentage(double duplicatePercentage) { this.duplicatePercentage = duplicatePercentage; }

    public double getQualityScore() { return qualityScore; }
    public void setQualityScore(double qualityScore) { this.qualityScore = qualityScore; }

    public Map<String, Integer> getBugsPerDeveloper() { return bugsPerDeveloper; }
    public void setBugsPerDeveloper(Map<String, Integer> bugsPerDeveloper) { this.bugsPerDeveloper = bugsPerDeveloper; }

    public Map<String, Integer> getBugsPerComponent() { return bugsPerComponent; }
    public void setBugsPerComponent(Map<String, Integer> bugsPerComponent) { this.bugsPerComponent = bugsPerComponent; }
}
