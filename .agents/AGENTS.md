# BugBalance — AI Agent Guidelines & Project Context

## Project Overview
**BugBalance** is an intelligent bug triage and developer workload balancing platform. It is a Java full-stack research application designed to route incoming software issues based on historical expertise while dynamically penalizing assignment to overloaded developers to maintain team workload balance.

## Source of Truth
The **SRD**, **PRD**, and **UX/UI Design Document** located in `docs/` or project specifications are the absolute source of truth. All feature implementations, database schemas, REST APIs, and UI designs must strictly adhere to these documents.

---

## Core Rules for AI Agent

1. **Source of Truth Enforcement**: Never invent requirements. Follow the SRD, PRD, and Design Document explicitly.
2. **Architecture**: Use a **Modular Spring Boot Monolith** (12 feature packages) with a **React 18 Single-Page Application**. Do not introduce microservices, Kubernetes, Kafka, or unnecessary infrastructure.
3. **Language & Tech Stack**: Java 21 LTS + Spring Boot 3.2 + Maven + PostgreSQL 16 + React 18 + Vite.
4. **Algorithmic Scope**: The recommendation engine uses Apache Lucene TF-IDF text vectorization, cosine similarity, historical fix recency decay, and team-normalized workload tracking. Formula: $finalScore = expertiseScore - \lambda \times \max(0, normalizedWorkload)$. Do NOT add deep learning, neural networks, or paid AI APIs.
5. **Database Safety**: Never modify database schemas without Flyway migration scripts (`src/main/resources/db/migration/`). Never run `DROP`, `TRUNCATE`, or un-windowed `DELETE` without explicit user confirmation.
6. **Security & Secrets**: Never log or commit plain text secrets, database passwords, or JWT secrets. Use `.env.example` for environment variable keys.
7. **Testing Requirement**: Run unit tests (`mvn test`) after backend modifications and verify frontend build (`npm run build`) after UI changes.
8. **Solo Developer Pragmatism**: Maintain clean, maintainable code suitable for an 8-week solo developer capstone project.

---

## Agent Permissions

### Automatically Allowed Actions
- Read and search project files.
- Run safe compilation (`mvn test-compile`, `npm run build`).
- Execute unit tests (`mvn test`, `npm test`).
- Check Git status and view diffs (`git status`, `git diff`).
- Read database schema and run `SELECT` queries on test database.

### Confirmation Required Actions
- Executing destructive database operations (`DROP`, `TRUNCATE`, `DELETE`).
- Executing `git push`, `git reset`, or `git push --force`.
- Modifying security authentication filters or JWT key configurations.
- Modifying production environment secrets or configuration files.
- Deleting project directories or source files.

---

## Standard Command Reference

```bash
# Backend Testing & Build
cd backend
mvn clean test
mvn spring-boot:run

# Frontend Dev & Build
cd frontend
npm install
npm run dev
npm run build

# Container Stack
docker-compose up --build -d
docker-compose down
```
