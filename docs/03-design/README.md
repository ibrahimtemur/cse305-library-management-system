<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Directory index for software architecture, design spikes, and Stitch UI design documentation.
-->
# 03 — Architecture & Design (`docs/03-design`)

Contains architectural design spikes, Sprint 1 UML System Sequence Diagrams (SSDs), Sprint 1 Design Class Diagrams (DCDs), GoF/GRASP design notes, and Stitch UI design artifacts. Sprint 1 UI prototypes, design diagrams, and architectural decisions are indexed below.

## Contents

| Artifact | Purpose | Status |
|---|---|---|
| [`SPRINT1_SSD.md`](SPRINT1_SSD.md) | Black-box System Sequence Diagrams (`LMS-003` Login/RBAC, `LMS-004` Catalog Search/Detail, `LMS-005a` Book CRUD, `LMS-005b` Copy Lifecycle & `BR-017`) with UC/BR traceability | Complete (4 SSDs) |
| [`SPRINT1_DCD.md`](SPRINT1_DCD.md) | White-box Design Class Diagrams (`DCD-1` Domain & Persistence, `DCD-2a` Web/Application/Security, `DCD-2b` GoF `BookCopyState` & `CopyLifecycleService`) grounded in `src/main/java` | Complete (3 DCDs) |
| [`images/`](images/README.md) | Mermaid `.mmd` sources and pre-rendered `.svg`/`.png` exports for all 7 Sprint 1 SSD & DCD diagrams | Complete (7 `.mmd` + 14 exports) |
| [`SPIKE_LMS-008.md`](SPIKE_LMS-008.md) | `LMS-008` / `DEC-31` design spike: lost-copy compensation tracking (`LostCompensation`, Option A3), reservation terminal states (`FULFILLED`/`CANCELLED`/`EXPIRED`), `Notification` entity (Option B3), Mermaid state/ER diagrams, and Sprint 3 `EnumValuesTest`/estimate impact | Complete (`DEC-31`, `T-008-4` approved) |
| [`ui/`](ui/README.md) | Stitch MCP unified design system (`ADU LMS Academic Blue & Teal`), `UI_GUIDE.md`, `STITCH_PROJECT.md`, and 22 exported HTML/PNG prototypes across Sprints 1–3 | Complete (`DEC-26`) |
