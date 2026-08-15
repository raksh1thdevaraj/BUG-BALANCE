package com.triage.workload;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkloadSnapshotRepository extends JpaRepository<WorkloadSnapshot, Long> {
    List<WorkloadSnapshot> findByDeveloperIdOrderByCapturedAtDesc(Long developerId);
    Optional<WorkloadSnapshot> findFirstByDeveloperIdOrderByCapturedAtDesc(Long developerId);
}
