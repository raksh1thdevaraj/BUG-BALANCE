package com.triage.evaluation;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "evaluation_run")
public class EvaluationRun {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String strategy;

    @Column(name = "lambda_value")
    private Double lambdaValue;

    @Column(name = "dataset_split_date")
    private Instant datasetSplitDate;

    @Column(name = "run_at", nullable = false)
    private Instant runAt = Instant.now();

    @Column(columnDefinition = "TEXT")
    private String notes;

    public EvaluationRun() {}

    public EvaluationRun(Long id, String strategy, Double lambdaValue, Instant datasetSplitDate, Instant runAt, String notes) {
        this.id = id;
        this.strategy = strategy;
        this.lambdaValue = lambdaValue;
        this.datasetSplitDate = datasetSplitDate;
        this.runAt = runAt != null ? runAt : Instant.now();
        this.notes = notes;
    }

    public static EvaluationRunBuilder builder() {
        return new EvaluationRunBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getStrategy() { return strategy; }
    public void setStrategy(String strategy) { this.strategy = strategy; }

    public Double getLambdaValue() { return lambdaValue; }
    public void setLambdaValue(Double lambdaValue) { this.lambdaValue = lambdaValue; }

    public Instant getDatasetSplitDate() { return datasetSplitDate; }
    public void setDatasetSplitDate(Instant datasetSplitDate) { this.datasetSplitDate = datasetSplitDate; }

    public Instant getRunAt() { return runAt; }
    public void setRunAt(Instant runAt) { this.runAt = runAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static class EvaluationRunBuilder {
        private Long id;
        private String strategy;
        private Double lambdaValue;
        private Instant datasetSplitDate;
        private Instant runAt = Instant.now();
        private String notes;

        EvaluationRunBuilder() {}

        public EvaluationRunBuilder id(Long id) { this.id = id; return this; }
        public EvaluationRunBuilder strategy(String strategy) { this.strategy = strategy; return this; }
        public EvaluationRunBuilder lambdaValue(Double lambdaValue) { this.lambdaValue = lambdaValue; return this; }
        public EvaluationRunBuilder datasetSplitDate(Instant datasetSplitDate) { this.datasetSplitDate = datasetSplitDate; return this; }
        public EvaluationRunBuilder runAt(Instant runAt) { this.runAt = runAt; return this; }
        public EvaluationRunBuilder notes(String notes) { this.notes = notes; return this; }

        public EvaluationRun build() {
            return new EvaluationRun(id, strategy, lambdaValue, datasetSplitDate, runAt, notes);
        }
    }
}
