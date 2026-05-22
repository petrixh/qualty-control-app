package com.example.ui.views;

import com.example.model.*;
import com.example.service.CertificateService;
import com.example.service.InspectionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.List;

@Route("certificates/:certificateId")
@PageTitle("Certificate Detail | Quality Control")
@PermitAll
public class CertificateDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final CertificateService certificateService;
    private final InspectionService inspectionService;

    private Long certificateId;
    private final H2 title = new H2();
    private final FormLayout detailForm = new FormLayout();
    private final VerticalLayout inspectionSection = new VerticalLayout();
    private final HorizontalLayout actionButtons = new HorizontalLayout();

    public CertificateDetailView(CertificateService certificateService, InspectionService inspectionService) {
        this.certificateService = certificateService;
        this.inspectionService = inspectionService;

        Button backBtn = new Button("Back to Certificates", e -> getUI().ifPresent(ui -> ui.navigate("certificates")));
        inspectionSection.setPadding(false);

        add(backBtn, title, detailForm, actionButtons, inspectionSection);
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        certificateId = Long.parseLong(event.getRouteParameters().get("certificateId").orElse("0"));
        loadCertificate();
    }

    private void loadCertificate() {
        detailForm.removeAll();
        actionButtons.removeAll();
        inspectionSection.removeAll();

        certificateService.findById(certificateId).ifPresentOrElse(cert -> {
            title.setText("Certificate: " + cert.getCertificateNumber());
            detailForm.addFormItem(new Span(cert.getCertificateNumber()), "Certificate #");
            detailForm.addFormItem(new Span(cert.getBatch() != null ? cert.getBatch().getBatchNumber() : ""), "Batch");
            detailForm.addFormItem(new Span(cert.getBatch() != null ? cert.getBatch().getProductName() : ""), "Product");
            detailForm.addFormItem(new Span(cert.getStatus() != null ? cert.getStatus().name() : ""), "Status");
            detailForm.addFormItem(new Span(cert.getDateCreated() != null ? cert.getDateCreated().toString() : ""), "Created");
            detailForm.addFormItem(new Span(cert.getApprovedBy() != null ? cert.getApprovedBy() : "Pending"), "Approved By");
            detailForm.addFormItem(new Span(cert.getApprovalDate() != null ? cert.getApprovalDate().toString() : "Pending"), "Approval Date");
            detailForm.addFormItem(new Span(cert.getNotes() != null ? cert.getNotes() : ""), "Notes");

            // Approve button if DRAFT
            if (cert.getStatus() == CertificateStatus.DRAFT) {
                Button approveBtn = new Button("Approve Certificate", e -> approveCertificate(cert));
                approveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_SUCCESS);
                Button rejectBtn = new Button("Reject", e -> rejectCertificate(cert));
                rejectBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
                actionButtons.add(approveBtn, rejectBtn);
            }

            // Inspection results
            if (cert.getBatch() != null) {
                List<InspectionChecklistItem> items = inspectionService.findByBatch(cert.getBatch().getBatchId());
                if (!items.isEmpty()) {
                    Grid<InspectionChecklistItem> grid = new Grid<>(InspectionChecklistItem.class, false);
                    grid.addColumn(InspectionChecklistItem::getItemName).setHeader("Item");
                    grid.addColumn(i -> i.getItemType() != null ? i.getItemType().name() : "").setHeader("Type");
                    grid.addColumn(InspectionChecklistItem::getSpecification).setHeader("Specification");
                    grid.addColumn(i -> i.getMeasuredValue() != null ? i.getMeasuredValue().toString() : "N/A").setHeader("Measured");
                    grid.addComponentColumn(i -> {
                        if (i.getPassed() == null) return new Span("Pending");
                        Span s = new Span(Boolean.TRUE.equals(i.getPassed()) ? "PASS" : "FAIL");
                        s.getStyle().set("color", Boolean.TRUE.equals(i.getPassed()) ? "green" : "red").set("font-weight", "bold");
                        return s;
                    }).setHeader("Result");
                    grid.addColumn(InspectionChecklistItem::getInspectedBy).setHeader("Inspector");
                    grid.setItems(items);
                    grid.setHeight("250px");
                    inspectionSection.add(new H3("Inspection Results"), grid);
                }
            }
        }, () -> title.setText("Certificate not found"));
    }

    private void approveCertificate(CertificateOfAnalysis cert) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        cert.setStatus(CertificateStatus.APPROVED);
        cert.setApprovedBy(username);
        cert.setApprovalDate(LocalDateTime.now());
        certificateService.save(cert);
        Notification n = Notification.show("Certificate approved!", 3000, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        loadCertificate();
    }

    private void rejectCertificate(CertificateOfAnalysis cert) {
        cert.setStatus(CertificateStatus.REJECTED);
        certificateService.save(cert);
        Notification n = Notification.show("Certificate rejected.", 3000, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_ERROR);
        loadCertificate();
    }
}
