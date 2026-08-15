package com.triage.issue;

import com.triage.common.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/components")
@Tag(name = "Taxonomy Components", description = "Component Category Taxonomy Management")
public class ComponentController {

    private final ComponentRepository componentRepository;

    public ComponentController(ComponentRepository componentRepository) {
        this.componentRepository = componentRepository;
    }

    @GetMapping
    @Operation(summary = "Get list of all taxonomy components")
    public ResponseEntity<ApiResponse<List<Component>>> getAllComponents() {
        List<Component> components = componentRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(components));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add new taxonomy component (Admin only)")
    public ResponseEntity<ApiResponse<Component>> createComponent(@Valid @RequestBody Component component) {
        if (componentRepository.findByName(component.getName()).isPresent()) {
            throw new IllegalArgumentException("Component already exists with name: " + component.getName());
        }
        Component saved = componentRepository.save(component);
        return ResponseEntity.ok(ApiResponse.success(saved, "Component created successfully"));
    }
}
