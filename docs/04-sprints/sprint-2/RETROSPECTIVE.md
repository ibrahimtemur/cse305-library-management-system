<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Sprint 2 retrospective documenting planned vs. actual metrics, Sprint 1 action item verification (ACT-S2-01..06), lessons learned, and Sprint 3 action items (HW04 Option B).
-->
# Sprint 2 Retrospective — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW04 — Option B: Agile Process (Sprint #2)**
- **Retrospective Date:** `2026-12-24`
- **Sprint 2 Window:** `2026-12-15` – `2026-12-29` *(official HW04 due date: `2026-12-29 23:59`, extended from `2026-12-22`; active execution window: `2026-12-20` – `2026-12-24`; all `5/5` committed Sprint 2 stories, independent review, TDD remediation, UML diagrams, and closure artifacts completed 5 days ahead of deadline)*
- **Facilitator:** Omer Faruk Kuş (`231805026` — Scrum Master / Release Manager)
- **Participant:** Ibrahim Temur (`231805033` — Product Owner)
- **Review Status:** `Reviewed by Ibrahim Temur & Omer Faruk Kus (Sprint 2 closure, 5 SSDs, 6 DCDs, burndown, Trello snapshots, RETROSPECTIVE.md & HW04_Sprint2.pdf verified)`

---

## 1. Planned vs. Actual Delivery Metrics

### 1.1 Story-Level Delivery & Effort Breakdown

| Story | Title | MoSCoW | Pts | Classic h | Frozen Planned h | PO Calibrated h | Actual Human h | Variance vs. Planned | Tasks | Owner | Reviewer | Merge Commit (`develop`) |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|---|
| `LMS-006` | Member registration, profile update and suspension | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | -71.4% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `416674f` |
| `LMS-007` | Checkout with eligibility, cooldown and referenceOnly enforcement | Must | 8 | 18.0 | 9.0 | 4.5 | 1.5 | -83.3% | 6/6 | Ibrahim Temur | Omer Faruk Kuş | `bf4e341` |
| `LMS-009` | Overdue detection and uncapped fine calculation | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | -71.4% | 4/4 | Omer Faruk Kuş | Ibrahim Temur | `89ec652` |
| `LMS-010` | Return of a copy (copy to AVAILABLE only) | Must | 3 | 6.0 | 3.5 | 1.5 | 1.0 | -71.4% | 5/5 | Omer Faruk Kuş | Ibrahim Temur | `d8a76b7` |
| `LMS-013` | Member self-service portal and librarian member inspection | Must | 5 | 10.0 | 5.0 | 2.5 | 1.5 | -70.0% | 6/6 | Omer Faruk Kuş | Ibrahim Temur | `52ec10c` |
| **Total** | **`5` Sprint 2 Must Stories (`5/5 Done`)** | **Must** | **`22`** | **`46.0`** | **`24.5`** | **`11.5`** | **`6.0`** | **`-75.5%`** | **`27/27`** | **`11 pts` Ibrahim / `11 pts` Omer** | **Cross-reviewed** | **All merged (`c8dcb19` w/ review fixes)** |

### 1.2 Velocity, Capacity & `RISK-H01` Evaluation

- **Velocity:** Committed `22` story points across `5` Must stories → Delivered **`22` story points (`100%`)**, **`0` stories deferred** (`5/5` in Trello `Done`, `27/27` Sprint 2 checklist items complete; cumulative Sprint 1 + Sprint 2: **`48/48` story points**, **`57/57` checklist items**).
- **Effort & Capacity Comparison:**
  - **Actual vs. Frozen Planned Human Hours:** `6.0 h` actual vs. `24.5 h` planned (`-18.5 h`, `-75.5%`).
  - **Actual vs. PO-Calibrated Schedule (`ACT-S2-06`):** `6.0 h` actual vs. `11.5 h` calibrated (`classic × 0.25`, `-5.5 h`, `-47.8%`).
  - **Actual vs. Classic Software Engineering Effort:** `6.0 h` actual vs. `46.0 h` classic (`-87.0%`).
- **`RISK-H01` Trigger Evaluation (`SPRINT_PLAN.md` §3):**
  - Trigger threshold: `actual human hours / classic effort > 0.45` (`> 20.7 h` against `46.0` classic h in Sprint 2; `> 44.1 h` cumulatively against `98.0` classic h).
  - **Observed Sprint 2 ratio:** **`6.0 / 46.0 = 0.130`** (`≤ 0.45`).
  - **Cumulative Sprint 1 + Sprint 2 ratio:** **`(7.5 + 6.0) / (52.0 + 46.0) = 13.5 / 98.0 = 0.138`** (`≤ 0.45`).
  - **Conclusion:** Zero schedule risk triggered; Sprint 3 Commit (`16 pts`: `LMS-017`, `LMS-011`, `LMS-012`, `LMS-015`) and Stretch candidates remain fully feasible.

### 1.3 Engineering & Quality Telemetry (Verified on `2026-12-24`)

- **Git Activity (`3d30518..develop`, prior to `docs/sprint-2-closure`):** `43` total commits (`35` non-merge: `18` Ibrahim Temur, `17` Omer Faruk Kuş; including merges: `23` Ibrahim Temur, `20` Omer Faruk Kuş). Independent audit merged in `60683aa`; TDD review fixes merged in `c8dcb19`.
- **Codebase Growth (Sprint 1 → Sprint 2):**
  - Main Java classes: `74` → **`113`** (`+39` classes across `admin`, `circulation`, `web`, and `security`).
  - JUnit 5 test classes: `31` → **`56`** (`+25` test classes).
  - Thymeleaf templates: `13` → **`21`** (`+8` templates including `error.html`, member CRUD/inspection, checkout/return/fines, and `/me/account`).
- **Automated Verification Suites (Executed `2026-12-24`):**
  - **JUnit 5 (`mvn.cmd -B test`):** **`269/269`** tests passing (`0` failures, `0` errors, `0` skipped — up from `132` at Sprint 1 close, `+137` tests).
  - **Python Seed v2 (`python -m unittest discover -s tools/data/tests`):** **`80/80`** tests passing (`OK` in `0.709s`).
  - **Backlog Validator (`python tools/agile/validate_backlog.py`):** **`OVERALL: PASS`** (byte-for-byte reconciliation against frozen HW02 `28c40d9` preserved).
- **Compliance & Trello Board Evidence:**
  - `git ls-files data/db` empty (`0` tracked runtime DB files); `git diff --name-only develop -- src/ data/` empty during closure.
  - `0` external CDN URLs (`NFR-004` strictly offline); `100%` mandatory 3-line CSE305 headers across tracked first-party files.
  - Public Trello board (`34K6O3Y1`, `permissionLevel: public`) verified read-only on `2026-12-24`: `0` cards in `Sprint 1 (Dec 1–15)`, `0` in `Sprint 2 (Dec 15–29)`, `4` in `Sprint 3 Commit`, `6` in `Sprint 3 Stretch`, `0` in `In Progress`, and **`13`** in `Done` (`HW01`, `HW02`, `6` Sprint 1 + `5` Sprint 2 stories; `57/57` checklist items checked). All three snapshots (`trello-start.png`, `trello-mid.png`, `trello-end.png`) archived under `docs/04-sprints/sprint-2/images/` with distinct SHA-256 hashes (`TRELLO_BOARD.md` §8–§10).

---

## 2. What Went Well

1. **Balanced Pair Ownership & Cross-Review Velocity:** Story points were split **exactly `11 pts` Ibrahim / `11 pts` Omer** (`18` vs. `17` non-merge commits), with every single story independently reviewed by the other partner prior to `--no-ff` merge into `develop`.
2. **Closed-Loop TDD + Independent Audit Remediation:** Strict Red→Green→Refactor discipline expanded JUnit 5 coverage from `132` to **`269`** tests, including `@MockitoSpyBean` rollback proofs on `CheckoutService` and `ReturnService`, IDOR security checks on `/me/account`, and live mid-session suspension checks (`ACT-S2-01`). The cross-model read-only audit (`REVIEW.md`, `docs/sprint-2-review`) caught `REV-S2-001` (`memberType` editability vs. immutable `SYN-(STU|STF|ADM)` prefix), `REV-S2-003` (defensive filter parsing / page clamping), `REV-S2-005` (stale text), and `REV-S2-006` (dead snapshot helpers) — all fixed via TDD on `fix/sprint-2-review-findings` (`2525b57`, `87df001`, `6276e75`).
3. **Complete Start-Mid-End Trello Evidence (`ACT-S2-05`):** Unlike Sprint 1 (which archived only `trello-end.png`), Sprint 2 captured three distinct unauthenticated public snapshots (`start` → `mid` at 50% → `end` scrolled to `LMS-013`), verifying `27/27` checklist items directly against the live board API.
4. **Full Offline Design & Responsive Hardening:** `ACT-S2-02` (offline `< 1024px` mobile sidebar drawer) and `ACT-S2-03` (offline custom `templates/error.html` + `390px` mobile navbar polish + `© 2026` footer) were completed with **zero** external CDN dependencies (`NFR-004`).
5. **Reproducible Closure Artifacts:** Sprint 2 added 5 new black-box SSDs, 6 cohesive Sprint 1+2 DCD views (eliminating giant unreadable diagrams), and a script-generated offline burndown chart (`tools/agile/make_burndown.py`) parsed directly from `SPRINT_BACKLOG.md` §7.

---

## 3. What Didn't Go Well & Calibration Notes

1. **Aggressive Front-Loading in Day 0 (`2026-12-20`):** Four of five stories (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010` — `17/22 pts`) were closed on Day 0 (`2026-12-20`), leaving only `LMS-013` (`5 pts`) flat across Days 1–3 before closing on Day 4 (`2026-12-24`). While productive, spreading commits and reviews across multiple days produces a smoother burndown curve and reduces same-day merge concentration.
2. **Cross-View Fine KPI Semantics Drift (`REV-S2-002`):** During multi-day persistent H2 runs before `POST /desk/fines/sync`, `/desk/fines` adds live accrual drift while `/me/account` displays persisted `UNPAID` totals above a live accrued preview. This was caught by the independent audit and consciously deferred to Sprint 3 (`LMS-011` / `LMS-015` / `LMS-021`) to keep Sprint 2 changes minimal.
3. **N+1 Lazy Author Fetch & JVM-Side Natural Key Generation (`REV-S2-004`):** `OverdueFineService.ledger` triggers lazy `Book.authors` queries and `LOAN-%04d` / `FINE-%04d` use max-suffix parsing on the JVM side. Acceptable at synthetic single-desk scale, but should be tightened before Sprint 3 adds `RES-%04d` (`LMS-017`).
4. **Windows `mvnw.cmd` Access-Denied Environment Quirk:** Occasionally `.\mvnw.cmd` fails with Windows `Erişim engellendi` on this shared workstation, requiring fallback to system `mvn.cmd` (`3.9.16`). Documented cleanly in our verification notes without modifying upstream Apache Wrapper files.
5. **Headless Trello Capture Friction:** Default headless Chrome user-agent stalled Trello hydration, and Trello's localized *"Bu Pano Hakkında"* popover obscured middle columns until explicitly dismissed via CDP. Adding a standard Chrome UA and explicit popover dismissal solved the issue reproducibly.

---

## 4. Sprint 1 Retrospective Action Verification (`ACT-S2-01`..`ACT-S2-06`)

| ID | Source | Action Item | Final Status | Verified Evidence (Commits / Artifacts) |
|---|---|---|---|---|
| `ACT-S2-01` | `REV-S1-003` (`sprint-1/REVIEW.md`) | Change `MemberCirculationGuard` non-`LmsUserPrincipal` fallback to fail-closed (`AuthorizationDecision(false)`) and enforce live DB `Member.status` check (`BR-011`, no forced logout). | **Closed (Done)** | `40b8c3e` (`test:`), `b338a5b` (`feat:`) merged in `416674f` (`LMS-006`); reused by `CheckoutService` (`2f6876b`, `bf4e341`). Verified by `MemberCirculationGuardLiveStatusTest` & `CheckoutServiceTest`. Dead snapshot helpers cleaned in `87df001` (`REV-S2-006`). |
| `ACT-S2-02` | `REV-S1-004` (`sprint-1/REVIEW.md`) | Implement offline `< 1024px` mobile sidebar drawer toggle (`UI_GUIDE.md` §5) and wire Sprint 2 circulation routes (`/admin/members`, `/desk/checkout`, `/desk/return`, `/desk/fines`). | **Closed (Done)** | `1d75d33` (`T-006-6` drawer), `b338a5b` (`/admin/members`), `2f6876b` (`/desk/checkout`), `8000598` (`/desk/fines`), `b657d61` (`/desk/return`). Zero external CDNs; verified by `MobileSidebarDrawerTest` and live browser checks. |
| `ACT-S2-03` | `REV-S1-007` (`sprint-1/REVIEW.md`) | Add offline Thymeleaf custom error page (`templates/error.html`) matching `layout/base.html` and `lms.css` with safe return link (`403`/`404`/`400`). | **Closed (Done)** | `e6a0034` (`test:`), `bd08c05` (`fix: error.html` + `390px` mobile navbar overflow fix), `f4cd0da` (polish), `59730b2` (`© 2026` footer), merged in `52ec10c` (`LMS-013`). Verified by `CustomErrorPageTest` & browser checks. |
| `ACT-S2-04` | `LMS-008` (`DEC-31`, `SPIKE_LMS-008.md`) | Apply Option A3 (`LostCompensation` + `CompensationStatus`), Option B3 (extended `ReservationStatus` + `Notification` + `open_member_book_key`), and update `EnumValuesTest` (`18 -> 21`). | **Carried to Sprint 3 (As Planned)** | Intentionally **not** applied in Sprint 2; `REVIEW.md` §2 confirmed frozen HW01 schema (`7` entities, `6` enums / `18` values) preserved with zero premature drift. Scheduled in `ACT-S3-01` for `LMS-016`, `LMS-017`, and `LMS-012`. |
| `ACT-S2-05` | Sprint 1 Trello Process | Audit Trello Free-plan public visibility and archive all 3 snapshots (`trello-start.png`, `trello-mid.png`, `trello-end.png`). | **Closed (Done)** | `permissionLevel: public` verified unauthenticated; `trello-start.png` (`docs/sprint-2-planning`, `9cbf868`), `trello-mid.png` (`482576b`, 50% midpoint), and `trello-end.png` (`docs/sprint-2-closure`, scrolled to bottom showing `LMS-006`..`LMS-013`, `0` in `Sprint 2` & `In Progress`) archived with distinct SHA-256 hashes (`TRELLO_BOARD.md` §8–§10). |
| `ACT-S2-06` | `RISK-H01` Calibration & QA | Record PO-calibrated schedule (`classic × 0.25 = 11.5 h`) without mutating frozen HW02 files, enforce boundary checks in TDD, and run pre-HW04 cross-model audit (`REVIEW.md`). | **Closed (Done)** | Calibrated `11.5 h` schedule recorded in `SPRINT_BACKLOG.md` (`DEC-24` freeze intact); `RISK-H01 = 0.130` (`13.5/98.0 = 0.138` cumulative); independent audit `REVIEW.md` merged (`60683aa`); `REV-S2-001` (`Medium`), `003`, `005`, `006` resolved in `c8dcb19` (`269/269` tests); `REV-S2-007` resolved by this closure branch. |

---

## 5. Concrete Action Items for Sprint 3 (`HW05` — Transition & MVP Release)

| ID | Source | Action Item | Owner | Target Story / Timing | Done Criteria |
|---|---|---|---|---|---|
| `ACT-S3-01` | `ACT-S2-04` / `DEC-31` (`SPIKE_LMS-008.md`) | Implement Option A3 (`LostCompensation` + `CompensationStatus`) and Option B3 (`FULFILLED`/`CANCELLED`/`EXPIRED` on `ReservationStatus`, nullable `queue_position`, `open_member_book_key`, `Notification` entity) and update `EnumValuesTest` from `18` to `21` enum constants. | Omer Faruk Kuş / Ibrahim Temur | Sprint 3 (`LMS-016`, `LMS-017`, `LMS-012`) | `SPIKE_LMS-008.md` schema, transitions, and `EnumValuesTest` (`21` values) pass all JUnit 5 tests. |
| `ACT-S3-02` | `REV-S2-002` (`sprint-2/REVIEW.md`) | Standardize fine KPI semantics across `/desk/fines`, `/admin/dashboard`, and `/me/account` (add pending-sync live accrual note beneath `Unpaid Fine Balance` when active-loan live accrual exceeds persisted `UNPAID` rows, preserving `BR-010`). | Omer Faruk Kuş | Sprint 3 (`LMS-011`, `LMS-015`, `LMS-021`) | Consistent unpaid/accrued display verified across multi-day persistent H2 runs via unit & MockMvc tests. |
| `ACT-S3-03` | `REV-S2-004` (`sprint-2/REVIEW.md`) | Pre-batch `BookRepository.findAllByIdInWithAuthors` inside `OverdueFineService.ledger` to eliminate `N+1` lazy author fetches, and harden natural-key generation (`synchronized` or DB sequence) before introducing `RES-%04d`. | Ibrahim Temur | Sprint 3 (`LMS-017`, `LMS-021`) | Query count & concurrent ID-uniqueness regression tests pass under H2. |
| `ACT-S3-04` | Trello & Burndown Process | Repeat start/mid/end unauthenticated Trello snapshots (normal Chrome UA, localized popover dismissed) for Sprint 3 and keep `Sprint 3` story closures spread across multiple active days for smoother burndown tracking. | Omer Faruk Kuş (SM) | Sprint 3 (`2026-12-29` – `2027-01-05`) | All 3 Sprint 3 Trello snapshots archived under `docs/04-sprints/sprint-3/images/` with distinct SHA-256 hashes. |
| `ACT-S3-05` | Release & Live Demo (`DEC-32`) | Verify Render Free Docker deployment auto-updates and passes live smoke checks (`/login`, `/admin/members`, `/desk/checkout`, `/desk/fines`, `/desk/return`, `/me/account`, `/h2-console` `404`) immediately after `main` merge for HW04 and HW05. | Both (PO + SM) | Post-HW04 & Post-HW05 `main` merge | Live smoke check results recorded in `PROJECT_STATE.md`. |

---

## 6. Sprint 2 Closure Readiness

- **Sprint Backlog & Burndown Log:** [`docs/04-sprints/sprint-2/SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) (`5/5` Must stories `Done`, `27/27` tasks complete, `sprint-2-burndown.{svg,png}`)
- **Sprint 1+2 UML Artifacts:** [`docs/03-design/SPRINT2_SSD.md`](../../03-design/SPRINT2_SSD.md) (`5` new SSDs + `4` Sprint 1 links) & [`docs/03-design/SPRINT2_DCD.md`](../../03-design/SPRINT2_DCD.md) (`6` DCD views)
- **Independent Audit & Fix Resolution:** [`docs/04-sprints/sprint-2/REVIEW.md`](REVIEW.md) (`REV-S2-001`, `003`, `005`, `006`, `007` resolved; `002`, `004` deferred to Sprint 3)
- **Trello Snapshots:** `trello-start.png`, `trello-mid.png`, `trello-end.png` & [`docs/02-inception/TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) §8–§10
- **Human Review Note:** `Reviewed by Ibrahim Temur & Omer Faruk Kus (Sprint 2 closure, 5 SSDs, 6 DCDs, burndown, Trello snapshots, RETROSPECTIVE.md & HW04_Sprint2.pdf verified)`
