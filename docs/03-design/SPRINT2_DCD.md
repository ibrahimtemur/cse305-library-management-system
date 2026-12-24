<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1+2 white-box Design Class Diagrams (DCD) documenting the full implemented Java increment across six focused views.
-->
# Sprint 1 + Sprint 2 Design Class Diagrams (DCD)

This document presents the updated white-box **Design Class Diagrams (DCDs)** for the complete Sprint 1 + Sprint 2 working increment under `src/main/java/edu/adu/lms/**`. To maintain print legibility in `HW04_Sprint2.pdf` with zero text clipping, the architecture is split into **six cohesive views** (three updated Sprint 1 views and three new Sprint 2 views).

## View Index

| Diagram | Status | Scope (Packages / Key Classes) | Exports |
|---|---|---|---|
| **DCD-1** | Updated | `domain.*`, `domain.enums.*`, `security.AccountCredential`, and all 8 JPA repositories with Sprint 2 queries (`LoanRepository`, `FineRepository`, `MemberRepository`, `ReservationRepository`) | [`dcd-1-domain-persistence.mmd`](images/dcd-1-domain-persistence.mmd) · [`.svg`](images/dcd-1-domain-persistence.svg) · [`.png`](images/dcd-1-domain-persistence.png) |
| **DCD-2a** | Updated | Sprint 1 web/catalog/book-admin controllers & services + updated `SecurityConfig` (`/desk/**`), `MemberCirculationGuard` (`ACT-S2-01` live DB lookup), and cleaned `LmsUserPrincipal` (`REV-S2-006`) | [`dcd-2a-web-application-security.mmd`](images/dcd-2a-web-application-security.mmd) · [`.svg`](images/dcd-2a-web-application-security.svg) · [`.png`](images/dcd-2a-web-application-security.png) |
| **DCD-2b** | Updated | GoF State Pattern (`BookCopyState` hierarchy, `BookCopyStates`, `BookCopy`, `CopyLifecycleService`) + Sprint 2 callers `CheckoutService` (`AVAILABLE -> LOANED`) and `ReturnService` (`LOANED -> AVAILABLE`) | [`dcd-2b-gof-book-copy-state.mmd`](images/dcd-2b-gof-book-copy-state.mmd) · [`.svg`](images/dcd-2b-gof-book-copy-state.svg) · [`.png`](images/dcd-2b-gof-book-copy-state.png) |
| **DCD-3a** | **New** | `MemberAdminController`, `MemberAdminService`, `MemberForm`, `MemberSpecifications`, `MemberStats`, `DemoAuthProperties`, `PasswordEncoder`, and 7 member domain exceptions (`LMS-006`, `REV-S2-001`, `REV-S2-003`) | [`dcd-3a-member-admin.mmd`](images/dcd-3a-member-admin.mmd) · [`.svg`](images/dcd-3a-member-admin.svg) · [`.png`](images/dcd-3a-member-admin.png) |
| **DCD-3b** | **New** | `CirculationDeskController`, `ReturnController`, `CheckoutService`, `ReturnService`, `LoanPolicy`, checkout/return DTOs, `CheckoutViolationCode`, `ReturnRejectionCode`, and exceptions (`LMS-007`, `LMS-010`) | [`dcd-3b-checkout-return.mmd`](images/dcd-3b-checkout-return.mmd) · [`.svg`](images/dcd-3b-checkout-return.svg) · [`.png`](images/dcd-3b-checkout-return.png) |
| **DCD-3c** | **New** | `FinesController`, `OverdueFineService`, `FineCalculator`, fine ledger/sync DTOs, `MemberAccountController`, `MemberAccountService`, and `MemberAccountView` nested rows (`LMS-009`, `LMS-013`) | [`dcd-3c-fines-account.mmd`](images/dcd-3c-fines-account.mmd) · [`.svg`](images/dcd-3c-fines-account.svg) · [`.png`](images/dcd-3c-fines-account.png) |

---

## 1. DCD-1 — Domain Model, Credentials & JPA Repositories

![DCD-1 Domain and Persistence](images/dcd-1-domain-persistence.svg)

- **Key Sprint 2 Updates:** `Loan` now documents `renewedOn` and `lostReportedOn` (used by `BR-006` cooldown and `BR-015` `LOST` freeze). `MemberRepository` extends `JpaSpecificationExecutor<Member>` and adds case-insensitive existence and status-count queries. `LoanRepository`, `FineRepository`, and `ReservationRepository` add fetch-join detail queries (`findOverdueLoansWithDetails`, `findByMemberIdWithDetails`, `findAllWithDetails`), cooldown lookup (`findLatestRenewedReturnDate`), and natural-key suffix queries (`findAllLoanIds`, `findAllFineIds`).

---

## 2. DCD-2a — Web Controllers, Catalog/Book Admin & Spring Security RBAC

![DCD-2a Web Application and Security](images/dcd-2a-web-application-security.svg)

- **Key Sprint 2 Updates:** `RoleLandingController` now serves only `/admin/dashboard` (member self-service moved to `MemberAccountController`, see `DCD-3c`). `SecurityConfig` restricts `/admin/**` and `/desk/**` to `ROLE_LIBRARIAN`. `MemberCirculationGuard` depends on `MemberRepository` for live DB `Member.status == ACTIVE` checks and fails closed for non-`LmsUserPrincipal` principals (`ACT-S2-01`). Unused snapshot helpers (`isMember()`, `isSuspended()`, `canPerformCirculationActions()`) were removed from `LmsUserPrincipal` (`REV-S2-006`).

---

## 3. DCD-2b — GoF State Pattern (`BookCopyState`) & Circulation Callers

![DCD-2b GoF BookCopyState Pattern](images/dcd-2b-gof-book-copy-state.svg)

- **Key Sprint 2 Updates:** `CheckoutService` (`LMS-007`) and `ReturnService` (`LMS-010`) now route copy state changes (`AVAILABLE -> LOANED` and `LOANED -> AVAILABLE`) exclusively through `CopyLifecycleService.changeStatus(...)`, keeping all physical copy transitions governed by the single GoF `BookCopyState` matrix (`BR-017`).

---

## 4. DCD-3a — Member Management & Domain Exceptions (`LMS-006`)

![DCD-3a Member Admin](images/dcd-3a-member-admin.svg)

- **Architecture & GRASP Notes:** `MemberAdminController` delegates all business validation to `MemberAdminService` (Controller / Information Expert) and reuses `MemberAccountService.loadById(id)` for librarian profile inspection (`GET /admin/members/{id}`). `MemberSpecifications` builds dynamic, LIKE-escaped JPA predicates matching `BookSpecifications` conventions. `update(...)` enforces immutable `memberId` and `memberType` (`REV-S2-001`, `InvalidMemberTypeChangeException`).

---

## 5. DCD-3b — Transactional Desk Checkout & Return (`LMS-007`, `LMS-010`)

![DCD-3b Checkout and Return](images/dcd-3b-checkout-return.svg)

- **Architecture & GRASP Notes:** `LoanPolicy` centralizes loan duration (`30` days), post-renewal cooldown (`30` days), and member quota (`3` `STUDENT` / `7` `ACADEMIC_STAFF` / `3` `ADMINISTRATIVE_STAFF`). `CheckoutService.evaluate(...)` accumulates all 10 `CheckoutViolationCode` failures into `EligibilityReport`; `checkout(...)` re-evaluates inside `@Transactional` and rolls back on transition failure. `ReturnService.processReturn(...)` closes the loan, restores copy status to `AVAILABLE` (leaving `WAITING` holds untouched until Sprint 3 `LMS-017`), and calls `OverdueFineService.assess(...)` atomically for late returns.

---

## 6. DCD-3c — Overdue/Fine Engine & Member Self-Service (`LMS-009`, `LMS-013`)

![DCD-3c Fines and Member Account](images/dcd-3c-fines-account.svg)

- **Architecture & GRASP Notes:** `FineCalculator` is a pure, stateless domain calculator (`0.25 TRY/day`, scale `2`, `HALF_UP`, zero grace, uncapped, `lostReportedOn > returnDate > referenceDate` precedence). `OverdueFineService` wraps `FineCalculator` with idempotent ledger persistence (`Fine.loan_id` unique, `BR-010`) and `FineSyncResult` reporting. `MemberAccountController` resolves the authenticated member exclusively via `@AuthenticationPrincipal LmsUserPrincipal` (IDOR-safe), and `MemberAccountService` builds a single immutable `MemberAccountView` shared by `/me/account` and `/admin/members/{id}`.
