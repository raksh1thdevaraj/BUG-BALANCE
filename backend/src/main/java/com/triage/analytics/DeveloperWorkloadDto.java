package com.triage.analytics;

public class DeveloperWorkloadDto {

    private Long developerId;
    private String displayName;
    private int openIssueCount;
    private double teamAverage;
    private double normalizedWorkload;
    private boolean overloaded;

    public DeveloperWorkloadDto() {}

    public DeveloperWorkloadDto(Long developerId, String displayName, int openIssueCount, double teamAverage, double normalizedWorkload, boolean overloaded) {
        this.developerId = developerId;
        this.displayName = displayName;
        this.openIssueCount = openIssueCount;
        this.teamAverage = teamAverage;
        this.normalizedWorkload = normalizedWorkload;
        this.overloaded = overloaded;
    }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public int getOpenIssueCount() { return openIssueCount; }
    public void setOpenIssueCount(int openIssueCount) { this.openIssueCount = openIssueCount; }

    public double getTeamAverage() { return teamAverage; }
    public void setTeamAverage(double teamAverage) { this.teamAverage = teamAverage; }

    public double getNormalizedWorkload() { return normalizedWorkload; }
    public void setNormalizedWorkload(double normalizedWorkload) { this.normalizedWorkload = normalizedWorkload; }

    public boolean isOverloaded() { return overloaded; }
    public void setOverloaded(boolean overloaded) { this.overloaded = overloaded; }
}
