<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1 goal, capacity model, committed backlog with verbatim acceptance criteria, assigned technical tasks, provisional Dec 1-14 schedule, parallel worktree protocol, Definition of Done, and risk triggers for HW03 Option B.
-->
# Sprint 1 Plan & Backlog — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW03 — Option B: Agile Process (Sprint #1)** (posted `2026-12-01`; target deadline `2026-12-15 23:59`, provisional pending ADUZEM verification `OPEN-07`)
- **Sprint Window:** **`2026-12-01` – `2026-12-14`** (`14` calendar days; Sprint Review & Retrospective on `2026-12-14`, provisional per `DEC-24` and `OPEN-07`)
- **Product Owner:** Ibrahim Temur (`231805033`) · **Scrum Master:** Omer Faruk Kuş (`231805026`)
- **Public Trello Board:** [https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board)
- **Baseline Artifacts (Frozen):** [`HW01_Problem_Solution_DomainModel.md`](../../01-proposal/HW01_Problem_Solution_DomainModel.md), [`USER_STORIES.md`](../../02-inception/USER_STORIES.md), [`PRODUCT_BACKLOG.md`](../../02-inception/PRODUCT_BACKLOG.md), [`SPRINT_PLAN.md`](../../02-inception/SPRINT_PLAN.md), [`TASKS.md`](../../02-inception/TASKS.md), [`BUSINESS_RULES.md`](../../02-inception/BUSINESS_RULES.md), and `data/seed/*.json` (Seed v2)

> [!NOTE]
> **HW03 Option B Scope & Frozen Baseline (`DEC-24`, `DEC-25`).** Per the official HW03 specification posted on `2026-12-01`, the team selected **Option B: Agile Process (Sprint #1)**. Standalone Option A UP Elaboration artifacts (`docs/03-design/` Use-Case Diagram, System Sequence Diagrams, Class Diagram, and standalone TDD/Git/Maven plan) are intentionally omitted (`DEC-25`); UI-first Stitch prototypes (`docs/03-design/ui/`) and concise story-level design notes stay embedded within their stories, and the `LMS-008` design spike outputs live in `docs/04-sprints/sprint-1/`. All `docs/02-inception/*` files and submitted HW01/HW02 PDFs remain strictly frozen; the post-midterm working window (`2026-12-01` – `2026-12-14`) is recorded here and in `DEC-24` (provisional pending ADUZEM deadline confirmation `OPEN-07`).

---

## 1. Sprint Goal & Runnable Demo Scenario

**Sprint Goal:** Deliver a persistent, Seed v2-populated, role-protected Library Management System catalog foundation where librarians and members authenticate with BCrypt demo accounts, search the 782-book catalog, and maintain books and physical copy states without illegal transitions, while resolving the two deferred HW01 domain design decisions.

### End-to-End Sprint 1 Demo Scenario (`./mvnw spring-boot:run`)
A reviewer can verify the complete Sprint 1 increment offline from a clean database directory (`rm -rf data/db`) by running `./mvnw spring-boot:run` (or `mvn spring-boot:run` on the remote Linux VM):
1. **Startup Persistence & Date-Shifted Seed v2 (`LMS-001`, `LMS-002`):** On first boot, Hibernate generates the 7 confirmed domain tables (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) on H2, loads exact Seed v2 counts (`782` books [`779` circulating, `3` `referenceOnly`], `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations), shifts every seed date by `today - 2026-10-22` (`OPEN-04`), and seeds BCrypt-hashed synthetic demo passwords (`OPEN-05`) with zero plaintext credentials in `data/seed/*.json`. Restarting the app leaves row counts unchanged (idempotency).
2. **Authentication, RBAC & Member Catalog Search (`LMS-003`, `LMS-004`):** Opening `http://localhost:8080/catalog` unauthenticated redirects to `/login`; submitting invalid credentials shows a generic error. Signing in as a seeded `ROLE_MEMBER` (e.g., `SYN-STU-0001`) opens the member home, allows partial case-insensitive search by title, author, or `isbn13` with category and availability filters, displays per-copy statuses (`AVAILABLE`, `LOANED`, `RESERVED`, `MAINTENANCE`, `LOST`) on the book detail page, shows the `"REFERENCE ONLY - NOT FOR LOAN"` banner on the `3` `referenceOnly` titles (`9780717261680`, `9780824722876`, `9781560917540`), denies direct requests to librarian-only CRUD URLs (`403 Forbidden`), and logs out cleanly.
3. **Librarian Book CRUD, Copy Registration & GoF State Enforcement (`LMS-005`, `LMS-008`):** Signing in as a seeded `ROLE_LIBRARIAN` (`syn-lib-0001`) enables creating/editing a book with checksum-valid `isbn13` validation (rejecting duplicates/invalid checksums and rejecting archive attempts while copies have `ACTIVE` loans), registering a new `LMS-COPY-*` barcode as `AVAILABLE`, executing a legal `BookCopy` state transition (`AVAILABLE -> MAINTENANCE -> AVAILABLE`), and seeing an illegal transition (`LOANED -> MAINTENANCE`) rejected with a clear error message. The `LMS-008` decision record (`DEC-xx`) and `Reservation` state diagram are available in `docs/04-sprints/sprint-1/`.

---

## 2. Sprint 1 Capacity Calculation & Commitment Line

Capacity is computed deterministically over the `14`-day window **`2026-12-01` – `2026-12-14`** (`1 h/person` remaining on `Dec 1`, `2 h/person` on `9` weekdays, `4 h/person` on `4` weekend days = **`35.0 h` per student**):

| Capacity Component | Formula / Basis | Hours (`Human h`) |
|---|---|---:|
| Gross availability — Ibrahim Temur (`PO`) | `1.0 h (Dec 1) + 9 x 2.0 h (weekdays) + 4 x 4.0 h (weekends)` | `35.0` |
| Gross availability — Omer Faruk Kuş (`SM`) | `1.0 h (Dec 1) + 9 x 2.0 h (weekdays) + 4 x 4.0 h (weekends)` | `35.0` |
| **Team Gross Capacity** | `2 x 35.0 h` | **`70.0`** |
| Less Scrum ceremonies | Sprint Planning (`1 h`), Sprint Review (`1 h`), Sprint Retrospective (`1 h`) × `2` participants | `-6.0` |
| Less HW03 documentation, PDF export & packaging | Sprint review/retro write-up, Trello snapshots, `tools/export-pdf.py`, leak scan, `tools/package.py 03` | `-5.0` |
| Less Sprint 1 reserve buffer (`15%` of gross) | `0.15 x 70.0 h` (protects sequential chain, peer review overhead & environment hiccups) | `-10.5` |
| **Net Capacity Available for User Stories** | `70.0 - 6.0 - 5.0 - 10.5` *(or `51.5 h` if ceremonies are counted as `3.0` team-clock hours)* | **`48.5`** |
| **Committed Sprint 1 Story Effort** | `6` Must stories (`26` story points, `52.0` classic hours) | **`28.5`** |
| **Planned − Net (`Slack`)** | `28.5 - 48.5` (negative = unused net capacity / safety slack) | **`-20.0 h` (slack)** |

### Commitment Line Analysis

| Order | Story | Title | MoSCoW | Pts | Classic h | Planned Human h | Cumulative h | vs. Net (`48.5 h`) | Commitment Decision |
|---:|---|---|---|---:|---:|---:|---:|---|---|
| 1 | `LMS-001` | Domain model and persistence skeleton | Must | 3 | 6.0 | 3.5 | 3.5 | `-45.0 h` | **COMMIT** |
| 2 | `LMS-002` | Seed loader with date shifting | Must | 5 | 10.0 | 5.0 | 8.5 | `-40.0 h` | **COMMIT** |
| 3 | `LMS-003` | Login/logout with BCrypt demo passwords and RBAC | Must | 5 | 10.0 | 5.0 | 13.5 | `-35.0 h` | **COMMIT** |
| 4 | `LMS-004` | Catalog search and book detail | Must | 3 | 6.0 | 3.5 | 17.0 | `-31.5 h` | **COMMIT** |
| 5 | `LMS-005` | Book CRUD, copy registration and copy lifecycle | Must | 8 | 16.0 | 7.5 | 24.5 | `-24.0 h` | **COMMIT** |
| 6 | `LMS-008` | Design spike: compensation tracking and reservation terminal states | Must | 2 | 4.0 | 4.0 | **28.5** | **`-20.0 h`** | **COMMIT (Commitment Line)** |

- **Stories falling below the commitment line (returned to Product Backlog for Sprint 2):** **None (`0` stories).** All `6` candidate Must stories from [`SPRINT_PLAN.md`](../../02-inception/SPRINT_PLAN.md) fit comfortably within `48.5 h` net capacity.
- **Why Sprint 2 stories (e.g., `LMS-009`) are NOT pulled into Sprint 1:** Although `-20.0 h` of raw hour slack exists, `LMS-001 -> LMS-002 -> LMS-003 -> LMS-004 -> LMS-005` forms a **`24.5 h` strict sequential dependency chain**, and `LMS-005`'s copy lifecycle (`BR-017`) is independent of `LMS-008` (whose outputs feed Sprint 3 stories `LMS-016` and `LMS-017`). Keeping commitment at **`26 pts / 28.5 h`** protects quality, cross-model/peer review gates, and a working demo increment rather than risking partial work.

---

## 3. Committed Stories & Verbatim Acceptance Criteria

All acceptance criteria below are copied verbatim from [`docs/02-inception/USER_STORIES.md`](../../02-inception/USER_STORIES.md). On the Trello board, list **`Sprint 1 (Nov 11–Dec 8)`** serves as **To Do** (name preserved to match the frozen HW02 PDF; see [`TRELLO_SPRINT1.md`](TRELLO_SPRINT1.md)).

| ID | Title | MoSCoW | Pts | Planned Human h | Owner | Reviewer | Dependencies | Initial Trello Status |
|---|---|---|---:|---:|---|---|---|---|
| `LMS-001` | Domain model and persistence skeleton | Must | 3 | 3.5 | Ibrahim Temur | Omer Faruk Kuş | — | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| `LMS-002` | Seed loader with date shifting | Must | 5 | 5.0 | Omer Faruk Kuş | Ibrahim Temur | `LMS-001` | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| `LMS-003` | Login/logout with BCrypt demo passwords and RBAC | Must | 5 | 5.0 | Ibrahim Temur | Omer Faruk Kuş | `LMS-001`, `LMS-002` | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| `LMS-004` | Catalog search and book detail | Must | 3 | 3.5 | Omer Faruk Kuş | Ibrahim Temur | `LMS-002`, `LMS-003` | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| `LMS-005` | Book CRUD, copy registration and copy lifecycle | Must | 8 | 7.5 | Ibrahim Temur | Omer Faruk Kuş | `LMS-003`, `LMS-004` | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| `LMS-008` | Design spike: compensation tracking and reservation terminal states | Must | 2 | 4.0 | Omer Faruk Kuş | Ibrahim Temur | `LMS-001` | `To Do` (`Sprint 1 (Nov 11–Dec 8)`) |
| **Total** | **`6` Committed Must Stories** | **Must** | **`26`** | **`28.5`** | **`3` Ibrahim / `3` Omer** | **`3` Omer / `3` Ibrahim** | **Self-contained** | **`6` cards in `To Do`** |

### `LMS-001` — Domain model and persistence skeleton (`3 pts`, `3.5 h` · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** developer, **I want** the JPA entities, enumerations, and repositories of the confirmed domain model on an H2 database, **so that** every later story builds on one persistent model that matches seed v2.
- **AC-1:** *Given* the application starts with an empty H2 database, *when* the schema is generated, *then* tables exist for `Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation` with the HW01 attributes and enumerations (`BR-017` states, `Loan.status` incl. `LOST`).
- **AC-2:** *Given* a `BookCopy` bound to an `ACTIVE` loan, *when* a second `ACTIVE` loan for the same `copyBarcode` is saved, *then* the save is rejected (single-loan invariant, `BR-017`).
- **AC-3:** *Given* `./mvnw -q test`, *when* the persistence tests run, *then* they pass offline (`NFR-004`).

### `LMS-002` — Seed loader with date shifting (`5 pts`, `5.0 h` · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** librarian demo user, **I want** the application to load seed v2 on first startup and shift all dates relative to the application start day (`OPEN-04`), **so that** active, due-soon, and overdue loan scenarios never go stale.
- **AC-1:** *Given* an empty database, *when* the application starts, *then* it loads `782` books (`779` circulating, `3` `referenceOnly`), `1,706` copies (`1,624` `AVAILABLE`, `59` `LOANED`, `15` `MAINTENANCE`, `5` `LOST`, `3` `RESERVED`), `60` members (`40` `STUDENT`, `10` `ACADEMIC_STAFF`, `10` `ADMINISTRATIVE_STAFF`; `55` `ACTIVE`, `5` `SUSPENDED`), `3` librarians, `164` loans (`59` `ACTIVE`, `100` `RETURNED`, `5` `LOST`), `47` fines (`26` `UNPAID` totaling `187.50 TRY`, `16` `PAID`, `5` `WAIVED`), and `22` reservations (`19` `WAITING`, `3` `READY`) from `data/seed/` (`FR-019`, counts verified by a test against the JSON files).
- **AC-2:** *Given* seed dates are relative to `REFERENCE_DATE = 2026-10-22`, *when* the application starts on day D, *then* every date in loans, fines, reservations, and members is shifted by `D - REFERENCE_DATE` so that overdue day counts are preserved (`BR-007`).
- **AC-3:** *Given* the database is already populated, *when* the application restarts, *then* the loader does nothing (idempotent).
- **AC-4:** *Given* the seed contains a `LOST` loan, *when* it is loaded, *then* `returnDate` stays `null` and `lostReportedOn` is shifted like the other dates (`BR-015`, `BR-017`).

### `LMS-003` — Login/logout with BCrypt demo passwords and RBAC (`5 pts`, `5.0 h` · UI Story · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian or member, **I want** to log in and out with a local account, **so that** I only see and do what my role allows.
- **AC-a (login):** *Given* demo passwords are generated at startup and stored only as BCrypt hashes (`OPEN-05`, no password in `data/seed/`, `NFR-008`), *when* a seeded librarian or member submits valid credentials, *then* a session is created and the role home page opens (`FR-016`).
- **AC-b (invalid):** *Given* wrong credentials, *when* submitted, *then* the login is rejected with a generic message and no session exists.
- **AC-c (logout):** *Given* an authenticated session, *when* the user logs out, *then* the session ends and protected URLs redirect to login.
- **AC-d (RBAC):** *Given* a `ROLE_MEMBER` session, *when* the user requests a librarian-only URL (catalog CRUD, member management, desk checkout/return, fine settlement), *then* access is denied (`FR-017`, `NFR-007`); *and given* a `ROLE_GUEST`, *when* the user requests any page except the login page, *then* access follows the role matrix of `BR-001`.
- **AC-e (suspended):** *Given* a `SUSPENDED` member, *when* the member logs in, *then* login succeeds but borrowing, renewing, and reserving stay blocked (`BR-011`).

### `LMS-004` — Catalog search and book detail (`3 pts`, `3.5 h` · UI Story · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** logged-in user, **I want** to search the catalog and open a book detail page, **so that** I can find a title and see whether a copy is available.
- **AC-a (search):** *Given* the seeded catalog, *when* a user searches a partial, case-insensitive title, author, or `isbn13`, *then* matching books are listed and can be filtered by category and availability (`FR-002`).
- **AC-b (detail):** *Given* a book, *when* its detail page opens, *then* all bibliographic fields and the status of every copy (`AVAILABLE`, `LOANED`, `RESERVED`, `MAINTENANCE`, `LOST`) are shown (`FR-003`).
- **AC-c (reference works):** *Given* a book with `referenceOnly = true`, *when* its detail page opens, *then* a "REFERENCE ONLY - NOT FOR LOAN" banner is shown (`BR-014`).
- **AC-d (empty):** *Given* no match, *when* a search runs, *then* an empty-state message is shown.

### `LMS-005` — Book CRUD, copy registration and copy lifecycle (`8 pts`, `7.5 h` · UI Story · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian, **I want** to maintain books and their physical copies on one screen and have copy states enforced, **so that** the catalog stays correct and copies never reach an illegal state.
- **AC-a (book create/update):** *Given* a librarian, *when* a book with a unique valid `isbn13` is created or updated, *then* it is saved including the `referenceOnly` flag; a duplicate or invalid `isbn13` is rejected (`FR-001`).
- **AC-b (archive):** *Given* a book with active loans, *when* a librarian archives it, *then* the archive is rejected until all copies are returned.
- **AC-c (copy registration):** *Given* an existing book, *when* a librarian adds a copy with a unique `LMS-COPY-*` barcode, *then* the copy is created as `AVAILABLE` (`FR-004`); a duplicate barcode is rejected.
- **AC-d (state machine):** *Given* a copy, *when* a transition is requested, *then* only the legal transitions of the GoF State design are accepted and an illegal one (for example `LOANED -> MAINTENANCE`) is rejected with a clear message (`FR-005`, `BR-017`).
- **AC-e (counts):** *Given* a title, *when* copies are added, *then* the title keeps its copy count within the documented model (`BR-017`).

### `LMS-008` — Design spike: compensation tracking and reservation terminal states (`2 pts`, `4.0 h` · Non-UI Spike · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** product team, **I want** a timeboxed design decision for the two HW01 known limitations, **so that** Sprint 3 stories can be built without rework.
- **AC-1:** *Given* HW01 defers lost-copy compensation payment/waiver tracking, *when* the spike ends, *then* a decision record (new `DEC-xx`) states where `compensationAmount` (`2.00 x appraisedValue`, runtime only) and its `PAID`/`WAIVED` outcome are stored (entity/fields) and how it relates to `Fine`.
- **AC-2:** *Given* HW01 only names `FULFILLED`, `CANCELLED`, `EXPIRED` reservation states, *when* the spike ends, *then* a state diagram documents all `Reservation` transitions (`WAITING -> READY -> FULFILLED`, `CANCELLED`, `EXPIRED`) and the `Notification` entity.
- **AC-3:** *Given* the decisions, *when* reviewed, *then* the effect on `LMS-016` and `LMS-017` estimates is noted in `docs/04-sprints/`.

---

## 4. Sprint 1 Tasks & Team Member Assignments

Every task below is taken directly from [`docs/02-inception/TASKS.md`](../../02-inception/TASKS.md), keeping all **Stitch UI-first design tasks** (`T-003-1`, `T-004-1`, `T-005-1`) and **TDD test-first tasks** (`T-001-1`, `T-002-1`, `T-003-2`, `T-004-2`, `T-005-2`) intact. Because both team members have equal Sprint 1 availability (`35.0 h` gross each), tasks are balanced `14.0 h` (`49.1%`) to **Ibrahim Temur** and `14.5 h` (`50.9%`) to **Omer Faruk Kuş**.

*(Note on `LMS-004`: frozen `TASKS.md` budgets `3.5 h` across `T-004-1`..`T-004-5` without a standalone `Review` row; Reviewer **Ibrahim Temur** executes `T-004-4` manual verification and completes code/UI review using the `15%` sprint buffer so task sums match `TASKS.md` identically.)*

| Task | Story | Task description | Type | Planned human h | Assignee | Actual human h |
|---|---|---|---|---:|---|---|
| `T-001-1` | `LMS-001` | Write persistence and invariant tests first | TDD tests | 1.0 | Ibrahim Temur | |
| `T-001-2` | `LMS-001` | Steer agent: entities, enums, repositories | Implementation (steer agent) | 1.0 | Ibrahim Temur | |
| `T-001-3` | `LMS-001` | Review mapping against the HW01 domain model | Review | 1.0 | Omer Faruk Kuş | |
| `T-001-4` | `LMS-001` | Run tests, fix findings, update AI log | Docs and AI log | 0.5 | Ibrahim Temur | |
| `T-002-1` | `LMS-002` | Write loader count and date-shift tests first | TDD tests | 1.5 | Omer Faruk Kuş | |
| `T-002-2` | `LMS-002` | Steer agent: seed loader | Implementation (steer agent) | 1.0 | Omer Faruk Kuş | |
| `T-002-3` | `LMS-002` | Review date shifting (OPEN-04) and idempotency | Review | 1.0 | Ibrahim Temur | |
| `T-002-4` | `LMS-002` | Check loaded counts against the seed JSON | Manual test | 0.5 | Omer Faruk Kuş | |
| `T-002-5` | `LMS-002` | Document startup behaviour, update AI log | Docs and AI log | 1.0 | Omer Faruk Kuş | |
| `T-003-1` | `LMS-003` | Stitch login screen | Stitch design | 0.5 | Ibrahim Temur | |
| `T-003-2` | `LMS-003` | Write security tests first | TDD tests | 1.0 | Ibrahim Temur | |
| `T-003-3` | `LMS-003` | Steer agent: login, BCrypt demo passwords (OPEN-05), RBAC | Implementation (steer agent) | 1.5 | Ibrahim Temur | |
| `T-003-4` | `LMS-003` | Review security configuration (no secrets) | Review | 1.0 | Omer Faruk Kuş | |
| `T-003-5` | `LMS-003` | Manual test of each role | Manual test | 0.5 | Omer Faruk Kuş | |
| `T-003-6` | `LMS-003` | Document demo accounts handling, update AI log | Docs and AI log | 0.5 | Ibrahim Temur | |
| `T-004-1` | `LMS-004` | Stitch search and detail screens | Stitch design | 0.5 | Omer Faruk Kuş | |
| `T-004-2` | `LMS-004` | Write search tests first | TDD tests | 1.0 | Omer Faruk Kuş | |
| `T-004-3` | `LMS-004` | Steer agent: search and detail | Implementation (steer agent) | 1.0 | Omer Faruk Kuş | |
| `T-004-4` | `LMS-004` | Manual search checks | Manual test | 0.5 | Ibrahim Temur | |
| `T-004-5` | `LMS-004` | Update AI log | Docs and AI log | 0.5 | Omer Faruk Kuş | |
| `T-005-1` | `LMS-005` | Stitch book form and copy table | Stitch design | 1.0 | Ibrahim Temur | |
| `T-005-2` | `LMS-005` | Write CRUD and state machine tests first | TDD tests | 1.5 | Ibrahim Temur | |
| `T-005-3` | `LMS-005` | Steer agent: CRUD, copies, State pattern | Implementation (steer agent) | 2.0 | Ibrahim Temur | |
| `T-005-4` | `LMS-005` | Review state transitions | Review | 1.5 | Omer Faruk Kuş | |
| `T-005-5` | `LMS-005` | Manual test | Manual test | 1.0 | Ibrahim Temur | |
| `T-005-6` | `LMS-005` | Update AI log | Docs and AI log | 0.5 | Ibrahim Temur | |
| `T-008-1` | `LMS-008` | Analyse HW01 limitations | Review | 1.5 | Omer Faruk Kuş | |
| `T-008-2` | `LMS-008` | Write decision record (new DEC) | Docs and AI log | 1.0 | Omer Faruk Kuş | |
| `T-008-3` | `LMS-008` | Draw reservation state diagram | Docs and AI log | 1.0 | Omer Faruk Kuş | |
| `T-008-4` | `LMS-008` | Review effect on LMS-016 and LMS-017 | Review | 0.5 | Ibrahim Temur | |

### Task Sum & Load-Balance Verification (Script Output)

| Story | Story Owner | Story Reviewer | Ibrahim Temur (`h`) | Omer Faruk Kuş (`h`) | Task Sum (`h`) | Story Estimate (`h`) | Match |
|---|---|---|---:|---:|---:|---:|---|
| `LMS-001` | Ibrahim Temur | Omer Faruk Kuş | 2.5 | 1.0 | 3.5 | 3.5 | `OK` |
| `LMS-002` | Omer Faruk Kuş | Ibrahim Temur | 1.0 | 4.0 | 5.0 | 5.0 | `OK` |
| `LMS-003` | Ibrahim Temur | Omer Faruk Kuş | 3.5 | 1.5 | 5.0 | 5.0 | `OK` |
| `LMS-004` | Omer Faruk Kuş | Ibrahim Temur | 0.5 | 3.0 | 3.5 | 3.5 | `OK` |
| `LMS-005` | Ibrahim Temur | Omer Faruk Kuş | 6.0 | 1.5 | 7.5 | 7.5 | `OK` |
| `LMS-008` | Omer Faruk Kuş | Ibrahim Temur | 0.5 | 3.5 | 4.0 | 4.0 | `OK` |
| **Total (`30` tasks)** | **`3` Stories Each** | **`3` Stories Each** | **`14.0` (`49.1%`)** | **`14.5` (`50.9%`)** | **`28.5`** | **`28.5`** | **`ALL OK`** |

---

## 5. Day-by-Day Sprint 1 Schedule (`2026-12-01` – `2026-12-14`, Provisional)

> [!IMPORTANT]
> **Provisional End Date (`OPEN-07`).** The schedule below targets Sprint Review, Retrospective, and dual-account packaging on **Monday, `2026-12-14`** ahead of the `2026-12-15 23:59` deadline. Product Owner **Ibrahim Temur** is verifying the official ADUZEM submission timestamp; if ADUZEM enforces an earlier date, buffer days `Dec 11–13` compress accordingly.
> **Approved Early Analysis Start (`LMS-008`).** Although `LMS-008` lists `LMS-001` as a formal backlog dependency, `T-008-1` (*Analyse HW01 limitations*) inspects frozen HW01/HW02 documents only without altering the HW01 domain model; Product Owner approved starting `T-008-1` on `2026-12-02` in parallel with `LMS-001`, finalizing `T-008-2`..`T-008-4` after `LMS-001` merges.

| Date | Day | Per-Person Cap | Ibrahim Temur (`PO` / Dev / QA) | Omer Faruk Kuş (`SM` / Dev / QA) | Trello & Sprint Milestones |
|---|---|---:|---|---|---|
| `2026-12-01` | Tue | `1.0 h` | Sprint 1 Planning (`1.0 h`): capacity, commitment line, `SPRINT_BACKLOG.md`, `TRELLO_SPRINT1.md` | Sprint 1 Planning (`1.0 h`): review Sprint 1 plan, apply manual Trello checklists/owners | Capture **`trello-start.png`** (all 6 stories in `To Do`) |
| `2026-12-02` | Wed | `2.0 h` | `LMS-001`: `T-001-1` (`1.0 h`) TDD persistence/invariant tests + `T-001-2` (`1.0 h`) JPA entities/enums/repos | `LMS-008`: `T-008-1` (`1.5 h`) analyse HW01 limitations (design-only) + `LMS-004`: `T-004-1` (`0.5 h`) Stitch search/detail UI | Move `LMS-001` & `LMS-008` to `In Progress` |
| `2026-12-03` | Thu | `2.0 h` | `LMS-001`: `T-001-4` (`0.5 h`) fix findings & merge `LMS-001`; `LMS-003`: `T-003-1` (`0.5 h`) Stitch login UI; `LMS-005`: `T-005-1` (`1.0 h`) Stitch book/copy UI | `LMS-001`: `T-001-3` (`1.0 h`) review against HW01 model; `LMS-008`: `T-008-2` (`1.0 h`) draft compensation `DEC` | Move `LMS-001` to `Done` after review & merge |
| `2026-12-04` | Fri | `2.0 h` | `LMS-008`: `T-008-4` (`0.5 h`) review impact on `LMS-016`/`017`; buffer/prep for `LMS-003` (`1.5 h`) | `LMS-008`: `T-008-3` (`1.0 h`) reservation state diagram & merge `LMS-008`; `LMS-002`: start `T-002-1` (`1.0 h`) | Move `LMS-008` to `Done`; move `LMS-002` to `In Progress` |
| `2026-12-05` | Sat | `4.0 h` | `LMS-002`: `T-002-3` (`1.0 h`) review date-shift & idempotency; `LMS-003`: `T-003-2` (`1.0 h`) security TDD tests + `T-003-3` (`1.5 h`) BCrypt/RBAC + `T-003-6` (`0.5 h`) docs | `LMS-002`: finish `T-002-1` (`0.5 h`), `T-002-2` (`1.0 h`) loader, `T-002-4` (`0.5 h`) count check, `T-002-5` (`1.0 h`) docs & merge `LMS-002`; buffer (`1.0 h`) | Move `LMS-002` to `Done`; move `LMS-003` to `In Progress` |
| `2026-12-06` | Sun | `4.0 h` | `LMS-004`: `T-004-4` (`0.5 h`) manual search checks & peer review; `LMS-005`: `T-005-2` (`1.5 h`) CRUD & GoF State TDD tests + start `T-005-3` (`1.0 h`); buffer (`1.0 h`) | `LMS-003`: `T-003-4` (`1.0 h`) security review + `T-003-5` (`0.5 h`) role manual test; `LMS-004`: `T-004-2` (`1.0 h`) search tests + `T-004-3` (`1.0 h`) impl + `T-004-5` (`0.5 h`) AI log | Move `LMS-003` & `LMS-004` to `Done`; move `LMS-005` to `In Progress` |
| `2026-12-07` | Mon | `2.0 h` | `LMS-005`: finish `T-005-3` (`1.0 h`) CRUD/copies/State pattern + `T-005-5` (`1.0 h`) manual test | HW03 documentation prep & cross-story integration check (`2.0 h`) | Keep WIP <= `2` cards |
| **`2026-12-08`** | **Tue** | **`2.0 h`** | `LMS-005`: `T-005-6` (`0.5 h`) AI log & review fixes (`1.5 h` buffer) | `LMS-005`: `T-005-4` (`1.5 h`) review GoF State transitions (`0.5 h` buffer) | **Capture mid-sprint `trello-mid.png` BEFORE `2026-12-09` Trello Free-plan downgrade** |
| **`2026-12-09`** | **Wed** | **`2.0 h`** | Merge `LMS-005` after fixes; end-to-end demo smoke test (`2.0 h` buffer/QA) | Verify Trello board post-downgrade; start Sprint Review & Retro draft (`1.0 h` HW03 docs + `1.0 h` buffer) | Move `LMS-005` to `Done`; **Trello Free-plan check Day 1 (`Public` & editable?)** |
| **`2026-12-10`** | **Thu** | **`2.0 h`** | Cross-check Seed v2 runtime counts & RBAC edge cases (`2.0 h` buffer) | Confirm Trello card comments/checklists & token status (`2.0 h` buffer) | **Trello Free-plan check Day 2 (`Public` & editable?)** |
| `2026-12-11` | Fri | `2.0 h` | Draft HW03 Sprint 1 summary / demo notes (`1.0 h` HW03 docs + `1.0 h` buffer) | Draft Sprint 1 metrics & `RISK-H01` ratio calculation (`1.0 h` HW03 docs + `1.0 h` buffer) | Note: Trello API token from `Nov 11` may expire ~`Dec 11` (manual UI fallback ready) |
| `2026-12-12` | Sat | `4.0 h` | Reserve buffer for bug fixes, test hardening & clean-DB demo rehearsal (`4.0 h` buffer) | Reserve buffer for UI polish & cross-model review verification (`4.0 h` buffer) | Full regression (`mvn test` + Python seed tests) |
| `2026-12-13` | Sun | `4.0 h` | Export HW03 PDF (`tools/export-pdf.py`), run leak scan & visual page check (`1.0 h` HW03 docs + `3.0 h` buffer) | Verify archive via `python3 tools/package.py 03` & standalone tests (`1.0 h` HW03 docs + `3.0 h` buffer) | Pre-submission package check |
| **`2026-12-14`** | **Mon** | **`2.0 h`** | **Sprint Review (`1.0 h`)** + **Sprint Retrospective (`1.0 h`)**; individual ADUZEM upload (`231805033`) | **Sprint Review (`1.0 h`)** + **Sprint Retrospective (`1.0 h`)**; individual ADUZEM upload (`231805026`) | **Capture `trello-end.png`**; both members upload `cse305_hw03_231805033_231805026.zip` to ADUZEM |

---

## 6. Parallel Remote VM & Git Worktree Protocol

Because both team members connect remotely from separate computers to the **same Linux VM under a shared Antigravity account**, working concurrently inside a single directory (`/home/antigravity/ibrahimtemur/cse305-library-management-system`) would cause branch-switching, Git author, port, and H2 file collisions. The following approved protocol governs parallel work:

1. **Isolated `git worktree` per Developer / Active Story:**
   - Primary repository `/home/antigravity/ibrahimtemur/cse305-library-management-system` stays clean on `develop` (or release/integration tasks).
   - Each parallel story uses a dedicated sibling worktree outside the main tree, e.g. `/home/antigravity/lms-wt-ibrahim` (`feature/lms-001-domain-skeleton`) and `/home/antigravity/lms-wt-omer` (`docs/lms-008-spike` or `feature/lms-002-seed-loader`), removed with `git worktree remove` after merging into `develop`.
2. **Per-Worktree Git Author Isolation (`extensions.worktreeConfig`):**
   - Standard `git config --local` (used by `tools/set-author.sh`) writes to `.git/config`, which is **shared across all worktrees** and would overwrite the other student's identity during simultaneous commits.
   - Enable `git config extensions.worktreeConfig true` once, then inside each worktree set identity with `git config --worktree user.name "<Name>"` and `git config --worktree user.email "<Email>"` (verified on Git `2.56.1`). Always check `git config --get user.name` right before `git commit`. Never use `--global`.
3. **Runtime Port (`8080` vs `8081`) & H2 Database Isolation:**
   - Because `spring.datasource.url=jdbc:h2:file:./data/db/lms;AUTO_SERVER=TRUE` uses a path relative to the current working directory, separate worktrees automatically isolate `./data/db/lms.mv.db` with zero lock collisions. Automated JUnit tests use isolated in-memory H2 (`jdbc:h2:mem:lms_test`).
   - When both developers run Spring Boot simultaneously on the VM, Ibrahim uses default port `8080` and Omer passes `-Dspring-boot.run.arguments=--server.port=8081`.
4. **Shared AI Quota & Build Cache Discipline:**
   - Both sessions consume the **same Antigravity AI quota**: open **one focused chat per story**, commit and push after every completed file/step, and keep story progress checklists updated.
   - On the VM, Maven uses `~/.m2/settings.xml` (Google Maven Central mirror `https://maven-central.storage-download.googleapis.com/maven2/`, stored outside the repository) to avoid Maven Central HTTP `429` rate limits; once cached, `mvn -o test` runs offline.
5. **Allowed Parallelism by Dependency Graph:**
   - **Phase A (before `LMS-001` merges):** `LMS-001` (`Ibrahim`) runs in parallel **only** with non-code tasks: `LMS-008` `T-008-1` HW01 analysis (`Omer`) and UI-first Stitch screen exports (`T-003-1`, `T-004-1`, `T-005-1`). No JPA/Spring story starts coding before `LMS-001` merges into `develop`.
   - **Phase B (after `LMS-001` merges):** `LMS-002` (`Omer`) and `LMS-008` `T-008-2`..`T-008-4` (`Omer` / `Ibrahim`) can run in parallel alongside Stitch UI design for `LMS-003`/`LMS-005` (`Ibrahim`).
   - **Phase C (sequential code chain):** `LMS-002 -> LMS-003 -> LMS-004 -> LMS-005` integrate sequentially into `develop`; while one developer implements story `N`, the other performs peer review / manual testing on story `N-1` or prepares Stitch UI / TDD test cases for story `N+1`.

---

## 7. Definition of Done (DoD) — Sprint 1

A Sprint 1 user story moves to **`Done`** on Trello and merges into `develop` **only** when every condition below holds:

1. **Automated Tests Green:** All JUnit 5 tests pass (`./mvnw -q test` locally; `mvn -q -B test` on the VM) and all Python seed validation tests pass (`tools/data/tests/`). New production code is backed by TDD unit/slice/integration tests written first or alongside code.
2. **Verbatim Acceptance Criteria Verified:** Every Given/When/Then criterion copied in Section 3 is demonstrated in automated tests and manual verification against Seed v2 counts.
3. **UI-First Stitch Compliance (UI Stories `LMS-003`, `LMS-004`, `LMS-005`):** Exported Stitch HTML prototypes and screenshots are committed under `docs/03-design/ui/` *before* implementing the corresponding Spring MVC + Thymeleaf templates.
4. **Mandatory File Headers & Academic Hygiene:** Every new or edited first-party file starts with the mandatory 3-line CSE305 authorship header (generated `data/seed/*.json` exempt); zero secrets, tokens, or real personal data exist in code, config, or logs.
5. **Dual Review Gate (Human Peer + Cross-Model AI):** The story is reviewed by the **other team member** (`Reviewer != Owner`) **and** audited by a different AI model family than the authoring model.
6. **Process & Trello Synchronization:** `docs/process/ai-usage-log.md` logs the exact Antigravity model selector name (keeping `"Pending human review"` until the human reviewer explicitly confirms); all Trello checklist items (`T-xxx-*`) are ticked, **actual human hours** are commented on the card, and the card is moved to **`Done`**.

---

## 8. Sprint 1 Risk Register & Re-Plan Triggers

| ID | Risk | Impact | Quantitative Trigger & Mitigation |
|---|---|---|---|
| `RISK-H01` | Sprint 1 + Sprint 2 Must effort (`53.0 h`) exceeds original HW02 S1+S2 net capacity (`51.0 h`) by `+2.0 h` | Sprint 2 schedule compression | **Trigger:** If at Sprint 1 close the ratio **`actual human hours / classic effort > 0.45`** across Sprint 1 (`> 23.4` actual human h against `52.0` classic h), **or** if re-calibrated Sprint 2 Must exceeds Sprint 2 net capacity by **`> 10%`**, re-baseline Sprint 2 with the Product Owner and use Sprint 3 Should stories below the top priority as shock absorber (never cut buffer). |
| `RISK-H03` | Shared Antigravity AI quota exhausted mid-story across two parallel remote sessions | Blocked implementation session | Run strictly **one chat per story** (`14` planned agent sessions across Sprint 1); commit and push after every file/step; maintain progress checklists. |
| `RISK-H04` | Human-hour estimates (`28.5 h`) diverge from actual effort | Inaccurate Sprint 2 commitment | Comment exact actual human hours on every Trello card upon completion and fill the `Actual human h` column in Sprint Review. |
| `RISK-H06` | Maven Central returns HTTP `429 Too Many Requests` from shared VM egress IP; `./mvnw` `wget` fails | Blocked JUnit runs on VM | Mitigated on `2026-12-01` via VM-local `~/.m2/settings.xml` pointing `central` to `https://maven-central.storage-download.googleapis.com/maven2/` (outside repo; `./mvnw` and `pom.xml` untouched) + offline `mvn -o test` once cached. |
| `RISK-H07` | `LMS-008` design spike expands into premature Sprint 3 coding | Steals capacity from `LMS-002`..`LMS-005` | Strict **`4.0 h` human timebox**; produces only a `DEC-xx` record, a `Reservation` state diagram, and `LMS-016`/`LMS-017` estimate notes (HW01 domain model stays frozen). |
| `RISK-H08` | Missing individual ADUZEM submission by one team member | Individual grade loss | Both **Ibrahim Temur (`231805033`)** and **Omer Faruk Kuş (`231805026`)** must upload `cse305_hw03_231805033_231805026.zip` from their own ADUZEM accounts on `2026-12-14` evening. |
| `RISK-S1-01` | Trello Workspace downgrades from Premium to **Free** on **`2026-12-09`**, and API token (`2026-11-11`) may expire ~`2026-12-11` | Loss of paid views or MCP API access | Workspace currently has `1` open board and `2` members (well within Free limits of `10` boards / `10` collaborators); use **Free-only features**, capture `trello-mid.png` on **`2026-12-08`**, verify `Public` + editability on **`2026-12-09`–`10`**, and update cards manually in browser UI when MCP/token is unavailable. |
| `RISK-S1-02` | Official ADUZEM HW03 closing timestamp differs from provisional `2026-12-15 23:59` (`OPEN-07`) | Compressed sprint end | Product Owner checks ADUZEM immediately; `Dec 11–13` reserve buffer (`18.0` gross team h) absorbs an earlier cut-off if required. |
