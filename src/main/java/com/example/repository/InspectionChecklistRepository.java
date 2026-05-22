package com.example.repository;

import com.example.model.InspectionChecklist;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionChecklistRepository extends JpaRepository<InspectionChecklist, Long> {
    List<InspectionChecklist> findByProductCode(String productCode);
}
