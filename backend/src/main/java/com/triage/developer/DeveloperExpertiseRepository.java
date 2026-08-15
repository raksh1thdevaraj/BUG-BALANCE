package com.triage.developer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperExpertiseRepository extends JpaRepository<DeveloperExpertise, Long> {
    List<DeveloperExpertise> findByDeveloperId(Long developerId);
    Optional<DeveloperExpertise> findByDeveloperIdAndComponentId(Long developerId, Long componentId);
    List<DeveloperExpertise> findByComponentId(Long componentId);
}
