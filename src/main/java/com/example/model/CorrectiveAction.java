package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class CorrectiveAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long actionId;

    @Enumerated(EnumType.STRING)
    private ActionType actionType;

    @Column(length = 2000)
    private String description;
    private String assignedTo;
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    private ActionStatus status;

    private LocalDate completionDate;

    @Column(length = 2000)
    private String completionNotes;

    @ManyToOne
    @JoinColumn(name = "report_id")
    private SupplierNonConformanceReport report;

    public CorrectiveAction() {}

    public Long getActionId() { return actionId; }
    public void setActionId(Long actionId) { this.actionId = actionId; }

    public ActionType getActionType() { return actionType; }
    public void setActionType(ActionType actionType) { this.actionType = actionType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String assignedTo) { this.assignedTo = assignedTo; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public ActionStatus getStatus() { return status; }
    public void setStatus(ActionStatus status) { this.status = status; }

    public LocalDate getCompletionDate() { return completionDate; }
    public void setCompletionDate(LocalDate completionDate) { this.completionDate = completionDate; }

    public String getCompletionNotes() { return completionNotes; }
    public void setCompletionNotes(String completionNotes) { this.completionNotes = completionNotes; }

    public SupplierNonConformanceReport getReport() { return report; }
    public void setReport(SupplierNonConformanceReport report) { this.report = report; }
}
