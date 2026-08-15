package com.triage.ingestion;

import jakarta.validation.constraints.NotBlank;

public class IssueImportRequest {

    @NotBlank(message = "Import source is required (GITHUB or CSV)")
    private String source;

    private String repository; // e.g. "facebook/react" for GITHUB
    private String csvContent;  // Raw CSV text for CSV source

    public IssueImportRequest() {}

    public IssueImportRequest(String source, String repository, String csvContent) {
        this.source = source;
        this.repository = repository;
        this.csvContent = csvContent;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getRepository() { return repository; }
    public void setRepository(String repository) { this.repository = repository; }

    public String getCsvContent() { return csvContent; }
    public void setCsvContent(String csvContent) { this.csvContent = csvContent; }
}
