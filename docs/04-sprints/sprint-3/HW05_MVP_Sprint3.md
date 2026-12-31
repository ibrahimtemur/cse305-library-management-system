<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Consolidated HW05 Option B submission report (Sprint 3 / MVP v1.0) uniting executive velocity summary, HW01-HW04 revisions and historical reconciliation, master test plan with 3 official testing.pdf references and 6-column ST-01..ST-27 table, v1.0 Domain/SSD/DCD diagrams, burndown/velocity charts, Trello start/mid/end snapshots, 1440px/390px UI gallery, User Manual, Skydive Demo Script, Codex REVIEW.md PASS summary, whole-project RETROSPECTIVE.md, and offline run/release guide.
-->
# HW05 — Agile Process: Sprint 3 / MVP `v1.0` Final Release

## Library Management System (LMS)

| | |
|---|---|
| **Course** | CSE305 Software Engineering — Adnan Menderes University (ADU), Department of Computer Engineering |
| **Instructor** | Assoc. Prof. Dr. Fatih Soygazi |
| **Project** | Library Management System (LMS) |
| **Team & Scrum roles** | **Ibrahim Temur** (`231805033`) — Product Owner & QA Lead · **Omer Faruk Kuş** (`231805026`) — Scrum Master & Release Manager (both: Developer, Architect, QA, Reviewer) |
| **Document version** | `1.0` |
| **Document date** | 2027-01-01 |
| **Submission** | HW05 — Option B: Agile Process (Transition Phase / MVP `v1.0` — Sprint #3), due **Tuesday 2027-01-12 23:59** *(extended from 2027-01-05)* |
| **Release tag** | **`v1.0`** *(annotated Git tag & GitHub Release)* |
| **Archive** | `cse305_hw05_231805033_231805026.zip` (created with `.\tools\package.ps1 05` / `python3 tools/package.py 05`) |
| **GitHub repository** | [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) |
| **Trello Sprint Board** | [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) |
| **Public Live Demo** | `https://cse305-library-management-system.onrender.com` *(Render Docker Free Tier — tracks `main`, `DEC-32`)* |

> [!NOTE]
> **How to read this document.** This consolidated report unites the complete **HW05 Option B (Transition Phase / MVP `v1.0` — Sprint #3)** delivery and references the authoritative repository artifacts: [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md), [`REVIEW.md`](REVIEW.md), [`RETROSPECTIVE.md`](RETROSPECTIVE.md), [`USER_MANUAL.md`](USER_MANUAL.md), [`DEMO_SCRIPT.md`](DEMO_SCRIPT.md), [`TEST_PLAN.md`](../../05-testing/TEST_PLAN.md), [`TRACEABILITY_MATRIX.md`](../../05-testing/TRACEABILITY_MATRIX.md), [`DEFECT_REPORT.md`](../../05-testing/DEFECT_REPORT.md), [`DOMAIN_MODEL_V1.md`](../../03-design/DOMAIN_MODEL_V1.md), [`SPRINT3_SSD.md`](../../03-design/SPRINT3_SSD.md), [`SPRINT3_DCD.md`](../../03-design/SPRINT3_DCD.md), [`TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) (§11–§13), [`README.md`](../../../README.md), and [`data/README.md`](../../../data/README.md). Every metric, commit hash, test count, and diagram below is verified against `src/`, automated Maven/Python test runs, and live Git/Trello state.

**Contents:** [Part 1 — Executive Summary, Velocity & MVP Scope](#part-1--executive-summary-velocity-mvp-scope) · [Part 2 — Revisions & Fixes to HW01–HW04 & Historical Reconciliation](#part-2--revisions-fixes-to-hw01-hw04-historical-reconciliation) · [Part 3 — Master Test Plan, ROI Pyramid & System Tests](#part-3--master-test-plan-roi-pyramid-system-tests) · [Part 4 — Updated `v1.0` Domain Model, SSDs & DCDs](#part-4--updated-v10-domain-model-ssds-dcds) · [Part 5 — Burndown, Velocity Chart & Trello Evidence](#part-5--burndown-velocity-chart-trello-evidence) · [Part 6 — UI Gallery, User Manual & Skydive Demo Script](#part-6--ui-gallery-user-manual-skydive-demo-script) · [Part 7 — Independent Review & Whole-Project Retrospective](#part-7--independent-review-whole-project-retrospective) · [Part 8 — Offline Run Guide, Packaging & Release](#part-8--offline-run-guide-packaging-release) · [Revision History](#revision-history)

---

# Part 1 — Executive Summary, Velocity & MVP Scope

## 1.1 Sprint 3 Window, Goal & `DEC-34 Option X` Scope

- **Sprint 3 Window:** `2026-12-29` – `2027-01-12` *(official HW05 due date **`2027-01-12 23:59`**, extended from `2027-01-05`; all `6/6` Sprint 3 stories, ROI test pyramid, testing/UML/manual artifacts, independent Codex read-only review, TDD remediation, and consolidated PDF completed ahead of deadline)*.
- **Sprint 3 Goal:** Deliver the complete, integrated, offline-capable **`v1.0` Minimum Viable Product (MVP+)** by implementing title-level FIFO reservations with GoF Observer hold promotion and in-app notifications (`LMS-017`), reservation cancellation and 3-day hold expiry (`LMS-012`), desk fine payment and waiver (`LMS-011`), once-only loan renewal with reserved guard (`LMS-014`), operational dashboard KPI summary cards (`LMS-015`), and actionable overdue/unpaid reports (`LMS-021`) — verified by **`539/539` Maven tests**, **`80/80` Python Seed v2 tests**, and an independent read-only audit passing with `0` Critical, `0` High, and `0` Medium findings open.

## 1.2 Sprint 3 Story-Level Delivery (`Option X = 24/24 pts`)

| Story | Title | Tier | MoSCoW | Pts | Classic h | Frozen Planned h | Tasks | Owner | Reviewer | Merge (`develop`) |
|---|---|---|---|---:|---:|---:|---:|---|---|---|
| `LMS-017` | Reservation, FIFO queue, hold promotion and in-app notification | Commit | Should | 8 | 16.0 | 8.5 | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-012` | Reservation cancellation and hold expiry | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-011` | Fine payment and waiver | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `c908308` |
| `LMS-014` | Loan renewal with reserved guard | Stretch (IN) | Should | 5 | 8.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `326b496` |
| `LMS-015` | Operational dashboard KPI summary cards (`015a`) | Commit | Should | 2 | 4.0 | 2.0 | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| `LMS-021` | Actionable overdue loans and unpaid fines report (`015b`) | Stretch (IN) | Should | 3 | 6.0 | 3.0 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| **Total** | **`6` Sprint 3 Should Stories (`6/6 Done`)** | **Option X** | **Should** | **`24`** | **`48.0`** | **`24.0`** | **`30/30`** | **`11 pts` Ibrahim / `13 pts` Omer** | **Cross-reviewed** | **Fixes @ `07d196e`** |

## 1.3 Three-Sprint Velocity Justification & `RISK-H01` Check

| Sprint | Milestone | Scope Delivered | Committed Pts | Delivered Pts | Rate | Frozen Planned h | Cumulative Pts | Share of `88`-pt Backlog |
|---|---|---|---:|---:|---:|---:|---:|---:|
| **Sprint 1** | `HW03` (Dec 1–15) | `6` Must (`LMS-001`..`005`, `LMS-008`) | `26` | **`26`** | `100%` | `28.5 h` *(actual `7.5 h`)* | `26` | `29.5%` |
| **Sprint 2** | `HW04` (Dec 15–29) | `5` Must (`LMS-006`, `007`, `009`, `010`, `013`) | `22` | **`22`** | `100%` | `24.5 h` *(actual `6.0 h`)* | `48` | `54.5%` |
| **Sprint 3** | `HW05` / `v1.0` (Dec 29–Jan 12) | `4` Commit + `2` Stretch (`Option X`) | `24` | **`24`** | `100%` | `24.0 h` | **`72`** | **`81.8%`** |
| **Total / Avg** | **`v1.0` MVP+** | **`17 / 21` stories (`4` deferred to `v1.1`)** | **`72`** | **`72`** | **`100%`** | **`77.0 h`** | **`72 / 88 pts`** | **Avg: `24.0 pts / sprint`** |

- **`RISK-H01` Schedule Risk (`SPRINT_PLAN.md` §3, threshold `> 0.45`):** S1 (`7.5 / 52.0 = 0.144`) and S2 (`6.0 / 46.0 = 0.130`) yielded cumulative `actual / classic = 13.5 / 98.0 = 0.138 <= 0.45`, justifying **`Option X = 24 pts`** — matching our exact `(26 + 22) / 2 = 24.0 pts/sprint` historical average velocity while protecting QA, UML, and independent review buffers.
- **MVP Baseline vs. Delivered `v1.0`:** Committed MVP (`PSI_AND_MVP.md`) = `64 pts` (`15` stories: `11` Must + `4` S3 Commit). Delivered `v1.0` MVP+ = **`72 pts` (`17/21` stories = `81.8%`)**.

## 1.4 Explicitly Deferred Stories (`v1.1` Roadmap — `16 pts`)

| Story ID | Title | MoSCoW | Pts | Planned h | Rationale & Architectural Readiness |
|---|---|---|---:|---:|---|
| **`LMS-016`** | Lost-copy process with runtime appraised value (`UC-09`, `FR-027`) | Should | `8` | `5.5 h` | Would push Sprint 3 to `32 pts` (`+33%` above `24.0` avg velocity). `DEC-31` Option A3 (`LostCompensation`, `CompensationStatus`, `0..1` unique `loan_id`) preserved in `docs/03-design/SPIKE_LMS-008.md` for `v1.1`. |
| **`LMS-018`** | Public guest catalog portal (`UC-01`, `FR-030`) | Could | `2` | `2.0 h` | Authenticated `ROLE_MEMBER` and `ROLE_LIBRARIAN` already cover full catalog discovery (`UC-01`). |
| **`LMS-019`** | CSV export of overdue and inventory reports (`UC-11`, `FR-032`) | Could | `3` | `2.0 h` | Actionable on-screen reports delivered in `LMS-021`; ready to reuse single-snapshot `OperationalReportService` DTO. |
| **`LMS-020`** | Open Library ISBN lookup helper (`UC-03`, `FR-031`) | Could | `3` | `3.5 h` | Manual offline book entry (`LMS-005`) satisfies `NFR-004`; external API helper deferred behind an optional flag. |

---

# Part 2 — Revisions & Fixes to HW01–HW04 & Historical Reconciliation

## 2.1 Corrections & Follow-Ups Applied to Prior Deliverables During Sprint 3

Per **`DEC-24`** and **`DEC-34`**, previously submitted PDFs (`HW01`..`HW04`) and frozen `docs/02-inception/*` specifications (except appending Trello snapshots to `TRELLO_BOARD.md`) remain untouched so `tools/agile/validate_backlog.py` stays byte-exact against commit `28c40d9`. All doc corrections and deferred review items resolved in Sprint 3 are recorded below:

| Source Deliverable | Item / Ref | Correction / Action Applied in Sprint 3 | Commit / Evidence |
|---|---|---|---|
| **HW04 (`SPRINT2_SSD.md` & `HW04_Sprint2.md`)** | Mislabelled Use Case IDs (`SSD-7`, `SSD-9`) | Updated Markdown source mappings from `UC-07` / `UC-09` to frozen `USE_CASES.md` contracts: `SSD-7` (`LMS-009`) → **`UC-06`, `UC-09`, `UC-11`**; `SSD-9` (`LMS-013`) → **`UC-10`, `UC-04`**. Frozen `HW04_Sprint2.pdf` left unchanged. | `7f658b6` |
| **Course Schedule (`COURSE_SYLLABUS_AND_SCHEDULE.md`, `AGENTS.md` §8)** | Milestone & deadline synchronization | Marked HW04 (`hw04-final`) completed, updated HW05 deadline to **`January 12, 2027 (23:59)`** (extended from Jan 5), and aligned HW05 Option B scope to `72/88 pts` (`17/21` stories) + testing/UML/manual deliverables. | `7f658b6` |
| **Sprint 3 System Test Labels (`DEF-S3-02` / `REV-S3-013`)** | Transposed `@DisplayName` UC-IDs (`ST-03`..`ST-08`) | Aligned `FunctionalFlowsSystemIT` labels to frozen `USE_CASES.md`: `ST-03/04` → **`UC-03`** (Book/Copy CRUD), `ST-05/06` → **`UC-04`** (Members), `ST-07/08` → **`UC-02`** (Auth). | `80d06ba` |
| **HW04 Deferred Review Item (`REV-S2-002` / `ACT-S3-02`)** | Cross-view fine KPI divergence | Extracted shared `FineSummaryService` separating persisted `UNPAID` fines from `pendingSyncDelta` across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, and `/me/account`; hardened to single-snapshot read in `REV-S3-009`. | `c908308`, `109e2b5`, `80d06ba` |
| **HW04 Deferred Review Item (`REV-S2-004` / `ACT-S3-03`)** | Lazy `Book.authors` `N+1` & ID safety | Added `BookRepository.findAllByIdInWithAuthors` batch query (verified `times(1)` in unit test) and strictly monotonic `synchronized` `NaturalIdGenerator` (`Math.max(last, dbMax) + 1`, `REV-S3-005`). | `acb2955`, `c908308`, `80d06ba` |
| **HW03 Spike Carry-Over (`DEC-31` / `ACT-S3-01`)** | `Reservation` terminal states & `Notification` | Implemented Option B3 (`ReservationStatus`: 5 values, nullable `queue_position`, `open_member_book_key`, `Notification` + `NotificationType`), updated `EnumValuesTest` (`18 -> 21` HW01 constants; `24` total). Option A3 preserved for `v1.1`. | `acb2955` |

## 2.2 Historical Reconciliation Across HW01–HW05 (`v1.0`)

| Deliverable | Tag / Baseline | Scope / Stories | Domain Model | Automated Tests | Key Reconciliation Note |
|---|---|---|---|---|---|
| **HW01** (`v1.2`) | `hw01-final` *(frozen PDF)* | Problem, Solution & Conceptual Model | `7` entities, `6` enums (`18` values) | `1` JUnit + `80` Python Seed v2 | `HW01_Problem_Solution_DomainModel.pdf` frozen; `data/seed/*.json` counts (`782` books, `1,706` copies, `60` members, `164` loans, `47` fines, `22` reservations) preserved intact in `v1.0`. |
| **HW02** (`v1.0`) | `hw02-final` *(frozen PDF)* | UP Inception & Agile Backlog (`21` stories) | `UC-01`..`UC-11`, `FR-001`..`032`, `BR-001`..`018` | `validate_backlog.py` (`OVERALL: PASS`) | Byte-exact `88 pts` / `90.0` human h vs. `28c40d9`. Committed MVP = `64 pts` (`15` stories); expanded to **`72 pts` (`17` stories)** in `v1.0` via velocity-justified `LMS-014` & `LMS-021`. |
| **HW03** (`v1.1`) | `hw03-v3` *(frozen PDF)* | Sprint 1 (`6/6` Must, **`26 pts`**) | `7` entities, `6` enums + `account_credentials` | `132` Maven + `80` Python | `docs/03-design/SPIKE_LMS-008.md` (`DEC-31`) prepared Option A3/B3 for Sprint 3; Render live demo deployed (`DEC-32`). |
| **HW04** (`v1.0`) | `hw04-final` *(frozen PDF)* | Sprint 2 (`5/5` Must, **`22 pts`**) | `7` entities, `6` enums (`18` values) | `269` Maven + `80` Python | Circulation core delivered; `REV-S2-002` & `REV-S2-004` cleanly closed in Sprint 3 (`ACT-S3-02`, `ACT-S3-03`); `SPRINT2_SSD.md` UC-ID typos fixed in source (`7f658b6`). |
| **HW05** (`v1.0`) | **`v1.0`** *(this release)* | Sprint 3 (`6/6` Option X, **`24 pts`**; **`72/88 pts`** total) | **`8` entities** (+`Notification`), **`7` enums (`24` values)** | **`539` Maven + `80` Python** | **`269` Pure Unit > `243` Integration > `27` Selenium/NFR System** (`0` fail/err/skip); Codex `REVIEW.md` **PASS** (`0` Critical/High/Medium open). |

- **Frozen Asset Integrity Check:** `git diff --name-only hw04-final..HEAD -- HW01*.pdf HW02*.pdf HW03*.pdf HW04*.pdf docs/01-proposal/*.pdf docs/02-inception/` returns strictly **`docs/02-inception/TRELLO_BOARD.md`** (`0` edits to frozen PDFs or inception specifications).

---

# Part 3 — Master Test Plan, ROI Pyramid & System Tests

Full specifications: [`docs/05-testing/TEST_PLAN.md`](../../05-testing/TEST_PLAN.md) · [`TRACEABILITY_MATRIX.md`](../../05-testing/TRACEABILITY_MATRIX.md) · [`DEFECT_REPORT.md`](../../05-testing/DEFECT_REPORT.md).

## 3.1 Theoretical Framework & Official Course References (`testing.pdf`)

1. **Segue Technologies — *"The Four Levels of Software Testing"*** (`https://www.seguetech.com/the-four-levels-of-software-testing/`): Defines the four sequential levels — **Unit**, **Integration**, **System**, and **Acceptance (UAT)**. **Important:** *Regression Testing is NOT a fifth separate level*; it is a **cross-cutting test type** executed across all four levels after every feature, refactor, or bug fix.
2. **BrowserStack — *"Differences between Functional and Non-Functional Testing"*** (`https://www.browserstack.com/guide/functional-vs-non-functional-testing`): Separates *functional* testing (*"what the system does"*: unit, integration, E2E, regression, smoke) from *non-functional* testing (*"how well it performs"*: **Performance `ST-25` / `NFR-005`**, **Security `ST-26` / `NFR-007`**, **Offline & Responsive `ST-27` / `NFR-004`**).
3. **SoftwareTestingHelp — *"Unit Testing Vs Integration Testing Vs Functional Testing"*** (`https://www.softwaretestinghelp.com/the-difference-between-unit-integration-and-functional-testing/`): Defines the **ROI Test Pyramid** (`Unit > Integration > System`) and contrasts white-box vs. black-box testing and integration strategies. Our repository applies a **Bottom-Up incremental slice strategy**: isolated domain/policy units → JPA/service/MockMvc slices against in-memory H2 → full-stack embedded-Tomcat Selenium WebDriver 4 system tests.

## 3.2 Verified ROI Test Pyramid & Non-Functional Measurements (`07d196e`)

| Testing Level / Suite | Tooling & Scope | Classes | Tests | Share | Result |
|---|---|---:|---:|---:|---|
| **Level 1 — Pure Unit** *(zero Spring/H2)* | JUnit 5 + Mockito + AssertJ (`edu.adu.lms.unit.*` + domain/policy/validator units) | **31** | **269** | **49.9%** | **PASS** |
| **Level 2 — Integration / Slice** | `@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`, MockMvc, in-memory H2, rollback & security | **58** | **243** | **45.1%** | **PASS** |
| **Level 3 — System / E2E + NFR** | Selenium WebDriver 4.31.0 (BOM) + POM + `HttpClient` + real Chrome (`-Psystem`) | **2** | **27** | **5.0%** | **PASS** |
| **Total Automated Maven Suite** | **`mvn.cmd -B test` (`512`) + `mvn.cmd -B verify -Psystem` (`27`)** | **91** | **539** | **100%** | **`0` fail/err/skip** |
| **Offline Seed v2 Pipeline** | `python -m unittest discover -s tools/data/tests` | `3` | **80** | — | **`OK`** |
| **Backlog & Reconciliation Validator** | `python tools/agile/validate_backlog.py` | — | — | — | **`OVERALL: PASS`** |

```text
          /\         Level 3: System / E2E + NFR   (27 tests,  5.0%,  2 classes)
         /  \
        /----\       Level 2: Integration / Slice (243 tests, 45.1%, 58 classes)
       /      \
      /--------\     Level 1: Pure Unit / Mockito (269 tests, 49.9%, 31 classes)
     ------------
     ROI Pyramid Check: 269 > 243 > 27  ==>  PASS (Optimal ROI Distribution)
```

- **`ST-25` (`NFR-005`) Chrome Latency (`5` warmup + `20` timed loads, limit `<= 2000 ms`):** `/catalog` `median=61 ms, p95=74 ms` · `/admin/dashboard` `median=52 ms, p95=67 ms` · `/desk/fines` `median=70 ms, p95=92 ms` (**> 20× faster than target**; Step 8 pre-release rerun: `p95` `76 / 87 / 89 ms`).
- **`ST-26` (`NFR-007`) Security Probes:** Unauthenticated `GET /admin/dashboard` → `302`; Member `GET` admin/desk routes → `403`; CSRF-less `POST /me/reservations` → `403`; IDOR `POST /me/loans/{otherId}/renew` → `403` (`renewalCount` unchanged); `SUSPENDED` `POST /me/reservations` → `403`.
- **`ST-27` (`NFR-004`) Offline & Responsive:** CDP `Emulation.setDeviceMetricsOverride` (`1440×900` & `390×844`, `window.innerWidth` verified) across librarian & member routes → `0` external CDN requests, overflow `<= 1 px`, HTTP `200`, `0` `"Internal Server Error"`, `0` `SEVERE` console errors.

## 3.3 System Tests Table (`ST-01`..`ST-27` — 6-Column Format)

| ID | Use case / Story | Steps and test data | Expected result | Actual result | Status |
|---|---|---|---|---|---|
| `ST-01` | `UC-01` / `LMS-004` | Sign in as `syn-lib-0001` / `StaffPass2025!`; open `/catalog`; search by ISBN-13 of seeded book #0; open `/catalog/{isbn13}`. | Matching book title appears in catalog results and book detail displays full metadata and ISBN-13. | Matching book title rendered in search list and detail view loaded with exact ISBN-13. | PASS |
| `ST-02` | `UC-01` / `LMS-004` | Sign in as `syn-lib-0001`; navigate directly to `/catalog/9999999999999`. | Custom offline `404` error page (`templates/error.html`) renders without stacktrace leakage. | Response body displayed `404` inside styled offline error layout with zero stacktrace. | PASS |
| `ST-03` | `UC-03` / `LMS-005` | Sign in as `syn-lib-0001`; open `/admin/books/new`; submit ISBN `9781999999001`, title `Refactoring Selenium E2E`, author `Martin Fowler`, category `Computer Science`; register copy barcode `LMS-COPY-99881`. | Redirects to `/admin/books/9781999999001/copies`; copy `LMS-COPY-99881` appears and persists in H2 (`AVAILABLE`). | Redirected cleanly; `LMS-COPY-99881` displayed in table and `existsByBarcode == true`. | PASS |
| `ST-04` | `UC-03` / `LMS-005` | Sign in as `syn-lib-0001`; open `/admin/books/new`; submit malformed ISBN `123-INVALID`, title `Bad ISBN Book`, author `Author`, category `CS`. | Validation rejects submission, displays inline `.field-error` / `.alert-error`, and keeps user on `/admin/books`. | Rejected with inline validation error; URL remained on `/admin/books`. | PASS |
| `ST-05` | `UC-04` / `LMS-006` | Sign in as `syn-lib-0001`; create synthetic `STUDENT` `SYN-STU-9801` (`syn-stu-9801@synthetic.lms.local`); edit profile; click Suspend, then Reactivate. | Member created (`ACTIVE`); suspend persists `SUSPENDED`; reactivate restores `ACTIVE` with success banner. | Success banner displayed; H2 confirmed `SUSPENDED` then restored `ACTIVE`. | PASS |
| `ST-06` | `UC-04` / `LMS-006` | Sign in as `syn-lib-0001`; open `/admin/members/new`; submit `SYN-STU-9802` with non-synthetic email `real.user@gmail.com` (`BR-018`). | Form rejects email with `.field-error`/`.alert-error`; member is NOT persisted. | Rejected with validation error; `existsByMemberIdIgnoreCase("SYN-STU-9802") == false`. | PASS |
| `ST-07` | `UC-02` / `LMS-003` | Open `/login`; submit `syn-lib-0001` / `StaffPass2025!`; verify dashboard identity pill; click Sign Out (`POST /logout` w/ CSRF). | Redirects to `/admin/dashboard` showing `syn-lib-0001`; logout clears session and redirects to `/login?logout`. | Redirected to `/admin/dashboard` with `syn-lib-0001`; logout landed on `/login?logout`. | PASS |
| `ST-08` | `UC-02` / `LMS-003` | Open `/login`; submit `syn-lib-0001` / `IncorrectPass!`. | Redirects to `/login?error` with generic message `"Invalid username or password"`. | Redirected to `/login?error` showing `"Invalid username or password"`. | PASS |
| `ST-09` | `UC-05` / `LMS-007` | Sign in as `syn-lib-0001`; open `/desk/checkout`; preview and confirm checkout for `SYN-STU-9801` and `LMS-COPY-99881`. | Atomic loan created; copy `LMS-COPY-99881` transitions `AVAILABLE -> LOANED`. | Loan persisted; H2 verified copy status `LOANED`. | PASS |
| `ST-10` | `UC-05` / `LMS-007` | Sign in as `syn-lib-0001`; open `/desk/checkout`; preview `SYN-STU-9801` with first seeded `referenceOnly == true` book copy (`BR-014`). | Preview blocks checkout and displays `referenceOnly` rule violation message. | Checkout preview rendered violation containing `"reference"`. | PASS |
| `ST-11` | `UC-06` / `LMS-010` | Sign in as `syn-lib-0001`; open `/desk/return`; preview and confirm return of `LMS-COPY-99881` (no `WAITING` reservations). | Active loan closed (`RETURNED`); copy transitions `LOANED -> AVAILABLE`. | Return completed; H2 verified copy status `AVAILABLE`. | PASS |
| `ST-12` | `UC-06` / `LMS-010` | Sign in as `syn-lib-0001`; open `/desk/return`; preview `LMS-COPY-99881` while status is already `AVAILABLE`. | Preview rejects return with message indicating copy `"cannot be returned"`. | Return preview displayed rejection text containing `"cannot be returned"`. | PASS |
| `ST-13` | `UC-07` / `LMS-014` | Check out `LMS-COPY-99881` to `SYN-STU-9801`; sign in as `SYN-STU-9801` (`StudentPass2025!`); click Renew on `/me/account`. | Loan extended once (`renewalCount = 1`, `dueDate = checkoutDate + 60`) with `.alert-success`. | `.alert-success` rendered; H2 verified `renewalCount == 1`. | PASS |
| `ST-14` | `UC-07` / `LMS-014` | While signed in as `SYN-STU-9801`, inspect renewed loan from `ST-13` on `/me/account` (`BR-005`). | Renew button is absent/disabled and UI displays `"Max 1 renewal used"`. | Renew form count == `0`; page displayed `"Max 1 renewal used"`. | PASS |
| `ST-15` | `UC-08` / `LMS-017` | Create `SYN-STU-9803`; sign in as `SYN-STU-9803`; reserve fully-loaned `9781999999001`; return `LMS-COPY-99881` as `syn-lib-0001`. | Reservation created (`WAITING` pos 1); return fires GoF Observer `BookReturnedEvent`, promotes copy to `RESERVED` and reservation to `READY`. | Success banner shown; copy status transitioned to `RESERVED` upon return. | PASS |
| `ST-16` | `UC-08` / `LMS-017` | Sign in as `SYN-STU-9801`; open `/catalog/{isbn13}` for a circulating book having `>= 1` `AVAILABLE` copy (`BR-012`). | Reservation form (`POST /me/reservations`) is NOT rendered when copies are available. | Zero `form[action$='/me/reservations']` elements rendered. | PASS |
| `ST-17` | `UC-08` / `LMS-012` | Sign in as `SYN-STU-9803`; open `/me/notifications`; open `/me/account` and cancel the `READY` reservation on `LMS-COPY-99881`. | Notification shows `HOLD_READY`; cancelling `READY` hold releases copy back to `AVAILABLE`. | `HOLD_READY` visible on `/me/notifications`; cancel showed `.alert-success` and copy became `AVAILABLE`. | PASS |
| `ST-18` | `UC-08` / `LMS-012` | Sign in as `syn-lib-0001`; open `/desk/reservations`; click Run Hold Expiry Check (`POST /desk/reservations/expire`). | Expiry job runs cleanly via injected `Clock` and shows `"Hold expiry check complete"`. | `.alert-success` displayed `"Hold expiry check complete"` with zero errors. | PASS |
| `ST-19` | `UC-09` / `LMS-009`, `LMS-011` | Sign in as `syn-lib-0001`; open `/desk/fines/{fineId}/settle` for a closed-loan `UNPAID` fine; submit Pay Fine (`POST .../pay`). | Fine status transitions `UNPAID -> PAID` with `.alert-success` (`BR-010`). | `.alert-success` rendered; H2 verified fine status `PAID`. | PASS |
| `ST-20` | `UC-09` / `LMS-011` | Sign in as `syn-lib-0001`; open `/desk/fines/{fineId}/settle` for an `ACTIVE`-loan `UNPAID` fine (`BR-010`). | Settlement UI displays `.alert-error` citing `BR-010` and hides the Pay form. | `.alert-error` cited `BR-010`; zero `form[action$='/pay']` elements rendered. | PASS |
| `ST-21` | `UC-10` / `LMS-013` | Sign in as `SYN-STU-9801`; inspect `/me/account`. | Displays `SYN-STU-9801`, `Active Loans`, `30-Day Post-Renewal Cooldowns`, fines, and reservations. | All sections rendered with accurate personal data. | PASS |
| `ST-22` | `UC-10` / `LMS-013` | Sign in as a seeded `SUSPENDED` member; inspect `/me/account` (`BR-011`). | Login allowed; read-only `/me/account` displays `SUSPENDED` badge and `BR-011` banner. | Page displayed both `SUSPENDED` and `BR-011` notices cleanly. | PASS |
| `ST-23` | `UC-11` / `LMS-015`, `LMS-021` | Sign in as `syn-lib-0001`; open `/admin/dashboard` then `/admin/reports/overdue`; compare live book count, `UNPAID` fine count, and `BigDecimal` unpaid fine total via `data-testid` hooks against `FineSummaryService`. | Both pages show exact matching live repository counts (`bookRepository.count()`), `UNPAID` fine counts, and `BigDecimal` unpaid totals. | Dashboard and overdue report displayed identical live book counts, `UNPAID` counts, and `BigDecimal` unpaid totals matching `FineSummaryService` (`REV-S3-010`). | PASS |
| `ST-24` | `UC-11` / `LMS-015`, `LMS-021` | Sign in as `SYN-STU-9801` (`ROLE_MEMBER`); navigate directly to `/admin/dashboard` and `/admin/reports/overdue`. | Both routes return custom HTTP `403` error page (`BR-001`, `FR-017`). | Both routes rendered `403` Forbidden error page. | PASS |
| `ST-25` | `NFR-005` *(Performance)* | Sign in as `syn-lib-0001`; run `5` warmup + `20` timed Chrome `driver.get()` loads each for `/catalog`, `/admin/dashboard`, and `/desk/fines` (asserting URL + `main` rendered). | `p95 <= 2000 ms` across all three core routes (seeded H2 dataset). | `/catalog`: `median=61 ms, p95=74 ms` · `/admin/dashboard`: `median=52 ms, p95=67 ms` · `/desk/fines`: `median=70 ms, p95=92 ms` (**> 20× below** `2000 ms` limit). | PASS |
| `ST-26` | `NFR-007` *(Security)* | Via `HttpClient` (no redirects): (1) unauth `GET /admin/dashboard`; (2) `SYN-STU-0001` `GET /admin/dashboard`, `/desk/fines`, `/admin/reports/overdue`; (3) CSRF-less `POST /me/reservations`; (4) IDOR `POST /me/loans/{otherId}/renew` with valid CSRF; (5) `SUSPENDED` member `POST /me/reservations`. | (1) `302 -> /login`; (2) `403`; (3) `403`; (4) `403` and target `renewalCount` stays `0`; (5) `403`. | All 5 security probes returned exact expected HTTP status codes (`302`, `403`, `403`, `403`, `403`) with zero state mutation. | PASS |
| `ST-27` | `NFR-004` *(Offline & Responsive)* | Sign in as `syn-lib-0001` and `SYN-STU-0001`; visit librarian routes plus `/me/account` & `/me/notifications` using CDP `Emulation.setDeviceMetricsOverride` (`1440×900` & `390×844`, asserting `window.innerWidth`). Check Performance Resource Timing API, horizontal overflow, `HttpClient` HTTP 200 status, and `SEVERE` browser console logs. | `0` external CDN requests, overflow `<= 1 px`, HTTP `200`, `0` `"Internal Server Error"`, `0` `SEVERE` JS console logs at both viewports. | `0` external requests, overflow `<= 1 px`, HTTP `200` on all checked routes, `0` HTTP 500s, `0` `SEVERE` console logs (`REV-S3-011`). | PASS |

## 3.4 Traceability Coverage & Cross-Sprint Defect Summary

| Metric | Coverage / Status | Details |
|---|---|---|
| **In-scope Stories (`v1.0`)** | **`17 / 17` (`100%`)** | `72/88 pts` implemented (`LMS-016`, `018`, `019`, `020` deferred to `v1.1`). |
| **Use Cases (`UC-01`..`UC-11`)** | **`11 / 11` (`100%` in-scope)** | Full matrix in `docs/05-testing/TRACEABILITY_MATRIX.md`. |
| **Functional Requirements (`FR`)** | **`28 / 28` (`100%` in-scope)** | Deferred: `FR-027`, `FR-030`, `FR-031`, `FR-032`. |
| **Business & NFRs (`BR` / `NFR`)** | **`18 / 18` `BR` · `12 / 12` `NFR`** | Verified via unit, integration, `ST-25`/`ST-26`/`ST-27`, and Seed v2 tests. |
| **Defects (Sprints 1–3)** | **`29` found · `28` closed · `0` open** | `0` Critical, `5` High (`5` closed), `11` Medium (`11` closed), `12` Low (`11` closed, `1` `REV-S3-014` deferred `v1.1`), `1` Info (`1` closed). |

---

<div style="page-break-before: always;"></div>

# Part 4 — Updated `v1.0` Domain Model, SSDs & DCDs

## 4.1 Updated Domain Model — `v1.0` Final Release (HW01 → `v1.0`)

The frozen HW01 conceptual model (`docs/01-proposal/images/domain-model.mmd`: 7 entities, 6 enums / 18 values) remains untouched for academic traceability. Below is the implemented `v1.0` domain model (`docs/03-design/DOMAIN_MODEL_V1.md`): **8 entities** (+`Notification`) and **7 enums / 24 values** (`ReservationStatus` expanded to 5 values + `NotificationType` added with 3 values per `DEC-31` Option B3).

<img src="../../03-design/images/domain-model-v1.svg" alt="ADU LMS Domain Model v1.0" style="max-height: 222mm; width: 100%; object-fit: contain;">

<div style="page-break-before: always;"></div>

| Model Element | HW01 Conceptual Baseline | `v1.0` Implemented Release | Rationale / Story |
|---|---|---|---|
| **Domain Entities** | `7` (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) | **`8`** (+ **`Notification`**) | In-app hold alerts (`CON-004`, `LMS-017`, `LMS-012`) |
| **Enumerations** | `6` enums / **`18`** values | **`7`** enums / **`24`** values (`21` HW01 + `3` `NotificationType`) | `ReservationStatus` terminal states + `NotificationType` |
| **`Reservation` Fields** | `reservationId`..`holdUntil` | + `closedOn`, `closedBy`, `fulfilledLoan`, nullable `queuePosition`, `openMemberBookKey` | Audit trail, queue compaction, max-1-open-hold guard |
| **`Loan` & Security** | `compensationAmount [derived]` | + `activeCopyBarcode` (nullable unique); separate `account_credentials` | `BR-017` H2 uniqueness (`DEC-27`) & BCrypt (`DEC-29`) |
| **Deferred to `v1.1`** | Lost-copy compensation settlement | `LostCompensation` + `CompensationStatus` (Option A3) | Documented in `SPIKE_LMS-008.md` (`LMS-016`, `DEC-34`) |

## 4.2 Sprint 3 System Sequence Diagrams (`SSD-10`..`SSD-14`) & Full `v1.0` Index

All nine prior black-box SSDs (`SSD-1`..`SSD-4` in `SPRINT1_SSD.md`, `SSD-5`..`SSD-9` in `SPRINT2_SSD.md`) remain indexed in [`SPRINT3_SSD.md`](../../03-design/SPRINT3_SSD.md); the **five new Sprint 3 SSDs** are embedded directly below.

| Diagram | Sprint | Story | Frozen Use Case(s) |
|---|---|---|---|
| **SSD-1..SSD-4** *(Sprint 1)* | 1 | `LMS-003`..`LMS-005` | `UC-01`, `UC-02`, `UC-03`, `UC-10` |
| **SSD-5..SSD-9** *(Sprint 2)* | 2 | `LMS-006`, `007`, `009`, `010`, `013` | `UC-04`, `UC-05`, `UC-06`, `UC-09`, `UC-10`, `UC-11` |
| **SSD-10:** FIFO Reservation & Observer Hold Promotion | **3** | `LMS-017` | `UC-08`, `UC-06`, `UC-05` |
| **SSD-11:** Reservation Cancel & 3-Day Hold Expiry | **3** | `LMS-012` | `UC-08` |
| **SSD-12:** Desk Fine Payment & Waiver | **3** | `LMS-011` | `UC-09` |
| **SSD-13:** Once-Only Loan Renewal w/ Reserved Guard | **3** | `LMS-014` | `UC-07` |
| **SSD-14:** Operational Dashboard & Overdue Report | **3** | `LMS-015`, `LMS-021` | `UC-11` |

### SSD-10 — FIFO Reservation, Observer Hold Promotion & Pickup (`LMS-017`)

<img src="../../03-design/images/ssd-lms-017-reservation-promotion.svg" alt="SSD-10 LMS-017 Reservation and Hold Promotion" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-11 — Reservation Cancellation & 3-Day Hold Expiry (`LMS-012`)

<img src="../../03-design/images/ssd-lms-012-cancel-expire-hold.svg" alt="SSD-11 LMS-012 Cancel and Expire Hold" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-12 — Desk Fine Payment & Waiver (`LMS-011`)

<img src="../../03-design/images/ssd-lms-011-fine-settlement.svg" alt="SSD-12 LMS-011 Fine Settlement" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-13 — Once-Only Loan Renewal w/ Reserved Guard (`LMS-014`)

<img src="../../03-design/images/ssd-lms-014-loan-renewal.svg" alt="SSD-13 LMS-014 Loan Renewal" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-14 — Operational Dashboard KPIs & Overdue Report (`LMS-015`, `LMS-021`)

<img src="../../03-design/images/ssd-lms-015-021-dashboard-reports.svg" alt="SSD-14 LMS-015 and LMS-021 Dashboard and Reports" style="max-height: 175mm; width: 100%; object-fit: contain;">

<!-- landscape:start -->
<h2>4.3 Sprint 3 Design Class Diagrams (<code>DCD-4a</code>..<code>DCD-4d</code> — White-Box)</h2>
<p>Four cohesive white-box DCDs complement the six Sprint 1+2 views (<code>DCD-1</code>..<code>DCD-3c</code> in <code>docs/03-design/SPRINT2_DCD.md</code>), documenting all <code>142</code> main Java classes in <code>v1.0</code>.</p>
<h3>DCD-4a — <code>v1.0</code> Domain Extensions, Notifications &amp; NaturalIdGenerator (<code>ACT-S3-01</code>, <code>ACT-S3-03</code>)</h3>
<img src="../../03-design/images/dcd-4a-v1-domain-notifications.svg" alt="DCD-4a Domain Extensions and Notifications" style="max-height: 138mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4b — GoF Observer Hold Promotion &amp; Reservation Subsystem (<code>LMS-017</code>, <code>LMS-012</code>)</h3>
<img src="../../03-design/images/dcd-4b-reservations-observer.svg" alt="DCD-4b Reservations and Observer" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4c — Fine Settlement, Shared KPI Summary &amp; Loan Renewal (<code>LMS-011</code>, <code>LMS-014</code>, <code>ACT-S3-02</code>)</h3>
<img src="../../03-design/images/dcd-4c-fines-settlement-renewal.svg" alt="DCD-4c Fine Settlement and Loan Renewal" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4d — Operational Dashboard KPIs &amp; Overdue Report (<code>LMS-015</code>, <code>LMS-021</code>)</h3>
<img src="../../03-design/images/dcd-4d-dashboard-reports.svg" alt="DCD-4d Dashboard and Overdue Reports" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h2 id="part-5--burndown-velocity-chart-trello-evidence">Part 5 — Burndown, Velocity Chart &amp; Trello Evidence</h2>
<p>Generated reproducibly offline via <code>tools/agile/make_sprint3_charts.py</code> directly from <code>docs/04-sprints/sprint-3/SPRINT_BACKLOG.md</code> §7. All <strong>24/24 pts</strong> reached <code>0</code> remaining on Day 7 (<code>2027-01-05</code>), leaving Days 8–11 dedicated to the ROI test pyramid, UML/manual deliverables, independent Codex review, and strict TDD fixes.</p>
<h3>5.1 Sprint 3 Burndown Chart (<code>2026-12-29</code> to <code>2027-01-12</code>)</h3>
<img src="images/sprint-3-burndown.svg" alt="Sprint 3 Burndown Chart" style="max-height: 132mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.2 Three-Sprint Velocity Chart (<code>S1: 26</code> · <code>S2: 22</code> · <code>S3: 24</code> · Avg <code>24.0 pts/sprint</code>)</h3>
<p>Total <code>v1.0</code> delivery: <strong>72 / 88 story points (81.8%)</strong> across <strong>17 / 21 stories</strong>, with <strong>100%</strong> delivery rate against committed/selected sprint scope in all three sprints.</p>
<img src="images/sprint-3-velocity.svg" alt="Three-Sprint Velocity Chart" style="max-height: 136mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.3 Trello Start Snapshot (<code>2026-12-31</code> — <code>Sprint 3 Commit: 4</code>, <code>Stretch: 6</code>, <code>Done: 13</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2300 px, <code>587,819</code> bytes, SHA-256 <code>8E72C101A2D11FE3B95E835811441E7FB8116A33BDF999422AD404247AAE0E9C</code>). See <code>docs/02-inception/TRELLO_BOARD.md</code> §11.</p>
<img src="images/trello-start.png" alt="Trello Sprint 3 Start Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.4 Trello Midpoint Snapshot (<code>2026-12-31</code> — <code>14/24 pts = 58.3%</code>, <code>Done: 16</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2400 px, <code>541,386</code> bytes, SHA-256 <code>F73E2EC070B6E7B639C9128A4BB9D7F6A7C8BB297A2045B6E013CAB90142BE07</code>) showing <code>LMS-017 (6/6)</code>, <code>LMS-012 (5/5)</code>, and <code>LMS-011 (5/5)</code> completed. See <code>docs/02-inception/TRELLO_BOARD.md</code> §12.</p>
<img src="images/trello-mid.png" alt="Trello Sprint 3 Midpoint Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.5 Trello Closure Snapshot (<code>2027-01-01</code> — <code>Sprint 3 Commit: 0</code>, <code>In Progress: 0</code>, <code>Stretch: 4</code>, <code>Done: 19</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2400 px, <code>479,014</code> bytes, SHA-256 <code>FAA87A50B07F60DCE9755110249E7D5123389F3461251A4BEA68C66460202AA5</code>) with <code>Done</code> scrolled to bottom showing all 6 Sprint 3 cards (<strong>30/30</strong> S3 / <strong>87/87</strong> total checklists). See <code>docs/02-inception/TRELLO_BOARD.md</code> §13.</p>
<img src="images/trello-end.png" alt="Trello Sprint 3 Closure Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

---

# Part 6 — UI Gallery, User Manual & Skydive Demo Script

## 6.1 Responsive `v1.0` User Interface Gallery (`1440px` Desktop & `390px` Mobile — `0` CDNs)

All `25` Thymeleaf templates use exclusively local assets (`lms.css`, `sidebar.js`, `favicon.svg`) derived from the `ADU LMS Academic Blue & Teal` Stitch MCP design system (`docs/03-design/ui/UI_GUIDE.md`).

### Sign-In Portal & Catalog Search (`1440×900`)

<table>
  <tr>
    <th style="width:50%;">Sign-In Portal (<code>/login</code>)</th>
    <th style="width:50%;">Catalog Search (<code>/catalog</code>)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-login-1440.png" alt="Login 1440px" style="max-height: 75mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-catalog-1440.png" alt="Catalog 1440px" style="max-height: 75mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### Operational Dashboard (`LMS-015` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">Operational Dashboard (<code>/admin/dashboard</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-dashboard-1440.png" alt="Dashboard 1440px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-dashboard-390.png" alt="Dashboard 390px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

<div style="page-break-before: always;"></div>

### Desk Reservations Queue (`LMS-017`, `LMS-012` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">Desk Reservations (<code>/desk/reservations</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-reservations-1440.png" alt="Reservations 1440px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-reservations-390.png" alt="Reservations 390px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

<div style="page-break-before: always;"></div>

### Fine Settlement (`LMS-011`) & Overdue/Unpaid Report (`LMS-021`)

<table>
  <tr>
    <th style="width:50%;">Fine Settlement (<code>/desk/fines/{id}/settle</code> — 1440×900)</th>
    <th style="width:50%;">Overdue &amp; Unpaid Report (<code>/admin/reports/overdue</code> — 1440×900)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-fine-settle-1440.png" alt="Fine Settlement 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-overdue-report-1440.png" alt="Overdue Report 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### Member Self-Service (`LMS-013`, `LMS-014` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">My Account (<code>/me/account</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-member-account-1440.png" alt="Member Account 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-member-account-390.png" alt="Member Account 390px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### In-App Hold Notifications (`LMS-017` — Desktop `1440×900`)

<img src="images/ui/ui-notifications-1440.png" alt="Notifications 1440px" style="max-height: 92mm; width:100%; object-fit:contain;">

<div style="page-break-before: always;"></div>

## 6.2 User Manual Summary (`docs/04-sprints/sprint-3/USER_MANUAL.md`)

- **Synthetic Demo Accounts (`BR-018`, zero passwords in JSON, BCrypt in `account_credentials`):**

| Role / Member Type | Example Login | Demo Password | Quota (`BR-002`) | Key Routes & Access |
|---|---|---|---|---|
| **Librarian** (`ROLE_LIBRARIAN`) | `syn-lib-0001` | `StaffPass2025!` | N/A | `/admin/dashboard`, `/admin/books/**`, `/admin/members/**`, `/admin/reports/overdue`, `/desk/**`, local `/h2-console` |
| **Student** (`ROLE_MEMBER`) | `SYN-STU-0001` | `StudentPass2025!` | `3` books (`30` d) | `/catalog`, `/me/account`, renewal, FIFO reserve/cancel, `/me/notifications` |
| **Student (`SUSPENDED`)** | `SYN-STU-0018` | `StudentPass2025!` | Blocked (`BR-011`) | Read-only `/me/account` w/ `BR-011` banner; borrow/renew/reserve return `403` |
| **Academic Staff** (`ROLE_MEMBER`) | `SYN-STF-0001` | `FacultyPass2025!` | `7` books (`30` d) | Same self-service features as Student with 7-book quota |
| **Admin Staff** (`ROLE_MEMBER`) | `SYN-ADM-0001` | `AdminStaffPass2025!` | `3` books (`30` d) | Same self-service features as Student with 3-book quota |

- **Core Business Rule Reference (`BR-001`..`BR-018`):** Quotas `7/3/3` (`BR-002`); `30`-day loans (`BR-003`); max `1` renewal (`+30` d, blocked if overdue or reserved — `BR-004`/`BR-005`); `30`-day post-renewal re-borrow cooldown (`BR-006`); zero grace period & uncapped `0.25 TRY/day` fine (`BR-007`..`BR-009`); settlement only on closed loans & live `BR-011` blocking (`BR-010`/`BR-011`); title-level FIFO holds w/ `3`-day `READY` window & in-app notifications (`BR-012`/`BR-013`, `CON-004`); non-circulating `referenceOnly` (`BR-014`); personal ID card (`BR-016`); single `ACTIVE` loan per copy (`BR-017`); 100% synthetic `@synthetic.lms.local` (`BR-018`).

## 6.3 Skydive Demo Script Summary (`docs/04-sprints/sprint-3/DEMO_SCRIPT.md`)

10-minute structured walkthrough (`10` scenes: Login → Dashboard KPIs → Catalog/`referenceOnly` → Member & Live `SUSPENDED` Guard → Checkout/Return & GoF Observer → FIFO Reservations & Expiry → Fine Settlement `BR-010` → Overdue Report parity → Member Self-Service/Renewal/`390px` → Quality Proof & `v1.1` wrap-up).

- **Live Visible-Browser Selenium Showcase (verified `2027-01-01`, Chrome `148`, `2/2 PASS` in `28.089 s`):**

```powershell
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem `
  "-Dselenium.headless=false" "-Dselenium.slowMoMs=500" `
  "-Dit.test=FunctionalFlowsSystemIT#st07AuthLoginLogoutHappy+st23DashboardAndReportConsistent"
```

---

# Part 7 — Independent Review & Whole-Project Retrospective

## 7.1 Independent Read-Only Codex Audit (`docs/04-sprints/sprint-3/REVIEW.md`)

- **Auditor:** OpenAI Codex **`gpt-6.3-astra`** (`effort: high`, `sandbox: read-only`, `task_id: review-myc4bzwv-e52059bc`, `thread_id: 01a2ce25-b131-75c0-83e1-36ad1c1b73e3`, `175.5 s`, auditing `hw04-final..bdc6378` without writing any code).
- **Initial Findings (`5dd26ce`):** `0` Critical, **`5` High (`REV-S3-001`..`005`)**, **`7` Medium (`REV-S3-006`..`012`)**, `4` Low (`REV-S3-013`..`016`), `2` Info (`REV-S3-017`..`018`).
- **Strict TDD Remediation (`fix/sprint-3-review-findings` → `07d196e`):** Failing regression tests (`cc8f748`) → surgical patches (`80d06ba`, `31` files) → **`539/539` Maven tests green**.
- **Final Audit Verdict:** **`PASS — 0 Critical, 0 High, 0 Medium open`** (`REV-S3-001`..`013`, `015`, `016` **Resolved**; `REV-S3-014` Low intentionally documented as sequential E2E journey design for `v1.1`).

| ID(s) | Severity | Category & Resolution Summary (`cc8f748` / `80d06ba`) | Status |
|---|---|---|---|
| `REV-S3-001` | **High** | Enforced single active `READY` hold per ISBN-13 across `ReservationService` & `ReservationExpiryService`; extra returned copies route to `AVAILABLE`. | **Resolved** |
| `REV-S3-002` | **High** | Scalar `isbn13` lookup + deterministic sorted `findByIsbn13ForUpdate` book-first locking across reserve, expiry, checkout, and return. | **Resolved** |
| `REV-S3-003` | **High** | `LoanRenewalService` resolves `isbn13`, locks `Book` first, expires overdue holds, and reloads fresh `Loan`; `ReturnService` locks `Book` first. | **Resolved** |
| `REV-S3-004` | **High** | Added `@Lock(PESSIMISTIC_WRITE)` `FineRepository.findByFineIdForUpdate` in `FineSettlementService.settle()`. | **Resolved** |
| `REV-S3-005` | **High** | Removed row-count shrink-reset in `NaturalIdGenerator` → strictly monotonic `Math.max(last, dbMax) + 1` inside `synchronized`. | **Resolved** |
| `REV-S3-006`..`008` | **Medium** | Strict non-null `holdUntil` & pos-`1` checks; duplicate active `(member, isbn13)` loan guard; ownership-before-status `403` on cancel IDOR. | **Resolved** |
| `REV-S3-009`..`012` | **Medium** | Single-snapshot overdue report read; `data-testid` `BigDecimal` KPI assertions in `ST-23`; CDP viewport & HTTP `200` checks in `ST-25`/`ST-27`; librarian `POST /desk/reservations` reserve-on-behalf (`24/24` CSRF forms). | **Resolved** |
| `REV-S3-013`, `015`, `016` | **Low** | Fixed `ST-03..08` UC-IDs (`DEF-S3-02`); hardcoded copy matrix, `COPY_AVAILABLE` & batch-author `times(1)` assertions; `BR-006` cooldown receipt & flash notes. | **Resolved** |
| `REV-S3-014` | **Low** | Sequential `@Order` E2E journey records accepted for `v1.0`; per-test seeding queued for `v1.1`. | **Documented (`v1.1`)** |

## 7.2 Whole-Project Retrospective (`docs/04-sprints/sprint-3/RETROSPECTIVE.md`)

### Engineering Evolution (`S1` → `S2` → `S3 / v1.0`)

| Engineering Metric | Sprint 1 (`hw03-final`) | Sprint 2 (`hw04-final`) | Sprint 3 / `v1.0` (`07d196e`) | Delta (`S1` → `v1.0`) |
|---|---:|---:|---:|---:|
| Main Java classes / Test Java files | `74` / `31` | `113` / `56` | **`142` / `96`** | `+68` / `+65` |
| Thymeleaf templates / Offline static assets | `13` / `2` | `21` / `2` | **`25` / `3`** | `+12` / `+1` |
| Pure Unit / Integration / System (Maven) | `132` (mixed) / `0` | `269` (mixed) / `0` | **`269` / `243` / `27` (`539`)** | **`4.1×` growth** |
| Python Seed v2 / CSRF forms / External CDNs | `80` / `7` / `0` | `80` / `18` / `0` | **`80` / `24` / `0`** | `100%` offline |
| Tracked `data/db` / Missing CSE305 headers | `0` / `0` | `0` / `0` | **`0` / `0`** | `100%` compliant |

<div style="page-break-before: always;"></div>

### Sprint 2 Action Items Verification (`ACT-S3-01`..`ACT-S3-05`)

| ID | Action Item | Status | Commit / Evidence |
|---|---|---|---|
| **`ACT-S3-01`** | Option B3 (`ReservationStatus` 5 values, `Notification`, `EnumValuesTest` `18 -> 21`); preserve Option A3 | **Closed** *(A3 preserved)* | `cfa95d6`, `acb2955` |
| **`ACT-S3-02`** | Shared `FineSummaryService` across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, `/me/account` | **Closed** | `c908308`, `109e2b5`, `80d06ba` |
| **`ACT-S3-03`** | Pre-batch `Book.authors` (`N+1` fix) + thread-safe monotonic `NaturalIdGenerator` | **Closed** | `c908308`, `acb2955`, `80d06ba` |
| **`ACT-S3-04`** | Archive unauthenticated `trello-start.png`, `trello-mid.png`, `trello-end.png` | **Closed** | `7f658b6`, `f406599`, `8fee262` |
| **`ACT-S3-05`** | Verify Render Free Docker auto-deploy (`main`) after `v1.0` merge & live smoke checks | **Step 8 Release** | Verified immediately post-tag `v1.0`; logged in `PROJECT_STATE.md` |

- **Key Whole-Project Lessons Learned:** (1) Always lock aggregate roots (`Book` / `Fine`) first via scalar natural-key lookups before reading mutable JPA entities; (2) separating the implementation builder from an independent read-only auditor (`Main Agent` ↔ `Codex gpt-6.3-astra`) uncovered `5` High concurrency/locking defects that happy-path tests alone missed; (3) explicit role-based `--local` author rotation, synthetic-only data (`BR-018`), and strict Red→Green TDD kept academic integrity and velocity aligned at `24.0 pts/sprint`.

---

# Part 8 — Offline Run Guide, Packaging & Release

## 8.1 Reproducible Commands (Windows PowerShell — 100% Offline)

```powershell
.\tools\set-author.ps1 ibrahim                    # or: omer (--local only)
mvn.cmd -B test                                   # 512/512 Surefire (269 Unit + 243 Integration)
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem  # 27/27 Selenium/NFR
python -m unittest discover -s tools/data/tests   # 80/80 Seed v2 OK
python tools/agile/validate_backlog.py            # OVERALL: PASS
python tools/agile/make_sprint3_charts.py         # Regenerates burndown & velocity SVG/PNG
.\mvnw.cmd spring-boot:run                        # Starts offline at http://localhost:8080
python tools/export-pdf.py `
  --input docs/04-sprints/sprint-3/HW05_MVP_Sprint3.md `
  --docs-output docs/04-sprints/sprint-3/HW05_MVP_Sprint3.pdf `
  --root-output HW05_MVP_Sprint3.pdf             # Byte-identical leak-free PDF
.\tools\package.ps1 05                            # Builds dist/cse305_hw05_231805033_231805026.zip
```

## 8.2 Public Live Demo (`DEC-32` — Render Docker) & GitHub Release

- **Live Demo:** `https://cse305-library-management-system.onrender.com` *(Render Free Docker Web Service tracking `main`, ephemeral in-memory H2, `/h2-console` disabled — `ACT-S3-05` verified on `v1.0` merge)*.
- **GitHub Release (`v1.0`):** Published from annotated tag **`v1.0`** at [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) attaching `cse305_hw05_231805033_231805026.zip` and `HW05_MVP_Sprint3.pdf`.

> [!IMPORTANT]
> **Individual ADUZEM Upload Reminder:** Both **Ibrahim Temur** (`231805033`) and **Omer Faruk Kuş** (`231805026`) MUST upload `cse305_hw05_231805033_231805026.zip` individually from their own personal ADUZEM accounts before **`2027-01-12 23:59`**.

# Revision History

| Version | Date | Author(s) | Summary |
|---|---|---|---|
| `1.0` | `2027-01-01` | Ibrahim Temur (`231805033`, PO & QA) · Omer Faruk Kuş (`231805026`, SM) | Final HW05 Option B — Sprint 3 / MVP `v1.0` release report (`72/88 pts`, `539/539` Maven + `80/80` Python tests, Codex `REVIEW.md` PASS, `v1.0` annotated tag). |
