package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.issue.Issue;
import com.triage.workload.WorkloadTracker;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Component
public class RandomStrategy implements RankingStrategy {

    private final WorkloadTracker workloadTracker;
    private final Random random = new Random(42); // Fixed seed for reproducibility

    public RandomStrategy(WorkloadTracker workloadTracker) {
        this.workloadTracker = workloadTracker;
    }

    @Override
    public String getStrategyName() {
        return "RANDOM";
    }

    @Override
    public List<RankedCandidateDto> rankCandidates(Issue issue, List<Developer> candidates, double lambda, int topK) {
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyList();
        }

        List<Developer> shuffled = new ArrayList<>(candidates);
        Collections.shuffle(shuffled, random);

        double teamAvg = workloadTracker.getTeamAverageOpenIssues();
        List<RankedCandidateDto> results = new ArrayList<>();

        for (int i = 0; i < Math.min(topK, shuffled.size()); i++) {
            Developer dev = shuffled.get(i);
            int openCount = workloadTracker.getOpenIssueCount(dev.getId());
            double normWorkload = workloadTracker.getNormalizedWorkload(dev.getId());
            double score = Math.round((1.0 - (i * 0.15)) * 100.0) / 100.0;

            List<String> bullets = List.of(
                    "Baseline Random assignment strategy.",
                    String.format("Current open issues: %d (Team average: %.1f).", openCount, teamAvg)
            );

            results.add(new RankedCandidateDto(
                    dev.getId(),
                    dev.getDisplayName(),
                    i + 1,
                    score,
                    normWorkload,
                    score,
                    bullets,
                    false
            ));
        }

        return results;
    }
}
