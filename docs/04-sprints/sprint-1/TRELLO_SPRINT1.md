<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Trello Sprint 1 workflow rules, list mapping, Free-plan limits (2026-12-09 downgrade), three-stage screenshot schedule, MCP tool limits, and manual card update pack for HW03 Option B.
-->
# Trello Sprint 1 Tracking Guide — CSE305 Library Management System

- **Board Title:** `CSE305 LMS — Sprint Board`
- **Public Board URL:** [https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board](https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board)
- **Visibility & Workspace Baseline (`2026-12-01`, User-Verified):** `Public = YES` (viewable without Trello login) · Open boards in Workspace: `1` · Workspace members: `2` (`Ibrahim Temur`, `Omer Faruk Kuş`)
- **Sprint 1 Backlog Reference:** [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) (`6` Must stories, `26` points, `28.5` planned human hours)

---

## 1. Mapping Board Lists to HW03 Option B Columns (`To Do / In Progress / Done`)

Because the existing 6-list structure was published and screenshotted in the frozen HW02 submission (`HW02_Inception_Agile.pdf` §2.6 and [`docs/02-inception/TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md)), **list names on the board are intentionally kept unchanged** to preserve historical traceability. During Sprint 1 (`2026-12-01` – `2026-12-14`, `DEC-24`), the board maps directly to the HW03 Option B columns as follows:

| HW03 Assignment Term | Exact Trello List Name on Board | Role During Sprint 1 (`2026-12-01` – `2026-12-14`) |
|---|---|---|
| **`To Do`** | **`Sprint 1 (Nov 11–Dec 8)`** | Holds all `6` committed Sprint 1 Must stories (`LMS-001`..`LMS-005`, `LMS-008` = `26 pts`, `28.5 h`) not yet started. |
| **`In Progress`** | **`In Progress`** | Holds stories currently under active TDD / Stitch / spike work (`0` cards at Sprint Planning close; **max WIP = `2` cards**, `1` per team member). |
| **`Done`** | **`Done`** | Holds `HW01` and `HW02` milestone cards plus every Sprint 1 story that has satisfied all [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) §7 Definition of Done gates and merged into `develop`. |
| *(Future Sprints — untouched in S1)* | `Sprint 2 (Dec 9–22)`, `Sprint 3 Commit (Dec 23–Jan 5)`, `Sprint 3 Stretch` | Product backlog lists for Sprints 2–3 (`15` stories, `62 pts`, `61.5 h`); left untouched during Sprint 1. |

---

## 2. Plan Limits (`2026-12-09` Premium-to-Free Transition)

- **Scheduled Downgrade Date:** Our Trello Workspace transitions from its temporary Premium trial to the **Trello Free plan on `2026-12-09`**. We will **not** purchase or renew Premium.
- **Compliance with Free-Plan Quotas:** Trello Free allows up to **`10` open boards** and **`10` collaborators** per Workspace. Our verified Workspace usage on `2026-12-01` is **`1` open board** and **`2` collaborators**, well below both ceilings, and `Public` board visibility remains supported on the Free tier.
- **Strictly Free Features Only:** Throughout Sprint 1..3 we use **only native Free-tier features**:
  - Allowed (Free): Standard **Lists**, **Cards**, color-coded MoSCoW **Labels** (`Must` red, `Should` yellow, `Could` blue), native **Checklists** (`T-xxx-*` tasks), **Member assignments**, **Due dates**, and **Comments** (for actual hours and PR hashes).
  - Prohibited (Premium-only): Workspace/Board **Views** (`Timeline`, `Calendar`, `Table`, `Dashboard`, `Map`), **Custom Fields**, and paid Power-Ups or Butler automation quotas beyond Free limits.

---

## 3. Card Workflow Rules for Sprint 1

1. **At Sprint Planning (`2026-12-01`):** Add `Owner`, `Reviewer`, and task checklists to all `6` committed Sprint 1 cards, set provisional due dates matching [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) §5, and **keep every card in `Sprint 1 (Nov 11–Dec 8)` (`To Do`)** — do **not** move any card to `In Progress` until active story work starts.
2. **Pulling into `In Progress`:** When a developer creates the story branch (`feature/lms-00x-*` or `docs/lms-008-*`) from `develop`, move that card from `Sprint 1 (Nov 11–Dec 8)` to **`In Progress`**, respecting the **WIP limit of `2` cards** (`1` per student).
3. **Granular Checklist Updates:** Tick each technical task (`T-00x-y`) on the card's checklist immediately after that step (Stitch export, TDD test suite, implementation, peer review, manual test, or AI log update) is committed and pushed.
4. **Moving to `Done` & Logging Actual Effort:** Move a card from `In Progress` to **`Done`** **only** when every Definition of Done requirement in [`SPRINT_BACKLOG.md`](SPRINT_BACKLOG.md) §7 is met (`mvn test` and Python seed tests green, mandatory file headers present, Stitch UI artifacts under `docs/03-design/ui/` for UI stories, `ai-usage-log.md` updated, reviewed by the other team member and a second AI model, and merged into `develop`). Before moving the card to `Done`, add a **card comment** in the following format:
   ```text
   Completed on YYYY-MM-DD | Owner: <Name> | Reviewer: <Name>
   Planned human h: <P.P> h | Actual human h: <A.A> h (Classic baseline: <C.C> h)
   Merged to develop: <short-commit-hash>
   ```
   These comments supply the exact numerator for the Sprint 1 `RISK-H01` re-plan check (`actual human hours / classic effort > 0.45`).

---

## 4. Screenshot & Verification Plan (`docs/04-sprints/sprint-1/images/`)

Because HW03 Option B requires up-to-date Trello tracking evidence (board link + snapshots across the sprint), the team captures three high-resolution browser screenshots and performs one explicit post-downgrade check:

| Stage | Target Date | Target Repository File | Required Board State to Capture / Verify |
|---|---|---|---|
| **1. Start of Sprint** | **`2026-12-01`** (after manual card prep) | `docs/04-sprints/sprint-1/images/trello-start.png` | All `6` committed cards (`LMS-001`..`LMS-005`, `LMS-008`) visible in `Sprint 1 (Nov 11–Dec 8)` (`To Do`) with Owner/Reviewer & checklists configured; `0` cards in `In Progress`; `HW01`/`HW02` in `Done`. |
| **2. Mid-Sprint (Pre-Downgrade)** | **`2026-12-08`** *(1 day before `Dec 9` Free downgrade)* | `docs/04-sprints/sprint-1/images/trello-mid.png` | Active sprint flow captured **before** the `2026-12-09` Premium-to-Free transition (completed early stories in `Done`, active story such as `LMS-005` in `In Progress`, remaining items if any in `To Do`). |
| **Post-Downgrade Audit** | **`2026-12-09` – `2026-12-10`** | Logged in `PROJECT_STATE.md` / Sprint Review notes | Open `https://trello.com/b/34K6O3Y1/cse305-lms-sprint-board` in an incognito window to verify **`Public` read access** still works without login, and verify logged-in **card move + checklist edit** still work on the Free plan. |
| **3. End of Sprint** | **`2026-12-14`** (Sprint Review & Retro) | `docs/04-sprints/sprint-1/images/trello-end.png` | Final Sprint 1 outcome at Sprint Review showing completed Sprint 1 cards in `Done` with `100%` ticked checklists and actual-hour comments. |

*(Team workflow: Ibrahim Temur or Omer Faruk Kuş captures each PNG screenshot in the browser and provides/commits it under `docs/04-sprints/sprint-1/images/` during the sprint.)*

---

## 5. Tool Limitations Found & Step 3d Execution Record

### 5.1 Environment & MCP Tool Findings (`2026-12-01`)
1. **Trello MCP Execution (`@delorenj/mcp-server-trello`):** Once configured on the Linux VM (`~/.gemini/config/mcp_config.json`, outside the repository), the Trello MCP server exposed `57` tools and verified `Public` visibility (`prefs.permissionLevel = public`), `2` board members (`ibrahimtemur1`, `kusomer889`), `2` open boards in the workspace (well within Free limit `10`), and `0` cards in `In Progress`.
2. **Completed Automatically via Trello MCP (Step 3d):**
   - Prepended `Owner` & `Reviewer` metadata to all `6` committed Sprint 1 card descriptions (`LMS-001`..`LMS-005`, `LMS-008`).
   - Assigned the Owner member to each card (`İbrahim Temur` on `LMS-001`, `LMS-003`, `LMS-005`; `kusomer889` on `LMS-002`, `LMS-004`, `LMS-008`).
   - Kept `LMS-001`'s existing `4`-item checklist untouched and created `Tasks (LMS-00x)` checklists on `LMS-002` (`5` items), `LMS-003` (`6` items), `LMS-004` (`5` items), `LMS-005` (`6` items), and `LMS-008` (`4` items).
   - Kept all `6` cards in **`Sprint 1 (Nov 11–Dec 8)` (`To Do`)** (none moved to `In Progress`).
3. **Remaining Tool Limit — No `update_board` Tool & Token Expiry (`~2026-12-11`):** `@delorenj/mcp-server-trello` has no `update_board` tool, so **updating the board description** (§5.2.A) is performed manually in the browser. Additionally, the Trello token provisioned on `2026-11-11` (`DEC-23`) may expire around `2026-12-11`; browser UI updates remain the fallback if an auth error occurs.

### 5.2 Board Description Step (Manual) & Reference Card Payloads (Applied via MCP)

Append the board description block below in the Trello web UI (*Menu → About this board → Description*), verify the `6` cards in `Sprint 1 (Nov 11–Dec 8)`, and capture **`trello-start.png`**:

#### A. Update Board Description (*Menu → About this board → Description*)
Append the following mapping note:
```text
HW03 Option B (Sprint 1 execution window: 2026-12-01 – 2026-12-14, DEC-24):
- List "Sprint 1 (Nov 11–Dec 8)" = To Do (list title preserved to match frozen HW02 PDF §2.6)
- List "In Progress" = In Progress (max WIP: 2 cards, 1 per developer)
- List "Done" = Done (requires full Definition of Done + actual human hours comment)
Free-plan compliant board (lists, cards, MoSCoW labels, task checklists, members, due dates).
```

#### B. Prepend `Owner` & `Reviewer` to Each Committed Card's Description (and Assign Member)
Prepend the corresponding single line at the top of each card's description in list **`Sprint 1 (Nov 11–Dec 8)`**:
- **`LMS-001`:** `Owner: Ibrahim Temur (231805033) | Reviewer: Omer Faruk Kuş (231805026) | Sprint 1 Window: 2026-12-01..14`
- **`LMS-002`:** `Owner: Omer Faruk Kuş (231805026) | Reviewer: Ibrahim Temur (231805033) | Sprint 1 Window: 2026-12-01..14`
- **`LMS-003`:** `Owner: Ibrahim Temur (231805033) | Reviewer: Omer Faruk Kuş (231805026) | Sprint 1 Window: 2026-12-01..14`
- **`LMS-004`:** `Owner: Omer Faruk Kuş (231805026) | Reviewer: Ibrahim Temur (231805033) | Sprint 1 Window: 2026-12-01..14`
- **`LMS-005`:** `Owner: Ibrahim Temur (231805033) | Reviewer: Omer Faruk Kuş (231805026) | Sprint 1 Window: 2026-12-01..14`
- **`LMS-008`:** `Owner: Omer Faruk Kuş (231805026) | Reviewer: Ibrahim Temur (231805033) | Sprint 1 Window: 2026-12-01..14`

#### C. Task Checklists from `TASKS.md` (`LMS-001` Already Exists — Keep It!)
- **`LMS-001` (`3.5 h` — KEEP existing checklist provisioned in HW02; do not recreate):**
  - `T-001-1: Write persistence and invariant tests first (1.0 h)` — *[Ibrahim Temur]*
  - `T-001-2: Steer agent: entities, enums, repositories (1.0 h)` — *[Ibrahim Temur]*
  - `T-001-3: Review mapping against the HW01 domain model (1.0 h)` — *[Omer Faruk Kuş]*
  - `T-001-4: Run tests, fix findings, update AI log (0.5 h)` — *[Ibrahim Temur]*
- **`LMS-002` (`5.0 h` — Add checklist `Tasks (5.0 h)`):**
  - `T-002-1: Write loader count and date-shift tests first (1.5 h) [Omer Faruk Kuş]`
  - `T-002-2: Steer agent: seed loader (1.0 h) [Omer Faruk Kuş]`
  - `T-002-3: Review date shifting (OPEN-04) and idempotency (1.0 h) [Ibrahim Temur]`
  - `T-002-4: Check loaded counts against the seed JSON (0.5 h) [Omer Faruk Kuş]`
  - `T-002-5: Document startup behaviour, update AI log (1.0 h) [Omer Faruk Kuş]`
- **`LMS-003` (`5.0 h` — Add checklist `Tasks (5.0 h)`):**
  - `T-003-1: Stitch login screen (0.5 h) [Ibrahim Temur]`
  - `T-003-2: Write security tests first (1.0 h) [Ibrahim Temur]`
  - `T-003-3: Steer agent: login, BCrypt demo passwords (OPEN-05), RBAC (1.5 h) [Ibrahim Temur]`
  - `T-003-4: Review security configuration (no secrets) (1.0 h) [Omer Faruk Kuş]`
  - `T-003-5: Manual test of each role (0.5 h) [Omer Faruk Kuş]`
  - `T-003-6: Document demo accounts handling, update AI log (0.5 h) [Ibrahim Temur]`
- **`LMS-004` (`3.5 h` — Add checklist `Tasks (3.5 h)`):**
  - `T-004-1: Stitch search and detail screens (0.5 h) [Omer Faruk Kuş]`
  - `T-004-2: Write search tests first (1.0 h) [Omer Faruk Kuş]`
  - `T-004-3: Steer agent: search and detail (1.0 h) [Omer Faruk Kuş]`
  - `T-004-4: Manual search checks (0.5 h) [Ibrahim Temur]`
  - `T-004-5: Update AI log (0.5 h) [Omer Faruk Kuş]`
- **`LMS-005` (`7.5 h` — Add checklist `Tasks (7.5 h)`):**
  - `T-005-1: Stitch book form and copy table (1.0 h) [Ibrahim Temur]`
  - `T-005-2: Write CRUD and state machine tests first (1.5 h) [Ibrahim Temur]`
  - `T-005-3: Steer agent: CRUD, copies, State pattern (2.0 h) [Ibrahim Temur]`
  - `T-005-4: Review state transitions (1.5 h) [Omer Faruk Kuş]`
  - `T-005-5: Manual test (1.0 h) [Ibrahim Temur]`
  - `T-005-6: Update AI log (0.5 h) [Ibrahim Temur]`
- **`LMS-008` (`4.0 h` — Add checklist `Tasks (4.0 h)`):**
  - `T-008-1: Analyse HW01 limitations (1.5 h) [Omer Faruk Kuş]`
  - `T-008-2: Write decision record (new DEC) (1.0 h) [Omer Faruk Kuş]`
  - `T-008-3: Draw reservation state diagram (1.0 h) [Omer Faruk Kuş]`
  - `T-008-4: Review effect on LMS-016 and LMS-017 (0.5 h) [Ibrahim Temur]`
