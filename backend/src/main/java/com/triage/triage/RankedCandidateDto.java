package com.triage.triage;

import java.util.List;

public class RankedCandidateDto {

    private Long developerId;
    private String displayName;
    private int rank;
    private double expertiseScore;
    private double similarityScore;
    private double componentMatchScore;
    private double labelMatchScore;
    private double workloadScore; // Normalized workload ratio
    private double workloadPenalty; // Lambda * max(0, normalizedWorkload)
    private double finalScore;
    private List<String> explanationBullets;
    private List<String> topHistoricalFixes;
    private boolean isBroadMatch;

    public RankedCandidateDto() {}

    public RankedCandidateDto(Long developerId, String displayName, int rank,
                              double expertiseScore, double similarityScore, double componentMatchScore,
                              double labelMatchScore, double workloadScore, double workloadPenalty,
                              double finalScore, List<String> explanationBullets,
                              List<String> topHistoricalFixes, boolean isBroadMatch) {
        this.developerId = developerId;
        this.displayName = displayName;
        this.rank = rank;
        this.expertiseScore = expertiseScore;
        this.similarityScore = similarityScore;
        this.componentMatchScore = componentMatchScore;
        this.labelMatchScore = labelMatchScore;
        this.workloadScore = workloadScore;
        this.workloadPenalty = workloadPenalty;
        this.finalScore = finalScore;
        this.explanationBullets = explanationBullets;
        this.topHistoricalFixes = topHistoricalFixes;
        this.isBroadMatch = isBroadMatch;
    }

    // Convenience constructor for legacy callers
    public RankedCandidateDto(Long developerId, String displayName, int rank,
                              double expertiseScore, double workloadScore, double finalScore,
                              List<String> explanationBullets, boolean isBroadMatch) {
        this(developerId, displayName, rank, expertiseScore, expertiseScore * 0.5, expertiseScore * 0.5, 0.0, workloadScore, Math.max(0, workloadScore * 0.3), finalScore, explanationBullets, List.of(), isBroadMatch);
    }

    public Long getDeveloperId() { return developerId; }
    public void setDeveloperId(Long developerId) { this.developerId = developerId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public double getExpertiseScore() { return expertiseScore; }
    public void setExpertiseScore(double expertiseScore) { this.expertiseScore = expertiseScore; }

    public double getSimilarityScore() { return similarityScore; }
    public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }

    public double getComponentMatchScore() { return componentMatchScore; }
    public void setComponentMatchScore(double componentMatchScore) { this.componentMatchScore = componentMatchScore; }

    public double getLabelMatchScore() { return labelMatchScore; }
    public void setLabelMatchScore(double labelMatchScore) { this.labelMatchScore = labelMatchScore; }

    public double getWorkloadScore() { return workloadScore; }
    public void setWorkloadScore(double workloadScore) { this.workloadScore = workloadScore; }

    public double getWorkloadPenalty() { return workloadPenalty; }
    public void setWorkloadPenalty(double workloadPenalty) { this.workloadPenalty = workloadPenalty; }

    public double getFinalScore() { return finalScore; }
    public void setFinalScore(double finalScore) { this.finalScore = finalScore; }

    public List<String> getExplanationBullets() { return explanationBullets; }
    public void setExplanationBullets(List<String> explanationBullets) { this.explanationBullets = explanationBullets; }

    public List<String> getTopHistoricalFixes() { return topHistoricalFixes; }
    public void setTopHistoricalFixes(List<String> topHistoricalFixes) { this.topHistoricalFixes = topHistoricalFixes; }

    public boolean isBroadMatch() { return isBroadMatch; }
    public void setBroadMatch(boolean broadMatch) { isBroadMatch = broadMatch; }
}
