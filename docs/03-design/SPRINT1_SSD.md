<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1 black-box System Sequence Diagrams (SSD) with UC/LMS/BR traceability and operation summaries.
-->
# Sprint 1 System Sequence Diagrams (SSD)

This document presents the four black-box **System Sequence Diagrams (SSDs)** for the Sprint 1 working increment of the ADU Library Management System (`LMS-003`..`LMS-005`). Each diagram models interactions between the external actor and the `:System (ADU LMS)` boundary along with `alt`/`opt` frames for validation, RBAC, and domain rule guards.

## Traceability Matrix

| Diagram | Sprint 1 Story | Frozen Use Cases | Enforced Business Rules & Patterns | Source & Exports |
|---|---|---|---|---|
| **SSD-1:** Login, RBAC & Suspension Guard | `LMS-003` | `UC-02`, `UC-10` | `BR-001` (role boundaries), `BR-011` (`SUSPENDED` member circulation block), CSRF & BCrypt | [`ssd-lms-003-login-rbac.mmd`](images/ssd-lms-003-login-rbac.mmd) · [`.svg`](images/ssd-lms-003-login-rbac.svg) · [`.png`](images/ssd-lms-003-login-rbac.png) |
| **SSD-2:** Catalog Search, Filter & Detail | `LMS-004` | `UC-01` | Dynamic JPA `BookSpecifications`, normalized `CatalogSearchCriteria`, `BookNotFoundException` | [`ssd-lms-004-catalog-search.mmd`](images/ssd-lms-004-catalog-search.mmd) · [`.svg`](images/ssd-lms-004-catalog-search.svg) · [`.png`](images/ssd-lms-004-catalog-search.png) |
| **SSD-3:** Librarian Book CRUD & Safe Delete | `LMS-005` (`a`) | `UC-03` | `Isbn13Validator`, `DuplicateIsbnException`, `BookDeletionNotAllowedException` | [`ssd-lms-005a-book-crud.mmd`](images/ssd-lms-005a-book-crud.mmd) · [`.svg`](images/ssd-lms-005a-book-crud.svg) · [`.png`](images/ssd-lms-005a-book-crud.png) |
| **SSD-4:** Copy Registration & Lifecycle | `LMS-005` (`b`) | `UC-03` | `LMS-COPY-XXXX` barcode validation, GoF `BookCopyState`, `MANUAL_LOCKED_STATUSES`, `BR-017` closed-`LOST` guard | [`ssd-lms-005b-copy-lifecycle.mmd`](images/ssd-lms-005b-copy-lifecycle.mmd) · [`.svg`](images/ssd-lms-005b-copy-lifecycle.svg) · [`.png`](images/ssd-lms-005b-copy-lifecycle.png) |

---

## 1. SSD-1 — Authentication, Role Redirect & RBAC (`LMS-003`)

![SSD-1 LMS-003 Login and RBAC](images/ssd-lms-003-login-rbac.svg)

- **Key Contract Notes:** `LmsUserDetailsService` resolves librarians (`username`/`email`) or members (`memberId`/`email`) against `AccountCredential` BCrypt hashes. `RoleBasedAuthSuccessHandler` routes `ROLE_LIBRARIAN` to `/admin/dashboard` and `ROLE_MEMBER` to `/me/account`. `MemberCirculationGuard` permits read-only portal access for `SUSPENDED` members while returning `403 Forbidden` on `/me/loans/**` and `/me/reservations/**` (`BR-011`).

---

## 2. SSD-2 — Catalog Search, Filtering & Book Detail (`LMS-004`)

![SSD-2 LMS-004 Catalog Search and Book Detail](images/ssd-lms-004-catalog-search.svg)

- **Key Contract Notes:** `CatalogController` normalizes `q`, `category`, `availability` (`ALL`, `AVAILABLE_ONLY`, `REFERENCE_ONLY`), `page`, and `size` (`10`, `25`, `50`) via `CatalogSearchCriteria.of(...)` and renders `Page<BookSummary>` plus `CatalogStats`. `GET /catalog/{isbn13}` returns `BookDetail` with per-status copy counts and ordered `CopyItem` rows, or `404` when `BookNotFoundException` is thrown.

---

## 3. SSD-3 — Librarian Book CRUD & Safe Delete Guard (`LMS-005a`)

![SSD-3 LMS-005a Librarian Book CRUD](images/ssd-lms-005a-book-crud.svg)

- **Key Contract Notes:** Protected by `/admin/**` (`ROLE_LIBRARIAN`) and CSRF. Creation validates checksum-verified ISBN-13 (`Isbn13Validator`), 1–5 authors, and non-duplicate ISBNs before redirecting to copy registration (`/admin/books/{isbn13}/copies`). Deletion via `BookAdminService.delete(isbn13)` is blocked (`BookDeletionNotAllowedException`) whenever active loans, historical loans, reservations, or physical copies still reference the title.

---

## 4. SSD-4 — Copy Registration & GoF Lifecycle Transitions (`LMS-005b`)

![SSD-4 LMS-005b Copy Registration and Lifecycle](images/ssd-lms-005b-copy-lifecycle.svg)

- **Key Contract Notes:** New physical copies require barcodes matching `^LMS-COPY-\d{4,8}$` and initial status in `MANUAL_INITIAL_STATUSES` (`AVAILABLE` or `MAINTENANCE`). Manual status changes route through `CopyLifecycleService.changeStatusManually(...)`, which rejects transitions from/to `MANUAL_LOCKED_STATUSES` (`LOANED`, `RESERVED`), blocks `LOST -> AVAILABLE` when `hasClosedLostLoan(barcode)` is true (`BR-017`), and delegates legal transitions to `BookCopy.transitionTo(...)` (`BookCopyState`).
