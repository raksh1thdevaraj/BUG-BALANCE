package com.triage.issue;

import com.triage.common.ApiResponse;
import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.user.User;
import com.triage.user.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/issues")
@Tag(name = "Issue Management", description = "Issue Queue, Search, Filtering, and Creation")
public class IssueController {

    private final IssueService issueService;
    private final UserRepository userRepository;
    private final DeveloperRepository developerRepository;

    public IssueController(IssueService issueService, UserRepository userRepository, DeveloperRepository developerRepository) {
        this.issueService = issueService;
        this.userRepository = userRepository;
        this.developerRepository = developerRepository;
    }

    @GetMapping
    @Operation(summary = "Browse filterable and paginated issue queue")
    public ResponseEntity<ApiResponse<Page<IssueSummaryDto>>> getIssues(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long componentId,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir
    ) {
        Sort sort = "ASC".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Long developerIdFilter = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getAuthorities().stream().anyMatch(a -> "ROLE_DEVELOPER".equals(a.getAuthority()))) {
            Optional<User> userOpt = userRepository.findByEmail(auth.getName());
            if (userOpt.isPresent()) {
                Optional<Developer> devOpt = developerRepository.findByUserId(userOpt.get().getId());
                if (devOpt.isPresent()) {
                    developerIdFilter = devOpt.get().getId();
                }
            }
        }

        Page<IssueSummaryDto> result = issueService.getFilteredIssues(status, componentId, priority, query, developerIdFilter, pageable);
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed issue details by ID")
    public ResponseEntity<ApiResponse<IssueDetailDto>> getIssueById(@PathVariable Long id) {
        IssueDetailDto dto = issueService.getIssueById(id);
        return ResponseEntity.ok(ApiResponse.success(dto));
    }

    @PostMapping
    @Operation(summary = "Create a new issue manually")
    public ResponseEntity<ApiResponse<IssueDetailDto>> createIssue(@Valid @RequestBody IssueCreateRequest request) {
        IssueDetailDto dto = issueService.createIssue(request);
        return ResponseEntity.ok(ApiResponse.success(dto, "Issue created successfully"));
    }
}
