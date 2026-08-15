package com.triage.github;

import com.triage.ingestion.GitHubClient;
import com.triage.ingestion.GitHubUrlParser;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.*;

@Service
public class GitHubService {

    private static final Logger log = LoggerFactory.getLogger(GitHubService.class);

    private final GitHubRepositoryRepository repositoryRepository;
    private final GitHubSyncHistoryRepository syncHistoryRepository;
    private final GitHubWebhookEventRepository webhookEventRepository;
    private final IssueRepository issueRepository;
    private final GitHubClient gitHubClient;
    private final GitHubUrlParser urlParser;
    private final RestClient restClient;

    @Value("${github.webhook.base-url:http://localhost:8080}")
    private String webhookBaseUrl = "http://localhost:8080";

    @Value("${github.webhook.secret:}")
    private String webhookSecret;

    public GitHubService(GitHubRepositoryRepository repositoryRepository,
                         GitHubSyncHistoryRepository syncHistoryRepository,
                         GitHubWebhookEventRepository webhookEventRepository,
                         IssueRepository issueRepository,
                         GitHubClient gitHubClient,
                         GitHubUrlParser urlParser,
                         @Value("${github.token:}") String githubToken) {
        this.repositoryRepository = repositoryRepository;
        this.syncHistoryRepository = syncHistoryRepository;
        this.webhookEventRepository = webhookEventRepository;
        this.issueRepository = issueRepository;
        this.gitHubClient = gitHubClient;
        this.urlParser = urlParser;

        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.USER_AGENT, "BugBalance-Triage-App")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github.v3+json");

        String token = (githubToken != null && !githubToken.isBlank()) ? githubToken : System.getenv("GITHUB_TOKEN");
        if (token != null && !token.isBlank()) {
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token.trim());
        }

        this.restClient = builder.build();
    }

    public List<GitHubRepository> getAllConnectedRepositories() {
        return repositoryRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<GitHubRepository> getRepositoryById(Long id) {
        return repositoryRepository.findById(id);
    }

    @Transactional
    public GitHubRepository connectRepository(String repoInput) {
        String[] ownerRepo = urlParser.parseOwnerAndRepo(repoInput);
        String owner = ownerRepo[0];
        String repo = ownerRepo[1];
        String fullName = owner + "/" + repo;

        log.info("Connecting GitHub repository: {}", fullName);

        // Fetch repository metadata from GitHub REST API
        Map<String, Object> repoMeta;
        try {
            repoMeta = restClient.get()
                    .uri("/repos/{owner}/{repo}", owner, repo)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});
        } catch (Exception e) {
            log.error("Failed to connect to GitHub API for repo {}: {}", fullName, e.getMessage());
            throw new IllegalArgumentException("GitHub repository not found or inaccessible: " + fullName + " (" + e.getMessage() + ")");
        }

        if (repoMeta == null) {
            throw new IllegalArgumentException("Invalid repository response from GitHub for " + fullName);
        }

        String description = (String) repoMeta.get("description");
        int stars = repoMeta.get("stargazers_count") instanceof Number n ? n.intValue() : 0;
        int openIssues = repoMeta.get("open_issues_count") instanceof Number n ? n.intValue() : 0;
        String htmlUrl = repoMeta.get("html_url") != null ? repoMeta.get("html_url").toString() : "https://github.com/" + fullName;

        GitHubRepository repository = repositoryRepository.findByFullName(fullName)
                .orElse(new GitHubRepository());

        repository.setOwner(owner);
        repository.setName(repo);
        repository.setFullName(fullName);
        repository.setUrl(htmlUrl);
        repository.setDescription(description);
        repository.setStarsCount(stars);
        repository.setOpenIssuesCount(openIssues);
        repository.setWebhookStatus("ACTIVE");
        repository.setLastSyncedAt(Instant.now());

        GitHubRepository savedRepo = repositoryRepository.save(repository);

        // Execute initial historical issues sync
        syncRepositoryIssues(savedRepo.getId(), "MANUAL");

        return repositoryRepository.findById(savedRepo.getId()).orElse(savedRepo);
    }

    @Transactional
    public Map<String, Object> syncRepositoryIssues(Long repositoryId, String syncType) {
        GitHubRepository repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + repositoryId));

        GitHubSyncHistory history = new GitHubSyncHistory(null, repo, syncType, "RUNNING", 0, 0, null, Instant.now(), null);
        GitHubSyncHistory savedHistory = syncHistoryRepository.save(history);

        try {
            int[] counts = gitHubClient.importClosedIssuesFromRepo(repo.getFullName());

            savedHistory.setIssuesImported(counts[0]);
            savedHistory.setIssuesUpdated(counts[1]);
            savedHistory.setStatus("SUCCESS");
            savedHistory.setCompletedAt(Instant.now());

            repo.setLastSyncedAt(Instant.now());
            repo.setClosedIssuesCount(repo.getClosedIssuesCount() + counts[0]);
            repositoryRepository.save(repo);

            syncHistoryRepository.save(savedHistory);

            log.info("Finished sync for {}: {} imported, {} updated", repo.getFullName(), counts[0], counts[1]);
            return Map.of(
                    "repository", repo.getFullName(),
                    "imported", counts[0],
                    "updated", counts[1],
                    "status", "SUCCESS"
            );

        } catch (Exception e) {
            log.error("Sync failed for repo {}: {}", repo.getFullName(), e.getMessage(), e);
            savedHistory.setStatus("FAILED");
            savedHistory.setErrorMessage(e.getMessage());
            savedHistory.setCompletedAt(Instant.now());
            syncHistoryRepository.save(savedHistory);

            throw new RuntimeException("Repository synchronization failed: " + e.getMessage(), e);
        }
    }

    public List<Issue> getRepositoryIssues(Long repositoryId) {
        GitHubRepository repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + repositoryId));

        String repoShort = repo.getName();
        return issueRepository.findAll().stream()
                .filter(i -> i.getExternalId() != null && i.getExternalId().contains("-" + repoShort + "-"))
                .sorted(Comparator.comparing(Issue::getCreatedAt).reversed())
                .toList();
    }

    @Transactional
    public void disconnectRepository(Long repositoryId) {
        GitHubRepository repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + repositoryId));
        log.info("Disconnecting GitHub repository: {}", repo.getFullName());
        repositoryRepository.delete(repo);
    }

    public Map<String, Object> setupWebhook(Long repositoryId) {
        GitHubRepository repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + repositoryId));

        String targetWebhookUrl = webhookBaseUrl.replaceAll("/+$", "") + "/api/github/webhook";
        log.info("Setting up webhook for repo {}: targetUrl={}", repo.getFullName(), targetWebhookUrl);

        try {
            Map<String, Object> hookConfig = Map.of(
                    "url", targetWebhookUrl,
                    "content_type", "json",
                    "insecure_ssl", "0"
            );

            Map<String, Object> requestBody = Map.of(
                    "name", "web",
                    "active", true,
                    "events", List.of("issues"),
                    "config", hookConfig
            );

            restClient.post()
                    .uri("/repos/{owner}/{repo}/hooks", repo.getOwner(), repo.getName())
                    .body(requestBody)
                    .retrieve()
                    .toBodilessEntity();

            repo.setWebhookStatus("ACTIVE");
            repositoryRepository.save(repo);

            return Map.of(
                    "status", "ACTIVE",
                    "webhookUrl", targetWebhookUrl,
                    "message", "GitHub Webhook registered successfully via REST API for " + repo.getFullName()
            );
        } catch (Exception e) {
            log.warn("Automatic webhook registration via REST API skipped/failed for {}: {}", repo.getFullName(), e.getMessage());
            repo.setWebhookStatus("MANUAL_CONFIG_REQUIRED");
            repositoryRepository.save(repo);

            return Map.of(
                    "status", "MANUAL_CONFIG_REQUIRED",
                    "webhookUrl", targetWebhookUrl,
                    "message", "Configure GitHub Repository Webhook manually at: " + repo.getUrl() + "/settings/hooks -> Add Webhook (Payload URL: " + targetWebhookUrl + ", Content type: application/json, Event: Issues)"
            );
        }
    }

    public Map<String, Object> getWebhookStatus(Long repositoryId) {
        GitHubRepository repo = repositoryRepository.findById(repositoryId)
                .orElseThrow(() -> new IllegalArgumentException("Repository not found: " + repositoryId));

        long deliveriesCount = webhookEventRepository.countByRepositoryFullName(repo.getFullName());
        Optional<GitHubWebhookEventRecord> latestEvent = webhookEventRepository.findTopByRepositoryFullNameOrderByProcessedAtDesc(repo.getFullName());

        String baseUrl = (webhookBaseUrl != null && !webhookBaseUrl.isBlank()) ? webhookBaseUrl : "http://localhost:8080";
        String targetWebhookUrl = baseUrl.replaceAll("/+$", "") + "/api/github/webhook";

        Map<String, Object> statusMap = new LinkedHashMap<>();
        statusMap.put("repository", repo.getFullName());
        statusMap.put("webhookStatus", repo.getWebhookStatus());
        statusMap.put("payloadUrl", targetWebhookUrl);
        statusMap.put("deliveriesReceived", deliveriesCount);
        statusMap.put("lastWebhookAt", repo.getLastWebhookAt() != null ? repo.getLastWebhookAt() : (latestEvent.map(GitHubWebhookEventRecord::getProcessedAt).orElse(null)));
        statusMap.put("lastError", repo.getLastError());

        return statusMap;
    }
}
