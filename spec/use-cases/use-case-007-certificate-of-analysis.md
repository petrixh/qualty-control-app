# UC-007: Generate and Approve Certificate of Analysis

---

**As a** Quality Manager, **I want to** generate and approve certificates of analysis **so that** batches can be released with documented proof of quality conformance.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Certificates of Analysis section
- I search for a batch ready for certification
- I generate a certificate by selecting the batch
- The system compiles all inspection results, measurements, and test data for the batch
- The certificate displays batch information, product specifications, measured values, and pass/fail status
- I review the certificate data for accuracy
- I approve the certificate if all quality criteria are met
- The system records approval with my name, title, and approval date
- A signed certificate (PDF) is generated and stored for distribution to customers
- The batch status is updated to "Certified" or "Released"

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Only batches with all inspections completed can be certified |
| BR-02 | Batches with critical defects cannot be certified without explicit override and justification |
| BR-03 | Certificate includes all relevant inspection data and measurements |
| BR-04 | Certificate approval requires Quality Manager or authorized role |
| BR-05 | Approved certificates are immutable and include approval timestamp |
| BR-06 | Certificate includes regulatory information per product standards |

---

## Acceptance Criteria

- [ ] Quality Manager can select a batch and generate certificate
- [ ] Certificate displays all inspection results and measurement data
- [ ] System validates that batch meets quality criteria for certification
- [ ] Manager can review and approve certificate
- [ ] Approval includes manager name, title, and timestamp
- [ ] Approved certificate can be exported as PDF
- [ ] Certificate history is maintained for audit trail
- [ ] Batch status is updated upon certification

---

## Tests

- [ ] `CertificateGenerationTest` — verifies certificate creation and data compilation
- [ ] `CertificateApprovalTest` — confirms approval workflow and signature recording
- [ ] `CertificatePDFExportTest` — validates PDF generation and content accuracy

---

## UI / Routes

Certificate generation and approval views.

| Route | Access | Notes |
|-------|--------|-------|
| `/certificates` | authenticated | View certificates and approval queue |
| `/certificates/generate` | authenticated | Generate certificate for batch |
| `/certificates/{certificateId}` | authenticated | View and approve certificate |
