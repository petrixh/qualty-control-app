# UC-005: Manage Corrective Action Workflows

---

**As a** Quality Manager, **I want to** create, assign, and track corrective actions **so that** quality issues are systematically addressed and resolved with accountability.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Corrective Actions section
- I view a list of open NCRs and defects requiring corrective action
- I create a corrective action by specifying the action type (investigation, product recall, process change, supplier action)
- I assign the action to a responsible person or team
- I set a due date for completion
- I specify expected outcomes and acceptance criteria
- I submit the action
- The system tracks status and sends reminder notifications as due dates approach
- Responsible person updates the action with progress and evidence of completion
- Action is marked complete and archived

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Each corrective action must be assigned to a person with clear accountability |
| BR-02 | Action status workflow: New → Assigned → In Progress → Completed → Verified |
| BR-03 | Overdue actions are flagged and escalated |
| BR-04 | Actions include documentation of implementation and effectiveness verification |
| BR-05 | Completed actions are retained for regulatory audit trail |

---

## Acceptance Criteria

- [ ] Quality Manager can create corrective actions linked to NCRs or defects
- [ ] Action assignment to responsible person is mandatory
- [ ] Due date is tracked with automatic escalation for overdue items
- [ ] System displays action status and progress updates
- [ ] Responsible person can update action with completion evidence
- [ ] Manager can approve or reject completed actions
- [ ] Completed actions are archived with full audit trail

---

## Tests

- [ ] `CorrectiveActionCreationTest` — covers action creation and assignment
- [ ] `ActionStatusWorkflowTest` — verifies status transitions and tracking
- [ ] `OverdueActionEscalationTest` — confirms overdue alerts are triggered

---

## UI / Routes

Corrective action creation, assignment, and tracking views.

| Route | Access | Notes |
|-------|--------|-------|
| `/corrective-actions` | authenticated | View all corrective actions with status |
| `/corrective-actions/create` | authenticated | Create new corrective action |
| `/corrective-actions/{actionId}` | authenticated | View and update corrective action |
