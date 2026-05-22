package com.example.service;

import com.example.model.SupplierNonConformanceReport;
import com.example.repository.NCRRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class NCRService {

    private final NCRRepository ncrRepository;

    public NCRService(NCRRepository ncrRepository) {
        this.ncrRepository = ncrRepository;
    }

    public SupplierNonConformanceReport save(SupplierNonConformanceReport report) {
        return ncrRepository.save(report);
    }

    public List<SupplierNonConformanceReport> findAll() {
        return ncrRepository.findAll();
    }

    public Optional<SupplierNonConformanceReport> findById(Long id) {
        return ncrRepository.findById(id);
    }

    public String generateReportNumber() {
        return "NCR-" + System.currentTimeMillis();
    }
}
