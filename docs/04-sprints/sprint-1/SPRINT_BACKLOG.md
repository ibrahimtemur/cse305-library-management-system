<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1 backlog, goal, demo scenario, verbatim acceptance criteria, implementation order, 30 assigned tasks, capacity check, Trello tracking summary, and Definition of Done for HW03 Option B.
-->
# Sprint 1 Backlog — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW03 — Option B: Agile Process (Sprint #1)**
- **Confirmed HW03 Due Date:** **`2026-12-15`** (`DEC-26`; Sprint 1 working window `2026-12-01` – `2026-12-15`, internal Sprint Review, Sprint Retrospective, and packaging target: `2026-12-14`)
- **Product Owner (PO):** Ibrahim Temur (`231805033`) · **Scrum Master (SM):** Omer Faruk Kuş (`231805026`)
- **Public Trello Board:** [https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board)
- **Frozen Baseline Artifacts:** [`USER_STORIES.md`](../../02-inception/USER_STORIES.md), [`PRODUCT_BACKLOG.md`](../../02-inception/PRODUCT_BACKLOG.md), [`SPRINT_PLAN.md`](../../02-inception/SPRINT_PLAN.md), [`TASKS.md`](../../02-inception/TASKS.md), [`BUSINESS_RULES.md`](../../02-inception/BUSINESS_RULES.md), [`UI_GUIDE.md`](../../03-design/ui/UI_GUIDE.md), and `data/seed/*.json` (Seed v2)

> [!NOTE]
> **Frozen Inception Baseline & Ownership Tracking.** All files under `docs/02-inception/*` (including `PRODUCT_BACKLOG.md`) remain strictly frozen from HW02 (`DEC-24`). Story **Owner** assignments and Sprint 1 **Status** (`To Do` / `In Progress` / `Done`) are tracked in this `SPRINT_BACKLOG.md` and on the Trello board without modifying `PRODUCT_BACKLOG.md`. Under **HW03 Option B (`DEC-25`)**, standalone Option A UP design packages are omitted; UI-first Stitch prototypes live in `docs/03-design/ui/sprint-1/`, and the `LMS-008` design spike lives in [`docs/03-design/SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md) with `AC-3` estimate calibration recorded in this file under `docs/04-sprints/sprint-1/`.

---

## 1. Sprint Goal & Runnable Demo Scenario

**Sprint Goal (Option B):** Deliver a persistent, Seed v2-populated, role-protected Library Management System catalog foundation where librarians and members authenticate with BCrypt demo accounts, search the `782`-book catalog, and maintain books and physical copy states without illegal transitions, while resolving the two deferred HW01 domain design decisions (`LMS-008`).

### End-to-End Sprint 1 Demo Scenario
A reviewer can verify the complete Sprint 1 increment offline from a clean database directory by running `.\mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run` (Linux):
1. **Startup Persistence & Date-Shifted Seed v2 (`LMS-001`, `LMS-002`):** On first startup against an empty H2 file database, Hibernate creates the `7` domain tables (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`), loads exact Seed v2 counts (`782` books [`779` circulating, `3` `referenceOnly`], `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations), shifts all seed dates by `today - 2026-10-22` (`OPEN-04`), and generates BCrypt-hashed synthetic demo passwords (`OPEN-05`) with zero credentials stored in `data/seed/*.json`. Restarting the application preserves exact row counts (idempotency).
2. **Authentication, RBAC & Member Catalog Search (`LMS-003`, `LMS-004`):** Navigating unauthenticated to `/catalog` redirects to `/login`; invalid credentials return a generic error without creating a session. Signing in as a seeded `ROLE_MEMBER` (`SYN-STU-0001`) opens the member shell, supports partial case-insensitive search by title, author, or `isbn13` with category and availability filters, renders copy statuses (`AVAILABLE`, `LOANED`, `RESERVED`, `MAINTENANCE`, `LOST`) on the book detail page, displays the `"REFERENCE ONLY - NOT FOR LOAN"` banner on the `3` `referenceOnly` titles, denies direct access to librarian-only `/admin/**` routes (`403 Forbidden`), and logs out cleanly.
3. **Librarian Book CRUD, Copy Registration, State Enforcement & Design Spike (`LMS-005`, `LMS-008`):** Signing in as a seeded `ROLE_LIBRARIAN` (`syn-lib-0001`) enables creating/updating books with valid unique `isbn13` checksums (blocking duplicates/invalid checksums and rejecting archive attempts while copies have `ACTIVE` loans), registering new `LMS-COPY-*` barcodes as `AVAILABLE`, executing legal `BookCopy` state transitions (`AVAILABLE -> MAINTENANCE -> AVAILABLE`) while rejecting illegal transitions (`LOANED -> MAINTENANCE`) via the GoF State pattern, and reviewing the `LMS-008` decision record (`DEC-31`), `Reservation` state diagram, and `Notification` design in [`docs/03-design/SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md) alongside the `AC-3` calibration note below.

---

## 2. Selected Stories, Ownership, Status & Verbatim Acceptance Criteria

All `6` Sprint 1 Must stories (`26 pts`, `52.0 classic h`, `28.5 planned human h`, `14 agent sessions`) are **`Done`** (`7.5 h` actual human effort total) and integrated on `develop`, with `LMS-001`–`LMS-005` implemented under `src/` and the `LMS-008` design spike finalized in [`SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md).

| ID | Title | MoSCoW | Pts | Classic h | Planned Human h | Agent Sessions | Owner | Reviewer | Status | Depends on | Stitch UI Reference | Per-Story Branch (from `develop`) |
|---|---|---|---:|---:|---:|---:|---|---|---|---|---|---|
| `LMS-001` | Domain model and persistence skeleton | Must | 3 | 6.0 | 3.5 | 2 | Ibrahim Temur | Omer Faruk Kuş | `Done` *(1.0 h actual)* | — | Non-UI | `feature/lms-001-domain-model` |
| `LMS-002` | Seed loader with date shifting | Must | 5 | 10.0 | 5.0 | 3 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(1.0 h actual)* | `LMS-001` | Non-UI | `feature/lms-002-seed-loader` |
| `LMS-003` | Login/logout with BCrypt demo passwords and RBAC | Must | 5 | 10.0 | 5.0 | 3 | Ibrahim Temur | Omer Faruk Kuş | `Done` *(1.5 h actual)* | `LMS-001`, `LMS-002` | [LMS-003-login](../../03-design/ui/sprint-1/LMS-003-login.html) | `feature/lms-003-auth-rbac` |
| `LMS-004` | Catalog search and book detail | Must | 3 | 6.0 | 3.5 | 2 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(1.0 h actual)* | `LMS-002`, `LMS-003` | [catalog-search](../../03-design/ui/sprint-1/LMS-004-catalog-search.html) · [book-detail](../../03-design/ui/sprint-1/LMS-004-book-detail.html) | `feature/lms-004-catalog-search` |
| `LMS-005` | Book CRUD, copy registration and copy lifecycle | Must | 8 | 16.0 | 7.5 | 3 | Ibrahim Temur | Omer Faruk Kuş | `Done` *(2.0 h actual)* | `LMS-003`, `LMS-004` | [book-form](../../03-design/ui/sprint-1/LMS-005-book-form.html) · [copy-management](../../03-design/ui/sprint-1/LMS-005-copy-management.html) | `feature/lms-005-book-copy-crud` |
| `LMS-008` | Design spike: compensation tracking and reservation terminal states | Must | 2 | 4.0 | 4.0 | 1 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(1.0 h actual)* | `LMS-001` | Non-UI Spike | `feature/lms-008-design-spike` |
| **Total** | **`6` Sprint 1 Must Stories** | **Must** | **`26`** | **`52.0`** | **`28.5`** | **`14`** | **`3` Ibrahim / `3` Omer** | **`3` Omer / `3` Ibrahim** | **`6` `Done` (`7.5 h` actual)** | — | **`5` Sprint 1 screens** | **Per-story `feature/lms-00x-*`** |

### Verbatim Acceptance Criteria (from `docs/02-inception/USER_STORIES.md`)

#### `LMS-001` — Domain model and persistence skeleton (`3 pts`, `3.5 h` · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** developer, **I want** the JPA entities, enumerations, and repositories of the confirmed domain model on an H2 database, **so that** every later story builds on one persistent model that matches seed v2.
- **AC-1:** *Given* the application starts with an empty H2 database, *when* the schema is generated, *then* tables exist for `Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation` with the HW01 attributes and enumerations (`BR-017` states, `Loan.status` incl. `LOST`).
- **AC-2:** *Given* a `BookCopy` bound to an `ACTIVE` loan, *when* a second `ACTIVE` loan for the same `copyBarcode` is saved, *then* the save is rejected (single-loan invariant, `BR-017`).
- **AC-3:** *Given* `./mvnw -q test`, *when* the persistence tests run, *then* they pass offline (`NFR-004`).

#### `LMS-002` — Seed loader with date shifting (`5 pts`, `5.0 h` · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** librarian demo user, **I want** the application to load seed v2 on first startup and shift all dates relative to the application start day (`OPEN-04`), **so that** active, due-soon, and overdue loan scenarios never go stale.
- **AC-1:** *Given* an empty database, *when* the application starts, *then* it loads `782` books (`779` circulating, `3` `referenceOnly`), `1,706` copies (`1,624` `AVAILABLE`, `59` `LOANED`, `15` `MAINTENANCE`, `5` `LOST`, `3` `RESERVED`), `60` members (`40` `STUDENT`, `10` `ACADEMIC_STAFF`, `10` `ADMINISTRATIVE_STAFF`; `55` `ACTIVE`, `5` `SUSPENDED`), `3` librarians, `164` loans (`59` `ACTIVE`, `100` `RETURNED`, `5` `LOST`), `47` fines (`26` `UNPAID` totaling `187.50 TRY`, `16` `PAID`, `5` `WAIVED`), and `22` reservations (`19` `WAITING`, `3` `READY`) from `data/seed/` (`FR-019`, counts verified by a test against the JSON files).
- **AC-2:** *Given* seed dates are relative to `REFERENCE_DATE = 2026-10-22`, *when* the application starts on day D, *then* every date in loans, fines, reservations, and members is shifted by `D - REFERENCE_DATE` so that overdue day counts are preserved (`BR-007`).
- **AC-3:** *Given* the database is already populated, *when* the application restarts, *then* the loader does nothing (idempotent).
- **AC-4:** *Given* the seed contains a `LOST` loan, *when* it is loaded, *then* `returnDate` stays `null` and `lostReportedOn` is shifted like the other dates (`BR-015`, `BR-017`).

#### `LMS-003` — Login/logout with BCrypt demo passwords and RBAC (`5 pts`, `5.0 h` · UI Story · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian or member, **I want** to log in and out with a local account, **so that** I only see and do what my role allows.
- **AC-a (login):** *Given* demo passwords are generated at startup and stored only as BCrypt hashes (`OPEN-05`, no password in `data/seed/`, `NFR-008`), *when* a seeded librarian or member submits valid credentials, *then* a session is created and the role home page opens (`FR-016`).
- **AC-b (invalid):** *Given* wrong credentials, *when* submitted, *then* the login is rejected with a generic message and no session exists.
- **AC-c (logout):** *Given* an authenticated session, *when* the user logs out, *then* the session ends and protected URLs redirect to login.
- **AC-d (RBAC):** *Given* a `ROLE_MEMBER` session, *when* the user requests a librarian-only URL (catalog CRUD, member management, desk checkout/return, fine settlement), *then* access is denied (`FR-017`, `NFR-007`); *and given* a `ROLE_GUEST`, *when* the user requests any page except the login page, *then* access follows the role matrix of `BR-001`.
- **AC-e (suspended):** *Given* a `SUSPENDED` member, *when* the member logs in, *then* login succeeds but borrowing, renewing, and reserving stay blocked (`BR-011`).

#### `LMS-004` — Catalog search and book detail (`3 pts`, `3.5 h` · UI Story · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** logged-in user, **I want** to search the catalog and open a book detail page, **so that** I can find a title and see whether a copy is available.
- **AC-a (search):** *Given* the seeded catalog, *when* a user searches a partial, case-insensitive title, author, or `isbn13`, *then* matching books are listed and can be filtered by category and availability (`FR-002`).
- **AC-b (detail):** *Given* a book, *when* its detail page opens, *then* all bibliographic fields and the status of every copy (`AVAILABLE`, `LOANED`, `RESERVED`, `MAINTENANCE`, `LOST`) are shown (`FR-003`).
- **AC-c (reference works):** *Given* a book with `referenceOnly = true`, *when* its detail page opens, *then* a "REFERENCE ONLY - NOT FOR LOAN" banner is shown (`BR-014`).
- **AC-d (empty):** *Given* no match, *when* a search runs, *then* an empty-state message is shown.

#### `LMS-005` — Book CRUD, copy registration and copy lifecycle (`8 pts`, `7.5 h` · UI Story · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian, **I want** to maintain books and their physical copies on one screen and have copy states enforced, **so that** the catalog stays correct and copies never reach an illegal state.
- **AC-a (book create/update):** *Given* a librarian, *when* a book with a unique valid `isbn13` is created or updated, *then* it is saved including the `referenceOnly` flag; a duplicate or invalid `isbn13` is rejected (`FR-001`).
- **AC-b (archive):** *Given* a book with active loans, *when* a librarian archives it, *then* the archive is rejected until all copies are returned.
- **AC-c (copy registration):** *Given* an existing book, *when* a librarian adds a copy with a unique `LMS-COPY-*` barcode, *then* the copy is created as `AVAILABLE` (`FR-004`); a duplicate barcode is rejected.
- **AC-d (state machine):** *Given* a copy, *when* a transition is requested, *then* only the legal transitions of the GoF State design are accepted and an illegal one (for example `LOANED -> MAINTENANCE`) is rejected with a clear message (`FR-005`, `BR-017`).
- **AC-e (counts):** *Given* a title, *when* copies are added, *then* the title keeps its copy count within the documented model (`BR-017`).

#### `LMS-008` — Design spike: compensation tracking and reservation terminal states (`2 pts`, `4.0 h` · Non-UI Spike · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** product team, **I want** a timeboxed design decision for the two HW01 known limitations, **so that** Sprint 3 stories can be built without rework.
- **AC-1:** *Given* HW01 defers lost-copy compensation payment/waiver tracking, *when* the spike ends, *then* a decision record (new `DEC-xx`) states where `compensationAmount` (`2.00 x appraisedValue`, runtime only) and its `PAID`/`WAIVED` outcome are stored (entity/fields) and how it relates to `Fine`.
- **AC-2:** *Given* HW01 only names `FULFILLED`, `CANCELLED`, `EXPIRED` reservation states, *when* the spike ends, *then* a state diagram documents all `Reservation` transitions (`WAITING -> READY -> FULFILLED`, `CANCELLED`, `EXPIRED`) and the `Notification` entity.
- **AC-3:** *Given* the decisions, *when* reviewed, *then* the effect on `LMS-016` and `LMS-017` estimates is noted in `docs/04-sprints/`.

### `LMS-008` AC-3 — Sprint 3 Estimate Calibration Note (`DEC-31`)
Per [`SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md) and `DEC-31` (reviewed & approved by Ibrahim Temur in `T-008-4`):
- **`LMS-016` (`8 pts`, `5.5 h` human / `12.0 h` classic, S3 Stretch):** **No estimate change.** Option A3 adds the small standalone `LostCompensation` (`lost_compensations`) entity and `CompensationStatus` enum (`UNPAID`/`PAID`/`WAIVED`) while keeping `Loan` and `Fine` untouched and deriving the 30-day window from `Loan.lostReportedOn + 30`.
- **`LMS-017` (`8 pts`, `8.5 h` human / `16.0 h` classic, S3 Commit):** **Points unchanged (`8 pts`); `+0.5 h` scope watch item absorbed within `8.5 h`.** Covers `Notification` entity/repository/self-service panel (`CON-004`), `open_member_book_key` lifecycle hook (`DEC-27` pattern), and the required Sprint 3 update to `EnumValuesTest` (HW01 enum constant count rises from `18` to `21` when `ReservationStatus` adds `FULFILLED`, `CANCELLED`, `EXPIRED`).
- **`LMS-012` (`3 pts`, `3.5 h` human / `7.0 h` classic, S3 Commit):** **No estimate change.** Terminal closures (`readyCopy = null`, `queuePosition = null`, `closedOn`, `closedBy`, `openMemberBookKey = null`), queue compaction, and `Clock`-injected hold expiry are fully specified.

---

## 3. Implementation Order & Branching Strategy

### Sequential & Parallel Execution Order
```text
LMS-001 (Ibrahim, 3.5 h)
  ├──► LMS-002 (Omer, 5.0 h)
  │      └──► LMS-003 (Ibrahim, 5.0 h) [adds spring-boot-starter-security to pom.xml]
  │             └──► LMS-004 (Omer, 3.5 h)
  │                    └──► LMS-005 (Ibrahim, 7.5 h)
  └──► LMS-008 (Omer, 4.0 h — parallel design spike; feeds Sprint 3 LMS-016 & LMS-017)
```
1. **`LMS-001` (Ibrahim):** Establishes the `7` JPA entities, enums, and Spring Data repositories on H2 (`feature/lms-001-domain-model`).
2. **`LMS-002` (Omer):** Loads Seed v2 (`782` books, `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations) with `today - 2026-10-22` date shifting (`feature/lms-002-seed-loader`).
3. **`LMS-003` (Ibrahim):** **Adds `spring-boot-starter-security` to `pom.xml`**, configures BCrypt startup demo password initialization (`OPEN-05`), role-based access control (`BR-001`), and the Thymeleaf `/login` view (`feature/lms-003-auth-rbac`).
4. **`LMS-004` (Omer):** Implements catalog search, filtering, and book detail pages with `referenceOnly` banners (`feature/lms-004-catalog-search`).
5. **`LMS-005` (Ibrahim):** Implements librarian book CRUD, `LMS-COPY-*` registration, and GoF State enforcement for `BookCopy` transitions (`feature/lms-005-book-copy-crud`).
6. **`LMS-008` (Omer, unblocked after `LMS-001`):** Completes the timeboxed `4.0 h` design spike (`DEC-xx`, `Reservation` state diagram, and `LMS-016`/`LMS-017` calibration notes) without modifying the HW01 model (`feature/lms-008-design-spike`).

### Git Branching Rules
- Every story branch is created from `develop` (`git checkout -b feature/lms-00x-<short-name> develop`).
- Strict **TDD first**: write failing tests before production code; commit and push after each finished milestone.
- Run `tools/set-author.ps1 ibrahim` or `tools/set-author.ps1 omer` (or `tools/set-author.sh` on Linux) before every commit.
- Merge into `develop` only after automated tests pass, mandatory headers are verified, peer + cross-model review is completed, and the user approves. Never touch `main` or release tags without explicit approval.

---

## 4. Technical Tasks & Team Assignments (`30` Tasks from `TASKS.md`)

Every technical task below matches [`docs/02-inception/TASKS.md`](../../02-inception/TASKS.md) verbatim. Per `DEC-26`, desktop Stitch prototypes for `T-003-1`, `T-004-1`, and `T-005-1` (`5` screens in `docs/03-design/ui/sprint-1/`) were exported in advance and remain `To Do` for implementation-time verification/sign-off within each story.

| Task | Story | Task description | Type | Planned human h | Assignee | Status | Actual h |
|---|---|---|---|---:|---|---|---:|
| `T-001-1` | `LMS-001` | Write persistence and invariant tests first | TDD tests | 1.0 | Ibrahim Temur | `Done` | 0.3 |
| `T-001-2` | `LMS-001` | Steer agent: entities, enums, repositories | Implementation (steer agent) | 1.0 | Ibrahim Temur | `Done` | 0.3 |
| `T-001-3` | `LMS-001` | Review mapping against the HW01 domain model | Review | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-001-4` | `LMS-001` | Run tests, fix findings, update AI log | Docs and AI log | 0.5 | Ibrahim Temur | `Done` | 0.2 |
| `T-002-1` | `LMS-002` | Write loader count and date-shift tests first | TDD tests | 1.5 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-002-2` | `LMS-002` | Steer agent: seed loader | Implementation (steer agent) | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-002-3` | `LMS-002` | Review date shifting (OPEN-04) and idempotency | Review | 1.0 | Ibrahim Temur | `Done` | 0.2 |
| `T-002-4` | `LMS-002` | Check loaded counts against the seed JSON | Manual test | 0.5 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-002-5` | `LMS-002` | Document startup behaviour, update AI log | Docs and AI log | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-003-1` | `LMS-003` | Stitch login screen | Stitch design | 0.5 | Ibrahim Temur | `Done` *(prototype in `docs/03-design/ui/sprint-1/`)* | 0.2 |
| `T-003-2` | `LMS-003` | Write security tests first | TDD tests | 1.0 | Ibrahim Temur | `Done` | 0.3 |
| `T-003-3` | `LMS-003` | Steer agent: login, BCrypt demo passwords (OPEN-05), RBAC | Implementation (steer agent) | 1.5 | Ibrahim Temur | `Done` | 0.4 |
| `T-003-4` | `LMS-003` | Review security configuration (no secrets) | Review | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-003-5` | `LMS-003` | Manual test of each role | Manual test | 0.5 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-003-6` | `LMS-003` | Document demo accounts handling, update AI log | Docs and AI log | 0.5 | Ibrahim Temur | `Done` | 0.2 |
| `T-004-1` | `LMS-004` | Stitch search and detail screens | Stitch design | 0.5 | Omer Faruk Kuş | `Done` *(prototypes in `docs/03-design/ui/sprint-1/`)* | 0.1 |
| `T-004-2` | `LMS-004` | Write search tests first | TDD tests | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-004-3` | `LMS-004` | Steer agent: search and detail | Implementation (steer agent) | 1.0 | Omer Faruk Kuş | `Done` | 0.3 |
| `T-004-4` | `LMS-004` | Manual search checks | Manual test | 0.5 | Ibrahim Temur | `Done` | 0.2 |
| `T-004-5` | `LMS-004` | Update AI log | Docs and AI log | 0.5 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-005-1` | `LMS-005` | Stitch book form and copy table | Stitch design | 1.0 | Ibrahim Temur | `Done` *(prototypes in `docs/03-design/ui/sprint-1/`)* | 0.2 |
| `T-005-2` | `LMS-005` | Write CRUD and state machine tests first | TDD tests | 1.5 | Ibrahim Temur | `Done` | 0.4 |
| `T-005-3` | `LMS-005` | Steer agent: CRUD, copies, State pattern | Implementation (steer agent) | 2.0 | Ibrahim Temur | `Done` | 0.6 |
| `T-005-4` | `LMS-005` | Review state transitions | Review | 1.5 | Omer Faruk Kuş | `Done` | 0.3 |
| `T-005-5` | `LMS-005` | Manual test | Manual test | 1.0 | Ibrahim Temur | `Done` | 0.3 |
| `T-005-6` | `LMS-005` | Update AI log | Docs and AI log | 0.5 | Ibrahim Temur | `Done` | 0.2 |
| `T-008-1` | `LMS-008` | Analyse HW01 limitations | Review | 1.5 | Omer Faruk Kuş | `Done` | 0.3 |
| `T-008-2` | `LMS-008` | Write decision record (new DEC) | Docs and AI log | 1.0 | Omer Faruk Kuş | `Done` | 0.3 |
| `T-008-3` | `LMS-008` | Draw reservation state diagram | Docs and AI log | 1.0 | Omer Faruk Kuş | `Done` | 0.2 |
| `T-008-4` | `LMS-008` | Review effect on LMS-016 and LMS-017 | Review | 0.5 | Ibrahim Temur | `Done` | 0.2 |

### Workload Balance Summary (Script-Verified)

| Team Member | Owned Stories | Story Pts / Story h | Assigned Tasks (incl. Peer Reviews) | Task Hours | Ceremony & Process Ownership |
|---|---|---:|---|---:|---|
| **Ibrahim Temur** (`231805033`, PO) | `LMS-001`, `LMS-003`, `LMS-005` | `16 pts` / `16.0 h` | `15` tasks | `14.0 h` | PO acceptance sign-off & story prioritization |
| **Omer Faruk Kuş** (`231805026`, SM) | `LMS-002`, `LMS-004`, `LMS-008` | `10 pts` / `12.5 h` | `15` tasks | `14.5 h` | Sprint 1 ceremonies, Sprint Review & Retrospective facilitation, Trello board hygiene |
| **Total** | **`6` Must Stories** | **`26 pts` / `28.5 h`** | **`30` tasks** | **`28.5 h`** | **Balanced `14.0 h` vs `14.5 h`** |

---

## 5. Capacity Check Against `SPRINT_PLAN.md` (Script-Verified)

| Capacity Basis | Gross h | Ceremonies | HW Docs / Packaging | Reserve Buffer | Net for Stories | Planned Effort | Planned − Net |
|---|---:|---:|---:|---:|---:|---:|---|
| **Frozen HW02 Baseline** (`SPRINT_PLAN.md`, `Nov 11 – Dec 08`, `10%` buffer) | `46.9` | `-4.0` | `-8.0` | `-4.7` | **`30.2`** | **`28.5`** | **`-1.7 h` (slack)** |
| **Active Post-Midterm Window** (`DEC-24`/`DEC-26`, `Dec 01 – Dec 14`, `15%` buffer) | `70.0` | `-6.0` | `-5.0` | `-10.5` | **`48.5`** | **`28.5`** | **`-20.0 h` (slack)** |

- **Post-Midterm Capacity Basis (`2026-12-01` – `2026-12-14`, `14` working days before `2026-12-15` submission):** `10` weekdays (`1.0 h` remaining on `Dec 1` + `9 x 2.0 h`) + `4` weekend days (`4 x 4.0 h`) = `35.0 h` per student (`70.0 h` team gross), minus `6.0 h` ceremonies (`Planning`, `Review`, `Retrospective` × `2` participants), minus `5.0 h` HW03 Option B documentation/Trello snapshots/packaging, minus `10.5 h` (`15%` reserve buffer) = **`48.5 h` net capacity** vs **`28.5 h` committed**.
- **Zero Stories Deferred & Scope Discipline:** All `6` candidate Sprint 1 Must stories fit under both the frozen `SPRINT_PLAN.md` (`30.2 h` net) and active post-midterm (`48.5 h` net) ceilings. Sprint 2 stories (such as `LMS-009`) are intentionally **not** pulled into Sprint 1 so the `24.5 h` sequential dependency chain (`LMS-001 -> LMS-002 -> LMS-003 -> LMS-004 -> LMS-005`) completes cleanly with full TDD and peer-review gates.
- **`RISK-H01` Re-Plan Trigger:** Per `SPRINT_PLAN.md` §3, if `actual human hours / classic effort > 0.45` (`> 23.4 h` against `52.0` classic h) at Sprint 1 close, Sprint 2 estimates are re-calibrated with the Product Owner.

---

## 6. Trello Tracking Summary

- **Board:** [`CSE305 LMS — Sprint Board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) (`Public = YES`, `2` members: `ibrahimtemur1` [Ibrahim Temur], `kusomer889` [Omer Faruk Kuş]).
- **List Mapping & Active State:**
  - **`Sprint 1 (Dec 1–15)`** (`To Do`): `0` cards remaining.
  - **`In Progress`**: `0` cards active (max WIP = **`2` cards**, `1` per developer). Pull a card here only when its `feature/lms-00x-*` branch starts.
  - **`Done`**: Holds `HW01` and `HW02` milestones plus all `6` completed Sprint 1 cards (`LMS-001` [`4/4` tasks, `1.0 h`], `LMS-002` [`5/5` tasks, `1.0 h`], `LMS-003` [`6/6` tasks, `1.5 h`], `LMS-004` [`5/5` tasks, `1.0 h`], `LMS-005` [`6/6` tasks, `2.0 h`], `LMS-008` [`4/4` tasks, `1.0 h`]).
- **Free-Plan Compliance (`2026-12-09` Transition):** Workspace transitions from Premium trial to Trello Free on `2026-12-09`. Usage (`2` open boards, `2` collaborators) is well inside Free limits (`10` boards, `10` collaborators), and only Free-native features (lists, cards, MoSCoW labels, checklists, members, due dates, comments) are used.
- **Screenshot & Actual-Hours Protocol:** `docs/04-sprints/sprint-1/images/trello-end.png` was captured and archived on `2026-12-08` at Sprint 1 closure (`trello-start.png` and `trello-mid.png` were not archived during the rapid 8-day sprint; archiving `trello-start.png` at Sprint 2 kickoff is logged as an action item in `RETROSPECTIVE.md`). A post-downgrade public-read/edit check remains scheduled for `2026-12-09`–`10`. Before moving each finished card to `Done`, actual hours were recorded in card comments:
  ```text
  Completed on YYYY-MM-DD | Owner: <Name> | Reviewer: <Name>
  Planned human h: <P.P> h | Actual human h: <A.A> h (Classic baseline: <C.C> h)
  Merged to develop: <short-commit-hash>
  ```

---

## 7. Definition of Done (DoD) & Sprint 1 Schedule (`Dec 1–15`)

### Definition of Done
- `.\mvnw.cmd test` (or `./mvnw -q test` / `tools/mvnw-vm.sh -q test`) and `python -m unittest discover -s tools/data/tests` pass.
- Every first-party file includes the mandatory 3-line CSE305 header (`data/seed/*.json` exempt).
- UI screens match Stitch prototypes under `docs/03-design/ui/sprint-1/` and `UI_GUIDE.md`.
- `docs/process/ai-usage-log.md` and `docs/process/PROJECT_STATE.md` are updated (`Pending human review` until confirmed).
- Peer review (Ibrahim ↔ Omer) and cross-model review are completed, acceptance criteria are demonstrated, and the story branch is merged into `develop`.

### Key Sprint 1 Milestones
| Date | Milestone | Owner |
|---|---|---|
| `2026-12-01` | Sprint 1 Planning & clean backlog baseline (`docs/sprint-1-start`) | Omer Faruk Kuş / Both |
| `2026-12-01` – `2026-12-08` | Sequential story execution (`LMS-001 -> LMS-002 -> LMS-003 -> LMS-004 -> LMS-005`) + parallel `LMS-008` spike; independent audit (`REVIEW.md`), TDD fixes (`fix/sprint-1-review-findings`), Sprint Retrospective (`RETROSPECTIVE.md`), `trello-end.png` snapshot & HW03 closure prep | Ibrahim & Omer |
| `2026-12-09` – `2026-12-10` | Post-downgrade Trello Free-plan public visibility audit | Omer Faruk Kuş / Both |
| **`2026-12-15`** | **HW03 Submission Deadline:** Individual ADUZEM upload of `cse305_hw03_231805033_231805026.zip` by **both** Ibrahim Temur and Omer Faruk Kuş | Both individually |
