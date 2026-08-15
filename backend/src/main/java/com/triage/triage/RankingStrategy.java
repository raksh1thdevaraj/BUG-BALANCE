package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.issue.Issue;

import java.util.List;

public interface RankingStrategy {

    String getStrategyName();

    List<RankedCandidateDto> rankCandidates(Issue issue, List<Developer> candidates, double lambda, int topK);

    default List<RankedCandidateDto> rankCandidatesAsOf(Issue issue, List<Developer> candidates, double lambda, int topK, java.time.Instant asOfDate) {
        return rankCandidates(issue, candidates, lambda, topK);
    }
}
