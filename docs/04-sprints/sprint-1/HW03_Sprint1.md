<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Consolidated HW03 Option B submission document uniting the Sprint 1 Backlog, working increment & test evidence, LMS-008 design spike (DEC-31), independent QA/security review, Sprint 1 retrospective, Trello closure snapshot, and offline run/demo login guide.
-->
# HW03 — Agile Process: Sprint 1 Increment, Review & Retrospective

## Library Management System (LMS)

| | |
|---|---|
| **Course** | CSE305 Software Engineering — Adnan Menderes University (ADU), Department of Computer Engineering |
| **Instructor** | Assoc. Prof. Dr. Fatih Soygazi |
| **Project** | Library Management System (LMS) |
| **Team & Scrum roles** | **Ibrahim Temur** (`231805033`) — Product Owner · **Omer Faruk Kuş** (`231805026`) — Scrum Master (both: Developer, Architect, QA, Reviewer) |
| **Document version** | `1.1` |
| **Document date** | 2026-12-12 |
| **Submission** | HW03 — Option B: Agile Process (Sprint #1), due **Tuesday 2026-12-15** |
| **Archive** | `cse305_hw03_231805033_231805026.zip` (created with `.\tools\package.ps1 03` / `python3 tools/package.py 03`) |
| **GitHub repository** | [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) |
| **Trello Sprint Board** | [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) |
| **Public Live Demo** | [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) *(Render Docker Free Tier — [`LIVE_DEMO.md`](LIVE_DEMO.md), `DEC-32`)* |

> [!NOTE]
> **How to read this document.** This consolidated report summarizes the complete **HW03 Option B (Agile Process — Sprint #1)** delivery and links to the authoritative repository artifacts: [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md), [`REVIEW.md`](REVIEW.md), [`RETROSPECTIVE.md`](RETROSPECTIVE.md), [`LIVE_DEMO.md`](LIVE_DEMO.md), [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md), [`SPRINT1_DCD.md`](../../03-design/SPRINT1_DCD.md), [`SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md) (`DEC-31`), [`UI_GUIDE.md`](../../03-design/ui/UI_GUIDE.md), [`TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) (§7), [`README.md`](../../../README.md), and [`data/README.md`](../../../data/README.md). Every metric, commit hash, class signature, and test count below is verified against the actual codebase (`src/main/java`), automated tool outputs (`.\mvnw.cmd test`, `tools/data/tests`, `tools/agile/validate_backlog.py`), and Git history.

**Contents:** [Part 1 — Sprint 1 Executive Summary & Backlog Delivery](#part-1--sprint-1-executive-summary-backlog-delivery) · [Part 2 — Working Software Increment, UML Diagrams & Automated Test Evidence](#part-2--working-software-increment-uml-diagrams-automated-test-evidence) · [Part 3 — Design Spike LMS-008 Summary (DEC-31)](#part-3--design-spike-lms-008-summary-dec-31) · [Part 4 — Independent QA, Security & Process Review Summary](#part-4--independent-qa-security-process-review-summary) · [Part 5 — Sprint 1 Retrospective & Trello Closure Evidence](#part-5--sprint-1-retrospective-trello-closure-evidence) · [Part 6 — Offline Run Guide, Synthetic Demo Login & Public Live Demo](#part-6--offline-run-guide-synthetic-demo-login-public-live-demo) · [Revision History](#revision-history)

---

# Part 1 — Sprint 1 Executive Summary & Backlog Delivery

## 1.1 Option B Scope, Sprint Window & Sprint Goal

Under architectural decision **`DEC-25`**, the team executed **HW03 Option B (Agile Process — Sprint #1)** rather than standalone UP Elaboration diagrams (`Option A`), embedding design inside user stories via **Stitch MCP UI prototypes** (`docs/03-design/ui/`), domain/security decisions (`DEC-26`..`DEC-31`), and the dedicated **`LMS-008`** technical spike (`SPIKE_LMS-008.md`).

- **Sprint 1 Working Window:** `2026-12-01` – `2026-12-15` (confirmed HW03 due date: `2026-12-15`). All `6/6` committed Sprint 1 Must stories, the independent QA/security audit (`REVIEW.md`), TDD remediation fixes (`fix/sprint-1-review-findings`), and Sprint 1 closure artifacts were completed ahead of schedule by `2026-12-08`.
- **Sprint 1 Goal:** *"Stand up the end-to-end offline LMS foundation: persist the frozen HW01 domain model in H2, seed reproducible Seed v2 data with current-date shifting, enforce BCrypt authentication and role-based access control, deliver searchable catalog and book detail views, enable librarian book CRUD and copy lifecycle management, and finalize the reservation/compensation design spike."*
- **Verified 3-Step Demo Flow:** (1) Automated startup Seed v2 + `63` BCrypt credential load into H2; (2) RBAC login/logout across `ROLE_LIBRARIAN`, active `ROLE_MEMBER`, and `SUSPENDED` `ROLE_MEMBER` (`BR-011`) + partial title/author/ISBN-13 catalog search (`BR-014` `REFERENCE ONLY` badges); (3) Librarian book create/edit/safe-delete and GoF `BookCopyState` copy registration & lifecycle transitions.

## 1.2 Story-Level Delivery & Effort Breakdown

| Story | Title | MoSCoW | Pts | Classic h | Planned Human h | Actual Human h | Variance | Tasks | Owner | Reviewer | Merge Commit (`develop`) |
|---|---|---|---:|---:|---:|---:|---:|---:|---|---|---|
| `LMS-001` | Domain model and persistence skeleton | Must | 3 | 6.0 | 3.5 | 1.0 | -71.4% | 4/4 | Ibrahim Temur | Omer Faruk Kuş | `3b8209b` |
| `LMS-002` | Seed loader with date shifting | Must | 5 | 10.0 | 5.0 | 1.0 | -80.0% | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `9efaff0` |
| `LMS-003` | Login/logout with BCrypt demo passwords and RBAC | Must | 5 | 10.0 | 5.0 | 1.5 | -70.0% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `9503e0e` |
| `LMS-004` | Catalog search and book detail | Must | 3 | 6.0 | 3.5 | 1.0 | -71.4% | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `eb3aa96` |
| `LMS-005` | Book CRUD, copy registration and copy lifecycle | Must | 8 | 16.0 | 7.5 | 2.0 | -73.3% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `ddb1525` |
| `LMS-008` | Design spike: compensation tracking and reservation terminal states | Must | 2 | 4.0 | 4.0 | 1.0 | -75.0% | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `82dff15` |
| **Total** | **`6` Sprint 1 Must Stories (`6/6 Done`)** | **Must** | **`26`** | **`52.0`** | **`28.5`** | **`7.5`** | **`-73.7%`** | **`30/30`** | **`3` Ibrahim / `3` Omer** | **`3` Omer / `3` Ibrahim** | **All merged (`550ace8` w/ review fixes)** |

## 1.3 Velocity, Capacity & `RISK-H01` Evaluation

- **Velocity:** Committed `26` story points -> Delivered **`26` story points (`100%`)**, **`0` stories deferred**.
- **Capacity Comparison:** `7.5 h` actual human effort vs. `28.5 h` planned (`-21.0 h` / `-73.7%`), well inside both the frozen HW02 net baseline (`30.2 h`) and the post-midterm net window (`48.5 h` = `70.0 h` gross `- 6.0 h` ceremonies `- 5.0 h` HW03 packaging `- 10.5 h` 15% buffer).
- **`RISK-H01` Trigger (`SPRINT_PLAN.md` §3):** `actual human hours / classic effort = 7.5 / 52.0 = 0.144`, safely below the `0.45` re-plan trigger threshold — zero Sprint 2 or Sprint 3 scope reductions are needed.

---

# Part 2 — Working Software Increment, UML Diagrams & Automated Test Evidence

## 2.1 Implemented Vertical Slice (`src/` — `74` Main Java Classes, `13` Thymeleaf Templates)

1. **`LMS-001` Domain Model & Persistence (`DEC-27`, `edu.adu.lms.domain` & `edu.adu.lms.repository`):**
   - Implemented all `6` HW01 enumerations (`18` values total), `7` JPA entities (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) using surrogate `Long id` primary keys and natural business keys, and `7` Spring Data JPA repositories.
   - Preserved the frozen HW01 conceptual schema: omitted direct `Fine -> Member` foreign keys (navigating `Fine -> Loan -> Member`), exposed `Loan.getCompensationAmount()` as `@Transient` (`2.00 * appraisedValue`), and enforced the single `ACTIVE` loan per `copyBarcode` invariant via a unique `loans.active_copy_barcode` guard.
2. **`LMS-002` Reproducible Seed v2 Loader (`DEC-28`, `edu.adu.lms.seed`):**
   - Implemented transactional, FK-ordered, idempotent loading from `data/seed/*.json` (`782` books [`779` circulating, `3` `referenceOnly`], `1,706` physical copies [`1,624` `AVAILABLE`, `59` `LOANED`, `15` `MAINTENANCE`, `5` `LOST`, `3` `RESERVED`], `60` members [`40` `STUDENT`, `10` `ACADEMIC_STAFF`, `10` `ADMINISTRATIVE_STAFF`; `55` `ACTIVE`, `5` `SUSPENDED`], `3` librarians, `164` loans [`59` `ACTIVE`, `100` `RETURNED`, `5` `LOST`], `47` fines [`26` `UNPAID` = `187.50 TRY`, `16` `PAID`, `5` `WAIVED`], and `22` reservations [`19` `WAITING`, `3` `READY`]).
   - `SeedDateShifter` computes `delta = ChronoUnit.DAYS.between(2026-10-22, LocalDate.now(clock))` once per load, shifting operational dates uniformly while preserving `null` return dates on `LOST` loans and leaving `Book.firstPublishYear` unshifted.
3. **`LMS-003` Authentication, BCrypt & RBAC (`DEC-29`, `edu.adu.lms.security` & `edu.adu.lms.web`):**
   - Stored BCrypt (`$2a$10$...`) hashes in a separate `account_credentials` table (`63` synthetic accounts seeded at `@Order(20)` after `@Order(10)` `SeedStartupRunner`), keeping `Librarian`, `Member`, and `data/seed/*.json` free of password fields (`NFR-008`, `OPEN-05`).
   - Enforced Spring Security 6 form login (`/login`), CSRF-protected `POST /logout` and all `7` application POST forms, RBAC (`/admin/**` and `/desk/**` -> `ROLE_LIBRARIAN`, `/me/**` -> `ROLE_MEMBER`, `/catalog/**` -> authenticated roles, `/h2-console/**` -> `ROLE_LIBRARIAN` only), and `MemberCirculationGuard` (`BR-011` login-allowed + `403` block on circulation routes for `SUSPENDED` members).
4. **`LMS-004` Catalog Search & Book Detail (`edu.adu.lms.catalog`, `CatalogController`):**
   - Delivered partial case-insensitive search (`BookSpecifications`) over `title`, `authors` (`EXISTS` subquery), and `isbn13` (normalized via `REV-S1-005`), category/availability filters (`ALL`, `AVAILABLE_ONLY`, `REFERENCE_ONLY`), server pagination, batch author/copy-count queries (`open-in-view=false`), all `5` copy status badges, and `REFERENCE ONLY` banners (`BR-014`).
5. **`LMS-005` Book CRUD, Copy Registration & GoF State Lifecycle (`DEC-30`, `edu.adu.lms.domain.state`, `edu.adu.lms.admin`, `BookAdminController`):**
   - Implemented stateless GoF **State** (`BookCopyState`: `AvailableState`, `LoanedState`, `ReservedState`, `MaintenanceState`, `LostState`, `BookCopyStates`; `BookCopy.transitionTo`), `Isbn13Validator`, safe physical delete guards, `LMS-COPY-*` registration, and `BR-017` protection blocking manual `LOST -> AVAILABLE` on closed `LOST` loans (`REV-S1-001`).
6. **Stitch MCP UI-First Design & Offline Assets (`DEC-26`, `NFR-004`):** `22` desktop prototypes (`docs/03-design/ui/sprint-{1,2,3}/`, `UI_GUIDE.md`) designed before coding; `13` Thymeleaf templates + `lms.css` + inline SVGs (`0` external CDNs).

<div style="page-break-before: always;"></div>

## 2.2 Sprint 1 System Sequence Diagrams (SSD — Black-Box Operations)

Full traceability & operation contracts: [`docs/03-design/SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md). Four black-box System Sequence Diagrams map Sprint 1 user-facing flows (`LMS-003`..`LMS-005`) to frozen HW02 use cases (`UC-01`, `UC-02`, `UC-03`, `UC-10`) and business rules (`BR-001`, `BR-011`, `BR-017`).

### SSD-1 — Authentication, Role Redirect & RBAC (`LMS-003`, `UC-02`, `UC-10`, `BR-001`, `BR-011`)

<img src="../../03-design/images/ssd-lms-003-login-rbac.svg" alt="SSD-1 LMS-003 Login and RBAC" style="max-height: 168mm;">

- **Role Landing & BCrypt:** `LmsUserDetailsService` authenticates against `AccountCredential` BCrypt hashes and redirects librarians to `/admin/dashboard` and members to `/me/account` (`RoleBasedAuthSuccessHandler`).
- **RBAC & `BR-011` Guard:** `SecurityConfig` blocks member access to `/admin/**`, `/desk/**`, and `/h2-console/**` (`403`), while `MemberCirculationGuard` keeps `SUSPENDED` members read-only (`403` on `/me/loans/**` and `/me/reservations/**`).

<div style="page-break-before: always;"></div>

### SSD-2 — Catalog Search, Filtering & Book Detail (`LMS-004`, `UC-01`)

<img src="../../03-design/images/ssd-lms-004-catalog-search.svg" alt="SSD-2 LMS-004 Catalog Search and Book Detail" style="max-height: 168mm;">

- **Dynamic Query & Normalization:** `CatalogSearchCriteria.of(...)` normalizes `q`, `category`, `availability` (`ALL`, `AVAILABLE_ONLY`, `REFERENCE_ONLY`), `page`, and `size` (`10`/`25`/`50`) for `BookSpecifications`.
- **Detail & Missing Title:** `GET /catalog/{isbn13}` returns `BookDetail` (bibliographic metadata, per-status copy counts, `CopyItem[]`), or `404 Not Found` (`BookNotFoundException`).

<div style="page-break-before: always;"></div>

### SSD-3 — Librarian Book CRUD & Safe Delete Guard (`LMS-005a`, `UC-03`)

<img src="../../03-design/images/ssd-lms-005a-book-crud.svg" alt="SSD-3 LMS-005a Librarian Book CRUD" style="max-height: 185mm;">

- **ISBN-13 & Form Validation:** Creation and updates (`ROLE_LIBRARIAN` + CSRF) validate checksum-checked ISBN-13 (`Isbn13Validator`), 1–5 authors (`<= 128` chars), and unique ISBNs (`DuplicateIsbnException`).
- **Integrity Delete Guard:** `BookAdminService.delete(isbn13)` throws `BookDeletionNotAllowedException` whenever active loans, historical loans, reservations, or physical copies exist.

<div style="page-break-before: always;"></div>

### SSD-4 — Copy Registration & GoF Lifecycle Transitions (`LMS-005b`, `UC-03`, `BR-017`)

<img src="../../03-design/images/ssd-lms-005b-copy-lifecycle.svg" alt="SSD-4 LMS-005b Copy Registration and Lifecycle" style="max-height: 180mm;">

- **Barcode & Initial State Guard:** New copies require `^LMS-COPY-\d{4,8}$` barcodes and initial status in `MANUAL_INITIAL_STATUSES` (`AVAILABLE` or `MAINTENANCE`).
- **GoF State & `BR-017` Lock:** `CopyLifecycleService.changeStatusManually(...)` blocks transitions from/to `MANUAL_LOCKED_STATUSES` (`LOANED`, `RESERVED`) and forbids manual `LOST -> AVAILABLE` when `hasClosedLostLoan(barcode)` is true (`BR-017`).

<!-- landscape:start -->
<h2>2.3 Sprint 1 Design Class Diagrams (DCD — White-Box Layered Design)</h2>
<p>Full class notes &amp; state transition matrix: <code>docs/03-design/SPRINT1_DCD.md</code>. Three focused white-box Design Class Diagrams document the exact Java classes, signatures, JPA multiplicities, Spring Security components, and GoF <code>BookCopyState</code> hierarchy implemented under <code>src/main/java/edu/adu/lms/**</code>.</p>
<h3>DCD-1 — Domain Model, Credentials &amp; JPA Repositories (<code>edu.adu.lms.domain</code>, <code>domain.enums</code>, <code>repository</code>)</h3>

<img src="../../03-design/images/dcd-1-domain-persistence.svg" alt="DCD-1 Domain and Persistence" style="max-height: 132mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-2a — Web Controllers, Application Services &amp; Spring Security (<code>web</code>, <code>catalog</code>, <code>admin</code>, <code>security</code>)</h3>

<img src="../../03-design/images/dcd-2a-web-application-security.svg" alt="DCD-2a Web Application and Security" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-2b — GoF State Pattern (<code>BookCopyState</code>) &amp; <code>CopyLifecycleService</code> (<code>BR-017</code>)</h3>

<img src="../../03-design/images/dcd-2b-gof-book-copy-state.svg" alt="DCD-2b GoF BookCopyState Pattern" style="max-height: 148mm;">
<!-- landscape:end -->

## 2.4 Automated Verification Evidence (Executed `2026-12-08`, Re-Verified `2026-12-12`)

| Verification Suite / Check | Command Executed | Exact Verified Result (`2026-12-12`) | Verdict |
|---|---|---|---|
| **Maven JUnit 5 Suite** (`31` test classes) | `.\mvnw.cmd test` | `Tests run: 132, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`, `01:26 min`) | **PASS** |
| **Python Seed v2 Validation Suite** | `python -m unittest discover -s tools/data/tests` | `Ran 80 tests in 0.844s` — `OK` | **PASS** |
| **Backlog, Capacity, Dependency & Seed Cross-Check** | `python tools/agile/validate_backlog.py` | `21` stories (`88` pts, `90.0` human h, `173.0` classic h), `105` tasks, `Mismatches: none` · `OVERALL: PASS` | **PASS** |
| **Untracked Runtime H2 Database Guard** | `git ls-files data/db` | Empty output (`0` tracked database files) | **PASS** |
| **Mandatory CSE305 3-Line Header Audit** | Non-JSON/non-wrapper tracked + `docs/03-design` scan | `234/234` checked files carry exact header (`0` missing) | **PASS** |
| **Offline Asset / External CDN Scan (`NFR-004`)** | `src`/`href`/`url` scan over `templates/**` & `static/**` | `0` external `http://` / `https://` / `@import` asset URLs | **PASS** |

---

# Part 3 — Design Spike LMS-008 Summary (DEC-31)

Full specification, Mermaid `stateDiagram-v2`, and `erDiagram`: [`docs/03-design/SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md).

- **Topic A — Lost-Copy Compensation Tracking (`BR-010`, `BR-017` -> Option A3):** Introduce a dedicated `LostCompensation` entity (`lost_compensations`) and `CompensationStatus` enum (`UNPAID`, `PAID`, `WAIVED`) with a unique `0..1` FK to `Loan` (`loan_id`). `LostCompensation` delegates `2.00 * appraisedValue` calculation to `Loan`, records `appraisedValue`, `assessedOn`, `settledOn`, and `settledBy` (`Librarian`), and keeps `Fine` strictly dedicated to `0.25 TRY/day` overdue penalties (`BR-010`) without altering frozen `loans` or `fines` tables.
- **Topic B — Reservation Terminal States & Notifications (`CON-004`, `BR-012` -> Option B3):** Extend `ReservationStatus` from `{WAITING, READY}` to `{WAITING, READY, FULFILLED, CANCELLED, EXPIRED}`, make `queue_position` nullable on terminal closures, add `closed_on`, `closed_by_librarian_id`, `fulfilled_loan_id`, and a `DEC-27`-style unique `open_member_book_key` enforcing one open hold per `(member, book)` in H2, and introduce an in-app `Notification` entity (`notifications`) for hold-ready alerts without SMTP/SMS gateways (`CON-004`).
- **Sprint 3 Impact & Calibration:** Expanding `ReservationStatus` (`2 -> 5` values) and adding `CompensationStatus` (`3` values) requires updating `EnumValuesTest` from `18` to `21` enum constants in Sprint 3. Sprint 3 estimates remain calibrated at `LMS-016` (`5.5 h`, unchanged) and `LMS-017` (`8.5 h`, `+0.5 h` absorbed).

---

# Part 4 — Independent QA, Security & Process Review Summary

Full audit report: [`docs/04-sprints/sprint-1/REVIEW.md`](REVIEW.md). An independent read-only audit of all `73` commits (`182` changed files) since `hw02-final` (`docs/sprint-1-review`, `643f873`) scored **PASS WITH MINOR FINDINGS** (`0` Critical, `0` High, `2` Medium, `4` Low, `2` Info). All `Medium` findings and actionable Sprint 1 items were resolved via strict TDD on `fix/sprint-1-review-findings` (`550ace8`, expanding the JUnit 5 suite from `127` to `132` tests) and Sprint 1 closure (`docs/sprint-1-closure`):

| ID | Severity | Finding Summary | Resolution Status (`2026-12-08`) |
|---|---|---|---|
| `REV-S1-001` | **Medium** | Manual `LOST -> AVAILABLE` transitions risked detaching seeded/closed `LOST` loans (`BR-017`). | **Resolved (`6113e2c`)** — Blocked manual `LOST -> AVAILABLE` when `LoanRepository.existsByBookCopyBarcodeAndStatus(barcode, LoanStatus.LOST)` is true; verified by `CopyLifecycleServiceTest` & `BookAdminControllerTest`. |
| `REV-S1-002` | **Medium** | Unvalidated `> 128`-char items inside `authorsText`/`subjectsText` caused H2 constraint `500` errors. | **Resolved (`a3a4e0e`)** — Enforced `128`-char per-item bounds in `BookForm`/`BookAdminService`/`BookAdminController` and rendered `th:errors="*{subjectsText}"`. |
| `REV-S1-003` | **Low** | Fail-open non-`LmsUserPrincipal` fallback and live-session suspension check in `MemberCirculationGuard`. | **Deferred to Sprint 2** — Tracked as `ACT-S2-01` (`LMS-006`, `LMS-007`). |
| `REV-S1-004` | **Low** | Mobile `< 1024px` sidebar drawer toggle (`UI_GUIDE.md` §5) and Sprint 2 placeholder sidebar links. | **Deferred to Sprint 2** — Tracked as `ACT-S2-02` (`LMS-006`, `LMS-007`, `LMS-010`). |
| `REV-S1-005` | **Low** | Catalog search query did not match hyphenated/spaced ISBN-13 inputs (`978-0-8247-2287-6`). | **Resolved (`c65423b`)** — Added `extractIsbnDigits` normalization (`>= 4` digits) in `BookSpecifications.matchesText`. |
| `REV-S1-006` | **Low** | Stale pre-coding sentences in `SPRINT_BACKLOG.md` & `UI_GUIDE.md` and split GFM table in `ai-usage-log.md`. | **Resolved** — Updated docs to reflect completed Sprint 1 baseline (`validate_backlog.py` -> `OVERALL: PASS`). |
| `REV-S1-007` | **Info** | Default Spring Boot Whitelabel Error Page on `403`/`404`/`400` responses. | **Deferred to Sprint 2** — Tracked as `ACT-S2-03`. |
| `REV-S1-008` | **Info** | Sprint 1 closure ceremony artifacts (`RETROSPECTIVE.md`, Trello snapshot, `README.md`, `package.ps1 03`). | **Resolved (`2026-12-08`)** — Completed and packaged on `docs/sprint-1-closure` / `hw03-v2`. |

---

# Part 5 — Sprint 1 Retrospective & Trello Closure Evidence

Full retrospective: [`docs/04-sprints/sprint-1/RETROSPECTIVE.md`](RETROSPECTIVE.md).

## 5.1 What Went Well & What Didn't Go Well

- **What Went Well:**
  1. **Strict TDD Discipline:** Failing JUnit 5 tests (`test:` commits) preceded implementation on every branch, scaling coverage cleanly from `1` to `132` tests.
  2. **Live Browser Verification (`/browser`):** Interactive browser checks during `LMS-004`/`LMS-005` caught Thymeleaf same-tag `th:if` + `th:replace` precedence bugs on conditional sidebar and `REFERENCE ONLY` badges, prompting permanent `<th:block th:if="...">` wrappers and regression tests.
  3. **Independent Cross-Model Audit:** Read-only code & security review surfaced and closed `REV-S1-001`, `REV-S1-002`, `REV-S1-005`, and `REV-S1-006` before HW03 packaging.
  4. **Offline Fidelity & Frozen Schema (`NFR-004`, `DEC-27`..`31`):** Zero external CDNs while preserving the HW01 conceptual schema and clean `--local` shared-workstation Git authorship (`83` total / `71` non-merge commits since `hw02-final`).
- **What Didn't Go Well & Calibration Notes:**
  1. **Effort Estimation Variance (`7.5 h` actual vs. `28.5 h` planned, `-73.7%`):** Agentic AI-assisted coding velocity yielded a `0.144` actual/classic ratio; Sprint 2 scheduling should calibrate working slots with the PO while keeping frozen HW02 baseline tables untouched.
  2. **Day-1 Remote VM / Proxy Friction:** Initial remote Linux VM JDK truststore/proxy limits required `tools/mvnw-vm.sh` before smooth local Windows execution (`.\mvnw.cmd`).
  3. **Missing Start/Midpoint Trello Snapshots:** Only `trello-end.png` was captured on `2026-12-08` (`trello-start.png` and `trello-mid.png` were not archived during rapid story execution).

## 5.2 Action Items for Sprint 2 & Sprint 3

| ID | Source | Action Item Summary | Owner | Target Timing |
|---|---|---|---|---|
| `ACT-S2-01` | `REV-S1-003` | Make `MemberCirculationGuard` fallback fail-closed and enforce live `Member.status` / session invalidation on suspension. | Ibrahim / Omer | Sprint 2 (`LMS-006`, `LMS-007`) |
| `ACT-S2-02` | `REV-S1-004` | Add offline `< 1024px` mobile sidebar drawer toggle (`UI_GUIDE.md` §5) and wire Sprint 2 desk routes. | Omer / Ibrahim | Sprint 2 (`LMS-006`, `LMS-007`, `LMS-010`) |
| `ACT-S2-03` | `REV-S1-007` | Add custom offline Thymeleaf error shell (`403`/`404`) matching `layout/base.html`. | Ibrahim Temur | Sprint 2 UI Polish |
| `ACT-S2-04` | `LMS-008` (`DEC-31`) | Implement Option A3 (`LostCompensation`) & Option B3 (`ReservationStatus` + `Notification`), updating `EnumValuesTest` (`18 -> 21`). | Omer / Ibrahim | Sprint 3 (`LMS-016`, `LMS-017`, `LMS-012`) |
| `ACT-S2-05` | Trello Process | Execute `2026-12-09`–`10` Free-plan public audit and archive `trello-start.png` **before** pulling the first Sprint 2 card. | Omer Faruk Kuş | `2026-12-09` & Sprint 2 Kickoff |
| `ACT-S2-06` | `RISK-H01` QA | Calibrate Sprint 2 human-hour schedule with PO (`0.144` ratio) and retain pre-HW04 cross-model audit. | Both (PO + SM) | Sprint 2 Planning & Pre-HW04 |

<!-- landscape:start -->
<h2>5.3 Live Trello Closure State (<code>2026-12-08</code>)</h2>
<p>Read-only verification of <a href="https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board"><code>https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board</code></a> confirmed <code>permissionLevel: public</code>, <strong>0</strong> cards in <code>Sprint 1 (Dec 1–15)</code>, <strong>0</strong> cards in <code>In Progress</code>, <strong>8</strong> cards in <code>Done</code> (<code>HW01</code>, <code>HW02</code>, and all <code>6</code> Sprint 1 stories <code>LMS-001</code>..<code>LMS-005</code> + <code>LMS-008</code>), and <strong>30/30</strong> checklist items checked. Only <code>docs/04-sprints/sprint-1/images/trello-end.png</code> was archived at Sprint 1 close.</p>
<h3>Sprint 1 Closure Trello Snapshot (<code>2026-12-08</code>)</h3>

<img src="images/trello-end.png" alt="CSE305 LMS Sprint Board — Sprint 1 Closure (2026-12-08)" style="max-height: 132mm;">
<!-- landscape:end -->

---

# Part 6 — Offline Run Guide, Synthetic Demo Login & Public Live Demo

## 6.1 Build, Test & Run Commands (100% Offline)

```powershell
# 1. Select repository-local Git author (never modify --global)
.\tools\set-author.ps1 omer     # or: .\tools\set-author.ps1 ibrahim

# 2. Run automated verification suites
.\mvnw.cmd test
python -m unittest discover -s tools/data/tests
python tools/agile/validate_backlog.py

# 3. Start the offline Spring Boot application (Seed v2 + 63 BCrypt accounts auto-loaded)
.\mvnw.cmd spring-boot:run

# 4. Package HW03 submission archive (dist/cse305_hw03_231805033_231805026.zip)
.\tools\package.ps1 03
```

- **Application URL:** `http://localhost:8080` (redirects to `/login`, then `/admin/dashboard` for librarians or `/me/account` for members).
- **H2 Console (`ROLE_LIBRARIAN` only):** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:file:./data/db/lms;AUTO_SERVER=TRUE`, user: `sa`, password: empty).

## 6.2 Synthetic Demo Login Accounts (`data/README.md` §9)

Login accepts case-insensitive `username`/`email` (librarians) or `memberId`/`email` (members):

| Role / Member Type | Synthetic Accounts | Demo Password | Example Login | Access & Behavior Notes |
|---|---|---|---|---|
| `ROLE_LIBRARIAN` | `syn-lib-0001`..`0003` (`3`) | `StaffPass2025!` | `syn-lib-0001` | Full catalog CRUD (`/admin/books/**`), copy lifecycle, `/catalog/**`, `/h2-console` |
| `ROLE_MEMBER` (`STUDENT`) | `SYN-STU-0001`..`0040` (`40`) | `StudentPass2025!` | `SYN-STU-0001` *(active)* / `SYN-STU-0018` *(`SUSPENDED`)* | Quota `3` books (`BR-002`); `SUSPENDED` members view `/me/account` (`BR-011` alert) while circulation actions return `403` |
| `ROLE_MEMBER` (`ACADEMIC_STAFF`) | `SYN-STF-0001`..`0010` (`10`) | `FacultyPass2025!` | `SYN-STF-0001` | Quota `7` books (`BR-002`), `30`-day loan duration |
| `ROLE_MEMBER` (`ADMINISTRATIVE_STAFF`) | `SYN-ADM-0001`..`0010` (`10`) | `AdminStaffPass2025!` | `SYN-ADM-0001` | Quota `3` books (`BR-002`), `30`-day loan duration |

## 6.3 Public Live Demo (Render Docker Deployment — `DEC-32`)

Full live demo guide & endpoint verification log: [`docs/04-sprints/sprint-1/LIVE_DEMO.md`](LIVE_DEMO.md) (recorded under `DEC-32` after Vercel Container Runtime beta failed with `"Container service must specify an entrypoint"`).

- **Public Demo URL:** [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com)
- **Container & Runtime Setup:** Built via the multi-stage root [`Dockerfile`](../../../Dockerfile) (Maven 3.9 + Eclipse Temurin 17 JRE, copying `data/seed` into `/app/data/seed`) and [`.dockerignore`](../../../.dockerignore), listening on `-Dserver.port=${PORT:-8080}` with `-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1`.
- **Ephemeral In-Memory H2 & Security Hardening:** Runs on `SPRING_DATASOURCE_URL=jdbc:h2:mem:lms;DB_CLOSE_DELAY=-1` with **`SPRING_H2_CONSOLE_ENABLED=false`** (so `/h2-console` returns `HTTP 404` even for an authenticated librarian).
- **Preloaded Seed v2 & Auth Baseline (`data/seed/*.json`):** `782` books, `1,706` physical copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations, and `63` synthetic BCrypt login credentials (use the §6.2 accounts above).
- **Known Render Free-Tier Limits:**
  1. **Idle Sleep & Cold Start:** Render Free Web Services spin down after ~15 minutes of inactivity and require ~1–2 minutes to cold-boot, ingest Seed v2, and hash `63` BCrypt accounts (mitigated during Sprint 1 review via a 5-minute UptimeRobot ping on `/login`).
  2. **Non-Persistent Data:** Changes made in the live demo live only in RAM and reset to the Seed v2 baseline on every restart or redeploy.
  3. **Branch-Tracking Note:** The Render service currently deploys the identical Sprint 1 codebase from branch `chore/vercel-deploy` (merged into `develop` at `19160c5`); once `hw03-v3` is approved and promoted to `main`, Render can be manually switched to track `main`.

---

# Revision History

| Version | Date | Authors | Notes |
|---|---|---|---|
| `1.0` | `2026-12-08` | Ibrahim Temur (`231805033`), Omer Faruk Kuş (`231805026`) | Initial consolidated HW03 Option B report uniting Sprint 1 backlog, working increment & test evidence (`132/132` JUnit 5, `80/80` Python), `LMS-008` design spike (`DEC-31`), independent review (`REVIEW.md`), retrospective (`RETROSPECTIVE.md`), Trello closure snapshot (`trello-end.png`), and offline run/demo login reference. |
| `1.1` | `2026-12-12` | Ibrahim Temur (`231805033`), Omer Faruk Kuş (`231805026`) | Added 4 Sprint 1 UML System Sequence Diagrams (`SPRINT1_SSD.md`), 3 Design Class Diagrams (`SPRINT1_DCD.md`), and the Render Public Live Demo section (`LIVE_DEMO.md`, `DEC-32`) in preparation for `hw03-v3` final package parity. |
