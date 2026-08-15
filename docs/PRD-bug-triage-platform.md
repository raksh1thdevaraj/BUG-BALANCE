# Product Requirements Document (PRD)
## Intelligent Bug Triage & Developer Workload Balancing Platform

| | |
|---|---|
| **Version** | 1.0 |
| **Status** | Draft — for capstone project planning |
| **Owner** | Solo developer / researcher |
| **Timeline** | 8 weeks |

---

## 1. Purpose

Software teams route incoming bugs/issues to developers manually or via simple rules. This is slow and, more importantly, systematically unfair: assignment tends to favor whoever is most visible rather than whoever has both the right expertise *and* the capacity to take on more work. This product is a decision-support tool that recommends the best developer for a new issue by combining historical expertise with current workload, explains *why* each recommendation was made, and — critically — measures whether factoring in workload actually improves fairness without meaningfully hurting assignment accuracy.

## 2. Problem statement

**For** engineering team leads **who** must assign incoming bug reports, **the** current process (manual judgment or keyword-based automation) **results in** inconsistent routing and overloaded high-performers, **unlike** the proposed system, **which** ranks candidate developers by a transparent, tunable combination of expertise and workload, and provides evidence — not just a claim — that this improves outcomes.

## 3. Goals & objectives

| Goal | Type | Success looks like |
|---|---|---|
| Recommend the right developer for a new issue | Product | Top-3 suggestion accuracy is competitive with an expertise-only baseline |
| Prevent overloading already-busy developers | Product | Measurable reduction in workload variance/Gini coefficient across the team |
| Make every recommendation explainable | Product | Every suggestion is accompanied by a plain-language, traceable explanation — no black-box scores |
| Quantify the accuracy/fairness trade-off | Research | A reproducible λ-sweep experiment producing an accuracy-vs-variance curve on real historical data |
| Ship a working, demoable full-stack system solo in 8 weeks | Delivery | All must-have features (Section 6) functional end-to-end by Week 8 |

## 4. Target users / personas

| Persona | Role in system | Primary need |
|---|---|---|
| **Amara, Engineering Manager** | Team Lead | Wants incoming bugs routed fast and fairly, without personally reading every report or accidentally burning out her best people |
| **Raj, Senior Developer** | Developer | Wants his current load respected — being the "go-to" person for one component shouldn't mean permanent overload |
| **Priya, New Hire** | Developer (cold start) | Has little history in the system yet; wants to be findable via declared skills rather than invisible until she's fixed dozens of bugs |
| **The Researcher (you)** | Admin | Needs to import real data, run controlled evaluation experiments, and produce defensible, reproducible metrics |

## 5. User stories

- As a Team Lead, I want to see a ranked list of recommended developers for an unassigned issue, so I can assign it quickly with confidence.
- As a Team Lead, I want to know *why* a developer was recommended, so I can trust or challenge the suggestion instead of blindly clicking accept.
- As a Team Lead, I want to override a recommendation and pick someone else, so the system doesn't force a decision I disagree with.
- As a Team Lead, I want to see my team's current workload distribution, so I can spot who's overloaded before it becomes a problem.
- As a Developer, I want to see my own workload and expertise profile, so I understand why I am or am not being suggested for certain issues.
- As a new Developer, I want to declare my skills manually, so I can be considered for relevant issues before I've built up a track record.
- As an Admin, I want to import real historical issue data from GitHub or a CSV export, so the expertise model has something real to learn from.
- As an Admin/Researcher, I want to run the same evaluation across multiple strategies and λ values, so I can compare accuracy and fairness on identical, held-out data.
- As any authenticated user, I want role-appropriate access only, so sensitive actions (import, evaluation, user management) stay restricted.

## 6. Feature scope (MoSCoW)

**Must have**
JWT auth + RBAC · issue ingestion (GitHub API + CSV) · feature extraction (TF-IDF) · developer expertise model · workload tracker · workload-aware ranking engine · explanation generation · assignment/override workflow · issue queue with filters · offline evaluation harness (accuracy@k, variance, Gini) · λ-sweep experiment runner · baseline comparison (random / accuracy-only / workload-aware)

**Should have**
Component/label management · self-declared developer skills (cold-start support) · full-text issue search

**Could have**
Email notification on assignment · "similar historical issues" panel · dark-mode polish

**Won't have (this release)**
Live GitHub webhook ingestion · deep-learning/embedding models · multi-repo/multi-tenant support · real-time collaborative editing · mobile app · Kubernetes/microservices · payment system · chat/notification infrastructure beyond simple email · public self-registration · forgot-password flow

## 7. Success metrics

**Product metrics**
- All must-have features functional and demoable end-to-end by Week 8
- A team lead can go from "unassigned issue" to "assigned with visible rationale" in under 3 clicks

**Research metrics** (the actual proof of the hypothesis)
- Top-1 / Top-3 / Top-5 assignment accuracy, workload-aware strategy vs. accuracy-only and random baselines
- Workload standard deviation / Gini coefficient reduction, workload-aware vs. baselines
- A complete λ-sweep (0.0–1.0) producing a plotted accuracy-vs-fairness trade-off curve, with bootstrap confidence intervals on accuracy

## 8. Assumptions & constraints

- Single developer, ~8 weeks, part-time-equivalent academic project effort.
- Free/open-source technology only — no paid APIs, no paid cloud, no proprietary datasets.
- Dataset is real but historical (GitHub issues / Bugzilla exports) — not a live production team, so "workload" during evaluation is reconstructed from historical timestamps, not observed live.
- Java-first stack (Spring Boot backend); no Python as the primary backend.
- Single-team scope; multi-team/multi-org is out of scope.

## 9. Release plan (milestones)

| Milestone | Week | Exit criteria |
|---|---|---|
| M1 — Skeleton + auth | 2 | Login works; real historical issues imported into Postgres |
| M2 — Expertise model | 3 | Expertise score computable for any developer/issue pair |
| M3 — Ranking (accuracy-only) | 4 | Ranked suggestions available via API |
| M4 — Ranking (workload-aware) + explanations | 5 | Full assign/override flow works end-to-end with visible explanations |
| M5 — First evaluation results | 6 | 3-way strategy comparison produces real numbers |
| M6 — Full λ-sweep + dashboards | 7 | Evaluation dashboard shows the complete trade-off curve |
| M7 — Final release | 8 | All must-haves polished; demo-ready |

## 10. Risks

| Risk | Impact | Mitigation |
|---|---|---|
| Historical dataset's "assignee" field is noisy (bot-assigned, reassignment chains) | Corrupts ground truth, weakens evaluation | Filter to human-plausible assignments; use final assignee post-reassignment as ground truth |
| Solo-developer time overrun on any single module | Delays downstream weeks | Section 6's Must/Should/Could split and Part 16 MVP staging (see design doc) give explicit fallback points |
| Cold-start developers (little history) get poor/no recommendations | Weakens product credibility in demo | Self-declared skills fallback (Should-have feature) |
| Evaluation harness introduces data leakage | Invalidates the entire research claim | Strict time-based train/test split, workload reconstructed in time order — see SRD §3.1 FR-EVAL requirements |

## 11. Stakeholders

Solo developer (owner, all roles), academic supervisor/evaluator (audience for research validity), hypothetical end users represented by the three personas above (used to validate UX decisions, not literal stakeholders in an academic context).
