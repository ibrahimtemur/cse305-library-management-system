<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 2 black-box System Sequence Diagrams (SSD) with full Sprint 1+2 UC/LMS/BR traceability and operation summaries.
-->
# Sprint 2 System Sequence Diagrams (SSD)

This document presents the five black-box **System Sequence Diagrams (SSDs)** for the Sprint 2 circulation increment (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`) of the ADU Library Management System, together with a consolidated traceability matrix linking back to Sprint 1's four SSDs (`LMS-003`..`LMS-005b`) documented in [`SPRINT1_SSD.md`](SPRINT1_SSD.md) and [`../04-sprints/sprint-1/HW03_Sprint1.pdf`](../04-sprints/sprint-1/HW03_Sprint1.pdf).

> **Sprint 1 SSD Consistency Check (Verified `2026-12-24`):** All four Sprint 1 black-box SSDs (`ssd-lms-003-login-rbac` through `ssd-lms-005b-copy-lifecycle`) remain accurate against the Sprint 2 codebase. Specifically, `ACT-S2-01` upgraded `MemberCirculationGuard` internally from a cached session flag to a live `MemberRepository` database lookup (`Member.status == ACTIVE`, fail-closed on non-`LmsUserPrincipal`), preserving the exact external black-box contract modeled in `SSD-1` (`403 Forbidden` on `/me/loans/**` and `/me/reservations/**` for `SUSPENDED` members, read-only `/me/account`).

## Consolidated Sprint 1 + Sprint 2 SSD Traceability Matrix

| Diagram | Sprint | Story | Frozen Use Cases | Enforced Business Rules & Patterns | Source & Exports |
|---|---|---|---|---|---|
| **SSD-1:** Login, RBAC & Suspension Guard | 1 | `LMS-003` | `UC-02`, `UC-10` | `BR-001`, `BR-011`, CSRF, BCrypt | [`SPRINT1_SSD.md`](SPRINT1_SSD.md) · [`ssd-lms-003-login-rbac.mmd`](images/ssd-lms-003-login-rbac.mmd) · [`.svg`](images/ssd-lms-003-login-rbac.svg) · [`.png`](images/ssd-lms-003-login-rbac.png) |
| **SSD-2:** Catalog Search, Filter & Detail | 1 | `LMS-004` | `UC-01` | Dynamic `BookSpecifications`, `BookNotFoundException` | [`SPRINT1_SSD.md`](SPRINT1_SSD.md) · [`ssd-lms-004-catalog-search.mmd`](images/ssd-lms-004-catalog-search.mmd) · [`.svg`](images/ssd-lms-004-catalog-search.svg) · [`.png`](images/ssd-lms-004-catalog-search.png) |
| **SSD-3:** Librarian Book CRUD & Safe Delete | 1 | `LMS-005` (`a`) | `UC-03` | `Isbn13Validator`, `BookDeletionNotAllowedException` | [`SPRINT1_SSD.md`](SPRINT1_SSD.md) · [`ssd-lms-005a-book-crud.mmd`](images/ssd-lms-005a-book-crud.mmd) · [`.svg`](images/ssd-lms-005a-book-crud.svg) · [`.png`](images/ssd-lms-005a-book-crud.png) |
| **SSD-4:** Copy Registration & Lifecycle | 1 | `LMS-005` (`b`) | `UC-03` | GoF `BookCopyState`, `MANUAL_LOCKED_STATUSES`, `BR-017` | [`SPRINT1_SSD.md`](SPRINT1_SSD.md) · [`ssd-lms-005b-copy-lifecycle.mmd`](images/ssd-lms-005b-copy-lifecycle.mmd) · [`.svg`](images/ssd-lms-005b-copy-lifecycle.svg) · [`.png`](images/ssd-lms-005b-copy-lifecycle.png) |
| **SSD-5:** Member Management & Live Guard | 2 | `LMS-006` | `UC-04` | `BR-018` synthetic email/ID, `REV-S2-001` immutable `memberType`, `ACT-S2-01` live `BR-011` guard | [`ssd-lms-006-member-management.mmd`](images/ssd-lms-006-member-management.mmd) · [`.svg`](images/ssd-lms-006-member-management.svg) · [`.png`](images/ssd-lms-006-member-management.png) |
| **SSD-6:** Transactional Desk Checkout | 2 | `LMS-007` | `UC-05` | `BR-002`..`BR-006`, `BR-011`, `BR-014`, 10 `CheckoutViolationCode` checks, GoF `AVAILABLE -> LOANED` | [`ssd-lms-007-desk-checkout.mmd`](images/ssd-lms-007-desk-checkout.mmd) · [`.svg`](images/ssd-lms-007-desk-checkout.svg) · [`.png`](images/ssd-lms-007-desk-checkout.png) |
| **SSD-7:** Overdue Detection & Fine Sync | 2 | `LMS-009` | `UC-06`, `UC-09`, `UC-11` | `BR-007`..`BR-010`, `BR-015`, uncapped `0.25 TRY/day`, idempotent `POST /desk/fines/sync` | [`ssd-lms-009-overdue-fines.mmd`](images/ssd-lms-009-overdue-fines.mmd) · [`.svg`](images/ssd-lms-009-overdue-fines.svg) · [`.png`](images/ssd-lms-009-overdue-fines.png) |
| **SSD-8:** Transactional Desk Return | 2 | `LMS-010` | `UC-06` | `BR-007`..`BR-010`, 4 `ReturnRejectionCode` guards, GoF `LOANED -> AVAILABLE`, atomic fine | [`ssd-lms-010-desk-return.mmd`](images/ssd-lms-010-desk-return.mmd) · [`.svg`](images/ssd-lms-010-desk-return.svg) · [`.png`](images/ssd-lms-010-desk-return.png) |
| **SSD-9:** Self-Service & Member Inspection | 2 | `LMS-013` | `UC-10`, `UC-04` | `BR-001`, `BR-002`, `BR-011`, `@AuthenticationPrincipal` IDOR guard, `ACT-S2-03` offline `error.html` | [`ssd-lms-013-self-service-inspection.mmd`](images/ssd-lms-013-self-service-inspection.mmd) · [`.svg`](images/ssd-lms-013-self-service-inspection.svg) · [`.png`](images/ssd-lms-013-self-service-inspection.png) |

---

## 1. SSD-5 — Synthetic Member Management & Live Suspension Guard (`LMS-006`)

![SSD-5 LMS-006 Member Management and Live Guard](images/ssd-lms-006-member-management.svg)

- **Key Contract Notes:** Protected by `/admin/members/**` (`ROLE_LIBRARIAN`) and CSRF. Registration enforces `^SYN-(STU|STF|ADM)-\d{4}$`, `@synthetic.lms.local` (`BR-018`), prefix/type alignment, and unique ID/email before creating an `ACTIVE` `Member` and BCrypt `AccountCredential` seeded via `DemoAuthProperties.passwordFor(memberType)`. Profile updates keep both `memberId` and `memberType` immutable (`REV-S2-001`, `InvalidMemberTypeChangeException`). Suspending a member immediately blocks an already-logged-in session on `/me/loans/**` and `/me/reservations/**` (`403`) via `MemberCirculationGuard`'s live DB lookup (`ACT-S2-01`) while keeping `/me/account` readable (`BR-011`).

---

## 2. SSD-6 — Transactional Desk Checkout (`LMS-007`)

![SSD-6 LMS-007 Transactional Desk Checkout](images/ssd-lms-007-desk-checkout.svg)

- **Key Contract Notes:** `CheckoutService.evaluate(memberId, barcode)` evaluates all ten `CheckoutViolationCode` checks (`MEMBER_NOT_FOUND`, `MEMBER_SUSPENDED`, `OVERDUE_LOAN`, `UNPAID_FINE`, `QUOTA_EXCEEDED`, `COPY_NOT_FOUND`, `REFERENCE_ONLY`, `COPY_NOT_AVAILABLE`, `ACTIVE_LOAN_EXISTS`, `COOLDOWN_ACTIVE`) without short-circuiting so librarians see every blocker at once. `POST /desk/checkout` re-evaluates inside `@Transactional`, generates `LOAN-%04d` IDs, sets `dueDate = checkoutDate + 30`, transitions the copy via GoF `CopyLifecycleService.changeStatus(AVAILABLE -> LOANED)`, and rolls back atomically on any failure.

---

## 3. SSD-7 — Overdue Detection, Uncapped Fine Engine & Ledger Sync (`LMS-009`)

![SSD-7 LMS-009 Overdue Detection and Fine Sync](images/ssd-lms-009-overdue-fines.svg)

- **Key Contract Notes:** `FineCalculator` computes deterministic fines at `0.25 TRY/day` (`BigDecimal`, scale `2`, `HALF_UP`, zero grace period, no cap — `BR-008`/`BR-009`) using strict end-date precedence `lostReportedOn > returnDate > referenceDate` (`LOST` loans frozen per `BR-015`). `POST /desk/fines/sync` invokes idempotent `OverdueFineService.syncActiveOverdue()`, inserting missing `UNPAID` rows (enforcing unique `Fine.loan_id`, `BR-010`), updating drifted `UNPAID` rows in place, and leaving `PAID`, `WAIVED`, and closed `LOST` rows untouched.

---

## 4. SSD-8 — Transactional Desk Return & Atomic Fine Assessment (`LMS-010`)

![SSD-8 LMS-010 Transactional Desk Return](images/ssd-lms-010-desk-return.svg)

- **Key Contract Notes:** `ReturnService.preview(barcode)` and `processReturn(barcode)` normalize barcodes (`MAX_BARCODE_LENGTH = 32`) and reject invalid, missing, non-`LOANED`, or loanless copies with typed `ReturnRejectionCode` errors. Valid returns close the loan as `RETURNED`, clear `activeCopyBarcode`, transition the copy `LOANED -> AVAILABLE` via GoF `CopyLifecycleService`, and atomically assess one `UNPAID` fine if overdue. Existing `WAITING` reservations are counted for informational display only and remain untouched until Sprint 3 (`LMS-017`).

---

## 5. SSD-9 — Member Self-Service & Librarian Inspection (`LMS-013`)

![SSD-9 LMS-013 Member Self-Service and Librarian Inspection](images/ssd-lms-013-self-service-inspection.svg)

- **Key Contract Notes:** `GET /me/account` resolves the member solely from `@AuthenticationPrincipal LmsUserPrincipal` (zero member ID URL/query parameter, eliminating IDOR risk) and renders active loans (with `OVERDUE` badges and live accrued previews), closed loan history, active 30-day post-renewal cooldowns (`BR-006`), fines with persisted unpaid total, and read-only reservations. `GET /admin/members/{id}` renders the same `MemberAccountView` structure for librarians alongside quota (`7/3/3`) and circulation blocks. Unauthorized (`403`) or missing (`404`) requests render the offline custom `templates/error.html` page (`ACT-S2-03`).
