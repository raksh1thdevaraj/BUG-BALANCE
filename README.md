# BugBalance: Intelligent Bug Triage & Developer Workload Balancing Platform

**BugBalance** is a research-oriented Java full-stack application designed to solve software issue assignment imbalance by automatically recommending suitable developers based on both historical expertise and current workload.

---

## Key Features

- **JWT Authentication & Role-Based Access Control**: Standardized Spring Security filter chain supporting `ADMIN`, `TEAM_LEAD`, and `DEVELOPER` roles.
- **Historical Issue Ingestion**: Importers for GitHub public repositories (via REST API v3) and CSV exports (Bugzilla format).
- **TF-IDF & Vector Similarity Engine**: Extract textual features from issue titles and descriptions using Lucene StandardAnalyzer and compute cosine similarity over developer centroid vectors.
- **Workload Tracker & Normalization**: Real-time open-issue tracking per developer with team-average workload normalization: $\text{clip}\left(\frac{devLoad - teamAvg}{teamAvg}, -1.0, 2.0\right)$.
- **Workload-Aware Ranking Algorithm**: Pluggable strategies (`RandomStrategy`, `AccuracyOnlyStrategy`, `WorkloadAwareStrategy`). Formula: $finalScore = expertiseScore - \lambda \times \max(0, normalizedWorkload)$.
- **Deterministic Explanations**: Score decomposition into plain-language sentences referencing concrete numbers.
- **Offline Evaluation Harness & $\lambda$-Sweep**: Time-split replay engine measuring Top-1/3/5 assignment accuracy, workload standard deviation, Gini coefficient, and plotting the **Accuracy vs. Fairness Trade-Off Curve**.

---

## Tech Stack

- **Backend**: Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA, Hibernate, PostgreSQL, Flyway, JJWT, Apache Lucene, Apache Commons Math3, OpenAPI 3.0 / Swagger UI.
- **Frontend**: React 18, Vite, TypeScript, React Router v6, TanStack React Query v5, Axios, Recharts, Tailwind CSS.
- **DevOps**: Docker, Docker Compose.

---

## Quick Start (Windows & Cross-Platform)

### Option A: Windows Batch Launcher (Double-Click)
On Windows, simply double-click [run.bat](file:///c:/Users/rangs/Documents/BUG%20BALANCE/run.bat) or run from Command Prompt:
```cmd
run.bat
```
*(This automatically launches the ML Service, Spring Boot Backend, and React Frontend in separate windows).*

### Option B: Docker Compose (All OS)
Ensure Docker and Docker Compose are installed, then run:

```bash
docker-compose up --build
```

- **Frontend Application**: [http://localhost:3000](http://localhost:3000)
- **Backend REST API**: [http://localhost:8080](http://localhost:8080)
- **OpenAPI Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **ML Service API**: [http://localhost:8000](http://localhost:8000)

---

## Default Demo Credentials

The database is seeded on first startup with demo accounts:

| Role | Email | Password | Access / Purpose |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@bugbalance.org` | `admin123` | Data ingestion, evaluation batch runs, user management |
| **Team Lead** | `lead@bugbalance.org` | `lead123` | Issue queue triage, recommendations, accept/override |
| **Developer** | `raj@bugbalance.org` | `dev123` | View assigned issues, profile & workload |
| **Developer (Cold Start)** | `priya@bugbalance.org` | `dev123` | Self-declared skills fallback demonstration |

---

## Local Manual Setup

### 1. Database (PostgreSQL)
Ensure PostgreSQL is running locally on port 5432:
```sql
CREATE DATABASE bugbalance;
```

### 2. Backend (Spring Boot)
```bash
cd backend
mvn clean spring-boot:run
```

### 3. Frontend (React + Vite)
```bash
cd frontend
npm install
npm run dev
```
Access the UI at `http://localhost:3000`.

---

## Research Evaluation Experiment

To run an offline batch evaluation comparing baseline strategies (`Random`, `Accuracy-Only`, `Workload-Aware`) and execute an 11-point $\lambda$-sweep ($0.0 \le \lambda \le 1.0$):

```bash
POST /api/evaluation/run
Header: Authorization: Bearer <ADMIN_JWT_TOKEN>
Body: { "strategies": ["RANDOM", "ACCURACY_ONLY", "WORKLOAD_AWARE"], "lambdaValues": [0.0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0] }
```
Visualize results on the **Research Evaluation Dashboard** (`/evaluation`).
