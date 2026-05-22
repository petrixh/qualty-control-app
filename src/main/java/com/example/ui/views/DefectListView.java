package com.example.ui.views;

import com.example.model.DefectLog;
import com.example.model.DefectSeverity;
import com.example.service.DefectService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Route("defects")
@PageTitle("Defects | Quality Control")
@PermitAll
public class DefectListView extends VerticalLayout {

    private final DefectService defectService;
    private final Grid<DefectLog> grid;

    public DefectListView(DefectService defectService) {
        this.defectService = defectService;

        H2 title = new H2("Defect Log");

        grid = new Grid<>(DefectLog.class, false);
        grid.addColumn(DefectLog::getDefectCode).setHeader("Defect Code").setSortable(true);
        grid.addColumn(d -> d.getBatch() != null ? d.getBatch().getBatchNumber() : "").setHeader("Batch").setSortable(true);
        grid.addColumn(d -> d.getDefectType() != null ? d.getDefectType().name() : "").setHeader("Type").setSortable(true);
        grid.addComponentColumn(d -> {
            Span badge = new Span(d.getSeverity() != null ? d.getSeverity().name() : "");
            badge.getStyle()
                    .set("border-radius", "var(--vaadin-border-radius-m)")
                    .set("padding", "2px 8px")
                    .set("font-size", "0.8em")
                    .set("font-weight", "bold");
            if (d.getSeverity() == DefectSeverity.CRITICAL) {
                badge.getStyle().set("background-color", "#ffcccc").set("color", "#cc0000");
            } else if (d.getSeverity() == DefectSeverity.MAJOR) {
                badge.getStyle().set("background-color", "#ffe6cc").set("color", "#cc6600");
            } else {
                badge.getStyle().set("background-color", "#ffffcc").set("color", "#888800");
            }
            return badge;
        }).setHeader("Severity").setSortable(true);
        grid.addColumn(d -> d.getStatus() != null ? d.getStatus().name() : "").setHeader("Status").setSortable(true);
        grid.addColumn(d -> d.getDateLogged() != null ? d.getDateLogged().toLocalDate().toString() : "").setHeader("Date Logged").setSortable(true);
        grid.addColumn(DefectLog::getLoggedBy).setHeader("Logged By");

        grid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("defects/" + e.getItem().getDefectId())));

        ComboBox<String> severityFilter = new ComboBox<>("Filter by Severity");
        severityFilter.setItems("All", "CRITICAL", "MAJOR", "MINOR");
        severityFilter.setValue("All");
        severityFilter.addValueChangeListener(e -> {
            String val = e.getValue();
            if (val == null || "All".equals(val)) {
                grid.setItems(defectService.findAll());
            } else {
                DefectSeverity sev = DefectSeverity.valueOf(val);
                grid.setItems(defectService.findAll().stream()
                        .filter(d -> sev.equals(d.getSeverity()))
                        .toList());
            }
        });

        Button logBtn = new Button("Log New Defect", e -> getUI().ifPresent(ui -> ui.navigate("defects/log")));
        logBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(severityFilter, logBtn);
        toolbar.setAlignItems(Alignment.END);

        grid.setItems(defectService.findAll());

        add(title, toolbar, grid);
        setSizeFull();
        setPadding(true);
        expand(grid);
    }
}
