package com.triage.github;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.ingestion.IssueNormalizer;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.triage.RankedCandidateDto;
import com.triage.triage.WorkloadAwareStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;

@Service
public class GitHubWebhookService {

    private static final Logger log = LoggerFactory.getLogger(GitHubWebhookService.class);

    private final GitHubWebhookEventRepository webhookEventRepository;
    private final GitHubRepositoryRepository repositoryRepository;
    private final IssueRepository issueRepository;
    private final DeveloperRepository developerRepository;
    private final TriagePredictionRepository predictionRepository;
    private final IssueNormalizer issueNormalizer;
    private final WorkloadAwareStrategy workloadAwareStrategy;
    private final GitHubSseService sseService;
    private final com.triage.ml.MLPredictionService mlPredictionService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    @Value("${github.webhook.secret:}")
    private String webhookSecret;

    public GitHubWebhookService(GitHubWebhookEventRepository webhookEventRepository,
                                GitHubRepositoryRepository repositoryRepository,
                                IssueRepository issueRepository,
                                DeveloperRepository developerRepository,
                                TriagePredictionRepository predictionRepository,
                                IssueNormalizer issueNormalizer,
                                WorkloadAwareStrategy workloadAwareStrategy,
                                GitHubSseService sseService,
                                com.triage.ml.MLPredictionService mlPredictionService) {
        this.webhookEventRepository = webhookEventRepository;
        this.repositoryRepository = repositoryRepository;
        this.issueRepository = issueRepository;
        this.developerRepository = developerRepository;
        this.predictionRepository = predictionRepository;
        this.issueNormalizer = issueNormalizer;
        this.workloadAwareStrategy = workloadAwareStrategy;
        this.sseService = sseService;
        this.mlPredictionService = mlPredictionService;
    }

    public boolean validateSignature(String payload, String signatureHeader) {
        if (signatureHeader == null || signatureHeader.isBlank()) {
            log.info("[GitHub Webhook] No signature header provided. Accepting mock/development webhook event.");
            return true;
        }

        String secret = (webhookSecret != null && !webhookSecret.isBlank()) ? webhookSecret : System.getenv("GITHUB_WEBHOOK_SECRET");
        if (secret == null || secret.isBlank()) {
            log.warn("[GitHub Webhook] Secret is NOT configured. Accepting webhook in development mode.");
            return true;
        }

        if (!signatureHeader.startsWith("sha256=")) {
            log.error("[GitHub Webhook] Malformed X-Hub-Signature-256 header");
            return false;
        }

        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(secretKey);

            byte[] expectedHash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            String expectedHex = "sha256=" + bytesToHex(expectedHash);
            String actualHex = signatureHeader.trim();

            return MessageDigest.isEqual(expectedHex.getBytes(StandardCharsets.UTF_8), actualHex.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            log.error("[GitHub Webhook] Signature verification failed: {}", e.getMessage(), e);
            return false;
        }
    }

    @Transactional
    public Map<String, Object> processWebhookEvent(String eventType, String signatureHeader, String eventIdHeader, String rawBody, Map<String, Object> payload) {
        String eventId = (eventIdHeader != null && !eventIdHeader.isBlank()) ? eventIdHeader : "evt-" + UUID.randomUUID();
        log.info("[GitHub Webhook] Event received: eventId={}, eventType={}", eventId, eventType);

        if (!validateSignature(rawBody, signatureHeader)) {
            throw new IllegalArgumentException("Invalid GitHub Webhook Signature (X-Hub-Signature-256 validation failed).");
        }

        // Idempotency check: Ignore duplicate delivery
        if (webhookEventRepository.existsByEventId(eventId)) {
            log.info("[GitHub Webhook] Duplicate event ignored: {}", eventId);
            return Map.of("status", "IGNORED_DUPLICATE", "eventId", eventId);
        }

        Map<?, ?> repoMap = (Map<?, ?>) payload.get("repository");
        String fullName = repoMap != null && repoMap.get("full_name") != null ? repoMap.get("full_name").toString() : "unknown/repo";

        Map<?, ?> issueMap = (Map<?, ?>) payload.get("issue");
        Integer issueNumber = issueMap != null && issueMap.get("number") != null ? Integer.parseInt(issueMap.get("number").toString()) : null;

        // Record webhook event for idempotency
        GitHubWebhookEventRecord eventRecord = new GitHubWebhookEventRecord(null, eventId, eventType, fullName, issueNumber, Instant.now());
        webhookEventRepository.save(eventRecord);

        // Update repository status and last webhook timestamp
        repositoryRepository.findByFullName(fullName).ifPresent(repo -> {
            repo.setLastWebhookAt(Instant.now());
            repo.setWebhookStatus("ACTIVE");
            repositoryRepository.save(repo);
        });

        if (!"issues".equalsIgnoreCase(eventType) || issueMap == null) {
            log.info("[GitHub Webhook] Ignored non-issue event type: {}", eventType);
            return Map.of("status", "PROCESSED", "action", "IGNORED_EVENT_TYPE");
        }

        // Ignore Pull Requests
        if (issueMap.containsKey("pull_request")) {
            log.info("[GitHub Webhook] Ignored Pull Request event for repo {}", fullName);
            return Map.of("status", "PROCESSED", "action", "IGNORED_PULL_REQUEST");
        }

        String action = payload.get("action") != null ? payload.get("action").toString().toLowerCase() : "updated";
        log.info("[GitHub Webhook] Processing Issue event: action={} repo={} issue=#{}", action, fullName, issueNumber);

        String numberStr = String.valueOf(issueMap.get("number"));
        String repoShort = fullName.contains("/") ? fullName.substring(fullName.indexOf('/') + 1) : fullName;
        String externalId = "GH-" + repoShort + "-" + numberStr;
        String title = (String) issueMap.get("title");
        String body = (String) issueMap.get("body");
        String state = (String) issueMap.get("state"); // open or closed

        List<String> rawLabels = new ArrayList<>();
        String componentName = "General";
        if (issueMap.get("labels") instanceof List<?> labelList && !labelList.isEmpty()) {
            for (Object item : labelList) {
                if (item instanceof Map<?, ?> labelMap && labelMap.get("name") != null) {
                    rawLabels.add(labelMap.get("name").toString());
                }
            }
            if (!rawLabels.isEmpty()) {
                componentName = rawLabels.get(0);
            }
        }

        String assigneeName = null;
        if (issueMap.get("assignee") instanceof Map<?, ?> assigneeMap && assigneeMap.get("login") != null) {
            assigneeName = assigneeMap.get("login").toString();
        }

        Instant createdAt = parseTimestamp((String) issueMap.get("created_at"));
        Instant closedAt = parseTimestamp((String) issueMap.get("closed_at"));
        String statusStr = "closed".equalsIgnoreCase(state) ? "CLOSED" : "OPEN";

        log.info("[GitHub Webhook] Event normalized: externalId={}, title='{}', component={}", externalId, title, componentName);

        // 1. Call Python ML Microservice for Issue Type & Priority prediction
        com.triage.ml.MLPredictionResponse mlPred = mlPredictionService.predictIssue(title, body, rawLabels);

        // 2. Normalize and save issue to PostgreSQL
        issueNormalizer.normalizeAndSave(
                externalId, "GITHUB", title, body, componentName,
                statusStr, mlPred.getPriority(), createdAt, closedAt, assigneeName
        );

        Optional<Issue> savedIssueOpt = issueRepository.findByExternalId(externalId);

        if (savedIssueOpt.isPresent()) {
            Issue issue = savedIssueOpt.get();
            log.info("[GitHub Webhook] Event persisted: issueId={}, externalId={}", issue.getId(), issue.getExternalId());

            // Update ML prediction attributes on issue entity
            issue.setIssueType(mlPred.getIssueType());
            issue.setIssueTypeConfidence(mlPred.getIssueTypeConfidence());
            issue.setPriority(mlPred.getPriority());
            issue.setPriorityConfidence(mlPred.getPriorityConfidence());
            issue.setOverallConfidence(mlPred.getOverallConfidence());
            issue.setTriageStatus(mlPred.getTriageStatus());
            issueRepository.save(issue);

            // Broadcast issue detected via SSE
            sseService.broadcastEvent("issue_detected", Map.of(
                    "issueId", issue.getId(),
                    "externalId", issue.getExternalId(),
                    "title", issue.getTitle(),
                    "status", issue.getStatus(),
                    "issueType", issue.getIssueType(),
                    "priority", issue.getPriority(),
                    "repository", fullName
            ));

            // Execute automatic BugBalance developer workload ranking
            if ("opened".equals(action) || "reopened".equals(action) || "edited".equals(action)) {
                sseService.broadcastEvent("analysis_started", Map.of(
                        "issueId", issue.getId(),
                        "message", "Predicting issue type (" + mlPred.getIssueType() + ") & priority (" + mlPred.getPriority() + ")... Ranking developers..."
                ));

                List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
                List<RankedCandidateDto> recommendations = workloadAwareStrategy.rankCandidates(issue, activeDevs, 0.3, 5);

                if (!recommendations.isEmpty()) {
                    RankedCandidateDto topCandidate = recommendations.get(0);
                    Developer predictedDev = developerRepository.findById(topCandidate.getDeveloperId()).orElse(null);

                    if (issue.getActualFixer() == null && predictedDev != null) {
                        issue.setActualFixer(predictedDev);
                        issueRepository.save(issue);
                    }

                    String rankingJson = "";
                    try {
                        rankingJson = objectMapper.writeValueAsString(recommendations);
                    } catch (Exception ignored) {}

                    // Track research prediction
                    TriagePredictionRecord predictionRecord = predictionRepository.findByIssueId(issue.getId())
                            .orElse(new TriagePredictionRecord());
                    predictionRecord.setIssue(issue);
                    predictionRecord.setPredictedDeveloper(predictedDev);
                    predictionRecord.setPredictedIssueType(mlPred.getIssueType());
                    predictionRecord.setPredictedPriority(mlPred.getPriority());
                    predictionRecord.setIssueTypeConfidence(mlPred.getIssueTypeConfidence());
                    predictionRecord.setPriorityConfidence(mlPred.getPriorityConfidence());
                    predictionRecord.setOverallConfidence(mlPred.getOverallConfidence());
                    predictionRecord.setTriageStatus(mlPred.getTriageStatus());
                    predictionRecord.setConfidenceScore(topCandidate.getFinalScore());
                    predictionRecord.setDeveloperMatchScore(topCandidate.getFinalScore());
                    predictionRecord.setDeveloperRankingJson(rankingJson);
                    predictionRecord.setPredictionTimestamp(Instant.now());
                    predictionRepository.save(predictionRecord);

                    Map<String, Object> ssePayload = new LinkedHashMap<>();
                    ssePayload.put("issueId", issue.getId());
                    ssePayload.put("externalId", issue.getExternalId());
                    ssePayload.put("title", issue.getTitle());
                    ssePayload.put("issueType", mlPred.getIssueType());
                    ssePayload.put("issueTypeConfidence", mlPred.getIssueTypeConfidence());
                    ssePayload.put("priority", mlPred.getPriority());
                    ssePayload.put("priorityConfidence", mlPred.getPriorityConfidence());
                    ssePayload.put("overallConfidence", mlPred.getOverallConfidence());
                    ssePayload.put("triageStatus", mlPred.getTriageStatus());
                    ssePayload.put("recommendedDeveloper", topCandidate.getDisplayName());
                    ssePayload.put("developerMatchScore", topCandidate.getFinalScore());
                    ssePayload.put("confidenceScore", topCandidate.getFinalScore());
                    ssePayload.put("topCandidates", recommendations);

                    sseService.broadcastEvent("recommendation_ready", ssePayload);

                    log.info("[GitHub Webhook] Auto-triage recommendation generated for {}: Type={}, Priority={}, Recommended Dev={}",
                            externalId, mlPred.getIssueType(), mlPred.getPriority(), topCandidate.getDisplayName());
                }
            }
        }

        return Map.of("status", "PROCESSED", "action", action, "externalId", externalId);
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }

    private Instant parseTimestamp(String text) {
        if (text == null || text.isBlank()) return Instant.now();
        try {
            return Instant.parse(text);
        } catch (Exception e) {
            return Instant.now();
        }
    }
}
