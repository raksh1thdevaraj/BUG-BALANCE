package com.triage.feature;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TfIdfVectorizerTest {

    private TfIdfVectorizer vectorizer;

    @BeforeEach
    void setUp() {
        vectorizer = new TfIdfVectorizer();
    }

    @Test
    void testTokenizeText() {
        List<String> tokens = vectorizer.tokenize("Fix NullPointerException in Spring Security JwtAuthFilter");
        assertNotNull(tokens);
        assertTrue(tokens.contains("security"));
        assertTrue(tokens.contains("nullpointerexception"));
        assertFalse(tokens.contains("in")); // stopword removed
    }

    @Test
    void testCosineSimilarityIdenticalVectors() {
        Map<String, Double> vec = Map.of("security", 0.5, "auth", 0.5);
        double sim = vectorizer.calculateCosineSimilarity(vec, vec);
        assertEquals(1.0, sim, 0.001);
    }

    @Test
    void testCosineSimilarityOrthogonalVectors() {
        Map<String, Double> vec1 = Map.of("frontend", 1.0);
        Map<String, Double> vec2 = Map.of("database", 1.0);
        double sim = vectorizer.calculateCosineSimilarity(vec1, vec2);
        assertEquals(0.0, sim, 0.001);
    }

    @Test
    void testComputeTfIdfVectorWithIdf() {
        Map<String, Integer> dfMap = Map.of("security", 1, "common", 10);
        Map<String, Double> tfidf = vectorizer.computeTfIdfVector("security common", dfMap, 10);

        assertNotNull(tfidf);
        assertTrue(tfidf.containsKey("security"));
        // Rare term 'security' (DF=1) should have higher IDF weight than common term 'common' (DF=10)
        assertTrue(tfidf.get("security") > tfidf.get("common"));
    }
}
