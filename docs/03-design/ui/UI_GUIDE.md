<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Authoritative UI design guide mapping Stitch prototypes to backlog stories, design tokens, responsive rules, and Thymeleaf fragments.
-->
# UI Design Guide — CSE305 Library Management System

- **Project:** ADU Library Management System (`edu.adu.lms`)
- **Authors:** Ibrahim Temur (`231805033` — Product Owner & UI Designer), Omer Faruk Kuş (`231805026` — Scrum Master)
- **Design Tool:** Stitch MCP (`projects/4814545891036590926`, Design System `assets/4525695073997977435` — *ADU LMS Academic Blue & Teal*)
- **Target Architecture:** Spring Boot 3.5.16 + Spring MVC + Thymeleaf (server-rendered HTML5 + reusable `th:replace` fragments)
- **Status:** UI prototypes exported and documented; **18/22 screens implemented offline (`v1.0` MVP+)** across Sprint 1 (`LMS-003`, `LMS-004`, `LMS-005`), Sprint 2 (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`, offline `< 1024px` drawer & custom `error.html`), and Sprint 3 (`LMS-017`, `LMS-012`, `LMS-011`, `LMS-014`, `LMS-015`, `LMS-021`) using `25` Thymeleaf templates and `3` local static assets (`lms.css`, `sidebar.js`, `favicon.svg` — `0` external CDNs, `NFR-004`); `4` stretch screens (`LMS-016`, `LMS-018`, `LMS-019`, `LMS-020`) deferred to `v1.1` per `DEC-34`.

---

## 1. Design Philosophy & Scope

The ADU Library Management System UI is designed around an **academic minimal, high-clarity circulation desk aesthetic**. Librarians perform rapid lookup, checkout, return, fine settlement, and lost-copy operations under institutional rules (`BR-001`..`BR-018`), while students, academic staff, administrative staff, and guests need frictionless catalog discovery and transparent visibility into loans, due dates, 30-day post-renewal cooldowns, fines, and hold queues.

- **Single Visual Identity:** Every screen shares one color palette (`#1E3A5F` Deep Blue + `#0F766E` Teal + `#F8FAFC`/`#FFFFFF` neutral surfaces), one font family (`Inter`), one 8 px corner-radius scale (`ROUND_EIGHT`), and one semantic status badge grammar.
- **Role-Based Navigation Shells (`BR-001`):**
  1. **Librarian Desktop Shell (`ROLE_LIBRARIAN`):** Fixed `240px` left sidebar (`#1E3A5F`) + `64px` white top bar with breadcrumb, active librarian pill (`syn-lib-0001`), and Logout button.
  2. **Member Top Navbar Shell (`ROLE_MEMBER`):** `64px` white horizontal navbar with brand mark, links (`Catalog`, `My Account`, `Hold Notifications`), unread counter badge, member identity pill (`SYN-STU-0001`), and Logout button.
  3. **Guest Top Navbar Shell (`ROLE_GUEST`):** `64px` white horizontal navbar with brand mark, `Guest Read-Only Mode (BR-001)` badge, and `Sign In` CTA — exposing zero member, loan, or fine data.
  4. **Authentication Shell (Public):** Centered `460px` card on `#F8FAFC` background with Deep Blue top accent band.
- **Coverage:** **22 desktop prototypes** covering all **18 UI-bearing user stories** out of the 21 stories in [`PRODUCT_BACKLOG.md`](../../02-inception/PRODUCT_BACKLOG.md) (`LMS-001`, `LMS-002`, and `LMS-008` are backend/design-spike stories without UI screens).
- **Desktop Exports + Responsive Breakpoints:** Per team decision, Stitch exports were generated at desktop (`2560px` viewport capture) to conserve quota while mobile and tablet responsiveness is specified via CSS Grid/Flexbox breakpoints in Section 5.

---

## 2. Complete Screen Inventory (Story & Sprint Mapping)

| # | Screen Name | Story ID(s) | Sprint | MoSCoW | Target Role(s) | Proposed Route | Exported HTML & PNG |
|---|---|---|---|---|---|---|---|
| 1 | Login Portal | `LMS-003` | S1 | Must | Public / All | `GET /login` | [HTML](sprint-1/LMS-003-login.html) · [PNG](sprint-1/LMS-003-login.png) |
| 2 | Catalog Search & Filters | `LMS-004` | S1 | Must | Librarian, Member | `GET /catalog` | [HTML](sprint-1/LMS-004-catalog-search.html) · [PNG](sprint-1/LMS-004-catalog-search.png) |
| 3 | Book Detail (`referenceOnly` badge) | `LMS-004` | S1 | Must | Librarian, Member | `GET /catalog/{isbn13}` | [HTML](sprint-1/LMS-004-book-detail.html) · [PNG](sprint-1/LMS-004-book-detail.png) |
| 4 | Book Add / Edit Form | `LMS-005` | S1 | Must | Librarian | `GET /admin/books/new`, `/edit` | [HTML](sprint-1/LMS-005-book-form.html) · [PNG](sprint-1/LMS-005-book-form.png) |
| 5 | Copy Registration & Lifecycle | `LMS-005` | S1 | Must | Librarian | `GET /admin/books/{isbn13}/copies` | [HTML](sprint-1/LMS-005-copy-management.html) · [PNG](sprint-1/LMS-005-copy-management.png) |
| 6 | Member Directory & Search | `LMS-006` | S2 | Must | Librarian | `GET /admin/members` | [HTML](sprint-2/LMS-006-member-list.html) · [PNG](sprint-2/LMS-006-member-list.png) |
| 7 | Member Form & Suspension Control | `LMS-006` | S2 | Must | Librarian | `GET /admin/members/new`, `/{id}/edit` | [HTML](sprint-2/LMS-006-member-form-suspension.html) · [PNG](sprint-2/LMS-006-member-form-suspension.png) |
| 8 | Circulation Desk Checkout | `LMS-007` | S2 | Must | Librarian | `GET /desk/checkout` | [HTML](sprint-2/LMS-007-desk-checkout.html) · [PNG](sprint-2/LMS-007-desk-checkout.png) |
| 9 | Circulation Desk Return | `LMS-010` | S2 | Must | Librarian | `GET /desk/return` | [HTML](sprint-2/LMS-010-desk-return.html) · [PNG](sprint-2/LMS-010-desk-return.png) |
| 10 | Overdue Loans & Fines List | `LMS-009` | S2 | Must | Librarian | `GET /desk/fines` | [HTML](sprint-2/LMS-009-overdue-fines.html) · [PNG](sprint-2/LMS-009-overdue-fines.png) |
| 11 | Member Self-Service ("My Account") | `LMS-013` | S2 | Must | Member | `GET /me/account` | [HTML](sprint-2/LMS-013-my-account.html) · [PNG](sprint-2/LMS-013-my-account.png) |
| 12 | Librarian Member Inspection | `LMS-013` | S2 | Must | Librarian | `GET /admin/members/{id}` | [HTML](sprint-2/LMS-013-librarian-member-inspection.html) · [PNG](sprint-2/LMS-013-librarian-member-inspection.png) |
| 13 | Reservations & FIFO Queue | `LMS-017`, `LMS-012` | S3: commit (**Done**) | Should | Librarian | `GET /desk/reservations`, `POST /{id}/cancel`, `POST /expire` | [HTML](sprint-3/LMS-017-LMS-012-reservations-queue.html) · [PNG](sprint-3/LMS-017-LMS-012-reservations-queue.png) |
| 14 | Member Hold-Ready Notifications | `LMS-017` | S3: commit (**Done**) | Should | Member | `GET /me/notifications`, `POST /{id}/read` | [HTML](sprint-3/LMS-017-hold-notifications.html) · [PNG](sprint-3/LMS-017-hold-notifications.png) |
| 15 | Desk Fine Payment & Waiver | `LMS-011` | S3: commit (**Done**) | Should | Librarian | `GET /desk/fines/{fineId}/settle`, `POST /pay`, `POST /waive` | [HTML](sprint-3/LMS-011-fine-settlement.html) · [PNG](sprint-3/LMS-011-fine-settlement.png) |
| 16 | Operational Dashboard KPI Cards (`015a`) | `LMS-015` | S3: commit (**Done**) | Should | Librarian | `GET /admin/dashboard` | [HTML](sprint-3/LMS-015-dashboard-kpis.html) · [PNG](sprint-3/LMS-015-dashboard-kpis.png) |
| 17 | Actionable Overdue & Unpaid Report (`015b`) | `LMS-021` | S3: stretch (**Done**) | Should | Librarian | `GET /admin/reports/overdue` | [HTML](sprint-3/LMS-021-overdue-unpaid-report.html) · [PNG](sprint-3/LMS-021-overdue-unpaid-report.png) |
| 18 | Loan Renewal Flow (Reserved Guard) | `LMS-014` | S3: stretch (**Done**) | Should | Member, Librarian | `POST /me/loans/{loanId}/renew`, `POST /desk/loans/{loanId}/renew` | [HTML](sprint-3/LMS-014-loan-renewal.html) · [PNG](sprint-3/LMS-014-loan-renewal.png) |
| 19 | Lost-Copy Petition & 2x Valuation | `LMS-016` | Deferred (`v1.1`) | Should | Librarian | *(Not implemented in `v1.0`)* | [HTML](sprint-3/LMS-016-lost-copy-petition.html) · [PNG](sprint-3/LMS-016-lost-copy-petition.png) |
| 20 | Public Guest Catalog Portal | `LMS-018` | Deferred (`v1.1`) | Could | Guest (Unauth) | *(Not implemented in `v1.0`)* | [HTML](sprint-3/LMS-018-public-guest-catalog.html) · [PNG](sprint-3/LMS-018-public-guest-catalog.png) |
| 21 | CSV Report Exports | `LMS-019` | Deferred (`v1.1`) | Could | Librarian | *(Not implemented in `v1.0`)* | [HTML](sprint-3/LMS-019-csv-export.html) · [PNG](sprint-3/LMS-019-csv-export.png) |
| 22 | Open Library ISBN Lookup Helper | `LMS-020` | Deferred (`v1.1`) | Could | Librarian | *(Not implemented in `v1.0`)* | [HTML](sprint-3/LMS-020-isbn-lookup.html) · [PNG](sprint-3/LMS-020-isbn-lookup.png) |

**Summary Counts:**
- **Sprint 1 (Must):** `5` screens (`LMS-003`, `LMS-004`, `LMS-005`)
- **Sprint 2 (Must):** `7` screens (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`)
- **Sprint 3 Committed (Should):** `4` screens (`LMS-017`, `LMS-012`, `LMS-011`, `LMS-015`)
- **Sprint 3 Stretch (Should/Could):** `6` screens (`LMS-021`, `LMS-014`, `LMS-016`, `LMS-018`, `LMS-019`, `LMS-020`)
- **Total:** `22` screens (`22` `.html` + `22` `.png` = `44` exported files) across `18` UI stories.

---

## 3. Navigation Map & RBAC Boundaries (`BR-001`)

```mermaid
flowchart LR
    Entry(["Browser Entry /"]) --> GuestCat["Guest Catalog\n(LMS-018)"]
    Entry --> Login["Login Portal\n(LMS-003)"]
    GuestCat -->|"Sign In"| Login

    Login -->|"ROLE_MEMBER"| MemberNav["Member Top Navbar Shell"]
    Login -->|"ROLE_LIBRARIAN"| LibSide["Librarian Sidebar Shell"]

    subgraph Member["Member Self-Service (ROLE_MEMBER)"]
        MemberNav --> MemCat["Catalog Search & Detail\n(LMS-004)"]
        MemberNav --> MyAcct["My Account\n(LMS-013)"]
        MemberNav --> HoldNotif["Hold Notifications\n(LMS-017)"]
        MyAcct --> Renew["Loan Renewal\n(LMS-014)"]
    end

    subgraph Librarian["Librarian Operations (ROLE_LIBRARIAN)"]
        LibSide --> Dash["Dashboard KPIs\n(LMS-015)"]
        LibSide --> LibCat["Catalog Search & Detail\n(LMS-004)"]
        LibCat --> BookForm["Book Form / ISBN Lookup\n(LMS-005, LMS-020)"]
        LibCat --> CopyMgmt["Copy Lifecycle\n(LMS-005)"]
        LibSide --> Checkout["Desk Checkout\n(LMS-007)"]
        LibSide --> Return["Desk Return\n(LMS-010)"]
        LibSide --> Members["Member Directory\n(LMS-006)"]
        Members --> MemForm["Member Form & Suspend\n(LMS-006)"]
        Members --> MemInsp["Member Inspection\n(LMS-013)"]
        LibSide --> ResQueue["Reservations & Queue\n(LMS-017, LMS-012)"]
        LibSide --> Fines["Overdue & Fines\n(LMS-009)"]
        Fines --> Settle["Fine Payment / Waiver\n(LMS-011)"]
        Fines --> Lost["Lost-Copy Petition\n(LMS-016)"]
        LibSide --> Report["Overdue/Unpaid Report\n(LMS-021)"]
        Report --> Csv["CSV Export\n(LMS-019)"]
    end
```

**RBAC Rules Enforced in Navigation:**
- `ROLE_GUEST` cannot reach `/catalog`, `/me/**`, `/desk/**`, or `/admin/**` — protected endpoints redirect to `/login`.
- `ROLE_MEMBER` is blocked (`HTTP 403`) from `/desk/**` and `/admin/**`, and can only inspect their own `/me/**` profile (`LMS-013` AC-e).
- `SUSPENDED` members can sign in and inspect `/me/account` and `/me/notifications`, while borrow, renew (`LMS-014`), and reserve (`LMS-017`) triggers remain disabled/blocked (`BR-011`).

---

## 4. Design Tokens — Colors, Typography & Semantic Badges

### 4.1 Color Palette (`ADU LMS Academic Blue & Teal`)

| Token Role | Hex | Usage |
|---|---|---|
| `color-primary` | `#1E3A5F` | Sidebar background, primary CTA buttons (`Sign In`, `Confirm Checkout`, `Save Book`), brand header |
| `color-primary-hover` | `#162D4A` | Hover/active state on primary buttons and sidebar items |
| `color-secondary` | `#0F766E` | Accent CTAs (`+ Add New Book`, `+ Register Copy`, `Fetch from Open Library`, `Export CSV`), hold-ready highlights |
| `color-bg-page` | `#F8FAFC` | Main application canvas background |
| `color-bg-surface` | `#FFFFFF` | Cards, data tables, top navigation bar, modals |
| `color-bg-subtle` | `#F1F5F9` | Table header rows, inactive tabs, muted pill backgrounds |
| `color-border` | `#E2E8F0` | 1 px crisp card, input, and table cell dividers |
| `color-text-primary` | `#0F172A` | Headings, primary table cell text, form labels |
| `color-text-secondary` | `#475569` | Subtitles, metadata keys, helper text |
| `color-text-muted` | `#64748B` | Breadcrumbs, timestamps, disabled labels |

### 4.2 Semantic Status Badge Matrix

All badges share a consistent pill shape (`border-radius: 9999px`, `11px` uppercase bold `Inter`, `1px` subtle border):

| Semantic Family | Hex Accent / Bg / Text | Domain Values Covered |
|---|---|---|
| **Success (Green)** | `#16A34A` / `#DCFCE7` / `#166534` | `AVAILABLE`, `ACTIVE`, `PAID`, `READY`, `ON TIME`, `ELIGIBLE` |
| **Warning (Amber)** | `#D97706` / `#FEF3C7` / `#92400E` | `RESERVED`, `MAINTENANCE`, `WAITING`, `DUE SOON`, `COOLDOWN`, `RESERVE BLOCKED` |
| **Danger (Red)** | `#DC2626` / `#FEE2E2` / `#991B1B` | `OVERDUE`, `UNPAID`, `LOST`, `SUSPENDED`, `BLOCKED` |
| **Info (Blue)** | `#2563EB` / `#DBEAFE` / `#1E40AF` | `LOANED`, `REFERENCE ONLY (BR-014)`, `ACADEMIC_STAFF` |
| **Neutral (Slate)** | `#64748B` / `#F1F5F9` / `#334155` | `RETURNED`, `WAIVED`, `CANCELLED`, `EXPIRED`, `ADMINISTRATIVE_STAFF`, `STUDENT` |

### 4.3 Typography & Shape Scale

- **Font Family:** `'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif` (with `font-variant-numeric: tabular-nums` on ISBN-13s, `SYN-*` / `LMS-COPY-*` IDs, dates, and `TRY` monetary values).
- **Hierarchy:**
  - Page Title: `24px` (`1.5rem`), weight `700`, line-height `1.25`
  - Section / Card Heading: `18px` (`1.125rem`), weight `600`
  - Sub-card / Form Group Title: `15px` (`0.9375rem`), weight `600`
  - Body & Table Cell: `14px` (`0.875rem`), weight `400`
  - Table Column Header: `12px` (`0.75rem`), weight `600`, uppercase, tracking `0.05em`
  - Status Pill / Tag: `11px` (`0.6875rem`), weight `600`, uppercase
- **Shape & Spacing:** `8px` (`ROUND_EIGHT`) border radius on cards, inputs, alerts, and buttons; `24px` main container padding; `16px–24px` grid gap.

---

## 5. Responsive Breakpoint Rules (Mobile & Tablet Behavior)

While Stitch MCP prototypes were exported at desktop width (`2560px`), Spring MVC + Thymeleaf templates will implement three responsive breakpoints using standard CSS / utility classes:

| Breakpoint | Width Range | Layout Adaptation |
|---|---|---|
| **Desktop** | `>= 1024px` | Full `240px` fixed Librarian sidebar + `64px` top bar; multi-column workflow layouts (`LMS-007` 2-col, `LMS-015` 3x2 KPI grid, `LMS-016` 2-col stage cards, `LMS-018` 3-col catalog cards). |
| **Tablet** | `768px – 1023px` | Librarian sidebar collapses into a slide-over drawer triggered by a hamburger icon in the `64px` top bar; 3-column grids collapse to 2 columns; 2-column desk workflows remain side-by-side or stack smoothly below `900px`. |
| **Mobile** | `< 768px` | Top bar compacts to brand + drawer toggle + user icon; all multi-column grids (`LMS-015`, `LMS-018`, `LMS-019`) stack to `1` column; filter bars stack vertically with full-width inputs; wide data tables (`LMS-004`, `LMS-006`, `LMS-009`, `LMS-021`) wrap inside `overflow-x: auto` containers with sticky first ID/title column or switch to stacked key-value cards on narrow screens. |

---

## 6. Reusable Components & Thymeleaf Fragment Mapping

To eliminate HTML duplication when implementing Spring MVC views (`src/main/resources/templates/`), the shared Stitch UI primitives map directly to Thymeleaf fragments:

| Fragment Path | Thymeleaf Signature / Parameters | Reused Across Screens |
|---|---|---|
| `layout/base.html` | `layout(title, activeNav, roleShell, content)` | Master HTML5 wrapper importing `Inter`, shared CSS, and conditional Librarian vs. Member/Guest navigation shell |
| `fragments/sidebar.html` | `sidebar(activeNav)` | Fixed `240px` `#1E3A5F` Librarian sidebar (`Dashboard`, `Catalog`, `Desk Checkout`, `Desk Return`, `Members`, `Reservations`, `Fines & Overdue`, `Reports`) across all 15 librarian screens |
| `fragments/navbar.html` | `navbar(activeNav, unreadHoldCount)` | `64px` top bar for Librarian breadcrumbs/user pill, Member horizontal links (`LMS-004`, `LMS-013`, `LMS-014`, `LMS-017`), and Guest mode (`LMS-018`) |
| `fragments/status-badge.html` | `badge(status)` | Single mapping table rendering Green/Amber/Red/Blue/Slate pills for `BookCopy.status`, `Member.status`, `Loan.status`, `Fine.status`, `Reservation.status`, and `referenceOnly` |
| `fragments/kpi-card.html` | `kpiCard(label, value, subtext, tone, href)` | Operational dashboard (`LMS-015`), overdue summary strip (`LMS-009`, `LMS-021`), and CSV export counters (`LMS-019`) |
| `fragments/eligibility-banner.html` | `eligibilityBanner(member, checks)` | Borrowing eligibility & block status summary (`BR-002`, `BR-006`, `BR-011`, `BR-016`) shared by `LMS-007` checkout and `LMS-013` inspection |
| `fragments/fine-amount.html` | `fineAmount(amount, currency)` | Tabular-numeral `TRY` formatter (`0.25 TRY/day` uncapped) in `LMS-009`, `LMS-010`, `LMS-011`, `LMS-013`, `LMS-016`, `LMS-021` |
| `fragments/pagination.html` | `pagination(page, baseUrl)` | Server-driven Spring Data `Page<?>` controls in `LMS-004`, `LMS-006`, `LMS-009`, `LMS-018`, `LMS-021` |
| `fragments/flash-messages.html` | `flashMessages()` | Consistent `RedirectAttributes` success (teal/green), warning (amber), and validation/rule-violation error (red) banners across all POST forms |

---

## 7. Seed v2 Demo Metrics Alignment

All prototype figures in `LMS-004`, `LMS-006`, `LMS-009`, `LMS-015`, `LMS-017`, `LMS-019`, and `LMS-021` match the verified `data/seed/*.json` v2 counts (`REFERENCE_DATE = 2026-10-22`):
- **Books:** `782` (`779` circulating, `3` `referenceOnly`) across `11` categories
- **Copies:** `1,706` (`1,624` `AVAILABLE`, `59` `LOANED`, `15` `MAINTENANCE`, `5` `LOST`, `3` `RESERVED`)
- **Members:** `60` (`40` `STUDENT`, `10` `ACADEMIC_STAFF`, `10` `ADMINISTRATIVE_STAFF`; `55` `ACTIVE`, `5` `SUSPENDED`)
- **Librarians:** `3` (`syn-lib-0001`..`syn-lib-0003`, zero passwords in seed JSON)
- **Loans:** `164` (`59` `ACTIVE` [`15` overdue, `12` due soon `0..3d`, `32` on-time], `100` `RETURNED`, `5` `LOST`)
- **Fines:** `47` (`26` `UNPAID` totaling `187.50 TRY`, `16` `PAID`, `5` `WAIVED`)
- **Reservations:** `22` (`19` `WAITING`, `3` `READY` with `3`-day pickup window)
