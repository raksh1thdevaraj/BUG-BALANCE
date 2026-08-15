package com.triage.ingestion;

import com.triage.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Data Ingestion", description = "Bulk Historical Issue Ingestion Management")
public class ImportController {

    private final GitHubClient gitHubClient;
    private final CsvImportService csvImportService;

    public ImportController(GitHubClient gitHubClient, CsvImportService csvImportService) {
        this.gitHubClient = gitHubClient;
        this.csvImportService = csvImportService;
    }

    @PostMapping("/import")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Bulk import historical issue datasets from GitHub API or CSV (Admin only)")
    public ResponseEntity<ApiResponse<IssueImportResponse>> importIssues(@Valid @RequestBody IssueImportRequest request) {
        int[] counts;
        String sourceName = request.getSource().toUpperCase();

        if ("GITHUB".equals(sourceName)) {
            if (request.getRepository() == null || request.getRepository().isBlank()) {
                throw new IllegalArgumentException("Repository name required for GitHub import (e.g. facebook/react)");
            }
            counts = gitHubClient.importClosedIssuesFromRepo(request.getRepository());
        } else if ("CSV".equals(sourceName)) {
            if (request.getCsvContent() == null || request.getCsvContent().isBlank()) {
                throw new IllegalArgumentException("CSV content is required for CSV import");
            }
            counts = csvImportService.importFromCsvContent(request.getCsvContent());
        } else {
            throw new IllegalArgumentException("Unsupported import source: " + request.getSource() + ". Use GITHUB or CSV.");
        }

        IssueImportResponse response = new IssueImportResponse(
                counts[0],
                counts[1],
                String.format("Successfully processed import from %s: %d new issues imported, %d existing issues updated.",
                        sourceName, counts[0], counts[1])
        );

        return ResponseEntity.ok(ApiResponse.success(response, response.getMessage()));
    }
}
