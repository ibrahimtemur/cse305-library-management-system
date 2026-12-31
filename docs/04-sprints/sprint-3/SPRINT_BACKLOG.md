<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 3 backlog defining the Option X MVP+ scope (24 pts), velocity justification, task assignments, ACT-S3 action mapping, and daily burndown log (HW05 Option B).
-->
# Sprint 3 Backlog — CSE305 Library Management System (`HW05` — Transition / MVP `v1.0`)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW05 — Option B: Agile Process (Transition Phase / MVP – Sprint #3)**
- **Sprint 3 Window:** `2026-12-29` – `2027-01-12` *(Official Due Date: **2027-01-12 23:59**, extended from `2027-01-05`)*
- **Target Release Tag:** **`v1.0`** *(annotated Git tag & GitHub Release)*
- **Scrum Team:** Ibrahim Temur (`231805033` — Product Owner & QA Lead) · Omer Faruk Kuş (`231805026` — Scrum Master & Release Manager)
- **Status:** Complete (`6/6` stories `Done`, `24/24 pts`, `550/550` Maven + `80/80` Python tests green on `fix/hw05-final-completeness`; independent Codex `REVIEW.md` passed with `0` Critical/High/Medium open; consolidated `HW05_MVP_Sprint3.pdf` & `v1.0` release finalized)
- **PO & Chief Architect Decision:** `DEC-34` (*Option X: `24 pts` = `4` Committed Should + `2` Velocity-Justified Should Stretch*, approved with Codex `gpt-6.3-astra`)

---

## 1. Sprint 3 Goal

> **Deliver the complete, integrated, offline-capable `v1.0` Minimum Viable Product (MVP)** by completing title-level FIFO reservations with automatic hold promotion and in-app notifications (`LMS-017`), reservation cancellation and 3-day hold expiry (`LMS-012`), desk fine payment and waiver (`LMS-011`), once-only loan renewal with reserved guard (`LMS-014`), operational dashboard KPI summary cards (`LMS-015`), and actionable overdue/unpaid reports (`LMS-021`), validated by a full ROI-aligned test pyramid (pure Mockito unit tests, Spring/H2 integration tests, and headless Selenium WebDriver 4 + measurable NFR system tests), updated UML artifacts, User Manual, Skydive-compatible Demo Script, and an independent Codex read-only review.

---

## 2. Velocity Justification & MVP Scope Decision (`Option X`)

### 2.1 Measured Team Velocity Across Prior Sprints

| Sprint | Committed Pts | Delivered Pts | Frozen Planned h | Actual Human h | `RISK-H01` Ratio (`actual / classic`) |
|---|---:|---:|---:|---:|---:|
| **Sprint 1 (`HW03`)** | 26 | **26** (`6/6` Must) | 28.5 h | 7.5 h | `7.5 / 52.0 = 0.144` |
| **Sprint 2 (`HW04`)** | 22 | **22** (`5/5` Must) | 24.5 h | 6.0 h | `6.0 / 46.0 = 0.130` |
| **Cumulative S1 + S2** | 48 | **48** (`11/11` Must) | 53.0 h | 13.5 h | **`13.5 / 98.0 = 0.138` (≤ `0.45` trigger)** |
| **Average Velocity** | — | **`24.0 pts / sprint`** | — | — | **Zero schedule risk triggered** |

- Selecting **`Option X = 24 pts`** matches the team's exact historical average velocity `(26 + 22) / 2 = 24.0 pts`, cleanly absorbing all `4` committed Should stories (`16 pts`) plus the top `2` Should stretch stories (`8 pts`) while reserving buffer for HW05's mandatory pure Mockito unit test suite, Selenium WebDriver 4 system/NFR tests, `TEST_PLAN.md`, `DEFECT_REPORT.md`, `TRACEABILITY_MATRIX.md`, `USER_MANUAL.md`, `DEMO_SCRIPT.md`, UML updates, and independent `codex-review`.

### 2.2 MVP Definition (`v1.0`) & Explicitly Excluded Stories

- **Baseline Committed MVP (`PSI_AND_MVP.md`):** `11` Must (`48 pts`) + `4` S3 Commit (`16 pts`) = **`64 pts` (`15` stories)**.
- **Delivered `v1.0` MVP+:** Baseline MVP (`64 pts`) + `2` velocity-justified Should stretch stories (`LMS-014` `5 pts` + `LMS-021` `3 pts`) = **`72 pts` (`17/21` stories = `81.8%` of `88`-pt backlog)**.

| Excluded Story | MoSCoW | Pts | Planned h | Reason for Exclusion from `v1.0` |
|---|---|---:|---:|---|
| **`LMS-016`** Lost-copy process with runtime appraised value | Should | 8 | 5.5 h | Adding `8 pts` would push Sprint 3 to `32 pts` (`+33%` above `24 pts` average velocity). `UC-09` lost-copy subflow is explicitly deferred to `v1.1`; `DEC-31` Option A3 (`LostCompensation` + `CompensationStatus`) design remains documented in `SPIKE_LMS-008.md`. |
| **`LMS-018`** Public guest catalog portal | Could | 2 | 2.0 h | Optional enhancement; authenticated `ROLE_MEMBER` and `ROLE_LIBRARIAN` already cover full catalog discovery (`UC-01`). |
| **`LMS-019`** CSV export of overdue and inventory reports | Could | 3 | 2.0 h | Optional enhancement; actionable on-screen reports are delivered in `LMS-021`. |
| **`LMS-020`** Open Library ISBN lookup helper | Could | 3 | 3.5 h | Optional external-API convenience; manual offline book entry (`LMS-005`) satisfies `NFR-004` offline reliability. |

---

## 3. Selected Sprint 3 Stories & Ownership Split (`~50/50`)

| Story | Title | Tier | MoSCoW | Pts | Classic h | Frozen Planned h | Owner | Reviewer | Target Branch |
|---|---|---|---|---:|---:|---:|---|---|---|
| **`LMS-017`** | Reservation, FIFO queue, hold promotion and in-app notification | Commit | Should | 8 | 16.0 | 8.5 | Ibrahim Temur | Omer Faruk Kuş | `feature/lms-017-012-reservations` |
| **`LMS-012`** | Reservation cancellation and hold expiry | Commit | Should | 3 | 7.0 | 3.5 | Ibrahim Temur | Omer Faruk Kuş | `feature/lms-017-012-reservations` |
| **`LMS-011`** | Fine payment and waiver | Commit | Should | 3 | 7.0 | 3.5 | Omer Faruk Kuş | Ibrahim Temur | `feature/lms-011-fine-settlement` |
| **`LMS-015`** | Operational dashboard KPI summary cards (`015a`) | Commit | Should | 2 | 4.0 | 2.0 | Omer Faruk Kuş | Ibrahim Temur | `feature/lms-015-021-dashboard-reports` |
| **`LMS-014`** | Loan renewal with reserved guard | Stretch (IN) | Should | 5 | 8.0 | 3.5 | Omer Faruk Kuş | Ibrahim Temur | `feature/lms-014-loan-renewal` |
| **`LMS-021`** | Actionable overdue loans and unpaid fines report (`015b`) | Stretch (IN) | Should | 3 | 6.0 | 3.0 | Omer Faruk Kuş | Ibrahim Temur | `feature/lms-015-021-dashboard-reports` |
| **Total** | **`6` Stories (`4` Commit + `2` Stretch)** | **Option X** | **Should** | **`24`** | **`48.0`** | **`24.0`** | **`11 pts / 12.0 h` Ibrahim · `13 pts / 12.0 h` Omer** | **Cross-reviewed** | — |

*(Note: Ibrahim Temur also owns the pure Mockito unit test suite, Selenium WebDriver 4 + NFR system test suite, `TEST_PLAN.md`, and `TRACEABILITY_MATRIX.md`, balancing total human engineering load evenly.)*

---

## 4. Acceptance Criteria & Task Breakdown

### `LMS-017` — Reservation, FIFO queue, hold promotion and in-app notification (`8 pts`, `8.5 h`, Ibrahim Temur)
- **AC-a (place):** Zero `AVAILABLE` copies, `ACTIVE` member without loan or open reservation -> creates `WAITING` reservation with next FIFO `queuePosition` (`BR-012`).
- **AC-b (preconditions):** Reject if available copy exists, `referenceOnly`, `SUSPENDED`, overdue/unpaid blocks, or duplicate open loan/reservation (`BR-011`, `BR-012`, `BR-014`).
- **AC-c (promotion on return):** Returning a copy for a title with a `WAITING` queue transitions copy to `RESERVED`, binds `readyCopy` to pos `1`, sets `READY` (`BR-013`, `BR-017`).
- **AC-d (notification and window):** Creates in-app `Notification` showing title and `3`-day pickup deadline; zero email/SMS (`CON-004`).
- **AC-e (only position 1):** Checkout of `RESERVED` copy succeeds only for pos-`1` owner (`FULFILLED`); rejected for all others.
- **AC-f (self-service extension):** Active reservations, holds, and notifications appear on `/me/account` (and `/me/notifications`).
- **Tasks:** `T-017-1` Stitch review (`1.0 h`), `T-017-2` TDD tests (`2.0 h`), `T-017-3` Reservation/Observer/Notification impl (`2.5 h`), `T-017-4` Review vs `LMS-008` (`1.5 h`), `T-017-5` Manual/Selenium verify (`1.0 h`), `T-017-6` AI log (`0.5 h`).

### `LMS-012` — Reservation cancellation and hold expiry (`3 pts`, `3.5 h`, Ibrahim Temur)
- **AC-a (cancel):** Member (own only) or librarian cancels `WAITING`/`READY` -> `CANCELLED`, clears `queuePosition`/`openMemberBookKey`, promotes next `WAITING` or releases copy to `AVAILABLE`, compacts queue (`BR-012`).
- **AC-b (expiry):** `READY` hold past `holdUntil` (`today > holdUntil` via injected `Clock`) -> `EXPIRED`, emits `HOLD_EXPIRED`, promotes next `WAITING` or returns copy to `AVAILABLE` (`BR-013`). `WAITING` never expires.
- **Tasks:** `T-012-1` Stitch review (`0.5 h`), `T-012-2` TDD tests (`1.0 h`), `T-012-3` Cancel & expiry service (`1.0 h`), `T-012-4` Manual/Selenium verify (`0.5 h`), `T-012-5` AI log (`0.5 h`).

### `LMS-011` — Fine payment and waiver (`3 pts`, `3.5 h`, Omer Faruk Kuş)
- **AC-a (paid):** `UNPAID` fine on closed (`RETURNED`/`LOST`) loan -> `PAID`, `settledOn`, `settledBy` (`FR-025`, `BR-010`).
- **AC-b (waived):** `UNPAID` fine on closed loan -> `WAIVED`, `settledOn`, `settledBy` (`FR-026`).
- **AC-c (still active):** Reject settlement while loan is `ACTIVE` (`BR-010`).
- **AC-d (unblock):** Member unblocked once last `UNPAID` fine settled and no overdue active loans remain (`BR-011`).
- **AC-e (role):** `ROLE_MEMBER` denied (`403`, `FR-017`).
- **Tasks:** `T-011-1` Stitch review (`0.5 h`), `T-011-2` TDD tests (`1.0 h`), `T-011-3` Pay/waive impl (`1.0 h`), `T-011-4` Manual/Selenium verify (`0.5 h`), `T-011-5` AI log (`0.5 h`).

### `LMS-015` — Operational dashboard KPI summary cards `015a` (`2 pts`, `2.0 h`, Omer Faruk Kuş)
- **AC-a (KPIs):** Exact DB counts for distinct titles (`782`: `779` circulating, `3` `referenceOnly`), copies (`1,706` across `5` states), active loans (`59`: `15` overdue, `12` due-soon `0..3d`, `32` on-time), and unpaid fine total (`26` / `187.50 TRY` on fresh Seed v2) (`FR-028`).
- **AC-b (role):** `ROLE_MEMBER` and guests denied (`FR-017`, `BR-001`).
- **Tasks:** `T-015-1` Stitch review (`0.5 h`), `T-015-2` TDD KPI tests (`0.5 h`), `T-015-3` DashboardService/Controller/View (`0.5 h`), `T-015-4` DB count check & AI log (`0.5 h`).

### `LMS-014` — Loan renewal with reserved guard (`5 pts`, `3.5 h`, Omer Faruk Kuş)
- **AC-a (renew):** `ACTIVE`, non-overdue, `renewalCount = 0`, unblocked, unreserved -> `renewalCount = 1`, `renewedOn = today`, `dueDate = checkoutDate + 60` (`BR-005`).
- **AC-b (second renewal):** Reject when `renewalCount >= 1` (`BR-005`).
- **AC-c (overdue/blocks):** Reject if overdue, `SUSPENDED`, or unpaid fine (`BR-004`, `BR-011`).
- **AC-d (reserved guard):** Reject when any `WAITING` or `READY` reservation exists on `isbn13`; allow when only terminal reservations (`FULFILLED`/`CANCELLED`/`EXPIRED`) exist (`BR-004`).
- **AC-e (cooldown link):** Returning a renewed loan triggers the 30-day re-borrow cooldown (`BR-006`).
- **Tasks:** `T-014-1` Stitch review (`0.5 h`), `T-014-2` TDD tests (`1.0 h`), `T-014-3` Renewal service & UI (`1.0 h`), `T-014-4` Manual/Selenium verify (`0.5 h`), `T-014-5` AI log (`0.5 h`).

### `LMS-021` — Actionable overdue loans and unpaid fines report `015b` (`3 pts`, `3.0 h`, Omer Faruk Kuş)
- **AC-a (report table):** Lists overdue active loans ordered by `overdueDays` descending with `memberId`, member name, title, barcode, `dueDate`, `overdueDays`, and accrued fine, plus `UNPAID` fines (`FR-029`).
- **AC-b (consistency):** Overdue loan count and unpaid fine total match `LMS-015` KPI cards identically.
- **AC-c (role):** `ROLE_MEMBER` denied (`403`, `FR-017`).
- **Tasks:** `T-021-1` Stitch review (`0.5 h`), `T-021-2` TDD tests (`0.5 h`), `T-021-3` Report service/controller/view (`1.0 h`), `T-021-4` KPI consistency review (`0.5 h`), `T-021-5` Manual/Selenium verify & AI log (`0.5 h`).

---

## 5. Sprint 2 Retrospective Action Items (`ACT-S3-01`..`ACT-S3-05`)

| ID | Action Item | Owner | Target |
|---|---|---|---|
| **`ACT-S3-01`** | Implement `DEC-31` Option B3 (`ReservationStatus` 5 values, nullable `queue_position`, `open_member_book_key`, `Notification`, `EnumValuesTest` `18 -> 21`). Option A3 (`LostCompensation`) preserved as documented design for deferred `LMS-016`. | Ibrahim Temur | Phase 1 (`LMS-017`, `LMS-012`) |
| **`ACT-S3-02`** | Standardize fine KPI semantics via shared `FineSummaryService` across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, and `/me/account` (`REV-S2-002`). | Omer Faruk Kuş | Phase 2 (`LMS-011`, `LMS-015`, `LMS-021`) |
| **`ACT-S3-03`** | Pre-batch `Book.authors` in `OverdueFineService.ledger` (`N+1` fix) and add thread-safe `NaturalIdGenerator` before `RES-%04d` (`REV-S2-004`). | Ibrahim Temur / Omer Faruk Kuş | Phases 1 & 2 |
| **`ACT-S3-04`** | Capture unauthenticated `trello-start.png`, `trello-mid.png`, and `trello-end.png` snapshots (`~1920x1150@2x`, `--lang=en-US`, all 6 columns, `Done` scrolled to bottom). | Omer Faruk Kuş | Kickoff / Mid / Closure |
| **`ACT-S3-05`** | Verify Render live demo (`main`) after `v1.0` merge and record evidence in `PROJECT_STATE.md`. | Both (PO + SM) | **Closed (Done)** — `dep-dcrdtdrrjlhs73faps40` live & smoke-verified |

---

## 6. Definition of Done (`v1.0`)

- Strict TDD (`test:` red before `feat:`/`fix:` green) on every story and bug fix.
- `mvn.cmd test` green (pure Mockito unit tests + integration tests; ROI pyramid `Unit > Integration > System`).
- `mvn.cmd verify -Psystem` green (all Selenium WebDriver 4 happy/negative scenarios + 3 measurable NFR tests; supports `-Dselenium.headless=false`).
- `python -m unittest discover -s tools/data/tests` (`80/80` OK) & `python tools/agile/validate_backlog.py` (`OVERALL: PASS`).
- `git ls-files data/db` empty, `0` external CDN URLs (`NFR-004`), mandatory 3-line CSE305 headers, `© 2026` footers.
- Independent read-only `codex-review` (`REVIEW.md`) completed with all `Critical`, `High`, and `Medium` findings resolved.
- `HW05_MVP_Sprint3.pdf` PyMuPDF-verified (`0` leaks) + Codex visual QA approved.

---

## 7. Daily Sprint 3 Burndown Log

| Day | Date | Weekday | Ideal | Actual | Closed Story | Notes |
|---:|---|---|---:|---:|---|---|
| 0 | `2026-12-29` | Tue | `24.0` | `24.0` | — | Sprint 3 kickoff baseline (`4` Commit + `2` Stretch = `24 pts`). |
| 1 | `2026-12-30` | Wed | `22.3` | `24.0` | — | `HW04` submission window buffer & Sprint 3 planning prep. |
| 2 | `2026-12-31` | Thu | `20.6` | `24.0` | — | Kickoff, `trello-start.png`, HW01–HW04 doc fixes, `DEC-34`. |
| 3 | `2027-01-01` | Fri | `18.9` | `13.0` | `LMS-017`, `LMS-012` | Phase 1 merged (`acb2955`, `11 pts`, Ibrahim; `274/274` Maven tests). |
| 4 | `2027-01-02` | Sat | `17.1` | `10.0` | `LMS-011` | Phase 2 merged (`c908308`, `3 pts`, Omer; `ACT-S3-02` / `ACT-S3-03`; `288/288` tests). |
| 5 | `2027-01-03` | Sun | `15.4` | `10.0` | — | Midpoint `trello-mid.png` (`f406599`, `14/24 pts` = `58.3%`). |
| 6 | `2027-01-04` | Mon | `13.7` | `5.0` | `LMS-014` | Phase 3 merged (`326b496`, `5 pts`, Omer; `12/12` renewal tests). |
| 7 | `2027-01-05` | Tue | `12.0` | `0.0` | `LMS-015`, `LMS-021` | Phase 3 merged (`109e2b5`, `5 pts`, Omer; **`24/24 pts` closed**, `19` cards in `Done`). |
| 8 | `2027-01-06` | Wed | `10.3` | `0.0` | — | Phase 4: `200` pure Mockito/boundary unit tests (`269` pure unit total). |
| 9 | `2027-01-07` | Thu | `8.6` | `0.0` | — | Phase 4 merged (`fd9beba`): `27/27` Selenium WebDriver 4 + NFR (`533/533` total; `make_sprint3_charts.py` @ `f8847f4`). |
| 10 | `2027-01-08` | Fri | `6.9` | `0.0` | — | Step 6 complete: `docs/05-testing/`, `v1.0` Domain/SSD/DCD, charts, `trello-end.png`, UI screenshots, `USER_MANUAL.md`, `DEMO_SCRIPT.md`. |
| 11 | `2027-01-09` | Sat | `5.1` | `0.0` | — | Step 7 complete: Independent Codex `gpt-6.3-astra` `REVIEW.md`, strict TDD fixes (`80d06ba` / `07d196e`, `539/539` tests), and `RETROSPECTIVE.md`. |
| 12 | `2027-01-10` | Sun | `3.4` | `0.0` | — | Step 8 complete: `HW05_MVP_Sprint3.pdf` (PyMuPDF + Codex Visual QA PASS), `v1.0` tag, ZIP, GitHub Release & Render verify. |
| 13 | `2027-01-11` | Mon | `1.7` | `0.0` | — | Release buffer ahead of ADUZEM submission deadline. |
| 14 | `2027-01-12` | Tue | `0.0` | — | — | Official HW05 due date (`23:59`). |
