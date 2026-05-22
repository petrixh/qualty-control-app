package com.example.repository;

import com.example.model.Batch;
import com.example.model.InspectionChecklistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionChecklistItemRepository extends JpaRepository<InspectionChecklistItem, Long> {
    List<InspectionChecklistItem> findByBatch(Batch batch);
    List<InspectionChecklistItem> findByBatchAndPassedFalse(Batch batch);
    List<InspectionChecklistItem> findByBatchOrderBySequenceAsc(Batch batch);
}
