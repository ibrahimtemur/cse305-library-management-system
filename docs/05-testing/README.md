<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Directory index for HW05 testing strategy, traceability matrix, and defect register under docs/05-testing/.
-->
# 05 — Verification & Testing (`docs/05-testing`)

Contains the complete `v1.0` verification documentation for the **CSE305 Library Management System** (`HW05` — Option B: Transition / MVP `v1.0`).

## Contents

| Artifact | Purpose | Status |
|---|---|---|
| [`TEST_PLAN.md`](TEST_PLAN.md) | Master test plan grounded in the 3 official CSE305 `testing.pdf` references, ROI Test Pyramid (`269` Pure Unit > `243` Integration > `27` System = `539/539` Maven + `80/80` Python), environment & execution commands, entry/exit criteria, and the mandatory **6-column System Tests table (`ST-01`..`ST-27`)** with measured `NFR-005` p95 timings | Complete |
| [`TRACEABILITY_MATRIX.md`](TRACEABILITY_MATRIX.md) | Bidirectional traceability matrix linking `UC-01`..`UC-11` ↔ `FR-001`..`FR-032` & `NFR-001`..`NFR-012` ↔ `BR-001`..`BR-018` ↔ `LMS-001`..`LMS-021` (`17` implemented, `4` deferred) ↔ exact Unit, Integration, and System test classes | Complete |
| [`DEFECT_REPORT.md`](DEFECT_REPORT.md) | Structured defect register spanning Sprints 1–3, documenting discovery source, root cause, resolution commits, and regression test proofs (updated after Step 7 independent `codex-review`) | Complete (updated post-review) |
