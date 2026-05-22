package com.example.ui.views;

import com.example.model.CertificateOfAnalysis;
import com.example.model.CertificateStatus;
import com.example.service.CertificateService;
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

@Route("certificates")
@PageTitle("Certificates | Quality Control")
@PermitAll
public class CertificateListView extends VerticalLayout {

    private final CertificateService certificateService;
    private final Grid<CertificateOfAnalysis> grid;

    public CertificateListView(CertificateService certificateService) {
        this.certificateService = certificateService;

        H2 title = new H2("Certificates of Analysis");

        grid = new Grid<>(CertificateOfAnalysis.class, false);
        grid.addColumn(CertificateOfAnalysis::getCertificateNumber).setHeader("Certificate #").setSortable(true);
        grid.addColumn(c -> c.getBatch() != null ? c.getBatch().getBatchNumber() : "").setHeader("Batch").setSortable(true);
        grid.addColumn(c -> c.getBatch() != null ? c.getBatch().getProductName() : "").setHeader("Product");
        grid.addColumn(c -> c.getStatus() != null ? c.getStatus().name() : "").setHeader("Status").setSortable(true);
        grid.addColumn(c -> c.getDateCreated() != null ? c.getDateCreated().toLocalDate().toString() : "").setHeader("Date Created").setSortable(true);
        grid.addColumn(CertificateOfAnalysis::getApprovedBy).setHeader("Approved By");

        grid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("certificates/" + e.getItem().getCertificateId())));

        Select<String> statusFilter = new Select<>();
        statusFilter.setLabel("Filter by Status");
        statusFilter.setItems("All", "DRAFT", "APPROVED", "REJECTED");
        statusFilter.setValue("All");
        statusFilter.addValueChangeListener(e -> {
            String val = e.getValue();
            if (val == null || "All".equals(val)) {
                grid.setItems(certificateService.findAll());
            } else {
                CertificateStatus status = CertificateStatus.valueOf(val);
                grid.setItems(certificateService.findAll().stream().filter(c -> status.equals(c.getStatus())).toList());
            }
        });

        Button generateBtn = new Button("Generate Certificate", e -> getUI().ifPresent(ui -> ui.navigate("certificates/generate")));
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(statusFilter, generateBtn);
        toolbar.setAlignItems(Alignment.END);

        grid.setItems(certificateService.findAll());

        add(title, toolbar, grid);
        setSizeFull();
        setPadding(true);
        expand(grid);
    }
}
