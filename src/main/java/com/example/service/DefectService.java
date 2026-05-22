package com.example.service;

import com.example.model.Batch;
import com.example.model.DefectLog;
import com.example.model.DefectSeverity;
import com.example.repository.BatchRepository;
import com.example.repository.DefectLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DefectService {

    private static final Logger log = LoggerFactory.getLogger(DefectService.class);

    private final DefectLogRepository defectLogRepository;
    private final BatchRepository batchRepository;

    public DefectService(DefectLogRepository defectLogRepository, BatchRepository batchRepository) {
        this.defectLogRepository = defectLogRepository;
        this.batchRepository = batchRepository;
    }

    public DefectLog save(DefectLog defect) {
        DefectLog saved = defectLogRepository.save(defect);
        if (DefectSeverity.CRITICAL.equals(saved.getSeverity())) {
            notifyCritical(saved);
        }
        return saved;
    }

    public List<DefectLog> findAll() {
        return defectLogRepository.findAll();
    }

    public List<DefectLog> findByBatch(Long batchId) {
        return batchRepository.findById(batchId)
                .map(defectLogRepository::findByBatch)
                .orElse(List.of());
    }

    public Optional<DefectLog> findById(Long id) {
        return defectLogRepository.findById(id);
    }

    public void notifyCritical(DefectLog defect) {
        log.warn("CRITICAL DEFECT LOGGED: {} - Batch: {} - {}",
                defect.getDefectCode(),
                defect.getBatch() != null ? defect.getBatch().getBatchNumber() : "N/A",
                defect.getDescription());
    }
}
