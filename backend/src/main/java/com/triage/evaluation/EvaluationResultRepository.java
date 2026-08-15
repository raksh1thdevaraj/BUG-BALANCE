package com.triage.evaluation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EvaluationResultRepository extends JpaRepository<EvaluationResult, Long> {
    Optional<EvaluationResult> findByEvaluationRunId(Long evaluationRunId);
    List<EvaluationResult> findAllByOrderByEvaluationRun_RunAtDesc();
}
