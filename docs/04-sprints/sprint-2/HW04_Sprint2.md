<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Consolidated HW04 Option B submission report uniting the Sprint 2 Backlog, Sprint 1+2 working increment & test evidence, 5 Sprint 2 SSDs + Sprint 1 SSD links, 6 updated/new Sprint 1+2 DCDs, Sprint 2 Burndown Chart, Trello start/mid/end snapshots, independent QA/security review, retrospective, and offline run/demo guide.
-->
# HW04 — Agile Process: Sprint 2 Increment, UML Design, Review & Retrospective

## Library Management System (LMS)

| | |
|---|---|
| **Course** | CSE305 Software Engineering — Adnan Menderes University (ADU), Department of Computer Engineering |
| **Instructor** | Assoc. Prof. Dr. Fatih Soygazi |
| **Project** | Library Management System (LMS) |
| **Team & Scrum roles** | **Ibrahim Temur** (`231805033`) — Product Owner · **Omer Faruk Kuş** (`231805026`) — Scrum Master (both: Developer, Architect, QA, Reviewer) |
| **Document version** | `1.0` |
| **Document date** | 2026-12-24 |
| **Submission** | HW04 — Option B: Agile Process (Sprint #2), due **Tuesday 2026-12-29 23:59** *(extended from 2026-12-22)* |
| **Archive** | `cse305_hw04_231805033_231805026.zip` (created with `.\tools\package.ps1 04` / `python3 tools/package.py 04`) |
| **GitHub repository** | [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system) |
| **Trello Sprint Board** | [`https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board`](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board) |
| **Public Live Demo** | [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) *(Render Docker Free Tier — tracks `main`, `DEC-32`)* |

> [!NOTE]
> **How to read this document.** This consolidated report summarizes the complete **HW04 Option B (Agile Process — Sprint #2)** delivery and links to the authoritative repository artifacts: [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md), [`REVIEW.md`](REVIEW.md), [`RETROSPECTIVE.md`](RETROSPECTIVE.md), [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md), [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md), [`SPRINT2_DCD.md`](../../03-design/SPRINT2_DCD.md), [`TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) (§8–§10), [`README.md`](../../../README.md), and [`data/README.md`](../../../data/README.md). Every metric, commit hash, class signature, diagram, and test count below is verified directly against `src/main/java`, automated test runs, and live Git/Trello outputs.

**Contents:** [Part 1 — Executive Summary & Velocity Justification](#part-1--executive-summary-velocity-justification) · [Part 2 — Backlog Refinement & Task Breakdown](#part-2--backlog-refinement-task-breakdown) · [Part 3 — Working Increment & Automated Test Evidence](#part-3--working-increment-automated-test-evidence) · [Part 4 — Sprint 2 SSDs & Updated Increment DCDs](#part-4--sprint-2-ssds-updated-increment-dcds) · [Part 5 — Burndown Chart & Trello Tracking Evidence](#part-5--burndown-chart-trello-tracking-evidence) · [Part 6 — Independent QA, Security & Process Review](#part-6--independent-qa-security-process-review) · [Part 7 — Sprint 2 Retrospective & Action Verification](#part-7--sprint-2-retrospective-action-verification) · [Part 8 — Offline Run Guide, Demo Accounts & Live Demo](#part-8--offline-run-guide-demo-accounts-live-demo) · [Revision History](#revision-history)

---

# Part 1 — Executive Summary & Velocity Justification

## 1.1 Option B Scope, Sprint Window & Sprint Goal

- **Sprint 2 Window:** `2026-12-15` – `2026-12-29` *(official HW04 due date `2026-12-29 23:59`; active execution `2026-12-20` – `2026-12-24`; all `5/5` committed Must stories, cross-model QA audit, TDD remediation, UML diagrams, burndown, Trello closure snapshot, and PDF/ZIP completed `5` days ahead of deadline)*.
- **Sprint Goal:** Deliver the complete, rule-enforced circulation core integrated with Sprint 1's catalog, Seed v2, and RBAC foundation — synthetic member management, transactional desk checkout and return, deterministic uncapped overdue fines, member self-service and librarian inspection — plus Sprint 1 carry-over hardening (`ACT-S2-01`..`ACT-S2-03`).

## 1.2 Story-Level Delivery & Effort Breakdown

| Story | Title | MoSCoW | Pts | Classic h | Frozen Planned h | PO Calibrated h | Actual h | Tasks | Owner | Reviewer | Merge (`develop`) |
|---|---|---|---:|---:|---:|---:|---:|---:|---|---|---|
| `LMS-006` | Member registration, profile update and suspension | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `416674f` |
| `LMS-007` | Checkout with eligibility, cooldown and referenceOnly enforcement | Must | 8 | 18.0 | 9.0 | 4.5 | 1.5 | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `bf4e341` |
| `LMS-009` | Overdue detection and uncapped fine calculation | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `89ec652` |
| `LMS-010` | Return of a copy (copy to AVAILABLE only) | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `d8a76b7` |
| `LMS-013` | Member self-service portal and librarian member inspection | Must | 5 | 10.0 | 5.0 | 2.5 | 1.5 | 6/6 | Omer Faruk Kuş | Ibrahim Temur | `52ec10c` |
| **Total** | **`5` Sprint 2 Must Stories (`5/5 Done`)** | **Must** | **`22`** | **`46.0`** | **`24.5`** | **`11.5`** | **`6.0`** | **`27/27`** | **`11` / `11 pts`** | **Cross-reviewed** | **`c8dcb19` w/ fixes** |

## 1.3 Velocity Justification & `RISK-H01` Check

- **Measured Sprint 1 Velocity:** `26/26` story points (`7.5 h` actual vs. `28.5 h` planned, `RISK-H01 = 7.5 / 52.0 = 0.144`).
- **Sprint 2 Commitment & Delivery:** Intentionally sized at **`22` story points** (`-15%` buffer vs. Sprint 1) to absorb the rule-dense `LMS-007` (`8 pts`) checkout matrix, `ACT-S2-01`..`03` carry-overs, and HW04 UML artifacts. Delivered **`22/22` points (`100%`)**, **`0` deferred**, cumulative Sprint 1+2 **`48/48` points**.
- **`RISK-H01` Ratio (`SPRINT_PLAN.md` §3, threshold `> 0.45`):**
  - Sprint 2 actual / classic effort: **`6.0 / 46.0 = 0.130`** (`≤ 0.45`).
  - Cumulative Sprint 1+2 actual / classic effort: **`13.5 / 98.0 = 0.138`** (`≤ 0.45`).
  - Verdict: **No scope reduction triggered** for Sprint 3 (`HW05`).

---

# Part 2 — Backlog Refinement & Task Breakdown

Under **`DEC-24`**, all frozen HW02 files under `docs/02-inception/*` (including `PRODUCT_BACKLOG.md`) remain byte-exact — verified by `tools/agile/validate_backlog.py` against commit `28c40d9`. Post-Sprint-1 refinement decisions, PO-calibrated human-hour estimates (`classic × 0.25 = 11.5 h`, `ACT-S2-06`), and task assignments live in [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md):

| Refinement Item | Decision Applied in Sprint 2 |
|---|---|
| `LMS-006` PO Kickoff Decisions | Synthetic ID `^SYN-(STU\|STF\|ADM)-\d{4}$`, `@synthetic.lms.local` (`BR-018`), BCrypt credential from `DemoAuthProperties.passwordFor(memberType)`, immutable `memberId` and `memberType` (`REV-S2-001`), librarian-only reactivation (fine settlement deferred to Sprint 3 `LMS-011`). |
| `ACT-S2-01` Live Suspension Guard | No forced session logout (`BR-011` keeps `/me/account` readable); `MemberCirculationGuard` performs live `MemberRepository` DB lookup and fails closed for non-`LmsUserPrincipal`. |
| `ACT-S2-02` & `ACT-S2-03` Carry-Overs | Offline `< 1024px` mobile sidebar drawer (`T-006-6`, `1d75d33`), working `/admin/members` & `/desk/**` links, offline custom `templates/error.html` (`403`/`404`), and `390px` mobile navbar polish (`bd08c05`, `f4cd0da`, `59730b2`). |
| `ACT-S2-04` (`DEC-31` `LMS-008`) | Intentionally **carried to Sprint 3** (`LMS-016`, `LMS-017`, `LMS-012`); frozen HW01 schema (`7` entities, `6` enums / `18` values) preserved with zero premature drift. |
| **Frozen Task Count** | `26` frozen Sprint 2 tasks (`12.5 h` Ibrahim / `12.0 h` Omer) + carry-over `T-006-6` (mobile drawer); `27/27` Trello checklist items complete. |

---

# Part 3 — Working Increment & Automated Test Evidence

## 3.1 Implemented Sprint 1 + Sprint 2 Vertical Slice (`113` Main Java Classes, `21` Templates)

- **Packages under `src/main/java/edu/adu/lms/`:** `domain` (+ `enums`, `state`), `repository` (`7` + `AccountCredentialRepository`), `seed` (+ `dto`), `security` (`11`), `catalog` (`7`), `admin` (`21`), `circulation` (`24`), and `web` (`9` controllers).
- **New Sprint 2 Endpoints & UI:** `/admin/members` (search/filter/create/edit/suspend/reactivate/inspect), `/desk/checkout` (multi-violation eligibility preview + transactional checkout), `/desk/fines` (dynamic uncapped ledger + idempotent `POST /desk/fines/sync`), `/desk/return` (preview + transactional return + atomic fine assessment), `/me/account` (IDOR-safe member portal), and offline `templates/error.html`.
- **Templates & Offline Assets:** `21` Thymeleaf HTML templates + local `static/css/lms.css` (`0` external CDN requests, `NFR-004`).

## 3.2 Automated Verification Evidence (Executed `2026-12-24`)

| Verification Suite / Check | Command Executed | Verified Result (`2026-12-24`) | Verdict |
|---|---|---|---|
| **JUnit 5 Unit, Security & Integration** | `mvn.cmd -B test` *(system Maven 3.9.16)* | **`269/269` passing** (`56` test classes; `0` failures, `0` errors, `0` skipped) | **PASS** |
| **Python Seed v2 Pipeline Tests** | `python -m unittest discover -s tools/data/tests` | **`80/80` passing** (`OK` in `0.709s`) | **PASS** |
| **Backlog & Reconciliation Validator** | `python tools/agile/validate_backlog.py` | **`OVERALL: PASS`** (byte-exact vs. `28c40d9`) | **PASS** |
| **Runtime DB Exclusion Guard** | `git ls-files data/db` | Empty (`0` tracked H2 files) | **PASS** |
| **Closure Scope Guard** | `git diff --name-only develop -- src/ data/` | Empty (`0` source/data edits in closure branch) | **PASS** |
| **Offline Compliance (`NFR-004`)** | Scan `templates/**` & `static/**` | `0` external CDN URLs | **PASS** |
| **CSE305 Mandatory File Headers** | Audit all non-exempt first-party files | `100%` compliant (`3`-line header) | **PASS** |

---

# Part 4 — Sprint 2 SSDs & Updated Increment DCDs

## 4.1 System Sequence Diagrams (SSD — Black-Box Operations)

All four Sprint 1 black-box SSDs (`SSD-1`..`SSD-4`) were re-checked on `2026-12-24` and remain consistent with the Sprint 2 codebase (`ACT-S2-01` upgraded `MemberCirculationGuard` internally to a live `MemberRepository` DB lookup without changing the black-box `BR-011` contract). Per the approved HW04 structure, Sprint 1 SSDs are linked below (full-page diagrams preserved in [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md) and [`HW03_Sprint1.pdf`](../sprint-1/HW03_Sprint1.pdf)), and all **five new Sprint 2 SSDs** are embedded directly below.

| Diagram | Sprint | Story | Use Cases | Key Rules / Contract | Reference |
|---|---|---|---|---|---|
| **SSD-1:** Login, RBAC & Suspension Guard | 1 | `LMS-003` | `UC-02`, `UC-10` | `BR-001`, `BR-011`, CSRF, BCrypt | [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md) · `HW03_Sprint1.pdf` *(verified `2026-12-24`)* |
| **SSD-2:** Catalog Search, Filter & Detail | 1 | `LMS-004` | `UC-01` | `BookSpecifications`, `BookNotFoundException` | [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md) · `HW03_Sprint1.pdf` |
| **SSD-3:** Book CRUD & Safe Delete Guard | 1 | `LMS-005a` | `UC-03` | `Isbn13Validator`, delete integrity guard | [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md) · `HW03_Sprint1.pdf` |
| **SSD-4:** Copy Registration & Lifecycle | 1 | `LMS-005b` | `UC-03` | GoF `BookCopyState`, `BR-017` | [`SPRINT1_SSD.md`](../../03-design/SPRINT1_SSD.md) · `HW03_Sprint1.pdf` |
| **SSD-5:** Member Management & Live Guard | 2 | `LMS-006` | `UC-04` | `BR-018`, `REV-S2-001`, `ACT-S2-01` | Embedded below · [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) |
| **SSD-6:** Transactional Desk Checkout | 2 | `LMS-007` | `UC-05` | 10 `CheckoutViolationCode`, `BR-006`, `BR-014` | Embedded below · [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) |
| **SSD-7:** Overdue Detection & Fine Sync | 2 | `LMS-009` | `UC-06`, `UC-09`, `UC-11` | `BR-007`..`010`, `BR-015`, uncapped `0.25 TRY/day` | Embedded below · [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) |
| **SSD-8:** Transactional Desk Return | 2 | `LMS-010` | `UC-06` | 4 `ReturnRejectionCode`, `LOANED -> AVAILABLE` | Embedded below · [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) |
| **SSD-9:** Self-Service & Inspection | 2 | `LMS-013` | `UC-10`, `UC-04` | IDOR-safe `/me/account`, `ACT-S2-03` `error.html` | Embedded below · [`SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) |

### SSD-5 — Synthetic Member Management & Live Suspension Guard (`LMS-006`, `UC-04`, `BR-011`, `BR-018`)

<img src="../../03-design/images/ssd-lms-006-member-management.svg" alt="SSD-5 LMS-006 Member Management" style="max-height: 190mm; width: 100%; object-fit: contain;">

### SSD-6 — Transactional Desk Checkout (`LMS-007`, `UC-05`, `BR-002`..`BR-006`, `BR-014`)

<img src="../../03-design/images/ssd-lms-007-desk-checkout.svg" alt="SSD-6 LMS-007 Desk Checkout" style="max-height: 165mm; width: 100%; object-fit: contain;">

### SSD-7 — Overdue Detection, Uncapped Fine Engine & Ledger Sync (`LMS-009`, `UC-06`, `UC-09`, `UC-11`, `BR-007`..`BR-010`, `BR-015`)

<img src="../../03-design/images/ssd-lms-009-overdue-fines.svg" alt="SSD-7 LMS-009 Overdue Fines" style="max-height: 160mm; width: 100%; object-fit: contain;">

### SSD-8 — Transactional Desk Return & Atomic Fine Assessment (`LMS-010`, `UC-06`, `BR-007`..`BR-010`)

<img src="../../03-design/images/ssd-lms-010-desk-return.svg" alt="SSD-8 LMS-010 Desk Return" style="max-height: 165mm; width: 100%; object-fit: contain;">

<div style="page-break-before: always;"></div>

### SSD-9 — Member Self-Service & Librarian Inspection (`LMS-013`, `UC-10`, `UC-04`, `ACT-S2-03`)

<img src="../../03-design/images/ssd-lms-013-self-service-inspection.svg" alt="SSD-9 LMS-013 Self-Service and Inspection" style="max-height: 175mm; width: 100%; object-fit: contain;">

<!-- landscape:start -->
<h2>4.2 Updated Increment Design Class Diagrams (Sprint 1 + Sprint 2 DCD — White-Box)</h2>
<p>Six cohesive white-box Design Class Diagrams document the complete Sprint 1 + Sprint 2 increment under <code>src/main/java/edu/adu/lms/**</code> (full notes in <code>docs/03-design/SPRINT2_DCD.md</code>). Three Sprint 1 diagrams were updated (<code>DCD-1</code>, <code>DCD-2a</code>, <code>DCD-2b</code>) and three new Sprint 2 diagrams were added (<code>DCD-3a</code>, <code>DCD-3b</code>, <code>DCD-3c</code>).</p>
<h3>DCD-1 — Domain Model, Credentials &amp; JPA Repositories (Updated for Sprint 2 Queries)</h3>
<img src="../../03-design/images/dcd-1-domain-persistence.svg" alt="DCD-1 Domain and Persistence" style="max-height: 132mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-2a — Web Controllers, Catalog/Book Admin &amp; Spring Security (Updated: ACT-S2-01, REV-S2-006)</h3>
<img src="../../03-design/images/dcd-2a-web-application-security.svg" alt="DCD-2a Web Application and Security" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-3a — Member Management, Specifications, Credentials &amp; Exceptions (New: LMS-006, REV-S2-001)</h3>
<img src="../../03-design/images/dcd-3a-member-admin.svg" alt="DCD-3a Member Admin" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-3b — Transactional Desk Checkout &amp; Return Services, Policies &amp; DTOs (New: LMS-007, LMS-010)</h3>
<img src="../../03-design/images/dcd-3b-checkout-return.svg" alt="DCD-3b Checkout and Return" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-3c — Deterministic Overdue/Fine Engine &amp; Member Self-Service View (New: LMS-009, LMS-013)</h3>
<img src="../../03-design/images/dcd-3c-fines-account.svg" alt="DCD-3c Fines and Member Account" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>DCD-2b — GoF State Pattern (BookCopyState), CopyLifecycleService &amp; Circulation Callers (Updated)</h3>
<img src="../../03-design/images/dcd-2b-gof-book-copy-state.svg" alt="DCD-2b GoF BookCopyState Pattern" style="max-height: 148mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h2>Part 5 — Burndown Chart &amp; Trello Tracking Evidence</h2>
<p>The offline Sprint 2 Burndown Chart is parsed directly from <code>docs/04-sprints/sprint-2/SPRINT_BACKLOG.md</code> §7 by <code>tools/agile/make_burndown.py</code>. Actual remaining story points moved from <strong>22 pts</strong> at kickoff (<code>2026-12-20</code>) to <strong>5 pts</strong> at Day 0 EOD (<code>LMS-006</code>, <code>LMS-007</code>, <code>LMS-009</code>, <code>LMS-010</code> closed), held flat through Day 3 (<code>2026-12-23</code>), and reached <strong>0 pts</strong> on Day 4 (<code>2026-12-24</code>, <code>LMS-013</code> closed — 5 days ahead of the <code>2026-12-29</code> deadline). Days 5–9 are intentionally unplotted.</p>
<h3>5.1 Sprint 2 Burndown Chart (2026-12-20 to 2026-12-29)</h3>
<img src="images/sprint-2-burndown.svg" alt="Sprint 2 Burndown Chart" style="max-height: 132mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.2 Trello Start Snapshot (2026-12-20 — Kickoff, 5 Cards in Sprint 2, 0 in In Progress, 8 in Done)</h3>
<p>Archived at <code>docs/04-sprints/sprint-2/images/trello-start.png</code> (164,589 bytes, SHA-256 <code>E763B9ADF4FCEDB5DACFB8AA8EA510F68B91F600C1971039E66344208F019CE5</code>). See <code>docs/02-inception/TRELLO_BOARD.md</code> §8.</p>
<img src="images/trello-start.png" alt="Trello Sprint 2 Start Snapshot" style="max-height: 136mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.3 Trello Midpoint Snapshot (2026-12-20 — 50%, LMS-006 &amp; LMS-007 Done, 11 pts Remaining)</h3>
<p>Archived at <code>docs/04-sprints/sprint-2/images/trello-mid.png</code> (3560×3100 px, 720,695 bytes, SHA-256 <code>01CE4297C6AD796F54343779ACD153C6563EB670F2B0F87C5ECAB46997C50EC2</code>). See <code>docs/02-inception/TRELLO_BOARD.md</code> §9.</p>
<img src="images/trello-mid.png" alt="Trello Sprint 2 Midpoint Snapshot" style="max-height: 140mm;">
<!-- landscape:end -->

<!-- landscape:start -->
<h3>5.4 Trello Closure Snapshot (2026-12-24 — Sprint 2: 0, In Progress: 0, Done: 13 Cards, 57/57 Checklists)</h3>
<p>Unauthenticated CDP capture (<code>--lang=en-US</code>, 3840×2300 px, 503,193 bytes, SHA-256 <code>6CB66CEB68BB1EBE225A72AAC3C9F521F835A19AB9BF1C218233A1417C714246</code>, OCR 94.8%) with the <strong>Done</strong> column scrolled to its bottom so <code>LMS-006</code> (6/6), <code>LMS-007</code> (6/6), <code>LMS-009</code> (4/4), <code>LMS-010</code> (5/5), and <code>LMS-013</code> (6/6) plus empty <code>Sprint 2 (0)</code> and <code>In Progress (0)</code> columns are clearly visible. See <code>docs/02-inception/TRELLO_BOARD.md</code> §10.</p>
<img src="images/trello-end.png" alt="Trello Sprint 2 Closure Snapshot" style="max-height: 134mm;">
<!-- landscape:end -->

---

# Part 6 — Independent QA, Security & Process Review

An independent cross-model read-only audit ([`REVIEW.md`](REVIEW.md), merged in `60683aa`) examined all Sprint 2 production code, templates, tests, security rules, and process docs (`hw03-v3..develop`), issuing **`PASS WITH MINOR FINDINGS`** (`0` Critical, `0` High, `1` Medium, `4` Low, `2` Info). Remediation was executed via strict TDD on `fix/sprint-2-review-findings` (merged in `c8dcb19`):

| Finding | Severity | Status | Summary & Resolution Evidence |
|---|---|---|---|
| `REV-S2-001` | **Medium** | **Resolved** | Enforced immutable `memberType` on `POST /admin/members/{id}` (`InvalidMemberTypeChangeException`, disabled `<select>` + hidden fallback in `member-form.html`; `2525b57`, `87df001`). |
| `REV-S2-002` | **Low** | **Deferred to Sprint 3** | Cross-view fine KPI semantics across multi-day persistent H2 runs (persisted `BR-010` preserved); scheduled in `ACT-S3-02` (`LMS-011` / `LMS-015` / `LMS-021`). |
| `REV-S2-003` | **Low** | **Resolved** | Defensive `type`/`status` filter parsing and out-of-range `page` clamping in `MemberAdminController.listMembers` (`2525b57`, `87df001`). |
| `REV-S2-004` | **Low** | **Deferred to Sprint 3** | `Book.authors` pre-batching inside `OverdueFineService.ledger` and hardened natural-key generation before `RES-%04d`; scheduled in `ACT-S3-03`. |
| `REV-S2-005` | **Low** | **Resolved** | Removed stale pre-execution text in `SPRINT_BACKLOG.md` and `UI_GUIDE.md` (`6276e75`). |
| `REV-S2-006` | **Info** | **Resolved** | Removed dead login-snapshot helpers from `LmsUserPrincipal`, retaining `isLibrarian()` (`87df001`). |
| `REV-S2-007` | **Info** | **Resolved** | All HW04 closure deliverables (SSDs, DCDs, Burndown, `trello-end.png`, `RETROSPECTIVE.md`, `HW04_Sprint2.pdf`, test ZIP) completed on `docs/sprint-2-closure`. |

---

# Part 7 — Sprint 2 Retrospective & Action Verification

Full retrospective: [`RETROSPECTIVE.md`](RETROSPECTIVE.md). Balanced pair execution achieved `11 pts` Ibrahim / `11 pts` Omer (`43` total commits / `35` non-merge: `18` Ibrahim, `17` Omer) with `100%` peer review coverage.

## 7.1 Mandatory Verification of Sprint 1 Action Items (`ACT-S2-01`..`ACT-S2-06`)

| ID | Action Summary | Final Status | Evidence |
|---|---|---|---|
| `ACT-S2-01` | Fail-closed & live DB `Member.status` check in `MemberCirculationGuard` (`BR-011`) | **Closed (Done)** | `40b8c3e`, `b338a5b`, `416674f`, `2f6876b`, `87df001` |
| `ACT-S2-02` | Offline `< 1024px` mobile sidebar drawer + Sprint 2 desk/member routes | **Closed (Done)** | `1d75d33`, `b338a5b`, `2f6876b`, `8000598`, `b657d61` |
| `ACT-S2-03` | Offline custom `templates/error.html` (`403`/`404`) + `390px` navbar fix | **Closed (Done)** | `e6a0034`, `bd08c05`, `f4cd0da`, `59730b2`, `52ec10c` |
| `ACT-S2-04` | `DEC-31` (`LMS-008`) Option A3/B3 schema & `EnumValuesTest` (`18 -> 21`) | **Carried to Sprint 3** | No premature schema drift in Sprint 2; tracked in `ACT-S3-01` |
| `ACT-S2-05` | Public Trello visibility audit + `start`/`mid`/`end` snapshots | **Closed (Done)** | `trello-start.png`, `trello-mid.png`, `trello-end.png` (`TRELLO_BOARD.md` §8–§10) |
| `ACT-S2-06` | PO-calibrated schedule (`11.5 h`) + cross-model audit (`REVIEW.md`) | **Closed (Done)** | `SPRINT_BACKLOG.md`, `REVIEW.md` (`60683aa`), fixes (`c8dcb19`) |

## 7.2 Sprint 3 Action Items (`HW05` — Transition & MVP Release)

- **`ACT-S3-01`:** Implement `DEC-31` (`LMS-008`) Option A3 (`LostCompensation`) & Option B3 (`Notification`, extended `ReservationStatus`, `open_member_book_key`), update `EnumValuesTest` (`18 -> 21`).
- **`ACT-S3-02`:** Standardize cross-view fine KPI semantics across `/desk/fines`, `/admin/dashboard`, and `/me/account` (`REV-S2-002`).
- **`ACT-S3-03`:** Pre-batch `Book.authors` in `OverdueFineService.ledger` and harden natural-key generation before `RES-%04d` (`REV-S2-004`).
- **`ACT-S3-04` & `ACT-S3-05`:** Capture all 3 Sprint 3 Trello snapshots (spreading closures across multiple days) and smoke-test Render auto-deploy after `main` merges.

---

# Part 8 — Offline Run Guide, Demo Accounts & Live Demo

## 8.1 Build, Test & Run Offline (Windows PowerShell)

```powershell
.\tools\set-author.ps1 omer
mvn.cmd test                                      # or .\mvnw.cmd test (269/269 PASS)
python -m unittest discover -s tools/data/tests   # 80/80 PASS
python tools/agile/validate_backlog.py            # OVERALL: PASS
python tools/agile/make_burndown.py               # Regenerates sprint-2-burndown.{svg,png}
.\mvnw.cmd spring-boot:run                        # Starts offline at http://localhost:8080
.\tools\package.ps1 04                            # Creates dist/cse305_hw04_231805033_231805026.zip
```

> **Individual ADUZEM Upload Reminder:** Both **Ibrahim Temur** (`231805033`) and **Omer Faruk Kuş** (`231805026`) must upload `cse305_hw04_231805033_231805026.zip` individually from their own personal ADUZEM accounts before **`2026-12-29 23:59`**.

## 8.2 Synthetic Demo Login Accounts (`data/README.md` §9)

| Role / Member Type | Example Login | Demo Password | Access Scope |
|---|---|---|---|
| `ROLE_LIBRARIAN` | `syn-lib-0001` | `StaffPass2025!` | `/admin/**`, `/desk/**`, `/catalog/**`, `/h2-console` *(local only)* |
| `ROLE_MEMBER` (`STUDENT`) | `SYN-STU-0001` *(active)* / `SYN-STU-0018` *(`SUSPENDED`)* | `StudentPass2025!` | `/me/account` (read-only if `SUSPENDED`), `/catalog/**`; quota `3` |
| `ROLE_MEMBER` (`ACADEMIC_STAFF`) | `SYN-STF-0001` | `FacultyPass2025!` | `/me/account`, `/catalog/**`; quota `7` |
| `ROLE_MEMBER` (`ADMINISTRATIVE_STAFF`) | `SYN-ADM-0001` | `AdminStaffPass2025!` | `/me/account`, `/catalog/**`; quota `3` |

## 8.3 Public Live Demo (`DEC-32` — Render Docker)

- **URL:** [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) — Render tracks **`main`** (multi-stage [`Dockerfile`](../../../Dockerfile), in-memory H2, `SPRING_H2_CONSOLE_ENABLED=false`). Merging `develop` into `main` (Step B) auto-deploys Sprint 2.

# Revision History

| Version | Date | Author(s) | Summary |
|---|---|---|---|
| `1.0` | `2026-12-24` | Omer Faruk Kuş (`231805026`, SM) | Final HW04 Option B Sprint 2 release (`hw04-final`); reviewed by Ibrahim Temur & Omer Faruk Kus. |
