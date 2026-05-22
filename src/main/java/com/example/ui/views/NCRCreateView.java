package com.example.ui.views;

import com.example.model.*;
import com.example.repository.SupplierRepository;
import com.example.service.DefectService;
import com.example.service.NCRService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.time.LocalDateTime;

@Route("ncr/create")
@PageTitle("Create NCR | Quality Control")
@PermitAll
public class NCRCreateView extends VerticalLayout {

    public NCRCreateView(NCRService ncrService, DefectService defectService,
                          SupplierRepository supplierRepository) {
        H2 title = new H2("Create Non-Conformance Report");

        ComboBox<Supplier> supplierCombo = new ComboBox<>("Supplier");
        supplierCombo.setItems(supplierRepository.findAll());
        supplierCombo.setItemLabelGenerator(Supplier::getSupplierName);
        supplierCombo.setRequired(true);

        ComboBox<DefectLog> defectCombo = new ComboBox<>("Related Defect");
        defectCombo.setItems(defectService.findAll());
        defectCombo.setItemLabelGenerator(d -> d.getDefectCode() + " - " + (d.getBatch() != null ? d.getBatch().getBatchNumber() : ""));

        supplierCombo.addValueChangeListener(e -> {
            // Could filter defects by supplier's batches - for now show all
        });

        TextArea descArea = new TextArea("Description");
        descArea.setMinHeight("80px");
        descArea.setRequiredIndicatorVisible(true);

        TextArea rootCauseArea = new TextArea("Root Cause");
        rootCauseArea.setMinHeight("80px");

        TextArea actionArea = new TextArea("Action Required");
        actionArea.setMinHeight("80px");

        DatePicker dueDatePicker = new DatePicker("Due Date");

        FormLayout form = new FormLayout(supplierCombo, defectCombo, descArea, rootCauseArea, actionArea, dueDatePicker);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 2));
        form.setColspan(descArea, 2);
        form.setColspan(rootCauseArea, 2);
        form.setColspan(actionArea, 2);

        Button saveBtn = new Button("Save NCR", e -> {
            if (supplierCombo.isEmpty() || descArea.isEmpty()) {
                Notification.show("Please fill required fields", 3000, Notification.Position.MIDDLE);
                return;
            }
            SupplierNonConformanceReport report = new SupplierNonConformanceReport();
            report.setReportNumber(ncrService.generateReportNumber());
            report.setDateCreated(LocalDateTime.now());
            report.setStatus(NCRStatus.OPEN);
            report.setSupplier(supplierCombo.getValue());
            report.setDefectLog(defectCombo.getValue());
            report.setDescription(descArea.getValue());
            report.setRootCause(rootCauseArea.getValue());
            report.setActionRequired(actionArea.getValue());
            report.setDueDate(dueDatePicker.getValue());

            ncrService.save(report);
            Notification n = Notification.show("NCR created successfully!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate("ncr"));
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> getUI().ifPresent(ui -> ui.navigate("ncr")));

        HorizontalLayout buttons = new HorizontalLayout(saveBtn, cancelBtn);
        add(title, form, buttons);
        setPadding(true);
        setSpacing(true);
    }
}
