package com.triage.dataset;

import com.triage.ingestion.CsvColumnDetector;
import com.triage.ingestion.GitHubClient;
import com.triage.ingestion.GitHubUrlParser;
import com.triage.ingestion.IssueNormalizer;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.StringReader;
import java.time.Instant;
import java.util.*;

@Service
public class DatasetService {

    private static final Logger log = LoggerFactory.getLogger(DatasetService.class);

    private final DatasetRepository datasetRepository;
    private final DatasetRecordRepository recordRepository;
    private final DatasetQualityAnalyzer qualityAnalyzer;
    private final CsvColumnDetector csvColumnDetector;
    private final GitHubClient gitHubClient;
    private final GitHubUrlParser gitHubUrlParser;
    private final IssueNormalizer issueNormalizer;

    public DatasetService(DatasetRepository datasetRepository,
                          DatasetRecordRepository recordRepository,
                          DatasetQualityAnalyzer qualityAnalyzer,
                          CsvColumnDetector csvColumnDetector,
                          GitHubClient gitHubClient,
                          GitHubUrlParser gitHubUrlParser,
                          IssueNormalizer issueNormalizer) {
        this.datasetRepository = datasetRepository;
        this.recordRepository = recordRepository;
        this.qualityAnalyzer = qualityAnalyzer;
        this.csvColumnDetector = csvColumnDetector;
        this.gitHubClient = gitHubClient;
        this.gitHubUrlParser = gitHubUrlParser;
        this.issueNormalizer = issueNormalizer;
    }

    public List<Dataset> getAllDatasets() {
        return datasetRepository.findAllByOrderByCreatedAtDesc();
    }

    public Optional<Dataset> getDatasetById(Long id) {
        return datasetRepository.findById(id);
    }

    public DatasetQualityReportDto getQualityReport(Long datasetId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new IllegalArgumentException("Dataset not found: " + datasetId));
        List<DatasetRecord> records = recordRepository.findByDatasetId(datasetId);
        return qualityAnalyzer.analyzeDataset(dataset, records);
    }

    public CsvColumnDetector.ColumnMappingSuggestionDto detectCsvColumns(String csvContent) {
        return csvColumnDetector.detectColumns(csvContent);
    }

    @Transactional
    public Dataset importCsvDataset(String datasetName, String csvContent, Map<String, String> userMappings) {
        if (csvContent == null || csvContent.isBlank()) {
            throw new IllegalArgumentException("CSV content cannot be empty");
        }

        String name = (datasetName != null && !datasetName.isBlank()) ? datasetName : "CSV Import " + Instant.now().hashCode();

        Dataset dataset = new Dataset();
        dataset.setName(name);
        dataset.setSourceType("CSV");
        dataset.setCreatedAt(Instant.now());
        Dataset savedDataset = datasetRepository.save(dataset);

        List<DatasetRecord> recordsToSave = new ArrayList<>();
        int validCount = 0;

        try (CSVParser parser = new CSVParser(new StringReader(csvContent), CSVFormat.DEFAULT.builder().setHeader().setSkipHeaderRecord(true).setTrim(true).build())) {
            int rowNum = 1;
            for (CSVRecord record : parser) {
                rowNum++;
                String extId = getMappedValue(record, userMappings, "externalId", "Issue ID", "external_id", "id");
                String title = getMappedValue(record, userMappings, "title", "Title", "title", "subject");
                String description = getMappedValue(record, userMappings, "description", "Description", "description", "summary");
                String component = getMappedValue(record, userMappings, "component", "Component", "component", "module");
                String priority = getMappedValue(record, userMappings, "priority", "Priority", "priority", "severity");
                String status = getMappedValue(record, userMappings, "status", "Status", "status", "state");
                String assignee = getMappedValue(record, userMappings, "assignee", "Assignee", "assignee", "fixer");

                if (extId == null || extId.isBlank()) extId = "CSV-ROW-" + rowNum;

                boolean isValid = true;
                String rejectionReason = null;

                if (title == null || title.isBlank()) {
                    isValid = false;
                    rejectionReason = "Missing title";
                }

                if (isValid) validCount++;

                DatasetRecord rec = new DatasetRecord();
                rec.setDataset(savedDataset);
                rec.setExternalId(extId);
                rec.setTitle(title != null ? title : "Untitled Issue");
                rec.setDescription(description);
                rec.setComponent(component != null ? component : "General");
                rec.setPriority(priority != null ? priority.toUpperCase() : "MEDIUM");
                rec.setSeverity(priority != null ? priority.toUpperCase() : "MEDIUM");
                rec.setStatus(status != null ? status.toUpperCase() : "CLOSED");
                rec.setAssignee(assignee);
                rec.setCreatedAt(Instant.now());
                rec.setClosedAt(Instant.now());
                rec.setIsValid(isValid);
                rec.setRejectionReason(rejectionReason);

                recordsToSave.add(rec);

                // If record is valid, also normalize & ingest into domain issue table
                if (isValid) {
                    issueNormalizer.normalizeAndSave(
                            extId, "CSV", rec.getTitle(), rec.getDescription(),
                            rec.getComponent(), rec.getStatus(), rec.getPriority(),
                            rec.getCreatedAt(), rec.getClosedAt(), rec.getAssignee()
                    );
                }
            }

            recordRepository.saveAll(recordsToSave);

            savedDataset.setTotalRecords(recordsToSave.size());
            savedDataset.setValidRecords(validCount);

            DatasetQualityReportDto report = qualityAnalyzer.analyzeDataset(savedDataset, recordsToSave);
            savedDataset.setQualityScore(report.getQualityScore());

            return datasetRepository.save(savedDataset);

        } catch (Exception e) {
            log.error("Failed to parse CSV dataset: {}", e.getMessage(), e);
            throw new RuntimeException("CSV dataset import failed: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Dataset importGitHubRepoDataset(String repoInput) {
        String[] ownerRepo = gitHubUrlParser.parseOwnerAndRepo(repoInput);
        String repoPath = ownerRepo[0] + "/" + ownerRepo[1];

        Dataset dataset = new Dataset();
        dataset.setName("GitHub: " + repoPath);
        dataset.setSourceType("GITHUB");
        dataset.setRepositoryUrl("https://github.com/" + repoPath);
        dataset.setCreatedAt(Instant.now());
        Dataset savedDataset = datasetRepository.save(dataset);

        GitHubClient.GitHubImportResult result = gitHubClient.importIssuesFromRepo(repoInput, savedDataset);

        savedDataset.setTotalRecords(result.totalFetched());
        savedDataset.setValidRecords(result.imported());
        savedDataset.setQualityScore(result.imported() > 0 ? 95.0 : 0.0);

        return datasetRepository.save(savedDataset);
    }

    private String getMappedValue(CSVRecord record, Map<String, String> userMappings, String fieldKey, String... defaults) {
        if (userMappings != null && userMappings.containsKey(fieldKey)) {
            String mappedCol = userMappings.get(fieldKey);
            if (mappedCol != null && record.isMapped(mappedCol)) {
                String val = record.get(mappedCol);
                if (val != null && !val.isBlank()) return val.trim();
            }
        }

        for (String d : defaults) {
            if (record.isMapped(d)) {
                String val = record.get(d);
                if (val != null && !val.isBlank()) return val.trim();
            }
        }
        return null;
    }
}
