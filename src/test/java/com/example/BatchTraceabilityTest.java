package com.example;

import com.example.model.Batch;
import com.example.model.BatchStatus;
import com.example.service.BatchService;
import com.example.ui.views.BatchDetailView;
import com.example.ui.views.BatchListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class BatchTraceabilityTest extends SpringBrowserlessTest {

    @Autowired BatchService batchService;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void batchListDisplaysAllBatches() {
        navigate(BatchListView.class);
        Grid<?> grid = $(Grid.class).single();
        int total = test(grid).size();
        assertEquals(batchService.findAll().size(), total, "Grid should show all batches");
    }

    @Test
    @WithMockUser
    void batchListHasSearchField() {
        navigate(BatchListView.class);
        assertTrue($(TextField.class).exists(), "Search field should be present");
    }

    @Test
    @WithMockUser
    void batchDetailShowsBatchInformation() {
        List<Batch> batches = batchService.findAll();
        Batch passed = batches.stream()
                .filter(b -> b.getStatus() == BatchStatus.PASSED)
                .findFirst().orElseThrow();

        navigate(BatchDetailView.class, Collections.singletonMap("batchId", String.valueOf(passed.getBatchId())));

        // Batch number should be displayed
        assertTrue($view(com.vaadin.flow.component.html.Span.class)
                .withTextContaining(passed.getBatchNumber()).exists()
                || $view(com.vaadin.flow.component.html.Paragraph.class)
                .withTextContaining(passed.getBatchNumber()).exists()
                || $view(com.vaadin.flow.component.html.H2.class)
                .withTextContaining(passed.getBatchNumber()).exists(),
                "Batch number should be displayed in detail view");
    }

    // --- Business Rules: Service Tests ---

    @Test
    void searchByBatchNumber_findsMatchingBatch() {
        List<Batch> results = batchService.search("BATCH-001");
        assertTrue(results.stream().anyMatch(b -> "BATCH-001".equals(b.getBatchNumber())),
                "Search should find BATCH-001");
    }

    @Test
    void searchByPartialNumber_returnsMatchingBatches() {
        List<Batch> results = batchService.search("BATCH-00");
        assertFalse(results.isEmpty(), "Partial search should return results");
    }

    @Test
    void searchWithEmptyQuery_returnsAllBatches() {
        int total = batchService.findAll().size();
        List<Batch> results = batchService.search("");
        assertEquals(total, results.size(), "Empty search should return all batches");
    }

    @Test
    void findPendingInspection_returnsOnlyPendingAndInInspectionBatches() {
        List<Batch> pending = batchService.findPendingInspection();
        assertTrue(pending.stream().allMatch(b ->
                b.getStatus() == BatchStatus.PENDING_INSPECTION ||
                b.getStatus() == BatchStatus.IN_INSPECTION),
                "findPendingInspection should only return PENDING_INSPECTION or IN_INSPECTION batches");
    }

    @Test
    void findPendingInspection_doesNotIncludePassedOrCertifiedBatches() {
        List<Batch> pending = batchService.findPendingInspection();
        assertTrue(pending.stream().noneMatch(b ->
                b.getStatus() == BatchStatus.PASSED ||
                b.getStatus() == BatchStatus.CERTIFIED ||
                b.getStatus() == BatchStatus.FAILED),
                "Pending inspection list should not include PASSED, FAILED, or CERTIFIED batches");
    }

    @Test
    void batchDetail_includesSupplierInformation() {
        List<Batch> batches = batchService.findAll();
        Batch withSupplier = batches.stream()
                .filter(b -> b.getSupplier() != null)
                .findFirst().orElseThrow();
        assertNotNull(withSupplier.getSupplier().getSupplierName());
        assertNotNull(withSupplier.getSupplier().getContactPerson());
    }

    @Test
    void batchStatusReflectsQualityOutcome() {
        List<Batch> all = batchService.findAll();
        assertTrue(all.stream().anyMatch(b -> b.getStatus() == BatchStatus.PASSED), "Should have PASSED batches");
        assertTrue(all.stream().anyMatch(b -> b.getStatus() == BatchStatus.FAILED), "Should have FAILED batches");
        assertTrue(all.stream().anyMatch(b -> b.getStatus() == BatchStatus.CERTIFIED), "Should have CERTIFIED batches");
    }
}
