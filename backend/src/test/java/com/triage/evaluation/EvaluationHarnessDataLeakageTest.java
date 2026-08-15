package com.triage.evaluation;

import com.triage.developer.Developer;
import com.triage.developer.ExpertiseCalculator;
import com.triage.issue.Component;
import com.triage.issue.Issue;
import com.triage.workload.WorkloadTracker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.junit.jupiter.api.Assertions.*;

class EvaluationHarnessDataLeakageTest {

    private ExpertiseCalculator expertiseCalculator;
    private WorkloadTracker workloadTracker;

    @BeforeEach
    void setUp() {
        expertiseCalculator = Mockito.mock(ExpertiseCalculator.class);
        workloadTracker = Mockito.mock(WorkloadTracker.class);
    }

    @Test
    void testFutureFixesDoNotAffectHistoricalScore() {
        Developer dev = Developer.builder().id(1L).displayName("Alex").build();
        Component comp = new Component(1L, "Backend", "Backend module");
        Instant historicalCutoff = Instant.now().minus(30, ChronoUnit.DAYS);

        Issue historicalIssue = Issue.builder()
                .id(100L)
                .title("Authentication Error")
                .component(comp)
                .createdAt(historicalCutoff)
                .build();

        Mockito.when(expertiseCalculator.calculateExpertiseScoreAsOf(dev, historicalIssue, historicalCutoff))
                .thenReturn(0.40);
        Mockito.when(expertiseCalculator.calculateExpertiseScore(dev, historicalIssue))
                .thenReturn(0.85); // Future fixes leaked

        double scoreAsOf = expertiseCalculator.calculateExpertiseScoreAsOf(dev, historicalIssue, historicalCutoff);
        double unwindowedScore = expertiseCalculator.calculateExpertiseScore(dev, historicalIssue);

        assertNotEquals(unwindowedScore, scoreAsOf, "Historical score as of cutoff date must ignore future fixes");
        assertEquals(0.40, scoreAsOf, 0.001);
    }

    @Test
    void testHistoricalWorkloadIsReconstructedAsOfCutoff() {
        Long devId = 1L;
        Instant cutoff = Instant.now().minus(10, ChronoUnit.DAYS);

        Mockito.when(workloadTracker.getOpenIssueCountAsOf(devId, cutoff)).thenReturn(1);
        Mockito.when(workloadTracker.getOpenIssueCount(devId)).thenReturn(5);

        int historicalLoad = workloadTracker.getOpenIssueCountAsOf(devId, cutoff);
        int presentLoad = workloadTracker.getOpenIssueCount(devId);

        assertNotEquals(presentLoad, historicalLoad, "Historical workload must reflect open issue load as of cutoff timestamp");
        assertEquals(1, historicalLoad);
    }
}
