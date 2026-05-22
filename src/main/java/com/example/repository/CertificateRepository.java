package com.example.repository;

import com.example.model.Batch;
import com.example.model.CertificateOfAnalysis;
import com.example.model.CertificateStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CertificateRepository extends JpaRepository<CertificateOfAnalysis, Long> {
    List<CertificateOfAnalysis> findByBatch(Batch batch);
    List<CertificateOfAnalysis> findByStatus(CertificateStatus status);
}
