package com.triage.dataset;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DatasetRecordRepository extends JpaRepository<DatasetRecord, Long> {
    List<DatasetRecord> findByDatasetId(Long datasetId);
    List<DatasetRecord> findByDatasetIdAndIsValidTrue(Long datasetId);
}
