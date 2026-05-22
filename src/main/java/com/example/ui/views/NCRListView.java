package com.example.ui.views;

import com.example.model.NCRStatus;
import com.example.model.SupplierNonConformanceReport;
import com.example.service.NCRService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.util.List;

@Route("ncr")
@PageTitle("NCR | Quality Control")
@PermitAll
public class NCRListView extends VerticalLayout {

    private final NCRService ncrService;
    private final Grid<SupplierNonConformanceReport> grid;

    public NCRListView(NCRService ncrService) {
        this.ncrService = ncrService;

        H2 title = new H2("Non-Conformance Reports");

        grid = new Grid<>(SupplierNonConformanceReport.class, false);
        grid.addColumn(SupplierNonConformanceReport::getReportNumber).setHeader("Report #").setSortable(true);
        grid.addColumn(r -> r.getSupplier() != null ? r.getSupplier().getSupplierName() : "").setHeader("Supplier").setSortable(true);
        grid.addColumn(r -> r.getStatus() != null ? r.getStatus().name() : "").setHeader("Status").setSortable(true);
        grid.addColumn(r -> r.getDateCreated() != null ? r.getDateCreated().toLocalDate().toString() : "").setHeader("Date Created").setSortable(true);
        grid.addColumn(r -> r.getDueDate() != null ? r.getDueDate().toString() : "").setHeader("Due Date");
        grid.addColumn(r -> r.getDefectLog() != null ? r.getDefectLog().getDefectCode() : "").setHeader("Related Defect");

        grid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("ncr/" + e.getItem().getReportId())));

        Select<String> statusFilter = new Select<>();
        statusFilter.setLabel("Filter by Status");
        statusFilter.setItems("All", "OPEN", "IN_PROGRESS", "CLOSED");
        statusFilter.setValue("All");
        statusFilter.addValueChangeListener(e -> {
            String val = e.getValue();
            if (val == null || "All".equals(val)) {
                grid.setItems(ncrService.findAll());
            } else {
                NCRStatus status = NCRStatus.valueOf(val);
                grid.setItems(ncrService.findAll().stream().filter(r -> status.equals(r.getStatus())).toList());
            }
        });

        Button createBtn = new Button("Create NCR", ev -> getUI().ifPresent(ui -> ui.navigate("ncr/create")));
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(statusFilter, createBtn);
        toolbar.setAlignItems(Alignment.END);

        grid.setItems(ncrService.findAll());

        add(title, toolbar, grid);
        setSizeFull();
        setPadding(true);
        expand(grid);
    }
}
