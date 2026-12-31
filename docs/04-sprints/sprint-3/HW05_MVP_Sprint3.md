<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Complete standalone HW05 Option B submission report (Sprint 3 / MVP v1.0) uniting full 21-story Product Backlog, Sprint 3 Acceptance Criteria & Tasks, HW01-HW04 revisions, master Test Plan with 3 official testing.pdf references, ROI Pyramid (280 > 243 > 27 = 550/550), 6-column ST-01..ST-27 table, full UC-01..UC-11 & NFR-001..NFR-012 Traceability Matrix, full 29-defect Register w/ steps & fix commits, v1.0 Domain/SSD/DCD diagrams, charts, Trello start/mid/end, 1440px/390px UI gallery, step-by-step User Manual, Skydive+NVIDIA Demo Script, Codex REVIEW.md PASS, whole-project RETROSPECTIVE.md w/ ACT-S3-05 closed, and offline run/release guide.
-->
# HW05 — Agile Process: Sprint 3 / MVP `v1.0` Final Release

## Library Management System (LMS)

| | |
|---|---|
| **Course** | CSE305 Software Engineering — Adnan Menderes University (ADU), Department of Computer Engineering |
| **Instructor** | Assoc. Prof. Dr. Fatih Soygazi |
| **Project** | Library Management System (LMS) |
| **Team & Scrum roles** | **Ibrahim Temur** (`231805033`) — Product Owner & QA Lead · **Omer Faruk Kuş** (`231805026`) — Scrum Master & Release Manager (both: Developer, Architect, QA, Reviewer) |
| **Document version** | `1.1` *(Complete standalone submission edition for `v1.0`)* |
| **Document date** | 2027-01-01 |
| **Submission** | HW05 — Option B: Agile Process (Transition Phase / MVP `v1.0` — Sprint #3), due **Tuesday 2027-01-12 23:59** *(extended from 2027-01-05)* |
| **Release tag** | **`v1.0`** *(annotated Git tag & GitHub Release)* |
| **Archive** | `cse305_hw05_231805033_231805026.zip` (created with `.\tools\package.ps1 05` / `python3 tools/package.py 05`) |
| **GitHub repository** | [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) |
| **Trello Sprint Board** | [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) |
| **Public Live Demo** | [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) *(Render Docker Free Tier — tracks `main`, `DEC-32`)* |

> [!NOTE]
> **How to read this document.** This standalone consolidated report contains every **HW05 Option B (Transition Phase / MVP `v1.0` — Sprint #3)** artifact required for grading — full 21-story Product Backlog, Sprint 3 Acceptance Criteria & Task Breakdown, Master Test Plan, System Test table (`ST-01`..`ST-27`), full Traceability Matrix (`UC-01`..`UC-11`, `NFR-001`..`NFR-012`), full 29-defect Register, updated UML diagrams, charts, Trello evidence, User Manual, Skydive+NVIDIA Demo Script, independent Codex `REVIEW.md` audit, and whole-project `RETROSPECTIVE.md` (with `ACT-S3-01`..`ACT-S3-05` all verified closed). Every metric, commit hash, test count, and diagram below matches `src/`, automated Maven/Python runs, and live Git/Trello/Render state.

**Contents:** [Part 1 — Backlog, MVP Scope, Sprint Goal & Tasks](#part-1--backlog-mvp-scope-sprint-goal-tasks) · [Part 2 — Revisions & Fixes to HW01–HW04 & Historical Reconciliation](#part-2--revisions-fixes-to-hw01-hw04-historical-reconciliation) · [Part 3 — Master Test Plan, System Tests, Traceability Matrix & Defect Report](#part-3--master-test-plan-system-tests-traceability-matrix-defect-report) · [Part 4 — Updated `v1.0` Domain Model, SSDs & DCDs](#part-4--updated-v10-domain-model-ssds-dcds) · [Part 5 — Burndown, Velocity Chart & Trello Evidence](#part-5--burndown-velocity-chart-trello-evidence) · [Part 6 — UI Gallery, User Manual & Skydive Demo Script](#part-6--ui-gallery-user-manual-skydive-demo-script) · [Part 7 — Independent Review & Whole-Project Retrospective](#part-7--independent-review-whole-project-retrospective) · [Part 8 — Offline Run Guide, Packaging & Release](#part-8--offline-run-guide-packaging-release) · [Revision History](#revision-history)

---

# Part 1 — Backlog, MVP Scope, Sprint Goal & Tasks

## 1.1 Sprint 3 Window, Goal & `DEC-34 Option X` Scope

- **Sprint 3 Window:** `2026-12-29` – `2027-01-12` *(official HW05 due date **`2027-01-12 23:59`**, extended from `2027-01-05`; all `6/6` Sprint 3 stories, ROI test pyramid, testing/UML/manual artifacts, independent Codex read-only review, TDD remediation, and consolidated PDF completed ahead of deadline)*.
- **Sprint 3 Goal:** Deliver the complete, integrated, offline-capable **`v1.0` Minimum Viable Product (MVP+)** by implementing title-level FIFO reservations with GoF Observer hold promotion and in-app notifications (`LMS-017`), reservation cancellation and 3-day hold expiry (`LMS-012`), desk fine payment and waiver (`LMS-011`), once-only loan renewal with reserved guard (`LMS-014`), operational dashboard KPI summary cards (`LMS-015`), and actionable overdue/unpaid reports (`LMS-021`) — verified by **`550/550` Maven tests**, **`80/80` Python Seed v2 tests**, and an independent read-only audit passing with `0` Critical, `0` High, and `0` Medium findings open.

## 1.2 Updated Complete Product Backlog (`LMS-001`..`LMS-021`) & MVP Scope

The frozen baseline backlog (`docs/02-inception/PRODUCT_BACKLOG.md`, `88 pts`, `90.0` human h) was updated following Sprint 1 and Sprint 2 reviews. **Baseline Committed MVP** (`PSI_AND_MVP.md`) = **`64 pts` (`15` stories**: `11` Must in S1+S2 + `4` Commit Should in S3). Using our measured **`24.0 pts/sprint`** average velocity (`S1: 26`, `S2: 22`), **`DEC-34 Option X`** added `2` high-value Should stretch stories (`LMS-014` `5 pts`, `LMS-021` `3 pts`), delivering **`v1.0` MVP+ = `72 / 88 pts` (`17 / 21` stories = `81.8%`)**.

<table style="font-size:7.6pt;">
  <thead>
    <tr>
      <th>ID</th><th>Epic</th><th>Story</th><th>MoSCoW</th><th style="text-align:right;">Pts</th><th style="text-align:right;">Planned h</th><th>Sprint</th><th>MVP Scope</th><th>v1.0 Status</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><code>LMS-001</code></td><td>E1</td><td>Domain model and persistence skeleton</td><td>Must</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-002</code></td><td>E1</td><td>Seed loader with date shifting</td><td>Must</td><td style="text-align:right;">5</td><td style="text-align:right;">5.0</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-003</code></td><td>E2</td><td>Login/logout with BCrypt demo passwords and RBAC</td><td>Must</td><td style="text-align:right;">5</td><td style="text-align:right;">5.0</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-004</code></td><td>E3</td><td>Catalog search and book detail</td><td>Must</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-005</code></td><td>E3</td><td>Book CRUD, copy registration and copy lifecycle</td><td>Must</td><td style="text-align:right;">8</td><td style="text-align:right;">7.5</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-008</code></td><td>E8</td><td>Design spike: compensation tracking and reservation terminal states</td><td>Must</td><td style="text-align:right;">2</td><td style="text-align:right;">4.0</td><td>S1</td><td>MVP Core</td><td><strong>Done</strong> (S1)</td></tr>
    <tr><td><code>LMS-006</code></td><td>E4</td><td>Member registration, profile update and suspension</td><td>Must</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S2</td><td>MVP Core</td><td><strong>Done</strong> (S2)</td></tr>
    <tr><td><code>LMS-007</code></td><td>E5</td><td>Checkout with eligibility, cooldown and referenceOnly enforcement</td><td>Must</td><td style="text-align:right;">8</td><td style="text-align:right;">9.0</td><td>S2</td><td>MVP Core</td><td><strong>Done</strong> (S2)</td></tr>
    <tr><td><code>LMS-009</code></td><td>E7</td><td>Overdue detection and uncapped fine calculation</td><td>Must</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S2</td><td>MVP Core</td><td><strong>Done</strong> (S2)</td></tr>
    <tr><td><code>LMS-010</code></td><td>E5</td><td>Return of a copy (copy to AVAILABLE only)</td><td>Must</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S2</td><td>MVP Core</td><td><strong>Done</strong> (S2)</td></tr>
    <tr><td><code>LMS-013</code></td><td>E2</td><td>Member self-service portal and librarian member inspection</td><td>Must</td><td style="text-align:right;">5</td><td style="text-align:right;">5.0</td><td>S2</td><td>MVP Core</td><td><strong>Done</strong> (S2)</td></tr>
    <tr><td><code>LMS-017</code></td><td>E6</td><td>Reservation, FIFO queue, hold promotion and in-app notification</td><td>Should</td><td style="text-align:right;">8</td><td style="text-align:right;">8.5</td><td>S3</td><td>MVP Commit</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-011</code></td><td>E7</td><td>Fine payment and waiver</td><td>Should</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S3</td><td>MVP Commit</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-012</code></td><td>E6</td><td>Reservation cancellation and hold expiry</td><td>Should</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S3</td><td>MVP Commit</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-015</code></td><td>E9</td><td>Operational dashboard KPI summary cards (015a)</td><td>Should</td><td style="text-align:right;">2</td><td style="text-align:right;">2.0</td><td>S3</td><td>MVP Commit</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-014</code></td><td>E5</td><td>Loan renewal with reserved guard</td><td>Should</td><td style="text-align:right;">5</td><td style="text-align:right;">3.5</td><td>S3</td><td>MVP+ Stretch (IN)</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-021</code></td><td>E9</td><td>Actionable overdue loans and unpaid fines report (015b)</td><td>Should</td><td style="text-align:right;">3</td><td style="text-align:right;">3.0</td><td>S3</td><td>MVP+ Stretch (IN)</td><td><strong>Done</strong> (S3)</td></tr>
    <tr><td><code>LMS-016</code></td><td>E8</td><td>Lost-copy process with runtime appraised value</td><td>Should</td><td style="text-align:right;">8</td><td style="text-align:right;">5.5</td><td>S3→v1.1</td><td>Excluded</td><td>Deferred (<code>v1.1</code>)</td></tr>
    <tr><td><code>LMS-018</code></td><td>E3</td><td>Public guest catalog portal</td><td>Could</td><td style="text-align:right;">2</td><td style="text-align:right;">2.0</td><td>S3→v1.1</td><td>Excluded</td><td>Deferred (<code>v1.1</code>)</td></tr>
    <tr><td><code>LMS-019</code></td><td>E9</td><td>CSV export of overdue and inventory reports</td><td>Could</td><td style="text-align:right;">3</td><td style="text-align:right;">2.0</td><td>S3→v1.1</td><td>Excluded</td><td>Deferred (<code>v1.1</code>)</td></tr>
    <tr><td><code>LMS-020</code></td><td>E3</td><td>Open Library ISBN lookup helper</td><td>Could</td><td style="text-align:right;">3</td><td style="text-align:right;">3.5</td><td>S3→v1.1</td><td>Excluded</td><td>Deferred (<code>v1.1</code>)</td></tr>
    <tr><td colspan="4"><strong>Total Backlog (`v1.0` Delivered / Deferred)</strong></td><td style="text-align:right;"><strong>88</strong></td><td style="text-align:right;"><strong>90.0</strong></td><td><strong>S1–S3</strong></td><td><strong>72 pts IN / 16 OUT</strong></td><td><strong>17 / 21 Done (81.8%)</strong></td></tr>
  </tbody>
</table>

- **MVP Justification:** Every `Must` requirement (`FR-001`..`FR-019`) plus essential circulation completion (`LMS-017`/`012` FIFO holds, `LMS-011` settlement to unblock `BR-011` borrowers, `LMS-015`/`021` operational visibility & actionable overdue reporting, and `LMS-014` once-only loan renewal) is shipped in `v1.0`. Deferring `LMS-016` (`8 pts`) prevented pushing Sprint 3 to `32 pts` (`+33%` above `24.0` average velocity); `LMS-018`..`020` (`8 pts` Could) are optional enhancements that do not affect core offline library operations (`NFR-004`).

## 1.3 Sprint 3 Story-Level Delivery, Acceptance Criteria & Task Breakdown (`Option X = 24/24 pts`)

| Story | Title | Tier | MoSCoW | Pts | Classic h | Frozen Planned h | Tasks | Owner | Reviewer | Merge (`develop`) |
|---|---|---|---|---:|---:|---:|---:|---|---|---|
| `LMS-017` | Reservation, FIFO queue, hold promotion and in-app notification | Commit | Should | 8 | 16.0 | 8.5 | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-012` | Reservation cancellation and hold expiry | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Ibrahim Temur | Omer Faruk Kuş | `acb2955` |
| `LMS-011` | Fine payment and waiver | Commit | Should | 3 | 7.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `c908308` |
| `LMS-014` | Loan renewal with reserved guard | Stretch (IN) | Should | 5 | 8.0 | 3.5 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `326b496` |
| `LMS-015` | Operational dashboard KPI summary cards (`015a`) | Commit | Should | 2 | 4.0 | 2.0 | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| `LMS-021` | Actionable overdue loans and unpaid fines report (`015b`) | Stretch (IN) | Should | 3 | 6.0 | 3.0 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `109e2b5` |
| **Total** | **`6` Sprint 3 Should Stories (`6/6 Done`)** | **Option X** | **Should** | **`24`** | **`48.0`** | **`24.0`** | **`30/30`** | **`11 pts` Ibrahim / `13 pts` Omer** | **Cross-reviewed** | **Fixes @ `07d196e`** |

<table style="font-size:7.6pt;">
  <thead>
    <tr>
      <th style="width:9%;">Story</th><th style="width:52%;">Acceptance Criteria (Verified in v1.0)</th><th style="width:39%;">Completed Task Breakdown (30/30 Done)</th>
    </tr>
  </thead>
  <tbody>
    <tr>
      <td><code>LMS-017</code><br><em>8 pts</em></td>
      <td><strong>AC-a (place):</strong> Zero <code>AVAILABLE</code> copies, active member w/o loan or open hold → <code>WAITING</code> next FIFO pos (<code>BR-012</code>). <strong>AC-b (preconditions):</strong> Reject if available copy exists, <code>referenceOnly</code>, <code>SUSPENDED</code>, overdue/unpaid blocks, or duplicate open loan/hold. <strong>AC-c (promotion on return):</strong> Returning copy promotes pos 1 → <code>READY</code>, copy → <code>RESERVED</code> (<code>BR-013</code>, <code>BR-017</code>). <strong>AC-d (notification):</strong> In-app <code>Notification</code> w/ 3-day pickup window; zero email/SMS (<code>CON-004</code>). <strong>AC-e (pos 1 only):</strong> Checkout of <code>RESERVED</code> copy succeeds only for pos-1 owner (<code>FULFILLED</code>). <strong>AC-f (self-service):</strong> Holds & alerts shown on <code>/me/account</code> & <code>/me/notifications</code>.</td>
      <td><code>T-017-1</code> Stitch review (1.0 h); <code>T-017-2</code> TDD tests (2.0 h); <code>T-017-3</code> Reservation/Observer/Notification impl (2.5 h); <code>T-017-4</code> Review vs <code>LMS-008</code> (1.5 h); <code>T-017-5</code> Manual/Selenium verify (1.0 h); <code>T-017-6</code> AI log (0.5 h).</td>
    </tr>
    <tr>
      <td><code>LMS-012</code><br><em>3 pts</em></td>
      <td><strong>AC-a (cancel):</strong> Member (own only) or librarian cancels <code>WAITING</code>/<code>READY</code> → <code>CANCELLED</code>, clears <code>queuePosition</code>/<code>openMemberBookKey</code>, promotes next <code>WAITING</code> or releases copy → <code>AVAILABLE</code>, compacts queue (<code>BR-012</code>). <strong>AC-b (expiry):</strong> <code>READY</code> hold past <code>holdUntil</code> (<code>today &gt; holdUntil</code> via injected <code>Clock</code>) → <code>EXPIRED</code>, emits <code>HOLD_EXPIRED</code>, promotes next or releases copy (<code>BR-013</code>). <code>WAITING</code> never expires.</td>
      <td><code>T-012-1</code> Stitch review (0.5 h); <code>T-012-2</code> TDD tests (1.0 h); <code>T-012-3</code> Cancel &amp; expiry service (1.0 h); <code>T-012-4</code> Manual/Selenium verify (0.5 h); <code>T-012-5</code> AI log (0.5 h).</td>
    </tr>
    <tr>
      <td><code>LMS-011</code><br><em>3 pts</em></td>
      <td><strong>AC-a (paid):</strong> <code>UNPAID</code> fine on closed (<code>RETURNED</code>/<code>LOST</code>) loan → <code>PAID</code>, <code>settledOn</code>, <code>settledBy</code> (<code>FR-025</code>, <code>BR-010</code>). <strong>AC-b (waived):</strong> → <code>WAIVED</code>, <code>settledOn</code>, <code>settledBy</code> (<code>FR-026</code>). <strong>AC-c (still active):</strong> Reject while loan is <code>ACTIVE</code> (<code>BR-010</code>). <strong>AC-d (unblock):</strong> Member unblocked once last unpaid fine settled &amp; no overdue loans remain (<code>BR-011</code>). <strong>AC-e (role):</strong> <code>ROLE_MEMBER</code> denied <code>403</code> (<code>FR-017</code>).</td>
      <td><code>T-011-1</code> Stitch review (0.5 h); <code>T-011-2</code> TDD tests (1.0 h); <code>T-011-3</code> Pay/waive impl (1.0 h); <code>T-011-4</code> Manual/Selenium verify (0.5 h); <code>T-011-5</code> AI log (0.5 h).</td>
    </tr>
    <tr>
      <td><code>LMS-014</code><br><em>5 pts</em></td>
      <td><strong>AC-a (renew):</strong> <code>ACTIVE</code>, non-overdue, <code>renewalCount=0</code>, unblocked, unreserved → <code>renewalCount=1</code>, <code>renewedOn=today</code>, <code>dueDate=checkoutDate+60</code> (<code>BR-005</code>). <strong>AC-b (2nd renewal):</strong> Reject when <code>renewalCount &gt;= 1</code>. <strong>AC-c (blocks):</strong> Reject if overdue, <code>SUSPENDED</code>, or unpaid fine (<code>BR-004</code>, <code>BR-011</code>). <strong>AC-d (reserved guard):</strong> Reject if any open <code>WAITING</code>/<code>READY</code> hold exists on <code>isbn13</code>; allow if only terminal holds. <strong>AC-e (cooldown):</strong> Returning renewed loan triggers 30-day cooldown (<code>BR-006</code>).</td>
      <td><code>T-014-1</code> Stitch review (0.5 h); <code>T-014-2</code> TDD tests (1.0 h); <code>T-014-3</code> Renewal service &amp; UI (1.0 h); <code>T-014-4</code> Manual/Selenium verify (0.5 h); <code>T-014-5</code> AI log (0.5 h).</td>
    </tr>
    <tr>
      <td><code>LMS-015</code><br><em>2 pts</em></td>
      <td><strong>AC-a (KPIs):</strong> Exact DB counts: titles (<code>782</code>: <code>779</code> circ, <code>3</code> ref), copies (<code>1,706</code> × 5 states), active loans (<code>59</code>: <code>15</code> overdue, <code>12</code> due-soon <code>0..3d</code>, <code>32</code> on-time), unpaid fines (<code>26</code> / <code>187.50 TRY</code> on fresh Seed v2) (<code>FR-028</code>). <strong>AC-b (role):</strong> <code>ROLE_MEMBER</code> &amp; guests denied (<code>FR-017</code>, <code>BR-001</code>).</td>
      <td><code>T-015-1</code> Stitch review (0.5 h); <code>T-015-2</code> TDD KPI tests (0.5 h); <code>T-015-3</code> DashboardService/Controller/View (0.5 h); <code>T-015-4</code> DB count check &amp; AI log (0.5 h).</td>
    </tr>
    <tr>
      <td><code>LMS-021</code><br><em>3 pts</em></td>
      <td><strong>AC-a (report table):</strong> Overdue active loans ordered by <code>overdueDays</code> desc w/ member, title, barcode, <code>dueDate</code>, accrued fine + <code>UNPAID</code> fines table (<code>FR-029</code>). <strong>AC-b (consistency):</strong> Overdue count &amp; unpaid fine total match <code>LMS-015</code> KPIs identically. <strong>AC-c (role):</strong> <code>ROLE_MEMBER</code> denied <code>403</code> (<code>FR-017</code>).</td>
      <td><code>T-021-1</code> Stitch review (0.5 h); <code>T-021-2</code> TDD tests (0.5 h); <code>T-021-3</code> Report service/controller/view (1.0 h); <code>T-021-4</code> KPI consistency review (0.5 h); <code>T-021-5</code> Manual/Selenium verify &amp; AI log (0.5 h).</td>
    </tr>
  </tbody>
</table>

## 1.4 Three-Sprint Velocity Justification & `RISK-H01` Check

| Sprint | Milestone | Scope Delivered | Committed Pts | Delivered Pts | Rate | Frozen Planned h | Cumulative Pts | Share of `88`-pt Backlog |
|---|---|---|---:|---:|---:|---:|---:|---:|
| **Sprint 1** | `HW03` (Dec 1–15) | `6` Must (`LMS-001`..`005`, `LMS-008`) | `26` | **`26`** | `100%` | `28.5 h` *(actual `7.5 h`)* | `26` | `29.5%` |
| **Sprint 2** | `HW04` (Dec 15–29) | `5` Must (`LMS-006`, `007`, `009`, `010`, `013`) | `22` | **`22`** | `100%` | `24.5 h` *(actual `6.0 h`)* | `48` | `54.5%` |
| **Sprint 3** | `HW05` / `v1.0` (Dec 29–Jan 12) | `4` Commit + `2` Stretch (`Option X`) | `24` | **`24`** | `100%` | `24.0 h` | **`72`** | **`81.8%`** |
| **Total / Avg** | **`v1.0` MVP+** | **`17 / 21` stories (`4` deferred to `v1.1`)** | **`72`** | **`72`** | **`100%`** | **`77.0 h`** | **`72 / 88 pts`** | **Avg: `24.0 pts / sprint`** |

- **`RISK-H01` Schedule Risk (`SPRINT_PLAN.md` §3, threshold `> 0.45`):** S1 (`7.5 / 52.0 = 0.144`) and S2 (`6.0 / 46.0 = 0.130`) yielded cumulative `actual / classic = 13.5 / 98.0 = 0.138 <= 0.45`, justifying **`Option X = 24 pts`** — matching our exact `(26 + 22) / 2 = 24.0 pts/sprint` historical average velocity while protecting QA, UML, and independent review buffers.

---

# Part 2 — Revisions & Fixes to HW01–HW04 & Historical Reconciliation

## 2.1 Corrections & Follow-Ups Applied to Prior Deliverables During Sprint 3

Per **`DEC-24`** and **`DEC-34`**, previously submitted PDFs (`HW01`..`HW04`) and frozen `docs/02-inception/*` specifications (except appending Trello snapshots to `TRELLO_BOARD.md`) remain untouched so `tools/agile/validate_backlog.py` stays byte-exact against commit `28c40d9`. All doc corrections, UML syncs, and deferred review items resolved in Sprint 3 are recorded below:

| Source Deliverable | Item / Ref | Correction / Action Applied in Sprint 3 | Commit / Evidence |
|---|---|---|---|
| **HW04 (`SPRINT2_SSD.md` & `HW04_Sprint2.md`)** | Mislabelled Use Case IDs (`SSD-7`, `SSD-9`) | Updated Markdown source mappings from `UC-07` / `UC-09` to frozen `USE_CASES.md` contracts: `SSD-7` (`LMS-009`) → **`UC-06`, `UC-09`, `UC-11`**; `SSD-9` (`LMS-013`) → **`UC-10`, `UC-04`**. Frozen `HW04_Sprint2.pdf` left unchanged. | `7f658b6` |
| **Course Schedule (`COURSE_SYLLABUS_AND_SCHEDULE.md`, `AGENTS.md` §8)** | Milestone & deadline synchronization | Marked HW04 (`hw04-final`) completed, updated HW05 deadline to **`January 12, 2027 (23:59)`** (extended from Jan 5), and aligned HW05 Option B scope to `72/88 pts` (`17/21` stories) + testing/UML/manual deliverables. | `7f658b6` |
| **Sprint 3 System Test Labels (`DEF-S3-02` / `REV-S3-013`)** | Transposed `@DisplayName` UC-IDs (`ST-03`..`ST-08`) | Aligned `FunctionalFlowsSystemIT` labels to frozen `USE_CASES.md`: `ST-03/04` → **`UC-03`** (Book/Copy CRUD), `ST-05/06` → **`UC-04`** (Members), `ST-07/08` → **`UC-02`** (Auth). | `80d06ba` |
| **HW04 Deferred Review Item (`REV-S2-002` / `ACT-S3-02`)** | Cross-view fine KPI divergence | Extracted shared `FineSummaryService` separating persisted `UNPAID` fines from `pendingSyncDelta` across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, and `/me/account`; hardened to single-snapshot read in `REV-S3-009`. | `c908308`, `109e2b5`, `80d06ba` |
| **HW04 Deferred Review Item (`REV-S2-004` / `ACT-S3-03`)** | Lazy `Book.authors` `N+1` & ID safety | Added `BookRepository.findAllByIdInWithAuthors` batch query (verified `times(1)` in unit test) and strictly monotonic `synchronized` `NaturalIdGenerator` (`Math.max(last, dbMax) + 1`, `REV-S3-005`). | `acb2955`, `c908308`, `80d06ba` |
| **HW03 Spike Carry-Over (`DEC-31` / `ACT-S3-01`)** | `Reservation` terminal states & `Notification` | Implemented Option B3 (`ReservationStatus`: 5 values, nullable `queue_position`, `open_member_book_key`, `Notification` + `NotificationType`), updated `EnumValuesTest` (`18 -> 21` HW01 constants; `24` total). Option A3 preserved for `v1.1`. | `acb2955` |
| **HW05 `v1.0` Final Completeness Audit** | Standalone PDF, DCD sync, Unit gap, Demo Link | Added `LmsUserDetailsServiceUnitTest` (`11` pure Mockito runs → **`550/550` Maven**); synced `DCD-4a/4b/4c` w/ `80d06ba` lock/reserve methods; restructured `DEFECT_REPORT.md` to 6 mandatory columns w/ verified SHAs; enabled blue clickable Render Live Demo link in `export-pdf.py`; updated `DEMO_SCRIPT.md` for Skydive + NVIDIA `Alt+F9`. | `fix/hw05-final-completeness` |

## 2.2 Historical Reconciliation Across HW01–HW05 (`v1.0`)

| Deliverable | Tag / Baseline | Scope / Stories | Domain Model | Automated Tests | Key Reconciliation Note |
|---|---|---|---|---|---|
| **HW01** (`v1.2`) | `hw01-final` *(frozen PDF)* | Problem, Solution & Conceptual Model | `7` entities, `6` enums (`18` values) | `1` JUnit + `80` Python Seed v2 | `HW01_Problem_Solution_DomainModel.pdf` frozen; `data/seed/*.json` counts (`782` books, `1,706` copies, `60` members, `164` loans, `47` fines, `22` reservations) preserved intact in `v1.0`. |
| **HW02** (`v1.0`) | `hw02-final` *(frozen PDF)* | UP Inception & Agile Backlog (`21` stories) | `UC-01`..`UC-11`, `FR-001`..`032`, `BR-001`..`018` | `validate_backlog.py` (`OVERALL: PASS`) | Byte-exact `88 pts` / `90.0` human h vs. `28c40d9`. Committed MVP = `64 pts` (`15` stories); expanded to **`72 pts` (`17` stories)** in `v1.0` via velocity-justified `LMS-014` & `LMS-021`. |
| **HW03** (`v1.1`) | `hw03-v3` *(frozen PDF)* | Sprint 1 (`6/6` Must, **`26 pts`**) | `7` entities, `6` enums + `account_credentials` | `132` Maven + `80` Python | `docs/03-design/SPIKE_LMS-008.md` (`DEC-31`) prepared Option A3/B3 for Sprint 3; Render live demo deployed (`DEC-32`). |
| **HW04** (`v1.0`) | `hw04-final` *(frozen PDF)* | Sprint 2 (`5/5` Must, **`22 pts`**) | `7` entities, `6` enums (`18` values) | `269` Maven + `80` Python | Circulation core delivered; `REV-S2-002` & `REV-S2-004` cleanly closed in Sprint 3 (`ACT-S3-02`, `ACT-S3-03`); `SPRINT2_SSD.md` UC-ID typos fixed in source (`7f658b6`). |
| **HW05** (`v1.0`) | **`v1.0`** *(this release)* | Sprint 3 (`6/6` Option X, **`24 pts`**; **`72/88 pts`** total) | **`8` entities** (+`Notification`), **`7` enums (`24` values)** | **`550` Maven + `80` Python** | **`280` Pure Unit > `243` Integration > `27` Selenium/NFR System** (`0` fail/err/skip); Codex `REVIEW.md` **PASS** (`0` Critical/High/Medium open). |

- **Frozen Asset Integrity Check:** `git diff --name-only hw04-final..HEAD -- HW01*.pdf HW02*.pdf HW03*.pdf HW04*.pdf docs/01-proposal/*.pdf docs/02-inception/` returns strictly **`docs/02-inception/TRELLO_BOARD.md`** (`0` edits to frozen PDFs or inception specifications).

---

<div style="page-break-before: always;"></div>

# Part 3 — Master Test Plan, System Tests, Traceability Matrix & Defect Report

Full repository sources: `docs/05-testing/TEST_PLAN.md`, `TRACEABILITY_MATRIX.md`, and `DEFECT_REPORT.md` — all reproduced completely in Sections 3.1–3.6 below so this PDF stands alone.

## 3.1 Theoretical Framework & Official Course References (`testing.pdf`)

1. **Segue Technologies — *"The Four Levels of Software Testing"*** (`https://www.seguetech.com/the-four-levels-of-software-testing/`): Defines the four sequential levels — **Unit**, **Integration**, **System**, and **Acceptance (UAT)**. **Key Rule:** *Regression Testing is NOT a fifth separate level*; it is a **cross-cutting test type** executed across all four levels after every feature, refactor, or bug fix.
2. **BrowserStack — *"Differences between Functional and Non-Functional Testing"*** (`https://www.browserstack.com/guide/functional-vs-non-functional-testing`): Separates *functional* testing (*"what the system does"*) from *non-functional* testing (*"how well it performs"*).
3. **SoftwareTestingHelp — *"Unit Testing Vs Integration Testing Vs Functional Testing"*** (`https://www.softwaretestinghelp.com/the-difference-between-unit-integration-and-functional-testing/`): Defines the **ROI Test Pyramid** (`Unit > Integration > System`) and contrasts white-box vs. black-box techniques and integration strategies. Our repository applies a **Bottom-Up incremental slice strategy**: isolated domain/policy units → JPA/service/MockMvc slices against in-memory H2 → full-stack embedded-Tomcat Selenium WebDriver 4 system tests.

| Dimension | Functional Testing *(What the system does)* | Non-Functional Testing *(How well it performs)* |
|---|---|---|
| **Objective** | Verify business rules (`BR-001`..`BR-018`) and observable outcomes. | Measure quality attributes under defined conditions. |
| **Test Types** | Unit, Integration, System (E2E), **Smoke**, **Sanity**, **Regression**. | **Performance**, **Security**, **Offline/Responsive**, Load, Scalability. |
| **Repository Examples** | `ST-01`..`ST-24` (`FunctionalFlowsSystemIT`), `280` pure unit, `243` slice tests. | `ST-25` (`NFR-005` latency), `ST-26` (`NFR-007` security), `ST-27` (`NFR-004` offline/responsive). |
| **Tools & Metrics** | JUnit 5, Mockito, AssertJ, MockMvc, H2, Selenium (`PASS`/`FAIL`). | Selenium, CDP, Resource Timing, `HttpClient` (`p95 <= 2000 ms`, `5/5` probes, `overflow <= 1 px`, `0` CDN/JS errors). |

- **Smoke & Sanity Testing Roles:** **Smoke testing** verifies each build/deployment is usable (in-memory H2 `/browser` smoke across `1440px`/`390px` and post-deploy Render live smoke checks for `/login`, `/admin/dashboard`, `/me/account`, RBAC `403`, `/h2-console` `404`). **Sanity testing** runs targeted unit/slice checks on the exact area changed before merging (e.g., `mvn.cmd -B "-Dtest=LmsUserDetailsServiceUnitTest,AuthenticationFlowIntegrationTest" test`), followed by the full regression suite.

## 3.2 Test Scope, Tools, Environment, Team Ownership, Unit Strategy & Pass/Fail Criteria

- **Environment:** Windows 11 Pro (`64-bit`), JDK `25` LTS compiling with **`--release 17`** (Spring Boot `3.5.16`), Apache Maven `3.9.16`, Google Chrome + Selenium WebDriver **`4.31.0`** (BOM-resolved, implicit wait `0`, explicit `WebDriverWait(10s)`, failure screenshots in `target/selenium-screenshots/`), Python `3.11.9`. Database isolation: in-memory H2 (`lms_test` for Surefire; `lms_selenium_system_it` for Failsafe w/ full Seed v2 & `63` BCrypt accounts; `./data/db/lms` never touched).
- **Unit Testing Isolation & Boundary Strategy (`32` pure unit classes):** Comprises **`22`** classes under `edu.adu.lms.unit.*` (including `LmsUserDetailsServiceUnitTest`) + **`10`** standalone domain/validator/policy classes — **zero Spring context, zero H2**. Service tests use `@ExtendWith(MockitoExtension.class)`, `@Mock`, and `@InjectMocks` to isolate collaborators and verify valid inputs, invalid inputs, and boundary values (null/blank/whitespace inputs, `quota - 1 / quota / quota + 1`, `day 0 / day 30 / day 31`, `holdUntil` exact boundary, `renewalCount = 0 / 1`).

| Responsible Team Member | Scrum Role | Primary Testing & QA Ownership |
|---|---|---|
| **Ibrahim Temur** (`231805033`) | Product Owner & QA Lead | Pure unit & Mockito suites (`32` classes / `280` tests), Selenium WebDriver 4 + NFR suite (`27` tests), `TEST_PLAN.md`, `TRACEABILITY_MATRIX.md`, `REVIEW.md` remediation |
| **Omer Faruk Kuş** (`231805026`) | Scrum Master & Release Manager | Sprint 2/3 integration & controller slices, `DEFECT_REPORT.md`, `RETROSPECTIVE.md`, Trello/charts, PDF/ZIP/Render live release verification |

*(Cross-review rule: each team member reviews the other member's work; AI-assisted code is always audited read-only by a separate agent.)*

- **Entry Criteria:** All `6/6` Sprint 3 stories implemented via strict TDD, `25` Thymeleaf templates offline (`0` CDNs), Seed v2 & `63` BCrypt accounts loading cleanly into H2.
- **Exit / Pass-Fail Criteria:** (1) `mvn.cmd -B test` → `100%` pass (`0` fail/err/skip); (2) `mvn.cmd -B verify -Psystem` → `27/27` pass; (3) ROI pyramid `Pure Unit > Integration > System`; (4) Python Seed v2 → `80/80` `OK`; (5) `validate_backlog.py` → `OVERALL: PASS`; (6) `ST-25` (`p95 <= 2000 ms`), `ST-26` (all `5` probes), `ST-27` (`0` CDN, `0` JS errors, overflow `<= 1 px`); (7) Independent `codex-review` `REVIEW.md` → `0` Critical/High/Medium open.

## 3.3 Verified ROI Test Pyramid & Non-Functional Measurements

| Testing Level / Suite | Tooling & Scope | Classes | Tests | Share | Result |
|---|---|---:|---:|---:|---|
| **Level 1 — Pure Unit** *(zero Spring/H2)* | JUnit 5 + Mockito + AssertJ (`22` `edu.adu.lms.unit.*` + `10` standalone classes) | **32** | **280** | **50.9%** | **PASS** |
| **Level 2 — Integration / Slice** | `@SpringBootTest`, `@DataJpaTest`, `@WebMvcTest`, MockMvc, in-memory H2, rollback & security | **58** | **243** | **44.2%** | **PASS** |
| **Level 3 — System / E2E + NFR** | Selenium WebDriver 4.31.0 (BOM) + POM + `HttpClient` + real Chrome (`-Psystem`) | **2** | **27** | **4.9%** | **PASS** |
| **Total Automated Maven Suite** | **`mvn.cmd -B test` (`523`) + `mvn.cmd -B verify -Psystem` (`27`)** | **92** | **550** | **100%** | **`0` fail/err/skip** |
| **Offline Seed v2 Pipeline** | `python -m unittest discover -s tools/data/tests` | `3` | **80** | — | **`OK`** |
| **Backlog & Reconciliation Validator** | `python tools/agile/validate_backlog.py` | — | — | — | **`OVERALL: PASS`** |

```text
          /\         Level 3: System / E2E + NFR   (27 tests,  4.9%,  2 classes)
         /  \
        /----\       Level 2: Integration / Slice (243 tests, 44.2%, 58 classes)
       /      \
      /--------\     Level 1: Pure Unit / Mockito (280 tests, 50.9%, 32 classes)
     ------------
     ROI Pyramid Check: 280 > 243 > 27  ==>  PASS (Optimal ROI Distribution)
```

- **`ST-25` (`NFR-005`) Chrome Latency (`5` warmup + `20` timed loads, limit `<= 2000 ms`):** `/catalog` `median=61 ms, p95=74 ms` · `/admin/dashboard` `median=52 ms, p95=67 ms` · `/desk/fines` `median=70 ms, p95=92 ms` (**> 20× faster than target**; Step 8 rerun: `p95` `76 / 87 / 89 ms`).
- **`ST-26` (`NFR-007`) Security Probes:** Unauthenticated `GET /admin/dashboard` → `302`; Member `GET` admin/desk routes → `403`; CSRF-less `POST /me/reservations` → `403`; IDOR `POST /me/loans/{otherId}/renew` → `403` (`renewalCount` unchanged); `SUSPENDED` `POST /me/reservations` → `403`.
- **`ST-27` (`NFR-004`) Offline & Responsive:** CDP `Emulation.setDeviceMetricsOverride` (`1440×900` & `390×844`, `window.innerWidth` verified) across librarian & member routes → `0` external CDN requests, overflow `<= 1 px`, HTTP `200`, `0` `"Internal Server Error"`, `0` `SEVERE` console errors.

<div style="page-break-before: always;"></div>

## 3.4 System Tests Table (`ST-01`..`ST-27` — Mandatory 6-Column Format)

<table style="font-size:7.2pt; table-layout:fixed; width:100%; overflow-wrap:anywhere;">
  <thead>
    <tr>
      <th style="width:6.5%; white-space:nowrap;">ID</th><th style="width:12.5%;">Use case / Story</th><th style="width:30%;">Steps and test data</th><th style="width:23.5%;">Expected result</th><th style="width:21%;">Actual result</th><th style="width:6.5%;">Status</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><code>ST-01</code></td><td><code>UC-01</code> / <code>LMS-004</code></td><td>Sign in as <code>syn-lib-0001</code> / <code>StaffPass2025!</code>; open <code>/catalog</code>; search ISBN-13 of seeded book #0; open detail.</td><td>Matching title appears and detail shows full metadata and ISBN-13.</td><td>Title rendered in search list and detail loaded with exact ISBN-13.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-02</code></td><td><code>UC-01</code> / <code>LMS-004</code></td><td>Sign in as <code>syn-lib-0001</code>; open <code>/catalog/9999999999999</code>.</td><td>Custom offline <code>404</code> error page renders w/o stacktrace.</td><td>Styled offline <code>404</code> rendered with zero stacktrace.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-03</code></td><td><code>UC-03</code> / <code>LMS-005</code></td><td>Create book ISBN <code>9781999999001</code> (<code>Refactoring Selenium E2E</code>) and register copy <code>LMS-COPY-99881</code>.</td><td>Redirects to copies page; copy persists in H2 as <code>AVAILABLE</code>.</td><td>Redirected cleanly; H2 verified <code>existsByBarcode == true</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-04</code></td><td><code>UC-03</code> / <code>LMS-005</code></td><td>Submit malformed ISBN <code>123-INVALID</code> on <code>/admin/books/new</code>.</td><td>Inline validation error shown; stays on <code>/admin/books</code>.</td><td>Rejected with inline error; URL remained on <code>/admin/books</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-05</code></td><td><code>UC-04</code> / <code>LMS-006</code></td><td>Create synthetic <code>SYN-STU-9801</code>, edit profile, Suspend, then Reactivate.</td><td>Created <code>ACTIVE</code>; persists <code>SUSPENDED</code> then restored <code>ACTIVE</code>.</td><td>Success banner shown; H2 confirmed both transitions.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-06</code></td><td><code>UC-04</code> / <code>LMS-006</code></td><td>Submit <code>SYN-STU-9802</code> with non-synthetic email <code>real.user@gmail.com</code> (<code>BR-018</code>).</td><td>Validation rejects email; member NOT persisted.</td><td>Validation error shown; <code>existsByMemberIdIgnoreCase == false</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-07</code></td><td><code>UC-02</code> / <code>LMS-003</code></td><td>Open <code>/login</code>; sign in <code>syn-lib-0001</code> / <code>StaffPass2025!</code>; click Sign Out (<code>POST /logout</code> w/ CSRF).</td><td>Redirects to <code>/admin/dashboard</code>; logout redirects to <code>/login?logout</code>.</td><td>Dashboard showed <code>syn-lib-0001</code>; logout hit <code>/login?logout</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-08</code></td><td><code>UC-02</code> / <code>LMS-003</code></td><td>Open <code>/login</code>; submit <code>syn-lib-0001</code> / <code>IncorrectPass!</code>.</td><td>Redirects to <code>/login?error</code> w/ generic message.</td><td>Landed on <code>/login?error</code> showing <code>"Invalid username or password"</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-09</code></td><td><code>UC-05</code> / <code>LMS-007</code></td><td>On <code>/desk/checkout</code>, preview and confirm <code>SYN-STU-9801</code> + <code>LMS-COPY-99881</code>.</td><td>Atomic loan created; copy becomes <code>LOANED</code>.</td><td>Loan persisted; H2 verified copy status <code>LOANED</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-10</code></td><td><code>UC-05</code> / <code>LMS-007</code></td><td>On <code>/desk/checkout</code>, preview <code>SYN-STU-9801</code> + first seeded <code>referenceOnly</code> copy (<code>BR-014</code>).</td><td>Preview blocks checkout citing <code>referenceOnly</code> violation.</td><td>Preview rendered violation containing <code>"reference"</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-11</code></td><td><code>UC-06</code> / <code>LMS-010</code></td><td>On <code>/desk/return</code>, preview and confirm return of <code>LMS-COPY-99881</code> (no queue).</td><td>Loan closed (<code>RETURNED</code>); copy transitions to <code>AVAILABLE</code>.</td><td>Return completed; H2 verified copy status <code>AVAILABLE</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-12</code></td><td><code>UC-06</code> / <code>LMS-010</code></td><td>On <code>/desk/return</code>, preview <code>LMS-COPY-99881</code> while already <code>AVAILABLE</code>.</td><td>Preview rejects return (<code>"cannot be returned"</code>).</td><td>Displayed rejection text containing <code>"cannot be returned"</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-13</code></td><td><code>UC-07</code> / <code>LMS-014</code></td><td>Check out <code>LMS-COPY-99881</code> to <code>SYN-STU-9801</code>; sign in as member; click Renew on <code>/me/account</code>.</td><td>Extended once (<code>renewalCount = 1</code>, <code>checkoutDate + 60</code>).</td><td><code>.alert-success</code> rendered; H2 verified <code>renewalCount == 1</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-14</code></td><td><code>UC-07</code> / <code>LMS-014</code></td><td>Inspect renewed loan from <code>ST-13</code> on <code>/me/account</code> (<code>BR-005</code>).</td><td>Renew button absent/disabled; shows <code>"Max 1 renewal used"</code>.</td><td>Renew form count <code>== 0</code>; label rendered.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-15</code></td><td><code>UC-08</code> / <code>LMS-017</code></td><td>Create <code>SYN-STU-9803</code>; reserve fully-loaned <code>9781999999001</code>; return <code>LMS-COPY-99881</code>.</td><td><code>WAITING</code> pos 1; return Observer promotes copy to <code>RESERVED</code> / <code>READY</code>.</td><td>Success banner shown; H2 verified copy status <code>RESERVED</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-16</code></td><td><code>UC-08</code> / <code>LMS-017</code></td><td>As <code>SYN-STU-9801</code>, open detail page of book w/ <code>&gt;= 1</code> <code>AVAILABLE</code> copy (<code>BR-012</code>).</td><td>Reservation form (<code>POST /me/reservations</code>) NOT rendered.</td><td>Zero <code>form[action$='/me/reservations']</code> elements rendered.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-17</code></td><td><code>UC-08</code> / <code>LMS-012</code></td><td>As <code>SYN-STU-9803</code>, view <code>/me/notifications</code>, then cancel <code>READY</code> hold on <code>/me/account</code>.</td><td><code>HOLD_READY</code> shown; cancel releases copy back to <code>AVAILABLE</code>.</td><td>Notification visible; cancel succeeded; copy <code>AVAILABLE</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-18</code></td><td><code>UC-08</code> / <code>LMS-012</code></td><td>As <code>syn-lib-0001</code>, open <code>/desk/reservations</code>; click Run Hold Expiry Check.</td><td>Runs via injected <code>Clock</code>; shows <code>"Hold expiry check complete"</code>.</td><td><code>.alert-success</code> displayed expected text w/ zero errors.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-19</code></td><td><code>UC-09</code> / <code>LMS-009</code>, <code>011</code></td><td>Open <code>/desk/fines/{fineId}/settle</code> for closed-loan <code>UNPAID</code> fine; click Pay Fine.</td><td>Transitions <code>UNPAID -&gt; PAID</code> w/ <code>.alert-success</code> (<code>BR-010</code>).</td><td>Success banner shown; H2 verified fine status <code>PAID</code>.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-20</code></td><td><code>UC-09</code> / <code>LMS-011</code></td><td>Open <code>/desk/fines/{fineId}/settle</code> for <code>ACTIVE</code>-loan <code>UNPAID</code> fine (<code>BR-010</code>).</td><td>Error banner cites <code>BR-010</code>; hides Pay form.</td><td><code>.alert-error</code> cited <code>BR-010</code>; zero Pay forms rendered.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-21</code></td><td><code>UC-10</code> / <code>LMS-013</code></td><td>As <code>SYN-STU-9801</code>, inspect <code>/me/account</code>.</td><td>Shows profile, Active Loans, 30-Day Cooldowns, fines, holds.</td><td>All sections rendered accurately.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-22</code></td><td><code>UC-10</code> / <code>LMS-013</code></td><td>Sign in as seeded <code>SUSPENDED</code> member; inspect <code>/me/account</code> (<code>BR-011</code>).</td><td>Login allowed; read-only view displays <code>SUSPENDED</code> &amp; <code>BR-011</code> banner.</td><td>Both notices rendered cleanly.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-23</code></td><td><code>UC-11</code> / <code>LMS-015</code>, <code>021</code></td><td>Open <code>/admin/dashboard</code> and <code>/admin/reports/overdue</code>; compare live counts &amp; <code>BigDecimal</code> unpaid total via <code>data-testid</code>.</td><td>Both match <code>bookRepository.count()</code> &amp; <code>FineSummaryService</code> identically.</td><td>Exact count &amp; <code>BigDecimal</code> parity verified (<code>REV-S3-010</code>).</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-24</code></td><td><code>UC-11</code> / <code>LMS-015</code>, <code>021</code></td><td>As <code>SYN-STU-9801</code>, open <code>/admin/dashboard</code> and <code>/admin/reports/overdue</code>.</td><td>Both return custom HTTP <code>403</code> page (<code>BR-001</code>, <code>FR-017</code>).</td><td>Both rendered <code>403</code> Forbidden error page.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-25</code></td><td><code>NFR-005</code> <em>(Perf)</em></td><td><code>5</code> warmup + <code>20</code> timed Chrome loads each: <code>/catalog</code>, <code>/admin/dashboard</code>, <code>/desk/fines</code> (URL + <code>main</code> asserted).</td><td><code>p95 &lt;= 2000 ms</code> on all three routes.</td><td><code>p95 = 74 ms / 67 ms / 92 ms</code> (<strong>&gt; 20× below limit</strong>; rerun <code>76/87/89 ms</code>).</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-26</code></td><td><code>NFR-007</code> <em>(Sec)</em></td><td><code>HttpClient</code> probes: unauth admin; member admin/desk/report; missing CSRF; IDOR renew; <code>SUSPENDED</code> reserve.</td><td>HTTP <code>302</code>, <code>403</code>, <code>403</code>, <code>403</code> (no mutation), <code>403</code>.</td><td>All 5 probes returned exact expected codes; zero mutation.</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>ST-27</code></td><td><code>NFR-004</code> <em>(Offline/Resp)</em></td><td>CDP <code>1440×900</code> &amp; <code>390×844</code> (<code>innerWidth</code> asserted) across librarian &amp; member routes + HTTP 200 + console logs.</td><td><code>0</code> CDN, overflow <code>&lt;= 1 px</code>, HTTP <code>200</code>, <code>0</code> <code>SEVERE</code> JS logs.</td><td>All checks passed with <code>0</code> CDN, <code>0</code> 500s, <code>0</code> JS errors (<code>REV-S3-011</code>).</td><td><strong>PASS</strong></td></tr>
  </tbody>
</table>

<!-- landscape:start -->
<h2 id="35-full-requirements-test-traceability-matrix">3.5 Full Requirements &amp; Test Traceability Matrix</h2>

<table style="font-size:7.0pt; table-layout:fixed; width:100%; word-wrap:break-word; overflow-wrap:anywhere;">
  <thead>
    <tr>
      <th style="width:4.5%;">UC</th><th style="width:10.5%;">Use Case</th><th style="width:11%;"><code>FR-*</code></th><th style="width:11%;"><code>BR-*</code></th><th style="width:9.5%;">Story (Status)</th><th style="width:19%;">Pure Unit Tests (Level 1)</th><th style="width:24.5%;">Integration / Slice Tests (Level 2)</th><th style="width:10%;">System (L3)</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><code>UC-01</code></td><td>Search &amp; Browse Catalog</td><td><code>FR-002,003,030*</code></td><td><code>BR-001,014,017</code></td><td><code>LMS-004</code> (Done), <code>LMS-018*</code></td><td><code>CatalogServiceUnitTest</code></td><td><code>BookSpecificationsTest</code>, <code>CatalogServiceTest</code>, <code>CatalogControllerSearchTest</code>, <code>CatalogControllerDetailTest</code>, <code>CatalogAccessControlTest</code></td><td><code>ST-01,02,25,27</code></td></tr>
    <tr><td><code>UC-02</code></td><td>Log In and Log Out</td><td><code>FR-016,017</code></td><td><code>BR-001,018</code></td><td><code>LMS-003</code> (Done)</td><td><code>MemberCirculationGuardUnitTest</code>, <strong><code>LmsUserDetailsServiceUnitTest</code></strong></td><td><code>DemoCredentialSeederTest</code>, <code>AuthenticationFlowIntegrationTest</code>, <code>RbacAccessControlIntegrationTest</code>, <code>SuspendedMemberAuthIntegrationTest</code>, <code>MemberCirculationGuardLiveStatusTest</code>, <code>CustomErrorPageTest</code></td><td><code>ST-07,08,24,26</code></td></tr>
    <tr><td><code>UC-03</code></td><td>Manage Books &amp; Copies</td><td><code>FR-001,004,005,031*</code></td><td><code>BR-001,014,017</code></td><td><code>LMS-001,005</code> (Done), <code>LMS-020*</code></td><td><code>BookAdminServiceUnitTest</code>, <code>CopyLifecycleServiceUnitTest</code>, <code>DomainBoundaryMatrixUnitTest</code>, <code>Isbn13ValidatorTest</code>, <code>BookCopyStateTest</code>, <code>EnumValuesTest</code></td><td><code>SchemaGenerationTest</code>, <code>EntityMappingTest</code>, <code>AssociationTest</code>, <code>ConstraintTest</code>, <code>SingleActiveLoanInvariantTest</code>, <code>BookAdminServiceTest</code>, <code>CopyLifecycleServiceTest</code>, <code>BookAdminControllerTest</code>, <code>BookAdminSecurityTest</code>, <code>CatalogLibrarianLinksTest</code></td><td><code>ST-03,04</code></td></tr>
    <tr><td><code>UC-04</code></td><td>Manage Members</td><td><code>FR-006,007,008</code></td><td><code>BR-001,002,011,018</code></td><td><code>LMS-006</code> (Done)</td><td><code>MemberAdminServiceUnitTest</code>, <code>DomainBoundaryMatrixUnitTest</code></td><td><code>MemberAdminServiceTest</code>, <code>MemberSpecificationsTest</code>, <code>MemberAdminControllerTest</code>, <code>MemberAdminSecurityTest</code>, <code>MemberInspectionSecurityTest</code>, <code>MemberTemplatesTest</code>, <code>MobileSidebarDrawerTest</code></td><td><code>ST-05,06</code></td></tr>
    <tr><td><code>UC-05</code></td><td>Borrow a Book</td><td><code>FR-005,009..011,013</code></td><td><code>BR-002,003,006,011,013,014,016,017</code></td><td><code>LMS-007</code> (Done)</td><td><code>CheckoutServiceUnitTest</code>, <code>LoanPolicyUnitTest</code>, <code>NaturalIdGeneratorUnitTest</code>, <code>DomainBoundaryMatrixUnitTest</code></td><td><code>CheckoutServiceTest</code>, <code>CirculationDeskControllerTest</code>, <code>CirculationDeskSecurityTest</code>, <code>CheckoutTemplatesTest</code>, <code>Sprint3ReviewFindingsRegressionTest</code></td><td><code>ST-09,10</code></td></tr>
    <tr><td><code>UC-06</code></td><td>Return a Book Copy</td><td><code>FR-005,012..015,022</code></td><td><code>BR-006..010,013,017</code></td><td><code>LMS-010,017</code> (Done)</td><td><code>ReturnServiceUnitTest</code>, <code>BookReturnedEventListenerUnitTest</code>, <code>FineCalculatorTest</code></td><td><code>ReturnServiceTest</code>, <code>ReturnControllerTest</code>, <code>ReturnSecurityTest</code>, <code>ReturnTemplatesTest</code>, <code>ReservationFlowIntegrationTest</code>, <code>Sprint3ReviewFindingsRegressionTest</code></td><td><code>ST-11,12,15</code></td></tr>
    <tr><td><code>UC-07</code></td><td>Renew Active Loan</td><td><code>FR-024</code></td><td><code>BR-003..006,011</code></td><td><code>LMS-014</code> (Done)</td><td><code>LoanRenewalServiceUnitTest</code>, <code>LoanPolicyUnitTest</code>, <code>DomainBoundaryMatrixUnitTest</code></td><td><code>LoanRenewalServiceTest</code>, <code>LoanRenewalControllerTest</code>, <code>LoanRenewalSecurityTest</code>, <code>Sprint3ReviewFindingsRegressionTest</code></td><td><code>ST-13,14,26</code></td></tr>
    <tr><td><code>UC-08</code></td><td>Reserve / Cancel Hold</td><td><code>FR-020..023</code></td><td><code>BR-011..014</code></td><td><code>LMS-008,017,012</code> (Done)</td><td><code>ReservationServiceUnitTest</code>, <code>ReservationExpiryServiceUnitTest</code>, <code>NotificationServiceUnitTest</code>, <code>BookReturnedEventListenerUnitTest</code>, <code>NaturalIdGeneratorUnitTest</code>, <code>EnumValuesTest</code></td><td><code>ReservationFlowIntegrationTest</code>, <code>RepositoryQueryTest</code>, <code>AssociationTest</code>, <code>MemberCirculationGuardLiveStatusTest</code>, <code>Sprint3ReviewFindingsRegressionTest</code></td><td><code>ST-15..18,26,27</code></td></tr>
    <tr><td><code>UC-09</code></td><td>Pay/Waive Fine &amp; Lost</td><td><code>FR-005,014,015,025..027*</code></td><td><code>BR-007..011,015,017</code></td><td><code>LMS-009,011</code> (Done), <code>LMS-016*</code></td><td><code>OverdueFineServiceUnitTest</code>, <code>FineSettlementServiceUnitTest</code>, <code>FineSummaryServiceUnitTest</code>, <code>FineCalculatorTest</code>, <code>DomainBoundaryMatrixUnitTest</code></td><td><code>OverdueFineServiceTest</code>, <code>FineSettlementServiceTest</code>, <code>FineSummaryServiceTest</code>, <code>FinesControllerTest</code>, <code>FineSettlementControllerTest</code>, <code>FinesSecurityTest</code>, <code>FineSettlementSecurityTest</code>, <code>FinesTemplatesTest</code>, <code>Sprint3ReviewFindingsRegressionTest</code></td><td><code>ST-19,20,25</code></td></tr>
    <tr><td><code>UC-10</code></td><td>Member Self-Service</td><td><code>FR-008,018</code></td><td><code>BR-001,002,006,010,013</code></td><td><code>LMS-013</code> (Done)</td><td><code>MemberAccountServiceUnitTest</code>, <code>FineSummaryServiceUnitTest</code></td><td><code>MemberAccountServiceTest</code>, <code>MemberAccountControllerTest</code>, <code>MemberAccountTemplatesTest</code>, <code>MemberInspectionSecurityTest</code>, <code>SuspendedMemberAuthIntegrationTest</code></td><td><code>ST-21,22</code></td></tr>
    <tr><td><code>UC-11</code></td><td>Dashboard &amp; Reports</td><td><code>FR-014,015,028,029,032*</code></td><td><code>BR-001,007,008,011</code></td><td><code>LMS-015,021</code> (Done), <code>LMS-019*</code></td><td><code>DashboardServiceUnitTest</code>, <code>OperationalReportServiceUnitTest</code>, <code>FineSummaryServiceUnitTest</code></td><td><code>DashboardServiceTest</code>, <code>OperationalReportServiceTest</code>, <code>DashboardAndReportControllerTest</code></td><td><code>ST-23..25,27</code></td></tr>
    <tr><td><code>Init</code></td><td>Seed v2 Startup</td><td><code>FR-019</code></td><td><code>BR-017,018</code></td><td><code>LMS-002</code> (Done)</td><td><code>SeedDateShifterTest</code></td><td><code>SeedDataLoader{Counts,DateShift,Guard,Idempotency,Integrity,LostLoan}Test</code>, <code>LibraryManagementApplicationTests</code></td><td>All + <code>80</code> Py</td></tr>
  </tbody>
</table>
<p style="font-size:7pt;"><em>*Asterisked FRs/stories are explicitly deferred to <code>v1.1</code> per <code>DEC-34</code> (<code>LMS-016</code>, <code>LMS-018</code>, <code>LMS-019</code>, <code>LMS-020</code>). Coverage: <strong>17/17</strong> in-scope stories, <strong>11/11</strong> UCs, <strong>28/28</strong> in-scope FRs, <strong>18/18</strong> BRs, <strong>12/12</strong> NFRs = <strong>100%</strong>.</em></p>

### Non-Functional Requirements Traceability (`NFR-001`..`NFR-012`)

<table style="font-size:7pt;">
  <thead><tr><th>NFR</th><th>Category</th><th>Verification Evidence</th><th>Status</th><th>NFR</th><th>Category</th><th>Verification Evidence</th><th>Status</th></tr></thead>
  <tbody>
    <tr><td><code>NFR-001</code></td><td>Usability (Stitch UI)</td><td><code>22</code> Stitch prototypes + <code>UI_GUIDE.md</code></td><td><strong>PASS</strong></td><td><code>NFR-007</code></td><td>Security (RBAC/CSRF/IDOR)</td><td><code>ST-26</code>, <code>24/24</code> CSRF, <code>0</code> XSS sinks</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>NFR-002</code></td><td>Desk Efficiency</td><td><code>ST-09..12</code>, <code>ST-19..20</code>, <code>USER_MANUAL.md</code></td><td><strong>PASS</strong></td><td><code>NFR-008</code></td><td>Credential Hygiene</td><td>BCrypt <code>account_credentials</code>, <code>0</code> JSON pwd</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>NFR-003</code></td><td>ACID Integrity</td><td><code>@MockitoSpyBean</code> rollback tests, <code>BR-017</code></td><td><strong>PASS</strong></td><td><code>NFR-009</code></td><td>Synthetic Privacy</td><td><code>@synthetic.lms.local</code>, <code>test_seed_data.py</code></td><td><strong>PASS</strong></td></tr>
    <tr><td><code>NFR-004</code></td><td>Offline Runtime</td><td><code>ST-27</code> (<code>0</code> CDN, <code>0</code> JS err, <code>&lt;=1px</code>)</td><td><strong>PASS</strong></td><td><code>NFR-010</code></td><td>Maintainability/Patterns</td><td>GoF State/Observer, Spec, <code>DCD-4a..4d</code></td><td><strong>PASS</strong></td></tr>
    <tr><td><code>NFR-005</code></td><td>Latency (<code>&lt;=2000ms</code>)</td><td><code>ST-25</code> <code>p95 = 74 / 67 / 92 ms</code></td><td><strong>PASS</strong></td><td><code>NFR-011</code></td><td>Testability (TDD)</td><td><strong>550/550</strong> Maven + <strong>80/80</strong> Python</td><td><strong>PASS</strong></td></tr>
    <tr><td><code>NFR-006</code></td><td>Startup &amp; Seed</td><td><code>&lt; 10 s</code> startup + Seed v2 idempotent</td><td><strong>PASS</strong></td><td><code>NFR-012</code></td><td>Portability / DB Safety</td><td><code>--release 17</code>, <code>data/db</code> untracked</td><td><strong>PASS</strong></td></tr>
  </tbody>
</table>
<!-- landscape:end -->

## 3.6 Full Cross-Sprint Defect Report (`DEF-S1-01`..`REV-S3-016`, `29` Defects)

<table style="font-size:6.4pt;">
  <thead>
    <tr>
      <th style="width:9%;">ID</th><th style="width:36%;">Description</th><th style="width:7%;">Severity</th><th style="width:27%;">Steps to reproduce</th><th style="width:9%;">Status</th><th style="width:12%;">Fix commit</th>
    </tr>
  </thead>
  <tbody>
    <tr><td><code>DEF-S1-01</code></td><td>[S1] <code>layout/base.html</code>: Thymeleaf replaced librarian sidebar before checking role; wrapped in <code>&lt;th:block th:if&gt;</code>.</td><td>Medium</td><td>Sign in as member, open <code>/catalog</code>, inspect sidebar.</td><td>Closed</td><td><code>0b53998</code></td></tr>
    <tr><td><code>DEF-S1-02</code></td><td>[S1] <code>detail.html</code>, <code>copy-management.html</code>: same-tag <code>th:if</code>+<code>th:replace</code> showed false REFERENCE ONLY badge.</td><td>Low</td><td>Open circulating title in catalog/copy manager.</td><td>Closed</td><td><code>1433e8f</code></td></tr>
    <tr><td><code>REV-S1-001</code></td><td>[S1] <code>CopyLifecycleService</code>: guard ignored closed <code>LOST</code> loan history; blocked per <code>BR-017</code>.</td><td>Medium</td><td>Close loan as <code>LOST</code>; submit manual <code>LOST-&gt;AVAILABLE</code>.</td><td>Closed</td><td><code>b2bd928</code>, <code>6113e2c</code>, <code>a3a4e0e</code></td></tr>
    <tr><td><code>REV-S1-002</code></td><td>[S1] <code>BookForm</code>/<code>BookAdminService</code>: aggregate length missed <code>&gt;128</code>-char author/subject entry.</td><td>Medium</td><td>Submit book w/ 129-char author or subject; check 500.</td><td>Closed</td><td><code>6113e2c</code>, <code>a3a4e0e</code></td></tr>
    <tr><td><code>REV-S1-003</code></td><td>[S1] <code>MemberCirculationGuard</code>: cached status survived suspension; live DB lookup added.</td><td>Low</td><td>Login active member, suspend elsewhere, attempt renew.</td><td>Closed (S2)</td><td><code>40b8c3e</code>, <code>b338a5b</code></td></tr>
    <tr><td><code>REV-S1-004</code></td><td>[S1] <code>sidebar.js</code>/<code>lms.css</code>: missing mobile drawer toggle below <code>1024 px</code>.</td><td>Low</td><td>Open librarian dashboard at <code>390 px</code>; navigate to desk.</td><td>Closed (S2)</td><td><code>1d75d33</code></td></tr>
    <tr><td><code>REV-S1-007</code></td><td>[S1] <code>error.html</code>/<code>application.properties</code>: Whitelabel page exposed; offline template added.</td><td>Info</td><td>Visit unknown path (<code>404</code>) and admin route as member (<code>403</code>).</td><td>Closed (S2)</td><td><code>e6a0034</code>, <code>bd08c05</code></td></tr>
    <tr><td><code>DEF-S2-01</code></td><td>[S2] <code>lms.css</code>/<code>navbar.html</code>/<code>error.html</code>: <code>390 px</code> wrapping, underlined <code>.btn-primary</code>, bare label.</td><td>Low</td><td>At <code>390×844</code> inspect <code>/me/account</code> header &amp; <code>/error</code>.</td><td>Closed</td><td><code>f4cd0da</code></td></tr>
    <tr><td><code>REV-S2-001</code></td><td>[S2] <code>MemberAdminService</code>/<code>form</code>: allowed changing <code>memberType</code>, breaking prefix/quota.</td><td>Medium</td><td>Edit <code>SYN-STU-0001</code>, POST staff type, inspect saved type.</td><td>Closed</td><td><code>2525b57</code>, <code>87df001</code></td></tr>
    <tr><td><code>REV-S2-003</code></td><td>[S2] <code>MemberAdminController</code>: out-of-range page inverted range; bad enum returned <code>400</code>.</td><td>Low</td><td>Open <code>/admin/members?page=5</code> &amp; invalid status filter.</td><td>Closed</td><td><code>2525b57</code>, <code>87df001</code></td></tr>
    <tr><td><code>REV-S2-002</code></td><td>[S2] <code>OverdueFineService</code>/<code>MemberAccountService</code>: live accrual mixed into persisted total.</td><td>Low</td><td>Advance clock 1 day w/o sync; compare <code>/desk/fines</code> vs <code>/me/account</code>.</td><td>Closed (S3)</td><td><code>17066f2</code>, <code>d9be640</code>, <code>0ce5368</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S2-004</code></td><td>[S2] <code>OverdueFineService</code>/<code>CheckoutService</code>: lazy author <code>N+1</code> &amp; unsynchronized ID scan.</td><td>Low</td><td>Log SQL on ledger; request two IDs concurrently.</td><td>Closed (S3)</td><td><code>d9be640</code>, <code>cfa95d6</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>DEF-S3-01</code></td><td>[S3] <code>favicon.svg</code>/shells: missing favicon caused Chrome <code>SEVERE</code> <code>404</code> console error.</td><td>Low</td><td>Run <code>ST-27</code> in fresh Chrome; inspect console for <code>/favicon.ico</code>.</td><td>Closed</td><td><code>59d4b35</code></td></tr>
    <tr><td><code>DEF-S3-02</code></td><td>[S3] <code>FunctionalFlowsSystemIT</code>: <code>@DisplayName</code> transposed <code>UC-02/03/04</code> (merged w/ <code>REV-S3-013</code>).</td><td>Low</td><td>Compare <code>ST-03..08</code> labels against frozen <code>USE_CASES.md</code>.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-001</code></td><td>[S3] <code>ReservationService</code>/<code>Expiry</code>: returning 2 copies promoted 2nd unusable <code>READY</code> hold.</td><td><strong>High</strong></td><td>Queue 2 members on title; return 2 copies; count <code>READY</code> holds.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-002</code></td><td>[S3] Circulation services: inconsistent locks across expiry/cancel/checkout/return.</td><td><strong>High</strong></td><td>Trace SQL for concurrent expire vs cancel &amp; checkout vs return.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-003</code></td><td>[S3] <code>LoanRenewalService</code>/<code>ReturnService</code>: loan loaded before book lock → stale count.</td><td><strong>High</strong></td><td>Run 2 concurrent renewals at count <code>0</code> &amp; concurrent return.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-004</code></td><td>[S3] <code>FineSettlementService</code>/<code>FineRepository</code>: unlocked settlement overwrite risk.</td><td><strong>High</strong></td><td>Submit pay &amp; waive concurrently on same closed-loan fine.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-005</code></td><td>[S3] <code>NaturalIdGenerator</code>: row-count shrink rolled back counter; now strictly monotonic.</td><td><strong>High</strong></td><td>Generate ID, delete highest row, request next ID, compare suffix.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-006</code></td><td>[S3] <code>CheckoutService</code>/<code>ReservationService</code>: null <code>holdUntil</code>/<code>queuePosition</code> allowed.</td><td>Medium</td><td>Checkout w/ null <code>holdUntil</code> or missing hold during fulfillment.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-007</code></td><td>[S3] <code>CheckoutService</code>/<code>LoanRepository</code>: barcode-only check allowed duplicate ISBN loan.</td><td>Medium</td><td>Loan 1 copy to member, then checkout 2nd copy of same ISBN.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-008</code></td><td>[S3] <code>ReservationService</code>: status checked before ownership → IDOR state leak.</td><td>Medium</td><td>As other member, cancel open &amp; closed holds; compare responses.</td><td>Closed</td><td><code>cc8f748</code>, <code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-009</code></td><td>[S3] <code>OperationalReportService</code>: dual read risked header/row divergence.</td><td>Medium</td><td>Settle fine between summary &amp; ledger reads in controlled test.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-010</code></td><td>[S3] <code>FunctionalFlowsSystemIT</code>/templates: <code>ST-23</code> checked substring, not <code>BigDecimal</code>.</td><td>Medium</td><td>Alter unpaid total by 0.01 in fixture; run <code>ST-23</code>.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-011</code></td><td>[S3] <code>NonFunctionalNfrSystemIT</code>: timing/viewport checks missed redirects &amp; member routes.</td><td>Medium</td><td>Run <code>ST-25</code> w/ redirect &amp; <code>ST-27</code> w/ <code>390 px</code> outer window.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-012</code></td><td>[S3] <code>DeskReservationController</code>/<code>desk/reservations.html</code>: missing staff reserve-on-behalf.</td><td>Medium</td><td>Open <code>/desk/reservations</code> as librarian; attempt reserve for member.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-014</code></td><td>[S3] <code>FunctionalFlowsSystemIT</code>: ordered journey tests share earlier records.</td><td>Low</td><td>Run <code>ST-09</code> alone on fresh H2 without <code>ST-03</code> &amp; <code>ST-05</code>.</td><td>Deferred</td><td>Deferred (<code>v1.1</code>)</td></tr>
    <tr><td><code>REV-S3-015</code></td><td>[S3] Unit tests: self-derived matrix, bypassed <code>COPY_AVAILABLE</code>, unverified batching.</td><td>Low</td><td>Alter transition, allow hold on available copy, or skip batching.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
    <tr><td><code>REV-S3-016</code></td><td>[S3] <code>ReturnResult</code>/<code>LoanRenewalController</code>: omitted <code>BR-006</code> cooldown date/reminder.</td><td>Low</td><td>Renew at desk, check flash, return copy, check allowed date.</td><td>Closed</td><td><code>80d06ba</code></td></tr>
  </tbody>
</table>

| Severity Summary (S1–S3) | Found | Closed | Open | Deferred (`v1.1`) |
|---|---:|---:|---:|---:|
| **Critical / High / Medium / Low / Info** | `0` / `5` / `11` / `12` / `1` | `0` / `5` / `11` / `11` / `1` | **`0`** | `1` (`REV-S3-014`) |
| **Total** | **`29`** | **`28`** | **`0`** | **`1`** |

---

<div style="page-break-before: always;"></div>

# Part 4 — Updated `v1.0` Domain Model, SSDs & DCDs

## 4.1 Updated Domain Model — `v1.0` Final Release (HW01 → `v1.0`)

The frozen HW01 conceptual model (`docs/01-proposal/images/domain-model.mmd`: 7 entities, 6 enums / 18 values) remains untouched for academic traceability. Below is the implemented `v1.0` domain model (`docs/03-design/DOMAIN_MODEL_V1.md`): **8 entities** (+`Notification`) and **7 enums / 24 values** (`ReservationStatus` expanded to 5 values + `NotificationType` added with 3 values per `DEC-31` Option B3).

<img src="../../03-design/images/domain-model-v1.svg" alt="ADU LMS Domain Model v1.0" style="max-height: 222mm; width: 100%; object-fit: contain;">

<div style="page-break-before: always;"></div>

| Model Element | HW01 Conceptual Baseline | `v1.0` Implemented Release | Rationale / Story |
|---|---|---|---|
| **Domain Entities** | `7` (`Book`, `BookCopy`, `Member`, `Librarian`, `Loan`, `Fine`, `Reservation`) | **`8`** (+ **`Notification`**) | In-app hold alerts (`CON-004`, `LMS-017`, `LMS-012`) |
| **Enumerations** | `6` enums / **`18`** values | **`7`** enums / **`24`** values (`21` HW01 + `3` `NotificationType`) | `ReservationStatus` terminal states + `NotificationType` |
| **`Reservation` Fields** | `reservationId`..`holdUntil` | + `closedOn`, `closedBy`, `fulfilledLoan`, nullable `queuePosition`, `openMemberBookKey` | Audit trail, queue compaction, max-1-open-hold guard |
| **`Loan` & Security** | `compensationAmount [derived]` | + `activeCopyBarcode` (nullable unique); separate `account_credentials` | `BR-017` H2 uniqueness (`DEC-27`) & BCrypt (`DEC-29`) |
| **Deferred to `v1.1`** | Lost-copy compensation settlement | `LostCompensation` + `CompensationStatus` (Option A3) | Documented in `SPIKE_LMS-008.md` (`LMS-016`, `DEC-34`) |

## 4.2 Sprint 3 System Sequence Diagrams (`SSD-10`..`SSD-14`) & Full `v1.0` Index

All nine prior black-box SSDs (`SSD-1`..`SSD-4` in `SPRINT1_SSD.md`, `SSD-5`..`SSD-9` in `SPRINT2_SSD.md`) remain indexed in [`SPRINT3_SSD.md`](../../03-design/SPRINT3_SSD.md); the **five new Sprint 3 SSDs** are embedded directly below.

| Diagram | Sprint | Story | Frozen Use Case(s) |
|---|---|---|---|
| **SSD-1..SSD-4** *(Sprint 1)* | 1 | `LMS-003`..`LMS-005` | `UC-01`, `UC-02`, `UC-03`, `UC-10` |
| **SSD-5..SSD-9** *(Sprint 2)* | 2 | `LMS-006`, `007`, `009`, `010`, `013` | `UC-04`, `UC-05`, `UC-06`, `UC-09`, `UC-10`, `UC-11` |
| **SSD-10:** FIFO Reservation & Observer Hold Promotion | **3** | `LMS-017` | `UC-08`, `UC-06`, `UC-05` |
| **SSD-11:** Reservation Cancel & 3-Day Hold Expiry | **3** | `LMS-012` | `UC-08` |
| **SSD-12:** Desk Fine Payment & Waiver | **3** | `LMS-011` | `UC-09` |
| **SSD-13:** Once-Only Loan Renewal w/ Reserved Guard | **3** | `LMS-014` | `UC-07` |
| **SSD-14:** Operational Dashboard & Overdue Report | **3** | `LMS-015`, `LMS-021` | `UC-11` |

### SSD-10 — FIFO Reservation, Observer Hold Promotion & Pickup (`LMS-017`)

<img src="../../03-design/images/ssd-lms-017-reservation-promotion.svg" alt="SSD-10 LMS-017 Reservation and Hold Promotion" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-11 — Reservation Cancellation & 3-Day Hold Expiry (`LMS-012`)

<img src="../../03-design/images/ssd-lms-012-cancel-expire-hold.svg" alt="SSD-11 LMS-012 Cancel and Expire Hold" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-12 — Desk Fine Payment & Waiver (`LMS-011`)

<img src="../../03-design/images/ssd-lms-011-fine-settlement.svg" alt="SSD-12 LMS-011 Fine Settlement" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-13 — Once-Only Loan Renewal w/ Reserved Guard (`LMS-014`)

<img src="../../03-design/images/ssd-lms-014-loan-renewal.svg" alt="SSD-13 LMS-014 Loan Renewal" style="max-height: 175mm; width: 100%; object-fit: contain;">

### SSD-14 — Operational Dashboard KPIs & Overdue Report (`LMS-015`, `LMS-021`)

<img src="../../03-design/images/ssd-lms-015-021-dashboard-reports.svg" alt="SSD-14 LMS-015 and LMS-021 Dashboard and Reports" style="max-height: 175mm; width: 100%; object-fit: contain;">

<!-- landscape:start -->
<h2>4.3 Sprint 3 Design Class Diagrams (<code>DCD-4a</code>..<code>DCD-4d</code> — White-Box, Synced w/ <code>80d06ba</code>)</h2>
<p>Four cohesive white-box DCDs complement the six Sprint 1+2 views (<code>DCD-1</code>..<code>DCD-3c</code> in <code>docs/03-design/SPRINT2_DCD.md</code>), documenting all <code>142</code> main Java classes in <code>v1.0</code>, including post-review locking &amp; reserve-on-behalf methods (<code>REV-S3-002..007, 012</code>).</p>
<h3>DCD-4a — <code>v1.0</code> Domain Extensions, Notifications, Scalar Lock Queries &amp; NaturalIdGenerator (<code>ACT-S3-01</code>, <code>ACT-S3-03</code>, <code>REV-S3-002/005</code>)</h3>
<img src="../../03-design/images/dcd-4a-v1-domain-notifications.svg" alt="DCD-4a Domain Extensions and Notifications" style="max-height: 138mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4b — GoF Observer Hold Promotion &amp; Reservation Subsystem (<code>LMS-017</code>, <code>LMS-012</code>, <code>REV-S3-012</code>)</h3>
<img src="../../03-design/images/dcd-4b-reservations-observer.svg" alt="DCD-4b Reservations and Observer" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4c — Fine Settlement, Shared KPI Summary &amp; Loan Renewal (<code>LMS-011</code>, <code>LMS-014</code>, <code>REV-S3-003/004/007</code>)</h3>
<img src="../../03-design/images/dcd-4c-fines-settlement-renewal.svg" alt="DCD-4c Fine Settlement and Loan Renewal" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-4d — Operational Dashboard KPIs &amp; Overdue Report (<code>LMS-015</code>, <code>LMS-021</code>)</h3>
<img src="../../03-design/images/dcd-4d-dashboard-reports.svg" alt="DCD-4d Dashboard and Overdue Reports" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h2 id="part-5--burndown-velocity-chart-trello-evidence">Part 5 — Burndown, Velocity Chart &amp; Trello Evidence</h2>
<p>Generated reproducibly offline via <code>tools/agile/make_sprint3_charts.py</code> directly from <code>docs/04-sprints/sprint-3/SPRINT_BACKLOG.md</code> §7. All <strong>24/24 pts</strong> reached <code>0</code> remaining on Day 7 (<code>2027-01-05</code>), leaving Days 8–11 dedicated to the ROI test pyramid, UML/manual deliverables, independent Codex review, and strict TDD fixes.</p>
<h3>5.1 Sprint 3 Burndown Chart (<code>2026-12-29</code> to <code>2027-01-12</code>)</h3>
<img src="images/sprint-3-burndown.svg" alt="Sprint 3 Burndown Chart" style="max-height: 132mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.2 Three-Sprint Velocity Chart (<code>S1: 26</code> · <code>S2: 22</code> · <code>S3: 24</code> · Avg <code>24.0 pts/sprint</code>)</h3>
<p>Total <code>v1.0</code> delivery: <strong>72 / 88 story points (81.8%)</strong> across <strong>17 / 21 stories</strong>, with <strong>100%</strong> delivery rate against committed/selected sprint scope in all three sprints.</p>
<img src="images/sprint-3-velocity.svg" alt="Three-Sprint Velocity Chart" style="max-height: 136mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.3 Trello Start Snapshot (<code>2026-12-31</code> — <code>Sprint 3 Commit: 4</code>, <code>Stretch: 6</code>, <code>Done: 13</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2300 px, <code>587,819</code> bytes, SHA-256 <code>8E72C101A2D11FE3B95E835811441E7FB8116A33BDF999422AD404247AAE0E9C</code>). See <code>docs/02-inception/TRELLO_BOARD.md</code> §11.</p>
<img src="images/trello-start.png" alt="Trello Sprint 3 Start Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.4 Trello Midpoint Snapshot (<code>2026-12-31</code> — <code>14/24 pts = 58.3%</code>, <code>Done: 16</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2400 px, <code>541,386</code> bytes, SHA-256 <code>F73E2EC070B6E7B639C9128A4BB9D7F6A7C8BB297A2045B6E013CAB90142BE07</code>) showing <code>LMS-017 (6/6)</code>, <code>LMS-012 (5/5)</code>, and <code>LMS-011 (5/5)</code> completed. See <code>docs/02-inception/TRELLO_BOARD.md</code> §12.</p>
<img src="images/trello-mid.png" alt="Trello Sprint 3 Midpoint Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.5 Trello Closure Snapshot (<code>2027-01-01</code> — <code>Sprint 3 Commit: 0</code>, <code>In Progress: 0</code>, <code>Stretch: 4</code>, <code>Done: 19</code>)</h3>
<p>Unauthenticated headless Chrome CDP capture (<code>--lang=en-US</code>, 3840×2400 px, <code>479,014</code> bytes, SHA-256 <code>FAA87A50B07F60DCE9755110249E7D5123389F3461251A4BEA68C66460202AA5</code>) with <code>Done</code> scrolled to bottom showing all 6 Sprint 3 cards (<strong>30/30</strong> S3 / <strong>87/87</strong> total checklists). See <code>docs/02-inception/TRELLO_BOARD.md</code> §13.</p>
<img src="images/trello-end.png" alt="Trello Sprint 3 Closure Snapshot" style="max-height: 150mm; width: 100%; object-fit: contain;">
<!-- landscape:end -->

---

# Part 6 — UI Gallery, User Manual & Skydive Demo Script

## 6.1 Responsive `v1.0` User Interface Gallery (`1440px` Desktop & `390px` Mobile — `0` CDNs)

All `25` Thymeleaf templates use exclusively local assets (`lms.css`, `sidebar.js`, `favicon.svg`) derived from the `ADU LMS Academic Blue & Teal` Stitch MCP design system (`docs/03-design/ui/UI_GUIDE.md`).

### Sign-In Portal & Catalog Search (`1440×900`)

<table>
  <tr>
    <th style="width:50%;">Sign-In Portal (<code>/login</code>)</th>
    <th style="width:50%;">Catalog Search (<code>/catalog</code>)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-login-1440.png" alt="Login 1440px" style="max-height: 75mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-catalog-1440.png" alt="Catalog 1440px" style="max-height: 75mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### Operational Dashboard (`LMS-015` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">Operational Dashboard (<code>/admin/dashboard</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-dashboard-1440.png" alt="Dashboard 1440px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-dashboard-390.png" alt="Dashboard 390px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

<div style="page-break-before: always;"></div>

### Desk Reservations Queue (`LMS-017`, `LMS-012` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">Desk Reservations (<code>/desk/reservations</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-reservations-1440.png" alt="Reservations 1440px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-reservations-390.png" alt="Reservations 390px" style="max-height: 92mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

<div style="page-break-before: always;"></div>

### Fine Settlement (`LMS-011`) & Overdue/Unpaid Report (`LMS-021`)

<table>
  <tr>
    <th style="width:50%;">Fine Settlement (<code>/desk/fines/{id}/settle</code> — 1440×900)</th>
    <th style="width:50%;">Overdue &amp; Unpaid Report (<code>/admin/reports/overdue</code> — 1440×900)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-fine-settle-1440.png" alt="Fine Settlement 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-overdue-report-1440.png" alt="Overdue Report 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### Member Self-Service (`LMS-013`, `LMS-014` — Desktop `1440px` & Mobile `390px`)

<table>
  <tr>
    <th style="width:72%;">My Account (<code>/me/account</code> — 1440×900)</th>
    <th style="width:28%;">Mobile (390×844)</th>
  </tr>
  <tr>
    <td><img src="images/ui/ui-member-account-1440.png" alt="Member Account 1440px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
    <td><img src="images/ui/ui-member-account-390.png" alt="Member Account 390px" style="max-height: 82mm; width:100%; object-fit:contain;"></td>
  </tr>
</table>

### In-App Hold Notifications (`LMS-017` — Desktop `1440×900`)

<img src="images/ui/ui-notifications-1440.png" alt="Notifications 1440px" style="max-height: 92mm; width:100%; object-fit:contain;">

<div style="page-break-before: always;"></div>

## 6.2 Short User Manual (`docs/04-sprints/sprint-3/USER_MANUAL.md`)

- **Startup (`100%` offline, `NFR-004`):** Run `.\mvnw.cmd spring-boot:run` (Java 17+ / Maven 3.9.16), then open `http://localhost:8080` (auto-seeds Seed v2 into `./data/db/lms`; delete `./data/db/` to reset cleanly).
- **Synthetic Demo Accounts (`BR-018`, zero passwords in JSON, BCrypt in `account_credentials`):**

| Role / Member Type | Example Login | Demo Password | Quota (`BR-002`) | Key Routes & Access |
|---|---|---|---|---|
| **Librarian** (`ROLE_LIBRARIAN`) | `syn-lib-0001` | `StaffPass2025!` | N/A | `/admin/dashboard`, `/admin/books/**`, `/admin/members/**`, `/admin/reports/overdue`, `/desk/**`, local `/h2-console` |
| **Student** (`ROLE_MEMBER`) | `SYN-STU-0001` | `StudentPass2025!` | `3` books (`30` d) | `/catalog`, `/me/account`, renewal, FIFO reserve/cancel, `/me/notifications` |
| **Student (`SUSPENDED`)** | `SYN-STU-0018` | `StudentPass2025!` | Blocked (`BR-011`) | Read-only `/me/account` w/ `BR-011` banner; borrow/renew/reserve return `403` |
| **Academic Staff** (`ROLE_MEMBER`) | `SYN-STF-0001` | `FacultyPass2025!` | `7` books (`30` d) | Same self-service features as Student with 7-book quota |
| **Admin Staff** (`ROLE_MEMBER`) | `SYN-ADM-0001` | `AdminStaffPass2025!` | `3` books (`30` d) | Same self-service features as Student with 3-book quota |

- **Step-by-Step Librarian Workflows (`ROLE_LIBRARIAN`):**
  1. **Dashboard (`LMS-015` — `/admin/dashboard`):** View live KPIs (`782` titles [`779` circ, `3` ref], `1,706` copies across 5 states, `59` active loans, unpaid fines count & `TRY` total via `FineSummaryService`).
  2. **Catalog & Copies (`LMS-004`, `005` — `/catalog`, `/admin/books/**`):** Search by title/author/ISBN-13; register books (`<=128`-char author/subject validation) and `LMS-COPY-*` barcodes; run legal GoF `BookCopyState` transitions (`AVAILABLE <-> MAINTENANCE`; `LOANED`/`RESERVED`/closed-`LOST` locked server-side).
  3. **Members (`LMS-006` — `/admin/members/**`):** Register synthetic `SYN-(STU|STF|ADM)-####` (`@synthetic.lms.local`), edit profile (`memberId`/`memberType` immutable), suspend/reactivate (live `BR-011` enforcement), and inspect loans/cooldowns/fines/holds.
  4. **Checkout & Return (`LMS-007`, `010` — `/desk/checkout`, `/desk/return`):** Preview all 10 eligibility rules simultaneously before confirming atomic 30-day checkout. On return, compute `0.25 TRY/day` uncapped fine atomically, display `firstAllowedBorrowDate` on renewed returns (`BR-006`), and publish GoF Observer `BookReturnedEvent` to promote FIFO pos 1 (`READY`, 3-day hold, in-app `HOLD_READY` alert).
  5. **Reservations & Expiry (`LMS-017`, `012` — `/desk/reservations`):** Filter `OPEN`/`ALL` holds, place **reserve-on-behalf** (`POST /desk/reservations`), cancel holds (promoting next waiting or releasing copy), or run **Hold Expiry Check** (`Clock`-injected; `WAITING` never expires).
  6. **Fines & Overdue Report (`LMS-009`, `011`, `021` — `/desk/fines`, `/admin/reports/overdue`):** Sync active overdue fines idempotently; Pay (`PAID`) or Waive (`WAIVED`) **closed-loan** fines only (`BR-010` hides buttons on `ACTIVE` loans); inspect overdue loans ordered by `overdueDays` desc with exact KPI parity vs. `/admin/dashboard`.
- **Step-by-Step Member Workflows (`ROLE_MEMBER`):** View IDOR-safe **`/me/account`** (`Active Loans`, `30-Day Cooldowns`, fines, holds); **Reserve** unavailable circulating titles on `/catalog/{isbn13}`; **Renew** eligible loans once (`+30` d → `checkout + 60`, blocked if overdue/blocked/reserved); **Cancel** own holds; read/dismiss in-app hold alerts on **`/me/notifications`**.
- **Core Business Rules (`BR-001`..`BR-018`):** Quotas `7/3/3` (`BR-002`); `30`-day loans (`BR-003`); max `1` renewal (`BR-004`/`005`); `30`-day post-renewal cooldown (`BR-006`); zero grace & uncapped `0.25 TRY/day` fine (`BR-007`..`009`); settlement only on closed loans & live `BR-011` blocking (`BR-010`/`011`); FIFO holds & `3`-day `READY` window (`BR-012`/`013`); non-circulating `referenceOnly` (`BR-014`); personal ID card (`BR-016`); single `ACTIVE` loan/copy (`BR-017`); 100% synthetic data (`BR-018`).

## 6.3 Skydive + NVIDIA Recording Demo Script (`docs/04-sprints/sprint-3/DEMO_SCRIPT.md`)

- **Recording Protocol (NVIDIA App / GeForce Experience):** Press **`Alt+F9`** to start (fallback: **`Alt+Z` → Record → Start**), wait `2 s`, execute 8 deterministic scenes (**`~8:30` min**, strictly inside HW05's **`5–10 min`** window), hold **`3 s`** on final green `BUILD SUCCESS`, then press **`Alt+F9`** to stop and save (`%USERPROFILE%\Videos\NVIDIA\...`).
- **8-Scene Flow:** (1) Login negative/happy & Dashboard KPIs → (2) Catalog, `referenceOnly` & GoF copy guard → (3) `SYN-STU-0018` `SUSPENDED` guard → (4) Checkout blocked/happy & Return Observer → (5) FIFO Reservations, reserve-on-behalf & Hold Expiry → (6) Fines `BR-010` (`FINE-0033` vs. `FINE-0032`) & Overdue Report parity → (7) Member `/me/account`, `/me/notifications`, DevTools `0` CDN & `390px` drawer → (8) **Live Visible-Browser Selenium WebDriver 4 Run** (3 tests):

```powershell
$tests = @(
  "st07AuthLoginLogoutHappy",
  "st08AuthWrongPasswordRejected",
  "st23DashboardAndReportConsistent"
) -join "+"
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem `
  "-Dselenium.headless=false" "-Dselenium.slowMoMs=400" `
  "-Dit.test=FunctionalFlowsSystemIT#$tests"
```

---

<div style="page-break-before: always;"></div>

# Part 7 — Independent Review & Whole-Project Retrospective

## 7.1 Independent Read-Only Codex Audit (`docs/04-sprints/sprint-3/REVIEW.md`)

- **Auditor:** OpenAI Codex **`gpt-6.3-astra`** (`effort: high`, `sandbox: read-only`, `task_id: review-myc4bzwv-e52059bc`, `thread_id: 01a2ce25-b131-75c0-83e1-36ad1c1b73e3`, `175.5 s`, auditing `hw04-final..bdc6378` without modifying any code).
- **Initial Findings (`5dd26ce`):** `0` Critical, **`5` High (`REV-S3-001`..`005`)**, **`7` Medium (`REV-S3-006`..`012`)**, `4` Low (`REV-S3-013`..`016`), `2` Info (`REV-S3-017`..`018`).
- **Strict TDD Remediation (`fix/sprint-3-review-findings` → `07d196e`):** Failing regression tests (`cc8f748`) → surgical patches (`80d06ba`, `31` files) → **`550/550` Maven tests green** (incl. `LmsUserDetailsServiceUnitTest`).
- **Final Audit Verdict:** **`PASS — 0 Critical, 0 High, 0 Medium open`** (`REV-S3-001`..`013`, `015`, `016` **Resolved**; `REV-S3-014` Low intentionally documented as sequential E2E journey design for `v1.1`). Complete defect details & fix commits are listed in §3.6.

## 7.2 Whole-Project Retrospective (`docs/04-sprints/sprint-3/RETROSPECTIVE.md`)

### Engineering Evolution (`S1` → `S2` → `S3 / v1.0`)

| Engineering Metric | Sprint 1 (`hw03-final`) | Sprint 2 (`hw04-final`) | Sprint 3 / `v1.0` (final) | Delta (`S1` → `v1.0`) |
|---|---:|---:|---:|---:|
| Main Java classes / Test Java files | `74` / `31` | `113` / `56` | **`142` / `97`** | `+68` / `+66` |
| Thymeleaf templates / Offline static assets | `13` / `2` | `21` / `2` | **`25` / `3`** | `+12` / `+1` |
| Pure Unit / Integration / System (Maven) | `132` (mixed) / `0` | `269` (mixed) / `0` | **`280` / `243` / `27` (`550`)** | **`4.2×` growth** |
| Python Seed v2 / CSRF forms / External CDNs | `80` / `7` / `0` | `80` / `18` / `0` | **`80` / `24` / `0`** | `100%` offline |
| Tracked `data/db` / Missing CSE305 headers | `0` / `0` | `0` / `0` | **`0` / `0`** | `100%` compliant |

### Sprint 2 Action Items Verification (`ACT-S3-01`..`ACT-S3-05`)

| ID | Action Item | Status | Verified Commit / Evidence |
|---|---|---|---|
| **`ACT-S3-01`** | Option B3 (`ReservationStatus` 5 values, `Notification`, `EnumValuesTest` `18 -> 21`); preserve Option A3 | **Closed** *(A3 preserved)* | `cfa95d6`, `acb2955` |
| **`ACT-S3-02`** | Shared `FineSummaryService` across `/desk/fines`, `/admin/dashboard`, `/admin/reports/overdue`, `/me/account` | **Closed** | `c908308`, `109e2b5`, `80d06ba` |
| **`ACT-S3-03`** | Pre-batch `Book.authors` (`N+1` fix) + thread-safe monotonic `NaturalIdGenerator` | **Closed** | `c908308`, `acb2955`, `80d06ba` |
| **`ACT-S3-04`** | Archive unauthenticated `trello-start.png`, `trello-mid.png`, `trello-end.png` | **Closed** | `7f658b6`, `f406599`, `8fee262` |
| **`ACT-S3-05`** | Verify Render Free Docker auto-deploy (`main`) after `v1.0` merge & live smoke checks | **Closed (Done)** | Deploy `dep-dcrdtdrrjlhs73faps40` (`main` @ `be4c673` / `v1.0`, `live` `2026-12-31T23:04:04Z`): `/login` `200`, unauth `/admin/dashboard` `302`, librarian `syn-lib-0001` dashboard `200` (`782`, `187.50`), `/desk/reservations` `200`, `/admin/reports/overdue` `200`, `/h2-console` `404`, member `SYN-STU-0001` `/me/account` & `/me/notifications` `200`, `/admin/dashboard` `403`. |

### What Went Well, What Didn't Go Well & Whole-Project Lessons Learned

- **What Went Well:**
  1. *Predictable velocity & scope discipline:* **`100%`** delivery across all 3 sprints (`26`, `22`, `24` pts; avg `24.0 pts/sprint`, `RISK-H01 = 0.138`).
  2. *ROI-aligned test pyramid:* **`280` pure Mockito unit > `243` integration > `27` real-browser Selenium/NFR = `550/550` Maven** + `80/80` Python Seed v2.
  3. *High-value independent cross-review:* Read-only Codex `gpt-6.3-astra` uncovered `5` High concurrency/locking defects and `7` Medium issues that happy-path E2E tests alone missed; all resolved via Red→Green TDD.
  4. *100% offline reproducibility:* Zero external CDNs (`NFR-004`), leak-free PDFs, synced UML diagrams, and automated packaging.
- **What Didn't Go Well & Challenges Overcome:**
  1. *First-pass concurrency gaps:* Entities read before pessimistic write locks, multi-copy `READY` promotion, and shrink-reset in `NaturalIdGenerator` — resolved via scalar `isbn13` lookup + deterministic sorted book-first locking (`80d06ba`).
  2. *Windows Selenium quirks:* `/favicon.ico` `404` console error (fixed by local `favicon.svg`), PowerShell quoting for `-D` flags, and CDP viewport measurement vs. `setSize`.
  3. *UC-ID label drift (`DEF-S3-02`):* Caught and corrected by auditing directly against frozen `USE_CASES.md`.
- **Key Lessons Learned:** Always lock aggregate roots (`Book`/`Fine`) first via scalar natural-key lookups before reading mutable JPA entities; separate the builder from the independent read-only auditor; maintain synthetic-only data (`BR-018`) and balanced `--local` Git author attribution across `Ibrahim Temur` and `Omer Faruk Kuş`.

---

<div style="page-break-before: always;"></div>

# Part 8 — Offline Run Guide, Packaging & Release

## 8.1 Reproducible Commands (Windows PowerShell — 100% Offline)

```powershell
.\tools\set-author.ps1 ibrahim                    # or: omer (--local only)
mvn.cmd -B test                                   # 523/523 Surefire (280 Unit + 243 Integration)
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem  # 27/27 Selenium/NFR
python -m unittest discover -s tools/data/tests   # 80/80 Seed v2 OK
python tools/agile/validate_backlog.py            # OVERALL: PASS
python tools/agile/make_sprint3_charts.py         # Regenerates burndown & velocity SVG/PNG
.\mvnw.cmd spring-boot:run                        # Starts offline at http://localhost:8080
python tools/export-pdf.py `
  --input docs/04-sprints/sprint-3/HW05_MVP_Sprint3.md `
  --docs-output docs/04-sprints/sprint-3/HW05_MVP_Sprint3.pdf `
  --root-output HW05_MVP_Sprint3.pdf             # Byte-identical leak-free PDF
.\tools\package.ps1 05                            # Builds dist/cse305_hw05_231805033_231805026.zip
```

## 8.2 Public Live Demo (`DEC-32` — Render Docker) & GitHub Release

- **Live Demo:** [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) *(Render Free Docker Web Service tracking `main`, ephemeral in-memory H2, `/h2-console` disabled — `ACT-S3-05` verified live)*.
- **GitHub Release (`v1.0`):** Published from annotated tag **`v1.0`** at [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) attaching `cse305_hw05_231805033_231805026.zip` and `HW05_MVP_Sprint3.pdf`.

# Revision History

| Version | Date | Author(s) | Summary |
|---|---|---|---|
| `1.0` | `2027-01-01` | Ibrahim Temur (`231805033`, PO & QA) · Omer Faruk Kuş (`231805026`, SM) | Initial HW05 Option B — Sprint 3 / MVP `v1.0` release report (`539/539` Maven + `80/80` Python). |
| `1.1` | `2027-01-01` | Ibrahim Temur (`231805033`, PO & QA) · Omer Faruk Kuş (`231805026`, SM) | Complete standalone edition: added full 21-story Product Backlog, Sprint 3 Acceptance Criteria & Tasks, full Test Plan details, full `UC-01`..`UC-11` & `NFR-001`..`NFR-012` Traceability Matrix, full 29-defect Register w/ steps & fix commits, `LmsUserDetailsServiceUnitTest` (`550/550` Maven), synced `DCD-4a/4b/4c`, step-by-step User Manual, Skydive+NVIDIA `Alt+F9` Demo Script, `ACT-S3-05` closed w/ Render evidence, What Went Well/Didn't Go Well, and blue clickable Live Demo links. |
