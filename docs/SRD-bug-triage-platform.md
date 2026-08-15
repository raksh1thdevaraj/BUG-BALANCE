# Software Requirements Document (SRD)
## Intelligent Bug Triage & Developer Workload Balancing Platform

| | |
|---|---|
| **Version** | 1.0 |
| **Status** | Draft |
| **Conforms to** | IEEE 830-style SRS structure |

---

## 1. Introduction

### 1.1 Purpose
This document specifies the functional and non-functional requirements for the Intelligent Bug Triage & Developer Workload Balancing Platform, a Java/Spring Boot + React web application that recommends developer assignments for incoming software issues based on expertise and current workload, and provides an evaluation harness to measure the effect of workload-aware ranking against baseline strategies.

### 1.2 Scope
The system ingests historical issue-tracker data, builds developer expertise profiles, tracks live workload, ranks candidate developers for unassigned issues using a configurable expertise/workload formula, explains each recommendation, records human assignment decisions, and runs offline evaluation experiments comparing ranking strategies. It is a single-team, single-organization tool — not a multi-tenant SaaS product.

### 1.3 Definitions, acronyms, abbreviations
- **Issue** — a bug/ticket record imported from a source tracker.
- **Expertise score** — a computed measure of a developer's historical fit for an issue's component/content.
- **Workload score** — a computed, team-normalized measure of a developer's current open-issue load.
- **λ (lambda)** — the tunable weight controlling how strongly workload penalizes the final ranking score.
- **Strategy** — one of: Random, Accuracy-only (expertise-only), Workload-aware.
- **Ground truth** — the actual historical assignee who closed/fixed an issue, used to evaluate suggestion accuracy.
- **RBAC** — role-based access control.
- **JWT** — JSON Web Token.

### 1.4 References
Product Requirements Document (PRD) v1.0, project design document ("bug-triage-platform-design.md") for full architecture, database schema, and API listing.

### 1.5 Overview
Section 2 describes the system at a high level; Section 3 lists detailed functional, interface, non-functional, and data requirements; Section 4 lists use cases; Section 5 contains the traceability matrix and glossary.

---

## 2. Overall description

### 2.1 Product perspective
A standalone, self-contained modular monolith: a Spring Boot REST API backend, a React single-page frontend, and a PostgreSQL database, deployed via Docker Compose. It is not integrated into any existing production issue tracker at runtime — data enters via a one-time/periodic import (GitHub API pull or CSV), not a live sync.

### 2.2 Product functions (summary)
Authentication & RBAC; issue import; feature extraction; developer expertise modeling; workload tracking; candidate ranking (three interchangeable strategies); recommendation explanation; assignment/override capture; issue queue browsing/search; team and individual dashboards; offline evaluation and λ-sweep experimentation.

### 2.3 User classes and characteristics
| Class | Technical proficiency | Frequency of use | Primary functions used |
|---|---|---|---|
| Administrator | High (the researcher/developer) | Occasional, batch-oriented | Import, user management, evaluation runs, λ configuration |
| Team Lead | Medium | Frequent, daily-style workflow | Issue queue, recommendations, assign/override, team dashboard |
| Developer | Medium | Occasional | Own dashboard, own workload/expertise, skill declaration |

### 2.4 Operating environment
Server: any environment capable of running Docker Compose (developer laptop, a free-tier VM, or a CI/demo machine) with Java 17+ and PostgreSQL 14+ available via containers. Client: any evergreen desktop browser (Chrome, Firefox, Edge, Safari); no mobile-native requirement.

### 2.5 Design and implementation constraints
Java 17+/Spring Boot backend (no Python as primary backend); React frontend; PostgreSQL; free/open-source libraries only; no paid third-party APIs or cloud services; must be independently reproducible via `docker-compose up`; single solo developer, ~8-week delivery window.

### 2.6 Assumptions and dependencies
Assumes availability of a public GitHub repository (or Bugzilla-style export) with sufficiently dense historical issue/assignee data; assumes a GitHub personal access token can be obtained for free, read-only API access; assumes no production-scale concurrent user load (this is a demo/research system, not built for high concurrency).

---

## 3. Specific requirements

### 3.1 Functional requirements

Each requirement is numbered `FR-<module>-<n>` and carries a priority: **M** (must), **S** (should), **C** (could), matching the PRD's MoSCoW scope.

**Auth & RBAC**
- FR-AUTH-1 (M): The system shall authenticate users via email/password and issue a signed JWT on success.
- FR-AUTH-2 (M): The system shall reject any request to a protected endpoint lacking a valid, unexpired JWT.
- FR-AUTH-3 (M): The system shall enforce role-based access (Administrator, Team Lead, Developer) on every endpoint per the access matrix in the PRD/design doc.
- FR-AUTH-4 (M): Only Administrators shall be able to create new user accounts (no public self-registration).
- FR-AUTH-5 (M): Passwords shall be stored only as salted BCrypt hashes, never in plaintext or reversible form.

**Issue ingestion**
- FR-ING-1 (M): The system shall import closed issues from a specified public GitHub repository via the GitHub REST API, capturing title, description, labels/component, assignee, created/closed timestamps.
- FR-ING-2 (M): The system shall support importing issues from an uploaded CSV file in an equivalent schema (for Bugzilla-style exports).
- FR-ING-3 (M): Re-importing an already-imported issue (matched by external ID) shall update the existing record rather than create a duplicate.
- FR-ING-4 (S): The system shall report the count of newly imported vs. updated records after each import.

**Feature extraction**
- FR-FEAT-1 (M): The system shall compute a TF-IDF vector for each issue's combined title and description text.
- FR-FEAT-2 (M): The system shall cache each issue's computed feature vector to avoid recomputation on every ranking request.
- FR-FEAT-3 (M): The system shall compute cosine similarity between any two feature vectors.

**Developer expertise**
- FR-EXP-1 (M): The system shall compute, per developer per component, a fix count and a recency-weighted expertise score from historical closed issues.
- FR-EXP-2 (M): The system shall recompute expertise scores on a scheduled batch job (not per-request) for performance and reproducibility.
- FR-EXP-3 (S): Developers shall be able to declare self-reported skills, used as a fallback signal when historical fix count is below a configured minimum threshold (cold start).

**Workload tracking**
- FR-WL-1 (M): The system shall maintain each active developer's current open-issue count, incremented on assignment and decremented on issue closure.
- FR-WL-2 (M): The system shall compute a team-normalized workload score: `(devLoad − teamAverageLoad) / teamAverageLoad`, clipped to a defined range.
- FR-WL-3 (M): The system shall persist periodic workload snapshots to support historical trend display and time-accurate offline evaluation replay.

**Ranking / triage engine**
- FR-RANK-1 (M): The system shall support at least three interchangeable ranking strategies behind a common interface: Random, Accuracy-only (expertise only), Workload-aware.
- FR-RANK-2 (M): The Workload-aware strategy shall compute `finalScore = expertiseScore − λ × max(0, normalizedWorkload)`.
- FR-RANK-3 (M): λ shall be a configurable system parameter, adjustable by an Administrator.
- FR-RANK-4 (M): The system shall exclude inactive developers from the candidate pool entirely.
- FR-RANK-5 (M): The system shall exclude developers below a minimum expertise threshold unless doing so would leave fewer than the requested top-k candidates, in which case it shall widen the pool and flag the result as a "broad match" in the response.
- FR-RANK-6 (M): The system shall return the top-k (configurable, default 5) ranked candidates for a given issue and strategy.

**Explanation**
- FR-EXPL-1 (M): For every returned candidate, the system shall provide a decomposition of the final score into its named contributing components (expertise sub-scores, workload penalty).
- FR-EXPL-2 (M): The explanation shall be generated deterministically from the same numeric values used in ranking — no separate or inferred text generation.
- FR-EXPL-3 (S): The explanation shall render as plain-language sentences referencing concrete quantities (fix counts, recency, workload percentage), not unlabeled raw scores.

**Assignment**
- FR-ASN-1 (M): A Team Lead shall be able to accept the top-ranked suggestion for an issue, creating an Assignment record.
- FR-ASN-2 (M): A Team Lead shall be able to override the suggestion and manually select any active developer, creating an Assignment record flagged as an override.
- FR-ASN-3 (M): Each Assignment record shall capture whether the assignment matched the top suggestion, who decided it, and when.
- FR-ASN-4 (M): Accepting or overriding an assignment shall immediately update the assigned developer's workload count (FR-WL-1).

**Issue queue**
- FR-QUE-1 (M): The system shall provide a filterable (status, component, assignment status, priority) and sortable (age, priority, last updated) list of issues.
- FR-QUE-2 (S): The system shall support full-text search over issue title/description.
- FR-QUE-3 (M): A Developer role shall be restricted to viewing only their own assigned issues plus general unassigned-issue visibility as configured for their team.

**Evaluation harness**
- FR-EVAL-1 (M): The system shall support a strict time-based train/test split of historical issues (train on issues closed before a configurable cutoff date, test on issues closed after).
- FR-EVAL-2 (M): For each held-out test issue, the evaluation harness shall reconstruct the workload state as of that issue's creation time (not present-day workload) before invoking the Workload-aware strategy.
- FR-EVAL-3 (M): The evaluation harness shall use the final (post-reassignment) historical assignee as ground truth.
- FR-EVAL-4 (M): The evaluation harness shall compute Top-1, Top-3, and Top-5 accuracy per strategy against ground truth.
- FR-EVAL-5 (M): The evaluation harness shall compute workload standard deviation and Gini coefficient across developers, per strategy, over the test period.
- FR-EVAL-6 (M): The system shall support running the Workload-aware strategy across a configurable sweep of λ values in a single batch operation and persist all resulting metrics.
- FR-EVAL-7 (S): The system shall compute bootstrap confidence intervals for accuracy@k metrics.
- FR-EVAL-8 (M): All evaluation results shall be persisted and retrievable via API for dashboard display.

**Dashboards / analytics**
- FR-DASH-1 (M): The system shall provide a Team Lead dashboard showing team-wide workload distribution and flagged overloaded/underutilized developers.
- FR-DASH-2 (M): The system shall provide a Developer dashboard showing the logged-in developer's own workload, expertise breakdown, and assignment history.
- FR-DASH-3 (M): The system shall provide a Research/Evaluation dashboard displaying accuracy@k comparisons, workload-variance/Gini comparisons, and the λ-sweep accuracy-vs-variance curve.

### 3.2 External interface requirements

**User interfaces:** a responsive (desktop-first, minimum 1280px design target) React single-page application; screens per the design doc (Login, Dashboard, Issue Queue, Issue Detail, Developer Dashboard, Team Lead Dashboard, Evaluation Dashboard, Admin Import).

**API interfaces:** a versionless REST API under `/api/**`, JSON request/response bodies, JWT bearer-token authentication on all endpoints except `/api/auth/login`. Full endpoint list is maintained in the project design document (Part 11).

**Software interfaces:** GitHub REST API v3 (read-only, public repositories, personal-access-token authenticated) for issue ingestion; no other external service dependency.

**Hardware interfaces:** none — standard commodity hardware sufficient to run Docker containers.

### 3.3 Non-functional requirements

| ID | Category | Requirement |
|---|---|---|
| NFR-1 | Performance | Ranking suggestions for a single issue shall return within 2 seconds under demo-scale data volumes (tens of thousands of issues). |
| NFR-2 | Performance | The evaluation harness's full λ-sweep (11 runs) over the held-out test set shall complete within a few minutes on a standard developer laptop — no distributed compute required. |
| NFR-3 | Security | All passwords shall be hashed (BCrypt); JWTs shall be short-lived (≈2 hours) with no plaintext credential ever logged. |
| NFR-4 | Security | Role-based authorization shall be enforced server-side on every endpoint; the frontend's route gating is a UX convenience, not a security boundary. |
| NFR-5 | Reliability | Re-running an import or an evaluation batch shall be idempotent — it shall not corrupt or duplicate existing data. |
| NFR-6 | Usability | Every list/table screen shall present an explicit empty state and a visible loading state; no screen shall present a blank/unexplained page. |
| NFR-7 | Maintainability | The backend shall be structured as a modular monolith with one Java package per functional module (auth, issue, developer, ingestion, feature, workload, triage, assignment, evaluation, analytics), each independently testable. |
| NFR-8 | Portability | The entire system (backend, frontend, database) shall be runnable via a single `docker-compose up` command with no manual environment-specific configuration beyond a `.env` file. |
| NFR-9 | Testability | Core algorithmic components (feature extraction, expertise calculation, ranking strategies, evaluation metrics) shall have automated unit test coverage; the evaluation pipeline shall have at least one automated integration test. |
| NFR-10 | Reproducibility | An evaluation run's inputs (strategy, λ value, dataset split date) and outputs (all computed metrics) shall be persisted together, so any reported result can be traced back to its exact configuration. |

### 3.4 Data requirements

The system persists 11 core entities: `app_user`, `developer`, `component`, `issue`, `issue_feature_vector`, `developer_expertise`, `workload_snapshot`, `assignment_recommendation`, `assignment`, `evaluation_run`, `evaluation_result`. Full field-level schema, keys, and indexes are specified in the project design document (Part 9) and are incorporated here by reference rather than duplicated. Data retention: all imported historical data and all evaluation run outputs are retained indefinitely for the life of the project (no purge/archival requirement at this scale).

---

## 4. Use cases (primary flows)

| Use case | Actor | Preconditions | Main flow | Postcondition |
|---|---|---|---|---|
| UC-1: Import historical issues | Administrator | Valid GitHub token or CSV file available | Admin submits import request → system fetches/parses → normalizes and persists issues and derived developer records | Issues available for browsing and ranking |
| UC-2: Get ranked recommendations | Team Lead | Issue exists and is unassigned; expertise/workload data exists | Lead opens issue detail → system computes candidate pool → scores and ranks → returns top-k with explanations | Ranked list with explanations displayed |
| UC-3: Assign an issue | Team Lead | Recommendations displayed | Lead accepts top suggestion or selects an override → system records Assignment → workload updated | Issue status becomes Assigned; workload snapshot reflects change |
| UC-4: Run an evaluation | Administrator | Sufficient historical data imported and time-split cutoff configured | Admin triggers evaluation (optionally with λ sweep) → system replays held-out issues through each strategy → computes and persists metrics | Evaluation results available on Research Dashboard |
| UC-5: View team workload | Team Lead | Team has active developers with workload snapshots | Lead opens Team Lead Dashboard → system aggregates current workload per developer | Dashboard shows distribution and flags outliers |
| UC-6: Declare skills (cold start) | Developer | Developer has a valid account | Developer opens own profile → adds/edits self-declared skills → system persists | Developer becomes eligible for component-matched recommendations via fallback signal |

---

## 5. Appendices

### 5.1 Traceability (PRD goal → SRD requirements)
- "Recommend the right developer" → FR-RANK-1..6, FR-EXP-1..3
- "Prevent overloading developers" → FR-WL-1..3, FR-RANK-2
- "Every recommendation explainable" → FR-EXPL-1..3
- "Quantify accuracy/fairness trade-off" → FR-EVAL-1..8
- "Ship a working system in 8 weeks solo" → NFR-8, NFR-9, and the Must-priority tagging applied throughout §3.1

### 5.2 Glossary
See §1.3. Additional module-level detail (package structure, algorithm derivation, database ER relationships, full REST endpoint catalogue) lives in the project design document and is not duplicated here to keep this SRD focused on *what* the system must do rather than *how* it is internally organized.
