package com.triage.common;

import com.triage.developer.Developer;
import com.triage.developer.DeveloperRepository;
import com.triage.issue.ComponentRepository;
import com.triage.issue.Issue;
import com.triage.issue.IssueRepository;
import com.triage.user.User;
import com.triage.user.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@org.springframework.stereotype.Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final DeveloperRepository developerRepository;
    private final ComponentRepository componentRepository;
    private final IssueRepository issueRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           DeveloperRepository developerRepository,
                           ComponentRepository componentRepository,
                           IssueRepository issueRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.developerRepository = developerRepository;
        this.componentRepository = componentRepository;
        this.issueRepository = issueRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Ensuring BugBalance demo user accounts exist with valid credentials...");

        // 1. Create or Update Admin User
        User adminUser = userRepository.findByEmail("admin@bugbalance.org").orElseGet(() -> new User());
        adminUser.setEmail("admin@bugbalance.org");
        adminUser.setPasswordHash(passwordEncoder.encode("admin123"));
        adminUser.setRole(Role.ADMIN);
        adminUser.setActive(true);
        userRepository.save(adminUser);

        // 2. Create or Update Team Lead User
        User leadUser = userRepository.findByEmail("lead@bugbalance.org").orElseGet(() -> new User());
        leadUser.setEmail("lead@bugbalance.org");
        leadUser.setPasswordHash(passwordEncoder.encode("lead123"));
        leadUser.setRole(Role.TEAM_LEAD);
        leadUser.setActive(true);
        userRepository.save(leadUser);

        // 3. Create or Update Developer Users & Profiles
        User devUser1 = userRepository.findByEmail("raj@bugbalance.org").orElseGet(() -> new User());
        devUser1.setEmail("raj@bugbalance.org");
        devUser1.setPasswordHash(passwordEncoder.encode("dev123"));
        devUser1.setRole(Role.DEVELOPER);
        devUser1.setActive(true);
        userRepository.save(devUser1);

        Developer dev1 = developerRepository.findByUserId(devUser1.getId()).orElseGet(() ->
                developerRepository.save(new Developer(null, devUser1, "Raj Patel (Senior Dev)", true, Instant.now().minus(365, ChronoUnit.DAYS), "Java, Spring Boot, SQL, PostgreSQL, Security, Redis")));

        User devUser2 = userRepository.findByEmail("alex@bugbalance.org").orElseGet(() -> new User());
        devUser2.setEmail("alex@bugbalance.org");
        devUser2.setPasswordHash(passwordEncoder.encode("dev123"));
        devUser2.setRole(Role.DEVELOPER);
        devUser2.setActive(true);
        userRepository.save(devUser2);

        Developer dev2 = developerRepository.findByUserId(devUser2.getId()).orElseGet(() ->
                developerRepository.save(new Developer(null, devUser2, "Alex Vance (Backend Dev)", true, Instant.now().minus(200, ChronoUnit.DAYS), "Java, REST APIs, Microservices, Hibernate")));

        User devUser3 = userRepository.findByEmail("sam@bugbalance.org").orElseGet(() -> new User());
        devUser3.setEmail("sam@bugbalance.org");
        devUser3.setPasswordHash(passwordEncoder.encode("dev123"));
        devUser3.setRole(Role.DEVELOPER);
        devUser3.setActive(true);
        userRepository.save(devUser3);

        Developer dev3 = developerRepository.findByUserId(devUser3.getId()).orElseGet(() ->
                developerRepository.save(new Developer(null, devUser3, "Sam Taylor (Frontend Lead)", true, Instant.now().minus(150, ChronoUnit.DAYS), "React, TypeScript, Tailwind CSS, UI/UX, Vite")));

        User devUser4 = userRepository.findByEmail("priya@bugbalance.org").orElseGet(() -> new User());
        devUser4.setEmail("priya@bugbalance.org");
        devUser4.setPasswordHash(passwordEncoder.encode("dev123"));
        devUser4.setRole(Role.DEVELOPER);
        devUser4.setActive(true);
        userRepository.save(devUser4);

        developerRepository.findByUserId(devUser4.getId()).orElseGet(() ->
                developerRepository.save(new Developer(null, devUser4, "Priya Sharma (New Hire - Cold Start)", true, Instant.now().minus(10, ChronoUnit.DAYS), "Java, Spring, React, CSS")));

        // 4. Create Components
        com.triage.issue.Component compBackend = componentRepository.save(com.triage.issue.Component.builder()
                .name("Backend Services")
                .description("Spring Boot REST controllers, services, business logic")
                .build());

        com.triage.issue.Component compFrontend = componentRepository.save(com.triage.issue.Component.builder()
                .name("Frontend UI")
                .description("React views, routing, state management, components")
                .build());

        com.triage.issue.Component compDatabase = componentRepository.save(com.triage.issue.Component.builder()
                .name("Database & Persistence")
                .description("PostgreSQL, JPA, Flyway migrations, indexing")
                .build());

        com.triage.issue.Component compSecurity = componentRepository.save(com.triage.issue.Component.builder()
                .name("Security & Auth")
                .description("JWT token validation, Spring Security filters, RBAC")
                .build());

        // 5. Seed Historical Closed & Open Issues
        List<Issue> sampleIssues = List.of(
                // Historical Closed Issues (for Expertise Learning)
                Issue.builder()
                        .externalId("GH-101")
                        .source("GITHUB")
                        .title("Fix NullPointerException in JwtAuthFilter during token parsing")
                        .description("When Bearer header is malformed, JwtAuthFilter throws an unhandled NullPointerException.")
                        .component(compSecurity)
                        .status("CLOSED")
                        .priority("HIGH")
                        .createdAt(Instant.now().minus(60, ChronoUnit.DAYS))
                        .closedAt(Instant.now().minus(55, ChronoUnit.DAYS))
                        .actualFixer(dev1)
                        .build(),
                Issue.builder()
                        .externalId("GH-102")
                        .source("GITHUB")
                        .title("Refactor BCrypt password hashing logic in AuthService")
                        .description("Password strength validation missing before hashing plaintext passwords.")
                        .component(compSecurity)
                        .status("CLOSED")
                        .priority("MEDIUM")
                        .createdAt(Instant.now().minus(45, ChronoUnit.DAYS))
                        .closedAt(Instant.now().minus(40, ChronoUnit.DAYS))
                        .actualFixer(dev1)
                        .build(),
                Issue.builder()
                        .externalId("GH-103")
                        .source("GITHUB")
                        .title("Optimize PostgreSQL foreign key indexes for developer_expertise table")
                        .description("Slow join queries on developer and component tables due to missing composite index.")
                        .component(compDatabase)
                        .status("CLOSED")
                        .priority("HIGH")
                        .createdAt(Instant.now().minus(30, ChronoUnit.DAYS))
                        .closedAt(Instant.now().minus(25, ChronoUnit.DAYS))
                        .actualFixer(dev1)
                        .build(),
                Issue.builder()
                        .externalId("GH-104")
                        .source("GITHUB")
                        .title("Implement paginated REST endpoint for Issue Queue")
                        .description("Large issue dataset causes memory pressure without Pageable specification.")
                        .component(compBackend)
                        .status("CLOSED")
                        .priority("MEDIUM")
                        .createdAt(Instant.now().minus(50, ChronoUnit.DAYS))
                        .closedAt(Instant.now().minus(42, ChronoUnit.DAYS))
                        .actualFixer(dev2)
                        .build(),
                Issue.builder()
                        .externalId("GH-105")
                        .source("GITHUB")
                        .title("Fix React Router redirect loop on expired JWT token")
                        .description("User gets stuck in endless redirect when Axios interceptor receives 401 response.")
                        .component(compFrontend)
                        .status("CLOSED")
                        .priority("HIGH")
                        .createdAt(Instant.now().minus(35, ChronoUnit.DAYS))
                        .closedAt(Instant.now().minus(32, ChronoUnit.DAYS))
                        .actualFixer(dev3)
                        .build(),

                // Live Unassigned / Assigned Issues
                Issue.builder()
                        .externalId("GH-106")
                        .source("GITHUB")
                        .title("Spring Security authority check failing on /api/issues/import endpoint")
                        .description("Admin users with ROLE_ADMIN receive 403 Forbidden when calling bulk dataset import API.")
                        .component(compSecurity)
                        .status("OPEN")
                        .priority("HIGH")
                        .createdAt(Instant.now().minus(2, ChronoUnit.DAYS))
                        .build(),
                Issue.builder()
                        .externalId("GH-107")
                        .source("GITHUB")
                        .title("Add workload balance histogram chart to Team Lead Dashboard")
                        .description("Need a visual bar chart rendering developer open issue count against team average.")
                        .component(compFrontend)
                        .status("OPEN")
                        .priority("MEDIUM")
                        .createdAt(Instant.now().minus(1, ChronoUnit.DAYS))
                        .build(),
                Issue.builder()
                        .externalId("GH-108")
                        .source("GITHUB")
                        .title("Database connection pool timeout during evaluation batch execution")
                        .description("HikariCP connection pool exhausted when replaying 1000 historical issues concurrently.")
                        .component(compDatabase)
                        .status("OPEN")
                        .priority("HIGH")
                        .createdAt(Instant.now().minus(3, ChronoUnit.HOURS))
                        .build()
        );

        issueRepository.saveAll(sampleIssues);

        log.info("Initial data seeding completed successfully!");
        log.info("Default Admin: admin@bugbalance.org / admin123");
        log.info("Default Lead: lead@bugbalance.org / lead123");
        log.info("Default Devs: raj@bugbalance.org, alex@bugbalance.org, sam@bugbalance.org, priya@bugbalance.org / dev123");
    }
}
