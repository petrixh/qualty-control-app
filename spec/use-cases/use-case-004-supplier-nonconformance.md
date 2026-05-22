# UC-004: Create Supplier Non-Conformance Report

---

**As a** Quality Manager or Supplier Coordinator, **I want to** create and manage supplier non-conformance reports **so that** supplier performance issues are formally documented and tracked for resolution.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Non-Conformance Reports section
- I create a new report by selecting a supplier and associated defect
- I enter report details including description of the issue and preliminary root cause
- I specify the action required from the supplier (e.g., replacement, refund, investigation)
- I set a due date for supplier response
- I submit the report
- The system records the report with status "Open" and assigns it a reference number
- A notification is sent to the supplier coordinator for follow-up

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Each NCR is linked to a specific supplier and defect |
| BR-02 | NCR status workflow: Open → In Progress → Closed |
| BR-03 | NCR includes supplier contact information for communication |
| BR-04 | Each NCR generates a unique reference number for tracking |
| BR-05 | Multiple corrective actions can be linked to one NCR |

---

## Acceptance Criteria

- [ ] Quality Manager can create NCR by selecting supplier and defect
- [ ] NCR form includes description, root cause, and required action
- [ ] System generates unique NCR reference number
- [ ] Due date is mandatory and tracked
- [ ] NCR status is visible and updated as actions progress
- [ ] Supplier information is included in report
- [ ] Report can be viewed, edited, and tracked through completion

---

## Tests

- [ ] `CreateNCRTest` — covers NCR creation and reference number generation
- [ ] `NCRStatusTrackingTest` — verifies status workflow progression
- [ ] `NCRSupplierLinkTest` — confirms supplier information is correctly associated

---

## UI / Routes

Non-conformance report creation and management views.

| Route | Access | Notes |
|-------|--------|-------|
| `/ncr` | authenticated | View NCR list with status filters |
| `/ncr/create` | authenticated | Create new non-conformance report |
| `/ncr/{reportId}` | authenticated | View and manage NCR details |
