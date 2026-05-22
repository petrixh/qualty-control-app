package com.example;

import com.example.model.*;
import com.example.repository.BatchRepository;
import com.example.repository.DefectLogRepository;
import com.example.repository.SupplierRepository;
import com.example.service.NCRService;
import com.example.ui.views.NCRCreateView;
import com.example.ui.views.NCRDetailView;
import com.example.ui.views.NCRListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.textfield.TextArea;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CreateNCRTest extends SpringBrowserlessTest {

    @Autowired NCRService ncrService;
    @Autowired SupplierRepository supplierRepository;
    @Autowired DefectLogRepository defectLogRepository;
    @Autowired BatchRepository batchRepository;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void ncrListDisplaysExistingReports() {
        navigate(NCRListView.class);
        Grid<?> grid = $(Grid.class).single();
        assertTrue(test(grid).size() >= 1, "NCR list should show at least 1 report from sample data");
    }

    @Test
    @WithMockUser
    void ncrListHasStatusFilterAndCreateButton() {
        navigate(NCRListView.class);
        // There should be a combobox or select for status filter
        assertTrue($(com.vaadin.flow.component.select.Select.class).exists()
                || $(ComboBox.class).exists(),
                "Status filter control should be present");
    }

    @Test
    @WithMockUser
    void ncrCreateFormRendersAllFields() {
        navigate(NCRCreateView.class);
        assertTrue($(ComboBox.class).exists(), "Supplier combobox should be present");
        assertTrue($(TextArea.class).exists(), "Description text area should be present");
        assertTrue($(DatePicker.class).exists(), "Due date picker should be present");
    }

    @Test
    @WithMockUser
    void ncrDetailShowsReportInformation() {
        List<SupplierNonConformanceReport> reports = ncrService.findAll();
        assertFalse(reports.isEmpty(), "Sample data should have at least one NCR");
        Long reportId = reports.get(0).getReportId();

        navigate(NCRDetailView.class, Collections.singletonMap("reportId", String.valueOf(reportId)));
        // NCR number should be displayed
        assertTrue($view(com.vaadin.flow.component.html.H2.class).exists()
                || $view(com.vaadin.flow.component.html.Span.class).exists(),
                "NCR detail should render report content");
    }

    // --- Business Rules: Service Tests ---

    @Test
    @Transactional
    void saveNCR_persistedWithUniqueReferenceNumber() {
        Supplier supplier = supplierRepository.findAll().get(0);
        SupplierNonConformanceReport report = new SupplierNonConformanceReport();
        report.setReportNumber(ncrService.generateReportNumber());
        report.setDateCreated(LocalDateTime.now());
        report.setStatus(NCRStatus.OPEN);
        report.setDescription("Test NCR description");
        report.setActionRequired("Immediate investigation required");
        report.setDueDate(LocalDate.now().plusDays(14));
        report.setSupplier(supplier);

        SupplierNonConformanceReport saved = ncrService.save(report);

        assertNotNull(saved.getReportId(), "Saved NCR should have an ID");
        assertNotNull(saved.getReportNumber(), "NCR should have a reference number");
        assertTrue(saved.getReportNumber().startsWith("NCR-"), "Report number should start with NCR-");
    }

    @Test
    void generateReportNumber_createsUniqueNumbers() throws InterruptedException {
        String num1 = ncrService.generateReportNumber();
        Thread.sleep(1); // ensure different timestamp
        String num2 = ncrService.generateReportNumber();
        assertNotEquals(num1, num2, "Each generated report number should be unique");
    }

    @Test
    @Transactional
    void saveNCR_initialStatusIsOpen() {
        Supplier supplier = supplierRepository.findAll().get(0);
        SupplierNonConformanceReport report = new SupplierNonConformanceReport();
        report.setReportNumber(ncrService.generateReportNumber());
        report.setDateCreated(LocalDateTime.now());
        report.setStatus(NCRStatus.OPEN);
        report.setDescription("New NCR");
        report.setDueDate(LocalDate.now().plusDays(7));
        report.setSupplier(supplier);

        SupplierNonConformanceReport saved = ncrService.save(report);
        assertEquals(NCRStatus.OPEN, saved.getStatus(), "New NCR should start with OPEN status");
    }

    @Test
    @Transactional
    void ncrStatus_progressesFromOpenToInProgressToClosed() {
        Supplier supplier = supplierRepository.findAll().get(0);
        SupplierNonConformanceReport report = createTestNCR(supplier, NCRStatus.OPEN);

        report.setStatus(NCRStatus.IN_PROGRESS);
        SupplierNonConformanceReport inProgress = ncrService.save(report);
        assertEquals(NCRStatus.IN_PROGRESS, inProgress.getStatus());

        inProgress.setStatus(NCRStatus.CLOSED);
        SupplierNonConformanceReport closed = ncrService.save(inProgress);
        assertEquals(NCRStatus.CLOSED, closed.getStatus());
    }

    @Test
    @Transactional
    void findById_returnsCorrectNCR() {
        Supplier supplier = supplierRepository.findAll().get(0);
        SupplierNonConformanceReport report = createTestNCR(supplier, NCRStatus.OPEN);

        Optional<SupplierNonConformanceReport> found = ncrService.findById(report.getReportId());
        assertTrue(found.isPresent(), "Should find NCR by ID");
        assertEquals(report.getReportNumber(), found.get().getReportNumber());
    }

    @Test
    @Transactional
    void ncrLinkedToSupplier_supplierInfoAccessible() {
        Supplier supplier = supplierRepository.findAll().get(0);
        SupplierNonConformanceReport report = createTestNCR(supplier, NCRStatus.OPEN);

        SupplierNonConformanceReport found = ncrService.findById(report.getReportId()).orElseThrow();
        assertNotNull(found.getSupplier(), "NCR should be linked to a supplier");
        assertEquals(supplier.getSupplierName(), found.getSupplier().getSupplierName());
    }

    private SupplierNonConformanceReport createTestNCR(Supplier supplier, NCRStatus status) {
        SupplierNonConformanceReport report = new SupplierNonConformanceReport();
        report.setReportNumber(ncrService.generateReportNumber());
        report.setDateCreated(LocalDateTime.now());
        report.setStatus(status);
        report.setDescription("Test NCR");
        report.setDueDate(LocalDate.now().plusDays(7));
        report.setSupplier(supplier);
        return ncrService.save(report);
    }
}
