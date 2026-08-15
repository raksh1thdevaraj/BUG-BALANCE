---
name: bug-triage-algorithm
description: Feature extraction, developer expertise calculation, workload tracking, and workload-aware ranking algorithm.
---

# Core Bug Triage & Workload Balancing Algorithm Skill

## Purpose
Specifies the mathematical models, text processing, expertise scoring, workload normalization, and ranking logic for developer issue assignment.

## Core Formula

$$finalScore(dev, issue, \lambda) = expertiseScore(dev, issue) - \lambda \times \max(0, normalizedWorkload(dev))$$

### 1. Feature Extraction (TF-IDF Vectorization)
- Use Apache Lucene `StandardAnalyzer` for tokenization, lowercasing, and stop-word filtering over combined title and description text.
- Compute TF-IDF term weights: $TF \times IDF$.
- Compute Cosine Similarity between new issue vector $\vec{v}_{issue}$ and developer historical centroid vector $\vec{v}_{dev}$.

### 2. Expertise Calculation
- $expertiseScore(dev, issue) = w_1 \cdot componentMatchScore + w_2 \cdot textSimilarityScore + w_3 \cdot recencyWeightedFixCount$
- Default weights: $w_1 = 0.4$, $w_2 = 0.4$, $w_3 = 0.2$.
- Recency weighting uses exponential decay over days since fix.

### 3. Workload Normalization
- $normalizedWorkload(dev) = \frac{devOpenIssues - teamAverageOpenIssues}{teamAverageOpenIssues}$
- Clipped to sane range $[-1.0, 2.0]$ to prevent extreme outlier dominance.
- Penalty applies ONLY to developers with above-average load via $\max(0, normalizedWorkload)$.

### 4. Ranking Strategies (`RankingStrategy` interface)
- `RandomStrategy`: Random candidate selection (baseline).
- `AccuracyOnlyStrategy`: Pure expertise ranking ($\lambda = 0.0$).
- `WorkloadAwareStrategy`: Expertise score minus $\lambda \times$ workload penalty.

### 5. Explanation Generation (`ExplanationBuilder`)
- Pure function decomposing final score into plain-language sentences:
  *"Ranked #1 — Expertise score 0.78 (fixed 12 issues in component, high text similarity). Workload penalty: 0.07 (currently 2 open issues, 30% below team average). Final score: 0.71."*
