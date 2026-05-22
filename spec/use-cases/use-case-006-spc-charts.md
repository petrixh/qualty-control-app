# UC-006: View Statistical Process Control Charts

---

**As a** Quality Manager or Operations Manager, **I want to** view statistical process control charts **so that** I can monitor process trends, identify variations, and make data-driven decisions for process improvement.

**Status:** Pending
**Date:** 2024-01-01

---

## Main Flow

- I navigate to the Statistical Process Control section
- I select a product code and measurement parameter (checklist item)
- The system displays an SPC chart showing historical measurement data
- The chart includes control limits (UCL, LCL) and trend lines
- I can select a date range to analyze specific production periods
- I can view data points colored by batch or supplier
- I can identify out-of-control points and investigate associated batches
- I can export the chart and data for reporting or analysis

---

## Business Rules

| ID | Rule |
|----|------|
| BR-01 | Control limits are calculated from historical data (mean ± 3 sigma) |
| BR-02 | Charts display at least 20 data points for statistical relevance |
| BR-03 | Out-of-control points are highlighted for investigation |
| BR-04 | Data points can be traced back to specific batches and suppliers |
| BR-05 | Charts update automatically as new inspection data is recorded |

---

## Acceptance Criteria

- [ ] Manager can select product and measurement parameter for analysis
- [ ] SPC chart displays historical measurement data with trend
- [ ] Control limits (UCL, LCL) are clearly marked on chart
- [ ] Out-of-control or near-limit points are visually highlighted
- [ ] Chart includes ability to filter by date range
- [ ] Data points are traceable to specific batches
- [ ] Chart can be exported for reporting
- [ ] Multiple chart types are available (X-bar, R-chart, individuals)

---

## Tests

- [ ] `SPCChartDisplayTest` — verifies chart rendering and data accuracy
- [ ] `ControlLimitCalculationTest` — confirms correct calculation of control limits
- [ ] `DataTraceabilityTest` — validates ability to trace data to batches and suppliers

---

## UI / Routes

Statistical process control dashboard and chart views.

| Route | Access | Notes |
|-------|--------|-------|
| `/spc` | authenticated | SPC dashboard with chart selection |
| `/spc/chart/{productCode}` | authenticated | View SPC chart for product and parameter |
