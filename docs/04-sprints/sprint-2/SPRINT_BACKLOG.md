<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 2 backlog, post-Sprint-1 refinement log, velocity justification, verbatim acceptance criteria, 26 assigned tasks, PO-calibrated hours, ACT-S2 mapping, daily burndown log, and Definition of Done for HW04 Option B.
-->
# Sprint 2 Backlog — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW04 — Option B: Agile Process (Sprint #2)**
- **Official HW04 Due Date:** **`2026-12-29 23:59`** *(extended from `2026-12-22`; Sprint 2 window: `2026-12-15` – `2026-12-29`; active execution window: `2026-12-20` – `2026-12-29`)*
- **Product Owner (PO):** Ibrahim Temur (`231805033`) · **Scrum Master (SM):** Omer Faruk Kuş (`231805026`)
- **Public Trello Board:** [https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board)
- **Frozen Baseline Artifacts:** [`USER_STORIES.md`](../../02-inception/USER_STORIES.md), [`PRODUCT_BACKLOG.md`](../../02-inception/PRODUCT_BACKLOG.md), [`SPRINT_PLAN.md`](../../02-inception/SPRINT_PLAN.md), [`TASKS.md`](../../02-inception/TASKS.md), [`BUSINESS_RULES.md`](../../02-inception/BUSINESS_RULES.md), [`UI_GUIDE.md`](../../03-design/ui/UI_GUIDE.md), [`SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md), and `data/seed/*.json` (Seed v2)

> [!NOTE]
> **Frozen Inception Baseline & Governance (`DEC-24`).** All files under `docs/02-inception/*` (including `PRODUCT_BACKLOG.md`) remain strictly frozen from HW02 to preserve byte-exact reconciliation checked by `tools/agile/validate_backlog.py` and `tools/agile/make_reconciliation.py`. Accordingly, the **Post-Sprint-1 Backlog Refinement Log**, Sprint 2 **Owner/Reviewer** assignments, **PO-calibrated human-hour estimates (`ACT-S2-06`)**, **Daily Burndown Log**, and story **Status** tracking live in this file and on the Trello board without modifying `PRODUCT_BACKLOG.md`.

---

## 1. Sprint Goal & Runnable Demo Scenario

**Sprint Goal (Option B):** Deliver the complete, rule-enforced Library Management System circulation core integrated with Sprint 1's catalog, Seed v2, and RBAC foundation—enabling librarians to manage synthetic members, process desk checkouts and returns, compute deterministic uncapped overdue fines, and inspect member circulation profiles, while giving members a private self-service account view—backed by full TDD JUnit 5 coverage, Sprint 1 review carry-over hardening (`ACT-S2-01`..`ACT-S2-03`), and HW04 UML diagrams.

### End-to-End Sprint 2 Demo Scenario
A reviewer can verify the complete Sprint 2 increment offline from a clean database directory by running `.\mvnw.cmd spring-boot:run` (Windows) or `./mvnw spring-boot:run` (Linux):
1. **Member Registration, Update & Live Suspension (`LMS-006`, `ACT-S2-01`, `ACT-S2-02`):** Sign in as `syn-lib-0001` (`ROLE_LIBRARIAN`), navigate to `/admin/members` via the sidebar (or mobile drawer `< 1024px`), register a new synthetic member (e.g., `SYN-STU-0099` with `@synthetic.lms.local` email, initial `ACTIVE` status, BCrypt demo password from `DemoAuthProperties.passwordFor(memberType)`), reject duplicate `memberId` / non-synthetic email inputs with inline errors, edit profile details while keeping `memberId` immutable, suspend the member, and verify that an already-logged-in session for that member is **immediately blocked (`403`)** on circulation endpoints while still able to view `/me/account` read-only (`BR-011`). Reactivate the member before checkout.
2. **Desk Checkout Rule Enforcement (`LMS-007`):** Attempt checkout at `/desk/checkout` for (a) a `SUSPENDED` member, (b) a member at quota (`3` `STUDENT` / `7` `ACADEMIC_STAFF`), (c) a member with overdue loans or `UNPAID` fines, (d) a title inside the 30-day post-renewal cooldown (`BR-006`), and (e) a `referenceOnly` book (`BR-014`)—verifying all are rejected atomically. Complete a valid checkout (`ACTIVE` loan, `dueDate = checkoutDate + 30`, copy `LOANED`).
3. **Deterministic Overdue/Fine Engine & Desk Return (`LMS-009`, `LMS-010`):** Verify `FineCalculator` produces `0` fine at `endDate == dueDate`, `0.25 TRY` at `+1` day, and `500.00 TRY` at `+2,000` days (no cap, `BR-008`/`BR-009`), using `lostReportedOn` / `returnDate` / today as end date (`BR-007`/`BR-015`). Return a copy at `/desk/return`, closing the loan as `RETURNED`, restoring the copy to `AVAILABLE` only (hold promotion deferred to Sprint 3 `LMS-017`), and creating one `UNPAID` fine if overdue.
4. **Member Self-Service & Librarian Inspection (`LMS-013`):** Sign in as a `ROLE_MEMBER` (`SYN-STU-0001`) and open `/me/account` to review active loans (`OVERDUE` badge where applicable), closed loan history (`RETURNED`/`LOST`), active 30-day cooldowns, and fines with total unpaid amount. Verify cross-member privacy (member A cannot access member B's view). Sign in as `syn-lib-0001` to inspect the member's circulation profile (`memberType`, quota `7/3/3`, loans, blocks, cooldowns).

---

## 2. Post-Sprint-1 Backlog Refinement Log

Recorded on `2026-12-20` during Sprint 2 Kickoff (kept inside `SPRINT_BACKLOG.md` per `DEC-24` so frozen `docs/02-inception/PRODUCT_BACKLOG.md` and `make_reconciliation.py` remain byte-exact):

| Refinement Item | Source / Reference | Outcome & Impact on Sprint 2 / Sprint 3 |
|---|---|---|
| **Sprint 1 Unfinished Stories** | [`sprint-1/RETROSPECTIVE.md`](../sprint-1/RETROSPECTIVE.md) §1.2 | **`0` unfinished stories carried over.** All `6/6` Sprint 1 Must stories (`LMS-001`..`LMS-005`, `LMS-008`; `26/26 pts`, `7.5 h` actual vs. `28.5 h` planned) reached `Done` and merged into `develop`. |
| **Design Spike Impact (`LMS-008`)** | [`SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md), `DEC-31` | Sprint 2 stories require **no re-estimate** from `LMS-008`. For **Sprint 3**: `LMS-016` (`8 pts`, `5.5 h`) and `LMS-012` (`3 pts`, `3.5 h`) are unchanged; **`LMS-017` (`8 pts`, `8.5 h`)** carries a **`+0.5 h` scope watch item** absorbed inside `8.5 h` (`Notification` entity, `open_member_book_key` uniqueness key, and updating `EnumValuesTest` from `18` to `21` enum constants when `ReservationStatus` adds terminal values). |
| **Sprint 1 Review Carry-Overs (`REV-S1-003`, `004`, `007`)** | [`sprint-1/REVIEW.md`](../sprint-1/REVIEW.md) §6, `RETROSPECTIVE.md` §4 | Integrated into Sprint 2 execution: `REV-S1-003` (`ACT-S2-01`) → `LMS-006` + `LMS-007`; `REV-S1-004` (`ACT-S2-02`) → `LMS-006` (working `/admin/members` route + separate `T-006-6` offline `< 1024px` mobile sidebar drawer) + Sprint 2 desk routes; `REV-S1-007` (`ACT-S2-03`) → `LMS-007`/`LMS-013` UI polish (`error.html`). |
| **Process & QA Carry-Overs (`ACT-S2-05`, `06`)** | `RETROSPECTIVE.md` §4 | `ACT-S2-05`: Public Trello visibility check + `trello-start.png` captured on `2026-12-20` before moving any card to `In Progress`; `trello-mid.png` and `trello-end.png` scheduled. `ACT-S2-06`: PO-calibrated working-hour column (`classic × 0.25 = 11.5 h`) added alongside frozen `24.5 h` planned hours; pre-HW04 cross-model audit retained. |
| **Schedule Adjustment** | Official HW04 brief (`2026-12-20`) | HW04 submission extended from `2026-12-22` to **`2026-12-29 23:59`** (Sprint 2 window: `2026-12-15` – `2026-12-29`; active execution: `2026-12-20` – `2026-12-29`). Updated in `AGENTS.md` §8 and `COURSE_SYLLABUS_AND_SCHEDULE.md` §5; frozen HW02 files untouched. |

---

## 3. Selected Stories, Ownership, Velocity Justification & Verbatim Acceptance Criteria

All `5` Sprint 2 Must stories (**`22 pts`**, `46.0` classic h, `24.5` frozen planned human h, **`11.5` PO-calibrated h**, `13` agent sessions) are **`Done`** on Trello (`Sprint 2 (Dec 15–29)`) and merged into `develop` (**`6.0 h`** actual human effort).

| ID | Title | MoSCoW | Pts | Classic h | Planned Human h | PO Calibrated h | Agent Sessions | Owner | Reviewer | Status | Depends on | Stitch UI Reference | Per-Story Branch (from `develop`) |
|---|---|---|---:|---:|---:|---:|---:|---|---|---|---|---|---|
| `LMS-006` | Member registration, profile update and suspension | Must | 3 | 6.0 | 3.5 | 1.5 | 2 | Ibrahim Temur | Omer Faruk Kuş | `Done` *(1.0 h actual)* | `LMS-003` | [member-list](../../03-design/ui/sprint-2/LMS-006-member-list.html) · [member-form-suspension](../../03-design/ui/sprint-2/LMS-006-member-form-suspension.html) | `feat/lms-006-member-management` |
| `LMS-007` | Checkout with eligibility, cooldown and referenceOnly enforcement | Must | 8 | 18.0 | 9.0 | 4.5 | 4 | Ibrahim Temur | Omer Faruk Kuş | `Done` *(1.5 h actual)* | `LMS-005`, `LMS-006` | [desk-checkout](../../03-design/ui/sprint-2/LMS-007-desk-checkout.html) | `feature/lms-007-checkout` |
| `LMS-009` | Overdue detection and uncapped fine calculation | Must | 3 | 6.0 | 3.5 | 1.5 | 2 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(`1.0 h` actual)* | `LMS-001` | [overdue-fines](../../03-design/ui/sprint-2/LMS-009-overdue-fines.html) *(ref; core `FineCalculator`)* | `feature/lms-009-overdue-fines` |
| `LMS-010` | Return of a copy (copy to AVAILABLE only) | Must | 3 | 6.0 | 3.5 | 1.5 | 2 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(`1.0 h` actual)* | `LMS-007`, `LMS-009` | [desk-return](../../03-design/ui/sprint-2/LMS-010-desk-return.html) | `feature/lms-010-return` |
| `LMS-013` | Member self-service portal and librarian member inspection | Must | 5 | 10.0 | 5.0 | 2.5 | 3 | Omer Faruk Kuş | Ibrahim Temur | `Done` *(`1.5 h` actual)* | `LMS-007`, `LMS-009`, `LMS-010` | [my-account](../../03-design/ui/sprint-2/LMS-013-my-account.html) · [librarian-member-inspection](../../03-design/ui/sprint-2/LMS-013-librarian-member-inspection.html) | `feature/lms-013-self-service` |
| **Total** | **`5` Sprint 2 Must Stories** | **Must** | **`22`** | **`46.0`** | **`24.5`** | **`11.5`** | **`13`** | **`11 pts` Ibrahim / `11 pts` Omer** | **Cross-reviewed** | **`5` `Done` (`6.0 h` actual) / `0` remaining** | — | **`7` Sprint 2 screens** | **All merged to `develop`** |

### Velocity Justification (Using Sprint 1 Delivered Velocity)
- **Sprint 1 Measured Velocity:** Committed `26` story points (`6` Must stories) → Delivered **`26` story points (`100%`)**, **`0` deferred**, in **`7.5 h` actual human effort** vs. `28.5 h` planned (`-73.7%` variance; **`RISK-H01` ratio = `7.5 / 52.0 = 0.144`**, well below the `0.45` re-plan trigger in `SPRINT_PLAN.md` §3).
- **Sprint 2 Commitment vs. Velocity:** Selecting **`22` story points** across `5` Must stories equals **`84.6%` of Sprint 1's delivered velocity (`22 / 26`)**. Committing `4 pts` below Sprint 1 velocity is deliberate:
  1. **`LMS-007` (`8 pts`) is rule-dense:** enforces quota (`7/3/3`), overdue/fine blocks, 30-day post-renewal cooldown, `referenceOnly` rejection, `AVAILABLE` copy check, and atomic loan creation (`BR-002`, `BR-003`, `BR-006`, `BR-011`, `BR-013`, `BR-014`, `BR-016`, `BR-017`).
  2. **Carry-over & HW04 artifact overhead:** Sprint 2 includes `ACT-S2-01` (`MemberCirculationGuard` live check + fail-closed), `ACT-S2-02` (offline `< 1024px` mobile sidebar drawer), `ACT-S2-03` (offline error shell), Sprint 2 SSDs (`5` stories), updated Sprint 1+2 Increment DCD, Burndown Chart, pre-HW04 cross-model `REVIEW.md`, and `RETROSPECTIVE.md`.
  3. **Shock-Absorber Rule (`SPRINT_PLAN.md`):** If any Must story overruns, the overrun is absorbed from the bottom of the Sprint 3 Should commitment list—never by cutting the reserve buffer or skipping TDD/review gates.

### Verbatim Acceptance Criteria (from `docs/02-inception/USER_STORIES.md`)

#### `LMS-006` — Member registration, profile update and suspension (`3 pts`, `3.5 h` planned / `1.5 h` calibrated · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian, **I want** to register synthetic members, edit them, and suspend or reactivate them, **so that** only eligible members borrow.
- **AC-a (register):** *Given* a librarian, *when* a member with a unique `memberId` (`SYN-STU-`, `SYN-STF-`, or `SYN-ADM-` pattern) and a `memberType` is saved, *then* the member is `ACTIVE` with the quota of the type (`7/3/3`) (`FR-006`).
- **AC-b (validation):** *Given* a duplicate `memberId` or a non-synthetic e-mail domain, *when* saved, *then* it is rejected (`BR-018`).
- **AC-c (update):** *Given* an existing member, *when* the profile is edited, *then* changes are stored and `memberId` is immutable (`FR-007`).
- **AC-d (suspend):** *Given* an `ACTIVE` member, *when* a librarian suspends the member, *then* status is `SUSPENDED` and borrowing, renewing, and reserving are blocked (`BR-011`); reactivation restores `ACTIVE`.

> **PO Kickoff Decisions (`LMS-006`, `2026-12-20`):**
> 1. **Initial password:** Use `DemoAuthProperties.passwordFor(memberType)` (aligned with Seed v2 BCrypt `AccountCredential` creation) and display the synthetic initial-password hint clearly in the form help text and post-create flash message.
> 2. **`memberId` input:** Entered manually by the librarian with strict `^SYN-(STU|STF|ADM)-\d{4}$` validation and prefix-to-`memberType` consistency (`STU`↔`STUDENT`, `STF`↔`ACADEMIC_STAFF`, `ADM`↔`ADMINISTRATIVE_STAFF`); include format examples in the form.
> 3. **Reactivation scope:** Librarian-only; do **not** block reactivation on unpaid fines in `LMS-006` (fine settlement & unblocking belong to Sprint 3 `LMS-011`).
> 4. **Suspension effect on existing records:** Existing active loans and reservations remain intact; suspension only blocks new circulation actions (`BR-011`).
> 5. **Session handling (`ACT-S2-01`):** Do **not** add `SessionRegistry` forced logout (`SUSPENDED` members must still view `/me/account` read-only per `BR-011`). Enforce fail-closed (`AuthorizationDecision(false)`) and live `MemberRepository` status lookup inside `MemberCirculationGuard`.

#### `LMS-007` — Checkout with eligibility, cooldown and referenceOnly enforcement (`8 pts`, `9.0 h` planned / `4.5 h` calibrated · Owner: Ibrahim Temur · Reviewer: Omer Faruk Kuş)
**As a** librarian, **I want** to check out a copy to a member at the desk with all rules enforced, **so that** every loan is valid and traceable.
- **AC-a (member and ID):** *Given* the librarian enters the borrower's own `memberId` (personal ID card), *when* the member is `ACTIVE`, *then* checkout may continue; a `SUSPENDED` member is rejected (`FR-009`, `BR-016`).
- **AC-b (quota):** *Given* a `STUDENT` with `3` active loans, *when* a fourth is attempted, *then* it is rejected; *and given* an `ACADEMIC_STAFF` with `6` loans, *then* the seventh succeeds and the eighth is rejected (`BR-002`, boundary tests `3` and `7`).
- **AC-c (blocks):** *Given* a member with an overdue active loan or an `UNPAID` fine, *when* checkout is attempted, *then* it is rejected (`BR-011`).
- **AC-d (cooldown):** *Given* a returned loan of the same member and `isbn13` with `renewalCount >= 1` and `returnDate` less than 30 days ago, *when* checkout of that title is attempted, *then* it is rejected with the first allowed date; on day 30 after `returnDate` it succeeds (`FR-013`, `BR-006`; the cooldown applies to borrowing only).
- **AC-e (referenceOnly):** *Given* a book with `referenceOnly = true`, *when* checkout is attempted, *then* it is rejected with "reference work, not for loan" (`FR-010`, `BR-014`).
- **AC-f (copy state):** *Given* a copy that is not `AVAILABLE`, *when* checkout is attempted, *then* it is rejected; a `RESERVED` copy may only be taken by the reservation owner once `LMS-017` exists (`BR-013`, `BR-017`).
- **AC-g (execution):** *Given* all checks pass, *when* confirmed, *then* one transaction creates an `ACTIVE` loan with `dueDate = checkoutDate + 30 days` and sets the copy `LOANED`; on any failure nothing is persisted (`FR-011`, `BR-003`, `NFR-003`).

#### `LMS-009` — Overdue detection and uncapped fine calculation (`3 pts`, `3.5 h` planned / `1.5 h` calibrated · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** librarian, **I want** deterministic overdue days and a fine of `0.25 TRY` per day with no cap, **so that** every fine is reproducible and correct.
- **AC-a (no grace):** *Given* `endDate == dueDate`, *then* `overdueDays = 0` and no fine is due (`BR-007`).
- **AC-b (one day):** *Given* `endDate = dueDate + 1`, *then* `overdueDays = 1` and `amount = 0.25 TRY`.
- **AC-c (no cap):** *Given* `overdueDays = 2000`, *then* `amount = 500.00 TRY` (no `250.00 TRY` ceiling, `BR-008`, `BR-009`).
- **AC-d (end date):** *Given* a loan with `lostReportedOn`, *then* `endDate = lostReportedOn`; else `returnDate` if returned, else the current date (`BR-007`, `BR-015`).
- **AC-e (one fine per loan):** *Given* a loan already has a fine, *when* recalculated, *then* the existing `UNPAID` record is updated, never duplicated (`BR-010`).

#### `LMS-010` — Return of a copy (copy to AVAILABLE only) (`3 pts`, `3.5 h` planned / `1.5 h` calibrated · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** librarian, **I want** to scan a returned copy and close its loan, **so that** the copy is available again and any overdue fine is created.
- **AC-a (close loan):** *Given* a copy with one `ACTIVE` loan, *when* its barcode is scanned, *then* the loan gets `returnDate = today`, status `RETURNED`, and the copy becomes `AVAILABLE` (`FR-012`, `BR-017`).
- **AC-b (no active loan):** *Given* a copy without an `ACTIVE` loan, *when* scanned, *then* a clear error is shown and nothing changes.
- **AC-c (on time):** *Given* `returnDate == dueDate`, *when* returned, *then* no fine is created (`BR-007`, zero grace period, `0` overdue days).
- **AC-d (late):** *Given* `returnDate` is 1 day after `dueDate`, *when* returned, *then* one `UNPAID` fine of `0.25 TRY` is created through the `LMS-009` calculator (`BR-008`).
- **AC-e (atomic):** *Given* any failure during return, *then* loan, copy, and fine remain unchanged (`NFR-003`).

#### `LMS-013` — Member self-service portal and librarian member inspection (`5 pts`, `5.0 h` planned / `2.5 h` calibrated · Owner: Omer Faruk Kuş · Reviewer: Ibrahim Temur)
**As a** member, **I want** a personal page with my loans, history, cooldowns, and fines, **so that** I know my due dates and what I owe without asking the desk.
- **AC-a (active loans):** *Given* a logged-in member with active loans, *when* the self-service page opens, *then* it lists only that member's `ACTIVE` loans with `dueDate` and `OVERDUE` badge when `endDate > dueDate` (`BR-007`).
- **AC-b (history):** *Given* the member has returned loans, *when* the history section is opened, *then* closed loans (`RETURNED`, `LOST`) appear newest first.
- **AC-c (cooldowns):** *Given* a returned loan with `renewalCount >= 1` within 30 days of `returnDate`, *when* the page opens, *then* the book title and the first re-borrow date are shown (`BR-006`).
- **AC-d (fines):** *Given* the member has `UNPAID`, `PAID`, or `WAIVED` fines, *when* the page opens, *then* each fine shows amount and status and the total unpaid amount is displayed (`BR-010`).
- **AC-e (privacy):** *Given* member A is logged in, *when* A requests the page of member B, *then* access is denied.
- **AC-f (librarian view):** *Given* a librarian, *when* a member's circulation profile is opened, *then* it shows `memberType`, maximum quota (`7/3/3`), current loans, blocks, and cooldowns (`FR-008`, `BR-002`).

---

## 4. Implementation Order & Branching Strategy

```text
LMS-006 (Ibrahim, 3.5 h / 1.5 h cal.) [includes ACT-S2-01 + T-006-6 drawer]
  └──► LMS-007 (Ibrahim, 9.0 h / 4.5 h cal.)
         │
LMS-009 (Omer, 3.5 h / 1.5 h cal. — parallel; depends only on LMS-001)
         │
         ▼ (both LMS-007 and LMS-009 done)
       LMS-010 (Omer, 3.5 h / 1.5 h cal.)
         └──► LMS-013 (Omer, 5.0 h / 2.5 h cal.)
```

- Every story branch is created from `develop` (`git checkout -b <branch> develop`) after explicit merge approval of the preceding dependency.
- Strict **TDD first**: failing tests (`test:` commit + push) before minimal implementation (`feat:`/`fix:` commit + push).
- Shared computer rule: run `.\tools\set-author.ps1 ibrahim` or `omer` before every commit (`--local` only).
- Never touch `main` or git tags without explicit approval; never merge feature/docs branches into `develop` without approval; push to `origin` after every commit.

---

## 5. Technical Tasks, Team Assignments & PO Hour Calibration (`ACT-S2-06`)

All `26` frozen tasks below match [`docs/02-inception/TASKS.md`](../../02-inception/TASKS.md) verbatim (total `24.5` planned human h).

| Task | Story | Task description | Type | Planned human h | Assignee | Status | Actual h |
|---|---|---|---|---:|---|---|---:|
| `T-006-1` | `LMS-006` | Stitch member form | Stitch design | 0.5 | Ibrahim Temur | `Done` *(prototype verified)* | 0.1 |
| `T-006-2` | `LMS-006` | Write member tests first | TDD tests | 1.0 | Ibrahim Temur | `Done` *(`40b8c3e`)* | 0.2 |
| `T-006-3` | `LMS-006` | Steer agent: member CRUD and suspension | Implementation (steer agent) | 1.0 | Ibrahim Temur | `Done` *(`b338a5b`, `f0b4077`)* | 0.3 |
| `T-006-4` | `LMS-006` | Manual test | Manual test | 0.5 | Omer Faruk Kuş | `Done` *(`/browser` smoke test & joint review verified)* | 0.1 |
| `T-006-5` | `LMS-006` | Update AI log | Docs and AI log | 0.5 | Ibrahim Temur | `Done` *(approved)* | 0.1 |
| `T-007-1` | `LMS-007` | Stitch checkout desk screen | Stitch design | 1.0 | Ibrahim Temur | `Done` *(prototype verified)* | 0.1 |
| `T-007-2` | `LMS-007` | Write quota, cooldown, referenceOnly boundary tests first | TDD tests | 2.5 | Ibrahim Temur | `Done` *(`2dda99b`)* | 0.4 |
| `T-007-3` | `LMS-007` | Steer agent: checkout service and controller | Implementation (steer agent) | 2.5 | Ibrahim Temur | `Done` *(`2f6876b`)* | 0.5 |
| `T-007-4` | `LMS-007` | Review rule enforcement | Review | 1.5 | Omer Faruk Kuş | `Done` *(joint review approved)* | 0.2 |
| `T-007-5` | `LMS-007` | Manual desk test | Manual test | 1.0 | Omer Faruk Kuş | `Done` *(`/browser` smoke test on in-memory H2 passed)* | 0.2 |
| `T-007-6` | `LMS-007` | Update AI log | Docs and AI log | 0.5 | Ibrahim Temur | `Done` *(approved)* | 0.1 |
| `T-009-1` | `LMS-009` | Write fine boundary tests first (0, 1, 2000 days) | TDD tests | 1.5 | Omer Faruk Kuş | `Done` *(`c3c7784`)* | 0.3 |
| `T-009-2` | `LMS-009` | Steer agent: FineCalculator | Implementation (steer agent) | 0.5 | Omer Faruk Kuş | `Done` *(`8000598`)* | 0.3 |
| `T-009-3` | `LMS-009` | Review arithmetic and end-date rules | Review | 1.0 | Ibrahim Temur | `Done` *(`214/214` JUnit + smoke passed)* | 0.3 |
| `T-009-4` | `LMS-009` | Update AI log | Docs and AI log | 0.5 | Omer Faruk Kuş | `Done` *(approved)* | 0.1 |
| `T-010-1` | `LMS-010` | Stitch return screen | Stitch design | 0.5 | Omer Faruk Kuş | `Done` *(prototype ready)* | 0.1 |
| `T-010-2` | `LMS-010` | Write return tests first | TDD tests | 1.0 | Omer Faruk Kuş | `Done` *(`7f2118f`)* | 0.3 |
| `T-010-3` | `LMS-010` | Steer agent: return service | Implementation (steer agent) | 1.0 | Omer Faruk Kuş | `Done` *(`b657d61`)* | 0.3 |
| `T-010-4` | `LMS-010` | Manual test | Manual test | 0.5 | Ibrahim Temur | `Done` *(`241/241` JUnit + `/browser` smoke passed)* | 0.2 |
| `T-010-5` | `LMS-010` | Update AI log | Docs and AI log | 0.5 | Omer Faruk Kuş | `Done` *(approved)* | 0.1 |
| `T-013-1` | `LMS-013` | Stitch self-service screen | Stitch design | 0.5 | Omer Faruk Kuş | `Done` *(prototype verified)* | 0.1 |
| `T-013-2` | `LMS-013` | Write self-service tests first | TDD tests | 1.0 | Omer Faruk Kuş | `Done` *(`8ea8e62`, `e6a0034`)* | 0.3 |
| `T-013-3` | `LMS-013` | Steer agent: portal and librarian view | Implementation (steer agent) | 1.5 | Omer Faruk Kuş | `Done` *(`be01287`, `bd08c05`, `f4cd0da`, `59730b2`)* | 0.5 |
| `T-013-4` | `LMS-013` | Review privacy (member A cannot see member B) | Review | 1.0 | Ibrahim Temur | `Done` *(joint review & IDOR/RBAC approved)* | 0.3 |
| `T-013-5` | `LMS-013` | Manual test | Manual test | 0.5 | Ibrahim Temur | `Done` *(`264/264` JUnit + `/browser` smoke passed)* | 0.2 |
| `T-013-6` | `LMS-013` | Update AI log | Docs and AI log | 0.5 | Omer Faruk Kuş | `Done` *(approved)* | 0.1 |

**Additional Carry-Over Task (Outside Frozen HW02 `26`-Task Baseline):**
| Task | Story / Action | Task description | Type | Calibrated h | Assignee | Status | Actual h |
|---|---|---|---|---:|---|---|---:|
| `T-006-6` | `LMS-006` / `ACT-S2-02` | Implement offline `< 1024px` mobile sidebar drawer toggle (`UI_GUIDE.md` §5, zero external CDNs, separate `feat:` commit) | Implementation (carry-over) | 0.5 | Ibrahim Temur | `Done` *(`1d75d33`)* | 0.2 |

### Workload Balance Summary (`26` Frozen Tasks)
| Team Member | Owned Stories | Story Pts / Planned h / Calibrated h | Assigned Frozen Tasks | Frozen Task Hours | Extra Carry-Over |
|---|---|---:|---|---:|---|
| **Ibrahim Temur** (`231805033`, PO) | `LMS-006`, `LMS-007` | `11 pts` / `12.5 h` / `6.0 h` | `12` tasks | `12.5 h` | `T-006-6` (`0.5 h` cal.) |
| **Omer Faruk Kuş** (`231805026`, SM) | `LMS-009`, `LMS-010`, `LMS-013` | `11 pts` / `12.0 h` / `5.5 h` | `14` tasks | `12.0 h` | SM ceremonies & Trello hygiene |
| **Total** | **`5` Must Stories** | **`22 pts` / `24.5 h` / `11.5 h`** | **`26` tasks** | **`24.5 h`** | **Balanced `12.5 h` vs `12.0 h`** |

### PO Human-Hour Calibration & Capacity Check (`ACT-S2-06`)
Because Sprint 1 achieved `actual / classic = 7.5 / 52.0 = 0.144`, the PO adopted a parallel scheduling calibration formula of **`calibrated h = classic h × 0.25`** (~`1.7×` safety margin over Sprint 1's observed ratio to absorb rule-dense `LMS-007`, carry-over hardening, and HW04 UML work) without altering frozen HW02 estimates:

| Story | Classic h | Frozen Planned h | PO Calibrated h (`classic × 0.25`) |
|---|---:|---:|---:|
| `LMS-006` | `6.0` | `3.5` | `1.5` |
| `LMS-007` | `18.0` | `9.0` | `4.5` |
| `LMS-009` | `6.0` | `3.5` | `1.5` |
| `LMS-010` | `6.0` | `3.5` | `1.5` |
| `LMS-013` | `10.0` | `5.0` | `2.5` |
| **Total** | **`46.0`** | **`24.5`** | **`11.5`** *(+`0.5` `T-006-6` = `12.0 h`)* |

| Capacity Basis | Gross h | Ceremonies | HW04 Docs / UML / Pkg | Reserve Buffer | Net for Stories | Commitment | Variance |
|---|---:|---:|---:|---:|---:|---:|---|
| **Frozen HW02 Baseline** (`SPRINT_PLAN.md`, `Dec 09–22`, `10%` buffer) | `32.0` | `-4.0` | `-4.0` | `-3.2` | **`20.8`** | `24.5` (frozen) | `+3.7 h` (over; tracked in `RISK-H01`) |
| **Active Execution Window** (`2026-12-20` – `2026-12-29`: `7` weekdays × `2.0 h` + `3` weekend days × `4.0 h` = `26.0 h`/student, `15%` buffer) | `52.0` | `-6.0` | `-6.0` | `-7.8` | **`32.2`** | `24.5` (frozen) / **`11.5`** (cal.) | **`-7.7 h` (slack)** vs. frozen / **`-20.7 h` (slack)** vs. cal. |

---

## 6. Sprint 1 Retrospective Action Mapping (`ACT-S2-01`..`ACT-S2-06`)

| ID | Source | Action Item | Owner | Target Story / Milestone | Verification Criteria |
|---|---|---|---|---|---|
| `ACT-S2-01` | `REV-S1-003` | Make `MemberCirculationGuard` fail-closed (`AuthorizationDecision(false)`) for non-`LmsUserPrincipal` and enforce live `MemberRepository` status check (no forced logout per `BR-011`). | Ibrahim Temur | Sprint 2 (`LMS-006`, `LMS-007`) | **Done (`LMS-006` + `LMS-007`):** `MemberCirculationGuardLiveStatusTest` + `/browser` verified fail-closed & live mid-session `403` while `/me/account` stays readable (`b338a5b`); `CheckoutService` reuses live `MemberCirculationGuard.canBorrow` (`2f6876b`, verified by `CheckoutServiceTest` & `/browser`). |
| `ACT-S2-02` | `REV-S1-004` | Wire working `/admin/members` route + fix stale sidebar label (`LMS-006`), implement offline `< 1024px` mobile sidebar drawer (`T-006-6`), and wire Sprint 2 desk routes (`/desk/checkout`, `/desk/return`, `/desk/fines`). | Ibrahim Temur / Omer Faruk Kuş | Sprint 2 (`LMS-006`, `LMS-007`, `LMS-010`) | **Done (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010` merged):** `/admin/members`, `Add Book` label cleanup, `T-006-6` offline `390px` mobile drawer (`1d75d33`, `0` CDNs), `/desk/checkout` (`2f6876b`), `/desk/fines` (`8000598`), and `/desk/return` (`b657d61`) all verified and merged into `develop`. |
| `ACT-S2-03` | `REV-S1-007` | Add offline Thymeleaf error shell (`templates/error.html` or `error/{403,404}.html`) matching `layout/base.html` and `lms.css`. | Ibrahim Temur / Omer Faruk Kuş | Sprint 2 UI Polish (`LMS-013`) | **Done (`LMS-013` merged into `develop` — `bd08c05`, `f4cd0da`, `59730b2`):** offline `templates/error.html` (`server.error.include-stacktrace=never`, `include-message=never`, `whitelabel.enabled=false`; verified `403`, `404`, and anonymous `/error` in `CustomErrorPageTest` + `/browser`), `390px` mobile `navbar` overflow fix (`.brand-title` & `.identity-pill` hidden `< 640px`; `39.43px` gap between `Dashboard` and `Logout`, `0` horizontal scroll, `0` CDNs), and footer copyright year updated to `© 2026`. |
| `ACT-S2-04` | `LMS-008` (`DEC-31`) | Apply Option A3 (`LostCompensation` + `CompensationStatus`), Option B3 (extended `ReservationStatus` + `Notification` + `open_member_book_key`), and update `EnumValuesTest` (`18 -> 21`). | Omer Faruk Kuş / Ibrahim Temur | **Sprint 3 carry-forward** (`LMS-016`, `LMS-017`, `LMS-012`) | Tracked as deferred to Sprint 3; `RETROSPECTIVE.md` will confirm no premature schema drift occurred in Sprint 2. |
| `ACT-S2-05` | Sprint 1 Trello Process | Audit Trello Free-plan public visibility and capture `trello-start.png` **before** moving the first Sprint 2 card to `In Progress`, then `trello-mid.png` and `trello-end.png`. | Omer Faruk Kuş / Ibrahim Temur | `2026-12-20` kickoff, midpoint & `2026-12-24` close | **Done (`3/3` snapshots):** `trello-start.png` (`164,589` B, SHA-256 `E763B9AD...`), `trello-mid.png` (`3560x3100`, `720,695` B, SHA-256 `01CE4297...`), and `trello-end.png` (`3840x2300`, `503,193` B, SHA-256 `6CB66CEB...`, `Done` scrolled to bottom showing `LMS-006`..`LMS-013`, `TRELLO_BOARD.md` §8–§10). |
| `ACT-S2-06` | `RISK-H01` Calibration & QA | Record PO-calibrated schedule (`0.25 × classic = 11.5 h`) without mutating frozen HW02 files, enforce input-length/state boundary checks in initial story TDD, and retain pre-HW04 cross-model read-only audit (`REVIEW.md`). | Both (PO + SM) | Sprint 2 Planning & Pre-HW04 Review | **Done (`2026-12-24`):** Calibrated `11.5 h` schedule recorded (`RISK-H01 = 0.130`; cumulative `0.138`); cross-model `REVIEW.md` merged (`60683aa`), `REV-S2-001` (`Medium`) + `003`/`005`/`006` fixed (`c8dcb19`), `REV-S2-007` resolved on `docs/sprint-2-closure`, `RETROSPECTIVE.md` complete. |

---

## 7. Daily Sprint 2 Burndown Log (`2026-12-20` – `2026-12-29`)

Initialized at **`22/22` story points remaining** on `2026-12-20` (`9` daily intervals from `Day 0` to `Day 9`; linear ideal remaining = `22.0 - 22.0 × (day / 9)`). Plotted offline by [`tools/agile/make_burndown.py`](../../../tools/agile/make_burndown.py) → [`images/sprint-2-burndown.svg`](images/sprint-2-burndown.svg) / [`.png`](images/sprint-2-burndown.png).

| Day | Date | Weekday | Ideal Remaining (pts) | Actual Remaining (pts) | Closed Story (pts) | Notes |
|---:|---|---|---:|---:|---|---|
| 0 | `2026-12-20` | Sun | `22.0` | `5` | `LMS-006` (`3 pts`), `LMS-007` (`8 pts`), `LMS-009` (`3 pts`), `LMS-010` (`3 pts`) | Sprint 2 kickoff (`docs/sprint-2-planning`, `trello-start.png`), `trello-mid.png` (`3560x3100` at 50%), and `LMS-006` (`1.0 h`) + `LMS-007` (`1.5 h`) + `LMS-009` (`1.0 h`) + `LMS-010` (`1.0 h`) closed (`22 -> 19 -> 11 -> 8 -> 5 pts`; only `LMS-013` remaining) |
| 1 | `2026-12-21` | Mon | `19.6` | `5` | — | Only `LMS-013` (`5 pts`) remaining |
| 2 | `2026-12-22` | Tue | `17.1` | `5` | — | Only `LMS-013` (`5 pts`) remaining |
| 3 | `2026-12-23` | Wed | `14.7` | `5` | — | Only `LMS-013` (`5 pts`) remaining |
| 4 | `2026-12-24` | Thu | `12.2` | `0` | `LMS-013` (`5 pts`) | `LMS-013` (`1.5 h` actual) + `ACT-S2-03` + `© 2026` footer closed and merged into `develop` (`22 -> 0 pts`; all `5/5` Sprint 2 stories complete, `6.0 h` total actual) |
| 5 | `2026-12-25` | Fri | `9.8` | — | — | Pending |
| 6 | `2026-12-26` | Sat | `7.3` | — | — | Pending |
| 7 | `2026-12-27` | Sun | `4.9` | — | — | Pending |
| 8 | `2026-12-28` | Mon | `2.4` | — | — | Pending (pre-HW04 review, UML diagrams & `trello-end.png` target) |
| 9 | `2026-12-29` | Tue | `0.0` | — | — | HW04 submission deadline (`23:59`) |

---

## 8. Trello Tracking, HW04 UML Artifacts & Definition of Done

### Trello Tracking Protocol
- **Board:** [`CSE305 LMS — Sprint Board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) (`Public = YES`, unauthenticated read-only verified on `2026-12-20`).
- **WIP Limit:** Max `2` cards in `In Progress` (`1` per developer).
- **Kickoff Board State (`2026-12-20`):** `Sprint 1 (Dec 1–15)`: `0` | `Sprint 2 (Dec 15–29)`: `5` (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`) | `Sprint 3 Commit (Dec 29–Jan 12)`: `4` | `Sprint 3 Stretch`: `6` | `In Progress`: `0` | `Done`: `8` (`HW01`, `HW02`, and `6` Sprint 1 stories).
- **Snapshot Archive (`docs/04-sprints/sprint-2/images/`):**
  - `trello-start.png` — Captured `2026-12-20` (unauthenticated public view, before moving any Sprint 2 card).
  - `trello-mid.png` — Captured `2026-12-20` (`3560x3100` px, `720,695` B, SHA-256 `01CE4297...`, unauthenticated CDP view at 50% midpoint with all 6 lists visible).
  - `trello-end.png` — Captured `2026-12-24` (`3840x2300` px, `503,193` B, SHA-256 `6CB66CEB...`, unauthenticated CDP `--lang=en-US`, `Done` scrolled to bottom showing `LMS-006`..`LMS-013`, `0` in `Sprint 2` & `In Progress`).
- **Card Close Comment Format:** Record completion date, owner, reviewer, planned vs. actual human hours, and `develop` merge commit hash before moving a card to `Done`.

### HW04 Option B Deliverable Checklist (Before Packaging)
- [x] All `5/5` Sprint 2 Must stories merged to `develop` with passing JUnit 5 tests covering every AC (`269/269` passing).
- [x] `ACT-S2-01`..`ACT-S2-03`, `ACT-S2-05`, `ACT-S2-06` verified (`ACT-S2-04` explicitly documented as Sprint 3 carry-forward).
- [x] **Sprint 2 SSDs:** One main-scenario black-box SSD per Sprint 2 story (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`) under `docs/03-design/SPRINT2_SSD.md`.
- [x] **Updated Increment DCD:** Combined Sprint 1 + Sprint 2 Design Class Diagram (`6` views) under `docs/03-design/SPRINT2_DCD.md`.
- [x] **Sprint 2 Burndown Chart** rendered from §7 daily log (`images/sprint-2-burndown.{svg,png}`).
- [x] **Trello Snapshots:** `trello-start.png`, `trello-mid.png`, and `trello-end.png` archived.
- [x] **Sprint 2 Review (`REVIEW.md`)** (cross-model read-only audit) & **Retrospective (`RETROSPECTIVE.md`)** reporting exact status of `ACT-S2-01`..`ACT-S2-06`.
- [x] Consolidated HW04 report/PDF (`HW04_Sprint2.pdf`) & `dist/cse305_hw04_231805033_231805026.zip` verified offline (`Step A` ready for human review before release merge/tag).

### Definition of Done (DoD)
- `.\mvnw.cmd test`, `python -m unittest discover -s tools/data/tests`, and `python tools/agile/validate_backlog.py` pass.
- `git ls-files data/db` is empty; mandatory 3-line CSE305 headers on all first-party files (`data/seed/*.json` and `mvnw*` exempt).
- Zero external CDN URLs (`NFR-004`) in `templates/**` and `static/**`; no `th:if` + `th:replace` same-tag precedence bugs.
- UI screens match Stitch prototypes under `docs/03-design/ui/sprint-2/` and pass `/browser` desktop + mobile viewport checks.
- `docs/process/ai-usage-log.md`, `docs/process/PROJECT_STATE.md`, and §7 Burndown Log are updated (`Pending human review` until confirmed).
- Peer review (Ibrahim ↔ Omer) and pre-HW04 cross-model read-only review completed before merge/packaging.

### Key Sprint 2 Milestones
| Date | Milestone | Owner |
|---|---|---|
| `2026-12-20` | Sprint 2 Kickoff, `docs/sprint-2-planning`, fresh `trello-start.png`, burndown baseline (`22/22 pts`) | Ibrahim Temur / Both |
| `2026-12-20` – `2026-12-24` | Story execution (`LMS-006` → `LMS-007`; parallel `LMS-009`; `LMS-010` → `LMS-013`), `ACT-S2-01`..`03`, midpoint `trello-mid.png` (50%), cross-model `REVIEW.md` + TDD fixes (`c8dcb19`) | Ibrahim & Omer |
| `2026-12-24` | Closure (`docs/sprint-2-closure`): 5 Sprint 2 SSDs + 6 Sprint 1+2 DCDs, Burndown Chart, `trello-end.png`, `RETROSPECTIVE.md`, `HW04_Sprint2.pdf`, and test ZIP (5 days early) | Omer Faruk Kuş (SM) |
| **`2026-12-29 23:59`** | **HW04 Submission Deadline:** Individual ADUZEM upload of `cse305_hw04_231805033_231805026.zip` by **both** Ibrahim Temur and Omer Faruk Kuş | Both individually |
