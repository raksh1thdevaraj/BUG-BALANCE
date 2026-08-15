package com.triage.evaluation;

import java.util.List;

public class EvaluationRequest {

    private List<String> strategies;
    private List<Double> lambdaValues;

    public EvaluationRequest() {}

    public EvaluationRequest(List<String> strategies, List<Double> lambdaValues) {
        this.strategies = strategies;
        this.lambdaValues = lambdaValues;
    }

    public List<String> getStrategies() { return strategies; }
    public void setStrategies(List<String> strategies) { this.strategies = strategies; }

    public List<Double> getLambdaValues() { return lambdaValues; }
    public void setLambdaValues(List<Double> lambdaValues) { this.lambdaValues = lambdaValues; }
}
