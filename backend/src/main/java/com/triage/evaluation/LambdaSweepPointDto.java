package com.triage.evaluation;

public class LambdaSweepPointDto {

    private double lambda;
    private double top3Accuracy;
    private double workloadVariance;
    private double giniCoefficient;

    public LambdaSweepPointDto() {}

    public LambdaSweepPointDto(double lambda, double top3Accuracy, double workloadVariance, double giniCoefficient) {
        this.lambda = lambda;
        this.top3Accuracy = top3Accuracy;
        this.workloadVariance = workloadVariance;
        this.giniCoefficient = giniCoefficient;
    }

    public double getLambda() { return lambda; }
    public void setLambda(double lambda) { this.lambda = lambda; }

    public double getTop3Accuracy() { return top3Accuracy; }
    public void setTop3Accuracy(double top3Accuracy) { this.top3Accuracy = top3Accuracy; }

    public double getWorkloadVariance() { return workloadVariance; }
    public void setWorkloadVariance(double workloadVariance) { this.workloadVariance = workloadVariance; }

    public double getGiniCoefficient() { return giniCoefficient; }
    public void setGiniCoefficient(double giniCoefficient) { this.giniCoefficient = giniCoefficient; }
}
