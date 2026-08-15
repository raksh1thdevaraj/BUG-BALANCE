package com.triage.evaluation;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MetricsCalculator {

    public double calculateTopKAccuracy(List<Boolean> isTopKMatches) {
        if (isTopKMatches == null || isTopKMatches.isEmpty()) {
            return 0.0;
        }

        long matches = isTopKMatches.stream().filter(Boolean::booleanValue).count();
        return Math.round(((double) matches / isTopKMatches.size()) * 1000.0) / 1000.0;
    }

    public double calculateWorkloadVariance(List<Integer> developerLoads) {
        if (developerLoads == null || developerLoads.size() <= 1) {
            return 0.0;
        }

        double mean = developerLoads.stream().mapToInt(Integer::intValue).average().orElse(0.0);
        double sumSqDiff = 0.0;

        for (int load : developerLoads) {
            double diff = load - mean;
            sumSqDiff += diff * diff;
        }

        double variance = sumSqDiff / developerLoads.size();
        return Math.round(variance * 1000.0) / 1000.0;
    }

    public double calculateGiniCoefficient(List<Integer> developerLoads) {
        if (developerLoads == null || developerLoads.isEmpty()) {
            return 0.0;
        }

        int n = developerLoads.size();
        double sumDiffs = 0.0;
        double sumLoads = 0.0;

        for (int i = 0; i < n; i++) {
            sumLoads += developerLoads.get(i);
            for (int j = 0; j < n; j++) {
                sumDiffs += Math.abs(developerLoads.get(i) - developerLoads.get(j));
            }
        }

        if (sumLoads == 0.0) {
            return 0.0;
        }

        double gini = sumDiffs / (2.0 * n * sumLoads);
        return Math.round(gini * 1000.0) / 1000.0;
    }
}
