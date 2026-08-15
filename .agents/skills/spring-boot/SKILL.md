---
name: spring-boot
description: Guidance for building, configuring, and testing Spring Boot 3 backend components in BugBalance.
---

# Spring Boot Development Skill

## Purpose
Provides instructions for implementing Spring Boot REST endpoints, JPA entities, security filters, DTO mappings, and unit/integration tests following BugBalance architecture.

## Instructions
1. **Module Structure**: Keep package feature isolation (`com.triage.auth`, `com.triage.developer`, `com.triage.issue`, `com.triage.triage`, `com.triage.evaluation`).
2. **REST Endpoints**: Return `ResponseEntity<ApiResponse<T>>`. Annotate with OpenAPI `@Operation` and `@Tag` for Swagger documentation.
3. **Security**: Validate JWT tokens in `JwtAuthFilter` and inject `Authentication` into `SecurityContextHolder`. Use `@PreAuthorize` for role checks.
4. **Data Access**: Derive Spring Data JPA queries (`findByEmail`, `findByUserId`) and use JPA `@Specification` for complex filterable issue queue queries.
5. **Testing**: Write unit tests using JUnit 5 + Mockito, and web layer tests using `@SpringBootTest` + `@AutoConfigureMockMvc`.
