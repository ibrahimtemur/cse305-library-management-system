<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Directory index and regeneration commands for Sprint 1 and Sprint 2 SSD and DCD Mermaid diagrams under docs/03-design/images.
-->
# Sprint 1 + Sprint 2 Design Diagrams (`docs/03-design/images`)

Contains the Mermaid source files (`*.mmd`) and their pre-rendered vector (`*.svg`) and high-resolution raster (`*.png`) exports embedded in [`../SPRINT1_SSD.md`](../SPRINT1_SSD.md), [`../SPRINT2_SSD.md`](../SPRINT2_SSD.md), [`../SPRINT1_DCD.md`](../SPRINT1_DCD.md), [`../SPRINT2_DCD.md`](../SPRINT2_DCD.md), [`../../04-sprints/sprint-1/HW03_Sprint1.md`](../../04-sprints/sprint-1/HW03_Sprint1.md), and [`../../04-sprints/sprint-2/HW04_Sprint2.md`](../../04-sprints/sprint-2/HW04_Sprint2.md).

## Files in This Directory (15 Diagrams)

| Diagram Base Name | Sprint | Type | Description |
|---|---|---|---|
| `ssd-lms-003-login-rbac` | 1 | `sequenceDiagram` | Black-box SSD for `LMS-003` authentication, role landing redirects, `ROLE_LIBRARIAN`/`ROLE_MEMBER` RBAC, and `BR-011` `SUSPENDED` member circulation block (`UC-02`, `UC-10`). |
| `ssd-lms-004-catalog-search` | 1 | `sequenceDiagram` | Black-box SSD for `LMS-004` catalog search, category/availability filtering, pagination, and book detail lookup (`UC-01`). |
| `ssd-lms-005a-book-crud` | 1 | `sequenceDiagram` | Black-box SSD for `LMS-005` librarian Book create, update, and safe-delete integrity guard (`UC-03`). |
| `ssd-lms-005b-copy-lifecycle` | 1 | `sequenceDiagram` | Black-box SSD for `LMS-005` copy registration, GoF `BookCopyState` manual transitions, locked statuses, and `BR-017` closed-`LOST` loan guard (`UC-03`, `BR-017`). |
| `ssd-lms-006-member-management` | 2 | `sequenceDiagram` | Black-box SSD for `LMS-006` synthetic member registration (`BR-018`), immutable `memberType` update (`REV-S2-001`), suspend/reactivate, and `ACT-S2-01` live `BR-011` guard (`UC-04`). |
| `ssd-lms-007-desk-checkout` | 2 | `sequenceDiagram` | Black-box SSD for `LMS-007` checkout eligibility preview, 10-rule `CheckoutViolationCode` matrix, `BR-006` cooldown, `BR-014` `referenceOnly`, and transactional `AVAILABLE -> LOANED` (`UC-05`). |
| `ssd-lms-009-overdue-fines` | 2 | `sequenceDiagram` | Black-box SSD for `LMS-009` dynamic `/desk/fines` ledger, uncapped `0.25 TRY/day` accrual, `BR-015` `LOST` freeze, and idempotent `POST /desk/fines/sync` (`UC-07`). |
| `ssd-lms-010-desk-return` | 2 | `sequenceDiagram` | Black-box SSD for `LMS-010` desk return preview, `ReturnRejectionCode` guards, GoF `LOANED -> AVAILABLE`, and atomic fine assessment (`UC-06`). |
| `ssd-lms-013-self-service-inspection` | 2 | `sequenceDiagram` | Black-box SSD for `LMS-013` IDOR-safe `/me/account`, librarian `/admin/members/{id}` inspection, and `ACT-S2-03` offline custom `error.html` (`UC-09`). |
| `dcd-1-domain-persistence` | 1+2 | `classDiagram` | White-box DCD-1 for `edu.adu.lms.domain.*`, `domain.enums.*`, `AccountCredential`, and all 8 Spring Data JPA repositories with Sprint 2 queries. |
| `dcd-2a-web-application-security` | 1+2 | `classDiagram` | White-box DCD-2a for Sprint 1 web/catalog/book-admin layers plus updated `SecurityConfig`, `MemberCirculationGuard` (`ACT-S2-01`), and cleaned `LmsUserPrincipal` (`REV-S2-006`). |
| `dcd-2b-gof-book-copy-state` | 1+2 | `classDiagram` | White-box DCD-2b for the GoF `BookCopyState` hierarchy, `BookCopyStates`, `BookCopy`, `CopyLifecycleService`, and Sprint 2 callers `CheckoutService`/`ReturnService`. |
| `dcd-3a-member-admin` | 2 | `classDiagram` | White-box DCD-3a for `MemberAdminController`, `MemberAdminService`, `MemberForm`, `MemberSpecifications`, `MemberStats`, and 7 member exceptions (`LMS-006`). |
| `dcd-3b-checkout-return` | 2 | `classDiagram` | White-box DCD-3b for `CirculationDeskController`, `ReturnController`, `CheckoutService`, `ReturnService`, `LoanPolicy`, DTOs, and rejection/violation codes (`LMS-007`, `LMS-010`). |
| `dcd-3c-fines-account` | 2 | `classDiagram` | White-box DCD-3c for `FinesController`, `OverdueFineService`, `FineCalculator`, ledger/sync DTOs, `MemberAccountController`, `MemberAccountService`, and `MemberAccountView` (`LMS-009`, `LMS-013`). |

> **File Header Note:** The `.mmd` source files carry the mandatory CSE305 authorship header using Mermaid `%%` comments. Vector (`*.svg`) and raster (`*.png`) outputs are generated directly from these sources.

## Regeneration Commands (PowerShell from Repository Root)

```powershell
$diagrams = @(
  'ssd-lms-003-login-rbac',
  'ssd-lms-004-catalog-search',
  'ssd-lms-005a-book-crud',
  'ssd-lms-005b-copy-lifecycle',
  'ssd-lms-006-member-management',
  'ssd-lms-007-desk-checkout',
  'ssd-lms-009-overdue-fines',
  'ssd-lms-010-desk-return',
  'ssd-lms-013-self-service-inspection',
  'dcd-1-domain-persistence',
  'dcd-2a-web-application-security',
  'dcd-2b-gof-book-copy-state',
  'dcd-3a-member-admin',
  'dcd-3b-checkout-return',
  'dcd-3c-fines-account'
)

foreach ($name in $diagrams) {
  npx --yes @mermaid-js/mermaid-cli -i "docs/03-design/images/$name.mmd" -o "docs/03-design/images/$name.svg" -b white
  npx --yes @mermaid-js/mermaid-cli -i "docs/03-design/images/$name.mmd" -o "docs/03-design/images/$name.png" -b white -s 2
}
```

## Sprint 3 & `v1.0` Final Release Additions (`10` Diagrams)

| Diagram Base Name | Sprint | Type | Description |
|---|---|---|---|
| `domain-model-v1` | v1.0 | `classDiagram` | Updated `v1.0` domain model (`8` entities incl. `Notification`, `7` enums / `24` values; HW01 diagram remains frozen). |
| `ssd-lms-017-reservation-promotion` | 3 | `sequenceDiagram` | Black-box SSD-10 for `LMS-017` FIFO reservation placement, GoF Observer return promotion, `HOLD_READY` notification, and pos-1 checkout fulfillment. |
| `ssd-lms-012-cancel-expire-hold` | 3 | `sequenceDiagram` | Black-box SSD-11 for `LMS-012` member/desk cancellation and `Clock`-injected 3-day hold expiry. |
| `ssd-lms-011-fine-settlement` | 3 | `sequenceDiagram` | Black-box SSD-12 for `LMS-011` desk `PAID`/`WAIVED` settlement, closed-loan `BR-010` guard, and `BR-011` unblock status. |
| `ssd-lms-014-loan-renewal` | 3 | `sequenceDiagram` | Black-box SSD-13 for `LMS-014` once-only loan renewal, `BR-004` reserved guard, `BR-005` max-1, and IDOR `403`. |
| `ssd-lms-015-021-dashboard-reports` | 3 | `sequenceDiagram` | Black-box SSD-14 for `LMS-015` dashboard KPIs and `LMS-021` overdue/unpaid report parity via `FineSummaryService`. |
| `dcd-4a-v1-domain-notifications` | 3 | `classDiagram` | White-box DCD-4a for Option B3 `Reservation`, `Notification`, `ReservationStatus`, `NotificationType`, repositories, and `NaturalIdGenerator`. |
| `dcd-4b-reservations-observer` | 3 | `classDiagram` | White-box DCD-4b for GoF Observer `BookReturnedEvent`/`Listener`, `ReservationService`, `ReservationExpiryService`, `NotificationService`, and controllers. |
| `dcd-4c-fines-settlement-renewal` | 3 | `classDiagram` | White-box DCD-4c for `FineSummaryService`, `FineSettlementService`, `FinesController`, `LoanRenewalService`, and `LoanRenewalController`. |
| `dcd-4d-dashboard-reports` | 3 | `classDiagram` | White-box DCD-4d for `DashboardService`, `DashboardController`, `OperationalReportService`, and `ReportController` (replacing `RoleLandingController`). |
