package com.triage.feature;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.StringReader;
import java.util.*;

import org.apache.lucene.analysis.en.EnglishAnalyzer;

@Component
public class TfIdfVectorizer {

    private static final Logger log = LoggerFactory.getLogger(TfIdfVectorizer.class);
    private final StandardAnalyzer analyzer = new StandardAnalyzer(EnglishAnalyzer.ENGLISH_STOP_WORDS_SET);
    private final ObjectMapper objectMapper = new ObjectMapper();

    public List<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        List<String> tokens = new ArrayList<>();
        try (TokenStream tokenStream = analyzer.tokenStream("content", new StringReader(text))) {
            CharTermAttribute attr = tokenStream.addAttribute(CharTermAttribute.class);
            tokenStream.reset();
            while (tokenStream.incrementToken()) {
                tokens.add(attr.toString());
            }
            tokenStream.end();
        } catch (IOException e) {
            log.error("Failed to tokenize text with Lucene analyzer: {}", e.getMessage(), e);
        }
        return tokens;
    }

    public Map<String, Double> extractTermFrequencies(String text) {
        List<String> tokens = tokenize(text);
        if (tokens.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Integer> counts = new HashMap<>();
        for (String token : tokens) {
            counts.put(token, counts.getOrDefault(token, 0) + 1);
        }

        double totalTokens = tokens.size();
        Map<String, Double> tfMap = new HashMap<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            tfMap.put(entry.getKey(), entry.getValue() / totalTokens);
        }
        return tfMap;
    }

    public Map<String, Double> computeTfIdfVector(String text, Map<String, Integer> documentFrequencies, int totalDocuments) {
        Map<String, Double> tfMap = extractTermFrequencies(text);
        if (tfMap.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Double> tfIdfMap = new HashMap<>();
        for (Map.Entry<String, Double> entry : tfMap.entrySet()) {
            String term = entry.getKey();
            double tf = entry.getValue();
            double idf = 1.0;
            if (documentFrequencies != null && totalDocuments > 0) {
                int df = documentFrequencies.getOrDefault(term, 0);
                idf = Math.log((double) (totalDocuments + 1) / (df + 1)) + 1.0; // Smoothed IDF
            }
            tfIdfMap.put(term, tf * idf);
        }

        return tfIdfMap;
    }

    public double calculateCosineSimilarity(Map<String, Double> vec1, Map<String, Double> vec2) {
        if (vec1 == null || vec1.isEmpty() || vec2 == null || vec2.isEmpty()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        for (Map.Entry<String, Double> entry : vec1.entrySet()) {
            if (vec2.containsKey(entry.getKey())) {
                dotProduct += entry.getValue() * vec2.get(entry.getKey());
            }
        }

        double norm1 = 0.0;
        for (double v : vec1.values()) {
            norm1 += v * v;
        }
        norm1 = Math.sqrt(norm1);

        double norm2 = 0.0;
        for (double v : vec2.values()) {
            norm2 += v * v;
        }
        norm2 = Math.sqrt(norm2);

        if (norm1 == 0.0 || norm2 == 0.0) {
            return 0.0;
        }

        return dotProduct / (norm1 * norm2);
    }

    public String serializeVector(Map<String, Double> vector) {
        try {
            return objectMapper.writeValueAsString(vector);
        } catch (Exception e) {
            log.error("Failed to serialize vector to JSON: {}", e.getMessage());
            return "{}";
        }
    }

    public Map<String, Double> deserializeVector(String json) {
        if (json == null || json.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Double>>() {});
        } catch (Exception e) {
            log.error("Failed to deserialize vector from JSON: {}", e.getMessage());
            return Collections.emptyMap();
        }
    }
}
