package com.triage.ingestion;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.StringReader;
import java.time.Instant;

@Service
public class CsvImportService {

    private static final Logger log = LoggerFactory.getLogger(CsvImportService.class);

    private final IssueNormalizer issueNormalizer;

    public CsvImportService(IssueNormalizer issueNormalizer) {
        this.issueNormalizer = issueNormalizer;
    }

    public int[] importFromCsvContent(String csvText) {
        if (csvText == null || csvText.isBlank()) {
            throw new IllegalArgumentException("CSV content cannot be empty");
        }

        log.info("Importing issues from CSV content...");
        int imported = 0;
        int updated = 0;

        try (CSVParser parser = new CSVParser(new StringReader(csvText), CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setIgnoreHeaderCase(true).setTrim(true).build())) {
            for (CSVRecord record : parser) {
                String externalId = getColumnValue(record, "Issue ID", "external_id", "id");
                String title = getColumnValue(record, "Title", "title", "subject");
                String description = getColumnValue(record, "Description", "description", "summary");
                String component = getColumnValue(record, "Component", "component", "module");
                String status = getColumnValue(record, "Status", "status", "state");
                String priority = getColumnValue(record, "Priority", "priority", "severity");
                String assignee = getColumnValue(record, "Assignee", "assignee", "fixer");
                String createdAtStr = getColumnValue(record, "Created At", "created_at", "date");
                String closedAtStr = getColumnValue(record, "Closed At", "closed_at");

                Instant createdAt = parseInstant(createdAtStr);
                Instant closedAt = parseInstant(closedAtStr);

                boolean isNew = issueNormalizer.normalizeAndSave(
                        externalId,
                        "CSV",
                        title,
                        description,
                        component,
                        status != null ? status.toUpperCase() : "CLOSED",
                        priority != null ? priority.toUpperCase() : "MEDIUM",
                        createdAt,
                        closedAt,
                        assignee
                );

                if (isNew) imported++; else updated++;
            }

            log.info("CSV import completed: {} imported, {} updated", imported, updated);
            return new int[]{imported, updated};

        } catch (Exception e) {
            log.error("Failed to parse CSV import data: {}", e.getMessage(), e);
            throw new RuntimeException("CSV import processing failed: " + e.getMessage(), e);
        }
    }

    private String getColumnValue(CSVRecord record, String... posibles) {
        for (String name : posibles) {
            if (record.isMapped(name)) {
                String val = record.get(name);
                if (val != null && !val.isBlank()) return val;
            }
        }
        return null;
    }

    private Instant parseInstant(String text) {
        if (text == null || text.isBlank()) return Instant.now();
        try {
            return Instant.parse(text);
        } catch (Exception e) {
            return Instant.now();
        }
    }
}
