package com.example.ui.views;

import com.example.model.DefectLog;
import com.example.model.DefectStatus;
import com.example.service.DefectService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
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

@Route("defects/:defectId")
@PageTitle("Defect Detail | Quality Control")
@PermitAll
public class DefectDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final DefectService defectService;
    private Long defectId;
    private final H2 title = new H2();
    private final FormLayout detailForm = new FormLayout();
    private final Select<DefectStatus> statusSelect = new Select<>();

    public DefectDetailView(DefectService defectService) {
        this.defectService = defectService;

        statusSelect.setLabel("Status");
        statusSelect.setItems(DefectStatus.values());
        statusSelect.setItemLabelGenerator(DefectStatus::name);

        Button updateBtn = new Button("Update Status", e -> updateStatus());
        updateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button backBtn = new Button("Back to Defects", e -> getUI().ifPresent(ui -> ui.navigate("defects")));

        HorizontalLayout buttons = new HorizontalLayout(updateBtn, backBtn);

        add(title, detailForm, statusSelect, buttons);
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        defectId = Long.parseLong(event.getRouteParameters().get("defectId").orElse("0"));
        loadDefect();
    }

    private void loadDefect() {
        detailForm.removeAll();
        defectService.findById(defectId).ifPresentOrElse(defect -> {
            title.setText("Defect: " + defect.getDefectCode());
            detailForm.addFormItem(new Span(defect.getDefectCode()), "Defect Code");
            detailForm.addFormItem(new Span(defect.getBatch() != null ? defect.getBatch().getBatchNumber() : "N/A"), "Batch");
            detailForm.addFormItem(new Span(defect.getDefectType() != null ? defect.getDefectType().name() : ""), "Type");
            detailForm.addFormItem(new Span(defect.getSeverity() != null ? defect.getSeverity().name() : ""), "Severity");
            detailForm.addFormItem(new Span(defect.getStatus() != null ? defect.getStatus().name() : ""), "Status");
            detailForm.addFormItem(new Span(defect.getLoggedBy() != null ? defect.getLoggedBy() : ""), "Logged By");
            detailForm.addFormItem(new Span(defect.getDateLogged() != null ? defect.getDateLogged().toString() : ""), "Date Logged");
            detailForm.addFormItem(new Span(defect.getDescription() != null ? defect.getDescription() : ""), "Description");
            if (defect.getStatus() != null) {
                statusSelect.setValue(defect.getStatus());
            }
        }, () -> title.setText("Defect not found"));
    }

    private void updateStatus() {
        defectService.findById(defectId).ifPresent(defect -> {
            defect.setStatus(statusSelect.getValue());
            defectService.save(defect);
            Notification n = Notification.show("Status updated!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadDefect();
        });
    }
}
