package com.triage.ingestion;

public class IssueImportResponse {

    private int importedCount;
    private int updatedCount;
    private String message;

    public IssueImportResponse() {}

    public IssueImportResponse(int importedCount, int updatedCount, String message) {
        this.importedCount = importedCount;
        this.updatedCount = updatedCount;
        this.message = message;
    }

    public int getImportedCount() { return importedCount; }
    public void setImportedCount(int importedCount) { this.importedCount = importedCount; }

    public int getUpdatedCount() { return updatedCount; }
    public void setUpdatedCount(int updatedCount) { this.updatedCount = updatedCount; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
