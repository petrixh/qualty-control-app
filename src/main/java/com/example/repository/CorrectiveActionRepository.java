package com.example.repository;

import com.example.model.ActionStatus;
import com.example.model.CorrectiveAction;
import com.example.model.SupplierNonConformanceReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {
    List<CorrectiveAction> findByReport(SupplierNonConformanceReport report);
    List<CorrectiveAction> findByStatus(ActionStatus status);
    List<CorrectiveAction> findByAssignedTo(String assignedTo);
}
