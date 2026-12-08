<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-008 (Design spike: compensation tracking and reservation terminal states).
-->
# LMS-008 Progress Tracker — Design Spike: Compensation Tracking and Reservation Terminal States

- **Story:** `LMS-008` (Sprint 1, Must, 2 pts, 4.0 planned human h, Non-UI Spike)
- **Branch:** `feature/lms-008-design-spike` (branched from `develop`; **not** merged yet — awaiting PO review `T-008-4`)
- **Owner:** Omer Faruk Kuş (`231805026` — Scrum Master / Architect)
- **Reviewer:** Ibrahim Temur (`231805033` — Product Owner)
- **Status:** `In Progress` *(design spike authored and pushed; `T-008-4` PO review by Ibrahim Temur remains open)*
- **Approved Design Options:**
  - **Topic A (Lost-copy compensation tracking):** **Option A3** — Dedicated `LostCompensation` (`lost_compensations`) technical entity + `CompensationStatus` (`UNPAID`, `PAID`, `WAIVED`)
  - **Topic B (Reservation terminal states & history):** **Option B3** — Extended `ReservationStatus` (`FULFILLED`, `CANCELLED`, `EXPIRED`) + `DEC-27`-style `open_member_book_key` + dedicated `Notification` (`notifications`) entity

## Checklist & Milestones
- [x] Branch `feature/lms-008-design-spike` created from `develop`; local Git author set to `Omer Faruk Kuş`; Trello card `LMS-008` moved to `In Progress`
- [x] `T-008-1` — Analyse HW01 limitations (Omer Faruk Kuş — documented in `SPIKE_LMS-008.md` §1, ticked on Trello)
- [x] `T-008-2` — Write decision record (`DEC-31`) (Omer Faruk Kuş — recorded in `PROJECT_STATE.md`, ticked on Trello)
- [x] `T-008-3` — Draw reservation state diagram & ER diagram (Omer Faruk Kuş — Mermaid `stateDiagram-v2` & `erDiagram` in `SPIKE_LMS-008.md` §3, ticked on Trello)
- [ ] `T-008-4` — Review effect on `LMS-016` and `LMS-017` (Ibrahim Temur — remains open for PO review)
- [x] Update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`
- [x] Validate (`python tools/agile/validate_backlog.py` -> `OVERALL: PASS`), check headers/links, and verify `src/` & `pom.xml` untouched

## Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup & Trello | `70f2f83` | Created `feature/lms-008-design-spike` from `develop`, set local author (`Omer Faruk Kuş`), moved Trello `LMS-008` card to `In Progress`, initialized `LMS-008_PROGRESS.md` |
| 2 | Spike Document & Diagrams | `20ad262` | Authored `docs/03-design/SPIKE_LMS-008.md` (Options A3 & B3, Mermaid `stateDiagram-v2` & `erDiagram`, JPA/H2 specs, `EnumValuesTest` impact, AC-3 calibration, AC verification table), updated `docs/03-design/README.md`, ticked `T-008-1` & `T-008-3` on Trello |
| 3 | Decision Record & Backlog | `5faf8ef` | Recorded `DEC-31` in `PROJECT_STATE.md`, updated `SPRINT_BACKLOG.md` (`LMS-008` `In Progress`, `T-008-1..3` `Done`, `T-008-4` `To Do`, AC-3 calibration note), ticked `T-008-2` on Trello |
| 4 | AI Log & Final Verification | pending | Appended `LMS-008` entry to `docs/process/ai-usage-log.md` (`Pending human review`); verified `validate_backlog.py` (`OVERALL: PASS`), `6/6` headers, zero broken links, and untouched `src/` & `pom.xml` |
