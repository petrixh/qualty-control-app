package com.example.repository;

import com.example.model.NCRStatus;
import com.example.model.Supplier;
import com.example.model.SupplierNonConformanceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NCRRepository extends JpaRepository<SupplierNonConformanceReport, Long> {
    List<SupplierNonConformanceReport> findByStatus(NCRStatus status);
    List<SupplierNonConformanceReport> findBySupplier(Supplier supplier);
}
