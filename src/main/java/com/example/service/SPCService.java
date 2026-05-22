package com.example.service;

import com.example.model.Batch;
import com.example.model.InspectionChecklistItem;
import com.example.model.ItemType;
import com.example.model.StatisticalDataPoint;
import com.example.repository.BatchRepository;
import com.example.repository.InspectionChecklistItemRepository;
import com.example.repository.StatisticalDataPointRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SPCService {

    private final StatisticalDataPointRepository dataPointRepository;
    private final BatchRepository batchRepository;
    private final InspectionChecklistItemRepository checklistItemRepository;

    public SPCService(StatisticalDataPointRepository dataPointRepository,
                      BatchRepository batchRepository,
                      InspectionChecklistItemRepository checklistItemRepository) {
        this.dataPointRepository = dataPointRepository;
        this.batchRepository = batchRepository;
        this.checklistItemRepository = checklistItemRepository;
    }

    public List<StatisticalDataPoint> findDataPoints(String productCode, String itemName) {
        List<Batch> batches = batchRepository.findByProductCode(productCode);
        return batches.stream()
                .flatMap(batch -> {
                    List<InspectionChecklistItem> items = checklistItemRepository.findByBatch(batch);
                    return items.stream()
                            .filter(item -> itemName.equals(item.getItemName())
                                    && item.getItemType() == ItemType.MEASUREMENT
                                    && item.getMeasuredValue() != null)
                            .flatMap(item -> dataPointRepository.findByChecklistItem(item).stream());
                })
                .sorted((a, b) -> {
                    if (a.getDateRecorded() == null) return -1;
                    if (b.getDateRecorded() == null) return 1;
                    return a.getDateRecorded().compareTo(b.getDateRecorded());
                })
                .collect(Collectors.toList());
    }

    public double calculateMean(List<StatisticalDataPoint> points) {
        if (points == null || points.isEmpty()) return 0.0;
        return points.stream()
                .mapToDouble(StatisticalDataPoint::getMeasurementValue)
                .average()
                .orElse(0.0);
    }

    public double calculateStdDev(List<StatisticalDataPoint> points) {
        if (points == null || points.size() < 2) return 0.0;
        double mean = calculateMean(points);
        double variance = points.stream()
                .mapToDouble(p -> Math.pow(p.getMeasurementValue() - mean, 2))
                .average()
                .orElse(0.0);
        return Math.sqrt(variance);
    }

    public List<String> getProductCodes() {
        return batchRepository.findAll().stream()
                .map(Batch::getProductCode)
                .filter(code -> code != null && !code.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public List<InspectionChecklistItem> getChecklistItems(String productCode) {
        List<Batch> batches = batchRepository.findByProductCode(productCode);
        return batches.stream()
                .flatMap(batch -> checklistItemRepository.findByBatch(batch).stream())
                .filter(item -> item.getItemType() == ItemType.MEASUREMENT)
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(
                                InspectionChecklistItem::getItemName,
                                item -> item,
                                (a, b) -> a
                        ),
                        map -> List.copyOf(map.values())
                ));
    }
}
