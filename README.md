# Quality Control System

A supplier quality management application for tracking batch inspections, defects, non-conformances, corrective actions, and certificates of analysis.

Built with **Vaadin 25 + Spring Boot 4**, running on Java 21.

## Screenshots

### Batch Inspection
Select a pending batch, work through the checklist items (measurements with tolerances and pass/fail checks), and submit the result — the batch status updates automatically to PASSED or FAILED.

![Inspection Form](screenshots/readme/inspection-form.png)

### Defect Log
Log and track defects against batches. Critical defects are highlighted and block certificate generation until resolved.

![Defect Log](screenshots/readme/defect-list.png)

### Statistical Process Control Charts
Select a product and measurement item to generate an SPC chart with mean, UCL, and LCL reference lines.

![SPC Dashboard](screenshots/readme/spc-dashboard.png)

### Non-Conformance Reports
Raise NCRs against suppliers, link them to related defects, and track them through to closure.

![Non-Conformance Reports](screenshots/readme/ncr-list.png)

## Getting Started

```bash
./mvnw          # Start the app on http://localhost:8080
./mvnw test     # Run all tests
```

Log in with `inspector` / `inspector` or `manager` / `manager`.

## Features

| Module | Description |
|--------|-------------|
| **Inspections** | Checklist-based batch inspection with measurement tolerances |
| **Defects** | Defect logging with severity classification (Critical → Minor) |
| **Batches** | Full batch traceability — supplier, status, inspection history |
| **NCR** | Non-conformance reports linked to suppliers and defects |
| **Corrective Actions** | Action tracking from assignment through verification |
| **SPC Charts** | Statistical process control charts with UCL/LCL limits |
| **Certificates of Analysis** | Generate and approve CoAs for passed batches |

## Tech Stack

- [Vaadin 25](https://vaadin.com) — server-side Java UI (Flow, Aura theme)
- Spring Boot 4 — application framework
- Spring Data JPA + H2 — persistence (in-memory, resets on restart)
- Spring Security — authentication
