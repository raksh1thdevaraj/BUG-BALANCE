package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.developer.ExpertiseCalculator;
import com.triage.issue.Component;
import com.triage.issue.Issue;
import com.triage.workload.WorkloadTracker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WorkloadAwareStrategyTest {

    private ExpertiseCalculator expertiseCalculator;
    private WorkloadTracker workloadTracker;
    private ExplanationBuilder explanationBuilder;
    private com.triage.issue.IssueRepository issueRepository;
    private WorkloadAwareStrategy strategy;

    @BeforeEach
    void setUp() {
        expertiseCalculator = mock(ExpertiseCalculator.class);
        workloadTracker = mock(WorkloadTracker.class);
        explanationBuilder = mock(ExplanationBuilder.class);
        issueRepository = mock(com.triage.issue.IssueRepository.class);
        when(issueRepository.findAll()).thenReturn(List.of());
        strategy = new WorkloadAwareStrategy(expertiseCalculator, workloadTracker, explanationBuilder, issueRepository);
    }

    @Test
    void testRankCandidates_WorkloadPenaltyApplied() {
        Component comp = new Component(1L, "Backend", "Backend Services");
        Issue issue = new Issue(101L, "GH-101", "GITHUB", "Fix Database Timeout", "Description", comp, "OPEN", "HIGH", null, null, null);

        Developer dev1 = new Developer(1L, null, "Dev 1 (Busy Expert)", true, null, null);
        Developer dev2 = new Developer(2L, null, "Dev 2 (Available Expert)", true, null, null);

        when(expertiseCalculator.calculateExpertiseScore(dev1, issue)).thenReturn(0.85);
        when(expertiseCalculator.calculateExpertiseScore(dev2, issue)).thenReturn(0.80);

        when(workloadTracker.getOpenIssueCount(1L)).thenReturn(5);
        when(workloadTracker.getOpenIssueCount(2L)).thenReturn(1);
        when(workloadTracker.getTeamAverageOpenIssues()).thenReturn(2.0);
        when(workloadTracker.getNormalizedWorkload(1L)).thenReturn(1.5); // dev1 is 150% over avg
        when(workloadTracker.getNormalizedWorkload(2L)).thenReturn(-0.5); // dev2 is below avg

        when(explanationBuilder.buildExplanationBullets(any(), any(), anyDouble(), anyDouble(), anyInt(), anyDouble(), anyDouble()))
                .thenReturn(List.of("Explanation bullet"));

        List<RankedCandidateDto> results = strategy.rankCandidates(issue, List.of(dev1, dev2), 0.3, 5);

        assertNotNull(results);
        assertEquals(2, results.size());
        // Dev 2 should rank #1 because Dev 1 was penalized for heavy workload:
        // Dev 1 finalScore = 0.85 - (0.3 * 1.5) = 0.40
        // Dev 2 finalScore = 0.80 - (0.3 * 0.0) = 0.80
        assertEquals(2L, results.get(0).getDeveloperId());
        assertEquals(1L, results.get(1).getDeveloperId());
    }

    @Test
    void testRankCandidates_EmptyCandidates() {
        Issue issue = new Issue(102L, "GH-102", "GITHUB", "Title", "Desc", null, "OPEN", "MEDIUM", null, null, null);
        List<RankedCandidateDto> results = strategy.rankCandidates(issue, List.of(), 0.3, 5);
        assertTrue(results.isEmpty());
    }
}
