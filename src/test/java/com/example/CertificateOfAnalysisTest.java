package com.example;

import com.example.model.*;
import com.example.repository.BatchRepository;
import com.example.repository.DefectLogRepository;
import com.example.service.CertificateService;
import com.example.ui.views.CertificateDetailView;
import com.example.ui.views.CertificateGenerateView;
import com.example.ui.views.CertificateListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.grid.Grid;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CertificateOfAnalysisTest extends SpringBrowserlessTest {

    @Autowired CertificateService certificateService;
    @Autowired BatchRepository batchRepository;
    @Autowired DefectLogRepository defectLogRepository;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void certificateListDisplaysCertificates() {
        navigate(CertificateListView.class);
        Grid<?> grid = $(Grid.class).single();
        assertTrue(test(grid).size() >= 1, "Certificate list should show at least 1 certificate from sample data");
    }

    @Test
    @WithMockUser
    void certificateDetailShowsCertificateInformation() {
        List<CertificateOfAnalysis> certs = certificateService.findAll();
        assertFalse(certs.isEmpty(), "Sample data should have at least one certificate");
        Long certId = certs.get(0).getCertificateId();

        navigate(CertificateDetailView.class, Collections.singletonMap("certificateId", String.valueOf(certId)));
        assertTrue($view(com.vaadin.flow.component.html.H2.class).exists()
                || $view(com.vaadin.flow.component.html.Span.class).exists(),
                "Certificate detail should render");
    }

    @Test
    @WithMockUser
    void certificateGenerateViewRendersForm() {
        navigate(CertificateGenerateView.class);
        assertTrue($(com.vaadin.flow.component.combobox.ComboBox.class).exists()
                || $(com.vaadin.flow.component.textfield.TextField.class).exists(),
                "Generate form should have input fields");
    }

    // --- Business Rules: Service Tests ---

    @Test
    @Transactional
    void canCertify_passedBatchWithNoDefects_returnsTrue() {
        Batch batch = createTestBatch("COA-PASS-001", BatchStatus.PASSED);

        assertTrue(certificateService.canCertify(batch), "PASSED batch with no defects should be certifiable");
    }

    @Test
    @Transactional
    void canCertify_failedBatch_returnsFalse() {
        Batch batch = createTestBatch("COA-FAIL-001", BatchStatus.FAILED);

        assertFalse(certificateService.canCertify(batch), "FAILED batch should not be certifiable");
    }

    @Test
    @Transactional
    void canCertify_pendingBatch_returnsFalse() {
        Batch batch = createTestBatch("COA-PEND-001", BatchStatus.PENDING_INSPECTION);

        assertFalse(certificateService.canCertify(batch), "PENDING_INSPECTION batch should not be certifiable");
    }

    @Test
    @Transactional
    void canCertify_passedBatchWithOpenCriticalDefect_returnsFalse() {
        Batch batch = createTestBatch("COA-CRIT-001", BatchStatus.PASSED);
        addDefect(batch, DefectSeverity.CRITICAL, DefectStatus.NEW);

        assertFalse(certificateService.canCertify(batch), "Batch with open CRITICAL defect should not be certifiable");
    }

    @Test
    @Transactional
    void canCertify_passedBatchWithResolvedCriticalDefect_returnsTrue() {
        Batch batch = createTestBatch("COA-CRIT-002", BatchStatus.PASSED);
        addDefect(batch, DefectSeverity.CRITICAL, DefectStatus.RESOLVED);

        assertTrue(certificateService.canCertify(batch), "Batch with resolved CRITICAL defect should be certifiable");
    }

    @Test
    @Transactional
    void canCertify_passedBatchWithMajorDefect_returnsTrue() {
        Batch batch = createTestBatch("COA-MAJ-001", BatchStatus.PASSED);
        addDefect(batch, DefectSeverity.MAJOR, DefectStatus.NEW);

        assertTrue(certificateService.canCertify(batch), "Non-critical defects should not block certification");
    }

    @Test
    @Transactional
    void canCertify_certifiedBatch_returnsTrue() {
        Batch batch = createTestBatch("COA-CERT-001", BatchStatus.CERTIFIED);

        assertTrue(certificateService.canCertify(batch), "CERTIFIED batch should be certifiable");
    }

    @Test
    @Transactional
    void generateForBatch_createsCertificateWithCorrectData() {
        Batch batch = createTestBatch("COA-GEN-001", BatchStatus.PASSED);

        CertificateOfAnalysis cert = certificateService.generateForBatch(batch.getBatchId(), "quality-manager");

        assertNotNull(cert.getCertificateId(), "Generated certificate should have an ID");
        assertNotNull(cert.getCertificateNumber(), "Generated certificate should have a number");
        assertTrue(cert.getCertificateNumber().startsWith("COA-"), "Certificate number should start with COA-");
        assertEquals(batch.getBatchId(), cert.getBatch().getBatchId(), "Certificate should reference the correct batch");
        assertEquals(CertificateStatus.DRAFT, cert.getStatus(), "New certificate should start as DRAFT");
    }

    @Test
    void generateCertNumber_createsUniqueNumbers() throws InterruptedException {
        String num1 = certificateService.generateCertNumber();
        Thread.sleep(1);
        String num2 = certificateService.generateCertNumber();
        assertNotEquals(num1, num2, "Each generated certificate number should be unique");
    }

    @Test
    @Transactional
    void saveCertificate_canUpdateStatus() {
        Batch batch = createTestBatch("COA-STATUS-001", BatchStatus.PASSED);
        CertificateOfAnalysis cert = certificateService.generateForBatch(batch.getBatchId(), "manager");

        cert.setStatus(CertificateStatus.APPROVED);
        CertificateOfAnalysis updated = certificateService.save(cert);

        assertEquals(CertificateStatus.APPROVED, updated.getStatus(), "Certificate status should be updatable to APPROVED");
    }

    private Batch createTestBatch(String batchNumber, BatchStatus status) {
        Batch batch = new Batch();
        batch.setBatchNumber(batchNumber);
        batch.setProductCode("TEST");
        batch.setProductName("Test Product");
        batch.setStatus(status);
        batch.setQuantity(100);
        batch.setManufacturingDate(LocalDate.now());
        return batchRepository.save(batch);
    }

    private void addDefect(Batch batch, DefectSeverity severity, DefectStatus status) {
        DefectLog defect = new DefectLog();
        defect.setBatch(batch);
        defect.setDefectCode("DEF-" + System.currentTimeMillis());
        defect.setDefectType(DefectType.VISUAL);
        defect.setSeverity(severity);
        defect.setStatus(status);
        defect.setDescription("Test defect");
        defect.setDateLogged(LocalDateTime.now());
        defect.setLoggedBy("tester");
        defectLogRepository.save(defect);
    }
}
