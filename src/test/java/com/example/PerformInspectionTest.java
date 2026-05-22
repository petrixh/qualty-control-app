package com.example;

import com.example.model.*;
import com.example.repository.BatchRepository;
import com.example.repository.InspectionChecklistItemRepository;
import com.example.service.BatchService;
import com.example.service.InspectionService;
import com.example.ui.views.InspectionFormView;
import com.example.ui.views.InspectionListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class PerformInspectionTest extends SpringBrowserlessTest {

    @Autowired BatchService batchService;
    @Autowired InspectionService inspectionService;
    @Autowired InspectionChecklistItemRepository itemRepository;
    @Autowired BatchRepository batchRepository;

    // --- UC-001 Acceptance Criteria: UI Tests ---

    @Test
    @WithMockUser
    void inspectionListShowsBatchesAwaitingInspection() {
        navigate(InspectionListView.class);
        Grid<?> grid = $(Grid.class).single();
        assertTrue(test(grid).size() >= 1, "Pending inspection list should have at least one batch");
    }

    @Test
    @WithMockUser
    void inspectionListColumnsDisplayCorrectData() {
        navigate(InspectionListView.class);
        Grid<?> grid = $(Grid.class).single();
        // BATCH-002 is pending (BATCH-001 was submitted during init, but BATCH-002 remains)
        assertTrue(test(grid).size() >= 1);
        String batchNum = test(grid).getCellText(0, 0);
        assertNotNull(batchNum);
        assertFalse(batchNum.isBlank());
    }

    @Test
    @WithMockUser
    void inspectionFormDisplaysChecklistItemsForPendingBatch() {
        List<Batch> pending = batchService.findPendingInspection();
        assertFalse(pending.isEmpty(), "There should be pending batches");
        Long batchId = pending.get(0).getBatchId();

        navigate(InspectionFormView.class, Collections.singletonMap("batchId", String.valueOf(batchId)));

        // Inspector name field must be present
        TextField inspectorField = $(TextField.class)
                .withPropertyValue(TextField::getLabel, "Inspector Name")
                .single();
        assertNotNull(inspectorField);
        // At least one measurement or pass/fail input must be present
        assertTrue($(NumberField.class).exists() || $(Select.class).exists(),
                "Checklist items should render as measurement or pass/fail inputs");
    }

    @Test
    @WithMockUser
    void inspectionFormValidatesInspectorNameRequired() {
        List<Batch> pending = batchService.findPendingInspection();
        assertFalse(pending.isEmpty());
        Long batchId = pending.get(0).getBatchId();
        navigate(InspectionFormView.class, Collections.singletonMap("batchId", String.valueOf(batchId)));

        TextField inspectorField = $(TextField.class)
                .withPropertyValue(TextField::getLabel, "Inspector Name")
                .single();
        // Inspector field should be required
        assertTrue(inspectorField.isRequired(), "Inspector name should be required");
    }

    // --- UC-001 Business Rules: Service Tests ---

    @Test
    @Transactional
    void submitInspection_measurementWithinTolerance_batchSetToPassed() {
        Batch batch = createTestBatch("TEST-BR-001");
        InspectionChecklistItem item = createMeasurementItem(batch, 9.5, 10.5);
        item.setMeasuredValue(10.0);
        itemRepository.save(item);

        inspectionService.submitInspection(batch.getBatchId(), "Test Inspector");

        assertEquals(BatchStatus.PASSED, batchRepository.findById(batch.getBatchId()).orElseThrow().getStatus());
    }

    @Test
    @Transactional
    void submitInspection_measurementOutOfTolerance_batchSetToFailed() {
        Batch batch = createTestBatch("TEST-BR-002");
        InspectionChecklistItem item = createMeasurementItem(batch, 9.5, 10.5);
        item.setMeasuredValue(12.0); // out of tolerance
        itemRepository.save(item);

        inspectionService.submitInspection(batch.getBatchId(), "Test Inspector");

        assertEquals(BatchStatus.FAILED, batchRepository.findById(batch.getBatchId()).orElseThrow().getStatus());
    }

    @Test
    @Transactional
    void submitInspection_passFailItemFailed_batchSetToFailed() {
        Batch batch = createTestBatch("TEST-BR-003");
        InspectionChecklistItem item = new InspectionChecklistItem();
        item.setBatch(batch);
        item.setSequence(1);
        item.setItemName("Visual Check");
        item.setItemType(ItemType.PASS_FAIL);
        item.setPassed(false);
        itemRepository.save(item);

        inspectionService.submitInspection(batch.getBatchId(), "Test Inspector");

        assertEquals(BatchStatus.FAILED, batchRepository.findById(batch.getBatchId()).orElseThrow().getStatus());
    }

    @Test
    @Transactional
    void submitInspection_recordsInspectorNameAndTimestamp() {
        Batch batch = createTestBatch("TEST-BR-004");
        InspectionChecklistItem item = createMeasurementItem(batch, 9.5, 10.5);
        item.setMeasuredValue(10.0);
        itemRepository.save(item);

        inspectionService.submitInspection(batch.getBatchId(), "Jane Inspector");

        List<InspectionChecklistItem> items = inspectionService.findByBatch(batch.getBatchId());
        assertTrue(items.stream().allMatch(i -> "Jane Inspector".equals(i.getInspectedBy())),
                "All items should record the inspector name");
        assertTrue(items.stream().allMatch(i -> i.getInspectedAt() != null),
                "All items should record inspection timestamp");
    }

    @Test
    @Transactional
    void submitInspection_allItemsPassed_batchSetToPassed() {
        Batch batch = createTestBatch("TEST-BR-005");
        InspectionChecklistItem m = createMeasurementItem(batch, 5.0, 15.0);
        m.setMeasuredValue(10.0);
        itemRepository.save(m);
        InspectionChecklistItem pf = new InspectionChecklistItem();
        pf.setBatch(batch); pf.setSequence(2); pf.setItemName("Visual"); pf.setItemType(ItemType.PASS_FAIL);
        pf.setPassed(true);
        itemRepository.save(pf);

        inspectionService.submitInspection(batch.getBatchId(), "Inspector");

        assertEquals(BatchStatus.PASSED, batchRepository.findById(batch.getBatchId()).orElseThrow().getStatus());
    }

    private Batch createTestBatch(String batchNumber) {
        Batch batch = new Batch();
        batch.setBatchNumber(batchNumber);
        batch.setProductCode("TEST-PROD");
        batch.setProductName("Test Product");
        batch.setStatus(BatchStatus.PENDING_INSPECTION);
        batch.setQuantity(100);
        batch.setManufacturingDate(LocalDate.now());
        return batchRepository.save(batch);
    }

    private InspectionChecklistItem createMeasurementItem(Batch batch, double min, double max) {
        InspectionChecklistItem item = new InspectionChecklistItem();
        item.setBatch(batch);
        item.setSequence(1);
        item.setItemName("Test Measurement");
        item.setItemType(ItemType.MEASUREMENT);
        item.setSpecification("Test spec");
        item.setToleranceMin(min);
        item.setToleranceMax(max);
        return itemRepository.save(item);
    }
}
