package com.example.ui.views;

import com.example.model.ActionStatus;
import com.example.model.CorrectiveAction;
import com.example.service.CorrectiveActionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("corrective-actions")
@PageTitle("Corrective Actions | Quality Control")
@PermitAll
public class CorrectiveActionListView extends VerticalLayout {

    public CorrectiveActionListView(CorrectiveActionService correctiveActionService) {
        H2 title = new H2("Corrective Actions");

        Grid<CorrectiveAction> grid = new Grid<>(CorrectiveAction.class, false);
        grid.addColumn(a -> a.getActionType() != null ? a.getActionType().name() : "").setHeader("Type").setSortable(true);
        grid.addColumn(a -> a.getReport() != null ? a.getReport().getReportNumber() : "").setHeader("NCR").setSortable(true);
        grid.addColumn(CorrectiveAction::getAssignedTo).setHeader("Assigned To").setSortable(true);
        grid.addComponentColumn(a -> {
            Span badge = new Span(a.getStatus() != null ? a.getStatus().name() : "");
            badge.getStyle()
                    .set("border-radius", "var(--vaadin-border-radius-m)")
                    .set("padding", "2px 8px")
                    .set("font-size", "0.8em")
                    .set("font-weight", "bold");
            if (a.getStatus() == ActionStatus.VERIFIED) {
                badge.getStyle().set("background-color", "#ccffcc").set("color", "#006600");
            } else if (a.getStatus() == ActionStatus.COMPLETED) {
                badge.getStyle().set("background-color", "#cceecc").set("color", "#004400");
            } else if (a.getStatus() == ActionStatus.IN_PROGRESS) {
                badge.getStyle().set("background-color", "#cce5ff").set("color", "#004080");
            } else if (a.getStatus() == ActionStatus.ASSIGNED) {
                badge.getStyle().set("background-color", "#fff3cd").set("color", "#856404");
            } else {
                badge.getStyle().set("background-color", "#f8d7da").set("color", "#721c24");
            }
            return badge;
        }).setHeader("Status").setSortable(true);
        grid.addColumn(a -> a.getDueDate() != null ? a.getDueDate().toString() : "").setHeader("Due Date").setSortable(true);
        grid.addItemClickListener(e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions/" + e.getItem().getActionId())));

        Button createBtn = new Button("New Corrective Action", e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions/create")));
        createBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(createBtn);

        grid.setItems(correctiveActionService.findAll());

        add(title, toolbar, grid);
        setSizeFull();
        setPadding(true);
        expand(grid);
    }
}
