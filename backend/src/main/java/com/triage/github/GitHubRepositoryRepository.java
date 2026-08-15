package com.triage.github;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface GitHubRepositoryRepository extends JpaRepository<GitHubRepository, Long> {
    Optional<GitHubRepository> findByFullName(String fullName);
    Optional<GitHubRepository> findByOwnerAndName(String owner, String name);
    List<GitHubRepository> findAllByOrderByCreatedAtDesc();
}
