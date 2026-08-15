package com.triage.evaluation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricsCalculatorTest {

    private MetricsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new MetricsCalculator();
    }

    @Test
    void testCalculateTopKAccuracy() {
        List<Boolean> matches = List.of(true, false, true, true, false);
        double accuracy = calculator.calculateTopKAccuracy(matches);
        assertEquals(0.6, accuracy, 0.001);
    }

    @Test
    void testCalculateWorkloadVariance() {
        List<Integer> loads = List.of(2, 2, 2, 2);
        double variance = calculator.calculateWorkloadVariance(loads);
        assertEquals(0.0, variance, 0.001);

        List<Integer> imbalancedLoads = List.of(0, 10);
        double imbalancedVar = calculator.calculateWorkloadVariance(imbalancedLoads);
        assertEquals(25.0, imbalancedVar, 0.001);
    }

    @Test
    void testCalculateGiniCoefficient() {
        List<Integer> equalLoads = List.of(5, 5, 5, 5);
        double giniEqual = calculator.calculateGiniCoefficient(equalLoads);
        assertEquals(0.0, giniEqual, 0.001);

        List<Integer> imbalancedLoads = List.of(0, 10);
        double giniImbalanced = calculator.calculateGiniCoefficient(imbalancedLoads);
        assertEquals(0.5, giniImbalanced, 0.001);
    }
}
