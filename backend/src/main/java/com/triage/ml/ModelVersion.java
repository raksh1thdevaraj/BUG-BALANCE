package com.triage.ml;

import com.triage.dataset.Dataset;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "model_version")
public class ModelVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dataset_id")
    private Dataset dataset;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "version", nullable = false)
    private String version;

    @Column(name = "algorithm_type", nullable = false)
    private String algorithmType;

    @Column(name = "training_size", nullable = false)
    private int trainingSize;

    @Column(name = "test_size", nullable = false)
    private int testSize;

    @Column(name = "top1_accuracy", nullable = false)
    private double top1Accuracy;

    @Column(name = "top3_accuracy", nullable = false)
    private double top3Accuracy;

    @Column(name = "top5_accuracy", nullable = false)
    private double top5Accuracy;

    @Column(name = "f1_score", nullable = false)
    private double f1Score;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "trained_at", nullable = false)
    private Instant trainedAt = Instant.now();

    public ModelVersion() {}

    public ModelVersion(Long id, Dataset dataset, String name, String version, String algorithmType, int trainingSize, int testSize, double top1Accuracy, double top3Accuracy, double top5Accuracy, double f1Score, Boolean isActive, Instant trainedAt) {
        this.id = id;
        this.dataset = dataset;
        this.name = name;
        this.version = version;
        this.algorithmType = algorithmType;
        this.trainingSize = trainingSize;
        this.testSize = testSize;
        this.top1Accuracy = top1Accuracy;
        this.top3Accuracy = top3Accuracy;
        this.top5Accuracy = top5Accuracy;
        this.f1Score = f1Score;
        this.isActive = isActive != null ? isActive : true;
        this.trainedAt = trainedAt != null ? trainedAt : Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Dataset getDataset() { return dataset; }
    public void setDataset(Dataset dataset) { this.dataset = dataset; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public String getAlgorithmType() { return algorithmType; }
    public void setAlgorithmType(String algorithmType) { this.algorithmType = algorithmType; }

    public int getTrainingSize() { return trainingSize; }
    public void setTrainingSize(int trainingSize) { this.trainingSize = trainingSize; }

    public int getTestSize() { return testSize; }
    public void setTestSize(int testSize) { this.testSize = testSize; }

    public double getTop1Accuracy() { return top1Accuracy; }
    public void setTop1Accuracy(double top1Accuracy) { this.top1Accuracy = top1Accuracy; }

    public double getTop3Accuracy() { return top3Accuracy; }
    public void setTop3Accuracy(double top3Accuracy) { this.top3Accuracy = top3Accuracy; }

    public double getTop5Accuracy() { return top5Accuracy; }
    public void setTop5Accuracy(double top5Accuracy) { this.top5Accuracy = top5Accuracy; }

    public double getF1Score() { return f1Score; }
    public void setF1Score(double f1Score) { this.f1Score = f1Score; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }

    public Instant getTrainedAt() { return trainedAt; }
    public void setTrainedAt(Instant trainedAt) { this.trainedAt = trainedAt; }
}
