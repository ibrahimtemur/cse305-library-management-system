<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Architectural design spike (LMS-008 / DEC-31) resolving lost-copy compensation tracking (Topic A) and reservation terminal states plus in-app notifications (Topic B) without altering the frozen HW01 conceptual model.
-->
# Design Spike (`LMS-008`): Compensation Tracking and Reservation Terminal States

- **Story:** `LMS-008` (`2 pts`, `4.0 h` timebox, Non-UI Spike)
- **Decision Record:** `DEC-31` (see [`PROJECT_STATE.md`](../process/PROJECT_STATE.md))
- **Owner:** Omer Faruk Kuş (`231805026` — Scrum Master / Architect)
- **Reviewer:** Ibrahim Temur (`231805033` — Product Owner)
- **Date:** `2026-12-08`
- **Status:** Design complete on `feature/lms-008-design-spike`; awaiting PO review (`T-008-4` by Ibrahim Temur)

> [!NOTE]
> **Frozen Baseline Guardrail (`DEC-24`, `DEC-27`, `DEC-29`):** Neither the frozen HW01 conceptual model ([`HW01_Problem_Solution_DomainModel.md`](../01-proposal/HW01_Problem_Solution_DomainModel.md)), nor the frozen HW02 inception documents (`docs/02-inception/*`), nor Seed v2 (`data/seed/*.json`), nor Sprint 1 Java/Pom files (`src/`, `pom.xml`) are modified by this spike. All solutions below follow the established `DEC-27` / `DEC-29` pattern of **additive technical extensions** implemented in Sprint 3 (`LMS-016`, `LMS-017`, `LMS-012`) while preserving HW01 semantics and Seed v2 counts.

---

## 1. Problem Context & HW01 Limitations Analysis (`T-008-1`)

In [`HW01_Problem_Solution_DomainModel.md`](../01-proposal/HW01_Problem_Solution_DomainModel.md) (§3.7 *Known Limitations*), two runtime design concerns were explicitly deferred from the conceptual model to Sprint 1 (`LMS-008`) before Sprint 3 implementation:

1. **Lost-copy compensation tracking (`LMS-016`, `BR-015`):**
   - `Loan` (`loans` table) already defines `lost_reported_on` (`DATE`), nullable `appraised_value` (`DECIMAL(10,2)`), and `@Transient getCompensationAmount()` returning `2.00 * appraisedValue` (`DEC-27`).
   - `Fine` (`fines` table) has `@OneToOne` `@JoinColumn(name = "loan_id", nullable = false, unique = true)`, mandatory `overdue_days` (`NOT NULL`), and enforces `BR-010` (*"At most one overdue `Fine` record exists per `loanId`"*). Seed v2 contains `47` overdue `Fine` rows (`26` `UNPAID`, `16` `PAID`, `5` `WAIVED`) and `164` `Loan` rows (`59` `ACTIVE`, `100` `RETURNED`, `5` `LOST` with `appraisedValue = null`).
   - **Gap:** HW01 does not define how the 2× compensation charge is tracked as `UNPAID` / `PAID` / `WAIVED`, who settled it (`settledBy`), when (`settledOn`), or how the 30-day replacement waiting window (`BR-015`, `ASSUMPTION-12`) behaves without polluting `Loan` or breaking `Fine`'s `1..1` uniqueness per `Loan`.
2. **Reservation terminal states, history, and notifications (`LMS-017`, `LMS-012`, `BR-013`):**
   - `ReservationStatus` currently contains only `WAITING` and `READY` (`22` seeded rows: `19` `WAITING`, `3` `READY` across `12` titles).
   - `Reservation` (`reservations` table) enforces `queue_position` as `NOT NULL` and `ready_copy_id` as `unique = true` (nullable), with `created_on`, `ready_on`, and `hold_until`.
   - `EnumValuesTest` (`src/test/java/edu/adu/lms/domain/enums/EnumValuesTest.java`) currently asserts all `6` HW01 domain enums and their exact `18` constants (`ReservationStatus` having `2`).
   - **Gap:** HW01 leaves open how `FULFILLED`, `CANCELLED`, and `EXPIRED` transitions are recorded, how historical rows avoid colliding with queue uniqueness or `ready_copy_id` uniqueness, and how the in-app `Notification` entity (`BR-013`, `CON-004`) is modeled.

---

## 2. Topic A — Lost-Copy Compensation Tracking (`LMS-016`, `BR-015`, `AC-1`)

### 2.1 Options Evaluated

| Option | Summary | Pros | Cons | Schema / JPA Impact |
|---|---|---|---|---|
| **A1** | Add `compensation_status`, `compensation_settled_on`, `compensation_settled_by` directly to `Loan` | Zero joins; minimal class count | Bloats `Loan` with settlement concerns; duplicates settlement logic vs `Fine`; mutates frozen HW01 `Loan` columns | `loans` gains 3 nullable columns + `Librarian` FK |
| **A2** *(Rejected)* | Insert a second `Fine` row with a `fine_type = COMPENSATION` discriminator | Reuses `Fine` settlement flow (`LMS-011`) directly | **Violates `BR-010`** ("at most one `Fine` per `loanId`") and drops `fines.loan_id` `UNIQUE` constraint; mixes overdue per-day fines (`overdue_days`) with 2× replacement compensation | Drops `fines.loan_id` unique key; breaks HW01 semantics |
| **A3 (Selected)** | Introduce a dedicated technical entity **`LostCompensation`** (`lost_compensations`) with `0..1` relationship to `Loan` (`loan_id` unique) and enum **`CompensationStatus`** | Keeps `Loan` and `Fine` untouched; preserves `BR-010` & Seed v2; models `UNPAID`/`PAID`/`WAIVED` cleanly with `settledOn`/`settledBy`; mirrors `DEC-29` (`AccountCredential`) technical-table discipline | Requires `LostCompensationRepository` and combining `Fine` + `LostCompensation` in `LMS-011` settlement view | **Zero** changes to existing tables; adds `lost_compensations` table in Sprint 3 |

### 2.2 Selected Architecture (Option A3)

#### Domain & Persistence Specification (Sprint 3 — `LMS-016` & `LMS-011`)
- **New Enum — `edu.adu.lms.domain.enums.CompensationStatus`:**
  - Values: `UNPAID`, `PAID`, `WAIVED` (keeps HW01 `FineStatus` untouched).
- **New Entity — `edu.adu.lms.domain.LostCompensation` (`@Table(name = "lost_compensations")`):**
  - `id` (`BIGINT`, `@Id`, `@GeneratedValue(strategy = GenerationType.IDENTITY)`): surrogate primary key (`DEC-27`).
  - `compensationId` (`compensation_id`, `VARCHAR(32)`, `nullable = false`, `unique = true`): natural key generated at runtime (e.g., `CMP-0001`).
  - `loan` (`@OneToOne(fetch = FetchType.LAZY, optional = false)`, `@JoinColumn(name = "loan_id", nullable = false, unique = true)`): guarantees `0..1` compensation record per `Loan`.
  - **Single Source of Truth for Amount (`DEC-27`):** `Loan.appraisedValue` (`loans.appraised_value`) remains the sole persisted valuation input (`appraisedValue > 0` validated in `LMS-016` AC-d). `LostCompensation` exposes a `@Transient public BigDecimal getAmount()` delegating to `loan.getCompensationAmount()` (`2.00 * appraisedValue`, `HALF_UP`, scale `2`) and `currency` constant `"TRY"` (no duplicated derived column).
  - `status` (`@Enumerated(EnumType.STRING)`, `VARCHAR(20)`, `nullable = false`): defaults to `CompensationStatus.UNPAID` on creation.
  - `assessedOn` (`assessed_on`, `DATE`, `nullable = false`): date the librarian submits `appraisedValue` after the 30-day window.
  - `settledOn` (`settled_on`, `DATE`, nullable): populated only on transition `UNPAID -> PAID` or `UNPAID -> WAIVED`.
  - `settledBy` (`@ManyToOne(fetch = FetchType.LAZY)`, `@JoinColumn(name = "settled_by_librarian_id")`, nullable): librarian who settled or waived the compensation.
  - `note` (`note`, `VARCHAR(500)`, nullable): optional audit note (e.g., Valuation Commission reference or waiver reason).

#### 30-Day Replacement Waiting Window (`BR-015`, `ASSUMPTION-12`, `LMS-016` AC-a/b/c)
1. **Petition (`lostReportedOn` set on `ACTIVE` `Loan`):**
   - `Loan.status` stays `ACTIVE` during the 30-day replacement grace window; `Loan.lostReportedOn` is recorded.
   - Overdue fine accrual freezes on `lostReportedOn` (`LMS-009` AC-d, `BR-015`).
   - **No `LostCompensation` row is created** while awaiting replacement.
   - Open petitions are queried directly via `LoanRepository.findByStatusAndLostReportedOnIsNotNull(LoanStatus.ACTIVE)`, and the replacement deadline is derived deterministically via `Clock` as `lostReportedOn.plusDays(30)`.
2. **Replacement Within 30 Days (`LMS-016` AC-b):**
   - If the member provides a replacement copy on or before `lostReportedOn.plusDays(30)`: `Loan` closes as `RETURNED` (`returnDate = today`), `BookCopy` transitions `LOANED -> AVAILABLE` (or `RESERVED` if `LMS-017` queue exists), any frozen overdue `Fine` remains settleable under `LMS-011`, and **no `LostCompensation` row is created**.
3. **30 Days Elapsed Without Replacement (`LMS-016` AC-c/d):**
   - When `LocalDate.now(clock).isAfter(lostReportedOn.plusDays(30))`, the librarian enters `appraisedValue > 0` at runtime.
   - `Loan.setAppraisedValue(appraisedValue)` is saved, `Loan.setStatus(LoanStatus.LOST)` (`returnDate = null`, `activeCopyBarcode = null`), `BookCopy` transitions `LOANED -> LOST`, and one `LostCompensation` row is persisted with `status = UNPAID` and `assessedOn = LocalDate.now(clock)`.

#### Relationship to `Fine` & `LMS-011` Settlement
- A `LOST` `Loan` can independently have:
  - `0..1` overdue `Fine` (frozen at `lostReportedOn` if overdue before reporting, `BR-015`), and
  - `0..1` `LostCompensation` (`2.00 * appraisedValue`).
- `Fine` and `LostCompensation` are settled or waived independently by a `Librarian` (`LMS-016` AC-e, `BR-010`).
- In `LMS-011` (*Fine settlement and waiver*) and `LMS-013`/`LMS-021` member/desk read views, the service queries both `FineRepository` and `LostCompensationRepository` and presents them uniformly (e.g., via a read-only `ChargeSummaryDto` with `kind = OVERDUE_FINE | LOST_COMPENSATION`) without altering `Fine` or `fines`.
- **Planned `LostCompensationRepository` queries:**
  - `Optional<LostCompensation> findByCompensationId(String compensationId)`
  - `Optional<LostCompensation> findByLoanLoanId(String loanId)`
  - `boolean existsByLoanLoanId(String loanId)`
  - `List<LostCompensation> findByLoanMemberMemberIdAndStatus(String memberId, CompensationStatus status)`
  - `List<LostCompensation> findByStatus(CompensationStatus status)`

---

## 3. Topic B — Reservation Terminal States, History & Notification (`LMS-017`, `LMS-012`, `BR-013`, `AC-2`)

### 3.1 Options Evaluated

| Option | Summary | Pros | Cons | Schema / JPA Impact |
|---|---|---|---|---|
| **B1** | Extend `ReservationStatus` only (`FULFILLED`, `CANCELLED`, `EXPIRED`) + `closed_on` | Simple single-table queries | Without a partial/technical uniqueness guard, cannot enforce "1 open reservation per `(member, book)`" portably in H2; lacks `Notification` | `reservations` table changes only |
| **B2** | Keep `Reservation` active-only (`WAITING`/`READY`) and move closed rows to `ReservationHistory` | Active table stays small | Splits queries across two tables (`UNION`), breaks `Loan` FK traceability cleanly, adds row-migration boilerplate | Adds `reservation_histories` table + delete/copy logic |
| **B3 (Selected)** | Extend `ReservationStatus` in-place (`FULFILLED`, `CANCELLED`, `EXPIRED`), add lifecycle closure columns + `DEC-27`-style `open_member_book_key` nullable unique guard, and add a dedicated **`Notification`** entity | Single table for active queue and retained history; H2-portable uniqueness via `open_member_book_key`; clean `fulfilled_loan_id` FK; directly satisfies `AC-2` `Notification` requirement | Requires updating `EnumValuesTest` in Sprint 3 (`18 -> 21` HW01 enum constants) and making `queue_position` nullable | Extends `reservations` in Sprint 3 + adds `notifications` table |

### 3.2 Reservation State Machine (`Mermaid stateDiagram-v2`)

```mermaid
stateDiagram-v2
    [*] --> WAITING : "placeReservation [0 AVAILABLE, ACTIVE member, no open loan or reservation]"
    WAITING --> READY : "promoteOnReturn or promoteOnPriorExpiry [assign queuePosition=1, bind readyCopy, readyOn, holdUntil=readyOn+3d, emit HOLD_READY Notification]"
    WAITING --> CANCELLED : "cancelByMemberOrLibrarian [set closedOn, optional closedBy, queuePosition=null, openMemberBookKey=null, compact queue]"
    READY --> FULFILLED : "checkoutByPosition1 [create ACTIVE Loan, set fulfilledLoan, copy RESERVED->LOANED, readyCopy=null, queuePosition=null, openMemberBookKey=null, compact queue]"
    READY --> CANCELLED : "cancelByMemberOrLibrarian [release readyCopy->promote next WAITING or AVAILABLE, set closedOn, optional closedBy, queuePosition=null, openMemberBookKey=null, emit RESERVATION_CANCELLED Notification]"
    READY --> EXPIRED : "expireUnclaimedHold [today > holdUntil via Clock, release readyCopy->promote next WAITING or AVAILABLE, set closedOn, queuePosition=null, openMemberBookKey=null, emit HOLD_EXPIRED Notification]"
    FULFILLED --> [*]
    CANCELLED --> [*]
    EXPIRED --> [*]
```

> [!IMPORTANT]
> **`WAITING` reservations never transition to `EXPIRED`.** Only a `READY` hold has a `3`-calendar-day `holdUntil` pickup deadline (`BR-013`, `ASSUMPTION-13`). A `WAITING` reservation remains in the FIFO queue until promoted to `READY` or explicitly `CANCELLED` (`LMS-012` AC-a/b).

### 3.3 Domain & Technical Extensions ER Diagram (`Mermaid erDiagram`)

```mermaid
erDiagram
    MEMBER ||--o{ LOAN : "borrows"
    MEMBER ||--o{ RESERVATION : "places"
    MEMBER ||--o{ NOTIFICATION : "receives"
    BOOK ||--|{ BOOK_COPY : "has"
    BOOK ||--o{ RESERVATION : "is reserved through"
    BOOK_COPY ||--o{ LOAN : "is lent in"
    BOOK_COPY |o--o| RESERVATION : "held by READY"
    LOAN ||--o| FINE : "incurs"
    LOAN ||--o| LOST_COMPENSATION : "assesses 2x"
    RESERVATION ||--o| LOAN : "fulfilled by"
    RESERVATION |o--o{ NOTIFICATION : "triggers"
    LIBRARIAN |o--o{ FINE : "settles"
    LIBRARIAN |o--o{ LOST_COMPENSATION : "settles"
    LIBRARIAN |o--o{ RESERVATION : "cancels"

    LOAN {
        bigint id PK
        varchar loan_id UK
        varchar status
        date lost_reported_on
        decimal appraised_value "runtime only"
        varchar active_copy_barcode UK "DEC-27 nullable guard"
    }

    LOST_COMPENSATION {
        bigint id PK
        varchar compensation_id UK
        bigint loan_id FK,UK "0..1 per Loan"
        bigint settled_by_librarian_id FK
        varchar status "UNPAID | PAID | WAIVED"
        date assessed_on
        date settled_on
        varchar note
    }

    RESERVATION {
        bigint id PK
        varchar reservation_id UK
        bigint member_id FK
        bigint book_id FK
        bigint ready_copy_id FK,UK "null when terminal"
        bigint fulfilled_loan_id FK,UK "set when FULFILLED"
        bigint closed_by_librarian_id FK "set if librarian cancels"
        int queue_position "null when terminal"
        varchar status "WAITING | READY | FULFILLED | CANCELLED | EXPIRED"
        date created_on
        date ready_on
        date hold_until
        date closed_on
        varchar open_member_book_key UK "DEC-31 nullable guard"
    }

    NOTIFICATION {
        bigint id PK
        varchar notification_id UK
        bigint member_id FK
        bigint reservation_id FK
        varchar type "HOLD_READY | HOLD_EXPIRED | RESERVATION_CANCELLED"
        varchar message
        date created_on
        date read_on
    }
```

### 3.4 Selected Architecture Details (Option B3 — Sprint 3 `LMS-017` & `LMS-012`)

#### `ReservationStatus` & `Reservation` Extensions
- **`ReservationStatus` (`edu.adu.lms.domain.enums.ReservationStatus`):**
  - Extended in Sprint 3 from `{WAITING, READY}` to `{WAITING, READY, FULFILLED, CANCELLED, EXPIRED}`.
  - Open states helper: `isOpen()` returns `true` for `WAITING` and `READY`, `false` for `FULFILLED`, `CANCELLED`, `EXPIRED`.
- **`Reservation` (`reservations` table) schema updates in Sprint 3:**
  - `queuePosition` (`queue_position`): changed from `nullable = false` to **`nullable = true`**. Open reservations (`WAITING`/`READY`) hold `1..N`; terminal rows set `queuePosition = null` before remaining open rows in that title's queue are compacted (`1..K`).
  - `readyCopy` (`ready_copy_id`, `unique = true`): remains unique and nullable. **Mandatory invariant:** when a `READY` reservation becomes `FULFILLED`, `CANCELLED`, or `EXPIRED`, `readyCopy` MUST be cleared to `null` (and `BookCopy` either becomes `LOANED` on `FULFILLED`, re-assigned as `readyCopy` on the next promoted `WAITING` reservation, or returns to `AVAILABLE`).
  - `closedOn` (`closed_on`, `DATE`, nullable): populated with `LocalDate.now(clock)` when transitioning to `FULFILLED`, `CANCELLED`, or `EXPIRED`.
  - `closedBy` (`@ManyToOne(fetch = FetchType.LAZY)`, `@JoinColumn(name = "closed_by_librarian_id")`, nullable): set when a `Librarian` cancels a reservation; `null` for member self-cancellation, checkout fulfillment, or system expiry.
  - `fulfilledLoan` (`@OneToOne(fetch = FetchType.LAZY)`, `@JoinColumn(name = "fulfilled_loan_id", unique = true)`, nullable): links a `FULFILLED` reservation to the `Loan` created at checkout (`LMS-017` AC-e).
  - **`openMemberBookKey` (`open_member_book_key`, `VARCHAR(64)`, `unique = true`, nullable):**
    - Follows the exact `DEC-27` (`Loan.active_copy_barcode`) portable H2 uniqueness pattern.
    - Synchronized in `@PrePersist` / `@PreUpdate` and entity mutators:
      - When `status` is `WAITING` or `READY`: `member.getMemberId() + ":" + book.getIsbn13()`.
      - When `status` is `FULFILLED`, `CANCELLED`, or `EXPIRED`: `null`.
    - Allows unlimited historical terminal reservations per `(member, book)` while strictly enforcing at the database level that a member holds **at most one open reservation per title** (`BR-012`, `ASSUMPTION-13`).

#### `Notification` Entity (`notifications` table, `CON-004` In-App Only)
- **New Enum — `edu.adu.lms.domain.enums.NotificationType`:**
  - `HOLD_READY`, `HOLD_EXPIRED`, `RESERVATION_CANCELLED`.
- **New Entity — `edu.adu.lms.domain.Notification`:**
  - `id` (`BIGINT`, identity PK).
  - `notificationId` (`notification_id`, `VARCHAR(32)`, `nullable = false`, `unique = true`).
  - `member` (`@ManyToOne(fetch = FetchType.LAZY, optional = false)`, `@JoinColumn(name = "member_id", nullable = false)`).
  - `reservation` (`@ManyToOne(fetch = FetchType.LAZY)`, `@JoinColumn(name = "reservation_id")`, nullable).
  - `type` (`@Enumerated(EnumType.STRING)`, `VARCHAR(32)`, `nullable = false`).
  - `message` (`message`, `VARCHAR(500)`, `nullable = false`): e.g., includes book title, copy barcode, and `holdUntil` pickup deadline for `HOLD_READY`.
  - `createdOn` (`created_on`, `DATE`, `nullable = false`).
  - `readOn` (`read_on`, `DATE`, nullable): marks notification as acknowledged/read in the member self-service portal (`LMS-017` AC-d/f).
- No e-mail or SMS gateway is invoked (`CON-004`).

#### Expiry Execution & Sprint 2 / Sprint 3 Integration Hooks
- **Hold Expiry (`LMS-012` AC-b):** Implement `ReservationExpiryService.expireOverdueHolds()` using injected `Clock` (`LocalDate.now(clock).isAfter(r.getHoldUntil())`). Trigger it **both** lazily before catalog search/detail, circulation checkout/return, and self-service reads/actions **and** optionally via a lightweight `@Scheduled` job so expired holds never wait on an external cron during offline demos or tests.
- **Sprint 2 (`LMS-007` AC-d & `LMS-010`) Guard Note:**
  - `LMS-007` AC-d currently specifies a stub repository check (`existsActiveReservationByIsbn13`) before renewal (`BR-004`). Once Sprint 3 adds terminal states, `ReservationRepository` queries for open queues MUST filter by `status IN (WAITING, READY)` (e.g., `existsByBookIsbn13AndStatusIn(String isbn13, Collection<ReservationStatus> statuses)`), **not** bare `existsByBookIsbn13(isbn13)`, so historical `FULFILLED`/`CANCELLED`/`EXPIRED` rows do not block future renewals or checkouts.
  - Meanwhile, `BookAdminService.delete(isbn13)` (`LMS-005`) continues to use `existsByBookIsbn13(isbn13)` so books referenced by historical reservations cannot be physically deleted (preserving FK integrity).
- **CRITICAL Sprint 3 Test Impact (`EnumValuesTest`):**
  - `src/test/java/edu/adu/lms/domain/enums/EnumValuesTest.java` (`allEnumsContainExpectedValues()`) currently asserts that the `6` HW01 domain enums contain **exactly `18` constants** (`ReservationStatus.values()` containing only `WAITING`, `READY`).
  - When Sprint 3 (`LMS-017` / `LMS-012`) adds `FULFILLED`, `CANCELLED`, `EXPIRED` to `ReservationStatus`, the total across the `6` HW01 enums increases from **`18` to `21`** (alongside new technical enums `CompensationStatus` [`3` constants] in `LMS-016` and `NotificationType` [`3` constants] in `LMS-017`).
  - **Action for Sprint 3 developers:** Update `EnumValuesTest` to assert the `5` `ReservationStatus` values (while explicitly verifying `WAITING` and `READY` remain the only active seed states checked by `SeedDataLoaderCountsTest`) and update the total constant assertion from `18` to `21`, plus add enum checks for `CompensationStatus` and `NotificationType`. Verify `EntityMappingTest`, `ConstraintTest`, `SchemaGenerationTest`, and `SeedDataLoaderCountsTest` remain `100%` passing.

---

## 4. Sprint 3 Estimate & Effort Calibration Impact (`AC-3`)

Baseline story estimates from [`USER_STORIES.md`](../02-inception/USER_STORIES.md) and [`PRODUCT_BACKLOG.md`](../02-inception/PRODUCT_BACKLOG.md):

| Story | Baseline Points | Baseline Classic h | Baseline Human h | Agent Sessions | S3 Tier | Impact of `DEC-31` (A3 + B3) |
|---|---:|---:|---:|---:|---|---|
| `LMS-016` | `8` | `12.0` | `5.5` | `3` | Stretch | **No change (`8 pts / 5.5 h`).** Option A3 keeps `Loan`/`Fine` untouched; `LostCompensation` + `CompensationStatus` + `Loan.lostReportedOn + 30` derivation fit cleanly inside `5.5 h`. |
| `LMS-017` | `8` | `16.0` | `8.5` | `4` | Commit | **Points unchanged (`8 pts`); `+0.5 h` scope watch item absorbed within `8.5 h` budget.** Covers `Notification` entity/repository/panel, `open_member_book_key` lifecycle hook, and updating `EnumValuesTest` (`18 -> 21`). |
| `LMS-012` | `3` | `7.0` | `3.5` | `2` | Commit | **No change (`3 pts / 3.5 h`).** Terminal transitions, `readyCopy`/`queuePosition` clearing, queue compaction, and `Clock`-injected expiry check are fully specified without ambiguity. |

This calibration is also recorded in [`docs/04-sprints/sprint-1/SPRINT_BACKLOG.md`](../04-sprints/sprint-1/SPRINT_BACKLOG.md) per `AC-3`. Note that Sprint 1 actual human hours through `LMS-005` (`6.5 h` actual vs `24.5 h` planned) provide ample positive velocity margin (`RISK-H01`) heading into Sprint 2 and Sprint 3.

---

## 5. Acceptance Criteria Verification Matrix (`LMS-008`)

| AC | Requirement Summary | Artifact / Section Delivering It | Status |
|---|---|---|---|
| **AC-1** | Decision record (`DEC-31`) states where `compensationAmount` (`2.00 x appraisedValue`, runtime only) and `PAID`/`WAIVED` outcome are stored and how it relates to `Fine`. | Section 2 (Option A3: `LostCompensation` + `CompensationStatus`, `Loan.appraisedValue` + `@Transient` 2×) & `DEC-31` in [`PROJECT_STATE.md`](../process/PROJECT_STATE.md) | **Satisfied** *(authored; pending `T-008-4` PO review)* |
| **AC-2** | State diagram documents all `Reservation` transitions (`WAITING -> READY -> FULFILLED`, `CANCELLED`, `EXPIRED`) and the `Notification` entity. | Section 3.2 (`stateDiagram-v2`), Section 3.3 (`erDiagram`), Section 3.4 (`open_member_book_key`, `Notification`, `EnumValuesTest` note) | **Satisfied** *(authored; pending `T-008-4` PO review)* |
| **AC-3** | Effect on `LMS-016` and `LMS-017` estimates is reviewed and noted in `docs/04-sprints/`. | Section 4 above & AC-3 calibration subsection in [`SPRINT_BACKLOG.md`](../04-sprints/sprint-1/SPRINT_BACKLOG.md) | **Ready for PO review (`T-008-4`)** |
