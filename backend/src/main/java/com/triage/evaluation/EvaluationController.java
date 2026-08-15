package com.triage.evaluation;

import com.triage.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/evaluation")
@Tag(name = "Research Evaluation", description = "Offline Batch Evaluation Engine and Lambda-Sweep Trade-Off Experiments")
public class EvaluationController {

    private final EvaluationHarness evaluationHarness;
    private final EvaluationResultRepository resultRepository;
    private final com.triage.ml.MLPredictionService mlPredictionService;

    public EvaluationController(EvaluationHarness evaluationHarness,
                                EvaluationResultRepository resultRepository,
                                com.triage.ml.MLPredictionService mlPredictionService) {
        this.evaluationHarness = evaluationHarness;
        this.resultRepository = resultRepository;
        this.mlPredictionService = mlPredictionService;
    }

    @PostMapping("/run")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Execute offline batch evaluation and lambda-sweep trade-off experiment (Admin only)")
    public ResponseEntity<ApiResponse<List<EvaluationResultDto>>> runEvaluation(@RequestBody(required = false) EvaluationRequest request) {
        List<String> strats = request != null ? request.getStrategies() : List.of("RANDOM", "ACCURACY_ONLY", "WORKLOAD_AWARE");
        List<Double> lambdas = request != null ? request.getLambdaValues() : List.of(0.0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0);

        List<EvaluationResultDto> results = evaluationHarness.runFullEvaluationBatch(strats, lambdas);
        return ResponseEntity.ok(ApiResponse.success(results, "Evaluation experiment batch executed successfully"));
    }

    @GetMapping("/results")
    @Operation(summary = "Get historical evaluation results")
    public ResponseEntity<ApiResponse<List<EvaluationResultDto>>> getResults() {
        List<EvaluationResult> entities = resultRepository.findAllByOrderByEvaluationRun_RunAtDesc();
        List<EvaluationResultDto> dtos = entities.stream().map(EvaluationResultDto::fromEntity).toList();
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }

    @GetMapping("/results/lambda-sweep")
    @Operation(summary = "Get accuracy vs workload fairness trade-off curve points across lambda range [0.0, 1.0]")
    public ResponseEntity<ApiResponse<List<LambdaSweepPointDto>>> getLambdaSweep() {
        List<EvaluationResult> entities = resultRepository.findAllByOrderByEvaluationRun_RunAtDesc();

        List<LambdaSweepPointDto> points = new ArrayList<>();
        entities.stream()
                .filter(r -> "WORKLOAD_AWARE".equalsIgnoreCase(r.getEvaluationRun().getStrategy()) && r.getEvaluationRun().getLambdaValue() != null)
                .sorted(Comparator.comparingDouble(r -> r.getEvaluationRun().getLambdaValue()))
                .forEach(r -> {
                    points.add(new LambdaSweepPointDto(
                            r.getEvaluationRun().getLambdaValue(),
                            r.getTop3Accuracy(),
                            r.getWorkloadVariance(),
                            r.getGiniCoefficient()
                    ));
                });

        return ResponseEntity.ok(ApiResponse.success(points));
    }

    @GetMapping("/ml-metrics")
    @Operation(summary = "Get actual Python ML classification performance metrics (Accuracy, F1, Confusion Matrix, Latency)")
    public ResponseEntity<ApiResponse<java.util.Map<String, Object>>> getMlMetrics() {
        return ResponseEntity.ok(ApiResponse.success(mlPredictionService.getMetrics()));
    }
}
