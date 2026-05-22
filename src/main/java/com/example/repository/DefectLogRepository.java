package com.example.repository;

import com.example.model.Batch;
import com.example.model.DefectLog;
import com.example.model.DefectSeverity;
import com.example.model.DefectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DefectLogRepository extends JpaRepository<DefectLog, Long> {
    List<DefectLog> findByBatch(Batch batch);
    List<DefectLog> findBySeverity(DefectSeverity severity);
    List<DefectLog> findByStatus(DefectStatus status);
    List<DefectLog> findByBatchOrderByDateLoggedDesc(Batch batch);
}
