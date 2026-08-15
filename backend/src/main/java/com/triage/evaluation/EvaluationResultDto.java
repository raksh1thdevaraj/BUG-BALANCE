package com.triage.evaluation;

import java.time.Instant;

public class EvaluationResultDto {

    private Long runId;
    private String strategy;
    private Double lambdaValue;
    private double top1Accuracy;
    private double top3Accuracy;
    private double top5Accuracy;
    private double workloadVariance;
    private double giniCoefficient;
    private Instant runAt;

    public EvaluationResultDto() {}

    public EvaluationResultDto(Long runId, String strategy, Double lambdaValue, double top1Accuracy, double top3Accuracy, double top5Accuracy, double workloadVariance, double giniCoefficient, Instant runAt) {
        this.runId = runId;
        this.strategy = strategy;
        this.lambdaValue = lambdaValue;
        this.top1Accuracy = top1Accuracy;
        this.top3Accuracy = top3Accuracy;
        this.top5Accuracy = top5Accuracy;
        this.workloadVariance = workloadVariance;
        this.giniCoefficient = giniCoefficient;
        this.runAt = runAt;
    }

    public static EvaluationResultDto fromEntity(EvaluationResult result) {
        EvaluationRun run = result.getEvaluationRun();
        return new EvaluationResultDto(
                run.getId(),
                run.getStrategy(),
                run.getLambdaValue(),
                result.getTop1Accuracy(),
                result.getTop3Accuracy(),
                result.getTop5Accuracy(),
                result.getWorkloadVariance(),
                result.getGiniCoefficient(),
                run.getRunAt()
        );
    }

    public Long getRunId() { return runId; }
    public void setRunId(Long runId) { this.runId = runId; }

    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }

    public Double getLambdaValue() { return lambdaValue; }
    public void setLambdaValue(Double lambdaValue) { this.lambdaValue = lambdaValue; }

    public double getTop1Accuracy() { return top1Accuracy; }
    public void setTop1Accuracy(double top1Accuracy) { this.top1Accuracy = top1Accuracy; }

    public double getTop3Accuracy() { return top3Accuracy; }
    public void setTop3Accuracy(double top3Accuracy) { this.top3Accuracy = top3Accuracy; }

    public double getTop5Accuracy() { return top5Accuracy; }
    public void setTop5Accuracy(double top5Accuracy) { this.top5Accuracy = top5Accuracy; }

    public double getWorkloadVariance() { return workloadVariance; }
    public void setWorkloadVariance(double workloadVariance) { this.workloadVariance = workloadVariance; }

    public double getGiniCoefficient() { return giniCoefficient; }
    public void setGiniCoefficient(double giniCoefficient) { this.giniCoefficient = giniCoefficient; }

    public Instant getRunAt() { return runAt; }
    public void setRunAt(Instant runAt) { this.runAt = runAt; }
}
