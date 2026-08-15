package com.triage.evaluation;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.Component;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.triage.RankedCandidateDto;
import com.triage.triage.RankingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class EvaluationHarnessTest {

    private IssueRepository issueRepository;
    private DeveloperRepository developerRepository;
    private EvaluationRunRepository runRepository;
    private EvaluationResultRepository resultRepository;
    private MetricsCalculator metricsCalculator;
    private RankingStrategy mockStrategy;
    private EvaluationHarness harness;

    @BeforeEach
    void setUp() {
        issueRepository = mock(IssueRepository.class);
        developerRepository = mock(DeveloperRepository.class);
        runRepository = mock(EvaluationRunRepository.class);
        resultRepository = mock(EvaluationResultRepository.class);
        metricsCalculator = new MetricsCalculator();
        mockStrategy = mock(RankingStrategy.class);

        when(mockStrategy.getStrategyName()).thenReturn("WORKLOAD_AWARE");

        harness = new EvaluationHarness(
                issueRepository,
                developerRepository,
                runRepository,
                resultRepository,
                metricsCalculator,
                List.of(mockStrategy)
        );
    }

    @Test
    void testRunFullEvaluationBatch() {
        Developer dev1 = new Developer(1L, null, "Dev 1", true, Instant.now(), "Java");
        Developer dev2 = new Developer(2L, null, "Dev 2", true, Instant.now(), "React");

        Component comp = new Component(1L, "Backend", "Desc");
        Issue issue1 = new Issue(101L, "GH-101", "GITHUB", "Title 1", "Desc", comp, "CLOSED", "HIGH", Instant.now().minus(10, ChronoUnit.DAYS), Instant.now().minus(5, ChronoUnit.DAYS), dev1);
        Issue issue2 = new Issue(102L, "GH-102", "GITHUB", "Title 2", "Desc", comp, "CLOSED", "MEDIUM", Instant.now().minus(8, ChronoUnit.DAYS), Instant.now().minus(3, ChronoUnit.DAYS), dev2);

        when(issueRepository.findAll()).thenReturn(List.of(issue1, issue2));
        when(developerRepository.findByIsActiveTrue()).thenReturn(List.of(dev1, dev2));

        RankedCandidateDto candidateDto = new RankedCandidateDto(1L, "Dev 1", 1, 0.9, 0.0, 0.9, List.of("Bullet"), false);
        when(mockStrategy.rankCandidates(any(), any(), anyDouble(), anyInt())).thenReturn(List.of(candidateDto));

        when(runRepository.save(any())).thenAnswer(invocation -> {
            EvaluationRun run = invocation.getArgument(0);
            run.setId(10L);
            return run;
        });

        when(resultRepository.save(any())).thenAnswer(invocation -> {
            EvaluationResult res = invocation.getArgument(0);
            res.setId(20L);
            return res;
        });

        List<EvaluationResultDto> results = harness.runFullEvaluationBatch(List.of("WORKLOAD_AWARE"), List.of(0.3));

        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals("WORKLOAD_AWARE", results.get(0).getStrategy());
        assertEquals(0.3, results.get(0).getLambdaValue());
    }
}
