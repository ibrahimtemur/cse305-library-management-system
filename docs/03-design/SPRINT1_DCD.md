<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1 white-box Design Class Diagrams (DCD) documenting implemented Java classes, JPA persistence, Spring Security, and the GoF BookCopyState hierarchy.
-->
# Sprint 1 Design Class Diagrams (DCD)

This document presents the white-box **Design Class Diagrams (DCDs)** for the implemented Sprint 1 codebase (`src/main/java/edu/adu/lms/**`), split into three focused views for clarity and print legibility. All class names, attributes, method signatures, enum constants, exceptions, and multiplicities reflect the exact Java implementation.

| Diagram | Scope | Packages Covered | Source & Exports |
|---|---|---|---|
| **DCD-1:** Domain & Persistence | JPA entities, enums, credentials, and Spring Data repositories | `edu.adu.lms.domain`, `domain.enums`, `repository`, `security.AccountCredential` | [`dcd-1-domain-persistence.mmd`](images/dcd-1-domain-persistence.mmd) · [`.svg`](images/dcd-1-domain-persistence.svg) · [`.png`](images/dcd-1-domain-persistence.png) |
| **DCD-2a:** Web, Application & Security | MVC controllers, services, specifications, DTOs, and Spring Security RBAC | `edu.adu.lms.web`, `catalog`, `admin`, `security` | [`dcd-2a-web-application-security.mmd`](images/dcd-2a-web-application-security.mmd) · [`.svg`](images/dcd-2a-web-application-security.svg) · [`.png`](images/dcd-2a-web-application-security.png) |
| **DCD-2b:** GoF `BookCopyState` & Lifecycle | GoF `State` interface, 5 concrete state classes, registry, and `BR-017` guard | `edu.adu.lms.domain.state`, `domain.BookCopy`, `admin.CopyLifecycleService` | [`dcd-2b-gof-book-copy-state.mmd`](images/dcd-2b-gof-book-copy-state.mmd) · [`.svg`](images/dcd-2b-gof-book-copy-state.svg) · [`.png`](images/dcd-2b-gof-book-copy-state.png) |

---

## 1. DCD-1 — Domain Model & JPA Persistence

![DCD-1 Domain and Persistence](images/dcd-1-domain-persistence.svg)

- **Key Design Invariants:**
  - **`Loan.activeCopyBarcode` Guard:** Populated by `@PrePersist` / `@PreUpdate` `syncActiveCopyBarcode()` only when `status == LoanStatus.ACTIVE` (and `null` otherwise), enforcing at most one `ACTIVE` loan per physical copy in H2 via a unique constraint without locking historical `RETURNED` or `LOST` records.
  - **`AccountCredential` Decoupling (`DEC-29`):** Passwords are stored separately from `Librarian` and `Member` domain entities using `principalKey` (`username` or `memberId`), `AccountType`, and BCrypt `passwordHash`.
  - **`BookRepository`:** Extends both `JpaRepository<Book, Long>` and `JpaSpecificationExecutor<Book>` to support dynamic criteria queries (`BookSpecifications`) alongside batch author fetching (`findAllByIdInWithAuthors`).

---

## 2. DCD-2a — Web Controllers, Application Services & Spring Security

![DCD-2a Web Application and Security](images/dcd-2a-web-application-security.svg)

- **Key Architectural Boundaries:**
  - **Strict Layered Dependencies:** Controllers (`AuthController`, `RoleLandingController`, `CatalogController`, `BookAdminController`) delegate exclusively to application services (`CatalogService`, `BookAdminService`, `CopyLifecycleService`) and never access repositories directly.
  - **Role & Status Enforcement:** `SecurityConfig` pairs `LmsUserDetailsService` + `BCryptPasswordEncoder` with `RoleBasedAuthSuccessHandler` and `MemberCirculationGuard` (`BR-001`, `BR-011`).

---

## 3. DCD-2b — GoF State Pattern (`BookCopyState`) & `BR-017` Lifecycle Guard

![DCD-2b GoF BookCopyState Pattern](images/dcd-2b-gof-book-copy-state.svg)

- **State Transition Matrix (`BookCopyState`):**

| Current State Class | `status()` | `allowedTargets()` | Manual UI Transitions (`CopyLifecycleService.allowedManualTargetsForCopy`) |
|---|---|---|---|
| `AvailableState` | `AVAILABLE` | `LOANED`, `RESERVED`, `MAINTENANCE`, `LOST` | `MAINTENANCE`, `LOST` |
| `LoanedState` | `LOANED` | `AVAILABLE`, `RESERVED`, `LOST` | *(Locked — `MANUAL_LOCKED_STATUSES`)* |
| `ReservedState` | `RESERVED` | `LOANED`, `AVAILABLE`, `LOST` | *(Locked — `MANUAL_LOCKED_STATUSES`)* |
| `MaintenanceState` | `MAINTENANCE` | `AVAILABLE`, `LOST` | `AVAILABLE`, `LOST` |
| `LostState` | `LOST` | `AVAILABLE` | `AVAILABLE` *(only if `hasClosedLostLoan(barcode) == false`; blocked by `BR-017` when a closed `LOST` loan exists)* |
