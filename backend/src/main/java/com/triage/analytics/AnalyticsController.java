package com.triage.analytics;

import com.triage.common.ApiResponse;
import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.workload.WorkloadTracker;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Analytics & Workload", description = "Team Workload Metrics and Developer Profiles")
public class AnalyticsController {

    private final DeveloperRepository developerRepository;
    private final WorkloadTracker workloadTracker;

    public AnalyticsController(DeveloperRepository developerRepository, WorkloadTracker workloadTracker) {
        this.developerRepository = developerRepository;
        this.workloadTracker = workloadTracker;
    }

    @GetMapping("/team/workload")
    @Operation(summary = "Get team-wide workload distribution metrics")
    public ResponseEntity<ApiResponse<List<DeveloperWorkloadDto>>> getTeamWorkload() {
        List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
        double teamAvg = workloadTracker.getTeamAverageOpenIssues();

        List<DeveloperWorkloadDto> dtos = new ArrayList<>();
        for (Developer dev : activeDevs) {
            int openCount = workloadTracker.getOpenIssueCount(dev.getId());
            double normWorkload = workloadTracker.getNormalizedWorkload(dev.getId());
            boolean isOverloaded = normWorkload > 0.3; // 30%+ above team average

            dtos.add(new DeveloperWorkloadDto(
                    dev.getId(),
                    dev.getDisplayName(),
                    openCount,
                    Math.round(teamAvg * 10.0) / 10.0,
                    Math.round(normWorkload * 100.0) / 100.0,
                    isOverloaded
            ));
        }

        return ResponseEntity.ok(ApiResponse.success(dtos));
    }

    @GetMapping("/developers/{id}/workload")
    @Operation(summary = "Get workload metrics for a specific developer")
    public ResponseEntity<ApiResponse<DeveloperWorkloadDto>> getDeveloperWorkload(@PathVariable Long id) {
        Developer dev = developerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Developer not found with ID: " + id));

        int openCount = workloadTracker.getOpenIssueCount(dev.getId());
        double teamAvg = workloadTracker.getTeamAverageOpenIssues();
        double normWorkload = workloadTracker.getNormalizedWorkload(dev.getId());

        DeveloperWorkloadDto dto = new DeveloperWorkloadDto(
                dev.getId(),
                dev.getDisplayName(),
                openCount,
                Math.round(teamAvg * 10.0) / 10.0,
                Math.round(normWorkload * 100.0) / 100.0,
                normWorkload > 0.3
        );

        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @PutMapping("/developers/{id}/skills")
    @Operation(summary = "Update self-declared skills for cold-start candidate fallback")
    public ResponseEntity<ApiResponse<Developer>> updateDeveloperSkills(@PathVariable Long id, @RequestBody Map<String, String> body) {
        Developer dev = developerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Developer not found with ID: " + id));

        String skills = body.get("skills");
        dev.setSelfDeclaredSkills(skills);
        Developer saved = developerRepository.save(dev);

        return ResponseEntity.ok(ApiResponse.success(saved, "Self-declared skills updated successfully"));
    }
}
