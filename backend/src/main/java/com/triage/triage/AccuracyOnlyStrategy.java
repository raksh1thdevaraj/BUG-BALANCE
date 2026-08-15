package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.developer.ExpertiseCalculator;
import com.triage.issue.Issue;
import com.triage.workload.WorkloadTracker;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class AccuracyOnlyStrategy implements RankingStrategy {

    private final ExpertiseCalculator expertiseCalculator;
    private final WorkloadTracker workloadTracker;
    private final ExplanationBuilder explanationBuilder;

    public AccuracyOnlyStrategy(ExpertiseCalculator expertiseCalculator,
                                 WorkloadTracker workloadTracker,
                                 ExplanationBuilder explanationBuilder) {
        this.expertiseCalculator = expertiseCalculator;
        this.workloadTracker = workloadTracker;
        this.explanationBuilder = explanationBuilder;
    }

    @Override
    public String getStrategyName() {
        return "ACCURACY_ONLY";
    }

    @Override
    public List<RankedCandidateDto> rankCandidates(Issue issue, List<Developer> candidates, double lambda, int topK) {
        return rankCandidatesAsOf(issue, candidates, lambda, topK, null);
    }

    @Override
    public List<RankedCandidateDto> rankCandidatesAsOf(Issue issue, List<Developer> candidates, double lambda, int topK, java.time.Instant asOfDate) {
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }

        double teamAvg = asOfDate == null ? workloadTracker.getTeamAverageOpenIssues() : workloadTracker.getTeamAverageOpenIssuesAsOf(asOfDate);
        List<CandidateHolder> scored = new ArrayList<>();

        for (Developer dev : candidates) {
            double expScore = asOfDate == null ?
                    expertiseCalculator.calculateExpertiseScore(dev, issue) :
                    expertiseCalculator.calculateExpertiseScoreAsOf(dev, issue, asOfDate);

            int openCount = asOfDate == null ?
                    workloadTracker.getOpenIssueCount(dev.getId()) :
                    workloadTracker.getOpenIssueCountAsOf(dev.getId(), asOfDate);

            double normWorkload = asOfDate == null ?
                    workloadTracker.getNormalizedWorkload(dev.getId()) :
                    workloadTracker.getNormalizedWorkloadAsOf(dev.getId(), asOfDate);

            scored.add(new CandidateHolder(dev, expScore, normWorkload, openCount, expScore));
        }

        long expertCount = scored.stream().filter(c -> c.expScore() >= 0.05).count();
        boolean isPoolBroad = expertCount < topK;

        scored.sort(Comparator.comparingDouble(CandidateHolder::finalScore).reversed());

        List<RankedCandidateDto> results = new ArrayList<>();
        for (int i = 0; i < Math.min(topK, scored.size()); i++) {
            CandidateHolder holder = scored.get(i);
            boolean isBroadMatch = isPoolBroad && holder.expScore() < 0.05;

            List<String> bullets = new ArrayList<>(explanationBuilder.buildExplanationBullets(
                    holder.dev(),
                    issue,
                    holder.expScore(),
                    holder.normWorkload(),
                    holder.openCount(),
                    teamAvg,
                    holder.finalScore()
            ));

            if (isBroadMatch) {
                bullets.add("Broad Match Candidate: Selected due to sparse historical component expertise (<0.05 threshold).");
            }

            results.add(new RankedCandidateDto(
                    holder.dev().getId(),
                    holder.dev().getDisplayName(),
                    i + 1,
                    Math.round(holder.expScore() * 100.0) / 100.0,
                    holder.expScore() * 0.45,
                    holder.expScore() * 0.40,
                    holder.expScore() * 0.15,
                    Math.round(holder.normWorkload() * 100.0) / 100.0,
                    0.0,
                    Math.round(holder.finalScore() * 100.0) / 100.0,
                    bullets,
                    List.of(),
                    isBroadMatch
            ));
        }

        return results;
    }

    private record CandidateHolder(Developer dev, double expScore, double normWorkload, int openCount, double finalScore) {}
}
