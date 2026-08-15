package com.triage.ml;

import java.util.List;

public class MLPredictionRequest {
    private String title;
    private String body;
    private List<String> labels;

    public MLPredictionRequest() {}

    public MLPredictionRequest(String title, String body, List<String> labels) {
        this.title = title;
        this.body = body;
        this.labels = labels;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public List<String> getLabels() { return labels; }
    public void setLabels(List<String> labels) { this.labels = labels; }
}
