# Intelligent Bug Triage & Developer Workload Balancing Platform
## Complete Product & Technical Design — Solo Developer, 8 Weeks, Java Full-Stack

---

# PART 1 — What the application actually does

### The end-to-end workflow

```
Issue created/imported (GitHub API or CSV import)
        │
        ▼
Issue preprocessing        [Java/Spring]  clean text, normalize labels/components, dedupe
        │
        ▼
Feature extraction         [Java/Spring]  TF-IDF vector of title+description, component one-hot,
        │                                  metadata features (age, reporter, label count)
        ▼
Developer analysis         [Java/Spring]  per-developer expertise profile built from historical
        │                                  fixes (which components, how many, how recently)
        ▼
Workload calculation       [Java/Spring]  current open-issue count per developer, rolling
        │                                  velocity, recalculated on a schedule
        ▼
Candidate generation       [Java/Spring]  filter to developers who are active + have any
        │                                  historical signal for this issue's component
        ▼
Developer ranking          [Java/Spring]  score = expertise(dev, issue) − λ·normalizedWorkload(dev)
        │                                  → ranked top-k list
        ▼
Explanation generation     [Java/Spring]  decompose the score into human-readable reasons
        │                                  (this is pure backend logic — no LLM needed)
        ▼
Team lead review           [React]        ranked list + explanations shown in the UI
        │
        ▼
Assignment                 [React → Spring] lead accepts top suggestion OR manually overrides;
        │                                    both outcomes are recorded (this is your labeled
        │                                    ground truth for evaluation later)
        ▼
Workload update            [Java/Spring]  the assigned developer's open-issue count increments
        │                                  immediately, so the next ranking reflects reality
        ▼
Historical learning / evaluation [Java/Spring, offline batch job]
                                  periodically replay closed issues to measure whether the
                                  system's top-k suggestions matched who actually fixed it,
                                  and to compute the accuracy/workload-variance metrics
```

### Where Java/Spring Boot is responsible
Everything computational and everything that must be trustworthy/reproducible: ingestion, feature extraction, the expertise model, the workload tracker, the ranking algorithm, explanation generation, persistence, auth, and the offline evaluation harness. This is intentional — the ranking algorithm and the evaluation numbers are the research contribution, and they must live in one place you fully control and can unit test.

### Where React is responsible
Everything about *presenting* the computation and *capturing human decisions*: the issue queue, the ranked-candidate panel with explanations, the accept/override interaction, the workload dashboards, and the evaluation charts. React never computes a score — it only requests scores/explanations from the API and renders them, and it sends the human's accept/override decision back. This separation matters for your research narrative: the algorithm's output is fully server-side and reproducible outside the UI, which is what makes the evaluation harness credible (you can run it as a batch job with zero UI involvement).

---

# PART 2 — Features

### A. Essential MVP features (must ship in 8 weeks)

**1. JWT authentication + role-based access**
- Problem solved: any real team tool needs identity and permission boundaries.
- User: everyone.
- How it works: login issues a JWT; subsequent requests carry it as a bearer token.
- Backend: Spring Security filter chain, `UserDetailsService`, BCrypt password hashing, JWT issuing/validation filter.
- Frontend: login form, token stored in memory/context (not localStorage for XSS safety — see Part 12), axios interceptor attaching the token.
- DB impact: `users` table, `roles`.
- API: `POST /api/auth/login`, `POST /api/auth/register` (admin-only in practice).
- Difficulty: Easy. Time: 3 days. Research-necessary: No (infrastructure).

**2. Issue ingestion (GitHub API + CSV import)**
- Problem solved: without real historical data there is no expertise model and no evaluation.
- User: Admin.
- How it works: a Spring Boot component calls the GitHub REST API for a chosen public repo's closed issues, or parses an uploaded CSV/Bugzilla export, and normalizes both into one `Issue` schema.
- Backend: `ingestion` module, GitHub client (Spring `RestClient`/`WebClient`), CSV parser (Apache Commons CSV), mapper to domain entities.
- Frontend: admin "Import Data" screen with source selector and progress feedback.
- DB impact: bulk inserts into `issue`, `developer` (derived from historical assignees).
- API: `POST /api/issues/import`.
- Difficulty: Medium. Time: 4 days. Research-necessary: Yes — this is the dataset.

**3. Feature extraction pipeline**
- Problem solved: raw text/labels aren't usable by a ranking algorithm.
- User: system-internal (no direct UI).
- How it works: TF-IDF vectorization of title+description, component encoding, metadata assembly, cached per issue.
- Backend: `feature` module using Apache OpenNLP (tokenization) + a TF-IDF implementation (Smile or a hand-rolled vectorizer over Lucene's analyzer — see Part 7).
- Frontend: none directly.
- DB impact: `issue_feature_vector` (or computed on-demand and cached in memory — see Part 9 discussion).
- API: internal only (invoked by the triage engine).
- Difficulty: Medium. Time: 4 days. Research-necessary: Yes — the core input to scoring.

**4. Developer expertise model**
- Problem solved: the system needs a defensible notion of "who is good at this kind of issue."
- User: system-internal, surfaced in explanations.
- How it works: aggregate each developer's historical fixed issues by component into counts and recency-weighted scores; compute similarity between a new issue's vector and the developer's historical-issue centroid vector.
- Backend: `developer` module, `ExpertiseCalculator` service.
- Frontend: shown on Developer Dashboard ("components worked on").
- DB impact: `developer_expertise` (developer_id, component_id, fix_count, last_fix_date, recency_weighted_score).
- API: `GET /api/developers/{id}/expertise`.
- Difficulty: Medium. Time: 3 days. Research-necessary: Yes.

**5. Workload tracker**
- Problem solved: without current load, "best" assignee recommendations ignore real capacity.
- User: system-internal, surfaced in Team Lead Dashboard.
- How it works: maintain each developer's open-issue count in real time (incremented on assignment, decremented on close); a scheduled job recomputes rolling velocity (issues closed per week).
- Backend: `workload` module, `@Scheduled` recalculation job, `WorkloadSnapshot` entity.
- Frontend: workload bar chart.
- DB impact: `workload_snapshot`.
- API: `GET /api/developers/{id}/workload`, `GET /api/team/workload`.
- Difficulty: Easy–Medium. Time: 3 days. Research-necessary: Yes — this is the other half of the core formula.

**6. Ranking engine (the core algorithm)**
- Problem solved: this *is* the product — turning expertise + workload into an ordered, explainable recommendation.
- User: Team Lead (consumer), Admin (configures λ).
- How it works: see Part 6 in full.
- Backend: `triage` module, `RankingStrategy` interface with `AccuracyOnlyStrategy` and `WorkloadAwareStrategy` implementations (this pluggability is what makes the evaluation harness possible).
- Frontend: ranked candidate list on Issue Detail screen.
- DB impact: `assignment_recommendation` (issue_id, developer_id, rank, expertise_score, workload_score, final_score, strategy).
- API: `GET /api/issues/{id}/suggestions?strategy=workload_aware`.
- Difficulty: Hard. Time: 6 days. Research-necessary: Yes — this is the entire thesis.

**7. Explanation generation**
- Problem solved: a black-box ranked list is not trustworthy to a real team lead.
- User: Team Lead.
- How it works: decompose the final score back into its named components and render as plain-language bullets (details in Part 5).
- Backend: `ExplanationBuilder` service, pure function over the same numbers already computed for ranking (no extra model needed).
- Frontend: explanation panel on the recommendation card.
- DB impact: none extra (explanation is derived, not stored, unless you want an audit trail — optional).
- API: bundled into the suggestions response.
- Difficulty: Easy–Medium. Time: 2 days. Research-necessary: Yes — this is what makes the system usable/defensible in a demo.

**8. Assignment + override workflow**
- Problem solved: the human decision must be captured as ground truth.
- User: Team Lead.
- How it works: lead clicks "Assign" on a suggested developer or picks someone else manually; both paths write an `Assignment` record with a flag for whether it matched the top suggestion.
- Backend: `assignment` module.
- Frontend: accept/override buttons on Issue Detail.
- DB impact: `assignment` table.
- API: `POST /api/assignments`, `PUT /api/assignments/{id}/override`.
- Difficulty: Easy. Time: 2 days. Research-necessary: Yes — this data feeds evaluation.

**9. Issue queue with filters**
- Problem solved: a lead needs to work through a backlog, not one issue at a time.
- User: Team Lead, Developer (own queue).
- How it works: paginated, filterable/sortable table.
- Backend: `IssueController` with Spring Data JPA `Specification`-based filtering.
- Frontend: table with filter bar (status, component, age, assignment status).
- DB impact: indexes on `status`, `component_id`, `created_at`.
- API: `GET /api/issues?status=&component=&sort=`.
- Difficulty: Easy. Time: 2 days. Research-necessary: No.

**10. Evaluation harness (offline batch)**
- Problem solved: without this, you cannot prove anything — it's the entire research deliverable.
- User: Admin/Researcher (you).
- How it works: replay a time-split held-out set of historical issues through each strategy, compute accuracy@k and workload-variance, persist results.
- Backend: `evaluation` module, a Spring Boot `CommandLineRunner`/`@Scheduled` batch job, `EvaluationRun`/`EvaluationResult` entities.
- Frontend: Research/Evaluation Dashboard (Part 4) reads the persisted results.
- DB impact: `evaluation_run`, `evaluation_result`.
- API: `POST /api/evaluation/run`, `GET /api/evaluation/results`.
- Difficulty: Medium–Hard. Time: 4 days. Research-necessary: Yes — mandatory.

### B. Research-oriented features (strengthen the contribution/evaluation)

**11. λ-sweep experiment runner** — runs the evaluation across a range of λ values (e.g., 0, 0.1, …, 1.0) automatically and stores the full accuracy-vs-variance curve. Backend: loop over λ values calling the evaluation harness; DB: `evaluation_result.lambda_value` column. Difficulty: Easy (once #10 exists). Time: 1 day. Research-necessary: Yes — this produces your paper's main chart.

**12. Baseline comparison mode (random / accuracy-only / workload-aware side-by-side)** — same harness, three strategies, one comparison table/chart. Difficulty: Easy (reuses #10's `RankingStrategy` interface). Time: 1 day. Research-necessary: Yes.

**13. Workload distribution before/after visualization** — a histogram of per-developer assignment counts under each strategy, computed once per evaluation run. Backend: aggregate query over `assignment_recommendation`. Frontend: bar chart. Difficulty: Easy. Time: 1 day. Research-necessary: Yes — this is the human-readable version of the Gini/variance number.

### C. Useful secondary features (improve the product, not required for research)

**14. Component/label management screen** — Admin CRUD for the taxonomy issues are classified into. Difficulty: Easy. Time: 1 day. Research-necessary: No.

**15. Developer profile editing (skills self-declaration)** — lets a developer add self-declared skills alongside inferred expertise, useful for cold-start (see Part 6). Difficulty: Easy. Time: 1 day. Research-necessary: Indirectly (helps the cold-start case, not required to prove the core hypothesis).

**16. Basic search over issues (title/description)** — Postgres full-text search (`tsvector`), no external search engine needed. Difficulty: Easy. Time: 1 day. Research-necessary: No.

### D. Nice-to-have features (only if you finish early)

**17. Email/in-app notification on new assignment** — Spring Boot `JavaMailSender` with a free SMTP (e.g., Mailtrap for dev). Difficulty: Easy. Time: 1–2 days. Research-necessary: No.

**18. Explainability panel showing top-5 similar historical issues** — nearest-neighbor lookup via cosine similarity over stored TF-IDF vectors, displayed as evidence. Difficulty: Medium. Time: 2 days. Research-necessary: No, but strong demo value.

**19. Dark mode / theming polish.** Difficulty: Easy. Time: 1 day. Research-necessary: No.

### E. Features to explicitly avoid

- Live GitHub webhook ingestion (batch import is sufficient and far simpler than handling webhook signature verification, retries, idempotency).
- Any deep-learning/embedding model (TF-IDF + cosine similarity is standard in bug-triage literature and dramatically cheaper to build/defend).
- Multi-repository / multi-tenant support.
- Real-time collaborative issue editing (WebSockets/CRDT) — irrelevant to the research question.
- A notification/chat system beyond simple email.
- Kubernetes or microservices — a modular monolith in one Spring Boot app is correct at this scale and is *more* impressive to examiners than unnecessary infra complexity that isn't load-bearing for the thesis.

---

# PART 3 — User roles

| Role | Can see | Can create | Can modify | Can approve | Must NOT access | Accessible REST APIs |
|---|---|---|---|---|---|---|
| **Administrator** | Everything: all issues, all developers, all evaluation runs, system config | Users, components, data imports, evaluation runs | Any entity, λ configuration, role assignments | N/A (admin doesn't "approve" assignments — that's the lead's job) | Nothing is restricted from Admin | All endpoints |
| **Team Lead / Engineering Manager** | Team's issue queue, team workload dashboard, recommendation panel, evaluation dashboard (read-only) | Manual assignments, overrides | Assignment decisions | Assignment recommendations (accept/override) | User management, other teams' data (if multi-team were added — not in MVP), evaluation-run *triggering* (read-only for them) | `/api/issues/**` (read/assign), `/api/developers/**` (read), `/api/evaluation/results` (read), NOT `/api/evaluation/run`, NOT `/api/auth/register`, NOT `/api/admin/**` |
| **Developer** | Own assigned issues, own workload/expertise profile, own assignment history | Nothing (issues are imported, not manually filed by developers in this MVP) | Own profile (self-declared skills) | Nothing | Other developers' full profiles (their own workload is fine to see in aggregate team charts, but not another individual's detailed history), evaluation dashboard, admin functions | `/api/issues/mine`, `/api/developers/me/**`, NOT `/api/issues/import`, NOT `/api/evaluation/**` |

**Roles vs. permissions:** Yes, layer permission-based checks on top of the three roles. Roles determine the broad screen/menu a user sees; fine-grained `@PreAuthorize("hasAuthority('ASSIGNMENT_OVERRIDE')")`-style permissions determine specific actions (e.g., you may later want a "Senior Team Lead" who can also trigger evaluation runs, without inventing a whole new role). For an 8-week solo project, implement it as: `Role` enum (ADMIN, LEAD, DEVELOPER) for menu/route gating, plus 4–5 named `@PreAuthorize` permission checks on sensitive endpoints (import, evaluation-run, override, user-management). Don't build a full dynamic permission-matrix admin UI — that's scope creep with no research value.

---

# PART 4 — Application screens and UI/UX

### Authentication
- **Login** — email + password, JWT returned, redirect by role.
- **Registration** — admin-only "Add User" form (not public self-registration; this is an internal team tool, and public sign-up adds a class of security work — email verification, abuse prevention — with zero product or research value).
- **Forgot password** — skip it. It requires an email-sending flow and a reset-token security model that's pure infrastructure overhead for a project with a handful of demo users. Note this explicitly as an intentional scope decision if asked.

### Main dashboard (role-adaptive — content changes based on who's logged in)
- Unassigned issues count + quick link to queue
- High-priority/aging issues needing attention
- Team workload snapshot (mini chart)
- Recent assignments (last 5, with accept/override indicator)
- For Admin/Lead only: "Evaluation status" card showing when the last evaluation run happened and headline accuracy number — this keeps the research contribution visible even outside the dedicated evaluation screen, which is good demo psychology.

### Issue Queue
- Filters: status (open/assigned/closed), component, priority/severity tier, assignment status (unassigned/suggested/assigned)
- Sort: age (oldest first default), priority, last updated
- Search: full-text over title/description (Postgres `tsvector`)
- Each row shows: title, component badge, age, status badge, and — this is the differentiator — a small "workload impact" indicator showing whether the top-suggested assignee is currently over/under team-average load, so a lead can visually spot easy vs. contentious assignments before opening the issue.

### Issue Details
- Description, labels, component, priority, created/updated timestamps
- Assignment history (if reassigned before)
- **Recommended developers panel** (the centerpiece): ranked list, each card showing name, final score, expertise score, workload score, and the explanation text (Part 5)
- Manual override control (search/select any active developer)
- "Similar historical issues" list (nice-to-have #18) if time permits

### Developer Dashboard
- Current workload (open issue count vs. team average, visually as a gauge or simple bar)
- Assigned issues (active queue)
- Completed issues (history)
- Expertise breakdown by component (bar chart)
- Workload trend over recent weeks (line chart)

### Team Lead Dashboard
- Team workload distribution (bar chart, one bar per developer, color-flagged if over/under a configurable threshold)
- Overloaded / underutilized developer lists (derived directly from the workload snapshot — no separate computation)
- Unassigned issues needing action
- Recent assignment decisions with accept/override rate (this is a nice secondary signal: how often does the lead trust the top suggestion?)
- Link into the Research/Evaluation Dashboard

### Research/Evaluation Dashboard (most important screen for the thesis)
Display:
- Top-1 / Top-3 / Top-5 accuracy, as a simple bar comparison across the three strategies (random / accuracy-only / workload-aware)
- Workload variance / standard deviation / Gini coefficient, same three-way comparison
- **Accuracy-vs-workload-balance curve** as λ sweeps 0→1 — this is a line/scatter chart, λ on the x-axis, accuracy and (inverted) variance as two lines — your single most important chart
- Before/after workload distribution histogram for a chosen λ

**Which charts are scientifically meaningful vs. which to avoid:**
- Meaningful: accuracy@k bar comparison, variance/Gini bar comparison, the λ-sweep trade-off curve, the before/after histogram. These each answer a specific, stated question.
- Avoid: a single combined "overall score" chart that blends accuracy and fairness into one made-up number — it hides the actual trade-off, which is the whole point of the research. Also avoid decorative gauges/speedometers or 3D charts — they look like a product demo, not evidence, and reviewers/examiners read them as papering over a lack of real results.

---

# PART 5 — Recommendation explanation design

The explanation must be a direct readout of the same numbers used in ranking — never a separately-generated or invented text.

**Expertise score contributors** (all computed in `ExpertiseCalculator`):
- Component match: has this developer fixed issues in this exact component before, and how many (`fix_count` for that component)
- Recency: how recently they last fixed something in this component (recency-weighted, e.g., exponential decay)
- Text similarity: cosine similarity between the new issue's TF-IDF vector and the centroid vector of the developer's historically-fixed issues

**Workload score contributors** (from `WorkloadTracker`):
- Current open-issue count
- That count normalized against team average (e.g., `(devLoad − teamAvgLoad) / teamAvgLoad`)

**Final ranking score:** `finalScore = expertiseScore − λ × normalizedWorkload` (see Part 6 for the full, corrected formula).

**Example explanation text (numbers are illustrative of the *shape*, not invented for a demo — in the real system every number shown must come straight from the scoring call):**

> "Ranked #1 — Expertise score 0.78 (fixed 12 issues in this component, most recently 9 days ago; text similarity to past fixes: high). Workload score: currently 2 open issues, 30% below the team average of 3.1 — capacity available. Final score: 0.71."

**How to display in React:** a two-part visual — a small horizontal bar or two labeled numeric badges ("Expertise: 0.78" / "Workload: −0.07 penalty") plus one or two plain-language sentences generated by simple string templating in the backend (not a separate NLG model — just `String.format` over the real numbers). This keeps the explanation 100% traceable to the algorithm, which is exactly what makes it defensible if an examiner asks "how do I know this number is real."

**Making it understandable to a non-ML team lead:** avoid the word "score" in isolation — always pair it with a concrete referent ("12 issues fixed," "30% below average," "9 days ago"). Never show a raw unlabeled decimal. This is a UI decision, not an algorithm decision, and costs nothing extra to implement since the underlying numbers already exist.

---

# PART 6 — Core algorithm design

### Critical evaluation of the proposed formula
`finalScore = accuracyScore − λ × normalizedWorkload(developer)` is directionally correct but underspecified in three ways that matter for a defensible research contribution:

1. It doesn't define what "accuracyScore" is a probability of what event. Rename it **expertiseScore** — a similarity/likelihood measure of this developer being a good fit for this specific issue, not an abstract "accuracy."
2. It has no mechanism to exclude developers with genuinely no relevant expertise (a low expertise score could still win if everyone else has a high workload, which is a real failure mode worth guarding against explicitly).
3. It has no explicit handling for new/inactive developers (cold start).

**Improved formulation:**
```
candidatePool = filter(activeDevelopers, hasMinimumExpertiseThreshold OR isNewDeveloperEligible)

expertiseScore(dev, issue) =
      w1 * componentMatchScore(dev, issue.component)
    + w2 * textSimilarityScore(dev.historicalVector, issue.vector)
    + w3 * recencyWeightedFixCount(dev, issue.component)
    (weights w1..w3 sum to 1, tuned empirically — document this as a hyperparameter, not hardcoded magic)

normalizedWorkload(dev) = (currentOpenIssues(dev) − teamAverageOpenIssues) / teamAverageOpenIssues
    (clipped to a sane range, e.g. [-1, 2], so one extreme outlier doesn't dominate)

finalScore(dev, issue, λ) = expertiseScore(dev, issue) − λ * max(0, normalizedWorkload(dev))
    (the max(0, ...) is a deliberate change from the original formula: only PENALIZE developers who
     are ABOVE average load; do not give a bonus to developers who are below average purely for being
     idle, since that could rank a completely unqualified idle developer above a qualified busy one —
     this is exactly the accuracy/fairness trade-off you want to be able to argue about explicitly)

rank candidatePool by finalScore descending, return top-k
```

1. **Developer expertise:** aggregated historical fix counts per component, recency-weighted (recent fixes count more than old ones — simple exponential decay by days-since-fix).
2. **Issue similarity:** cosine similarity between TF-IDF vectors of the new issue's text and the developer's historical-issue centroid (average vector of issues they've fixed).
3. **Historical fixing capability:** fix count in the matching component, normalized by their total issue count (so a developer who fixed 5/5 database issues ranks higher on that signal than one who fixed 5/200).
4. **Current workload:** live open-issue count, maintained incrementally (not recomputed from scratch each time — update on assignment/close events).
5. **Workload normalization:** relative to team average, not an absolute number, so it's meaningful across teams of different sizes.
6. **λ:** a single tunable float, exposed as a system config (Admin can change it), and swept programmatically during evaluation (Part 18). λ=0 reduces exactly to expertise-only ranking; higher λ penalizes overloaded developers more aggressively.
7. **Ranking:** simple descending sort by `finalScore` over the candidate pool — no need for anything more complex; the algorithmic novelty is in the scoring/penalty design, not in exotic sorting.
8. **Unavailable/inactive developers:** exclude from the candidate pool entirely via an `isActive` flag (e.g., no activity in the imported data's last N months, or manually marked on leave) — don't just rank them low, since a low-ranked-but-included inactive developer could still surface as a "reasonable 5th choice" which is misleading.
9. **Avoiding zero-expertise recommendations:** enforce a minimum expertise threshold to enter the candidate pool at all; if fewer than k developers clear the threshold, widen the search to the whole team rather than the component-matched subset, and flag these results in the UI as "broad match" so the explanation stays honest.
10. **New developers (cold start):** if a developer has fewer than a small threshold of historical fixes, fall back to their self-declared skills (feature #15) matched against issue component as a substitute expertise signal, and mark their card as "based on declared skills, limited history" in the explanation — this is honest rather than pretending they have a real track record.
11. **Developers who worked on many components (generalists):** their centroid vector naturally becomes less discriminative — this is fine and expected; it will simply produce a moderate similarity score across many issue types rather than a spike for one, which is the mathematically correct behavior, not a bug to work around.
12. **Reassigned issues:** when computing ground truth for evaluation, use the *final* assignee (the one who actually closed it), not the first assignee — otherwise a reassignment (which usually means the first guess was wrong) would incorrectly count as a "correct" label.

This is entirely implementable with basic linear algebra and aggregation queries — no deep learning, and every number is traceable, which is exactly what you need for both the explanation UI (Part 5) and a paper.

---

# PART 7 — Free/open-source technology selection

| Requirement | Recommended Technology | Why | Free/OSS? | Java Compatible? |
|---|---|---|---|---|
| NLP tokenization | Apache OpenNLP | Mature, pure-Java, simple sentence/token models | Yes | Yes (native) |
| TF-IDF / vectorization | Custom implementation over Lucene's `StandardAnalyzer` (or Smile's `TFIDF` utility) | Lucene's analyzer is battle-tested for tokenizing/stemming; wrapping it in a small TF-IDF class avoids pulling in a heavy ML framework for something this simple | Yes | Yes |
| Cosine similarity | Apache Commons Math (`RealVector` operations) | Lightweight, no need for a full ML library just for a dot-product/norm calculation | Yes | Yes |
| Classification (if used beyond similarity scoring) | Smile (Statistical Machine Intelligence & Learning Engine) | Actively maintained, pure-Java/Scala, has Naive Bayes/logistic regression if you want a learned classifier instead of pure similarity | Yes | Yes |
| Database | PostgreSQL | Free, production-grade, excellent JSON/full-text support for the search feature | Yes | Yes (via JDBC/JPA) |
| ORM | Spring Data JPA + Hibernate | Standard, well-documented, matches the constraint list directly | Yes | Yes |
| Authentication | Spring Security + `jjwt` (io.jsonwebtoken) library | Industry-standard, well-documented JWT handling in Java | Yes | Yes |
| Charts (frontend) | Recharts | Simple, composable React charting, covers every chart type needed here (bar, line, scatter) without a heavy dependency | Yes | N/A (frontend) |
| Frontend UI library | Tailwind CSS (utility classes) + a small set of hand-built components, optionally shadcn/ui patterns | Keeps bundle small and fully custom-styled rather than looking like a template — matters for the "professional tool" look requested | Yes | N/A |
| API documentation | springdoc-openapi (Swagger UI) | Auto-generates interactive API docs straight from Spring annotations, zero extra writing | Yes | Yes |
| Testing (backend) | JUnit 5 + Mockito + Testcontainers (Postgres) | Standard Spring Boot testing stack; Testcontainers gives you real-Postgres integration tests without a shared dev DB | Yes | Yes |
| Testing (frontend) | Vitest + React Testing Library | Fast, standard for a Vite-based React app | Yes | N/A |
| Containerization | Docker + Docker Compose | Exactly matches the constraint list; makes the whole app reproducible with one command for grading | Yes | Yes |
| Dataset processing | Apache Commons CSV (import), plain `RestClient`/`WebClient` for GitHub API pulls | No need for a heavier ETL framework at this data scale | Yes | Yes |
| GitHub integration | GitHub REST API v3 via Spring `RestClient`, using a free personal access token (read-only, public repos) | No cost, generous free rate limits for read access | Yes | Yes |
| Logging | SLF4J + Logback (Spring Boot default) | Already included, no extra setup | Yes | Yes |
| Monitoring | Spring Boot Actuator (health/metrics endpoints only) | Free, built-in, sufficient for a demo — skip a full Prometheus/Grafana stack, it adds nothing to the thesis | Yes | Yes |

---

# PART 8 — Dataset and free data sources

| Source | What you get | How to obtain | API? | Key fields | Approx. size | Research-suitable? | 8-week suitable? | Cleaning issues |
|---|---|---|---|---|---|---|---|---|
| **GitHub public repositories** | Closed issues with title, body, labels, assignee, timestamps | GitHub REST API (`/repos/{owner}/{repo}/issues?state=closed`), free personal access token, generous rate limit | Yes, REST/GraphQL | title, body, labels, assignees, created_at, closed_at | Thousands per active mid-size repo — pick 2–3 repos with a small, stable core-contributor team (not huge multi-thousand-contributor projects, which will make expertise signal too sparse) | Yes — this is how most modern bug-triage papers source data | Yes — a scripted pull is a one-day task | "Assignee" field can be missing or reflect a bot/label-based auto-assign rather than a real human decision; some issues have no true "fixer" (closed as won't-fix) and must be filtered out |
| **Bugzilla (Eclipse project)** | Full historical bug reports with real assignee-fixed-it data | Bugzilla's public web interface / bulk XML-RPC or REST API, or pre-processed research dumps referenced in bug-triage literature | Yes, XML-RPC/REST | reporter, assignee, component, product, status, resolution, description | Tens of thousands of bugs | Yes — this is the *classic* dataset in bug-triage research, so comparing against it is directly literature-grounded | Yes, if you can find/download a dump rather than re-scraping from scratch (check for existing research mirrors first) | Older bugs may reference developers no longer active; component taxonomy has changed over the years |
| **Mozilla (Bugzilla)** | Same structure as Eclipse's Bugzilla | Same as above, mozilla.org's Bugzilla instance | Yes | Same as above | Very large (hundreds of thousands) — you'll sample a subset | Yes | Yes, with sampling | Same caveats as Eclipse, plus higher noise from a much larger contributor base |
| **Other open-source issue trackers (GitLab public projects, Apache JIRA public instances)** | Similar issue/assignee structure | Public REST APIs, no auth needed for public projects | Yes | Varies by tracker but broadly similar | Varies | Yes, as a secondary/validation dataset if time permits | Optional, not required | Field-name differences require a small adapter per source |

**Recommendation:** Start with 2–3 mid-size, actively-maintained GitHub repositories (pick ones with genuine human-assigned issues, not bot-triaged ones) for the primary dataset — fastest to obtain, no waiting, directly scriptable in Week 1. Keep Eclipse/Mozilla Bugzilla data in your back pocket as a secondary validation dataset if you want a stronger "generalizes across data sources" claim in the paper, but don't let sourcing a second dataset threaten your Week 1–2 timeline.

---

# PART 9 — Database design

| Table | Purpose | Key fields | PK | FK | Relationships | Important indexes |
|---|---|---|---|---|---|---|
| `app_user` | Login identity | email, password_hash, role, active | id | — | 1–1 with `developer` (only for DEVELOPER-role users) | unique index on `email` |
| `developer` | Domain profile of a person who can be assigned issues | user_id, display_name, is_active, joined_at | id | user_id → app_user | 1–many with `assignment`, `developer_expertise`, `workload_snapshot` | index on `is_active` |
| `component` | Taxonomy node issues are classified into | name, description | id | — | 1–many with `issue`, `developer_expertise` | unique index on `name` |
| `issue` | A bug/ticket | title, description, component_id, status, priority, created_at, closed_at, actual_fixer_id (nullable, populated on close, used as evaluation ground truth) | id | component_id → component, actual_fixer_id → developer | 1–many with `assignment_recommendation`, `assignment` | index on `status`, `component_id`, `created_at` |
| `issue_feature_vector` | Cached TF-IDF/feature representation | issue_id, vector (stored as a serialized array/JSONB), computed_at | id | issue_id → issue (1–1) | 1–1 with `issue` | unique index on `issue_id` |
| `developer_expertise` | Aggregated per-developer-per-component signal | developer_id, component_id, fix_count, last_fix_at, recency_weighted_score | id | developer_id → developer, component_id → component | many-to-many resolved via this join table (a developer has expertise in many components; a component has many experts) | composite unique index on (developer_id, component_id) |
| `workload_snapshot` | Point-in-time load reading | developer_id, open_issue_count, captured_at | id | developer_id → developer | 1–many with `developer` (history over time) | index on (developer_id, captured_at) |
| `assignment_recommendation` | A ranked suggestion the system produced (not yet a decision) | issue_id, developer_id, rank, expertise_score, workload_score, final_score, strategy, generated_at | id | issue_id → issue, developer_id → developer | many-to-1 with `issue` (an issue has many ranked candidates per run) | index on (issue_id, strategy) |
| `assignment` | The actual human decision | issue_id, developer_id, matched_top_suggestion (boolean), decided_by (user_id), decided_at | id | issue_id → issue (1–1, an issue has one active assignment), developer_id → developer, decided_by → app_user | 1–1 with `issue`, many-to-1 with `developer` | unique index on `issue_id` |
| `evaluation_run` | One execution of the offline evaluation harness | strategy, lambda_value, dataset_split_date, run_at | id | — | 1–many with `evaluation_result` | index on `run_at` |
| `evaluation_result` | Computed metrics for one run | evaluation_run_id, top1_accuracy, top3_accuracy, top5_accuracy, workload_variance, gini_coefficient | id | evaluation_run_id → evaluation_run | many-to-1 with `evaluation_run` | index on `evaluation_run_id` |

**Relationship summary:**
- `app_user` ↔ `developer`: one-to-one (only user accounts with the DEVELOPER role have a developer profile; LEAD/ADMIN don't need one).
- `developer` ↔ `component` (via `developer_expertise`): many-to-many.
- `issue` ↔ `component`: many-to-one (each issue belongs to exactly one component in this MVP — don't over-engineer multi-component tagging, it adds complexity with no research value).
- `issue` ↔ `assignment`: one-to-one (an issue has one current assignment; history of reassignment, if needed, can be a simple audit log rather than a full versioned table).
- `issue` ↔ `assignment_recommendation`: one-to-many (each ranking run produces several candidate rows per issue).
- `evaluation_run` ↔ `evaluation_result`: one-to-many is technically enough, though in practice it's often effectively 1–1 (one result set per run) — model it as 1-to-many for flexibility (e.g., storing per-λ sub-results under one run) without forcing extra joins elsewhere.

This is intentionally a normalized ~11-table schema — enough to be "production-quality," not so much that a solo developer drowns in migrations.

---

# PART 10 — Spring Boot architecture

**Structure: a single modular monolith**, packages by feature (not by layer), each module internally layered (controller → service → repository):

```
com.triage
 ├── auth/          (Spring Security config, JWT filter, AuthController, AuthService)
 ├── user/           (User entity, UserRepository, UserService — admin user management)
 ├── developer/      (Developer entity/repo/service, ExpertiseCalculator)
 ├── issue/          (Issue entity/repo/service, IssueController, filtering/search)
 ├── ingestion/       (GitHubClient, CsvImportService, IssueNormalizer)
 ├── feature/        (FeatureExtractionService, TfIdfVectorizer, TextPreprocessor)
 ├── workload/       (WorkloadTracker, WorkloadSnapshot scheduling)
 ├── triage/          (RankingStrategy interface + implementations, ExplanationBuilder,
 │                     TriageController — the heart of the system)
 ├── assignment/      (Assignment entity/repo/service, AssignmentController)
 ├── evaluation/      (EvaluationHarness, metrics calculators, EvaluationController)
 ├── analytics/       (aggregation queries feeding the Team Lead / Research dashboards)
 └── common/          (shared DTOs, exception handling, config)
```

For each module — responsibility, key classes, and rules:

- **auth**: issues/validates JWT, exposes login/register. Business rule: passwords always BCrypt-hashed, tokens short-lived (e.g., 2h) with no refresh-token complexity needed for a demo app.
- **developer**: owns the expertise model. Key class `ExpertiseCalculator.calculate(Developer, Issue): ExpertiseScore`. Business rule: expertise recalculated on a schedule (nightly), not on every request, for performance and reproducibility.
- **issue**: CRUD + filtered queries via `Specification<Issue>`. Business rule: `status` transitions are constrained (OPEN → ASSIGNED → CLOSED only, enforced in the service layer, not just the DB).
- **ingestion**: one-way import jobs, idempotent (re-importing the same GitHub issue updates rather than duplicates, keyed on external issue ID).
- **feature**: pure computation, no persistence beyond the cached vector; must be swappable (interface `Vectorizer`) so you could later compare TF-IDF vs. an embedding approach for the paper's "future work" section without redesigning anything.
- **workload**: single source of truth for "how busy is this developer right now" — every other module reads from here, never recomputes independently.
- **triage**: `RankingStrategy` interface, `RandomStrategy`, `AccuracyOnlyStrategy`, `WorkloadAwareStrategy` — this pluggability is the single most important architectural decision in the whole system, since it's what lets the evaluation harness (module `evaluation`) run the exact same production code path against all three strategies with no duplicated logic.
- **assignment**: records human decisions; business rule — an override always fully replaces any prior recommendation-based pending state, and both acceptance and override write to the same `assignment` table with a boolean flag, so evaluation can treat them uniformly as ground truth.
- **evaluation**: orchestrates replay over a held-out time-split set, calls `triage` module's strategies directly (in-process, not over HTTP) for speed and to avoid an unnecessary network hop within your own monolith.
- **analytics**: read-only aggregation queries; kept separate from `workload`/`developer` so dashboard-specific queries don't bloat the core domain services.

---

# PART 11 — REST API design

| Method | URL | Role | Request body | Response body | Purpose |
|---|---|---|---|---|---|
| POST | `/api/auth/login` | Public | `{email, password}` | `{token, role}` | Authenticate |
| POST | `/api/auth/register` | Admin | `{email, name, role}` | `{userId}` | Create a user |
| GET | `/api/issues` | Lead, Developer(own) | query params: status, component, sort, page | `Page<IssueSummary>` | Browse/filter issue queue |
| GET | `/api/issues/{id}` | Lead, Developer(own) | — | `IssueDetail` | View one issue |
| POST | `/api/issues/import` | Admin | `{source: "github"|"csv", repo?, file?}` | `{importedCount}` | Bulk ingest historical data |
| GET | `/api/issues/{id}/suggestions` | Lead | query param: `strategy` (default workload_aware) | `List<RankedCandidate>` (with explanation) | Get ranked assignee suggestions |
| POST | `/api/assignments` | Lead | `{issueId, developerId, matchedTopSuggestion}` | `AssignmentDto` | Record an assignment/override |
| GET | `/api/developers/{id}` | Lead, self (Developer) | — | `DeveloperProfile` | View a developer's profile |
| GET | `/api/developers/{id}/expertise` | Lead, self | — | `List<ComponentExpertise>` | Expertise breakdown |
| GET | `/api/developers/{id}/workload` | Lead, self | — | `WorkloadSummary` | Current + trend workload |
| GET | `/api/team/workload` | Lead, Admin | — | `List<WorkloadSummary>` | Team-wide workload dashboard data |
| PUT | `/api/developers/{id}/skills` | self (Developer) | `{skills: [...]}` | `DeveloperProfile` | Self-declared skills (cold start) |
| POST | `/api/evaluation/run` | Admin | `{strategies: [...], lambdaValues: [...]}` | `{runId}` | Trigger an evaluation batch |
| GET | `/api/evaluation/results` | Admin, Lead(read) | query params: runId | `List<EvaluationResult>` | Fetch metrics for dashboard |
| GET | `/api/evaluation/results/lambda-sweep` | Admin, Lead(read) | — | `List<{lambda, accuracy, variance}>` | Data for the trade-off curve chart |
| GET | `/api/components` | All authenticated | — | `List<Component>` | Populate filters/forms |
| POST | `/api/components` | Admin | `{name, description}` | `Component` | Manage taxonomy |

All endpoints require a valid JWT except `/api/auth/login`; role checks are enforced via `@PreAuthorize` on each controller method, matching the access matrix in Part 3.

---

# PART 12 — React architecture

```
src/
 ├── api/               (axios instance + one file per resource: issues.ts, developers.ts,
 │                        assignments.ts, evaluation.ts — each just wraps fetch calls + types)
 ├── auth/               (AuthContext, useAuth hook, ProtectedRoute component)
 ├── components/         (reusable: StatusBadge, PriorityBadge, DataTable, Card, Modal,
 │                        ScoreBar, ChartWrapper, EmptyState, LoadingSpinner, ErrorBanner)
 ├── pages/
 │    ├── Login.tsx
 │    ├── Dashboard.tsx          (role-adaptive)
 │    ├── IssueQueue.tsx
 │    ├── IssueDetail.tsx
 │    ├── DeveloperDashboard.tsx
 │    ├── TeamLeadDashboard.tsx
 │    └── EvaluationDashboard.tsx
 ├── routes.tsx           (React Router config, wraps pages in ProtectedRoute by role)
 ├── types/                (shared TypeScript interfaces matching backend DTOs)
 └── App.tsx
```

- **Routing:** React Router v6, one `ProtectedRoute` wrapper checking JWT presence + role against each route's allowed roles.
- **API service layer:** a thin axios wrapper with a request interceptor attaching the bearer token and a response interceptor redirecting to `/login` on 401.
- **Auth handling:** JWT held in React context/state (in-memory), not `localStorage`, to reduce XSS token-theft risk; on refresh, silently re-login is out of scope — a session that resets on hard refresh is an acceptable, explicitly-noted trade-off for an academic project.
- **State management:** React Query (TanStack Query) for all server state (caching, refetching, loading/error states) — this avoids hand-rolling Redux for what is fundamentally a set of REST-backed screens, and directly gives you the loading/error states requested without extra plumbing.
- **Form handling:** React Hook Form for the few real forms (login, import, override, skill editing).
- **Error/loading states:** centralized via React Query's built-in states, rendered through the shared `LoadingSpinner`/`ErrorBanner` components so every screen looks consistent.
- **Charts:** Recharts, one `ChartWrapper` component standardizing axis/legend styling so the Evaluation Dashboard's several charts look like one coherent system, not four mismatched widgets.

Do not add Redux, GraphQL, or SSR/Next.js — none of it is justified at this scope, and each would cost days better spent on the algorithm and evaluation.

---

# PART 13 — UI design system

- **Overall visual style:** clean, dense-information developer-tool aesthetic — dark-on-light neutral palette (slate grays), one accent color reserved specifically for "recommendation/score" elements so the research contribution visually stands out wherever it appears (e.g., a distinct teal or indigo used only for score bars/explanation panels, nowhere else in the UI). This is a deliberate, cheap trick: it makes the algorithm's output visually distinct from ordinary CRUD data throughout the whole app.
- **Navigation:** left sidebar (Dashboard, Issue Queue, Team, Evaluation, Admin-only Import) + top header (search, user menu). Standard, unsurprising — a developer tool should not require onboarding to find things.
- **Dashboard cards:** compact stat cards with a number, a label, and a small trend indicator where relevant (e.g., workload trend arrow); avoid oversized illustration-heavy cards, which read as a marketing site rather than a working tool.
- **Tables:** dense rows, sortable column headers, sticky header on scroll, zebra striping optional but subtle.
- **Status badges:** small pill badges, consistent color mapping (open=blue, assigned=amber, closed=green) used identically everywhere in the app.
- **Priority indicators:** a small colored dot or short label, not a large icon — keep the queue scannable.
- **Charts:** consistent axis styling, always labeled, always with a legend when more than one series — no unlabeled decorative charts.
- **Recommendation cards:** the single most designed element in the app — rank number, developer name/avatar-initials, the two-part score visualization from Part 5, and the plain-language explanation directly beneath, with the accent color reserved for the score bar.
- **Modal/dialog design:** used sparingly — only for the override-developer picker and the import-data flow; everything else lives on its own page/route for simplicity and better browser back-button behavior.
- **Empty states:** every list screen needs one (e.g., "No issues match these filters" with a clear-filters action) — cheap to build, and its absence is one of the most obvious "student project" tells.
- **Loading states:** skeleton rows for tables, spinner for cards — never a blank white screen.
- **Error states:** a dismissible banner with the actual error message where safe to show, plus a retry action wired through React Query's refetch.

**How the UI visually demonstrates the research contribution:** reserve the accent color exclusively for algorithm output (scores, explanations, the evaluation charts) so that anywhere in the app a viewer sees that color, they know they're looking at something the ranking engine produced — turning a styling choice into a subtle, consistent signal of "this is the research, not just CRUD," without needing any extra screen or feature.

---

# PART 14 — Research vs. product vs. infrastructure features

**Product features** (a real team would use, no research value beyond being the surface for the algorithm): issue queue, filters/search, developer/team dashboards, assignment/override workflow, component management, notifications (if built).

**Research features** (needed to prove the hypothesis): feature extraction, expertise model, workload tracker, the pluggable `RankingStrategy` (random/accuracy-only/workload-aware), explanation generation, the evaluation harness, the λ-sweep runner, the Evaluation Dashboard.

**Infrastructure features** (required for the app to be technically complete, no research value): auth/JWT, RBAC, data import pipeline, Docker packaging, API docs, logging.

**Minimum combination for a strong project:** all of "research features" (non-negotiable — this is the entire contribution), the minimum slice of "infrastructure" to make it runnable and demoable end-to-end (auth, import, Docker), and just enough "product features" (issue queue, one working dashboard per role, the assignment workflow) to make the demo feel like a real tool rather than a script. Everything under Part 2's "D" and most of "C" can be cut without weakening the thesis at all.

---

# PART 15 — 8-week implementation plan

| Week | Backend | Frontend | Database | Algorithm/Research | Testing | Deliverable at week end |
|---|---|---|---|---|---|---|
| 1 | Project scaffold (Spring Boot, Maven, Docker Compose w/ Postgres), GitHub API client skeleton | React app scaffold (Vite), routing skeleton, login page UI | Design + create initial schema (user, developer, issue, component) via Flyway/Liquibase migrations | Start the GitHub data-collection script (also start planning feature-extraction approach) | Manual smoke test of scaffold | Runnable skeleton app, first migration applied, login page rendering |
| 2 | Spring Security + JWT implementation, `auth`/`user` modules complete, ingestion module (GitHub pull + CSV import) | Login flow wired to real API, ProtectedRoute, basic Dashboard shell | `assignment`, `issue_feature_vector` tables added | Finish importing 5,000–10,000 real historical issues | Unit tests for auth (JWT issuing/validation) | Working login, real historical data sitting in Postgres |
| 3 | `feature` module (TF-IDF vectorizer via OpenNLP/Lucene), `developer` module + `ExpertiseCalculator` | Issue Queue page with filters wired to real data | `developer_expertise` table populated by a batch job | Expertise model implemented and validated against a few known issues manually | Unit tests for TF-IDF vectorizer and expertise aggregation | Issue Queue showing real imported issues; expertise scores computable for any developer/issue pair |
| 4 | `workload` module (live tracking + scheduled snapshot job), `triage` module skeleton with `RankingStrategy` interface + `AccuracyOnlyStrategy` | Issue Detail page shell, workload mini-chart component | `workload_snapshot`, `assignment_recommendation` tables | Implement `AccuracyOnlyStrategy`, validate ranking output manually on sample issues | Unit tests for workload calculation | Ranked suggestions (accuracy-only) visible via API for any issue |
| 5 | `WorkloadAwareStrategy` (the full λ formula), `ExplanationBuilder`, `assignment` endpoints (accept/override) | Recommendation panel with explanation text on Issue Detail, assign/override buttons wired | — | Full workload-aware ranking implemented and sanity-checked | Unit tests for ranking formula edge cases (cold start, no candidates) | End-to-end flow: open an issue → see ranked+explained suggestions → assign it → workload updates |
| 6 | `evaluation` module: time-split harness, RandomStrategy, metrics calculators (accuracy@k, variance, Gini) | Team Lead Dashboard (workload distribution, overloaded/underutilized lists) | `evaluation_run`, `evaluation_result` tables | Run first full 3-way comparison (random vs. accuracy-only vs. workload-aware) on held-out data | Integration test for the full evaluation pipeline | First real evaluation numbers exist — this is the thesis's proof point starting to appear |
| 7 | λ-sweep runner, evaluation results API, Docker packaging finalized (multi-container compose) | Evaluation/Research Dashboard: accuracy bars, variance bars, λ-sweep curve, before/after histogram | — | Run the full λ sweep (0 to 1), generate the trade-off curve, interpret results | Full-stack manual QA pass across all screens/roles | Complete evaluation dashboard showing the real accuracy-vs-fairness curve |
| 8 | Bug fixing, edge-case handling (empty states, error handling), final polish | UI polish pass (empty/loading/error states, visual consistency), Developer Dashboard finished if not already | Final indexes/cleanup | Write up results, finalize the paper-relevant analysis and limitations | Regression pass over must-have flows | Final working demo build + written report/results |

---

# PART 16 — MVP definition by time available

**If I have only 5 weeks:** Auth + RBAC, real historical data imported, feature extraction, expertise model, workload tracker, and the `AccuracyOnlyStrategy` ranking with a bare-bones Issue Queue/Detail UI (no explanation polish, no evaluation dashboard yet — just an API you can hit with Swagger to prove ranking works). This alone is a working, if unpolished, expertise-only bug-triage system.

**If I have 6 weeks:** Add `WorkloadAwareStrategy` (the full λ formula), the accept/override assignment workflow, and basic explanation text. Now the actual research mechanism exists end-to-end, even if evaluation isn't automated yet.

**If I have 7 weeks:** Add the evaluation harness (time-split replay, accuracy@k, variance/Gini) and the Team Lead Dashboard. Now you have real numbers, even if the λ-sweep and dedicated Evaluation Dashboard UI aren't built — you could still present results as raw tables/exported charts.

**If I have the full 8 weeks:** Add the λ-sweep runner, the polished Evaluation/Research Dashboard with all four chart types, the Developer Dashboard, and UI polish (empty/loading/error states, visual consistency). This is the complete, demo-ready, paper-ready version described throughout this document.

This ordering is deliberate: at every checkpoint, what exists is a strictly smaller but still *coherent and demoable* version of the final system — never a pile of half-finished unrelated features.

---

# PART 17 — Demo scenario (10–15 minutes)

1. **(1 min)** Log in as Admin, show the imported dataset size and source (GitHub repo, X thousand historical issues).
2. **(1 min)** Log in as Team Lead, show the Issue Queue with a genuinely unassigned real issue.
3. **(2 min)** Open the issue — walk through the recommended developer panel: rank, scores, and the plain-language explanation, emphasizing that the numbers are computed live, not canned.
4. **(1 min)** Show the workload angle specifically: point out that the top-ranked developer isn't necessarily the single most "expert" one — explain why (they're overloaded), and show a runner-up who's a close second on expertise but has capacity.
5. **(1 min)** Accept the recommendation → show the workload dashboard updating in real time.
6. **(1 min)** Manually override a second issue instead, to show that path is also captured for evaluation.
7. **(1 min)** Switch to the Team Lead Dashboard — show the team workload distribution chart, flag an overloaded developer.
8. **(4–5 min, the core of the demo)** Open the Research/Evaluation Dashboard: show the three-way accuracy comparison (random vs. accuracy-only vs. workload-aware), the workload-variance comparison, and — the centerpiece — the λ-sweep trade-off curve, explicitly narrating: "as λ increases, workload variance drops by X%, while top-3 accuracy only drops by Y percentage points — this is the trade-off my research quantifies."
9. **(1 min)** Close with the before/after workload histogram as a visual, intuitive summary of the same result for a non-technical viewer.

This scenario is structured so the first 6–7 minutes establish credibility as a *working product*, and the last 5 minutes deliver the *research payload* — which is exactly the order an examiner or interviewer wants to see it in.

---

# PART 18 — Research experiment design

- **Dataset split:** strict time-based split — issues closed before date X (e.g., the earliest 70% of the imported timeframe) form the training/historical-signal set used to build expertise profiles; issues closed after date X form the held-out test set. This prevents leakage that a random split would introduce (a random split could let "future" fixes leak into a developer's expertise profile when evaluating an "earlier" issue).
- **Training procedure:** there's no traditional model training loop — the expertise model is aggregation-based (Part 6), computed once from the training-set issues only.
- **Testing procedure:** for each held-out issue, run all three strategies (random, accuracy-only, workload-aware) using only information that would have been available at that issue's creation time (i.e., workload state as of that moment — this requires replaying workload changes in time order during the offline harness, not just using today's live workload).
- **Preventing data leakage:** (1) time-based split as above; (2) when computing "current workload" for a historical test issue, only count issues that were open *at that point in simulated time*, not the developer's present-day workload; (3) use the *final* assignee (post any reassignment) as ground truth, per Part 6 point 12.
- **Evaluation metrics:** Top-1/3/5 accuracy (did the actual fixer appear in the top-k suggestions), workload standard deviation and Gini coefficient across developers over the test period, per strategy.
- **λ values to test:** a sweep from 0.0 to 1.0 in steps of 0.1 (11 runs) — fine enough to draw a smooth trade-off curve without being excessive.
- **Number of experiments:** 3 baseline strategies + 11 λ values for the workload-aware strategy = 14 total evaluation runs over the same held-out set — entirely feasible to script and run in minutes once the harness exists, since there's no heavy model training involved.
- **Expected graphs:** the accuracy@k bar comparison, the variance/Gini bar comparison, and the λ-sweep line chart (λ on x-axis, accuracy@3 and workload-variance as two lines) — this last one is your headline result.
- **Statistical analysis feasible in 8 weeks:** compute confidence intervals for accuracy@k via a simple bootstrap resample of the test set (a few hundred resamples, cheap to compute, no exotic statistics needed) so you can report "top-3 accuracy: 62% ± 3%" rather than a bare point estimate — this single addition meaningfully strengthens the paper without adding real engineering time.

---

# PART 19 — What NOT to build

- A full Jira/Linear clone (custom workflows, boards, sprints, custom fields) — irrelevant to the research question.
- Real-time collaborative editing (WebSockets/CRDTs) — no research or demo value here.
- A microservices architecture or Kubernetes — actively counterproductive for a solo 8-week build; a modular monolith is not just acceptable but *correct* at this scale.
- A custom deep-learning/embedding model — TF-IDF + cosine similarity is standard, defensible, and dramatically cheaper to build, tune, and explain.
- A mobile application — the web dashboard is sufficient and expected for this kind of internal tool.
- Multi-tenancy / multi-organization support — one team's data is enough to prove the hypothesis.
- A general-purpose notification/chat system — at most, simple email-on-assignment if time remains.
- A payment system — not applicable to this domain at all.
- Public self-registration with email verification — this is an internal tool; admin-created accounts are realistic and far simpler.
- A fully dynamic, admin-configurable permission-matrix UI — a handful of hardcoded `@PreAuthorize` checks achieve the same access control with a fraction of the work.
- "Forgot password" flow — skip it (see Part 4); note it as an intentional scope cut, not an oversight.
- Live GitHub webhook ingestion — batch import via API/CSV is sufficient and avoids a whole class of signature-verification/retry-handling complexity.

---

# PART 20 — Final recommended product (single definitive design)

1. **Final feature list:** everything in Part 2's sections A (10 must-have features) and B (3 research features) — 13 features total. Sections C/D are optional stretch goals only if weeks 1–7 finish early; section E is permanently out of scope.
2. **Final user roles:** Administrator, Team Lead, Developer — exactly as specified in Part 3, with role-based route gating plus a small set of `@PreAuthorize` permission checks on sensitive endpoints (import, evaluation-run, override).
3. **Final screens:** Login, role-adaptive Dashboard, Issue Queue, Issue Detail (with recommendation + explanation panel), Developer Dashboard, Team Lead Dashboard, Research/Evaluation Dashboard, Admin Import screen.
4. **Final database entities:** the 11 tables in Part 9 — `app_user`, `developer`, `component`, `issue`, `issue_feature_vector`, `developer_expertise`, `workload_snapshot`, `assignment_recommendation`, `assignment`, `evaluation_run`, `evaluation_result`.
5. **Final backend modules:** the 12-package structure in Part 10 (`auth`, `user`, `developer`, `issue`, `ingestion`, `feature`, `workload`, `triage`, `assignment`, `evaluation`, `analytics`, `common`), one modular Spring Boot monolith.
6. **Final frontend modules:** the React structure in Part 12 — API service layer, auth context, reusable component library, 7 pages, React Router + React Query, no Redux.
7. **Final REST APIs:** the full table in Part 11.
8. **Final algorithm:** the corrected formula in Part 6 — `finalScore = expertiseScore − λ × max(0, normalizedWorkload)`, with a candidate pool pre-filtered by minimum expertise or cold-start eligibility, expertise built from component match + text similarity + recency-weighted fix count, workload from live open-issue tracking normalized against team average.
9. **Final free/open-source stack:** the table in Part 7 — Spring Boot/Security/Data JPA, PostgreSQL, Apache OpenNLP + Lucene analyzer + Commons Math for the NLP/similarity pipeline (no Python, no paid APIs, no deep learning), React + Recharts + Tailwind + React Query, Docker Compose, springdoc-openapi, JUnit/Testcontainers.
10. **Final dataset strategy:** import 5,000–10,000 closed issues from 2–3 mid-size, actively-maintained GitHub repositories via the public REST API in Week 1–2, with Eclipse/Mozilla Bugzilla data as an optional secondary validation source if time permits.
11. **Final research experiment:** time-based train/test split, 3 baseline/proposed strategies compared, an 11-point λ sweep (0.0–1.0), metrics = Top-1/3/5 accuracy, workload standard deviation, Gini coefficient, with bootstrap confidence intervals on accuracy.
12. **Final 8-week roadmap:** exactly the table in Part 15 — by end of Week 6 you already have real evaluation numbers; Weeks 7–8 are about the full λ sweep, the dashboard that visualizes it, and polish.
13. **Final MVP:** the Week-5 milestone from Part 16 (auth, data, expertise, workload, accuracy-only ranking) is the true floor — everything past that is what separates a passing project from a strong one, not what separates a working project from a broken one.
14. **Final demo flow:** the 10–15 minute scenario in Part 17 — six minutes establishing it as a real working tool, five minutes delivering the quantified accuracy-vs-fairness trade-off, closing on the histogram as an intuitive visual summary.

This design satisfies the stated constraints directly: it is buildable end-to-end by one developer inside 8 weeks (every module maps to a concrete week in Part 15), it uses only free/open-source, Java-first technology (Part 7), it solves a real, named problem in a real domain (software engineering team operations), and it produces a specific, falsifiable, measurable research claim — the accuracy-vs-workload-fairness trade-off curve — rather than a vague "the system works."
