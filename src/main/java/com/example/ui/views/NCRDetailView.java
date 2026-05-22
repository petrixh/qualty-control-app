package com.example.ui.views;

import com.example.model.*;
import com.example.service.CorrectiveActionService;
import com.example.service.NCRService;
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
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Route("ncr/:reportId")
@PageTitle("NCR Detail | Quality Control")
@PermitAll
public class NCRDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final NCRService ncrService;
    private final CorrectiveActionService correctiveActionService;

    private Long reportId;
    private final H2 title = new H2();
    private final FormLayout detailForm = new FormLayout();
    private final Select<NCRStatus> statusSelect = new Select<>();
    private final Grid<CorrectiveAction> actionsGrid = new Grid<>(CorrectiveAction.class, false);
    private final VerticalLayout actionsSection = new VerticalLayout();

    public NCRDetailView(NCRService ncrService, CorrectiveActionService correctiveActionService) {
        this.ncrService = ncrService;
        this.correctiveActionService = correctiveActionService;

        statusSelect.setLabel("Status");
        statusSelect.setItems(NCRStatus.values());
        statusSelect.setItemLabelGenerator(NCRStatus::name);

        Button updateStatusBtn = new Button("Update Status", e -> updateStatus());
        updateStatusBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button backBtn = new Button("Back to NCRs", e -> getUI().ifPresent(ui -> ui.navigate("ncr")));
        Button addActionBtn = new Button("Add Corrective Action", e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions/create")));
        addActionBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);

        HorizontalLayout buttons = new HorizontalLayout(updateStatusBtn, addActionBtn, backBtn);

        actionsGrid.addColumn(a -> a.getActionType() != null ? a.getActionType().name() : "").setHeader("Type");
        actionsGrid.addColumn(CorrectiveAction::getAssignedTo).setHeader("Assigned To");
        actionsGrid.addColumn(a -> a.getStatus() != null ? a.getStatus().name() : "").setHeader("Status");
        actionsGrid.addColumn(a -> a.getDueDate() != null ? a.getDueDate().toString() : "").setHeader("Due Date");
        actionsGrid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions/" + e.getItem().getActionId())));
        actionsGrid.setHeight("200px");

        actionsSection.add(new H3("Corrective Actions"), actionsGrid);
        actionsSection.setPadding(false);

        add(title, detailForm, statusSelect, buttons, actionsSection);
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        reportId = Long.parseLong(event.getRouteParameters().get("reportId").orElse("0"));
        loadReport();
    }

    private void loadReport() {
        detailForm.removeAll();
        ncrService.findById(reportId).ifPresentOrElse(report -> {
            title.setText("NCR: " + report.getReportNumber());
            detailForm.addFormItem(new Span(report.getReportNumber()), "Report Number");
            detailForm.addFormItem(new Span(report.getSupplier() != null ? report.getSupplier().getSupplierName() : ""), "Supplier");
            detailForm.addFormItem(new Span(report.getStatus() != null ? report.getStatus().name() : ""), "Status");
            detailForm.addFormItem(new Span(report.getDateCreated() != null ? report.getDateCreated().toLocalDate().toString() : ""), "Date Created");
            detailForm.addFormItem(new Span(report.getDueDate() != null ? report.getDueDate().toString() : ""), "Due Date");
            detailForm.addFormItem(new Span(report.getDescription() != null ? report.getDescription() : ""), "Description");
            detailForm.addFormItem(new Span(report.getRootCause() != null ? report.getRootCause() : ""), "Root Cause");
            detailForm.addFormItem(new Span(report.getActionRequired() != null ? report.getActionRequired() : ""), "Action Required");

            if (report.getStatus() != null) statusSelect.setValue(report.getStatus());

            List<CorrectiveAction> actions = correctiveActionService.findByReport(reportId);
            actionsGrid.setItems(actions);
        }, () -> title.setText("Report not found"));
    }

    private void updateStatus() {
        ncrService.findById(reportId).ifPresent(report -> {
            report.setStatus(statusSelect.getValue());
            ncrService.save(report);
            Notification n = Notification.show("Status updated!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadReport();
        });
    }
}
