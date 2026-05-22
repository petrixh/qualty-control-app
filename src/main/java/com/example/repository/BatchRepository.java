package com.example.repository;

import com.example.model.Batch;
import com.example.model.BatchStatus;
import com.example.model.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BatchRepository extends JpaRepository<Batch, Long> {
    List<Batch> findByProductCode(String productCode);
    List<Batch> findByStatus(BatchStatus status);
    List<Batch> findBySupplier(Supplier supplier);
    List<Batch> findByBatchNumberContainingIgnoreCase(String batchNumber);
}
