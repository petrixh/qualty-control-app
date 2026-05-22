package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class StatisticalDataPoint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long dataPointId;
    private Double measurementValue;
    private LocalDateTime dateRecorded;

    @ManyToOne
    @JoinColumn(name = "checklist_item_id")
    private InspectionChecklistItem checklistItem;

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private Batch batch;

    public StatisticalDataPoint() {}

    public Long getDataPointId() { return dataPointId; }
    public void setDataPointId(Long dataPointId) { this.dataPointId = dataPointId; }

    public Double getMeasurementValue() { return measurementValue; }
    public void setMeasurementValue(Double measurementValue) { this.measurementValue = measurementValue; }

    public LocalDateTime getDateRecorded() { return dateRecorded; }
    public void setDateRecorded(LocalDateTime dateRecorded) { this.dateRecorded = dateRecorded; }

    public InspectionChecklistItem getChecklistItem() { return checklistItem; }
    public void setChecklistItem(InspectionChecklistItem checklistItem) { this.checklistItem = checklistItem; }

    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }
}
