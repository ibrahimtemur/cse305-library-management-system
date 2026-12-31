<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 3 black-box System Sequence Diagrams (SSD-10..SSD-14) with full v1.0 SSD-1..SSD-14 traceability matrix.
-->
# Sprint 3 System Sequence Diagrams (SSD) — `v1.0` Final Release

This document presents the five black-box **System Sequence Diagrams (SSDs)** for the Sprint 3 increment (`LMS-017`, `LMS-012`, `LMS-011`, `LMS-014`, `LMS-015`, `LMS-021`) together with the complete `v1.0` traceability index linking back to Sprint 1 ([`SPRINT1_SSD.md`](SPRINT1_SSD.md)) and Sprint 2 ([`SPRINT2_SSD.md`](SPRINT2_SSD.md)).

## Complete `v1.0` SSD Traceability Index (`SSD-1`..`SSD-14`)

| Diagram | Sprint | Story | Frozen Use Case(s) | Exports |
|---|---|---|---|---|
| **SSD-1:** Login, RBAC & Suspension Guard | 1 | `LMS-003` | `UC-02`, `UC-10` | [`ssd-lms-003-login-rbac.svg`](images/ssd-lms-003-login-rbac.svg) · [`.png`](images/ssd-lms-003-login-rbac.png) |
| **SSD-2:** Catalog Search, Filter & Detail | 1 | `LMS-004` | `UC-01` | [`ssd-lms-004-catalog-search.svg`](images/ssd-lms-004-catalog-search.svg) · [`.png`](images/ssd-lms-004-catalog-search.png) |
| **SSD-3:** Librarian Book CRUD & Safe Delete | 1 | `LMS-005` (`a`) | `UC-03` | [`ssd-lms-005a-book-crud.svg`](images/ssd-lms-005a-book-crud.svg) · [`.png`](images/ssd-lms-005a-book-crud.png) |
| **SSD-4:** Copy Registration & Lifecycle | 1 | `LMS-005` (`b`) | `UC-03` | [`ssd-lms-005b-copy-lifecycle.svg`](images/ssd-lms-005b-copy-lifecycle.svg) · [`.png`](images/ssd-lms-005b-copy-lifecycle.png) |
| **SSD-5:** Member Management & Live Guard | 2 | `LMS-006` | `UC-04` | [`ssd-lms-006-member-management.svg`](images/ssd-lms-006-member-management.svg) · [`.png`](images/ssd-lms-006-member-management.png) |
| **SSD-6:** Transactional Desk Checkout | 2 | `LMS-007` | `UC-05` | [`ssd-lms-007-desk-checkout.svg`](images/ssd-lms-007-desk-checkout.svg) · [`.png`](images/ssd-lms-007-desk-checkout.png) |
| **SSD-7:** Overdue Detection & Fine Sync | 2 | `LMS-009` | `UC-06`, `UC-09`, `UC-11` | [`ssd-lms-009-overdue-fines.svg`](images/ssd-lms-009-overdue-fines.svg) · [`.png`](images/ssd-lms-009-overdue-fines.png) |
| **SSD-8:** Transactional Desk Return | 2 | `LMS-010` | `UC-06` | [`ssd-lms-010-desk-return.svg`](images/ssd-lms-010-desk-return.svg) · [`.png`](images/ssd-lms-010-desk-return.png) |
| **SSD-9:** Self-Service & Member Inspection | 2 | `LMS-013` | `UC-10`, `UC-04` | [`ssd-lms-013-self-service-inspection.svg`](images/ssd-lms-013-self-service-inspection.svg) · [`.png`](images/ssd-lms-013-self-service-inspection.png) |
| **SSD-10:** FIFO Reservation & Observer Hold Promotion | 3 | `LMS-017` | `UC-08`, `UC-06`, `UC-05` | [`ssd-lms-017-reservation-promotion.svg`](images/ssd-lms-017-reservation-promotion.svg) · [`.png`](images/ssd-lms-017-reservation-promotion.png) |
| **SSD-11:** Reservation Cancel & 3-Day Hold Expiry | 3 | `LMS-012` | `UC-08` | [`ssd-lms-012-cancel-expire-hold.svg`](images/ssd-lms-012-cancel-expire-hold.svg) · [`.png`](images/ssd-lms-012-cancel-expire-hold.png) |
| **SSD-12:** Desk Fine Payment & Waiver | 3 | `LMS-011` | `UC-09` | [`ssd-lms-011-fine-settlement.svg`](images/ssd-lms-011-fine-settlement.svg) · [`.png`](images/ssd-lms-011-fine-settlement.png) |
| **SSD-13:** Once-Only Loan Renewal w/ Reserved Guard | 3 | `LMS-014` | `UC-07` | [`ssd-lms-014-loan-renewal.svg`](images/ssd-lms-014-loan-renewal.svg) · [`.png`](images/ssd-lms-014-loan-renewal.png) |
| **SSD-14:** Operational Dashboard & Overdue Report | 3 | `LMS-015`, `LMS-021` | `UC-11` | [`ssd-lms-015-021-dashboard-reports.svg`](images/ssd-lms-015-021-dashboard-reports.svg) · [`.png`](images/ssd-lms-015-021-dashboard-reports.png) |

---

## 1. SSD-10 — FIFO Reservation, Observer Hold Promotion & Pickup (`LMS-017`)

![SSD-10 LMS-017 Reservation and Hold Promotion](images/ssd-lms-017-reservation-promotion.svg)

## 2. SSD-11 — Reservation Cancellation & 3-Day Hold Expiry (`LMS-012`)

![SSD-11 LMS-012 Cancel and Expire Hold](images/ssd-lms-012-cancel-expire-hold.svg)

## 3. SSD-12 — Desk Fine Payment & Waiver (`LMS-011`)

![SSD-12 LMS-011 Fine Settlement](images/ssd-lms-011-fine-settlement.svg)

## 4. SSD-13 — Once-Only Loan Renewal w/ Reserved Guard (`LMS-014`)

![SSD-13 LMS-014 Loan Renewal](images/ssd-lms-014-loan-renewal.svg)

## 5. SSD-14 — Operational Dashboard KPIs & Overdue Report (`LMS-015`, `LMS-021`)

![SSD-14 LMS-015 and LMS-021 Dashboard and Reports](images/ssd-lms-015-021-dashboard-reports.svg)
