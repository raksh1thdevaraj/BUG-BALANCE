package com.triage.ml;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class MLPredictionService {

    private static final Logger log = LoggerFactory.getLogger(MLPredictionService.class);

    private final RestTemplate restTemplate;

    @Value("${ml.service.url:http://localhost:8000}")
    private String mlServiceUrl;

    public MLPredictionService() {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3000);
        requestFactory.setReadTimeout(5000);
        this.restTemplate = new RestTemplate(requestFactory);
    }

    public MLPredictionResponse predictIssue(String title, String body, List<String> labels) {
        String endpoint = mlServiceUrl + "/predict";
        log.info("Calling ML Service for prediction at endpoint: {}", endpoint);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            MLPredictionRequest request = new MLPredictionRequest(title, body, labels != null ? labels : List.of());
            HttpEntity<MLPredictionRequest> entity = new HttpEntity<>(request, headers);

            MLPredictionResponse response = restTemplate.postForObject(endpoint, entity, MLPredictionResponse.class);

            if (response != null) {
                log.info("ML Service Prediction Success: IssueType={} (conf={}), Priority={} (conf={}), Status={}",
                        response.getIssueType(), response.getIssueTypeConfidence(),
                        response.getPriority(), response.getPriorityConfidence(),
                        response.getTriageStatus());
                return response;
            }
        } catch (Exception e) {
            log.warn("ML Service call failed or timed out: {}. Using graceful fallback prediction.", e.getMessage());
        }

        // Graceful fallback if Python ML service is unreachable
        return new MLPredictionResponse(
                "BUG", 0.50,
                "MEDIUM", 0.50,
                0.50, "LOW_CONFIDENCE",
                "ML Service unavailable. Safe fallback predictions applied."
        );
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getMetrics() {
        String endpoint = mlServiceUrl + "/metrics";
        try {
            return restTemplate.getForObject(endpoint, Map.class);
        } catch (Exception e) {
            log.warn("Failed to fetch ML service evaluation metrics: {}", e.getMessage());
            return Map.of(
                    "status", "UNAVAILABLE",
                    "error", "Python ML Service is unreachable at " + mlServiceUrl
            );
        }
    }
}
