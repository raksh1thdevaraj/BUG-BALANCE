package com.triage.dataset;

import com.triage.common.ApiResponse;
import com.triage.ingestion.CsvColumnDetector;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/datasets")
@Tag(name = "Dataset Management", description = "CSV & GitHub Dataset Ingestion, Quality Analysis, and Record Management")
public class DatasetController {

    private final DatasetService datasetService;

    public DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    @GetMapping
    @Operation(summary = "Get list of all imported datasets")
    public ResponseEntity<ApiResponse<List<Dataset>>> getAllDatasets() {
        return ResponseEntity.ok(ApiResponse.success(datasetService.getAllDatasets()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get details of a single dataset by ID")
    public ResponseEntity<ApiResponse<Dataset>> getDatasetById(@PathVariable Long id) {
        return datasetService.getDatasetById(id)
                .map(d -> ResponseEntity.ok(ApiResponse.success(d)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/quality")
    @Operation(summary = "Get comprehensive quality analysis report for a dataset")
    public ResponseEntity<ApiResponse<DatasetQualityReportDto>> getQualityReport(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(datasetService.getQualityReport(id)));
    }

    @PostMapping("/csv/detect-columns")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEAD', 'DEVELOPER')")
    @Operation(summary = "Detect header columns and suggest field mappings for raw CSV content (Admin only)")
    public ResponseEntity<ApiResponse<CsvColumnDetector.ColumnMappingSuggestionDto>> detectColumns(@RequestBody Map<String, String> payload) {
        String csvContent = payload.get("csvContent");
        return ResponseEntity.ok(ApiResponse.success(datasetService.detectCsvColumns(csvContent)));
    }

    public static class CsvImportRequest {
        private String name;
        private String csvContent;
        private Map<String, String> mappings;

        public CsvImportRequest() {}

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getCsvContent() { return csvContent; }
        public void setCsvContent(String csvContent) { this.csvContent = csvContent; }

        public Map<String, String> getMappings() { return mappings; }
        public void setMappings(Map<String, String> mappings) { this.mappings = mappings; }
    }

    @PostMapping("/csv/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEAD', 'DEVELOPER')")
    @Operation(summary = "Import CSV dataset with custom column mappings")
    public ResponseEntity<ApiResponse<Dataset>> importCsv(@RequestBody CsvImportRequest request) {
        Dataset dataset = datasetService.importCsvDataset(request.getName(), request.getCsvContent(), request.getMappings());
        return ResponseEntity.ok(ApiResponse.success(dataset, "CSV dataset imported successfully"));
    }

    public static class GitHubImportRequest {
        private String repositoryUrl;

        public GitHubImportRequest() {}

        public String getRepositoryUrl() { return repositoryUrl; }
        public void setRepositoryUrl(String repositoryUrl) { this.repositoryUrl = repositoryUrl; }
    }

    @PostMapping("/github/import")
    @PreAuthorize("hasAnyRole('ADMIN', 'LEAD', 'DEVELOPER')")
    @Operation(summary = "Import GitHub repository dataset by URL or owner/repo path")
    public ResponseEntity<ApiResponse<Dataset>> importGitHub(@RequestBody GitHubImportRequest request) {
        Dataset dataset = datasetService.importGitHubRepoDataset(request.getRepositoryUrl());
        return ResponseEntity.ok(ApiResponse.success(dataset, "GitHub dataset imported successfully"));
    }
}
