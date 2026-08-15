package com.triage.github;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.triage.common.ApiResponse;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/github")
@Tag(name = "Real-Time GitHub Integration", description = "Connect Repositories, Receive Webhooks, Stream Live Issues & Auto-Triage")
public class GitHubController {

    private final GitHubService gitHubService;
    private final GitHubWebhookService webhookService;
    private final GitHubSseService sseService;
    private final IssueRepository issueRepository;

    public GitHubController(GitHubService gitHubService,
                            GitHubWebhookService webhookService,
                            GitHubSseService sseService,
                            IssueRepository issueRepository) {
        this.gitHubService = gitHubService;
        this.webhookService = webhookService;
        this.sseService = sseService;
        this.issueRepository = issueRepository;
    }

    @GetMapping("/repositories")
    @Operation(summary = "Get list of all connected GitHub repositories")
    public ResponseEntity<ApiResponse<List<GitHubRepository>>> getRepositories() {
        return ResponseEntity.ok(ApiResponse.success(gitHubService.getAllConnectedRepositories()));
    }

    @GetMapping("/repositories/{id}")
    @Operation(summary = "Get repository metadata by ID")
    public ResponseEntity<ApiResponse<GitHubRepository>> getRepositoryById(@PathVariable Long id) {
        return gitHubService.getRepositoryById(id)
                .map(r -> ResponseEntity.ok(ApiResponse.success(r)))
                .orElse(ResponseEntity.notFound().build());
    }

    public static class ConnectRepoRequest {
        private String repositoryUrl;

        public ConnectRepoRequest() {}

        public String getRepositoryUrl() { return repositoryUrl; }
        public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    }

    @PostMapping("/repositories/connect")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Connect a GitHub repository by URL or owner/repo path (Admin only)")
    public ResponseEntity<ApiResponse<GitHubRepository>> connectRepo(@RequestBody ConnectRepoRequest request) {
        GitHubRepository repo = gitHubService.connectRepository(request.getRepositoryUrl());
        return ResponseEntity.ok(ApiResponse.success(repo, "GitHub repository connected successfully"));
    }

    @PostMapping("/repositories/{id}/sync")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Trigger manual synchronization for a repository (Admin only)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncRepo(@PathVariable Long id) {
        Map<String, Object> result = gitHubService.syncRepositoryIssues(id, "MANUAL");
        return ResponseEntity.ok(ApiResponse.success(result, "Repository synchronization completed successfully"));
    }

    @PostMapping({"/repositories/{id}/webhook/setup", "/repositories/{id}/webhook/verify"})
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Setup or verify GitHub repository webhook (Admin only)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> setupWebhook(@PathVariable Long id) {
        Map<String, Object> result = gitHubService.setupWebhook(id);
        return ResponseEntity.ok(ApiResponse.success(result, "Webhook setup completed"));
    }

    @GetMapping("/repositories/{id}/webhook/status")
    @Operation(summary = "Get repository webhook delivery status and diagnostic info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWebhookStatus(@PathVariable Long id) {
        Map<String, Object> result = gitHubService.getWebhookStatus(id);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @DeleteMapping("/repositories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Disconnect and remove repository (Admin only)")
    public ResponseEntity<ApiResponse<Void>> disconnectRepo(@PathVariable Long id) {
        gitHubService.disconnectRepository(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Repository disconnected successfully"));
    }

    @PostMapping("/repositories/{id}/disconnect")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Disconnect and remove repository via POST (Admin only)")
    public ResponseEntity<ApiResponse<Void>> disconnectRepoPost(@PathVariable Long id) {
        gitHubService.disconnectRepository(id);
        return ResponseEntity.ok(ApiResponse.success(null, "Repository disconnected successfully"));
    }

    @GetMapping("/repositories/{id}/issues")
    @Operation(summary = "Get issues imported from repository")
    public ResponseEntity<ApiResponse<List<Issue>>> getRepoIssues(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(gitHubService.getRepositoryIssues(id)));
    }

    @GetMapping("/realtime-issues")
    @Operation(summary = "Get real-time GitHub issues queue")
    public ResponseEntity<ApiResponse<List<Issue>>> getRealTimeIssues() {
        List<Issue> issues = issueRepository.findAll().stream()
                .filter(i -> "GITHUB".equalsIgnoreCase(i.getSource()))
                .sorted(Comparator.comparing(Issue::getCreatedAt).reversed())
                .toList();
        return ResponseEntity.ok(ApiResponse.success(issues));
    }

    @PostMapping("/webhook")
    @Operation(summary = "GitHub Webhook Event Listener (validates X-Hub-Signature-256 HMAC-SHA256)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleWebhook(
            @RequestHeader(value = "X-GitHub-Event", required = false, defaultValue = "ping") String eventType,
            @RequestHeader(value = "X-Hub-Signature-256", required = false) String signatureHeader,
            @RequestHeader(value = "X-GitHub-Delivery", required = false) String eventIdHeader,
            @RequestBody String rawBody
    ) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String, Object> payload = objectMapper.readValue(rawBody, new TypeReference<Map<String, Object>>() {});
            Map<String, Object> result = webhookService.processWebhookEvent(eventType, signatureHeader, eventIdHeader, rawBody, payload);
            return ResponseEntity.ok(ApiResponse.success(result, "Webhook event processed"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(ApiResponse.error("Webhook processing failed: " + e.getMessage()));
        }
    }

    public static class MockWebhookRequest {
        private String title;
        private String body;
        private List<String> labels;
        private String repository;

        public MockWebhookRequest() {}

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getBody() { return body; }
        public void setBody(String body) { this.body = body; }

        public List<String> getLabels() { return labels; }
        public void setLabels(List<String> labels) { this.labels = labels; }

        public String getRepository() { return repository; }
        public void setRepository(String repository) { this.repository = repository; }
    }

    @PostMapping("/webhook/mock")
    @Operation(summary = "Mock GitHub Issue Webhook Trigger for Local Development & Testing")
    public ResponseEntity<ApiResponse<Map<String, Object>>> handleMockWebhook(@RequestBody(required = false) MockWebhookRequest request) {
        String title = (request != null && request.getTitle() != null && !request.getTitle().isBlank())
                ? request.getTitle() : "Application crashes after login";
        String body = (request != null && request.getBody() != null)
                ? request.getBody() : "The application throws a NullPointerException after valid authentication.";
        List<String> labels = (request != null && request.getLabels() != null && !request.getLabels().isEmpty())
                ? request.getLabels() : List.of("bug", "auth");
        String repoName = (request != null && request.getRepository() != null && !request.getRepository().isBlank())
                ? request.getRepository() : "demo/test-repository";

        int issueNumber = (int) (100 + (System.currentTimeMillis() % 900));

        List<Map<String, String>> labelMaps = labels.stream().map(l -> Map.of("name", l)).toList();

        Map<String, Object> payload = Map.of(
                "action", "opened",
                "issue", Map.of(
                        "id", System.currentTimeMillis(),
                        "number", issueNumber,
                        "title", title,
                        "body", body,
                        "state", "open",
                        "labels", labelMaps,
                        "created_at", java.time.Instant.now().toString()
                ),
                "repository", Map.of(
                        "id", 999,
                        "full_name", repoName,
                        "html_url", "https://github.com/" + repoName
                )
        );

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            String rawBody = objectMapper.writeValueAsString(payload);
            String mockEventId = "mock-evt-" + UUID.randomUUID();

            Map<String, Object> result = webhookService.processWebhookEvent("issues", null, mockEventId, rawBody, payload);
            return ResponseEntity.ok(ApiResponse.success(result, "Mock GitHub Webhook event processed successfully"));
        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(GitHubController.class).error("Mock webhook processing failed", e);
            return ResponseEntity.internalServerError().body(ApiResponse.error("Mock webhook processing failed: " + e.getMessage()));
        }
    }

    @GetMapping(value = "/events/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "Server-Sent Events (SSE) stream for live issue detection and recommendation updates")
    public SseEmitter subscribeToRealTimeEvents() {
        return sseService.subscribe();
    }
}
