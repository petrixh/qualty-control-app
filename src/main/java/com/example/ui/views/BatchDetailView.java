package com.example.ui.views;

import com.example.model.*;
import com.example.service.*;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Route("batches/:batchId")
@PageTitle("Batch Detail | Quality Control")
@PermitAll
public class BatchDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final BatchService batchService;
    private final InspectionService inspectionService;
    private final DefectService defectService;
    private final NCRService ncrService;
    private final CorrectiveActionService correctiveActionService;
    private final CertificateService certificateService;

    private Long batchId;
    private final H2 title = new H2();

    public BatchDetailView(BatchService batchService, InspectionService inspectionService,
                            DefectService defectService, NCRService ncrService,
                            CorrectiveActionService correctiveActionService,
                            CertificateService certificateService) {
        this.batchService = batchService;
        this.inspectionService = inspectionService;
        this.defectService = defectService;
        this.ncrService = ncrService;
        this.correctiveActionService = correctiveActionService;
        this.certificateService = certificateService;

        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        batchId = Long.parseLong(event.getRouteParameters().get("batchId").orElse("0"));
        loadBatch();
    }

    private void loadBatch() {
        removeAll();
        Button backBtn = new Button("Back to Batches", e -> getUI().ifPresent(ui -> ui.navigate("batches")));
        add(backBtn, title);

        batchService.findById(batchId).ifPresentOrElse(batch -> {
            title.setText("Batch: " + batch.getBatchNumber());

            // Basic Info
            FormLayout basicInfo = new FormLayout();
            basicInfo.addFormItem(new Span(batch.getBatchNumber()), "Batch Number");
            basicInfo.addFormItem(new Span(batch.getProductName()), "Product Name");
            basicInfo.addFormItem(new Span(batch.getProductCode()), "Product Code");
            basicInfo.addFormItem(new Span(batch.getStatus() != null ? batch.getStatus().name() : ""), "Status");
            basicInfo.addFormItem(new Span(batch.getQuantity() != null ? batch.getQuantity().toString() : ""), "Quantity");
            basicInfo.addFormItem(new Span(batch.getManufacturingDate() != null ? batch.getManufacturingDate().toString() : ""), "Mfg Date");
            basicInfo.addFormItem(new Span(batch.getExpiryDate() != null ? batch.getExpiryDate().toString() : ""), "Expiry Date");

            Details basicDetails = new Details("Basic Information", basicInfo);
            basicDetails.setOpened(true);
            add(basicDetails);

            // Supplier Info
            if (batch.getSupplier() != null) {
                Supplier s = batch.getSupplier();
                FormLayout supplierInfo = new FormLayout();
                supplierInfo.addFormItem(new Span(s.getSupplierName()), "Name");
                supplierInfo.addFormItem(new Span(s.getSupplierCode()), "Code");
                supplierInfo.addFormItem(new Span(s.getContactPerson()), "Contact");
                supplierInfo.addFormItem(new Span(s.getStatus()), "Status");
                add(new Details("Supplier Information", supplierInfo));
            }

            // Inspection Results
            List<InspectionChecklistItem> items = inspectionService.findByBatch(batchId);
            Grid<InspectionChecklistItem> itemGrid = new Grid<>(InspectionChecklistItem.class, false);
            itemGrid.addColumn(InspectionChecklistItem::getItemName).setHeader("Item");
            itemGrid.addColumn(i -> i.getItemType() != null ? i.getItemType().name() : "").setHeader("Type");
            itemGrid.addColumn(InspectionChecklistItem::getSpecification).setHeader("Specification");
            itemGrid.addColumn(i -> i.getMeasuredValue() != null ? i.getMeasuredValue().toString() : "N/A").setHeader("Measured");
            itemGrid.addComponentColumn(i -> {
                if (i.getPassed() == null) return new Span("Pending");
                Span s = new Span(Boolean.TRUE.equals(i.getPassed()) ? "PASS" : "FAIL");
                s.getStyle().set("color", Boolean.TRUE.equals(i.getPassed()) ? "green" : "red").set("font-weight", "bold");
                return s;
            }).setHeader("Result");
            itemGrid.addColumn(InspectionChecklistItem::getInspectedBy).setHeader("Inspector");
            itemGrid.setItems(items);
            itemGrid.setHeight("200px");
            add(new Details("Inspection Results (" + items.size() + " items)", itemGrid));

            // Defects
            List<DefectLog> defects = defectService.findByBatch(batchId);
            Grid<DefectLog> defectGrid = new Grid<>(DefectLog.class, false);
            defectGrid.addColumn(DefectLog::getDefectCode).setHeader("Code");
            defectGrid.addColumn(d -> d.getDefectType() != null ? d.getDefectType().name() : "").setHeader("Type");
            defectGrid.addColumn(d -> d.getSeverity() != null ? d.getSeverity().name() : "").setHeader("Severity");
            defectGrid.addColumn(d -> d.getStatus() != null ? d.getStatus().name() : "").setHeader("Status");
            defectGrid.setItems(defects);
            defectGrid.setHeight("150px");
            add(new Details("Defects (" + defects.size() + ")", defectGrid));

            // NCRs
            List<SupplierNonConformanceReport> ncrs = ncrService.findAll().stream()
                    .filter(n -> n.getSupplier() != null && batch.getSupplier() != null
                            && n.getSupplier().getSupplierId().equals(batch.getSupplier().getSupplierId()))
                    .toList();
            Grid<SupplierNonConformanceReport> ncrGrid = new Grid<>(SupplierNonConformanceReport.class, false);
            ncrGrid.addColumn(SupplierNonConformanceReport::getReportNumber).setHeader("Report #");
            ncrGrid.addColumn(n -> n.getStatus() != null ? n.getStatus().name() : "").setHeader("Status");
            ncrGrid.addColumn(n -> n.getDateCreated() != null ? n.getDateCreated().toLocalDate().toString() : "").setHeader("Date");
            ncrGrid.setItems(ncrs);
            ncrGrid.setHeight("150px");
            add(new Details("Non-Conformance Reports (" + ncrs.size() + ")", ncrGrid));

            // Certificates
            List<CertificateOfAnalysis> certs = certificateService.findAll().stream()
                    .filter(c -> c.getBatch() != null && batchId.equals(c.getBatch().getBatchId()))
                    .toList();
            Grid<CertificateOfAnalysis> certGrid = new Grid<>(CertificateOfAnalysis.class, false);
            certGrid.addColumn(CertificateOfAnalysis::getCertificateNumber).setHeader("Certificate #");
            certGrid.addColumn(c -> c.getStatus() != null ? c.getStatus().name() : "").setHeader("Status");
            certGrid.addColumn(c -> c.getDateCreated() != null ? c.getDateCreated().toLocalDate().toString() : "").setHeader("Date");
            certGrid.addColumn(CertificateOfAnalysis::getApprovedBy).setHeader("Approved By");
            certGrid.setItems(certs);
            certGrid.setHeight("120px");
            add(new Details("Certificates (" + certs.size() + ")", certGrid));

        }, () -> title.setText("Batch not found"));
    }
}
