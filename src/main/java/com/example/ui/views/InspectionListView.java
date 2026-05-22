package com.example.ui.views;

import com.example.model.Batch;
import com.example.service.BatchService;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("inspection")
@PageTitle("Inspections | Quality Control")
@PermitAll
public class InspectionListView extends VerticalLayout {

    public InspectionListView(BatchService batchService) {
        H2 title = new H2("Batches Awaiting Inspection");

        Grid<Batch> grid = new Grid<>(Batch.class, false);
        grid.addColumn(Batch::getBatchNumber).setHeader("Batch Number").setSortable(true);
        grid.addColumn(Batch::getProductName).setHeader("Product").setSortable(true);
        grid.addColumn(Batch::getProductCode).setHeader("Product Code").setSortable(true);
        grid.addColumn(b -> b.getStatus() != null ? b.getStatus().name() : "").setHeader("Status").setSortable(true);
        grid.addColumn(b -> b.getSupplier() != null ? b.getSupplier().getSupplierName() : "").setHeader("Supplier");
        grid.addColumn(b -> b.getManufacturingDate() != null ? b.getManufacturingDate().toString() : "").setHeader("Mfg Date");

        grid.setItems(batchService.findPendingInspection());
        grid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("inspection/" + e.getItem().getBatchId())));

        add(title, grid);
        setSizeFull();
        setPadding(true);
        expand(grid);
    }
}
