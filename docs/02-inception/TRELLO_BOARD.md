<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Trello sprint board structure, link, workflow rules, card conventions, and checklist tracking for HW02 Agile inception.
-->
# Trello Sprint Board — Library Management System (LMS)

- **Course:** CSE305 Software Engineering — Adnan Menderes University
- **Product Owner:** Ibrahim Temur (`231805033`) · **Scrum Master:** Omer Faruk Kuş (`231805026`)
- **Board Title:** `CSE305 LMS — Sprint Board`
- **Board URL:** [https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board)
- **Visibility:** Public (accessible without sign-in for external course review)
- **Traceability:** Grounded in [`PRODUCT_BACKLOG.md`](PRODUCT_BACKLOG.md), [`USER_STORIES.md`](USER_STORIES.md), and [`SPRINT_PLAN.md`](SPRINT_PLAN.md)

---

## 1. Overview and Purpose

In compliance with the CSE305 HW02 Agile process requirements (*"Use Trello to properly track and manage your sprints"*), the Scrum team maintains a centralized, publicly accessible Trello board to manage the product backlog execution across three planned sprints:
- **Sprint 1 (Nov 11 – Dec 08, 2026):** Foundation, core entities, seed loader, authentication, catalog search, book CRUD, and design spike.
- **Sprint 2 (Dec 09 – Dec 22, 2026):** Member lifecycle, borrowing/checkout desk, overdue fine engine, return processing, and self-service portal.
- **Sprint 3 Commit (Dec 23, 2026 – Jan 05, 2027):** Reservations FIFO queue, fine payment/waiver desk, reservation hold expiry, and operational KPI dashboard.
- **Sprint 3 Stretch:** Loan renewal, lost copy processing, actionable overdue reports, public catalog, CSV exports, and ISBN lookup helper.

---

## 2. Board Structure (Lists)

The board consists of **6 lists** representing the iteration cadence and card lifecycle:

```mermaid
flowchart LR
    S1["Sprint 1 (Nov 11–Dec 8)"] --> IP["In Progress"]
    S2["Sprint 2 (Dec 9–22)"] --> IP
    S3C["Sprint 3 Commit (Dec 23–Jan 5)"] --> IP
    S3S["Sprint 3 Stretch"] --> IP
    IP --> Done["Done"]
```

1. **`Sprint 1 (Nov 11–Dec 8)`** (6 story cards, 26 pts, 28.5 h): Holds all Sprint 1 stories planned for implementation.
2. **`Sprint 2 (Dec 9–22)`** (5 story cards, 22 pts, 24.5 h): Holds Sprint 2 stories awaiting the Sprint 2 planning ceremony.
3. **`Sprint 3 Commit (Dec 23–Jan 5)`** (4 story cards, 16 pts, 17.5 h): Holds the prioritized commitment scope for Sprint 3.
4. **`Sprint 3 Stretch`** (6 story cards, 24 pts, 19.5 h): Holds contingency stories below the S3 commitment line, taken only if net capacity allows.
5. **`In Progress`** (0 cards initially): Active work item column during an iteration. Max WIP limit: 2 cards per developer.
6. **`Done`** (2 milestone cards + completed stories): Archive for completed deliverables satisfying the Definition of Done (DoD). Contains milestone cards for `HW01` and `HW02`.

### Board Snapshot
![CSE305 LMS Sprint Board in Trello](images/trello-board.png)

---

## 3. Card Naming and Label Conventions

### Card Title Format
Every user story card follows a strict uniform naming syntax:
```text
LMS-xxx | MoSCoW | N pts | H h | title
```
*Note:* The target sprint is indicated by list placement, avoiding redundant sprint names in titles.

### Color-Coded MoSCoW Labels
Each story card carries a native Trello label corresponding to its MoSCoW priority:
- **`Must`** (Red label): 11 stories (48 pts, 53.0 h) across S1 and S2.
- **`Should`** (Yellow label): 7 stories (32 pts, 29.5 h) across S3 Commit and Stretch.
- **`Could`** (Blue label): 3 stories (8 pts, 7.5 h) in S3 Stretch.

### Card Description Format
Every story card description includes:
- **Meta line:** Epic, MoSCoW priority, Story Points, Human Effort hours, Target Sprint.
- **Dependencies:** Explicit prerequisite stories (`Depends on: ...`).
- **Acceptance Criteria:** Given/When/Then criteria mirrored from [`USER_STORIES.md`](USER_STORIES.md).

---

## 4. Backlog Mapping Matrix

| List Name | Card ID | MoSCoW | Points | Human h | Dependencies |
|---|---|---|---|---|---|
| **Sprint 1 (Nov 11–Dec 8)** | `LMS-001` | Must | 3 pts | 3.5 h | None |
| | `LMS-002` | Must | 5 pts | 5.0 h | `LMS-001` |
| | `LMS-003` | Must | 5 pts | 5.0 h | `LMS-001`, `LMS-002` |
| | `LMS-004` | Must | 3 pts | 3.5 h | `LMS-002`, `LMS-003` |
| | `LMS-005` | Must | 8 pts | 7.5 h | `LMS-003`, `LMS-004` |
| | `LMS-008` | Must | 2 pts | 4.0 h | `LMS-001` |
| **Sprint 2 (Dec 9–22)** | `LMS-006` | Must | 3 pts | 3.5 h | `LMS-003` |
| | `LMS-007` | Must | 8 pts | 9.0 h | `LMS-005`, `LMS-006` |
| | `LMS-009` | Must | 3 pts | 3.5 h | `LMS-001` |
| | `LMS-010` | Must | 3 pts | 3.5 h | `LMS-007`, `LMS-009` |
| | `LMS-013` | Must | 5 pts | 5.0 h | `LMS-007`, `LMS-009`, `LMS-010` |
| **Sprint 3 Commit (Dec 23–Jan 5)** | `LMS-017` | Should | 8 pts | 8.5 h | `LMS-010`, `LMS-008` |
| | `LMS-011` | Should | 3 pts | 3.5 h | `LMS-009`, `LMS-010` |
| | `LMS-012` | Should | 3 pts | 3.5 h | `LMS-017` |
| | `LMS-015` | Should | 2 pts | 2.0 h | `LMS-009`, `LMS-010` |
| **Sprint 3 Stretch** | `LMS-014` | Should | 5 pts | 3.5 h | `LMS-007` |
| | `LMS-016` | Should | 8 pts | 5.5 h | `LMS-010`, `LMS-011`, `LMS-008` |
| | `LMS-021` | Should | 3 pts | 3.0 h | `LMS-009`, `LMS-010`, `LMS-015` |
| | `LMS-018` | Could | 2 pts | 2.0 h | `LMS-004` |
| | `LMS-019` | Could | 3 pts | 2.0 h | `LMS-021` |
| | `LMS-020` | Could | 3 pts | 3.5 h | `LMS-005` |
| **Done** | `HW01` | Milestone | — | — | Submitted 2026-11-03 |
| | `HW02` | Milestone | — | — | Packaged 2026-11-07 (r4 on 2026-11-11) |

- **Sprint 1 Subtotal:** 6 cards, 26 pts, 28.5 h (Must)
- **Sprint 2 Subtotal:** 5 cards, 22 pts, 24.5 h (Must)
- **Sprint 3 Commit Subtotal:** 4 cards, 16 pts, 17.5 h (Should)
- **Sprint 3 Stretch Subtotal:** 6 cards, 24 pts, 19.5 h (Should & Could)
- **Grand Totals:** **21 user story cards**, **88 story points**, **90.0 human hours** (+ 2 milestone cards = **23 cards total**).

---

## 5. Technical Task Checklist (`LMS-001`)

To demonstrate granular task tracking within Trello, story `LMS-001` contains the 4 technical implementation tasks defined in [`TASKS.md`](TASKS.md) as a native checklist:
- [ ] `T-001-1: Write persistence and invariant tests first (1.0 h)`
- [ ] `T-001-2: Steer agent: entities, enums, repositories (1.0 h)`
- [ ] `T-001-3: Review mapping against the HW01 domain model (1.0 h)`
- [ ] `T-001-4: Run tests, fix findings, update AI log (0.5 h)`

---

## 6. Sprint Board Workflow Rules

1. **Pull System:** At the start of an iteration, team members pull the top-priority story card from the active sprint list into **`In Progress`**.
2. **Work In Progress (WIP) Limit:** Maximum 2 cards in `In Progress` concurrently to ensure focus and flow.
3. **Definition of Done (DoD) Verification:** Before moving any card to **`Done`**, the card owner must verify:
   - All Given/When/Then acceptance criteria pass.
   - Automated unit/integration tests pass with `./mvnw -q test`.
   - Mandatory CSE305 file headers are present on all modified files.
   - Stitch UI designs (if applicable) are saved in `docs/03-design/ui/`.
   - Commit follows Conventional Commits format and has been pushed to `origin`.
4. **Hour Reconciliation:** At the sprint review, the actual human effort is recorded in card comments to calibrate future sprint velocity.

---

## 7. Sprint 1 Closure Snapshot (2026-12-08)

- **Sprint 1 Working Window:** `2026-12-01` – `2026-12-15` (confirmed HW03 Option B due date: `2026-12-15`). All `6/6` committed Sprint 1 Must stories (`LMS-001`..`LMS-005`, `LMS-008`; `26 pts`, `30/30` checklist items completed, `7.5 h` actual human effort vs. `28.5 h` planned) reached `Done` ahead of schedule by `2026-12-08`.
- **Verified Live Board State (`2026-12-08` read-only check on `34K6O3Y1`):**
  - **Visibility:** `Public` (`permissionLevel: public`).
  - **`Sprint 1 (Dec 1–15)` (`To Do`):** `0` cards remaining.
  - **`In Progress`:** `0` cards active.
  - **`Done`:** `8` cards total (`HW01` and `HW02` milestones plus `LMS-001` [`4/4`], `LMS-002` [`5/5`], `LMS-003` [`6/6`], `LMS-004` [`5/5`], `LMS-005` [`6/6`], and `LMS-008` [`4/4`]).
  - **Upcoming Check:** Post-downgrade Trello Free-plan public-read verification remains scheduled for `2026-12-09`–`10` ahead of the `2026-12-15` ADUZEM submission deadline.
- **Archived Snapshot:** Only `docs/04-sprints/sprint-1/images/trello-end.png` was captured and archived on `2026-12-08` (`trello-start.png` and `trello-mid.png` were not archived during the rapid 8-day execution window; capturing `trello-start.png` at Sprint 2 kickoff is logged as action item `ACT-S2-05` in [`docs/04-sprints/sprint-1/RETROSPECTIVE.md`](../04-sprints/sprint-1/RETROSPECTIVE.md)).

![CSE305 LMS Sprint Board — Sprint 1 Closure (2026-12-08)](../04-sprints/sprint-1/images/trello-end.png)

---

## 8. Sprint 2 Start Snapshot (2026-12-20)

- **Sprint 2 Window:** `2026-12-15` – `2026-12-29` (active execution starting `2026-12-20`; official HW04 Option B due date: `2026-12-29 23:59`).
- **Unauthenticated Public Visibility Audit (`ACT-S2-05` — PASSED `2026-12-20`):** Opened [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) in a clean unauthenticated browser session (no Trello login, no blocking wall). Confirmed Free-plan public read-only visibility (`Herkese açık` / Public).
- **Verified Live Board State (`2026-12-20`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards remaining.
  - **`Sprint 2 (Dec 15–29)`:** `5` cards (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`; **`22 pts`**, `24.5` frozen planned human h / `11.5` PO-calibrated h).
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `4` cards (`LMS-017`, `LMS-011`, `LMS-012`, `LMS-015`).
  - **`Sprint 3 Stretch`:** `6` cards (`LMS-014`, `LMS-016`, `LMS-021`, `LMS-018`, `LMS-019`, `LMS-020`).
  - **`In Progress`:** `0` cards active (no Sprint 2 card moved yet).
  - **`Done`:** `8` cards (`HW01` and `HW02` milestones plus `LMS-001`..`LMS-005` and `LMS-008`; scrolled past the right edge of the left-aligned `1920x1080` unauthenticated capture below).
- **Archived Snapshot:** [`docs/04-sprints/sprint-2/images/trello-start.png`](../04-sprints/sprint-2/images/trello-start.png) (`164,589` bytes, SHA-256 `E763B9ADF4FCEDB5DACFB8AA8EA510F68B91F600C1971039E66344208F019CE5`, distinct from Sprint 1 `trello-end.png`). Midpoint (`trello-mid.png`) and closure (`trello-end.png`) snapshots remain scheduled for `ACT-S2-05`.

![CSE305 LMS Sprint Board — Sprint 2 Start (2026-12-20)](../04-sprints/sprint-2/images/trello-start.png)

---

## 9. Sprint 2 Midpoint Snapshot (2026-12-20 — 50%)

- **Midpoint Milestone (`ACT-S2-05` — PASSED `2026-12-20`):** Captured logged-out, read-only against the public board [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) **after** `LMS-006` (`3 pts`) and `LMS-007` (`8 pts`) reached `Done` (`11 / 22 pts = 50%` completed, `11 pts` remaining) and **before** moving `LMS-009` to `In Progress`.
- **Capture Quality & Geometry:** Headless Chrome CDP capture at `1780x1550` CSS viewport with `deviceScaleFactor: 2` (`3560x3100` actual pixels), cookie and board-info overlays dismissed prior to capture, zero horizontal or vertical clipping across all `6` lists (`x=12..1704`, `y=128..1392`), OCR confidence `94.0%`.
- **Verified Live Board State (`2026-12-20`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards.
  - **`Sprint 2 (Dec 15–29)`:** `3` cards remaining (`LMS-009`, `LMS-010`, `LMS-013`; `11 pts`).
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `4` cards (`LMS-017`, `LMS-011`, `LMS-012`, `LMS-015`).
  - **`Sprint 3 Stretch`:** `6` cards (`LMS-014`, `LMS-016`, `LMS-021`, `LMS-018`, `LMS-019`, `LMS-020`).
  - **`In Progress`:** `0` cards active.
  - **`Done`:** `10` cards (`HW01`, `HW02`, `LMS-001` [`4/4`], `LMS-002` [`5/5`], `LMS-003` [`6/6`], `LMS-004` [`5/5`], `LMS-005` [`6/6`], `LMS-008` [`4/4`], `LMS-006` [`6/6`], and `LMS-007` [`6/6`]).
- **Archived Snapshot:** [`docs/04-sprints/sprint-2/images/trello-mid.png`](../04-sprints/sprint-2/images/trello-mid.png) (`3560x3100` px, `720,695` bytes, SHA-256 `01CE4297C6AD796F54343779ACD153C6563EB670F2B0F87C5ECAB46997C50EC2`, distinct from `trello-start.png`). Closure snapshot (`trello-end.png`) remains scheduled for Sprint 2 completion.

![CSE305 LMS Sprint Board — Sprint 2 Midpoint (2026-12-20, 50%)](../04-sprints/sprint-2/images/trello-mid.png)

---

## 10. Sprint 2 Closure Snapshot (2026-12-24)

- **Closure Milestone (`ACT-S2-05` — PASSED `2026-12-24`):** Captured logged-out, read-only against the public board [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) after all `5/5` Sprint 2 Must stories (`22/22 pts`, `27/27` checklist items) reached `Done` (`5` days ahead of the `2026-12-29 23:59` HW04 deadline).
- **Capture Quality & Geometry:** Headless Chrome CDP capture (`--lang=en-US`) at `1920x1150` CSS viewport with `deviceScaleFactor: 2` (`3840x2300` actual pixels, `scrollW = 1920`), cookie banners and *"About this board"* popover dismissed prior to capture, and the **`Done` column scrolled to its bottom** (`scrollTop = 586`, `scrollHeight = 1544`, `clientHeight = 958`) so all `5` completed Sprint 2 cards (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, and `LMS-013`) plus empty `Sprint 2 (0)` and `In Progress (0)` columns remain clearly visible. OCR confidence **`94.8%`**.
- **Verified Live Board State (Public JSON API + DOM, `2026-12-24`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards.
  - **`Sprint 2 (Dec 15–29)`:** `0` cards.
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `4` cards (`LMS-017`, `LMS-011`, `LMS-012`, `LMS-015`).
  - **`Sprint 3 Stretch`:** `6` cards (`LMS-014`, `LMS-016`, `LMS-021`, `LMS-018`, `LMS-019`, `LMS-020`).
  - **`In Progress`:** `0` cards active.
  - **`Done`:** **`13` cards** (`HW01`, `HW02`, Sprint 1 `LMS-001` [`4/4`], `LMS-002` [`5/5`], `LMS-003` [`6/6`], `LMS-004` [`5/5`], `LMS-005` [`6/6`], `LMS-008` [`4/4`], and Sprint 2 **`LMS-006` [`6/6`]**, **`LMS-007` [`6/6`]**, **`LMS-009` [`4/4`]**, **`LMS-010` [`5/5`]**, **`LMS-013` [`6/6`]** — **`27/27`** Sprint 2 / **`57/57`** Sprint 1+2 checklist items checked).
- **Archived Snapshot:** [`docs/04-sprints/sprint-2/images/trello-end.png`](../04-sprints/sprint-2/images/trello-end.png) (`3840x2300` px, `503,193` bytes, SHA-256 `6CB66CEB68BB1EBE225A72AAC3C9F521F835A19AB9BF1C218233A1417C714246`, distinct from `trello-start.png` [`E763B9AD...`] and `trello-mid.png` [`01CE4297...`]).

![CSE305 LMS Sprint Board — Sprint 2 Closure (2026-12-24)](../04-sprints/sprint-2/images/trello-end.png)

---

## 11. Sprint 3 Start Snapshot (2026-12-31)

- **Sprint 3 Window:** `2026-12-29` – `2027-01-12` (official HW05 Option B due date: **`2027-01-12 23:59`**, extended from `2027-01-05`).
- **Capture Quality & Geometry (`ACT-S3-04`):** Unauthenticated headless Chrome CDP capture (`--lang=en-US`, standard Chrome UA, modal/popover dismissed) at `1920x1150` CSS viewport with `deviceScaleFactor: 2` (`3840x2300` actual pixels, `scrollW = 1920`). All `6` columns fit horizontally with zero clipping and the **`Done`** column scrolled to its bottom (`13` completed cards through `LMS-013`).
- **Verified Live Board State (`2026-12-31`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards.
  - **`Sprint 2 (Dec 15–29)`:** `0` cards.
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `4` cards (`LMS-017` [`6` tasks, Ibrahim], `LMS-011` [`5` tasks, Omer], `LMS-012` [`5` tasks, Ibrahim], `LMS-015` [`4` tasks, Omer]; `16 pts`).
  - **`Sprint 3 Stretch`:** `6` cards (`LMS-014` [`5` tasks, Omer — **IN**], `LMS-021` [`5` tasks, Omer — **IN**]; `LMS-016`, `LMS-018`, `LMS-019`, `LMS-020` — **Excluded from `v1.0`**).
  - **`In Progress`:** `0` cards active.
  - **`Done`:** `13` cards (`HW01`, `HW02`, Sprint 1 `LMS-001`..`LMS-005` + `LMS-008`, Sprint 2 `LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`).
- **Archived Snapshot:** [`docs/04-sprints/sprint-3/images/trello-start.png`](../04-sprints/sprint-3/images/trello-start.png) (`587,819` bytes, SHA-256 `8E72C101A2D11FE3B95E835811441E7FB8116A33BDF999422AD404247AAE0E9C`). Midpoint (`trello-mid.png`) and closure (`trello-end.png`) snapshots scheduled under `ACT-S3-04`.

![CSE305 LMS Sprint Board — Sprint 3 Start (2026-12-31)](../04-sprints/sprint-3/images/trello-start.png)

---

## 12. Sprint 3 Midpoint Snapshot (2026-12-31, 58%)

- **Midpoint Milestone (`ACT-S3-04`):** Captured logged-out, read-only against the public board [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) after `3/6` selected Sprint 3 stories (`14/24 pts` = **`58.3%`**, `16/30` checklist items: `LMS-017` `6/6`, `LMS-012` `5/5`, `LMS-011` `5/5`) moved to `Done`.
- **Capture Quality & Geometry:** Unauthenticated headless Chrome CDP capture (`--lang=en-US`) at `1920x1200` CSS viewport with `deviceScaleFactor: 2` (`3840x2400` actual pixels, `scrollW = 1920`, cookie banner & *"About this board"* modal dismissed cleanly prior to capture). The **`Done`** column's inner list (`OL`) is scrolled to its bottom (`scrollTop = 844`, `scrollHeight = 1852`, `clientHeight = 1008`) showing `LMS-017 (6/6)`, `LMS-012 (5/5)`, and `LMS-011 (5/5)` unclipped.
- **Verified Live Board State (`2026-12-31`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards.
  - **`Sprint 2 (Dec 15–29)`:** `0` cards.
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `1` card (`LMS-015` `0/4`).
  - **`Sprint 3 Stretch`:** `6` cards (`LMS-014` `0/5` [IN], `LMS-021` `0/5` [IN]; `LMS-016`, `LMS-018`, `LMS-019`, `LMS-020` excluded from `v1.0`).
  - **`In Progress`:** `0` cards active.
  - **`Done`:** **`16` cards** (`HW01`, `HW02`, Sprint 1 `LMS-001`..`LMS-005` + `LMS-008`, Sprint 2 `LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`, Sprint 3 **`LMS-017` [`6/6`]**, **`LMS-012` [`5/5`]**, **`LMS-011` [`5/5`]**).
- **Archived Snapshot:** [`docs/04-sprints/sprint-3/images/trello-mid.png`](../04-sprints/sprint-3/images/trello-mid.png) (`541,386` bytes, SHA-256 `F73E2EC070B6E7B639C9128A4BB9D7F6A7C8BB297A2045B6E013CAB90142BE07`).

![CSE305 LMS Sprint Board — Sprint 3 Midpoint (2026-12-31, 58%)](../04-sprints/sprint-3/images/trello-mid.png)

---

## 13. Sprint 3 Closure Snapshot (`2027-01-01` — `v1.0` MVP+ Complete)

- **Closure Milestone (`ACT-S3-04` — PASSED `2027-01-01`):** Captured logged-out, read-only against the public board [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) after all **`6/6` Sprint 3 stories (`24/24 pts`, `30/30` checklist items)** reached `Done` (`19` total cards in `Done`; `72/88 pts` / `17/21` stories delivered for `v1.0`).
- **Capture Quality & Geometry:** Unauthenticated headless Chrome CDP capture (`--lang=en-US`, standard Chrome UA, cookie/about overlays dismissed) at `1920x1200` CSS viewport with `deviceScaleFactor: 2` (`3840x2400` actual pixels, `scrollW = 1920`, `clientW = 1920`). All `6` columns fit horizontally with zero clipping, and the **`Done`** column's inner `OL` list is scrolled to its bottom (`scrollTop = 1225`, `scrollHeight = 2128`, `clientHeight = 903`), showing `LMS-010` (`5/5`), `LMS-013` (`6/6`), **`LMS-017` (`6/6`)**, **`LMS-012` (`5/5`)**, **`LMS-011` (`5/5`)**, **`LMS-014` (`5/5`)**, **`LMS-015` (`4/4`)**, and **`LMS-021` (`5/5`)** unclipped.
- **Verified Live Board State (`2027-01-01`, `23` cards total across `6` lists):**
  - **`Sprint 1 (Dec 1–15)`:** `0` cards.
  - **`Sprint 2 (Dec 15–29)`:** `0` cards.
  - **`Sprint 3 Commit (Dec 29–Jan 12)`:** `0` cards.
  - **`Sprint 3 Stretch`:** `4` excluded cards deferred to `v1.1` (`LMS-016`, `LMS-018`, `LMS-019`, `LMS-020`; `16 pts`).
  - **`In Progress`:** `0` cards active.
  - **`Done`:** **`19` cards** (`HW01`, `HW02`, Sprint 1 `6` stories [`30/30`], Sprint 2 `5` stories [`27/27`], Sprint 3 `6` stories [`30/30`]: **`87/87`** total story checklist items checked).
- **Archived Snapshot:** [`docs/04-sprints/sprint-3/images/trello-end.png`](../04-sprints/sprint-3/images/trello-end.png) (`3840x2400` px, `479,014` bytes, SHA-256 `FAA87A50B07F60DCE9755110249E7D5123389F3461251A4BEA68C66460202AA5`, distinct from `trello-start.png` [`8E72C101...`] and `trello-mid.png` [`F73E2EC0...`]).

![CSE305 LMS Sprint Board — Sprint 3 Closure (2027-01-01)](../04-sprints/sprint-3/images/trello-end.png)
