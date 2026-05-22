package com.example.service;

import com.example.model.Batch;
import com.example.model.BatchStatus;
import com.example.repository.BatchRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BatchService {

    private final BatchRepository batchRepository;

    public BatchService(BatchRepository batchRepository) {
        this.batchRepository = batchRepository;
    }

    public List<Batch> findAll() {
        return batchRepository.findAll();
    }

    public List<Batch> search(String query) {
        if (query == null || query.isBlank()) {
            return batchRepository.findAll();
        }
        return batchRepository.findByBatchNumberContainingIgnoreCase(query);
    }

    public Optional<Batch> findById(Long id) {
        return batchRepository.findById(id);
    }

    public Batch save(Batch batch) {
        return batchRepository.save(batch);
    }

    public List<Batch> findPendingInspection() {
        List<Batch> result = new ArrayList<>();
        result.addAll(batchRepository.findByStatus(BatchStatus.PENDING_INSPECTION));
        result.addAll(batchRepository.findByStatus(BatchStatus.IN_INSPECTION));
        return result;
    }
}
