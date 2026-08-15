package com.triage.github;

import com.triage.ingestion.GitHubClient;
import com.triage.ingestion.GitHubUrlParser;
import com.triage.issue.IssueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class GitHubRepositoryServiceTest {

    private GitHubRepositoryRepository repositoryRepository;
    private GitHubSyncHistoryRepository syncHistoryRepository;
    private GitHubWebhookEventRepository webhookEventRepository;
    private IssueRepository issueRepository;
    private GitHubClient gitHubClient;
    private GitHubUrlParser urlParser;

    private GitHubService gitHubService;

    @BeforeEach
    void setUp() {
        repositoryRepository = Mockito.mock(GitHubRepositoryRepository.class);
        syncHistoryRepository = Mockito.mock(GitHubSyncHistoryRepository.class);
        webhookEventRepository = Mockito.mock(GitHubWebhookEventRepository.class);
        issueRepository = Mockito.mock(IssueRepository.class);
        gitHubClient = Mockito.mock(GitHubClient.class);
        urlParser = Mockito.mock(GitHubUrlParser.class);

        gitHubService = new GitHubService(
                repositoryRepository,
                syncHistoryRepository,
                webhookEventRepository,
                issueRepository,
                gitHubClient,
                urlParser,
                "mock-token"
        );
    }

    @Test
    void testGetWebhookStatus() {
        GitHubRepository mockRepo = new GitHubRepository();
        mockRepo.setId(1L);
        mockRepo.setOwner("facebook");
        mockRepo.setName("react");
        mockRepo.setFullName("facebook/react");
        mockRepo.setWebhookStatus("ACTIVE");

        Mockito.when(repositoryRepository.findById(1L)).thenReturn(Optional.of(mockRepo));
        Mockito.when(webhookEventRepository.countByRepositoryFullName("facebook/react")).thenReturn(5L);

        Map<String, Object> status = gitHubService.getWebhookStatus(1L);

        assertNotNull(status);
        assertEquals("facebook/react", status.get("repository"));
        assertEquals("ACTIVE", status.get("webhookStatus"));
        assertEquals(5L, status.get("deliveriesReceived"));
    }

    @Test
    void testDisconnectRepository() {
        GitHubRepository mockRepo = new GitHubRepository();
        mockRepo.setId(2L);
        mockRepo.setFullName("pallets/flask");

        Mockito.when(repositoryRepository.findById(2L)).thenReturn(Optional.of(mockRepo));

        gitHubService.disconnectRepository(2L);

        Mockito.verify(repositoryRepository).delete(mockRepo);
    }
}
