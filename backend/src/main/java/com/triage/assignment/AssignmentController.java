package com.triage.assignment;

import com.triage.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "Issue Assignment", description = "Human Accept and Manual Override Assignment Capture")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('TEAM_LEAD', 'ADMIN')")
    @Operation(summary = "Record human assignment decision (Accept top suggestion or Manual override)")
    public ResponseEntity<ApiResponse<AssignmentDto>> assignIssue(@Valid @RequestBody AssignmentRequest request) {
        AssignmentDto response = assignmentService.assignIssue(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Issue assigned successfully"));
    }
}
