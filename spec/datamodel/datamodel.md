# Data Model

> Entity definitions and relationships. Evolves as features are added.

| Entity | Key Fields | Relationships |
|--------|-----------|---------------:|
| **Batch** | batchId, batchNumber, productCode, productName, manufacturingDate, expiryDate, quantity, status | Has many InspectionChecklistItems; Has many DefectLogs; Has one Supplier |
| **InspectionChecklist** | checklistId, checklistName, productCode, version, status | Has many InspectionChecklistItems |
| **InspectionChecklistItem** | itemId, checklistId, sequence, itemName, itemType, specification, toleranceMin, toleranceMax | Belongs to Batch; Belongs to InspectionChecklist |
| **DefectLog** | defectId, batchId, defectCode, defectType, severity, description, dateLogged, status | Belongs to Batch; Has one SupplierNonConformanceReport |
| **SupplierNonConformanceReport** | reportId, supplierId, defectId, dateCreated, status, description, rootCause, actionRequired | Belongs to Supplier; Belongs to DefectLog; Has many CorrectiveActions |
| **CorrectiveAction** | actionId, reportId, actionType, description, assignedTo, dueDate, status, completionDate | Belongs to SupplierNonConformanceReport |
| **Supplier** | supplierId, supplierName, supplierCode, contactPerson, status | Has many Batches; Has many SupplierNonConformanceReports |
| **StatisticalDataPoint** | dataPointId, checklistItemId, measurementValue, dateRecorded, batchId | References InspectionChecklistItem; References Batch |
| **CertificateOfAnalysis** | certificateId, batchId, dateCreated, approvedBy, approvalDate, status | References Batch |
