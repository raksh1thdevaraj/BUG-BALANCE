package com.triage.triage;

import com.triage.common.ApiResponse;
import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Triage Engine", description = "Workload-Aware Developer Recommendation Engine")
public class TriageController {

    private final IssueRepository issueRepository;
    private final DeveloperRepository developerRepository;
    private final Map<String, RankingStrategy> strategyMap;

    public TriageController(IssueRepository issueRepository,
                            DeveloperRepository developerRepository,
                            List<RankingStrategy> strategies) {
        this.issueRepository = issueRepository;
        this.developerRepository = developerRepository;

        Map<String, RankingStrategy> map = new java.util.HashMap<>();
        for (RankingStrategy strat : strategies) {
            map.put(strat.getStrategyName().toUpperCase(), strat);
        }
        this.strategyMap = map;
    }

    @GetMapping("/{id}/suggestions")
    @Operation(summary = "Get ranked developer recommendations with explanations for an unassigned issue")
    public ResponseEntity<ApiResponse<List<RankedCandidateDto>>> getSuggestions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "WORKLOAD_AWARE") String strategy,
            @RequestParam(defaultValue = "0.3") double lambda,
            @RequestParam(defaultValue = "5") int topK
    ) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found with ID: " + id));

        List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
        if (activeDevs.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.success(List.of(), "No active developers available in team"));
        }

        RankingStrategy rankingStrategy = strategyMap.getOrDefault(
                strategy.toUpperCase(),
                strategyMap.get("WORKLOAD_AWARE")
        );

        List<RankedCandidateDto> recommendations = rankingStrategy.rankCandidates(issue, activeDevs, lambda, topK);

        return ResponseEntity.ok(ApiResponse.success(recommendations, "Developer candidate recommendations generated"));
    }
}
