package com.example.ui.views;

import com.example.model.Batch;
import com.example.model.InspectionChecklistItem;
import com.example.model.ItemType;
import com.example.service.BatchService;
import com.example.service.InspectionService;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Route("inspection/:batchId")
@PageTitle("Inspect Batch | Quality Control")
@PermitAll
public class InspectionFormView extends VerticalLayout implements BeforeEnterObserver {

    private final BatchService batchService;
    private final InspectionService inspectionService;

    private Long batchId;
    private final Map<Long, NumberField> measurementFields = new HashMap<>();
    private final Map<Long, Select<String>> passFailFields = new HashMap<>();

    private final H2 title = new H2();
    private final VerticalLayout itemsLayout = new VerticalLayout();
    private final TextField inspectorField = new TextField("Inspector Name");

    public InspectionFormView(BatchService batchService, InspectionService inspectionService) {
        this.batchService = batchService;
        this.inspectionService = inspectionService;

        setPadding(true);
        setSpacing(true);

        inspectorField.setPlaceholder("Enter your name");
        inspectorField.setRequired(true);

        Button submitBtn = new Button("Submit Inspection", e -> submitInspection());
        submitBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button backBtn = new Button("Back to List", e -> getUI().ifPresent(ui -> ui.navigate("inspection")));

        HorizontalLayout buttons = new HorizontalLayout(submitBtn, backBtn);

        add(title, itemsLayout, inspectorField, buttons);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        batchId = Long.parseLong(event.getRouteParameters().get("batchId").orElse("0"));
        loadBatch();
    }

    private void loadBatch() {
        measurementFields.clear();
        passFailFields.clear();
        itemsLayout.removeAll();

        batchService.findById(batchId).ifPresentOrElse(batch -> {
            title.setText("Inspection: " + batch.getBatchNumber() + " - " + batch.getProductName());

            FormLayout batchInfo = new FormLayout();
            batchInfo.addFormItem(new Span(batch.getProductCode()), "Product Code");
            batchInfo.addFormItem(new Span(batch.getStatus() != null ? batch.getStatus().name() : ""), "Status");
            batchInfo.addFormItem(new Span(batch.getSupplier() != null ? batch.getSupplier().getSupplierName() : ""), "Supplier");
            batchInfo.addFormItem(new Span(batch.getManufacturingDate() != null ? batch.getManufacturingDate().toString() : ""), "Mfg Date");
            itemsLayout.add(batchInfo);

            List<InspectionChecklistItem> items = inspectionService.findItemsForBatch(batchId);

            if (items.isEmpty()) {
                itemsLayout.add(new Paragraph("No checklist items found for this batch."));
                return;
            }

            itemsLayout.add(new H3("Checklist Items"));

            for (InspectionChecklistItem item : items) {
                Div itemDiv = new Div();
                itemDiv.getStyle()
                        .set("border", "1px solid var(--vaadin-border-color)")
                        .set("border-radius", "var(--vaadin-border-radius-m)")
                        .set("padding", "var(--vaadin-padding-m)")
                        .set("margin-bottom", "var(--vaadin-padding-s)");

                String label = item.getSequence() + ". " + item.getItemName();
                Span nameSpan = new Span(label);
                nameSpan.getStyle().set("font-weight", "bold");

                Span specSpan = new Span("Spec: " + (item.getSpecification() != null ? item.getSpecification() : "N/A"));
                specSpan.getStyle().set("color", "var(--vaadin-secondary-text-color)").set("margin-left", "1em");

                if (item.getItemType() == ItemType.MEASUREMENT) {
                    NumberField field = new NumberField();
                    field.setLabel("Measured Value");
                    field.setPlaceholder("Enter measurement");
                    if (item.getToleranceMin() != null) field.setMin(item.getToleranceMin() - 10);
                    if (item.getToleranceMax() != null) field.setMax(item.getToleranceMax() + 10);

                    String toleranceText = "";
                    if (item.getToleranceMin() != null && item.getToleranceMax() != null) {
                        toleranceText = "Tolerance: [" + item.getToleranceMin() + " - " + item.getToleranceMax() + "]";
                    }
                    Span toleranceSpan = new Span(toleranceText);
                    toleranceSpan.getStyle().set("font-size", "0.85em").set("color", "var(--vaadin-secondary-text-color)");

                    field.addValueChangeListener(e -> {
                        if (e.getValue() != null && item.getToleranceMin() != null && item.getToleranceMax() != null) {
                            boolean inTol = e.getValue() >= item.getToleranceMin() && e.getValue() <= item.getToleranceMax();
                            field.getStyle().set("color", inTol ? "green" : "red");
                        }
                    });

                    measurementFields.put(item.getItemId(), field);
                    itemDiv.add(nameSpan, specSpan, new Div(toleranceSpan), field);
                } else {
                    Select<String> select = new Select<>();
                    select.setLabel("Result");
                    select.setItems("PASS", "FAIL");
                    passFailFields.put(item.getItemId(), select);
                    itemDiv.add(nameSpan, specSpan, select);
                }

                itemsLayout.add(itemDiv);
            }
        }, () -> {
            title.setText("Batch not found");
        });
    }

    private void submitInspection() {
        if (inspectorField.isEmpty()) {
            Notification.show("Please enter inspector name", 3000, Notification.Position.MIDDLE);
            return;
        }

        List<InspectionChecklistItem> items = inspectionService.findItemsForBatch(batchId);

        for (InspectionChecklistItem item : items) {
            if (item.getItemType() == ItemType.MEASUREMENT) {
                NumberField field = measurementFields.get(item.getItemId());
                if (field != null && field.getValue() != null) {
                    item.setMeasuredValue(field.getValue());
                    boolean passed = true;
                    if (item.getToleranceMin() != null && field.getValue() < item.getToleranceMin()) passed = false;
                    if (item.getToleranceMax() != null && field.getValue() > item.getToleranceMax()) passed = false;
                    item.setPassed(passed);
                    inspectionService.save(item);
                }
            } else {
                Select<String> select = passFailFields.get(item.getItemId());
                if (select != null && select.getValue() != null) {
                    item.setPassed("PASS".equals(select.getValue()));
                    inspectionService.save(item);
                }
            }
        }

        inspectionService.submitInspection(batchId, inspectorField.getValue());

        Notification n = Notification.show("Inspection submitted successfully!", 3000, Notification.Position.MIDDLE);
        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        getUI().ifPresent(ui -> ui.navigate("inspection"));
    }
}
