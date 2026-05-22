package com.example.ui.views;

import com.example.model.*;
import com.example.service.BatchService;
import com.example.service.DefectService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.time.LocalDateTime;

@Route("defects/log")
@PageTitle("Log Defect | Quality Control")
@PermitAll
public class DefectLogView extends VerticalLayout {

    public DefectLogView(DefectService defectService, BatchService batchService) {
        H2 title = new H2("Log New Defect");

        TextField defectCodeField = new TextField("Defect Code");
        defectCodeField.setValue("DEF-" + System.currentTimeMillis());
        defectCodeField.setReadOnly(true);

        ComboBox<Batch> batchCombo = new ComboBox<>("Batch");
        batchCombo.setItems(batchService.findAll());
        batchCombo.setItemLabelGenerator(Batch::getBatchNumber);
        batchCombo.setRequired(true);

        Select<DefectType> typeSelect = new Select<>();
        typeSelect.setLabel("Defect Type");
        typeSelect.setItems(DefectType.values());
        typeSelect.setItemLabelGenerator(DefectType::name);
        typeSelect.setRequiredIndicatorVisible(true);

        Select<DefectSeverity> severitySelect = new Select<>();
        severitySelect.setLabel("Severity");
        severitySelect.setItems(DefectSeverity.values());
        severitySelect.setItemLabelGenerator(DefectSeverity::name);
        severitySelect.setRequiredIndicatorVisible(true);

        TextArea descArea = new TextArea("Description");
        descArea.setMinHeight("100px");
        descArea.setRequiredIndicatorVisible(true);

        FormLayout form = new FormLayout(defectCodeField, batchCombo, typeSelect, severitySelect, descArea);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 2));
        form.setColspan(descArea, 2);

        Button saveBtn = new Button("Save Defect", e -> {
            if (batchCombo.isEmpty() || typeSelect.isEmpty() || severitySelect.isEmpty() || descArea.isEmpty()) {
                Notification.show("Please fill all required fields", 3000, Notification.Position.MIDDLE);
                return;
            }
            DefectLog defect = new DefectLog();
            defect.setDefectCode(defectCodeField.getValue());
            defect.setBatch(batchCombo.getValue());
            defect.setDefectType(typeSelect.getValue());
            defect.setSeverity(severitySelect.getValue());
            defect.setDescription(descArea.getValue());
            defect.setDateLogged(LocalDateTime.now());
            defect.setStatus(DefectStatus.NEW);
            defect.setLoggedBy("inspector");

            defectService.save(defect);
            Notification n = Notification.show("Defect logged successfully!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate("defects"));
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> getUI().ifPresent(ui -> ui.navigate("defects")));

        HorizontalLayout buttons = new HorizontalLayout(saveBtn, cancelBtn);

        add(title, form, buttons);
        setPadding(true);
        setSpacing(true);
    }
}
