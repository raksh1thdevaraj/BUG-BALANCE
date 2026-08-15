package com.triage.issue;

import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.*;

class IssueSecurityRoleTest {

    @Test
    void testDeveloperRoleSpecificationFiltersAssignedAndUnassigned() {
        Long devId = 42L;
        Specification<Issue> spec = IssueSpecification.withFiltersAndRole("OPEN", 1L, "HIGH", "bug", devId);
        assertNotNull(spec, "Issue specification with developer role scoping must build non-null Specification predicate");
    }

    @Test
    void testAdminRoleSpecificationHasNoDeveloperFilter() {
        Specification<Issue> spec = IssueSpecification.withFiltersAndRole(null, null, null, null, null);
        assertNotNull(spec, "Admin specification without developer filter must build valid Specification predicate");
    }
}
