package com.example.ui.views;

import com.example.model.ActionStatus;
import com.example.model.CorrectiveAction;
import com.example.service.CorrectiveActionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

import java.time.LocalDate;

@Route("corrective-actions/:actionId")
@PageTitle("Corrective Action | Quality Control")
@PermitAll
public class CorrectiveActionDetailView extends VerticalLayout implements BeforeEnterObserver {

    private final CorrectiveActionService correctiveActionService;
    private Long actionId;
    private final H2 title = new H2();
    private final FormLayout detailForm = new FormLayout();
    private final HorizontalLayout actionButtons = new HorizontalLayout();

    public CorrectiveActionDetailView(CorrectiveActionService correctiveActionService) {
        this.correctiveActionService = correctiveActionService;
        Button backBtn = new Button("Back", e -> getUI().ifPresent(ui -> ui.navigate("corrective-actions")));
        add(backBtn, title, detailForm, actionButtons);
        setPadding(true);
        setSpacing(true);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        actionId = Long.parseLong(event.getRouteParameters().get("actionId").orElse("0"));
        loadAction();
    }

    private void loadAction() {
        detailForm.removeAll();
        actionButtons.removeAll();

        correctiveActionService.findById(actionId).ifPresentOrElse(action -> {
            title.setText("Corrective Action #" + action.getActionId());
            detailForm.addFormItem(new Span(action.getActionType() != null ? action.getActionType().name() : ""), "Type");
            detailForm.addFormItem(new Span(action.getReport() != null ? action.getReport().getReportNumber() : ""), "NCR");
            detailForm.addFormItem(new Span(action.getAssignedTo() != null ? action.getAssignedTo() : ""), "Assigned To");
            detailForm.addFormItem(new Span(action.getStatus() != null ? action.getStatus().name() : ""), "Status");
            detailForm.addFormItem(new Span(action.getDueDate() != null ? action.getDueDate().toString() : ""), "Due Date");
            detailForm.addFormItem(new Span(action.getDescription() != null ? action.getDescription() : ""), "Description");
            if (action.getCompletionDate() != null) {
                detailForm.addFormItem(new Span(action.getCompletionDate().toString()), "Completed On");
            }
            if (action.getCompletionNotes() != null) {
                detailForm.addFormItem(new Span(action.getCompletionNotes()), "Completion Notes");
            }

            ActionStatus status = action.getStatus();
            if (status == ActionStatus.NEW || status == ActionStatus.ASSIGNED) {
                Button inProgressBtn = new Button("Mark In Progress", e -> updateStatus(ActionStatus.IN_PROGRESS));
                inProgressBtn.addThemeVariants(ButtonVariant.LUMO_CONTRAST);
                actionButtons.add(inProgressBtn);
            }
            if (status == ActionStatus.IN_PROGRESS) {
                Button completeBtn = new Button("Mark Complete", e -> {
                    correctiveActionService.findById(actionId).ifPresent(a -> {
                        a.setStatus(ActionStatus.COMPLETED);
                        a.setCompletionDate(LocalDate.now());
                        correctiveActionService.save(a);
                        Notification n = Notification.show("Marked as complete!", 3000, Notification.Position.MIDDLE);
                        n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
                        loadAction();
                    });
                });
                completeBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
                actionButtons.add(completeBtn);
            }
            if (status == ActionStatus.COMPLETED) {
                Button verifyBtn = new Button("Verify", e -> updateStatus(ActionStatus.VERIFIED));
                verifyBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
                actionButtons.add(verifyBtn);
            }
        }, () -> title.setText("Action not found"));
    }

    private void updateStatus(ActionStatus newStatus) {
        correctiveActionService.findById(actionId).ifPresent(action -> {
            action.setStatus(newStatus);
            correctiveActionService.save(action);
            Notification n = Notification.show("Status updated to " + newStatus.name(), 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            loadAction();
        });
    }
}
