package com.triage.developer;

import com.triage.feature.FeatureExtractionService;
import com.triage.feature.TfIdfVectorizer;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ExpertiseCalculator {

    private final DeveloperExpertiseRepository expertiseRepository;
    private final IssueRepository issueRepository;
    private final FeatureExtractionService featureExtractionService;
    private final TfIdfVectorizer vectorizer;

    @Value("${bugbalance.triage.weights.component-match:0.4}")
    private double weightComponent = 0.4;

    @Value("${bugbalance.triage.weights.text-similarity:0.4}")
    private double weightText = 0.4;

    @Value("${bugbalance.triage.weights.recency-fixes:0.2}")
    private double weightRecency = 0.2;

    public ExpertiseCalculator(DeveloperExpertiseRepository expertiseRepository,
                               IssueRepository issueRepository,
                               FeatureExtractionService featureExtractionService,
                               TfIdfVectorizer vectorizer) {
        this.expertiseRepository = expertiseRepository;
        this.issueRepository = issueRepository;
        this.featureExtractionService = featureExtractionService;
        this.vectorizer = vectorizer;
    }

    @Transactional(readOnly = true)
    public double calculateExpertiseScore(Developer developer, Issue issue) {
        return calculateExpertiseScoreAsOf(developer, issue, null);
    }

    @Transactional(readOnly = true)
    public double calculateExpertiseScoreAsOf(Developer developer, Issue issue, Instant cutoffDate) {
        // 1. Component Match Sub-Score
        double componentScore = 0.0;
        if (issue.getComponent() != null) {
            long fixCount;
            if (cutoffDate == null) {
                Optional<DeveloperExpertise> expOpt = expertiseRepository.findByDeveloperIdAndComponentId(developer.getId(), issue.getComponent().getId());
                fixCount = expOpt.map(DeveloperExpertise::getFixCount).orElse(0);
            } else {
                fixCount = issueRepository.findAll().stream()
                        .filter(i -> i.getComponent() != null && i.getComponent().getId().equals(issue.getComponent().getId()))
                        .filter(i -> i.getActualFixer() != null && i.getActualFixer().getId().equals(developer.getId()))
                        .filter(i -> i.getClosedAt() != null && i.getClosedAt().isBefore(cutoffDate))
                        .count();
            }
            if (fixCount > 0) {
                componentScore = Math.min(1.0, fixCount / 5.0); // 5+ fixes = max 1.0
            }
        }

        // 2. Text Similarity Sub-Score (Cosine similarity with developer's past fixes prior to cutoff)
        double textSimilarityScore = calculateDeveloperTextSimilarity(developer, issue, cutoffDate);

        // 3. Recency Weighted Fix Sub-Score
        double recencyScore = 0.0;
        Instant referenceTime = cutoffDate != null ? cutoffDate : Instant.now();
        Instant lastFixAt = null;
        if (cutoffDate == null) {
            Optional<DeveloperExpertise> expOpt = (issue.getComponent() != null) ?
                    expertiseRepository.findByDeveloperIdAndComponentId(developer.getId(), issue.getComponent().getId()) : Optional.empty();
            if (expOpt.isPresent()) {
                lastFixAt = expOpt.get().getLastFixAt();
            }
        } else {
            lastFixAt = issueRepository.findAll().stream()
                    .filter(i -> i.getActualFixer() != null && i.getActualFixer().getId().equals(developer.getId()))
                    .filter(i -> i.getClosedAt() != null && i.getClosedAt().isBefore(cutoffDate))
                    .map(Issue::getClosedAt)
                    .max(Instant::compareTo)
                    .orElse(null);
        }

        if (lastFixAt != null) {
            long daysSinceLastFix = ChronoUnit.DAYS.between(lastFixAt, referenceTime);
            recencyScore = Math.exp(-0.01 * Math.max(0, daysSinceLastFix)); // Exponential decay
        }

        double rawScore = (weightComponent * componentScore) + (weightText * textSimilarityScore) + (weightRecency * recencyScore);

        // 4. Cold-Start Fallback (Self-declared skills matching if no historical fixes)
        if (rawScore < 0.05 && developer.getSelfDeclaredSkills() != null && !developer.getSelfDeclaredSkills().isBlank()) {
            double skillMatch = calculateColdStartSkillMatch(developer.getSelfDeclaredSkills(), issue);
            if (skillMatch > 0.0) {
                return skillMatch * 0.35; // Cap cold-start synthetic score at 0.35
            }
        }

        return Math.min(1.0, Math.max(0.0, rawScore));
    }

    private double calculateDeveloperTextSimilarity(Developer developer, Issue targetIssue, Instant cutoffDate) {
        List<Issue> fixedIssues = issueRepository.findAll().stream()
                .filter(i -> i.getActualFixer() != null && i.getActualFixer().getId().equals(developer.getId()))
                .filter(i -> cutoffDate == null || (i.getClosedAt() != null && i.getClosedAt().isBefore(cutoffDate)))
                .filter(i -> !i.getId().equals(targetIssue.getId())) // Prevent self-leakage
                .toList();

        if (fixedIssues.isEmpty()) {
            return 0.0;
        }

        Map<String, Double> targetVector = featureExtractionService.getOrComputeVector(targetIssue);
        if (targetVector.isEmpty()) {
            return 0.0;
        }

        // Compute centroid vector of all issues fixed by this developer
        Map<String, Double> centroid = new HashMap<>();
        for (Issue fixed : fixedIssues) {
            Map<String, Double> vec = featureExtractionService.getOrComputeVector(fixed);
            for (Map.Entry<String, Double> e : vec.entrySet()) {
                centroid.put(e.getKey(), centroid.getOrDefault(e.getKey(), 0.0) + e.getValue());
            }
        }

        // Average terms
        double count = fixedIssues.size();
        for (Map.Entry<String, Double> entry : centroid.entrySet()) {
            centroid.put(entry.getKey(), entry.getValue() / count);
        }

        return vectorizer.calculateCosineSimilarity(centroid, targetVector);
    }

    private double calculateColdStartSkillMatch(String skillsText, Issue issue) {
        List<String> skillTokens = vectorizer.tokenize(skillsText);
        String targetText = (issue.getTitle() != null ? issue.getTitle() : "") + " " +
                (issue.getComponent() != null ? issue.getComponent().getName() : "");
        List<String> issueTokens = vectorizer.tokenize(targetText);

        if (skillTokens.isEmpty() || issueTokens.isEmpty()) return 0.0;

        long matchCount = skillTokens.stream().filter(issueTokens::contains).count();
        return matchCount > 0 ? Math.min(1.0, matchCount / 2.0) : 0.0;
    }
}
