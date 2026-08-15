package com.triage.ml;

import com.triage.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/models")
@Tag(name = "Model Management & Training", description = "Train, Version, and Evaluate Bug Triage Models")
public class ModelController {

    private final ModelVersionRepository modelVersionRepository;
    private final ModelTrainerService modelTrainerService;

    public ModelController(ModelVersionRepository modelVersionRepository, ModelTrainerService modelTrainerService) {
        this.modelVersionRepository = modelVersionRepository;
        this.modelTrainerService = modelTrainerService;
    }

    @GetMapping
    @Operation(summary = "Get list of all trained model versions")
    public ResponseEntity<ApiResponse<List<ModelVersion>>> getAllModels() {
        return ResponseEntity.ok(ApiResponse.success(modelVersionRepository.findAllByOrderByTrainedAtDesc()));
    }

    @GetMapping("/active")
    @Operation(summary = "Get currently active trained model version")
    public ResponseEntity<ApiResponse<ModelVersion>> getActiveModel() {
        return modelVersionRepository.findFirstByIsActiveTrueOrderByTrainedAtDesc()
                .map(m -> ResponseEntity.ok(ApiResponse.success(m)))
                .orElse(ResponseEntity.notFound().build());
    }

    public static class ModelTrainRequest {
        private Long datasetId;
        private String algorithmType;

        public ModelTrainRequest() {}

        public Long getDatasetId() { return datasetId; }
        public void setDatasetId(Long datasetId) { this.datasetId = datasetId; }

        public String getAlgorithmType() { return algorithmType; }
        public void setAlgorithmType(String algorithmType) { this.algorithmType = algorithmType; }
    }

    @PostMapping("/train")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Execute model training pipeline on dataset (Admin only)")
    public ResponseEntity<ApiResponse<ModelVersion>> trainModel(@RequestBody(required = false) ModelTrainRequest request) {
        Long datasetId = request != null ? request.getDatasetId() : null;
        String algo = request != null ? request.getAlgorithmType() : "TFIDF_SIMILARITY";

        ModelVersion modelVersion = modelTrainerService.trainAndEvaluateModel(datasetId, algo);
        return ResponseEntity.ok(ApiResponse.success(modelVersion, "Model trained and persisted successfully"));
    }
}
