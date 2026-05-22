package com.example.repository;

import com.example.model.Batch;
import com.example.model.InspectionChecklistItem;
import com.example.model.StatisticalDataPoint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatisticalDataPointRepository extends JpaRepository<StatisticalDataPoint, Long> {
    List<StatisticalDataPoint> findByBatch(Batch batch);
    List<StatisticalDataPoint> findByChecklistItem(InspectionChecklistItem checklistItem);
    List<StatisticalDataPoint> findByChecklistItemOrderByDateRecordedAsc(InspectionChecklistItem checklistItem);
}
