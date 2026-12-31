<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Complete v1.0 Librarian and Member User Manual with startup guide, synthetic accounts, workflows, UI screenshots, and BR-001..BR-018 quick reference.
-->
# User Manual — ADU Library Management System (`v1.0` MVP)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Release:** `v1.0` (`HW05` — Option B: Transition Phase / MVP – Sprint #3)
- **Authors:** Ibrahim Temur (`231805033` — PO & QA Lead), Omer Faruk Kuş (`231805026` — SM & Release Manager)
- **Live Demo (Render Free Docker):** `https://cse305-library-management-system.onrender.com` *(ephemeral in-memory H2; `/h2-console` disabled)*

---

## 1. System Requirements & Offline Startup

- **Runtime:** Java 17+ (compiled with `--release 17`, verified on JDK 21 & JDK 25 LTS) and Apache Maven `3.9.16` (or `.\mvnw.cmd`).
- **Offline Operation (`NFR-004`):** Runs **100% offline** with embedded H2, local CSS/JS/SVG assets (`lms.css`, `sidebar.js`, `favicon.svg`), and zero external CDN dependencies.

```powershell
# Start locally (persistent file-mode H2 at ./data/db/lms, auto-seeds on first launch)
.\mvnw.cmd spring-boot:run
```
Open `http://localhost:8080` in Chrome/Edge/Firefox. You will be redirected to `/login`.

> **Tip (Clean Reset):** To re-initialize the local database back to the fresh Seed v2 baseline, stop the app, delete `./data/db/`, and start again.

---

## 2. Synthetic Demo Login Accounts (`BR-018`)

All accounts are 100% synthetic (zero real ADU student/staff data). Passwords are BCrypt-hashed at startup in `account_credentials` (`OPEN-05`). Login accepts case-insensitive `username`/`memberId` or `@synthetic.lms.local` email.

| Role / Member Type | Example Login | Demo Password | Quota (`BR-002`) | Access Scope |
|---|---|---|---|---|
| **Librarian** (`ROLE_LIBRARIAN`) | `syn-lib-0001` | `StaffPass2025!` | N/A | Full admin, desk checkout/return/renew/fines/reservations, dashboard, reports, local `/h2-console` |
| **Student** (`ROLE_MEMBER`) | `SYN-STU-0001` | `StudentPass2025!` | `3` books (`30` d) | Catalog, `/me/account`, renewal, FIFO reserve/cancel, `/me/notifications` |
| **Student (`SUSPENDED`)** | `SYN-STU-0018` | `StudentPass2025!` | `3` books (blocked) | Login allowed; read-only `/me/account` w/ `BR-011` banner; borrow/renew/reserve return `403` |
| **Academic Staff** (`ROLE_MEMBER`) | `SYN-STF-0001` | `FacultyPass2025!` | `7` books (`30` d) | Same self-service features as Student with 7-book quota |
| **Admin Staff** (`ROLE_MEMBER`) | `SYN-ADM-0001` | `AdminStaffPass2025!` | `3` books (`30` d) | Same self-service features as Student with 3-book quota |

![Sign In Portal — Desktop 1440px](images/ui/ui-login-1440.png)

---

## 3. Librarian Workflows (`ROLE_LIBRARIAN`)

After signing in as `syn-lib-0001`, you land on the **Operational Dashboard (`/admin/dashboard`)** with the fixed `240px` left sidebar (collapsing into a keyboard-accessible hamburger drawer below `1024px` width).

### 3.1 Operational Dashboard (`LMS-015` — `/admin/dashboard`)
Displays live Seed v2 / DB metrics matching `/admin/reports/overdue` identically via shared `FineSummaryService`:
- **Titles:** `782` distinct titles (`779` circulating, `3` `referenceOnly`)
- **Physical Copies:** `1,706` broken down across `AVAILABLE`, `LOANED`, `RESERVED`, `MAINTENANCE`, and `LOST`
- **Active Loans:** `59` (`overdue`, `due-soon 0..3 days`, `on-time`)
- **Unpaid Fines:** count & persisted `TRY` balance, plus a pending-sync delta note whenever active overdue loans exceed synced `UNPAID` rows.

| Desktop (`1440×900`) | Mobile (`390×844`) |
|---|---|
| ![Operational Dashboard 1440px](images/ui/ui-dashboard-1440.png) | ![Operational Dashboard 390px](images/ui/ui-dashboard-390.png) |

### 3.2 Catalog Search, Book CRUD & Copy Lifecycle (`LMS-004`, `LMS-005`)
- **Search (`/catalog`):** Filter by keyword (`title`, `author`, hyphenated/plain `ISBN-13`), category, availability, or `referenceOnly`.
- **Add/Edit Book (`/admin/books/new`, `/admin/books/{isbn13}/edit`):** Enforces valid ISBN-13 checksum and `<= 128`-char per-author/subject entries. Physical deletion is blocked whenever copies, loans, or reservations exist.
- **Copy Management (`/admin/books/{isbn13}/copies`):** Register `LMS-COPY-*` barcodes and perform legal GoF `BookCopyState` manual transitions (`AVAILABLE <-> MAINTENANCE`, manual shelf loss). `LOANED`, `RESERVED`, and closed-`LOST`-loan copies are guarded server-side (`BR-017`).

![Catalog Search — Desktop 1440px](images/ui/ui-catalog-1440.png)

### 3.3 Member Management & Inspection (`LMS-006`, `LMS-013`)
- **Directory (`/admin/members`):** Search/filter `STUDENT`, `ACADEMIC_STAFF`, `ADMINISTRATIVE_STAFF`, and `ACTIVE`/`SUSPENDED` status.
- **Register (`/admin/members/new`):** Requires `^SYN-(STU|STF|ADM)-\d{4}$`, matching `memberType` prefix, and `@synthetic.lms.local` email (`BR-018`). Automatically provisions a BCrypt credential.
- **Edit & Suspend/Reactivate (`/admin/members/{id}/edit`):** `memberId` and `memberType` remain immutable (`REV-S2-001`). Suspending immediately blocks circulation actions via live `MemberCirculationGuard` (`BR-011`) while preserving existing loans and read-only `/me/account`.
- **Inspect (`/admin/members/{id}`):** Shows quota, active loans (w/ desk renew trigger), history, cooldowns, fines, and reservations.

### 3.4 Circulation Desk — Checkout (`LMS-007`) & Return (`LMS-010`)
- **Checkout (`/desk/checkout`):** Enter `memberId` (personal ID card required — `BR-016`) and `copyBarcode`. Click **Preview** to evaluate all circulation eligibility rules simultaneously (including `SUSPENDED`, overdue loan, unpaid fine, quota `3`/`7`, `referenceOnly`, copy status, duplicate active loan on same ISBN, `READY` hold ownership, and `30`-day post-renewal cooldown). Click **Confirm Checkout** to create a `30`-day loan atomically.
- **Return (`/desk/return`):** Enter `copyBarcode`, preview, and confirm. Closes the loan, computes any `0.25 TRY/day` overdue fine atomically (`BR-007`..`BR-010`), displays `firstAllowedBorrowDate` on the receipt when returning a renewed loan (`BR-006`, `REV-S3-016`), and fires the GoF Observer `BookReturnedEvent`:
  - If a `WAITING` FIFO queue exists → promotes pos `1` to `READY` (`holdUntil = today + 3 days`), marks copy `RESERVED`, and sends an in-app `HOLD_READY` notification (`LMS-017`).
  - Otherwise → transitions copy `LOANED -> AVAILABLE`.

### 3.5 Reservation Queue & Hold Expiry (`LMS-017`, `LMS-012` — `/desk/reservations`)
Lists open (`WAITING`, `READY`) and terminal (`FULFILLED`, `CANCELLED`, `EXPIRED`) reservations with filter tabs.
- **Reserve on Behalf (`POST /desk/reservations`):** Librarians may place a FIFO hold on behalf of an eligible member directly from the desk form (`UC-08`, `REV-S3-012`).
- **Cancel:** Cancels any open hold (`closedBy = librarian`), compacts queue positions, and promotes the next `WAITING` member (or releases copy to `AVAILABLE`).
- **Run Hold Expiry Check:** Uses the injected `Clock` to expire `READY` holds past `holdUntil` (`WAITING` never expires), generating `HOLD_EXPIRED` notifications and promoting the next waiting member.

| Desktop (`1440×900`) | Mobile (`390×844`) |
|---|---|
| ![Desk Reservations 1440px](images/ui/ui-reservations-1440.png) | ![Desk Reservations 390px](images/ui/ui-reservations-390.png) |

### 3.6 Overdue Fines Ledger, Sync & Settlement (`LMS-009`, `LMS-011`)
- **Ledger (`/desk/fines`):** Lists `UNPAID`, `PAID`, and `WAIVED` fines with **Sync Active Overdue Fines** (`POST /desk/fines/sync`, idempotent).
- **Pay or Waive (`/desk/fines/{fineId}/settle`):** Allowed **only** on closed loans (`RETURNED`/`LOST`, `BR-010`). Active-loan fines show a `BR-010` warning banner with settlement buttons hidden. Records `settledOn`, `settledBy`, and recomputes whether the member's `BR-011` block is cleared.

![Fine Settlement — Desktop 1440px](images/ui/ui-fine-settle-1440.png)

### 3.7 Actionable Overdue & Unpaid Report (`LMS-021` — `/admin/reports/overdue`)
Lists all overdue active loans ordered by `overdueDays` descending alongside `UNPAID` fines, with quick action links directly to `/desk/return`, `/desk/fines/{id}/settle`, and `/admin/members/{id}`. KPI totals match `/admin/dashboard` exactly.

![Overdue and Unpaid Report — Desktop 1440px](images/ui/ui-overdue-report-1440.png)

---

## 4. Member Self-Service Workflows (`ROLE_MEMBER`)

- **My Account (`/me/account`):** Displays your own profile (IDOR-safe via `@AuthenticationPrincipal`), active loans (with **Renew** trigger when eligible — `BR-004`/`BR-005`), loan history, active `30`-day post-renewal cooldown dates (`BR-006`), fines (`UNPAID`/`PAID`/`WAIVED`), and open reservations (with **Cancel** button).
- **Reserve a Book (`/catalog/{isbn13}`):** Offered only when `referenceOnly == false`, `0` copies are `AVAILABLE`, and you hold no active loan or open reservation on the title (`BR-012`).
- **Renew a Loan (`POST /me/loans/{loanId}/renew`):** Extends once (`renewalCount: 0 -> 1`, `dueDate = checkoutDate + 60`) if non-overdue, unblocked (`BR-011`), and no open `WAITING`/`READY` reservation exists on the title (`BR-004`). Returning a renewed loan triggers the `30`-day cooldown (`BR-006`).
- **Hold Notifications (`/me/notifications`):** In-app messages only (`CON-004`: `HOLD_READY`, `HOLD_EXPIRED`, `RESERVATION_CANCELLED`) with unread badge counter in the navbar and **Mark as Read** action.

| Member Account Desktop (`1440×900`) | Member Account Mobile (`390×844`) |
|---|---|
| ![My Account 1440px](images/ui/ui-member-account-1440.png) | ![My Account 390px](images/ui/ui-member-account-390.png) |

![Hold Notifications — Desktop 1440px](images/ui/ui-notifications-1440.png)

---

## 5. ADU Library Business Rules Quick Reference (`BR-001`..`BR-018`)

| Rule | Policy Summary |
|---|---|
| `BR-002` / `BR-003` | Quotas: `ACADEMIC_STAFF = 7`, `ADMINISTRATIVE_STAFF = 3`, `STUDENT = 3`; standard loan period = **`30` days** for all types. |
| `BR-004` / `BR-005` / `BR-006` | Max **`1` renewal** (`+30` d → `checkout + 60`); blocked if overdue or reserved; **`30`-day post-renewal re-borrow cooldown** after return. |
| `BR-007` / `BR-008` / `BR-009` | Zero grace period; **`0.25 TRY/day`** overdue fine with **no cap**. |
| `BR-010` / `BR-011` | Fines settled (`PAID`/`WAIVED`) only after loan closes; any overdue loan, unpaid fine, or `SUSPENDED` status blocks borrow/renew/reserve. |
| `BR-012` / `BR-013` / `BR-014` | Title-level FIFO queue when `0` `AVAILABLE`; `3`-day `READY` pickup window w/ in-app notification; `referenceOnly` books cannot be loaned or reserved. |
| `BR-016` / `BR-017` / `BR-018` | Personal ID card required (no proxy borrowing); single `ACTIVE` loan per physical copy; 100% synthetic `@synthetic.lms.local` data. |

---

## 6. Known `v1.0` Scope Exclusions (Deferred to `v1.1` per `DEC-34`)

- **`LMS-016`:** Lost-copy petition & runtime `2×` valuation compensation UI (`DEC-31` Option A3 design documented in `SPIKE_LMS-008.md`).
- **`LMS-018`:** Public unauthenticated guest catalog portal.
- **`LMS-019`:** CSV export of overdue and inventory reports (on-screen actionable report delivered in `LMS-021`).
- **`LMS-020`:** Optional online Open Library ISBN lookup helper (offline manual entry delivered in `LMS-005`).
