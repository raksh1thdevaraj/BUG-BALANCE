package com.triage.triage;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperExpertise;
import com.triage.developer.DeveloperExpertiseRepository;
import com.triage.issue.Issue;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class ExplanationBuilder {

    private final DeveloperExpertiseRepository expertiseRepository;

    public ExplanationBuilder(DeveloperExpertiseRepository expertiseRepository) {
        this.expertiseRepository = expertiseRepository;
    }

    public List<String> buildExplanationBullets(Developer developer, Issue issue, double expertiseScore, double normalizedWorkload, int openIssueCount, double teamAvg, double finalScore) {
        List<String> bullets = new ArrayList<>();

        // 1. Expertise Bullet
        if (issue.getComponent() != null) {
            Optional<DeveloperExpertise> expOpt = expertiseRepository.findByDeveloperIdAndComponentId(developer.getId(), issue.getComponent().getId());
            if (expOpt.isPresent() && expOpt.get().getFixCount() > 0) {
                DeveloperExpertise exp = expOpt.get();
                long daysSince = exp.getLastFixAt() != null ? ChronoUnit.DAYS.between(exp.getLastFixAt(), Instant.now()) : 0;
                bullets.add(String.format("Expertise score %.2f: Fixed %d issue(s) in component '%s' (most recently %d days ago).",
                        expertiseScore, exp.getFixCount(), issue.getComponent().getName(), daysSince));
            } else if (developer.getSelfDeclaredSkills() != null && !developer.getSelfDeclaredSkills().isBlank()) {
                bullets.add(String.format("Cold-start candidate: Expertise score %.2f derived from declared skills ('%s').",
                        expertiseScore, developer.getSelfDeclaredSkills()));
            } else {
                bullets.add(String.format("Baseline expertise score %.2f based on general historical fix vector similarity.", expertiseScore));
            }
        } else {
            bullets.add(String.format("General expertise score: %.2f.", expertiseScore));
        }

        // 2. Workload Bullet
        if (normalizedWorkload > 0) {
            double percentOver = normalizedWorkload * 100.0;
            bullets.add(String.format("Workload penalty: Currently holding %d open issue(s) (%.0f%% above team average of %.1f).",
                    openIssueCount, percentOver, teamAvg));
        } else {
            double percentUnder = Math.abs(normalizedWorkload) * 100.0;
            bullets.add(String.format("Available capacity: Currently holding %d open issue(s) (%.0f%% below team average of %.1f).",
                    openIssueCount, percentUnder, teamAvg));
        }

        // 3. Final Score Summary Bullet
        bullets.add(String.format("Final recommendation score: %.2f (Expertise %.2f - Workload Penalty).", finalScore, expertiseScore));

        return bullets;
    }
}
