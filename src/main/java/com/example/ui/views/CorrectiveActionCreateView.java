package com.example.ui.views;

import com.example.model.*;
import com.example.service.CorrectiveActionService;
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
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("corrective-actions/create")
@PageTitle("New Corrective Action | Quality Control")
@PermitAll
public class CorrectiveActionCreateView extends VerticalLayout {

    public CorrectiveActionCreateView(CorrectiveActionService correctiveActionService, NCRService ncrService) {
        H2 title = new H2("New Corrective Action");

        ComboBox<SupplierNonConformanceReport> ncrCombo = new ComboBox<>("NCR");
        ncrCombo.setItems(ncrService.findAll());
        ncrCombo.setItemLabelGenerator(r -> r.getReportNumber() + " (" + (r.getSupplier() != null ? r.getSupplier().getSupplierName() : "") + ")");
        ncrCombo.setRequired(true);

        Select<ActionType> typeSelect = new Select<>();
        typeSelect.setLabel("Action Type");
        typeSelect.setItems(ActionType.values());
        typeSelect.setItemLabelGenerator(ActionType::name);
        typeSelect.setRequiredIndicatorVisible(true);

        TextArea descArea = new TextArea("Description");
        descArea.setMinHeight("80px");
        descArea.setRequiredIndicatorVisible(true);

        TextField assignedToField = new TextField("Assigned To");
        assignedToField.setRequired(true);

        DatePicker dueDatePicker = new DatePicker("Due Date");

        FormLayout form = new FormLayout(ncrCombo, typeSelect, descArea, assignedToField, dueDatePicker);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 2));
        form.setColspan(descArea, 2);

        Button saveBtn = new Button("Save Action", e -> {
            if (ncrCombo.isEmpty() || typeSelect.isEmpty() || descArea.isEmpty() || assignedToField.isEmpty()) {
                Notification.show("Please fill all required fields", 3000, Notification.Position.MIDDLE);
                return;
            }
            CorrectiveAction action = new CorrectiveAction();
            action.setReport(ncrCombo.getValue());
            action.setActionType(typeSelect.getValue());
            action.setDescription(descArea.getValue());
            action.setAssignedTo(assignedToField.getValue());
            action.setDueDate(dueDatePicker.getValue());
            action.setStatus(ActionStatus.NEW);

            correctiveActionService.save(action);
            Notification n = Notification.show("Corrective action created!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate("corrective-actions"));
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions")));

        HorizontalLayout buttons = new HorizontalLayout(saveBtn, cancelBtn);
        add(title, form, buttons);
        setPadding(true);
        setSpacing(true);
    }
}
