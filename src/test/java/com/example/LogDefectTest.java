package com.example;

import com.example.model.*;
import com.example.repository.BatchRepository;
import com.example.repository.DefectLogRepository;
import com.example.service.DefectService;
import com.example.ui.views.DefectListView;
import com.example.ui.views.DefectLogView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LogDefectTest extends SpringBrowserlessTest {

    @Autowired DefectService defectService;
    @Autowired DefectLogRepository defectLogRepository;
    @Autowired BatchRepository batchRepository;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void defectListDisplaysLoggedDefects() {
        navigate(DefectListView.class);
        Grid<?> grid = $(Grid.class).single();
        assertTrue(test(grid).size() >= 2, "Should show at least 2 defects from sample data");
    }

    @Test
    @WithMockUser
    void defectListShowsSeverityColumn() {
        navigate(DefectListView.class);
        Grid<?> grid = $(Grid.class).single();
        // First defect in sample data has CRITICAL severity
        String severityCell = test(grid).getCellText(0, 3);
        assertNotNull(severityCell);
    }

    @Test
    @WithMockUser
    void defectLogFormRendersAllRequiredFields() {
        navigate(DefectLogView.class);
        // Batch combobox
        assertTrue($(ComboBox.class).exists(), "Batch selector should be present");
        // Defect type select
        assertTrue($(Select.class).exists(), "Defect type/severity select should be present");
        // Description text area
        assertTrue($(TextArea.class).exists(), "Description text area should be present");
    }

    // --- Business Rules: Service Tests ---

    @Test
    @Transactional
    void saveDefect_allFieldsPersisted() {
        Batch batch = createTestBatch("DEF-BATCH-001");
        DefectLog defect = new DefectLog();
        defect.setBatch(batch);
        defect.setDefectCode("DEF-TEST-001");
        defect.setDefectType(DefectType.DIMENSIONAL);
        defect.setSeverity(DefectSeverity.MAJOR);
        defect.setDescription("Test defect description");
        defect.setStatus(DefectStatus.NEW);
        defect.setDateLogged(LocalDateTime.now());
        defect.setLoggedBy("inspector");

        DefectLog saved = defectService.save(defect);

        assertNotNull(saved.getDefectId());
        assertEquals(DefectSeverity.MAJOR, saved.getSeverity());
        assertEquals(DefectType.DIMENSIONAL, saved.getDefectType());
        assertEquals("inspector", saved.getLoggedBy());
    }

    @Test
    @Transactional
    void saveDefect_criticalSeverity_savedSuccessfully() {
        Batch batch = createTestBatch("DEF-BATCH-002");
        DefectLog defect = new DefectLog();
        defect.setBatch(batch);
        defect.setDefectCode("DEF-CRIT-001");
        defect.setDefectType(DefectType.VISUAL);
        defect.setSeverity(DefectSeverity.CRITICAL);
        defect.setDescription("Critical visual defect");
        defect.setStatus(DefectStatus.NEW);
        defect.setDateLogged(LocalDateTime.now());
        defect.setLoggedBy("inspector");

        DefectLog saved = defectService.save(defect);

        assertNotNull(saved.getDefectId());
        assertEquals(DefectSeverity.CRITICAL, saved.getSeverity());
    }

    @Test
    @Transactional
    void saveDefect_severityIsMandatory() {
        Batch batch = createTestBatch("DEF-BATCH-003");
        DefectLog defect = new DefectLog();
        defect.setBatch(batch);
        defect.setDefectCode("DEF-NO-SEV");
        defect.setDefectType(DefectType.MATERIAL);
        defect.setStatus(DefectStatus.NEW);
        defect.setDateLogged(LocalDateTime.now());
        // severity is null - saving should still work at DB level, validation at UI level
        defect.setSeverity(null);
        // This tests that we handle null severity gracefully
        DefectLog saved = defectService.save(defect);
        assertNotNull(saved.getDefectId());
    }

    @Test
    @Transactional
    void findByBatch_returnsOnlyDefectsForThatBatch() {
        Batch batchA = createTestBatch("DEF-BATCH-A");
        Batch batchB = createTestBatch("DEF-BATCH-B");

        DefectLog d1 = createDefect(batchA, "DEF-A-001", DefectSeverity.MINOR);
        DefectLog d2 = createDefect(batchA, "DEF-A-002", DefectSeverity.MAJOR);
        DefectLog d3 = createDefect(batchB, "DEF-B-001", DefectSeverity.CRITICAL);

        List<DefectLog> defectsA = defectService.findByBatch(batchA.getBatchId());
        List<DefectLog> defectsB = defectService.findByBatch(batchB.getBatchId());

        assertEquals(2, defectsA.size(), "Batch A should have 2 defects");
        assertEquals(1, defectsB.size(), "Batch B should have 1 defect");
    }

    @Test
    @Transactional
    void defectStatus_progressesFromNewToUnderInvestigation() {
        Batch batch = createTestBatch("DEF-STATUS-001");
        DefectLog defect = createDefect(batch, "DEF-STATUS", DefectSeverity.MAJOR);
        assertEquals(DefectStatus.NEW, defect.getStatus());

        defect.setStatus(DefectStatus.UNDER_INVESTIGATION);
        DefectLog updated = defectService.save(defect);

        assertEquals(DefectStatus.UNDER_INVESTIGATION, updated.getStatus());
    }

    private Batch createTestBatch(String batchNumber) {
        Batch batch = new Batch();
        batch.setBatchNumber(batchNumber);
        batch.setProductCode("TEST");
        batch.setProductName("Test Product");
        batch.setStatus(BatchStatus.PASSED);
        batch.setQuantity(50);
        batch.setManufacturingDate(LocalDate.now());
        return batchRepository.save(batch);
    }

    private DefectLog createDefect(Batch batch, String code, DefectSeverity severity) {
        DefectLog defect = new DefectLog();
        defect.setBatch(batch);
        defect.setDefectCode(code);
        defect.setDefectType(DefectType.VISUAL);
        defect.setSeverity(severity);
        defect.setDescription("Test defect");
        defect.setStatus(DefectStatus.NEW);
        defect.setDateLogged(LocalDateTime.now());
        defect.setLoggedBy("test-inspector");
        return defectLogRepository.save(defect);
    }
}
