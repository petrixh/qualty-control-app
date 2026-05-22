package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class DefectLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long defectId;
    private String defectCode;

    @Enumerated(EnumType.STRING)
    private DefectType defectType;

    @Enumerated(EnumType.STRING)
    private DefectSeverity severity;

    @Column(length = 2000)
    private String description;
    private LocalDateTime dateLogged;

    @Enumerated(EnumType.STRING)
    private DefectStatus status;

    private String loggedBy;

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private Batch batch;

    public DefectLog() {}

    public Long getDefectId() { return defectId; }
    public void setDefectId(Long defectId) { this.defectId = defectId; }

    public String getDefectCode() { return defectCode; }
    public void setDefectCode(String defectCode) { this.defectCode = defectCode; }

    public DefectType getDefectType() { return defectType; }
    public void setDefectType(DefectType defectType) { this.defectType = defectType; }

    public DefectSeverity getSeverity() { return severity; }
    public void setSeverity(DefectSeverity severity) { this.severity = severity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getDateLogged() { return dateLogged; }
    public void setDateLogged(LocalDateTime dateLogged) { this.dateLogged = dateLogged; }

    public DefectStatus getStatus() { return status; }
    public void setStatus(DefectStatus status) { this.status = status; }

    public String getLoggedBy() { return loggedBy; }
    public void setLoggedBy(String loggedBy) { this.loggedBy = loggedBy; }

    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    @Override
    public String toString() {
        return defectCode != null ? defectCode : "";
    }
}
