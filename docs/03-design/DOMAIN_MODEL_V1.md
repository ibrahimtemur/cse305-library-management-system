<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Updated v1.0 domain model documentation and HW01-to-v1.0 delta summary (HW01 diagram remains frozen).
-->
# Domain Model — `v1.0` Final Release (`HW05`)

- **Frozen HW01 Baseline:** [`docs/01-proposal/images/domain-model.mmd`](../01-proposal/images/domain-model.mmd) (left byte-identical for academic traceability)
- **Updated `v1.0` Model:** [`images/domain-model-v1.mmd`](images/domain-model-v1.mmd) · [`.svg`](images/domain-model-v1.svg) · [`.png`](images/domain-model-v1.png)
- **Design Decision:** `DEC-31` Option B3 (`SPIKE_LMS-008.md`) & `DEC-34` (`v1.0` scope)

![ADU LMS Domain Model v1.0](images/domain-model-v1.svg)

## HW01 → `v1.0` Delta Summary

| Model Element | HW01 Conceptual Baseline | `v1.0` Implemented Release | Rationale / Story |
|---|---|---|---|
| **Domain Entities** | `7` (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) | **`8`** (+ **`Notification`**) | In-app hold notifications (`CON-004`, `LMS-017`, `LMS-012`) |
| **Domain Enumerations** | `6` enums / **`18`** values | **`7`** enums / **`24`** values (`21` HW01 + `3` `NotificationType`) | `ReservationStatus` expanded (`WAITING`, `READY`, `FULFILLED`, `CANCELLED`, `EXPIRED`); `NotificationType` added (`HOLD_READY`, `HOLD_EXPIRED`, `RESERVATION_CANCELLED`) |
| **`Reservation` Fields** | `reservationId`, `queuePosition`, `status`, `createdOn`, `readyOn`, `holdUntil` | + `closedOn`, `closedBy` (`Librarian`), `fulfilledLoan` (`Loan`), nullable `queuePosition`, technical `openMemberBookKey` | Audit trail, queue compaction, and H2-portable unique guard for max 1 open hold per `(member, book)` |
| **`Loan` Technical Guard** | `loanId`..`compensationAmount [derived]` | + `activeCopyBarcode` (nullable unique) | Enforces `BR-017` single `ACTIVE` loan per copy portably in H2 (`DEC-27`) |
| **Technical Security Table** | Out of conceptual scope | `account_credentials` (`AccountCredential`, `AccountType`) | Separate BCrypt storage preserving zero passwords in seed JSON (`DEC-29`, `OPEN-05`) |
| **Deferred to `v1.1`** | Lost-copy compensation settlement | `LostCompensation` + `CompensationStatus` (Option A3) | Design documented in `SPIKE_LMS-008.md`; deferred with `LMS-016` (`DEC-34`) |
