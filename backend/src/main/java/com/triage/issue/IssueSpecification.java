package com.triage.issue;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public class IssueSpecification {

    public static Specification<Issue> withFilters(String status, Long componentId, String priority, String query) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.upper(root.get("status")), status.toUpperCase()));
            }

            if (componentId != null && componentId > 0) {
                predicates.add(criteriaBuilder.equal(root.get("component").get("id"), componentId));
            }

            if (priority != null && !priority.isBlank() && !"ALL".equalsIgnoreCase(priority)) {
                predicates.add(criteriaBuilder.equal(criteriaBuilder.upper(root.get("priority")), priority.toUpperCase()));
            }

            if (query != null && !query.isBlank()) {
                String searchPattern = "%" + query.trim().toLowerCase() + "%";
                Predicate titleMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), searchPattern);
                Predicate descMatch = criteriaBuilder.like(criteriaBuilder.lower(root.get("description")), searchPattern);
                predicates.add(criteriaBuilder.or(titleMatch, descMatch));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Issue> withFiltersAndRole(String status, Long componentId, String priority, String query, Long assignedDeveloperId) {
        return (root, criteriaQuery, criteriaBuilder) -> {
            Predicate basePredicate = withFilters(status, componentId, priority, query).toPredicate(root, criteriaQuery, criteriaBuilder);

            if (assignedDeveloperId == null) {
                return basePredicate;
            }

            // DEVELOPER role row-level access: assigned to developer OR unassigned/OPEN
            Predicate assignedToDev = criteriaBuilder.equal(root.get("actualFixer").get("id"), assignedDeveloperId);
            Predicate unassigned = criteriaBuilder.or(
                    criteriaBuilder.isNull(root.get("actualFixer")),
                    criteriaBuilder.equal(criteriaBuilder.upper(root.get("status")), "OPEN")
            );
            Predicate devAccess = criteriaBuilder.or(assignedToDev, unassigned);

            return criteriaBuilder.and(basePredicate, devAccess);
        };
    }
}
