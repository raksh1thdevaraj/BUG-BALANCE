---
name: research-evaluation
description: Offline time-split replay evaluation harness, Top-k accuracy metrics, workload variance, Gini coefficient, and lambda-sweep trade-off curve.
---

# Research Evaluation Harness Skill

## Purpose
Governs the offline research evaluation methodology to ensure scientifically defensible, reproducible, and leak-free experimental validation of the workload-aware triage algorithm.

## Evaluation Methodology

### 1. Strict Time-Based Split (No Data Leakage)
- Split historical closed issues into training set (earliest 70%) and held-out test set (latest 30%) by closed timestamp.
- Training set builds developer historical expertise profiles.
- Test set issues are replayed in time order to simulate real-time issue arrival.

### 2. Time-Accurate Workload Simulation
- When evaluating a test issue at time $t$, reconstruct developer workload state as of time $t$ (counting only issues open at that historical moment), avoiding present-day workload leakage.
- Use final post-reassignment assignee as ground-truth target.

### 3. Evaluation Metrics
- **Top-1 / Top-3 / Top-5 Accuracy**: Percentage of test issues where the ground-truth assignee appeared in the top-k suggestions.
- **Workload Standard Deviation**: Standard deviation of open issue counts across all developers over the evaluation period.
- **Gini Coefficient**: Measure of workload distribution inequality ($0.0 = $ perfect equality, $1.0 = $ extreme inequality).

### 4. $\lambda$-Sweep Experiment Runner
- Execute 11-point sweep: $\lambda \in \{0.0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9, 1.0\}$.
- Plots the **Accuracy vs. Workload-Fairness Trade-Off Curve** on the Research Dashboard (`/evaluation`).
