package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class InspectionChecklistItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long itemId;
    private Integer sequence;
    private String itemName;

    @Enumerated(EnumType.STRING)
    private ItemType itemType;

    private String specification;
    private Double toleranceMin;
    private Double toleranceMax;

    @ManyToOne
    @JoinColumn(name = "checklist_id")
    private InspectionChecklist checklist;

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private Batch batch;

    private Double measuredValue;
    private Boolean passed;
    private LocalDateTime inspectedAt;
    private String inspectedBy;

    public InspectionChecklistItem() {}

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }

    public Integer getSequence() { return sequence; }
    public void setSequence(Integer sequence) { this.sequence = sequence; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public ItemType getItemType() { return itemType; }
    public void setItemType(ItemType itemType) { this.itemType = itemType; }

    public String getSpecification() { return specification; }
    public void setSpecification(String specification) { this.specification = specification; }

    public Double getToleranceMin() { return toleranceMin; }
    public void setToleranceMin(Double toleranceMin) { this.toleranceMin = toleranceMin; }

    public Double getToleranceMax() { return toleranceMax; }
    public void setToleranceMax(Double toleranceMax) { this.toleranceMax = toleranceMax; }

    public InspectionChecklist getChecklist() { return checklist; }
    public void setChecklist(InspectionChecklist checklist) { this.checklist = checklist; }

    public Batch getBatch() { return batch; }
    public void setBatch(Batch batch) { this.batch = batch; }

    public Double getMeasuredValue() { return measuredValue; }
    public void setMeasuredValue(Double measuredValue) { this.measuredValue = measuredValue; }

    public Boolean getPassed() { return passed; }
    public void setPassed(Boolean passed) { this.passed = passed; }

    public LocalDateTime getInspectedAt() { return inspectedAt; }
    public void setInspectedAt(LocalDateTime inspectedAt) { this.inspectedAt = inspectedAt; }

    public String getInspectedBy() { return inspectedBy; }
    public void setInspectedBy(String inspectedBy) { this.inspectedBy = inspectedBy; }
}
