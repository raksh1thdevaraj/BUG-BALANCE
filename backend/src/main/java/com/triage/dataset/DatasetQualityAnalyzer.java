package com.triage.dataset;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DatasetQualityAnalyzer {

    public DatasetQualityReportDto analyzeDataset(Dataset dataset, List<DatasetRecord> records) {
        if (records == null || records.isEmpty()) {
            return new DatasetQualityReportDto(
                    dataset.getId(),
                    dataset.getName(),
                    0, 0, 0, 0, 0, 0,
                    0.0, 0.0, 0.0, 0.0,
                    Collections.emptyMap(),
                    Collections.emptyMap()
            );
        }

        int total = records.size();
        int valid = 0;
        int rejected = 0;
        int resolved = 0;
        int unresolved = 0;
        int missingAssignee = 0;
        int missingDescription = 0;

        Set<String> seenExternalIds = new HashSet<>();
        int duplicates = 0;

        Set<String> uniqueDevelopers = new HashSet<>();
        Map<String, Integer> devCounts = new HashMap<>();
        Map<String, Integer> compCounts = new HashMap<>();

        for (DatasetRecord rec : records) {
            if (!rec.getIsValid()) {
                rejected++;
            } else {
                valid++;
            }

            if (seenExternalIds.contains(rec.getExternalId())) {
                duplicates++;
            } else {
                seenExternalIds.add(rec.getExternalId());
            }

            if ("CLOSED".equalsIgnoreCase(rec.getStatus()) || "RESOLVED".equalsIgnoreCase(rec.getStatus())) {
                resolved++;
            } else {
                unresolved++;
            }

            if (rec.getAssignee() == null || rec.getAssignee().isBlank()) {
                missingAssignee++;
            } else {
                uniqueDevelopers.add(rec.getAssignee().trim());
                devCounts.put(rec.getAssignee().trim(), devCounts.getOrDefault(rec.getAssignee().trim(), 0) + 1);
            }

            if (rec.getDescription() == null || rec.getDescription().isBlank()) {
                missingDescription++;
            }

            String comp = (rec.getComponent() != null && !rec.getComponent().isBlank()) ? rec.getComponent().trim() : "General";
            compCounts.put(comp, compCounts.getOrDefault(comp, 0) + 1);
        }

        double missingAssigneePct = Math.round(((double) missingAssignee / total) * 1000.0) / 10.0;
        double missingDescPct = Math.round(((double) missingDescription / total) * 1000.0) / 10.0;
        double duplicatePct = Math.round(((double) duplicates / total) * 1000.0) / 10.0;

        // Quality score: 100 - penalties for missing data & duplicates
        double quality = 100.0 - (missingAssigneePct * 0.4) - (missingDescPct * 0.3) - (duplicatePct * 0.3);
        double qualityScore = Math.max(0.0, Math.round(quality * 10.0) / 10.0);

        return new DatasetQualityReportDto(
                dataset.getId(),
                dataset.getName(),
                total,
                valid,
                rejected,
                resolved,
                unresolved,
                uniqueDevelopers.size(),
                missingAssigneePct,
                missingDescPct,
                duplicatePct,
                qualityScore,
                devCounts,
                compCounts
        );
    }
}
