package com.triage.assignment;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.user.User;
import com.triage.user.UserRepository;
import com.triage.workload.WorkloadTracker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final IssueRepository issueRepository;
    private final DeveloperRepository developerRepository;
    private final UserRepository userRepository;
    private final WorkloadTracker workloadTracker;

    public AssignmentService(AssignmentRepository assignmentRepository,
                             IssueRepository issueRepository,
                             DeveloperRepository developerRepository,
                             UserRepository userRepository,
                             WorkloadTracker workloadTracker) {
        this.assignmentRepository = assignmentRepository;
        this.issueRepository = issueRepository;
        this.developerRepository = developerRepository;
        this.userRepository = userRepository;
        this.workloadTracker = workloadTracker;
    }

    @Transactional
    public AssignmentDto assignIssue(AssignmentRequest request) {
        Issue issue = issueRepository.findById(request.getIssueId())
                .orElseThrow(() -> new IllegalArgumentException("Issue not found with ID: " + request.getIssueId()));

        Developer developer = developerRepository.findById(request.getDeveloperId())
                .orElseThrow(() -> new IllegalArgumentException("Developer not found with ID: " + request.getDeveloperId()));

        // Resolve current authenticated user
        User currentUser = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getPrincipal().equals("anonymousUser")) {
            currentUser = userRepository.findByEmail(auth.getName()).orElse(null);
        }

        // Update Issue State
        issue.setStatus("ASSIGNED");
        issue.setActualFixer(developer);
        issueRepository.save(issue);

        // Save Assignment Record
        Optional<Assignment> existingOpt = assignmentRepository.findByIssueId(issue.getId());
        Assignment assignment;
        if (existingOpt.isPresent()) {
            assignment = existingOpt.get();
            assignment.setDeveloper(developer);
            assignment.setMatchedTopSuggestion(request.getMatchedTopSuggestion());
            assignment.setDecidedBy(currentUser);
            assignment.setDecidedAt(Instant.now());
        } else {
            assignment = Assignment.builder()
                    .issue(issue)
                    .developer(developer)
                    .matchedTopSuggestion(request.getMatchedTopSuggestion())
                    .decidedBy(currentUser)
                    .decidedAt(Instant.now())
                    .build();
        }

        Assignment saved = assignmentRepository.save(assignment);
        log.info("Issue #{} assigned to developer {} by user {}", issue.getId(), developer.getDisplayName(), currentUser != null ? currentUser.getEmail() : "System");

        // Immediately update workload snapshots
        workloadTracker.captureWorkloadSnapshots();

        return AssignmentDto.fromEntity(saved);
    }
}
