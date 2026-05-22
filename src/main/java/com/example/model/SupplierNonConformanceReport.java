package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class SupplierNonConformanceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;
    private String reportNumber;
    private LocalDateTime dateCreated;

    @Enumerated(EnumType.STRING)
    private NCRStatus status;

    @Column(length = 2000)
    private String description;

    @Column(length = 2000)
    private String rootCause;

    @Column(length = 2000)
    private String actionRequired;

    private LocalDate dueDate;

    @ManyToOne
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @ManyToOne
    @JoinColumn(name = "defect_id")
    private DefectLog defectLog;

    public SupplierNonConformanceReport() {}

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }

    public String getReportNumber() { return reportNumber; }
    public void setReportNumber(String reportNumber) { this.reportNumber = reportNumber; }

    public LocalDateTime getDateCreated() { return dateCreated; }
    public void setDateCreated(LocalDateTime dateCreated) { this.dateCreated = dateCreated; }

    public NCRStatus getStatus() { return status; }
    public void setStatus(NCRStatus status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getRootCause() { return rootCause; }
    public void setRootCause(String rootCause) { this.rootCause = rootCause; }

    public String getActionRequired() { return actionRequired; }
    public void setActionRequired(String actionRequired) { this.actionRequired = actionRequired; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public Supplier getSupplier() { return supplier; }
    public void setSupplier(Supplier supplier) { this.supplier = supplier; }

    public DefectLog getDefectLog() { return defectLog; }
    public void setDefectLog(DefectLog defectLog) { this.defectLog = defectLog; }

    @Override
    public String toString() {
        return reportNumber != null ? reportNumber : "";
    }
}
