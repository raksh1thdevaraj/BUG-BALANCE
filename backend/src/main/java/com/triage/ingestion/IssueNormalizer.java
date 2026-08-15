package com.triage.ingestion;

import com.triage.common.Role;
import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.Component;
import com.triage.issue.ComponentRepository;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.user.User;
import com.triage.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class IssueNormalizer {

    private final IssueRepository issueRepository;
    private final ComponentRepository componentRepository;
    private final DeveloperRepository developerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public IssueNormalizer(IssueRepository issueRepository,
                           ComponentRepository componentRepository,
                           DeveloperRepository developerRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.issueRepository = issueRepository;
        this.componentRepository = componentRepository;
        this.developerRepository = developerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public boolean normalizeAndSave(String externalId,
                                    String source,
                                    String title,
                                    String description,
                                    String componentName,
                                    String status,
                                    String priority,
                                    Instant createdAt,
                                    Instant closedAt,
                                    String assigneeName) {
        if (title == null || title.isBlank()) {
            return false;
        }

        // 1. Resolve or Create Component
        Component component = null;
        if (componentName != null && !componentName.isBlank()) {
            String cleanCompName = componentName.trim();
            component = componentRepository.findByName(cleanCompName)
                    .orElseGet(() -> componentRepository.save(new Component(null, cleanCompName, "Auto-created from import")));
        } else {
            component = componentRepository.findByName("General")
                    .orElseGet(() -> componentRepository.save(new Component(null, "General", "General unclassified issues")));
        }

        // 2. Resolve or Create Developer (Assignee/Fixer)
        Developer actualFixer = null;
        if (assigneeName != null && !assigneeName.isBlank()) {
            String cleanDevName = assigneeName.trim();
            Optional<Developer> devOpt = developerRepository.findAll().stream()
                    .filter(d -> cleanDevName.equalsIgnoreCase(d.getDisplayName()) ||
                                 (d.getUser() != null && cleanDevName.equalsIgnoreCase(d.getUser().getEmail())))
                    .findFirst();

            if (devOpt.isPresent()) {
                actualFixer = devOpt.get();
            } else {
                // Auto-create User + Developer profile for historical fixer
                String email = cleanDevName.replaceAll("[^a-zA-Z0-9]", ".").toLowerCase() + "@bugbalance.org";
                if (!userRepository.existsByEmail(email)) {
                    User newUser = userRepository.save(new User(null, email, passwordEncoder.encode("dev123"), Role.DEVELOPER, true, Instant.now()));
                    actualFixer = developerRepository.save(new Developer(null, newUser, cleanDevName, true, Instant.now(), "Imported Developer"));
                } else {
                    User existingUser = userRepository.findByEmail(email).orElse(null);
                    if (existingUser != null) {
                        actualFixer = developerRepository.findByUserId(existingUser.getId()).orElse(null);
                    }
                }
            }
        }

        // 3. Save or Update Issue Idempotently
        String cleanExtId = (externalId != null && !externalId.isBlank()) ? externalId.trim() : "IMP-" + System.currentTimeMillis();
        Optional<Issue> existingIssueOpt = issueRepository.findAll().stream()
                .filter(i -> cleanExtId.equalsIgnoreCase(i.getExternalId()))
                .findFirst();

        boolean isNew = false;
        Issue issue;
        if (existingIssueOpt.isPresent()) {
            issue = existingIssueOpt.get();
            issue.setTitle(title);
            issue.setDescription(description);
            issue.setComponent(component);
            issue.setStatus(status != null ? status : issue.getStatus());
            issue.setPriority(priority != null ? priority : issue.getPriority());
            if (closedAt != null) issue.setClosedAt(closedAt);
            if (actualFixer != null) issue.setActualFixer(actualFixer);
        } else {
            isNew = true;
            issue = Issue.builder()
                    .externalId(cleanExtId)
                    .source(source != null ? source : "IMPORT")
                    .title(title)
                    .description(description)
                    .component(component)
                    .status(status != null ? status : "OPEN")
                    .priority(priority != null ? priority : "MEDIUM")
                    .createdAt(createdAt != null ? createdAt : Instant.now())
                    .closedAt(closedAt)
                    .actualFixer(actualFixer)
                    .build();
        }

        issueRepository.save(issue);
        return isNew;
    }
}
