package com.triage.workload;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.IssueRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class WorkloadTracker {

    private static final Logger log = LoggerFactory.getLogger(WorkloadTracker.class);

    private final DeveloperRepository developerRepository;
    private final IssueRepository issueRepository;
    private final WorkloadSnapshotRepository snapshotRepository;

    public WorkloadTracker(DeveloperRepository developerRepository,
                           IssueRepository issueRepository,
                           WorkloadSnapshotRepository snapshotRepository) {
        this.developerRepository = developerRepository;
        this.issueRepository = issueRepository;
        this.snapshotRepository = snapshotRepository;
    }

    @Transactional(readOnly = true)
    public int getOpenIssueCount(Long developerId) {
        return getOpenIssueCountAsOf(developerId, null);
    }

    @Transactional(readOnly = true)
    public int getOpenIssueCountAsOf(Long developerId, Instant asOfDate) {
        if (asOfDate == null) {
            return (int) issueRepository.findAll().stream()
                    .filter(i -> "ASSIGNED".equalsIgnoreCase(i.getStatus()) &&
                                 i.getActualFixer() != null &&
                                 i.getActualFixer().getId().equals(developerId))
                    .count();
        }
        return (int) issueRepository.findAll().stream()
                .filter(i -> i.getActualFixer() != null && i.getActualFixer().getId().equals(developerId))
                .filter(i -> i.getCreatedAt() != null && !i.getCreatedAt().isAfter(asOfDate))
                .filter(i -> i.getClosedAt() == null || i.getClosedAt().isAfter(asOfDate))
                .count();
    }

    @Transactional(readOnly = true)
    public double getTeamAverageOpenIssues() {
        return getTeamAverageOpenIssuesAsOf(null);
    }

    @Transactional(readOnly = true)
    public double getTeamAverageOpenIssuesAsOf(Instant asOfDate) {
        List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
        if (activeDevs.isEmpty()) {
            return 1.0;
        }

        long totalOpen = activeDevs.stream().mapToLong(d -> getOpenIssueCountAsOf(d.getId(), asOfDate)).sum();
        return Math.max(1.0, (double) totalOpen / activeDevs.size());
    }

    @Transactional(readOnly = true)
    public double getNormalizedWorkload(Long developerId) {
        return getNormalizedWorkloadAsOf(developerId, null);
    }

    @Transactional(readOnly = true)
    public double getNormalizedWorkloadAsOf(Long developerId, Instant asOfDate) {
        int devLoad = getOpenIssueCountAsOf(developerId, asOfDate);
        double teamAvg = getTeamAverageOpenIssuesAsOf(asOfDate);

        double rawNormalized = (devLoad - teamAvg) / teamAvg;
        // Clip to [-1.0, 2.0]
        return Math.min(2.0, Math.max(-1.0, rawNormalized));
    }

    @Scheduled(cron = "0 0 * * * *") // Hourly snapshot
    @Transactional
    public void captureWorkloadSnapshots() {
        log.info("Capturing scheduled workload snapshots for all active developers...");
        List<Developer> activeDevs = developerRepository.findByIsActiveTrue();
        Instant now = Instant.now();

        for (Developer dev : activeDevs) {
            int count = getOpenIssueCount(dev.getId());
            WorkloadSnapshot snapshot = new WorkloadSnapshot(null, dev, count, now);
            snapshotRepository.save(snapshot);
        }
    }
}
