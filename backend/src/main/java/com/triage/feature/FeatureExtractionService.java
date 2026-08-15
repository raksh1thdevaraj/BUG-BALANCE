package com.triage.feature;

import com.triage.issue.Issue;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Service
public class FeatureExtractionService {

    private final TfIdfVectorizer vectorizer;
    private final IssueFeatureVectorRepository featureVectorRepository;

    public FeatureExtractionService(TfIdfVectorizer vectorizer, IssueFeatureVectorRepository featureVectorRepository) {
        this.vectorizer = vectorizer;
        this.featureVectorRepository = featureVectorRepository;
    }

    @Transactional
    public Map<String, Double> getOrComputeVector(Issue issue) {
        Optional<IssueFeatureVector> cachedOpt = featureVectorRepository.findByIssueId(issue.getId());
        if (cachedOpt.isPresent()) {
            return vectorizer.deserializeVector(cachedOpt.get().getVectorJson());
        }

        String combinedText = (issue.getTitle() != null ? issue.getTitle() : "") + " " + (issue.getDescription() != null ? issue.getDescription() : "");
        Map<String, Double> vector = vectorizer.computeTfIdfVector(combinedText, null, 0);
        String json = vectorizer.serializeVector(vector);

        IssueFeatureVector saved = new IssueFeatureVector(null, issue, json, Instant.now());
        featureVectorRepository.save(saved);

        return vector;
    }

    public double calculateSimilarity(Issue issue1, Issue issue2) {
        Map<String, Double> v1 = getOrComputeVector(issue1);
        Map<String, Double> v2 = getOrComputeVector(issue2);
        return vectorizer.calculateCosineSimilarity(v1, v2);
    }
}
