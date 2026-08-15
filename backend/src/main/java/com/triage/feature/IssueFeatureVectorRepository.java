package com.triage.feature;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IssueFeatureVectorRepository extends JpaRepository<IssueFeatureVector, Long> {
    Optional<IssueFeatureVector> findByIssueId(Long issueId);
}
