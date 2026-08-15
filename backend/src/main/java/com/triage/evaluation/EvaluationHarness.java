package com.triage.evaluation;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.triage.RankedCandidateDto;
import com.triage.triage.RankingStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
public class EvaluationHarness {

    private static final Logger log = LoggerFactory.getLogger(EvaluationHarness.class);

    private final IssueRepository issueRepository;
    private final DeveloperRepository developerRepository;
    private final EvaluationRunRepository runRepository;
    private final EvaluationResultRepository resultRepository;
    private final MetricsCalculator metricsCalculator;
    private final Map<String, RankingStrategy> strategyMap;

    public EvaluationHarness(IssueRepository issueRepository,
                             DeveloperRepository developerRepository,
                             EvaluationRunRepository runRepository,
                             EvaluationResultRepository resultRepository,
                             MetricsCalculator metricsCalculator,
                             List<RankingStrategy> strategies) {
        this.issueRepository = issueRepository;
        this.developerRepository = developerRepository;
        this.runRepository = runRepository;
        this.resultRepository = resultRepository;
        this.metricsCalculator = metricsCalculator;

        Map<String, RankingStrategy> map = new HashMap<>();
        for (RankingStrategy s : strategies) {
            map.put(s.getStrategyName().toUpperCase(), s);
        }
        this.strategyMap = map;
    }

    @Transactional
    public List<EvaluationResultDto> runFullEvaluationBatch(List<String> requestedStrategies, List<Double> requestedLambdas) {
        log.info("Starting reproducible offline evaluation batch over historical issues...");

        List<Issue> closedIssues = issueRepository.findAll().stream()
                .filter(i -> "CLOSED".equalsIgnoreCase(i.getStatus()) && i.getActualFixer() != null)
                .sorted(Comparator.comparing(Issue::getCreatedAt))
                .toList();

        if (closedIssues.size() < 3) {
            log.warn("Insufficient closed issues for evaluation split (minimum 3 required). Using all available closed issues.");
        }

        // 70% Train / 30% Held-out Test Split
        int splitIndex = (int) (closedIssues.size() * 0.7);
        List<Issue> testSet = closedIssues.size() > 2 ? closedIssues.subList(splitIndex, closedIssues.size()) : closedIssues;
        Instant splitDate = !testSet.isEmpty() ? testSet.get(0).getCreatedAt() : Instant.now();

        List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
        if (activeDevs.isEmpty()) {
            throw new IllegalStateException("No active developers found for evaluation harness execution.");
        }

        List<String> stratsToRun = (requestedStrategies != null && !requestedStrategies.isEmpty())
                ? requestedStrategies : List.of("RANDOM", "ACCURACY_ONLY", "WORKLOAD_AWARE");

        List<Double> lambdasToRun = (requestedLambdas != null && !requestedLambdas.isEmpty())
                ? requestedLambdas : List.of(0.0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0);

        List<EvaluationResultDto> outputResults = new ArrayList<>();

        for (String stratName : stratsToRun) {
            RankingStrategy strategy = strategyMap.get(stratName.toUpperCase());
            if (strategy == null) continue;

            if ("WORKLOAD_AWARE".equalsIgnoreCase(stratName)) {
                for (double lam : lambdasToRun) {
                    EvaluationResultDto res = evaluateSingleStrategy(strategy, activeDevs, testSet, splitDate, lam);
                    outputResults.add(res);
                }
            } else {
                EvaluationResultDto res = evaluateSingleStrategy(strategy, activeDevs, testSet, splitDate, 0.0);
                outputResults.add(res);
            }
        }

        log.info("Finished full evaluation batch. Processed {} evaluation runs.", outputResults.size());
        return outputResults;
    }

    private EvaluationResultDto evaluateSingleStrategy(RankingStrategy strategy, List<Developer> activeDevs, List<Issue> testSet, Instant splitDate, double lambda) {
        List<Boolean> top1Matches = new ArrayList<>();
        List<Boolean> top3Matches = new ArrayList<>();
        List<Boolean> top5Matches = new ArrayList<>();

        Map<Long, Integer> simulatedLoads = new HashMap<>();
        for (Developer d : activeDevs) {
            simulatedLoads.put(d.getId(), 0);
        }

        for (Issue testIssue : testSet) {
            Long groundTruthFixerId = testIssue.getActualFixer().getId();

            List<RankedCandidateDto> suggestions = strategy.rankCandidatesAsOf(testIssue, activeDevs, lambda, 5, testIssue.getCreatedAt());

            top1Matches.add(isMatchInTopK(suggestions, groundTruthFixerId, 1));
            top3Matches.add(isMatchInTopK(suggestions, groundTruthFixerId, 3));
            top5Matches.add(isMatchInTopK(suggestions, groundTruthFixerId, 5));

            // Simulate assignment load increment for top candidate
            if (!suggestions.isEmpty()) {
                Long topDevId = suggestions.get(0).getDeveloperId();
                simulatedLoads.put(topDevId, simulatedLoads.getOrDefault(topDevId, 0) + 1);
            }
        }

        double top1Acc = metricsCalculator.calculateTopKAccuracy(top1Matches);
        double top3Acc = metricsCalculator.calculateTopKAccuracy(top3Matches);
        double top5Acc = metricsCalculator.calculateTopKAccuracy(top5Matches);

        List<Integer> finalLoadCounts = new ArrayList<>(simulatedLoads.values());
        double variance = metricsCalculator.calculateWorkloadVariance(finalLoadCounts);
        double gini = metricsCalculator.calculateGiniCoefficient(finalLoadCounts);

        EvaluationRun run = EvaluationRun.builder()
                .strategy(strategy.getStrategyName())
                .lambdaValue(lambda)
                .datasetSplitDate(splitDate)
                .runAt(Instant.now())
                .notes(String.format("Replayed %d test issues across %d active developers.", testSet.size(), activeDevs.size()))
                .build();

        EvaluationRun savedRun = runRepository.save(run);

        EvaluationResult result = EvaluationResult.builder()
                .evaluationRun(savedRun)
                .top1Accuracy(top1Acc)
                .top3Accuracy(top3Acc)
                .top5Accuracy(top5Acc)
                .workloadVariance(variance)
                .giniCoefficient(gini)
                .build();

        EvaluationResult savedResult = resultRepository.save(result);
        return EvaluationResultDto.fromEntity(savedResult);
    }

    private boolean isMatchInTopK(List<RankedCandidateDto> suggestions, Long groundTruthFixerId, int k) {
        int limit = Math.min(k, suggestions.size());
        for (int i = 0; i < limit; i++) {
            if (suggestions.get(i).getDeveloperId().equals(groundTruthFixerId)) {
                return true;
            }
        }
        return false;
    }
}
