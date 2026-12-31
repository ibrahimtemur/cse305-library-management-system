<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 3 white-box Design Class Diagrams (DCD-4a..DCD-4d) completing the v1.0 architecture view set.
-->
# Sprint 3 Design Class Diagrams (DCD) — `v1.0` Final Release

This document adds four cohesive white-box **Design Class Diagrams (`DCD-4a`..`DCD-4d`)** documenting all Sprint 3 classes under `src/main/java/edu/adu/lms/**`, complementing the six Sprint 1+2 views in [`SPRINT2_DCD.md`](SPRINT2_DCD.md) (`DCD-1`..`DCD-3c`).

## Complete `v1.0` DCD View Index (`10` Views)

| Diagram | Sprint | Key Scope | Exports |
|---|---|---|---|
| **DCD-1..DCD-3c** | 1+2 | Core domain, security, GoF `BookCopyState`, member admin, checkout/return, fine calculator, member self-service | [`SPRINT2_DCD.md`](SPRINT2_DCD.md) |
| **DCD-4a** | **3 (New)** | Option B3 `Reservation`, `Notification`, `ReservationStatus` (5 values), `NotificationType` (3 values), repositories, `NaturalIdGenerator` (`ACT-S3-01`, `ACT-S3-03`), `BookCopyRepository` and `ReservationRepository` scalar queries for book-first locking (`80d06ba`, REV-S3-002/005) | [`dcd-4a-v1-domain-notifications.svg`](images/dcd-4a-v1-domain-notifications.svg) · [`.png`](images/dcd-4a-v1-domain-notifications.png) |
| **DCD-4b** | **3 (New)** | GoF Observer `BookReturnedEvent`/`BookReturnedEventListener`, `ReservationService`, `ReservationExpiryService`, `ReservationExpiryScheduler`, `NotificationService`, controllers & `GlobalNavigationAdvice`, `DeskReservationController.placeReservationForMember` (`80d06ba`, REV-S3-012) | [`dcd-4b-reservations-observer.svg`](images/dcd-4b-reservations-observer.svg) · [`.png`](images/dcd-4b-reservations-observer.png) |
| **DCD-4c** | **3 (New)** | `FineSettlementService`, `FineSummaryService` (`ACT-S3-02`), `FinesController`, `LoanRenewalService`, `LoanRenewalController` (`LMS-011`, `LMS-014`), `FineRepository.findByFineIdForUpdate` and `LoanRepository` locking and duplicate-ISBN queries (`80d06ba`, REV-S3-003/004/007) | [`dcd-4c-fines-settlement-renewal.svg`](images/dcd-4c-fines-settlement-renewal.svg) · [`.png`](images/dcd-4c-fines-settlement-renewal.png) |
| **DCD-4d** | **3 (New)** | `DashboardService`, `DashboardController`, `OperationalReportService`, `ReportController` (`LMS-015`, `LMS-021`; replacing `RoleLandingController`) | [`dcd-4d-dashboard-reports.svg`](images/dcd-4d-dashboard-reports.svg) · [`.png`](images/dcd-4d-dashboard-reports.png) |

---

## 1. DCD-4a — `v1.0` Domain Extensions, Notifications & Natural ID Generator

![DCD-4a Domain Extensions and Notifications](images/dcd-4a-v1-domain-notifications.svg)

## 2. DCD-4b — GoF Observer Hold Promotion & Reservation Subsystem

![DCD-4b Reservations and Observer](images/dcd-4b-reservations-observer.svg)

## 3. DCD-4c — Fine Settlement, Shared KPI Summary & Loan Renewal

![DCD-4c Fine Settlement and Loan Renewal](images/dcd-4c-fines-settlement-renewal.svg)

## 4. DCD-4d — Operational Dashboard KPIs & Overdue Report

![DCD-4d Dashboard and Overdue Reports](images/dcd-4d-dashboard-reports.svg)
