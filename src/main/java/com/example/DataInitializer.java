package com.example;

import com.example.model.*;
import com.example.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SupplierRepository supplierRepo;
    private final BatchRepository batchRepo;
    private final InspectionChecklistRepository checklistRepo;
    private final InspectionChecklistItemRepository checklistItemRepo;
    private final DefectLogRepository defectLogRepo;
    private final NCRRepository ncrRepo;
    private final CorrectiveActionRepository correctiveActionRepo;
    private final StatisticalDataPointRepository dataPointRepo;
    private final CertificateRepository certificateRepo;

    public DataInitializer(SupplierRepository supplierRepo,
                           BatchRepository batchRepo,
                           InspectionChecklistRepository checklistRepo,
                           InspectionChecklistItemRepository checklistItemRepo,
                           DefectLogRepository defectLogRepo,
                           NCRRepository ncrRepo,
                           CorrectiveActionRepository correctiveActionRepo,
                           StatisticalDataPointRepository dataPointRepo,
                           CertificateRepository certificateRepo) {
        this.supplierRepo = supplierRepo;
        this.batchRepo = batchRepo;
        this.checklistRepo = checklistRepo;
        this.checklistItemRepo = checklistItemRepo;
        this.defectLogRepo = defectLogRepo;
        this.ncrRepo = ncrRepo;
        this.correctiveActionRepo = correctiveActionRepo;
        this.dataPointRepo = dataPointRepo;
        this.certificateRepo = certificateRepo;
    }

    @Override
    public void run(String... args) {
        // Suppliers
        Supplier s1 = new Supplier();
        s1.setSupplierName("Acme Components");
        s1.setSupplierCode("ACME-001");
        s1.setContactPerson("John Smith");
        s1.setStatus("ACTIVE");
        supplierRepo.save(s1);

        Supplier s2 = new Supplier();
        s2.setSupplierName("Global Parts Co");
        s2.setSupplierCode("GPC-002");
        s2.setContactPerson("Jane Doe");
        s2.setStatus("ACTIVE");
        supplierRepo.save(s2);

        // Inspection checklists
        InspectionChecklist cl1 = new InspectionChecklist();
        cl1.setChecklistName("Widget A Checklist");
        cl1.setProductCode("WGT-A");
        cl1.setVersion("1.0");
        cl1.setStatus("ACTIVE");
        checklistRepo.save(cl1);

        InspectionChecklist cl2 = new InspectionChecklist();
        cl2.setChecklistName("Gear B Checklist");
        cl2.setProductCode("GR-B");
        cl2.setVersion("1.0");
        cl2.setStatus("ACTIVE");
        checklistRepo.save(cl2);

        // Batches
        Batch b1 = createBatch("BATCH-001", "WGT-A", "Widget A", LocalDate.now().minusDays(5), LocalDate.now().plusYears(1), 500, BatchStatus.PENDING_INSPECTION, s1);
        batchRepo.save(b1);

        Batch b2 = createBatch("BATCH-002", "GR-B", "Gear B", LocalDate.now().minusDays(3), LocalDate.now().plusYears(2), 300, BatchStatus.PENDING_INSPECTION, s2);
        batchRepo.save(b2);

        Batch b3 = createBatch("BATCH-003", "WGT-A", "Widget A", LocalDate.now().minusDays(15), LocalDate.now().plusYears(1), 450, BatchStatus.PASSED, s1);
        batchRepo.save(b3);

        Batch b4 = createBatch("BATCH-004", "GR-B", "Gear B", LocalDate.now().minusDays(20), LocalDate.now().plusYears(2), 250, BatchStatus.PASSED, s2);
        batchRepo.save(b4);

        Batch b5 = createBatch("BATCH-005", "WGT-A", "Widget A", LocalDate.now().minusDays(10), LocalDate.now().plusYears(1), 400, BatchStatus.FAILED, s1);
        batchRepo.save(b5);

        Batch b6 = createBatch("BATCH-006", "GR-B", "Gear B", LocalDate.now().minusDays(30), LocalDate.now().plusYears(2), 200, BatchStatus.CERTIFIED, s2);
        batchRepo.save(b6);

        // Checklist items for BATCH-001 (PENDING - no results)
        createChecklistItem(cl1, b1, 1, "Outer Diameter", ItemType.MEASUREMENT, "10.0 ± 0.5 mm", 9.5, 10.5);
        createChecklistItem(cl1, b1, 2, "Surface Hardness", ItemType.MEASUREMENT, "60-65 HRC", 60.0, 65.0);
        createChecklistItem(cl1, b1, 3, "Visual Inspection", ItemType.PASS_FAIL, "No visible defects", null, null);

        // Checklist items for BATCH-002 (PENDING - no results)
        createChecklistItem(cl2, b2, 1, "Gear Pitch", ItemType.MEASUREMENT, "2.0 ± 0.1 mm", 1.9, 2.1);
        createChecklistItem(cl2, b2, 2, "Tooth Profile", ItemType.MEASUREMENT, "20.0 ± 0.2 deg", 19.8, 20.2);
        createChecklistItem(cl2, b2, 3, "Surface Finish", ItemType.PASS_FAIL, "Ra ≤ 0.8 μm", null, null);

        // Checklist items for BATCH-003 (PASSED - with results)
        InspectionChecklistItem i3a = createChecklistItemWithResult(cl1, b3, 1, "Outer Diameter", ItemType.MEASUREMENT, "10.0 ± 0.5 mm", 9.5, 10.5, 10.1, true, "inspector");
        InspectionChecklistItem i3b = createChecklistItemWithResult(cl1, b3, 2, "Surface Hardness", ItemType.MEASUREMENT, "60-65 HRC", 60.0, 65.0, 62.5, true, "inspector");
        InspectionChecklistItem i3c = createChecklistItemWithResult(cl1, b3, 3, "Visual Inspection", ItemType.PASS_FAIL, "No visible defects", null, null, null, true, "inspector");

        // Checklist items for BATCH-004 (PASSED - with results)
        InspectionChecklistItem i4a = createChecklistItemWithResult(cl2, b4, 1, "Gear Pitch", ItemType.MEASUREMENT, "2.0 ± 0.1 mm", 1.9, 2.1, 2.02, true, "inspector");
        InspectionChecklistItem i4b = createChecklistItemWithResult(cl2, b4, 2, "Tooth Profile", ItemType.MEASUREMENT, "20.0 ± 0.2 deg", 19.8, 20.2, 19.95, true, "inspector");
        InspectionChecklistItem i4c = createChecklistItemWithResult(cl2, b4, 3, "Surface Finish", ItemType.PASS_FAIL, "Ra ≤ 0.8 μm", null, null, null, true, "inspector");

        // Checklist items for BATCH-005 (FAILED)
        createChecklistItemWithResult(cl1, b5, 1, "Outer Diameter", ItemType.MEASUREMENT, "10.0 ± 0.5 mm", 9.5, 10.5, 11.2, false, "inspector");
        createChecklistItemWithResult(cl1, b5, 2, "Surface Hardness", ItemType.MEASUREMENT, "60-65 HRC", 60.0, 65.0, 63.1, true, "inspector");
        createChecklistItemWithResult(cl1, b5, 3, "Visual Inspection", ItemType.PASS_FAIL, "No visible defects", null, null, null, false, "inspector");

        // Checklist items for BATCH-006 (CERTIFIED)
        InspectionChecklistItem i6a = createChecklistItemWithResult(cl2, b6, 1, "Gear Pitch", ItemType.MEASUREMENT, "2.0 ± 0.1 mm", 1.9, 2.1, 2.01, true, "inspector");
        InspectionChecklistItem i6b = createChecklistItemWithResult(cl2, b6, 2, "Tooth Profile", ItemType.MEASUREMENT, "20.0 ± 0.2 deg", 19.8, 20.2, 20.05, true, "inspector");
        createChecklistItemWithResult(cl2, b6, 3, "Surface Finish", ItemType.PASS_FAIL, "Ra ≤ 0.8 μm", null, null, null, true, "inspector");

        // Defects on BATCH-005
        DefectLog d1 = new DefectLog();
        d1.setDefectCode("DEF-20240001");
        d1.setDefectType(DefectType.DIMENSIONAL);
        d1.setSeverity(DefectSeverity.CRITICAL);
        d1.setDescription("Outer diameter out of tolerance by 0.7mm. Exceeds maximum allowed deviation.");
        d1.setDateLogged(LocalDateTime.now().minusDays(9));
        d1.setStatus(DefectStatus.NEW);
        d1.setLoggedBy("inspector");
        d1.setBatch(b5);
        defectLogRepo.save(d1);

        DefectLog d2 = new DefectLog();
        d2.setDefectCode("DEF-20240002");
        d2.setDefectType(DefectType.VISUAL);
        d2.setSeverity(DefectSeverity.MAJOR);
        d2.setDescription("Multiple surface scratches observed on unit faces. Fails visual inspection criteria.");
        d2.setDateLogged(LocalDateTime.now().minusDays(9));
        d2.setStatus(DefectStatus.UNDER_INVESTIGATION);
        d2.setLoggedBy("inspector");
        d2.setBatch(b5);
        defectLogRepo.save(d2);

        // NCR linked to BATCH-005's supplier and critical defect
        SupplierNonConformanceReport ncr1 = new SupplierNonConformanceReport();
        ncr1.setReportNumber("NCR-20240001");
        ncr1.setDateCreated(LocalDateTime.now().minusDays(8));
        ncr1.setStatus(NCRStatus.OPEN);
        ncr1.setDescription("Critical dimensional defect found in BATCH-005. Outer diameter exceeds tolerance limits.");
        ncr1.setRootCause("Suspected tooling wear in supplier machining process.");
        ncr1.setActionRequired("Immediate inspection of all BATCH-005 units. Supplier to review and correct machining process.");
        ncr1.setDueDate(LocalDate.now().plusDays(7));
        ncr1.setSupplier(s1);
        ncr1.setDefectLog(d1);
        ncrRepo.save(ncr1);

        // Corrective action
        CorrectiveAction ca1 = new CorrectiveAction();
        ca1.setActionType(ActionType.PROCESS_CHANGE);
        ca1.setDescription("Supplier Acme Components to replace worn tooling and recalibrate CNC machines. Mandatory re-inspection of all parts from affected production run.");
        ca1.setAssignedTo("manager");
        ca1.setDueDate(LocalDate.now().plusDays(5));
        ca1.setStatus(ActionStatus.ASSIGNED);
        ca1.setReport(ncr1);
        correctiveActionRepo.save(ca1);

        // Statistical data points for BATCH-003 (Outer Diameter)
        double[] wgtADiamValues = {10.1, 9.9, 10.2, 10.0, 9.8, 10.1, 10.3, 9.95, 10.05};
        for (int i = 0; i < wgtADiamValues.length; i++) {
            StatisticalDataPoint dp = new StatisticalDataPoint();
            dp.setMeasurementValue(wgtADiamValues[i]);
            dp.setDateRecorded(LocalDateTime.now().minusDays(14 - i));
            dp.setChecklistItem(i3a);
            dp.setBatch(b3);
            dataPointRepo.save(dp);
        }

        // Statistical data points for BATCH-003 (Surface Hardness)
        double[] wgtAHardValues = {62.5, 61.8, 63.2, 62.0, 61.5, 62.8, 63.0, 61.9, 62.4};
        for (int i = 0; i < wgtAHardValues.length; i++) {
            StatisticalDataPoint dp = new StatisticalDataPoint();
            dp.setMeasurementValue(wgtAHardValues[i]);
            dp.setDateRecorded(LocalDateTime.now().minusDays(14 - i));
            dp.setChecklistItem(i3b);
            dp.setBatch(b3);
            dataPointRepo.save(dp);
        }

        // Statistical data points for BATCH-004 (Gear Pitch)
        double[] grBPitchValues = {2.02, 1.99, 2.01, 2.03, 1.98, 2.00, 2.02, 2.01, 1.99};
        for (int i = 0; i < grBPitchValues.length; i++) {
            StatisticalDataPoint dp = new StatisticalDataPoint();
            dp.setMeasurementValue(grBPitchValues[i]);
            dp.setDateRecorded(LocalDateTime.now().minusDays(19 - i));
            dp.setChecklistItem(i4a);
            dp.setBatch(b4);
            dataPointRepo.save(dp);
        }

        // Statistical data points for BATCH-006 (Gear Pitch)
        double[] grBPitchValues6 = {2.01, 2.00, 2.02, 1.99, 2.01};
        for (int i = 0; i < grBPitchValues6.length; i++) {
            StatisticalDataPoint dp = new StatisticalDataPoint();
            dp.setMeasurementValue(grBPitchValues6[i]);
            dp.setDateRecorded(LocalDateTime.now().minusDays(29 - i));
            dp.setChecklistItem(i6a);
            dp.setBatch(b6);
            dataPointRepo.save(dp);
        }

        // Certificate for BATCH-006
        CertificateOfAnalysis cert = new CertificateOfAnalysis();
        cert.setCertificateNumber("COA-20240001");
        cert.setDateCreated(LocalDateTime.now().minusDays(25));
        cert.setApprovedBy("manager");
        cert.setApprovalDate(LocalDateTime.now().minusDays(24));
        cert.setStatus(CertificateStatus.APPROVED);
        cert.setNotes("All inspection criteria met. Batch approved for release.");
        cert.setBatch(b6);
        certificateRepo.save(cert);
    }

    private Batch createBatch(String batchNumber, String productCode, String productName,
                               LocalDate mfgDate, LocalDate expDate, int qty,
                               BatchStatus status, Supplier supplier) {
        Batch b = new Batch();
        b.setBatchNumber(batchNumber);
        b.setProductCode(productCode);
        b.setProductName(productName);
        b.setManufacturingDate(mfgDate);
        b.setExpiryDate(expDate);
        b.setQuantity(qty);
        b.setStatus(status);
        b.setSupplier(supplier);
        return b;
    }

    private InspectionChecklistItem createChecklistItem(InspectionChecklist checklist, Batch batch,
                                                          int sequence, String itemName,
                                                          ItemType itemType, String specification,
                                                          Double toleranceMin, Double toleranceMax) {
        InspectionChecklistItem item = new InspectionChecklistItem();
        item.setChecklist(checklist);
        item.setBatch(batch);
        item.setSequence(sequence);
        item.setItemName(itemName);
        item.setItemType(itemType);
        item.setSpecification(specification);
        item.setToleranceMin(toleranceMin);
        item.setToleranceMax(toleranceMax);
        return checklistItemRepo.save(item);
    }

    private InspectionChecklistItem createChecklistItemWithResult(InspectionChecklist checklist, Batch batch,
                                                                    int sequence, String itemName,
                                                                    ItemType itemType, String specification,
                                                                    Double toleranceMin, Double toleranceMax,
                                                                    Double measuredValue, Boolean passed,
                                                                    String inspectedBy) {
        InspectionChecklistItem item = new InspectionChecklistItem();
        item.setChecklist(checklist);
        item.setBatch(batch);
        item.setSequence(sequence);
        item.setItemName(itemName);
        item.setItemType(itemType);
        item.setSpecification(specification);
        item.setToleranceMin(toleranceMin);
        item.setToleranceMax(toleranceMax);
        item.setMeasuredValue(measuredValue);
        item.setPassed(passed);
        item.setInspectedBy(inspectedBy);
        item.setInspectedAt(LocalDateTime.now().minusDays(sequence));
        return checklistItemRepo.save(item);
    }
}
