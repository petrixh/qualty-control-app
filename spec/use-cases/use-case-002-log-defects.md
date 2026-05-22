# UC-002: Log Defects

---

**As a** Quality Inspector, **I want to** log defects discovered during production or inspection **so that** quality issues are documented and tracked for corrective action.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Defect Logging section
- I select the batch where the defect was discovered
- I see a form to log defect details
- I enter defect code, type (e.g., visual, dimensional, material), severity (critical, major, minor), and detailed description
- I associate the defect with specific inspection checklist items if applicable
- I submit the defect log
- The system records the defect with timestamp and my user information
- A notification is triggered for quality management review

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | All defects must be assigned a severity level |
| BR-02 | Defect codes are predefined and standardized |
| BR-03 | Critical defects trigger immediate escalation |
| BR-04 | Each defect is linked to a batch for traceability |
| BR-05 | Defect status progresses: New → Under Investigation → Resolved |

---

## Acceptance Criteria

- [ ] Quality Inspector can select a batch and open the defect logging form
- [ ] Form includes fields for defect code, type, severity, and description
- [ ] Severity level is mandatory and options are: Critical, Major, Minor
- [ ] System validates that required fields are completed
- [ ] Defect is saved with timestamp and inspector identification
- [ ] Critical defects generate a system notification
- [ ] Defect can be linked to specific inspection checklist items
- [ ] Logged defects are retrievable in defect history and reports

---

## Tests

- [ ] `LogDefectTest` — covers defect logging flow and form submission
- [ ] `DefectValidationTest` — verifies required fields and severity assignment
- [ ] `CriticalDefectNotificationTest` — confirms critical defects trigger notifications

---

## UI / Routes

Defect logging form with batch selection, severity level, and free-text description.

| Route | Access | Notes |
|-------|--------|-------|
| `/defects` | authenticated | View defect log list |
| `/defects/log` | authenticated | Create new defect entry |
| `/defects/{defectId}` | authenticated | View defect details |
