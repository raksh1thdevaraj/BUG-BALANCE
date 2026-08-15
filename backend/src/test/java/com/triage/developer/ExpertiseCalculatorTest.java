package com.triage.developer;

import com.triage.feature.FeatureExtractionService;
import com.triage.feature.TfIdfVectorizer;
import com.triage.issue.Component;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ExpertiseCalculatorTest {

    private DeveloperExpertiseRepository expertiseRepository;
    private IssueRepository issueRepository;
    private FeatureExtractionService featureExtractionService;
    private TfIdfVectorizer vectorizer;
    private ExpertiseCalculator calculator;

    @BeforeEach
    void setUp() {
        expertiseRepository = mock(DeveloperExpertiseRepository.class);
        issueRepository = mock(IssueRepository.class);
        featureExtractionService = mock(FeatureExtractionService.class);
        vectorizer = new TfIdfVectorizer();
        calculator = new ExpertiseCalculator(expertiseRepository, issueRepository, featureExtractionService, vectorizer);
    }

    @Test
    void testCalculateExpertiseScore_WithHistoricalFixes() {
        Component comp = new Component(1L, "Backend", "Backend Services");
        Issue issue = new Issue(101L, "GH-101", "GITHUB", "Fix Database Timeout", "Description", comp, "OPEN", "HIGH", null, null, null);
        Developer dev = new Developer(1L, null, "Raj Patel", true, Instant.now().minus(365, ChronoUnit.DAYS), "Java, SQL");

        DeveloperExpertise expertise = new DeveloperExpertise(1L, dev, comp, 10, Instant.now().minus(5, ChronoUnit.DAYS), 0.85);

        when(expertiseRepository.findByDeveloperIdAndComponentId(1L, 1L)).thenReturn(Optional.of(expertise));
        when(featureExtractionService.getOrComputeVector(any())).thenReturn(Map.of("database", 0.5, "timeout", 0.5));
        when(issueRepository.findAll()).thenReturn(List.of());

        double score = calculator.calculateExpertiseScore(dev, issue);

        assertTrue(score > 0.0, "Score should be positive for historical fixer");
        assertTrue(score <= 1.0, "Score should not exceed 1.0");
    }

    @Test
    void testCalculateExpertiseScore_ColdStartFallback() {
        Component comp = new Component(2L, "Frontend", "Frontend UI");
        Issue issue = new Issue(102L, "GH-102", "GITHUB", "React State Bug", "Description", comp, "OPEN", "MEDIUM", null, null, null);
        Developer coldDev = new Developer(2L, null, "Priya Sharma", true, Instant.now().minus(5, ChronoUnit.DAYS), "React, TypeScript, CSS");

        when(expertiseRepository.findByDeveloperIdAndComponentId(2L, 2L)).thenReturn(Optional.empty());
        when(issueRepository.findAll()).thenReturn(List.of());

        double score = calculator.calculateExpertiseScore(coldDev, issue);

        assertTrue(score > 0.0, "Cold start dev with matching self-declared skill React should receive fallback score");
    }
}
