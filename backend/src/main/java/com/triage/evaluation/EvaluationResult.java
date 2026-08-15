package com.triage.evaluation;

import jakarta.persistence.*;

@Entity
@Table(name = "evaluation_result")
public class EvaluationResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "evaluation_run_id", nullable = false)
    private EvaluationRun evaluationRun;

    @Column(name = "top1_accuracy", nullable = false)
    private Double top1Accuracy;

    @Column(name = "top3_accuracy", nullable = false)
    private Double top3Accuracy;

    @Column(name = "top5_accuracy", nullable = false)
    private Double top5Accuracy;

    @Column(name = "workload_variance", nullable = false)
    private Double workloadVariance;

    @Column(name = "gini_coefficient", nullable = false)
    private Double giniCoefficient;

    public EvaluationResult() {}

    public EvaluationResult(Long id, EvaluationRun evaluationRun, Double top1Accuracy, Double top3Accuracy, Double top5Accuracy, Double workloadVariance, Double giniCoefficient) {
        this.id = id;
        this.evaluationRun = evaluationRun;
        this.top1Accuracy = top1Accuracy;
        this.top3Accuracy = top3Accuracy;
        this.top5Accuracy = top5Accuracy;
        this.workloadVariance = workloadVariance;
        this.giniCoefficient = giniCoefficient;
    }

    public static EvaluationResultBuilder builder() {
        return new EvaluationResultBuilder();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public EvaluationRun getEvaluationRun() { return evaluationRun; }
    public void setEvaluationRun(EvaluationRun evaluationRun) { this.evaluationRun = evaluationRun; }

    public Double getTop1Accuracy() { return top1Accuracy; }
    public void setTop1Accuracy(Double top1Accuracy) { this.top1Accuracy = top1Accuracy; }

    public Double getTop3Accuracy() { return top3Accuracy; }
    public void setTop3Accuracy(Double top3Accuracy) { this.top3Accuracy = top3Accuracy; }

    public Double getTop5Accuracy() { return top5Accuracy; }
    public void setTop5Accuracy(Double top5Accuracy) { this.top5Accuracy = top5Accuracy; }

    public Double getWorkloadVariance() { return workloadVariance; }
    public void setWorkloadVariance(Double workloadVariance) { this.workloadVariance = workloadVariance; }

    public Double getGiniCoefficient() { return giniCoefficient; }
    public void setGiniCoefficient(Double giniCoefficient) { this.giniCoefficient = giniCoefficient; }

    public static class EvaluationResultBuilder {
        private Long id;
        private EvaluationRun evaluationRun;
        private Double top1Accuracy;
        private Double top3Accuracy;
        private Double top5Accuracy;
        private Double workloadVariance;
        private Double giniCoefficient;

        EvaluationResultBuilder() {}

        public EvaluationResultBuilder id(Long id) { this.id = id; return this; }
        public EvaluationResultBuilder evaluationRun(EvaluationRun evaluationRun) { this.evaluationRun = evaluationRun; return this; }
        public EvaluationResultBuilder top1Accuracy(Double top1Accuracy) { this.top1Accuracy = top1Accuracy; return this; }
        public EvaluationResultBuilder top3Accuracy(Double top3Accuracy) { this.top3Accuracy = top3Accuracy; return this; }
        public EvaluationResultBuilder top5Accuracy(Double top5Accuracy) { this.top5Accuracy = top5Accuracy; return this; }
        public EvaluationResultBuilder workloadVariance(Double workloadVariance) { this.workloadVariance = workloadVariance; return this; }
        public EvaluationResultBuilder giniCoefficient(Double giniCoefficient) { this.giniCoefficient = giniCoefficient; return this; }

        public EvaluationResult build() {
            return new EvaluationResult(id, evaluationRun, top1Accuracy, top3Accuracy, top5Accuracy, workloadVariance, giniCoefficient);
        }
    }
}
