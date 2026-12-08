<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 1 retrospective documenting planned vs. actual metrics, engineering lessons learned, and Sprint 2/3 action items (HW03 Option B).
-->
# Sprint 1 Retrospective — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW03 — Option B: Agile Process (Sprint #1)**
- **Retrospective Date:** `2026-12-08`
- **Sprint 1 Window:** `2026-12-01` – `2026-12-15` *(confirmed HW03 due date: `2026-12-15`; all `6/6` committed Sprint 1 stories, independent review, TDD fixes, and closure artifacts completed ahead of schedule by `2026-12-08`)*
- **Facilitator:** Omer Faruk Kuş (`231805026` — Scrum Master / Release Manager)
- **Participant:** Ibrahim Temur (`231805033` — Product Owner)
- **Review Status:** `Reviewed by Ibrahim Temur & Omer Faruk Kus (Sprint 1 closure, retrospective & HW03 package verified)`

---

## 1. Planned vs. Actual Delivery Metrics

### 1.1 Story-Level Delivery & Effort Breakdown

| Story | Title | MoSCoW | Pts | Classic h | Planned Human h | Actual Human h | Variance | Tasks | Owner | Reviewer | Merge Commit (`develop`) |
|---|---|---|---:|---:|---:|---:|---:|---:|---|---|---|
| `LMS-001` | Domain model and persistence skeleton | Must | 3 | 6.0 | 3.5 | 1.0 | -71.4% | 4/4 | Ibrahim Temur | Omer Faruk Kuş | `3b8209b` |
| `LMS-002` | Seed loader with date shifting | Must | 5 | 10.0 | 5.0 | 1.0 | -80.0% | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `9efaff0` |
| `LMS-003` | Login/logout with BCrypt demo passwords and RBAC | Must | 5 | 10.0 | 5.0 | 1.5 | -70.0% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `9503e0e` |
| `LMS-004` | Catalog search and book detail | Must | 3 | 6.0 | 3.5 | 1.0 | -71.4% | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `eb3aa96` |
| `LMS-005` | Book CRUD, copy registration and copy lifecycle | Must | 8 | 16.0 | 7.5 | 2.0 | -73.3% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `ddb1525` |
| `LMS-008` | Design spike: compensation tracking and reservation terminal states | Must | 2 | 4.0 | 4.0 | 1.0 | -75.0% | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `82dff15` |
| **Total** | **`6` Sprint 1 Must Stories (`6/6 Done`)** | **Must** | **`26`** | **`52.0`** | **`28.5`** | **`7.5`** | **`-73.7%`** | **`30/30`** | **`3` Ibrahim / `3` Omer** | **`3` Omer / `3` Ibrahim** | **All merged (`550ace8` w/ review fixes)** |

### 1.2 Velocity, Capacity & `RISK-H01` Check

- **Velocity:** Committed `26` story points across `6` Must stories -> Delivered **`26` story points (`100%`)**, **`0` stories deferred** (`6/6` in Trello `Done`, `30/30` checklist items checked).
- **Effort & Capacity Comparison:**
  - **Actual vs. Planned Story Hours:** `7.5 h` actual vs. `28.5 h` planned (`-21.0 h`, `-73.7%`).
  - **Actual vs. Post-Midterm Net Capacity (`DEC-24` / `DEC-26`):** `7.5 h` actual vs. `48.5 h` net capacity (`70.0 h` gross `- 6.0 h` ceremonies `- 5.0 h` HW03 closure `- 10.5 h` 15% buffer).
  - **Actual vs. Frozen HW02 Baseline (`SPRINT_PLAN.md`):** `7.5 h` actual vs. `30.2 h` net capacity (`-22.7 h` slack).
- **`RISK-H01` Trigger Evaluation (`SPRINT_PLAN.md` §3):**
  - Trigger threshold: `actual human hours / classic effort > 0.45` (`> 23.4 h` against `52.0` classic h).
  - Observed Sprint 1 ratio: **`7.5 / 52.0 = 0.144`** (`<= 0.45`). No Sprint 2 or Sprint 3 scope reduction is triggered.

### 1.3 Engineering & Quality Telemetry (Verified on `2026-12-08`)

- **Git Activity (`hw02-final..develop`):** `83` total commits (`71` non-merge commits). Since `2026-12-01`: `73` total commits (`63` non-merge: `40` Ibrahim Temur, `23` Omer Faruk Kuş; including merges: `45` Ibrahim Temur, `28` Omer Faruk Kuş). Independent review merged in `643f873`; TDD review fixes merged in `550ace8`.
- **Automated Verification Suites:**
  - **JUnit 5 (`.\mvnw.cmd test`):** `132/132` tests passing across `31` test classes (`0` failures, `0` errors, `0` skipped; `74` main Java classes, `13` Thymeleaf templates, `1` offline CSS stylesheet).
  - **Python Seed v2 (`python -m unittest discover -s tools/data/tests`):** `80/80` tests passing (`OK` in `0.401s`).
  - **Backlog Validator (`python tools/agile/validate_backlog.py`):** `OVERALL: PASS` (`exit 0`).
- **Compliance & Trello Board Evidence:**
  - `git ls-files data/db` empty (`0` tracked database files).
  - `0` external CDN links (`NFR-004` strictly offline); `100%` mandatory 3-line CSE305 headers across tracked non-JSON/non-wrapper files.
  - Public Trello board (`34K6O3Y1`, `permissionLevel: public`) verified read-only on `2026-12-08`: `0` cards in `Sprint 1 (Dec 1–15)`, `0` cards in `In Progress`, `8` cards in `Done` (`HW01`, `HW02`, and all `6` Sprint 1 stories with `30/30` checklist items), archived in [`docs/04-sprints/sprint-1/images/trello-end.png`](images/trello-end.png) and [`TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) §7.

---

## 2. What Went Well

1. **Strict TDD Discipline Across Every Story:** Writing failing JUnit 5 tests (`test:` commits) before production code (`feat:`/`fix:` commits) expanded coverage smoothly from `1` baseline context test to `132` passing tests across domain invariants (`Loan.active_copy_barcode`), Seed v2 date shifting, BCrypt/RBAC/CSRF security, catalog filtering, and the `5x5` GoF `BookCopyState` matrix (`DEC-30`).
2. **Live Browser Verification Catching Real Template Bugs (`/browser`):** Interactive browser inspection during `LMS-004` and `LMS-005` caught the Thymeleaf same-tag `th:if` + `th:replace` evaluation precedence bug (which initially rendered the librarian sidebar for `ROLE_MEMBER` and `REFERENCE ONLY` badges on circulating books). Both were fixed with `<th:block th:if="...">` wrappers and locked down with automated regression tests plus a template-wide `0`-occurrence scan.
3. **Cross-Model Independent Read-Only Audit (`REVIEW.md`):** Auditing the `develop` increment from a clean read-only perspective surfaced `REV-S1-001` (`BR-017` manual `LOST -> AVAILABLE` transition guard when a closed `LOST` loan exists) and `REV-S1-002` (`<= 128`-character author/subject validation preventing uncaught `DataIntegrityViolationException` HTTP 500s), plus `REV-S1-005` (hyphenated ISBN-13 catalog search) and `REV-S1-006` (stale doc status text). All four were resolved via TDD on `fix/sprint-1-review-findings` (`550ace8`) before HW03 packaging.
4. **100% Offline UI Fidelity & Frozen Schema Preservation (`NFR-004`):** Implementing the Stitch `ADU LMS Academic Blue & Teal` design system purely in local `lms.css` and inline SVG icons kept zero external CDN dependencies while preserving the frozen HW01 conceptual schema (`7` entities, `6` enums / `18` values, separate `account_credentials` table via `DEC-29`).
5. **Clean Branching & Shared-Workspace Authorship (`AGENTS.md` §3–§5):** Per-story `feature/lms-00x-*` branches from `develop`, `--local` author switching (`set-author.ps1` / `set-author.sh`), and `LMS-008` design spike clarity (`DEC-31`) kept integration conflict-free.

---

## 3. What Didn't Go Well & Calibration Notes

1. **Large Effort Estimation Variance (`7.5 h` actual vs. `28.5 h` planned, ~`74%` under-budget):** Agentic AI-assisted TDD and code generation accelerated implementation far beyond the conservative HW02 human-hour estimates (`0.144` actual/classic ratio). While this eliminated schedule pressure and allowed early closure, Sprint 2 scheduling should be calibrated with the Product Owner to reflect actual agentic velocity (keeping frozen HW02 baseline tables untouched per `validate_backlog.py`).
2. **Day-1 Remote Linux VM & Maven Proxy Friction:** Initial work in the remote Linux VM hit an empty JDK truststore and outbound HTTPS proxy constraints, requiring the VM-only `tools/mvnw-vm.sh` helper before continuing execution smoothly on the local Windows PowerShell environment (`.\mvnw.cmd`).
3. **Missing Start/Midpoint Trello Snapshots:** Because all `6` stories moved rapidly from `To Do` to `Done` between `2026-12-01` and `2026-12-08`, `trello-start.png` and `trello-mid.png` were not captured and archived during execution; only `trello-end.png` (`2026-12-08`) is archived as Sprint 1 board evidence.
4. **Review-Stage Domain & Validation Edge Cases:** `REV-S1-001` (manual unlock of `LOST` copies with closed `LOST` loans) and `REV-S1-002` (unbounded per-item lengths inside comma-separated `authorsText`/`subjectsText`) slipped past initial story peer reviews and required a dedicated fix branch at sprint close.

---

## 4. Concrete Action Items for Sprint 2 (and Sprint 3 Carry-Forward)

| ID | Source | Action Item | Owner | Target Story / Timing | Done Criteria |
|---|---|---|---|---|---|
| `ACT-S2-01` | `REV-S1-003` (`REVIEW.md`) | Change `MemberCirculationGuard` non-`LmsUserPrincipal` fallback from fail-open (`true`) to fail-closed (`AuthorizationDecision(false)`), and enforce live `Member.status` check / active session invalidation when a member is suspended. | Ibrahim Temur / Omer Faruk Kuş | Sprint 2 (`LMS-006`, `LMS-007`) | Automated security integration test proves live-suspended member session is blocked immediately (`403` / re-auth). |
| `ACT-S2-02` | `REV-S1-004` (`REVIEW.md`) | Implement offline `< 1024px` mobile sidebar drawer toggle (`UI_GUIDE.md` §5) in `navbar.html`/`lms.css`, and wire Sprint 2 circulation desk routes (`/admin/members`, `/desk/checkout`, `/desk/return`, `/desk/fines`). | Omer Faruk Kuş / Ibrahim Temur | Sprint 2 (`LMS-006`, `LMS-007`, `LMS-010`) | Mobile viewport browser check verifies toggle open/close with zero external JS/CDN dependencies and no broken sidebar links. |
| `ACT-S2-03` | `REV-S1-007` (`REVIEW.md`) | Add offline Thymeleaf error shell (`templates/error.html` or `error/{403,404}.html`) matching `layout/base.html` and `lms.css` with a safe return link to `/catalog` or `/login`. | Ibrahim Temur | Sprint 2 UI Polish (`LMS-007` / `LMS-013`) | `403`, `404`, and `400` responses render ADU LMS styled error pages in MockMvc + browser checks. |
| `ACT-S2-04` | `LMS-008` (`DEC-31`, `SPIKE_LMS-008.md`) | Apply `LMS-008` spike architecture in Sprint 3: Option A3 (`LostCompensation` + `CompensationStatus`) and Option B3 (extended `ReservationStatus` `FULFILLED`/`CANCELLED`/`EXPIRED`, nullable `queue_position`, `open_member_book_key`, `Notification` entity), and update `EnumValuesTest` from `18` to `21` enum constants. Keep Sprint 3 human estimates at `LMS-016` (`5.5 h`) and `LMS-017` (`8.5 h`). | Omer Faruk Kuş / Ibrahim Temur | Sprint 3 (`LMS-016`, `LMS-017`, `LMS-012`) | `SPIKE_LMS-008.md` schema, state transitions, and `EnumValuesTest` (`21` constants) pass all JUnit 5 tests. |
| `ACT-S2-05` | Sprint 1 Trello Process | Complete the `2026-12-09`–`10` Trello Free-plan public visibility audit, and capture `docs/04-sprints/sprint-2/images/trello-start.png` **before** moving the first Sprint 2 card into `In Progress` (followed by `trello-mid.png` at midpoint and `trello-end.png` at Sprint 2 close). | Omer Faruk Kuş (SM) | `2026-12-09` & Sprint 2 Kickoff | All three Sprint 2 Trello snapshots (`start`, `mid`, `end`) committed under `docs/04-sprints/sprint-2/images/`. |
| `ACT-S2-06` | `RISK-H01` Calibration & QA | During Sprint 2 Planning, review the `0.144` actual/classic effort ratio with the PO to schedule realistic working slots without mutating frozen HW02 baselines, enforce input-length & domain-state boundary checks in initial story TDD, and retain the pre-packaging cross-model read-only audit before HW04. | Both (PO + SM) | Sprint 2 Planning & Pre-HW04 Review | Sprint 2 backlog plan records calibrated schedule; pre-HW04 `REVIEW.md` reports `0` unaddressed High/Medium findings. |

---

## 5. Sprint 1 Closure Readiness

- **Sprint Backlog & Task Tracking:** [`docs/04-sprints/sprint-1/SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) (`6/6` Must stories `Done`, `30/30` tasks complete)
- **Independent Audit & Fix Resolution:** [`docs/04-sprints/sprint-1/REVIEW.md`](REVIEW.md) (`REV-S1-001`, `002`, `005`, `006`, `008` resolved; `003`, `004`, `007` deferred to Sprint 2 via `ACT-S2-01`..`03`)
- **Design Spike Output:** [`docs/03-design/SPIKE_LMS-008.md`](../../03-design/SPIKE_LMS-008.md) (`DEC-31`)
- **Trello Closure Snapshot:** [`docs/04-sprints/sprint-1/images/trello-end.png`](images/trello-end.png) & [`docs/02-inception/TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) §7
- **Human Review Note:** `Reviewed by Ibrahim Temur & Omer Faruk Kus (Sprint 1 closure, retrospective & HW03 package verified)`
