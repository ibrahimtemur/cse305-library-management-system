<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Whole-project Sprint 3 / v1.0 retrospective documenting 3-sprint velocity, quality evolution, ACT-S3-01..05 commit evidence, Antigravity+Codex reflection, and v1.1 roadmap (HW05 Option B).
-->
# Sprint 3 & Whole-Project Retrospective — CSE305 Library Management System (`v1.0`)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW05 — Option B: Agile Process (Transition Phase / MVP – Sprint #3 / `v1.0`)**
- **Retrospective Date:** `2027-01-01`
- **Sprint 3 Window:** `2026-12-29` – `2027-01-12` *(official HW05 due date: `2027-01-12 23:59`, extended from `2027-01-05`; all `6/6` Sprint 3 stories, ROI test pyramid, testing/UML/manual artifacts, independent Codex review, and TDD remediation completed ahead of deadline)*
- **Facilitator:** Omer Faruk Kuş (`231805026` — Scrum Master & Release Manager)
- **Participant:** Ibrahim Temur (`231805033` — Product Owner & QA Lead)
- **Review Status:** `Reviewed by Ibrahim Temur & Omer Faruk Kuş (Sprint 3 closure, Codex REVIEW.md remediation @ 07d196e, ACT-S3-01..05 evidence, charts & RETROSPECTIVE.md verified)`

---

## 1. Sprint 3 & Whole-Project Delivery Metrics (`v1.0`)

### 1.1 Sprint 3 Story-Level Delivery (`Option X = 24/24 pts`)

| Story | Title | Tier | MoSCoW | Pts | Classic h | Frozen Planned h | Tasks | Owner | Reviewer | Merge Commit (`develop`) |
|---|---|---|---|---:|---:|---:|---:|---|---|---|
| `LMS-017` | Reservation, FIFO queue, hold promotion and in-app notification | Commit | Should | 8 | 16.0 | 8.5 | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-012` | Reservation cancellation and hold expiry | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-011` | Fine payment and waiver | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `c908308` |
| `LMS-014` | Loan renewal with reserved guard | Stretch (IN) | Should | 5 | 8.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `326b496` |
| `LMS-015` | Operational dashboard KPI summary cards (`015a`) | Commit | Should | 2 | 4.0 | 2.0 | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| `LMS-021` | Actionable overdue loans and unpaid fines report (`015b`) | Stretch (IN) | Should | 3 | 6.0 | 3.0 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| **Total** | **`6` Sprint 3 Should Stories (`6/6 Done`)** | **Option X** | **Should** | **`24`** | **`48.0`** | **`24.0`** | **`30/30`** | **`11 pts` Ibrahim / `13 pts` Omer** | **Cross-reviewed** | **All merged + review fixes @ `07d196e`** |

### 1.2 Three-Sprint Velocity & `RISK-H01` Summary (`S1` → `S2` → `S3`)

| Sprint | Milestone | Committed / Selected Stories | Committed Pts | Delivered Pts | Delivery Rate | Frozen Planned h | Cumulative Pts | Cumulative vs. `88`-pt Backlog |
|---|---|---|---:|---:|---:|---:|---:|---:|
| **Sprint 1** | `HW03` (Dec 1–15) | `6` Must (`LMS-001`..`005`, `LMS-008`) | `26` | **`26`** | `100%` | `28.5 h` *(actual `7.5 h`)* | `26` | `29.5%` |
| **Sprint 2** | `HW04` (Dec 15–29) | `5` Must (`LMS-006`, `007`, `009`, `010`, `013`) | `22` | **`22`** | `100%` | `24.5 h` *(actual `6.0 h`)* | `48` | `54.5%` |
| **Sprint 3** | `HW05` / `v1.0` (Dec 29–Jan 12) | `4` Commit + `2` Stretch (`Option X`: `LMS-011`, `012`, `014`, `015`, `017`, `021`) | `24` | **`24`** | `100%` | `24.0 h` *(completed ahead of schedule)* | **`72`** | **`81.8%`** |
| **Total / Avg** | **`v1.0` MVP+** | **`17 / 21` stories (`4` deferred to `v1.1`)** | **`72`** | **`72`** | **`100%`** | **`77.0 h`** | **`72 / 88 pts`** | **Avg: `24.0 pts / sprint`** |

- **`RISK-H01` Schedule Risk Evaluation:** S1 (`7.5 / 52.0 = 0.144`) and S2 (`6.0 / 46.0 = 0.130`) kept cumulative `actual / classic` at **`0.138`** (`≤ 0.45` re-plan trigger), validating the `Option X = 24 pts` commitment line matching our exact **`24.0 pts/sprint`** historical average velocity.
- **Velocity Chart:** [`docs/04-sprints/sprint-3/images/sprint-3-velocity.svg`](images/sprint-3-velocity.svg) · **Burndown Chart:** [`docs/04-sprints/sprint-3/images/sprint-3-burndown.svg`](images/sprint-3-burndown.svg).

### 1.3 Codebase, Testing & Compliance Evolution (`S1` → `S2` → `S3` / `v1.0`)

| Engineering Metric | Sprint 1 (`hw03-final`) | Sprint 2 (`hw04-final`) | Sprint 3 / `v1.0` (`07d196e`) | Change (`S1` → `v1.0`) |
|---|---:|---:|---:|---:|
| Main Java classes (`src/main/java`) | `74` | `113` | **`142`** | **`+68`** |
| Test / helper Java files (`src/test/java`) | `31` | `56` | **`97`** | **`+66`** |
| Thymeleaf templates | `13` | `21` | **`25`** | **`+12`** |
| Offline static assets (`lms.css`, `sidebar.js`, `favicon.svg`) | `2` | `2` | **`3`** | **`+1`** |
| **Pure Unit tests (Level 1 — zero Spring/H2)** | — *(mixed)* | — *(mixed)* | **`280`** (`32` classes) | Explicit ROI tier |
| **Integration / Slice tests (Level 2 — Spring/H2/MockMvc)** | — *(mixed)* | — *(mixed)* | **`243`** (`58` classes) | Explicit ROI tier |
| **Surefire Total (`mvn.cmd -B test`)** | `132` | `269` | **`523`** (`90` classes) | **`+391` (`4.0×`)** |
| **System / E2E + NFR tests (Level 3 — Selenium 4 `-Psystem`)** | `0` | `0` | **`28`** (`2` classes) | **`+28` (`ST-01`..`28`)** |
| **Grand Total Automated Maven Tests** | `132` | `269` | **`551`** (`0` fail/err/skip) | **ROI: `280 > 243 > 28` (PASS)** |
| Python Seed v2 tests (`tools/data/tests/`) | `80` | `80` | **`80`** (`OK`) | Stable |
| CSRF-protected POST forms | `7` | `18` | **`24 / 24`** (`100%`) | **`+17`** |
| External CDN URLs (`NFR-004`) | `0` | `0` | **`0`** | Strictly offline |
| Missing 3-line CSE305 headers (changed files) | `0` | `0` | **`0 / 185`** | `100%` compliant |
| `git ls-files data/db` tracked runtime DB files | `0` | `0` | **`0`** | Clean |
| Backlog Validator (`validate_backlog.py`) | `PASS` | `PASS` | **`OVERALL: PASS`** | Byte-exact vs `28c40d9` |
| `ST-25` (`NFR-005`) Chrome `p95` (`<= 2000 ms`) | — | — | **`74 ms` / `67 ms` / `92 ms`** | `> 20×` faster than target |

- **Git Authorship Balance (`hw04-final..07d196e`, prior to this closure branch):** `13` commits **Ibrahim Temur** / `19` commits **Omer Faruk Kuş** (Ibrahim also delivered the `200`-test pure Mockito suite, `28` Selenium/NFR tests, Step 6A testing suite, and all Step 7.1–7.2 Codex review fixes; Omer delivered `LMS-011`, `014`, `015`, `021`, Step 6B UML/charts/Trello/manuals, and this closure retrospective).

---

## 2. Sprint 2 Retrospective Action Verification (`ACT-S3-01`..`ACT-S3-05`)

| ID | Source | Action Item | Final Status | Verified Evidence (Commits / Artifacts) |
|---|---|---|---|---|
| **`ACT-S3-01`** | `ACT-S2-04` / `DEC-31` (`SPIKE_LMS-008.md`) | Implement Option B3 (`ReservationStatus` 5 values, nullable `queue_position`, `open_member_book_key`, `Notification`, `EnumValuesTest` `18 -> 21`). Preserve Option A3 (`LostCompensation`) design for `LMS-016`. | **Closed (Option B3) / Preserved (Option A3)** | `cfa95d6` / `acb2955` (`LMS-017`, `LMS-012`) implemented Option B3, `Notification` entity, `BookReturnedEvent` Observer, and updated `EnumValuesTest` (`18 -> 21`; `24` total enum values with `NotificationType`). Option A3 (`LostCompensation`) preserved in `SPIKE_LMS-008.md` for deferred `LMS-016` (`DEC-34`). |
| **`ACT-S3-02`** | `REV-S2-002` (`sprint-2/REVIEW.md`) | Standardize fine KPI semantics across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, and `/me/account`. | **Closed (Done)** | `17066f2` / `d9be640` / `c908308` (`LMS-011` extracted shared `FineSummaryService`), `0ce5368` / `109e2b5` (`LMS-015` & `LMS-021` unified KPIs), hardened in `80d06ba` (`REV-S3-009` single-snapshot overdue report read + `REV-S3-010` `BigDecimal` `data-testid` assertions in `ST-23`). |
| **`ACT-S3-03`** | `REV-S2-004` (`sprint-2/REVIEW.md`) | Pre-batch `Book.authors` in `OverdueFineService.ledger` (`N+1` fix) and add thread-safe `NaturalIdGenerator` before `RES-%04d`. | **Closed (Done)** | `d9be640` / `c908308` added `BookRepository.findAllByIdInWithAuthors` (explicitly verified `times(1)` in `80d06ba` / `REV-S3-015`); `cfa95d6` / `acb2955` introduced `synchronized` `NaturalIdGenerator`, further hardened to strictly monotonic `Math.max(last, dbMax) + 1` in `cc8f748` / `80d06ba` (`REV-S3-005`). |
| **`ACT-S3-04`** | Trello & Burndown Process | Archive unauthenticated `trello-start.png`, `trello-mid.png`, and `trello-end.png` (`~1920x1150@2x`, all 6 columns, `Done` scrolled to bottom). | **Closed (Done)** | `trello-start.png` (`7f658b6`), `trello-mid.png` (`f406599`, `14/24 pts`), and `trello-end.png` (`8fee262`, `1920×1200@2x`, `479,014 B`, SHA-256 `FAA87A50B07F60DCE9755110249E7D5123389F3461251A4BEA68C66460202AA5`, `19` cards in `Done`) archived and documented in `TRELLO_BOARD.md` §11–§13. |
| **`ACT-S3-05`** | Release & Live Demo (`DEC-32`) | Verify Render Free Docker deployment auto-updates and passes live smoke checks immediately after `v1.0` `main` merge. | **Closed (Done)** | Render deploy `dep-dcrdtdrrjlhs73faps40` (`main` @ `be4c673` / tag `v1.0`) reached `live` at `2026-12-31T23:04:04Z`; all smoke checks passed (`/login` `200`, unauth `/admin/dashboard` `302`, librarian `syn-lib-0001` dashboard `200` w/ `782` & `187.50`, `/desk/reservations` `200`, `/admin/reports/overdue` `200`, `/h2-console` `404`, member `SYN-STU-0001` `/me/account` & `/me/notifications` `200`, `/admin/dashboard` `403`). |

---

## 3. What Went Well, What Didn't Go Well & Whole-Project Lessons Learned

### 3.1 What Went Well
1. **Predictable Velocity & Disciplined Scope Control (`Option X`):** Across all three sprints, the team delivered **`100%` of committed stories** (`26`, `22`, `24` pts; avg `24.0 pts/sprint`) without missing a deadline or forcing premature scope bloat. Deferring `LMS-016`/`018`/`019`/`020` (`16 pts`) kept `v1.0` cohesive and high-quality.
2. **True ROI-Aligned Test Pyramid (`551/551` Maven + `80/80` Python):** Separating `280` fast zero-Spring pure unit tests from `243` Spring/H2 integration tests and `28` real-browser Selenium WebDriver 4 + NFR system tests achieved optimal feedback speed while measuring real latency (`ST-25` `p95` `67–92 ms`), security probes (`ST-26`), and responsive/offline hygiene (`ST-27`).
3. **High-Value Two-Agent Cross-Review (Antigravity ↔ Codex `gpt-6.3-astra`):** Using an independent read-only auditor that did not author the implementation produced genuine engineering value. Codex **`gpt-6.3-astra`** (`effort: high`, `review-myc4bzwv-e52059bc`) caught **`5` High concurrency/locking/ID-generation defects** (`REV-S3-001`..`005`) and **`7` Medium business-rule/security/test-rigor defects** (`REV-S3-006`..`012`) that happy-path E2E tests alone had missed. Fixing all of them via strict Red→Green TDD (`cc8f748` → `80d06ba`) materially hardened `v1.0`.
4. **100% Offline, Leak-Free, Reproducible Pipeline:** Every asset — `25` Thymeleaf templates, `lms.css`, `sidebar.js`, `favicon.svg`, `10` new Sprint 3 UML `.mmd`/`.svg`/`.png` diagrams, `2` chart generators, Seed v2 (`80/80`), and PDF/ZIP tooling — runs cleanly offline with zero external CDNs (`NFR-004`).

### 3.2 What Didn't Go Well & Challenges Overcome
1. **Concurrency Assumptions Missed in First-Pass Implementation:** Initial Sprint 3 services read `Loan`/`Reservation`/`Fine` entities before acquiring pessimistic write locks, allowed two consecutive returns to promote a 2nd `READY` hold, and reset `NaturalIdGenerator` counters when table counts shrank. Lesson learned: **always resolve scalar natural keys, lock the aggregate root (`Book` / `Fine`) first in deterministic sorted order, and reload mutable entities inside the lock.**
2. **Selenium & Headless Chrome Platform Quirks on Windows:** `ST-27` initially caught a Chrome `/favicon.ico` `404` console error (fixed by offline `favicon.svg`), PowerShell split unquoted `-Dselenium.headless=false` flags (fixed by quoting), mobile `390px` viewport collapsed the header sign-out button inside the drawer (fixed by cookie clearing in `ST-27`), and Chrome `--headless=new --screenshot` required isolated user-data profiles / CDP `Page.captureScreenshot`.
3. **Binary Diff Overhead in Automated Review:** Sending binary PNG/SVG diffs inside `codex-review(mode="base")` caused an initial 3-minute timeout; scoping the review strictly to `src/` and `pom.xml` completed cleanly in `175.5 s` with deeper findings.
4. **UC-ID Label Drift (`DEF-S3-02` / `REV-S3-013`):** Test `@DisplayName` strings transposed `UC-02`/`03`/`04` vs. frozen `USE_CASES.md`. Cross-checking directly against frozen inception documents during testing artifact creation caught and closed the mismatch cleanly.

### 3.3 Whole-Project Reflection on AI-Assisted Engineering (`AGENTS.md` §7)
- Clear separation between **builder** and **independent read-only reviewer**, strict **TDD regression proofs** before patches, **synthetic-only data (`BR-018`)**, and **explicit human ownership attribution** (`set-author.ps1` `--local` + `ai-usage-log.md`) ensured AI acceleration never substituted for engineering rigor or academic accountability.

---

## 4. `v1.1` Roadmap & Deferred Backlog (`16 pts`)

| Item ID | Category | Pts | Planned h | Architectural Readiness & Rationale for `v1.1` |
|---|---|---:|---:|---|
| **`LMS-016`** | Lost-copy process with runtime appraised value (`UC-09`, `FR-027`) | 8 | 5.5 | `DEC-31` Option A3 (`LostCompensation`, `CompensationStatus`, `0..1` unique `loan_id`) fully specified in `docs/03-design/SPIKE_LMS-008.md`. |
| **`LMS-018`** | Public guest catalog portal (`UC-01`, `FR-030`) | 2 | 2.0 | Read-only unauthenticated `/catalog` subset; zero schema changes needed. |
| **`LMS-019`** | CSV export of overdue and inventory reports (`UC-11`, `FR-032`) | 3 | 2.0 | Reuse `OperationalReportService` single-snapshot DTO (`REV-S3-009`) with RFC 4180 formula-injection escaping. |
| **`LMS-020`** | Open Library ISBN lookup helper (`UC-03`, `FR-031`) | 3 | 3.5 | Optional online adapter behind feature flag keeping offline `NFR-004` intact. |
| **`REV-S3-014`** | Standalone per-test E2E seeding in `FunctionalFlowsSystemIT` | — | — | Replace sequential `@Order` journey dependencies with isolated per-test fixtures for parallel CI execution. |

---

## 5. Sprint 3 Closure Links

- **Sprint Backlog & Burndown:** [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) · [`sprint-3-burndown.svg`](images/sprint-3-burndown.svg) · [`sprint-3-velocity.svg`](images/sprint-3-velocity.svg)
- **Independent Review & Remediation:** [`REVIEW.md`](REVIEW.md) (**`PASS — 0 Critical, 0 High, 0 Medium open`**; `cc8f748` RED → `80d06ba` GREEN → `07d196e` merge)
- **Testing & QA Suite:** [`../../05-testing/TEST_PLAN.md`](../../05-testing/TEST_PLAN.md) · [`../../05-testing/TRACEABILITY_MATRIX.md`](../../05-testing/TRACEABILITY_MATRIX.md) · [`../../05-testing/DEFECT_REPORT.md`](../../05-testing/DEFECT_REPORT.md)
- **Manuals & Live Demo:** [`USER_MANUAL.md`](USER_MANUAL.md) · [`DEMO_SCRIPT.md`](DEMO_SCRIPT.md) · [`../../03-design/DOMAIN_MODEL_V1.md`](../../03-design/DOMAIN_MODEL_V1.md) · [`../../03-design/SPRINT3_SSD.md`](../../03-design/SPRINT3_SSD.md) · [`../../03-design/SPRINT3_DCD.md`](../../03-design/SPRINT3_DCD.md)
- **Trello Snapshots:** [`trello-start.png`](images/trello-start.png) · [`trello-mid.png`](images/trello-mid.png) · [`trello-end.png`](images/trello-end.png) · [`../../02-inception/TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) §11–§13
