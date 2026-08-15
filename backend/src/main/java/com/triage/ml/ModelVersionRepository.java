package com.triage.ml;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ModelVersionRepository extends JpaRepository<ModelVersion, Long> {
    List<ModelVersion> findAllByOrderByTrainedAtDesc();
    Optional<ModelVersion> findFirstByIsActiveTrueOrderByTrainedAtDesc();
}
