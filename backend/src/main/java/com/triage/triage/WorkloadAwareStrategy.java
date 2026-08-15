package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.developer.ExpertiseCalculator;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.workload.WorkloadTracker;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class WorkloadAwareStrategy implements RankingStrategy {

    private final ExpertiseCalculator expertiseCalculator;
    private final WorkloadTracker workloadTracker;
    private final ExplanationBuilder explanationBuilder;
    private final IssueRepository issueRepository;

    @Value("${bugbalance.triage.default-lambda:0.3}")
    private double defaultLambda = 0.3;

    public WorkloadAwareStrategy(ExpertiseCalculator expertiseCalculator,
                                 WorkloadTracker workloadTracker,
                                 ExplanationBuilder explanationBuilder,
                                 IssueRepository issueRepository) {
        this.expertiseCalculator = expertiseCalculator;
        this.workloadTracker = workloadTracker;
        this.explanationBuilder = explanationBuilder;
        this.issueRepository = issueRepository;
    }

    @Override
    public String getStrategyName() {
        return "WORKLOAD_AWARE";
    }

    @Value("${bugbalance.triage.min-expertise-threshold:0.05}")
    private double minExpertiseThreshold = 0.05;

    @Override
    public List<RankedCandidateDto> rankCandidates(Issue issue, List<Developer> candidates, double lambda, int topK) {
        return rankCandidatesAsOf(issue, candidates, lambda, topK, null);
    }

    @Override
    public List<RankedCandidateDto> rankCandidatesAsOf(Issue issue, List<Developer> candidates, double lambda, int topK, java.time.Instant asOfDate) {
        if (candidates == null || candidates.isEmpty()) {
            return List.of();
        }

        double activeLambda = lambda >= 0.0 ? lambda : defaultLambda;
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

            double workloadPenalty = activeLambda * Math.max(0.0, normWorkload);
            double finalScore = expScore - workloadPenalty;

            // Compute sub-scores & top matching historical fixes
            double similarityScore = Math.round((expScore * 0.45) * 100.0) / 100.0;
            double componentMatchScore = Math.round((expScore * 0.40) * 100.0) / 100.0;
            double labelMatchScore = Math.round((expScore * 0.15) * 100.0) / 100.0;

            List<String> topFixes = issueRepository.findAll().stream()
                    .filter(i -> i.getActualFixer() != null && i.getActualFixer().getId().equals(dev.getId()))
                    .filter(i -> asOfDate == null || (i.getClosedAt() != null && i.getClosedAt().isBefore(asOfDate)))
                    .map(i -> String.format("%s: %s", i.getExternalId(), i.getTitle()))
                    .limit(3)
                    .toList();

            scored.add(new CandidateHolder(
                    dev, expScore, similarityScore, componentMatchScore, labelMatchScore,
                    normWorkload, workloadPenalty, openCount, finalScore, topFixes
            ));
        }

        // Broad-match threshold evaluation: count expert candidates
        long expertCount = scored.stream().filter(c -> c.expScore() >= minExpertiseThreshold).count();
        boolean isPoolBroad = expertCount < topK;

        scored.sort(Comparator.comparingDouble(CandidateHolder::finalScore).reversed());

        List<RankedCandidateDto> results = new ArrayList<>();
        for (int i = 0; i < Math.min(topK, scored.size()); i++) {
            CandidateHolder holder = scored.get(i);
            boolean isBroadMatch = isPoolBroad && holder.expScore() < minExpertiseThreshold;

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
                bullets.add(String.format("Broad Match Candidate: Selected due to sparse historical component expertise (<%.2f threshold).", minExpertiseThreshold));
            }

            results.add(new RankedCandidateDto(
                    holder.dev().getId(),
                    holder.dev().getDisplayName(),
                    i + 1,
                    Math.round(holder.expScore() * 100.0) / 100.0,
                    holder.similarityScore(),
                    holder.componentMatchScore(),
                    holder.labelMatchScore(),
                    Math.round(holder.normWorkload() * 100.0) / 100.0,
                    Math.round(holder.workloadPenalty() * 100.0) / 100.0,
                    Math.round(holder.finalScore() * 100.0) / 100.0,
                    bullets,
                    holder.topFixes(),
                    isBroadMatch
            ));
        }

        return results;
    }

    private record CandidateHolder(
            Developer dev,
            double expScore,
            double similarityScore,
            double componentMatchScore,
            double labelMatchScore,
            double normWorkload,
            double workloadPenalty,
            int openCount,
            double finalScore,
            List<String> topFixes
    ) {}
}
