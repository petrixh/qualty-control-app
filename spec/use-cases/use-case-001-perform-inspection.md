# UC-001: Perform Inspection Using Checklist

> Copy this template for each feature as `use-case-NNN-short-name.md`.
> Replace all `[bracketed text]` with your content.

---

**As a** Quality Inspector, **I want to** perform inspections using predefined checklists **so that** I can systematically verify product quality and document compliance.

**Status:** Pending
**Date:** 2024-01-01

> A use case cannot be marked as **Implemented** unless all criteria in the `/implement-use-case` skill are fulfilled.

---

## Main Flow

- I navigate to the Inspection section and see a list of batches awaiting inspection
- I select a batch to inspect
- The system loads the inspection checklist for that batch's product
- I see each checklist item with its specification and tolerance limits
- For each item, I record the measured value or pass/fail result
- If a value is outside tolerance, the system highlights it as a potential defect
- After completing all items, I submit the inspection
- The system saves the inspection results and updates the batch status

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | All checklist items must be completed before inspection can be submitted |
| BR-02 | Measured values outside tolerance limits are automatically flagged as defects |
| BR-03 | Each inspection records the inspector name, date, and time |
| BR-04 | Inspection checklists are version-controlled by product code |
| BR-05 | A batch can have multiple inspection records over time |

---

## Acceptance Criteria

- [ ] Quality Inspector can select a batch and load the appropriate inspection checklist
- [ ] Inspection form displays all checklist items with specification and tolerance details
- [ ] Inspector can record measurement values or pass/fail status for each item
- [ ] System validates that all required fields are completed before submission
- [ ] Out-of-tolerance values are flagged and highlighted visually
- [ ] System saves inspection with timestamp and inspector identification
- [ ] Inspection history is retrievable for auditing purposes

---

## Tests

- [ ] `PerformInspectionTest` — covers main flow of loading, completing, and submitting inspection
- [ ] `InspectionValidationTest` — verifies required fields validation and out-of-tolerance detection
- [ ] `InspectionHistoryTest` — confirms inspection records are saved and retrievable

---

## UI / Routes

Inspection form with dynamic checklist items based on batch product type.

| Route | Access | Notes |
|-------|--------|-------|
| `/inspection` | authenticated | View list of batches awaiting inspection |
| `/inspection/{batchId}` | authenticated | Perform inspection for specific batch |
