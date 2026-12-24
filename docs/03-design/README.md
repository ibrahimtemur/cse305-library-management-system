<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Directory index for software architecture, design spikes, Sprint 1+2 UML diagrams, and Stitch UI design documentation.
-->
# 03 — Architecture & Design (`docs/03-design`)

Contains architectural design spikes, Sprint 1 & Sprint 2 UML System Sequence Diagrams (SSDs), updated Sprint 1+2 Design Class Diagrams (DCDs), GoF/GRASP design notes, and Stitch UI design artifacts.

## Contents

| Artifact | Purpose | Status |
|---|---|---|
| [`SPRINT1_SSD.md`](SPRINT1_SSD.md) | Sprint 1 black-box System Sequence Diagrams (`LMS-003` Login/RBAC, `LMS-004` Catalog Search/Detail, `LMS-005a` Book CRUD, `LMS-005b` Copy Lifecycle & `BR-017`) | Complete (4 SSDs) |
| [`SPRINT2_SSD.md`](SPRINT2_SSD.md) | Sprint 2 black-box System Sequence Diagrams (`LMS-006` Member Mgmt, `LMS-007` Checkout, `LMS-009` Overdue Fines, `LMS-010` Return, `LMS-013` Self-Service & Inspection) + Sprint 1+2 traceability matrix | Complete (5 new SSDs) |
| [`SPRINT1_DCD.md`](SPRINT1_DCD.md) | Historical Sprint 1 white-box Design Class Diagrams (frozen baseline for HW03) | Complete (3 DCDs) |
| [`SPRINT2_DCD.md`](SPRINT2_DCD.md) | Updated Sprint 1+2 white-box Design Class Diagrams (`DCD-1`, `DCD-2a`, `DCD-2b` updated + `DCD-3a`, `DCD-3b`, `DCD-3c` new) grounded in `src/main/java` | Complete (6 DCDs) |
| [`images/`](images/README.md) | Mermaid `.mmd` sources and pre-rendered `.svg`/`.png` exports for all 15 Sprint 1+2 SSD & DCD diagrams | Complete (15 `.mmd` + 30 exports) |
| [`SPIKE_LMS-008.md`](SPIKE_LMS-008.md) | `LMS-008` / `DEC-31` design spike: lost-copy compensation tracking (`LostCompensation`, Option A3), reservation terminal states (`FULFILLED`/`CANCELLED`/`EXPIRED`), `Notification` entity (Option B3), Mermaid state/ER diagrams, and Sprint 3 `EnumValuesTest`/estimate impact | Complete (`DEC-31`, `T-008-4` approved) |
| [`ui/`](ui/README.md) | Stitch MCP unified design system (`ADU LMS Academic Blue & Teal`), `UI_GUIDE.md`, `STITCH_PROJECT.md`, and 22 exported HTML/PNG prototypes across Sprints 1–3 | Complete (`DEC-26`) |
