package com.example.service;

import com.example.model.*;
import com.example.repository.BatchRepository;
import com.example.repository.InspectionChecklistItemRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InspectionService {

    private final InspectionChecklistItemRepository itemRepository;
    private final BatchRepository batchRepository;

    public InspectionService(InspectionChecklistItemRepository itemRepository,
                             BatchRepository batchRepository) {
        this.itemRepository = itemRepository;
        this.batchRepository = batchRepository;
    }

    public List<InspectionChecklistItem> findItemsForBatch(Long batchId) {
        return batchRepository.findById(batchId)
                .map(batch -> itemRepository.findByBatchOrderBySequenceAsc(batch))
                .orElse(List.of());
    }

    public InspectionChecklistItem save(InspectionChecklistItem item) {
        return itemRepository.save(item);
    }

    public List<InspectionChecklistItem> findByBatch(Long batchId) {
        return batchRepository.findById(batchId)
                .map(batch -> itemRepository.findByBatchOrderBySequenceAsc(batch))
                .orElse(List.of());
    }

    public void submitInspection(Long batchId, String inspectorName) {
        batchRepository.findById(batchId).ifPresent(batch -> {
            List<InspectionChecklistItem> items = itemRepository.findByBatch(batch);
            boolean anyFailed = false;

            for (InspectionChecklistItem item : items) {
                item.setInspectedBy(inspectorName);
                item.setInspectedAt(LocalDateTime.now());

                if (item.getItemType() == ItemType.MEASUREMENT && item.getMeasuredValue() != null) {
                    boolean withinTolerance = true;
                    if (item.getToleranceMin() != null && item.getMeasuredValue() < item.getToleranceMin()) {
                        withinTolerance = false;
                    }
                    if (item.getToleranceMax() != null && item.getMeasuredValue() > item.getToleranceMax()) {
                        withinTolerance = false;
                    }
                    item.setPassed(withinTolerance);
                    if (!withinTolerance) anyFailed = true;
                } else if (item.getItemType() == ItemType.PASS_FAIL) {
                    if (Boolean.FALSE.equals(item.getPassed())) {
                        anyFailed = true;
                    }
                }
                itemRepository.save(item);
            }

            batch.setStatus(anyFailed ? BatchStatus.FAILED : BatchStatus.PASSED);
            batchRepository.save(batch);
        });
    }
}
