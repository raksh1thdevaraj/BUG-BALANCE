package com.triage.github;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.ingestion.IssueNormalizer;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.ml.MLPredictionResponse;
import com.triage.ml.MLPredictionService;
import com.triage.triage.RankedCandidateDto;
import com.triage.triage.WorkloadAwareStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;

class GitHubWebhookSseIntegrationTest {

    private GitHubWebhookEventRepository webhookEventRepository;
    private GitHubRepositoryRepository repositoryRepository;
    private IssueRepository issueRepository;
    private DeveloperRepository developerRepository;
    private TriagePredictionRepository predictionRepository;
    private IssueNormalizer issueNormalizer;
    private WorkloadAwareStrategy workloadAwareStrategy;
    private GitHubSseService sseService;
    private MLPredictionService mlPredictionService;

    private GitHubWebhookService webhookService;

    @BeforeEach
    void setUp() {
        webhookEventRepository = Mockito.mock(GitHubWebhookEventRepository.class);
        repositoryRepository = Mockito.mock(GitHubRepositoryRepository.class);
        issueRepository = Mockito.mock(IssueRepository.class);
        developerRepository = Mockito.mock(DeveloperRepository.class);
        predictionRepository = Mockito.mock(TriagePredictionRepository.class);
        issueNormalizer = Mockito.mock(IssueNormalizer.class);
        workloadAwareStrategy = Mockito.mock(WorkloadAwareStrategy.class);
        sseService = Mockito.mock(GitHubSseService.class);
        mlPredictionService = Mockito.mock(MLPredictionService.class);

        webhookService = new GitHubWebhookService(
                webhookEventRepository,
                repositoryRepository,
                issueRepository,
                developerRepository,
                predictionRepository,
                issueNormalizer,
                workloadAwareStrategy,
                sseService,
                mlPredictionService
        );
    }

    @Test
    void testProcessMockWebhookEventPipeline() {
        Map<String, Object> payload = Map.of(
                "action", "opened",
                "issue", Map.of(
                        "number", 101,
                        "title", "Mock Bug",
                        "body", "Bug description",
                        "state", "open"
                ),
                "repository", Map.of(
                        "full_name", "demo/test-repo"
                )
        );

        Mockito.when(mlPredictionService.predictIssue(anyString(), anyString(), anyList()))
                .thenReturn(new MLPredictionResponse("BUG", 0.90, "HIGH", 0.85, 0.88, "AUTO_TRIAGED", "ML Success"));

        Issue mockSavedIssue = Issue.builder()
                .id(1L)
                .externalId("GH-test-repo-101")
                .title("Mock Bug")
                .source("GITHUB")
                .build();

        Mockito.when(issueRepository.findByExternalId("GH-test-repo-101"))
                .thenReturn(Optional.of(mockSavedIssue));

        Developer mockDev = Developer.builder().id(10L).displayName("Alex").build();
        Mockito.when(developerRepository.findByIsActiveTrue()).thenReturn(List.of(mockDev));

        RankedCandidateDto candidate = new RankedCandidateDto(10L, "Alex", 1, 0.90, 0.10, 0.85, List.of("Great candidate"), false);
        Mockito.when(workloadAwareStrategy.rankCandidates(any(), anyList(), anyDouble(), anyInt()))
                .thenReturn(List.of(candidate));
        Mockito.when(developerRepository.findById(10L)).thenReturn(Optional.of(mockDev));

        Map<String, Object> result = webhookService.processWebhookEvent("issues", null, "mock-evt-123", "{}", payload);

        assertNotNull(result);
        assertEquals("PROCESSED", result.get("status"));
        assertEquals("opened", result.get("action"));

        // Verify normalization was called
        Mockito.verify(issueNormalizer).normalizeAndSave(
                eq("GH-test-repo-101"), eq("GITHUB"), eq("Mock Bug"), eq("Bug description"),
                anyString(), eq("OPEN"), eq("HIGH"), any(), any(), any()
        );

        // Verify SSE broadcast was triggered
        Mockito.verify(sseService).broadcastEvent(eq("issue_detected"), any());
        Mockito.verify(sseService).broadcastEvent(eq("recommendation_ready"), any());
    }

    @Test
    void testIdempotentDuplicateWebhookIgnored() {
        Mockito.when(webhookEventRepository.existsByEventId("evt-dup-123")).thenReturn(true);

        Map<String, Object> result = webhookService.processWebhookEvent("issues", null, "evt-dup-123", "{}", Map.of());

        assertNotNull(result);
        assertEquals("IGNORED_DUPLICATE", result.get("status"));
        Mockito.verifyNoInteractions(sseService);
    }
}
