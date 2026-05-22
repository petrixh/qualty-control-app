package com.example.ui.views;

import com.example.model.Batch;
import com.example.model.BatchStatus;
import com.example.model.CertificateOfAnalysis;
import com.example.service.BatchService;
import com.example.service.CertificateService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import org.springframework.security.core.context.SecurityContextHolder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.PermitAll;

@Route("certificates/generate")
@PageTitle("Generate Certificate | Quality Control")
@PermitAll
public class CertificateGenerateView extends VerticalLayout {

    public CertificateGenerateView(CertificateService certificateService, BatchService batchService) {
        H2 title = new H2("Generate Certificate of Analysis");

        ComboBox<Batch> batchCombo = new ComboBox<>("Select Batch (PASSED status only)");
        batchCombo.setItems(batchService.findAll().stream()
                .filter(b -> b.getStatus() == BatchStatus.PASSED)
                .toList());
        batchCombo.setItemLabelGenerator(b -> b.getBatchNumber() + " - " + b.getProductName());
        batchCombo.setRequired(true);
        batchCombo.setWidth("400px");

        Paragraph hint = new Paragraph("Only batches with PASSED status are eligible for certificate generation.");
        hint.getStyle().set("color", "var(--vaadin-secondary-text-color)");

        Button generateBtn = new Button("Generate Certificate", e -> {
            if (batchCombo.isEmpty()) {
                Notification.show("Please select a batch", 3000, Notification.Position.MIDDLE);
                return;
            }
            Batch batch = batchCombo.getValue();
            if (!certificateService.canCertify(batch)) {
                Notification.show("This batch has open critical defects and cannot be certified.", 4000, Notification.Position.MIDDLE);
                return;
            }
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            CertificateOfAnalysis cert = certificateService.generateForBatch(batch.getBatchId(), username);
            Notification n = Notification.show("Certificate " + cert.getCertificateNumber() + " generated!", 3000, Notification.Position.MIDDLE);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
            getUI().ifPresent(ui -> ui.navigate("certificates/" + cert.getCertificateId()));
        });
        generateBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> getUI().ifPresent(ui -> ui.navigate("certificates")));

        HorizontalLayout buttons = new HorizontalLayout(generateBtn, cancelBtn);

        add(title, hint, batchCombo, buttons);
        setPadding(true);
        setSpacing(true);
    }
}
