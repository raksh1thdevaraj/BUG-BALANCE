package com.triage.ingestion;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.springframework.stereotype.Component;

import java.io.StringReader;
import java.util.*;

@Component
public class CsvColumnDetector {

    public static class ColumnMappingSuggestionDto {
        private List<String> detectedColumns;
        private Map<String, String> suggestedMappings;

        public ColumnMappingSuggestionDto() {}

        public ColumnMappingSuggestionDto(List<String> detectedColumns, Map<String, String> suggestedMappings) {
            this.detectedColumns = detectedColumns;
            this.suggestedMappings = suggestedMappings;
        }

        public List<String> getDetectedColumns() { return detectedColumns; }
        public void setDetectedColumns(List<String> detectedColumns) { this.detectedColumns = detectedColumns; }

        public Map<String, String> getSuggestedMappings() { return suggestedMappings; }
        public void setSuggestedMappings(Map<String, String> suggestedMappings) { this.suggestedMappings = suggestedMappings; }
    }

    public ColumnMappingSuggestionDto detectColumns(String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            return new ColumnMappingSuggestionDto(Collections.emptyList(), Collections.emptyMap());
        }

        try (CSVParser parser = new CSVParser(new StringReader(csvContent), CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build())) {
            List<String> columns = new ArrayList<>(parser.getHeaderNames());
            Map<String, String> suggestions = new HashMap<>();

            for (String col : columns) {
                String lower = col.toLowerCase(Locale.ROOT);
                if (lower.contains("id") || lower.contains("key") || lower.contains("bug") || lower.contains("issue")) {
                    suggestions.putIfAbsent("externalId", col);
                } else if (lower.contains("title") || lower.contains("subject") || lower.contains("summary")) {
                    suggestions.putIfAbsent("title", col);
                } else if (lower.contains("desc") || lower.contains("body") || lower.contains("detail")) {
                    suggestions.putIfAbsent("description", col);
                } else if (lower.contains("assign") || lower.contains("fixer") || lower.contains("dev") || lower.contains("user")) {
                    suggestions.putIfAbsent("assignee", col);
                } else if (lower.contains("comp") || lower.contains("module") || lower.contains("subsystem")) {
                    suggestions.putIfAbsent("component", col);
                } else if (lower.contains("prior") || lower.contains("sever")) {
                    suggestions.putIfAbsent("priority", col);
                } else if (lower.contains("stat") || lower.contains("state")) {
                    suggestions.putIfAbsent("status", col);
                } else if (lower.contains("create") || lower.contains("date")) {
                    suggestions.putIfAbsent("createdAt", col);
                } else if (lower.contains("close") || lower.contains("resolve")) {
                    suggestions.putIfAbsent("closedAt", col);
                }
            }

            return new ColumnMappingSuggestionDto(columns, suggestions);
        } catch (Exception e) {
            return new ColumnMappingSuggestionDto(Collections.emptyList(), Collections.emptyMap());
        }
    }
}
