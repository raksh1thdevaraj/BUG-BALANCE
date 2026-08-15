# Architecture Guidelines — BugBalance

## System Design
BugBalance is built as a **Modular Monolith** organized by feature package rather than technical layer.

### Package Structure (`com.triage.*`)
- `auth`: Spring Security, JWT authentication filters, AuthController, AuthService.
- `user`: User domain entity, UserRepository, UserService.
- `developer`: Developer profile domain entity, DeveloperRepository, ExpertiseCalculator.
- `issue`: Issue and Component entities, IssueRepository, IssueController.
- `ingestion`: GitHub REST client, CSV import service, issue normalizer.
- `feature`: Apache Lucene TF-IDF vectorizer, text preprocessor, cosine similarity calculator.
- `workload`: Live workload tracker, open issue counter, WorkloadSnapshot scheduler.
- `triage`: Core RankingStrategy interface (`RandomStrategy`, `AccuracyOnlyStrategy`, `WorkloadAwareStrategy`), ExplanationBuilder, TriageController.
- `assignment`: Human assignment decision capture, override workflow, AssignmentController.
- `evaluation`: Offline replay harness, Top-k accuracy metrics, Gini coefficient, $\lambda$-sweep batch runner.
- `analytics`: Read-only aggregated metrics for Team Lead and Evaluation dashboards.
- `common`: Global exception handling, ApiResponse wrappers, DataInitializer.

## React Frontend Architecture (`frontend/src/*`)
- `api/`: Thin Axios wrapper with JWT request interceptor and endpoint clients.
- `auth/`: AuthContext, useAuth hook, ProtectedRoute wrapper.
- `components/`: Reusable UI components (StatusBadge, DataTable, ScoreBar, ChartWrapper, LoadingSpinner, ErrorBanner).
- `pages/`: Role-adaptive Dashboard, IssueQueue, IssueDetail, DeveloperDashboard, TeamLeadDashboard, EvaluationDashboard, AdminImport.
- `routes/`: React Router v6 route definitions wrapped in ProtectedRoute.
