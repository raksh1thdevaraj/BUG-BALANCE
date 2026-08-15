---
name: postgresql-database
description: Database schema management, Flyway migrations, JPA mappings, and query optimization for PostgreSQL 16.
---

# PostgreSQL Database Skill

## Purpose
Establishes database guidelines, Flyway versioned migrations, relational entity mappings, and query optimization for the BugBalance database.

## Instructions
1. **Schema Migrations**: Write idempotent Flyway scripts in `backend/src/main/resources/db/migration/` (`V1__init_schema.sql`, `V2__add_indexes.sql`).
2. **Schema Tables**:
   - `app_user`: System authentication accounts and roles.
   - `developer`: Developer profile, activity state, self-declared skills.
   - `component`: Subsystem taxonomy.
   - `issue`: Historical and active bug reports.
   - `issue_feature_vector`: Cached TF-IDF vector representations.
   - `developer_expertise`: Per-developer, per-component fix count and recency score.
   - `workload_snapshot`: Point-in-time developer open issue counts.
   - `assignment_recommendation`: Generated ranked developer suggestions.
   - `assignment`: Human assignment decisions and ground-truth overrides.
   - `evaluation_run` & `evaluation_result`: Offline research experiment metrics.
3. **Indexing Strategy**: Create indexes on `issue.status`, `issue.component_id`, `developer.is_active`, and composite unique index on `(developer_id, component_id)`.
4. **Safety Constraint**: Never modify existing production schema columns without a new migration script.
