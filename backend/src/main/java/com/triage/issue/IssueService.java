package com.triage.issue;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class IssueService {

    private final IssueRepository issueRepository;
    private final ComponentRepository componentRepository;

    public IssueService(IssueRepository issueRepository, ComponentRepository componentRepository) {
        this.issueRepository = issueRepository;
        this.componentRepository = componentRepository;
    }

    @Transactional(readOnly = true)
    public Page<IssueSummaryDto> getFilteredIssues(String status, Long componentId, String priority, String query, Pageable pageable) {
        return getFilteredIssues(status, componentId, priority, query, null, pageable);
    }

    @Transactional(readOnly = true)
    public Page<IssueSummaryDto> getFilteredIssues(String status, Long componentId, String priority, String query, Long assignedDeveloperId, Pageable pageable) {
        Specification<Issue> spec = IssueSpecification.withFiltersAndRole(status, componentId, priority, query, assignedDeveloperId);
        Page<Issue> issues = issueRepository.findAll(spec, pageable);
        return issues.map(IssueSummaryDto::fromEntity);
    }

    @Transactional(readOnly = true)
    public IssueDetailDto getIssueById(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Issue not found with ID: " + id));
        return IssueDetailDto.fromEntity(issue);
    }

    @Transactional
    public IssueDetailDto createIssue(IssueCreateRequest request) {
        Component component = componentRepository.findById(request.getComponentId())
                .orElseThrow(() -> new IllegalArgumentException("Component not found with ID: " + request.getComponentId()));

        String extId = "MAN-" + System.currentTimeMillis();

        Issue issue = Issue.builder()
                .externalId(extId)
                .source("MANUAL")
                .title(request.getTitle())
                .description(request.getDescription())
                .component(component)
                .status("OPEN")
                .priority(request.getPriority())
                .createdAt(Instant.now())
                .build();

        Issue saved = issueRepository.save(issue);
        return IssueDetailDto.fromEntity(saved);
    }
}
