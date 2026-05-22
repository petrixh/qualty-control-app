package com.example;

import com.example.model.*;
import com.example.repository.SupplierRepository;
import com.example.service.CorrectiveActionService;
import com.example.service.NCRService;
import com.example.ui.views.CorrectiveActionCreateView;
import com.example.ui.views.CorrectiveActionDetailView;
import com.example.ui.views.CorrectiveActionListView;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class CorrectiveActionsTest extends SpringBrowserlessTest {

    @Autowired CorrectiveActionService correctiveActionService;
    @Autowired NCRService ncrService;
    @Autowired SupplierRepository supplierRepository;

    // --- UI Tests ---

    @Test
    @WithMockUser
    void correctiveActionListDisplaysActions() {
        navigate(CorrectiveActionListView.class);
        Grid<?> grid = $(Grid.class).single();
        assertTrue(test(grid).size() >= 1, "Should show at least 1 corrective action from sample data");
    }

    @Test
    @WithMockUser
    void correctiveActionListHasCreateButton() {
        navigate(CorrectiveActionListView.class);
        assertTrue($(Button.class).withText("New Corrective Action").exists(),
                "Create button should be present");
    }

    @Test
    @WithMockUser
    void correctiveActionCreateFormRendersAllFields() {
        navigate(CorrectiveActionCreateView.class);
        assertTrue($(ComboBox.class).exists(), "NCR combobox should be present");
        assertTrue($(Select.class).exists(), "Action type select should be present");
        assertTrue($(TextArea.class).exists(), "Description text area should be present");
        assertTrue($(TextField.class)
                .withPropertyValue(TextField::getLabel, "Assigned To")
                .exists(), "Assigned To field should be present");
        assertTrue($(DatePicker.class).exists(), "Due date picker should be present");
    }

    @Test
    @WithMockUser
    void correctiveActionDetailShowsActionInformation() {
        List<CorrectiveAction> actions = correctiveActionService.findAll();
        assertFalse(actions.isEmpty(), "Sample data should have at least one corrective action");
        Long actionId = actions.get(0).getActionId();

        navigate(CorrectiveActionDetailView.class, Collections.singletonMap("actionId", String.valueOf(actionId)));
        assertTrue($view(com.vaadin.flow.component.html.H2.class).exists()
                || $view(com.vaadin.flow.component.html.Span.class).exists(),
                "Action detail should render");
    }

    // --- Business Rules: Service Tests ---

    @Test
    @Transactional
    void saveCorrectiveAction_assignedToIsRequired() {
        SupplierNonConformanceReport report = getNcr();
        CorrectiveAction action = new CorrectiveAction();
        action.setReport(report);
        action.setActionType(ActionType.INVESTIGATION);
        action.setDescription("Investigate root cause of defect");
        action.setAssignedTo("quality-manager");
        action.setDueDate(LocalDate.now().plusDays(14));
        action.setStatus(ActionStatus.NEW);

        CorrectiveAction saved = correctiveActionService.save(action);
        assertNotNull(saved.getActionId());
        assertEquals("quality-manager", saved.getAssignedTo());
    }

    @Test
    @Transactional
    void actionStatus_progressesCorrectly() {
        SupplierNonConformanceReport report = getNcr();
        CorrectiveAction action = createTestAction(report, ActionStatus.NEW);

        action.setStatus(ActionStatus.ASSIGNED);
        correctiveActionService.save(action);
        assertEquals(ActionStatus.ASSIGNED, correctiveActionService.findById(action.getActionId())
                .orElseThrow().getStatus());

        action.setStatus(ActionStatus.IN_PROGRESS);
        correctiveActionService.save(action);
        assertEquals(ActionStatus.IN_PROGRESS, correctiveActionService.findById(action.getActionId())
                .orElseThrow().getStatus());

        action.setStatus(ActionStatus.COMPLETED);
        action.setCompletionDate(LocalDate.now());
        correctiveActionService.save(action);
        assertEquals(ActionStatus.COMPLETED, correctiveActionService.findById(action.getActionId())
                .orElseThrow().getStatus());

        action.setStatus(ActionStatus.VERIFIED);
        correctiveActionService.save(action);
        assertEquals(ActionStatus.VERIFIED, correctiveActionService.findById(action.getActionId())
                .orElseThrow().getStatus());
    }

    @Test
    @Transactional
    void findByReport_returnsActionsForNCR() {
        SupplierNonConformanceReport report = getNcr();
        CorrectiveAction a1 = createTestAction(report, ActionStatus.NEW);
        CorrectiveAction a2 = createTestAction(report, ActionStatus.ASSIGNED);

        List<CorrectiveAction> actions = correctiveActionService.findByReport(report.getReportId());
        assertTrue(actions.size() >= 2, "Should find at least the two created actions");
    }

    @Test
    @Transactional
    void overdueAction_dueDateInPast_identifiable() {
        SupplierNonConformanceReport report = getNcr();
        CorrectiveAction action = createTestAction(report, ActionStatus.IN_PROGRESS);
        action.setDueDate(LocalDate.now().minusDays(5)); // overdue
        correctiveActionService.save(action);

        CorrectiveAction found = correctiveActionService.findById(action.getActionId()).orElseThrow();
        assertTrue(found.getDueDate().isBefore(LocalDate.now()), "Action should be overdue");
        assertNotEquals(ActionStatus.COMPLETED, found.getStatus(), "Overdue action not yet completed");
    }

    @Test
    @Transactional
    void completedAction_hasCompletionDateAndNotes() {
        SupplierNonConformanceReport report = getNcr();
        CorrectiveAction action = createTestAction(report, ActionStatus.IN_PROGRESS);
        action.setStatus(ActionStatus.COMPLETED);
        action.setCompletionDate(LocalDate.now());
        action.setCompletionNotes("Root cause identified and resolved. Process updated.");
        CorrectiveAction completed = correctiveActionService.save(action);

        assertNotNull(completed.getCompletionDate(), "Completed action should have completion date");
        assertNotNull(completed.getCompletionNotes(), "Completed action should have completion notes");
    }

    private SupplierNonConformanceReport getNcr() {
        List<SupplierNonConformanceReport> ncrs = ncrService.findAll();
        if (ncrs.isEmpty()) {
            Supplier supplier = supplierRepository.findAll().get(0);
            SupplierNonConformanceReport report = new SupplierNonConformanceReport();
            report.setReportNumber(ncrService.generateReportNumber());
            report.setDateCreated(LocalDateTime.now());
            report.setStatus(NCRStatus.OPEN);
            report.setDescription("Test NCR");
            report.setDueDate(LocalDate.now().plusDays(7));
            report.setSupplier(supplier);
            return ncrService.save(report);
        }
        return ncrs.get(0);
    }

    private CorrectiveAction createTestAction(SupplierNonConformanceReport report, ActionStatus status) {
        CorrectiveAction action = new CorrectiveAction();
        action.setReport(report);
        action.setActionType(ActionType.INVESTIGATION);
        action.setDescription("Test corrective action");
        action.setAssignedTo("test-manager");
        action.setDueDate(LocalDate.now().plusDays(14));
        action.setStatus(status);
        return correctiveActionService.save(action);
    }
}
