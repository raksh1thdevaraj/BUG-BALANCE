package com.triage.ingestion;

import com.triage.dataset.Dataset;
import com.triage.dataset.DatasetRecord;
import com.triage.dataset.DatasetRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.time.Instant;
import java.util.*;

@Component
public class GitHubClient {

    private static final Logger log = LoggerFactory.getLogger(GitHubClient.class);

    private static final int MAX_ISSUES_PER_IMPORT = 5000;
    private static final int PER_PAGE = 100;

    private final RestClient restClient;
    private final IssueNormalizer issueNormalizer;
    private final GitHubUrlParser urlParser;
    private final DatasetRecordRepository recordRepository;

    public GitHubClient(IssueNormalizer issueNormalizer,
                        GitHubUrlParser urlParser,
                        DatasetRecordRepository recordRepository,
                        @Value("${github.token:}") String githubToken) {
        this.issueNormalizer = issueNormalizer;
        this.urlParser = urlParser;
        this.recordRepository = recordRepository;

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(5000);
        requestFactory.setReadTimeout(10000);

        RestClient.Builder builder = RestClient.builder()
                .requestFactory(requestFactory)
                .baseUrl("https://api.github.com")
                .defaultHeader(HttpHeaders.USER_AGENT, "BugBalance-Triage-App")
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-GitHub-Api-Version", "2022-11-28");

        String token = (githubToken != null && !githubToken.isBlank()) ? githubToken : System.getenv("GITHUB_TOKEN");
        if (token != null && !token.isBlank()) {
            log.info("GitHub API client initialized WITH Authorization Bearer token (5,000 req/hr rate limit).");
            builder.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token.trim());
        } else {
            log.warn("GitHub API client initialized WITHOUT token (unauthenticated rate limit: 60 req/hr). Set GITHUB_TOKEN to enable higher limits.");
        }

        this.restClient = builder.build();
    }

    public Map<String, Object> validateRepository(String owner, String repo) {
        String uri = String.format("/repos/%s/%s", owner, repo);
        log.info("Validating GitHub repository via REST API: GET {}", uri);

        try {
            Map<String, Object> metadata = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (metadata != null) {
                log.info("Repository validation successful for {}/{}: full_name={}, open_issues={}",
                        owner, repo, metadata.get("full_name"), metadata.get("open_issues_count"));
                return metadata;
            }
        } catch (RestClientResponseException e) {
            int code = e.getStatusCode().value();
            log.error("GitHub API repository validation failed with HTTP status {}: {}", code, e.getResponseBodyAsString());
            if (code == 404) {
                throw new IllegalArgumentException(String.format("GitHub Repository '%s/%s' not found or inaccessible.", owner, repo));
            } else if (code == 401) {
                throw new IllegalStateException("GitHub authentication failed. Check your GITHUB_TOKEN.");
            } else if (code == 403) {
                throw new IllegalStateException("GitHub API rate limit exceeded or access denied. Set GITHUB_TOKEN environment variable.");
            } else {
                throw new RuntimeException(String.format("GitHub API returned status %d: %s", code, e.getStatusText()));
            }
        } catch (Exception e) {
            log.error("GitHub API connection error for {}/{}: {}", owner, repo, e.getMessage());
            throw new RuntimeException("GitHub API request timed out or connection failed: " + e.getMessage(), e);
        }

        throw new IllegalArgumentException(String.format("GitHub Repository '%s/%s' could not be validated.", owner, repo));
    }

    public GitHubImportResult importIssuesFromRepo(String inputRepo, Dataset dataset) {
        String[] ownerRepo = urlParser.parseOwnerAndRepo(inputRepo);
        String owner = ownerRepo[0];
        String repo = ownerRepo[1];
        String repoPath = owner + "/" + repo;

        // 1. Validate Repository Metadata first
        Map<String, Object> repoMeta = validateRepository(owner, repo);
        String repoUrl = repoMeta.get("html_url") != null ? repoMeta.get("html_url").toString() : "https://github.com/" + repoPath;

        log.info("Starting GitHub dataset ingestion for repository {}", repoPath);

        int totalFetched = 0;
        int imported = 0;
        int updated = 0;
        int prSkipped = 0;
        int maxPages = (MAX_ISSUES_PER_IMPORT / PER_PAGE);

        List<DatasetRecord> recordsToSave = new ArrayList<>();

        try {
            for (int page = 1; page <= maxPages; page++) {
                String uri = String.format("/repos/%s/%s/issues?state=all&per_page=%d&page=%d", owner, repo, PER_PAGE, page);
                log.info("Fetching GitHub issues page={} for repo={}", page, repoPath);

                String jsonResponse = restClient.get()
                        .uri(uri)
                        .retrieve()
                        .body(String.class);

                if (jsonResponse == null || jsonResponse.isBlank() || jsonResponse.trim().equals("[]")) {
                    log.info("No more issues found on page {} for repo {}", page, repoPath);
                    break;
                }

                if (jsonResponse.trim().startsWith("{")) {
                    com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    Map<String, Object> errObj = mapper.readValue(jsonResponse, new com.fasterxml.jackson.core.type.TypeReference<Map<String, Object>>() {});
                    String msg = errObj.get("message") != null ? errObj.get("message").toString() : "GitHub API response error";
                    log.warn("GitHub API returned JSON object on page {}: {}", page, msg);
                    if (msg.toLowerCase().contains("rate limit")) {
                        throw new IllegalStateException("GitHub API rate limit exceeded. Set GITHUB_TOKEN environment variable.");
                    }
                    break;
                }

                com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                List<Map<String, Object>> issues = mapper.readValue(jsonResponse, new com.fasterxml.jackson.core.type.TypeReference<List<Map<String, Object>>>() {});

                if (issues == null || issues.isEmpty()) {
                    log.info("No more issues found on page {} for repo {}", page, repoPath);
                    break;
                }

                totalFetched += issues.size();

                for (Map<String, Object> issueMap : issues) {
                    // Distinguish Pull Requests from normal Issues
                    if (issueMap.containsKey("pull_request") && issueMap.get("pull_request") != null) {
                        prSkipped++;
                        continue;
                    }

                    String number = String.valueOf(issueMap.get("number"));
                    String externalId = "GH-" + repo + "-" + number;
                    String rawTitle = issueMap.get("title") != null ? issueMap.get("title").toString() : "Untitled Issue #" + number;
                    String title = rawTitle.length() > 500 ? rawTitle.substring(0, 497) + "..." : rawTitle;
                    String body = issueMap.get("body") != null ? issueMap.get("body").toString() : "";
                    String state = issueMap.get("state") != null ? issueMap.get("state").toString().toUpperCase() : "OPEN";

                    // Extract and normalize labels
                    List<String> labelNames = new ArrayList<>();
                    if (issueMap.get("labels") instanceof List<?> labelList) {
                        for (Object item : labelList) {
                            if (item instanceof Map<?, ?> labelMap && labelMap.get("name") != null) {
                                labelNames.add(labelMap.get("name").toString());
                            }
                        }
                    }

                    String rawComponentName = !labelNames.isEmpty() ? labelNames.get(0) : "General";
                    String componentName = rawComponentName.length() > 100 ? rawComponentName.substring(0, 97) + "..." : rawComponentName;
                    String inferredIssueType = inferIssueType(labelNames);
                    String inferredPriority = inferPriority(labelNames);
                    log.debug("Parsed issue {}: type={}, priority={}", externalId, inferredIssueType, inferredPriority);

                    // Assignee or User
                    String assigneeName = null;
                    if (issueMap.get("assignee") instanceof Map<?, ?> assigneeMap && assigneeMap.get("login") != null) {
                        assigneeName = assigneeMap.get("login").toString();
                    } else if (issueMap.get("user") instanceof Map<?, ?> userMap && userMap.get("login") != null) {
                        assigneeName = userMap.get("login").toString();
                    }

                    Instant createdAt = parseTimestamp((String) issueMap.get("created_at"));
                    Instant closedAt = parseTimestamp((String) issueMap.get("closed_at"));

                    // 1. Save Dataset Record linked to Dataset entity
                    DatasetRecord rec = new DatasetRecord();
                    rec.setDataset(dataset);
                    rec.setExternalId(externalId);
                    rec.setTitle(title);
                    rec.setDescription(body);
                    rec.setComponent(componentName);
                    rec.setPriority(inferredPriority);
                    rec.setSeverity(inferredPriority);
                    rec.setStatus(state);
                    rec.setAssignee(assigneeName);
                    rec.setCreatedAt(createdAt);
                    rec.setClosedAt(closedAt);
                    rec.setIsValid(true);
                    recordsToSave.add(rec);

                    // 2. Normalize and save to domain Issue table
                    boolean isNew = issueNormalizer.normalizeAndSave(
                            externalId,
                            "GITHUB",
                            title,
                            body,
                            componentName,
                            state,
                            inferredPriority,
                            createdAt,
                            closedAt,
                            assigneeName
                    );

                    if (isNew) imported++; else updated++;
                }

                if (totalFetched >= MAX_ISSUES_PER_IMPORT) {
                    log.warn("Reached maximum issue limit ({}) for repo import {}", MAX_ISSUES_PER_IMPORT, repoPath);
                    break;
                }
            }

            if (!recordsToSave.isEmpty()) {
                recordRepository.saveAll(recordsToSave);
            }

            String statusStr = recordsToSave.isEmpty() ? "NO_DATA" : "COMPLETED";
            String msg = recordsToSave.isEmpty()
                    ? String.format("Repository %s contains 0 usable GitHub issues (skipped %d pull requests).", repoPath, prSkipped)
                    : String.format("Successfully imported %d issues (%d pull requests skipped, %d updated).", imported, prSkipped, updated);

            log.info("Finished GitHub import for {}: totalFetched={}, imported={}, prSkipped={}",
                    repoPath, totalFetched, imported, prSkipped);

            return new GitHubImportResult(owner, repo, repoUrl, totalFetched, recordsToSave.size(), prSkipped, updated, statusStr, msg);

        } catch (Exception e) {
            log.error("Failed to import issues from GitHub repo {}: {}", repoPath, e.getMessage(), e);
            throw new RuntimeException("GitHub API dataset import failed: " + e.getMessage(), e);
        }
    }

    private String inferIssueType(List<String> labels) {
        if (labels == null || labels.isEmpty()) return "UNKNOWN";
        for (String label : labels) {
            String l = label.toLowerCase();
            if (l.contains("bug") || l.contains("defect") || l.contains("crash") || l.contains("error")) return "BUG";
            if (l.contains("feature") || l.contains("enhancement") || l.contains("proposal")) return "FEATURE";
            if (l.contains("doc") || l.contains("docs") || l.contains("documentation")) return "DOCUMENTATION";
            if (l.contains("question") || l.contains("help") || l.contains("support")) return "QUESTION";
            if (l.contains("perf") || l.contains("performance") || l.contains("latency") || l.contains("memory")) return "PERFORMANCE";
            if (l.contains("security") || l.contains("vulnerability") || l.contains("cve")) return "SECURITY";
        }
        return "UNKNOWN";
    }

    private String inferPriority(List<String> labels) {
        if (labels == null || labels.isEmpty()) return "MEDIUM";
        for (String label : labels) {
            String l = label.toLowerCase();
            if (l.contains("critical") || l.contains("p0") || l.contains("blocker") || l.contains("urgent")) return "CRITICAL";
            if (l.contains("high") || l.contains("p1") || l.contains("major")) return "HIGH";
            if (l.contains("medium") || l.contains("p2") || l.contains("normal")) return "MEDIUM";
            if (l.contains("low") || l.contains("p3") || l.contains("minor") || l.contains("trivial")) return "LOW";
        }
        return "MEDIUM";
    }

    private Instant parseTimestamp(String text) {
        if (text == null || text.isBlank()) return Instant.now();
        try {
            return Instant.parse(text);
        } catch (Exception e) {
            return Instant.now();
        }
    }

    public int[] importClosedIssuesFromRepo(String inputRepo) {
        GitHubImportResult res = importIssuesFromRepo(inputRepo, null);
        return new int[]{res.imported(), res.duplicatesSkipped()};
    }

    public static record GitHubImportResult(
            String owner,
            String repo,
            String repositoryUrl,
            int totalFetched,
            int imported,
            int prSkipped,
            int duplicatesSkipped,
            String importStatus,
            String message
    ) {}
}
