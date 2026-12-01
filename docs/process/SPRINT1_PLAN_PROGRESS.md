<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Interruption-safe progress checklist for starting Sprint 1 (HW03 Option B, due 2026-12-15) on branch docs/sprint-1-start.
-->
# Sprint 1 Start Progress Checklist (`docs/sprint-1-start`)

- **Assignment:** CSE305 HW03 — Option B: Agile Process (Sprint #1)
- **Confirmed HW03 Due Date:** `2026-12-15` (internal Sprint Review, Sprint Retrospective & packaging target: `2026-12-14`)
- **Active Team Member:** Omer Faruk Kuş (`231805026` — Scrum Master)
- **Branch:** `docs/sprint-1-start` (branched from `develop` at `23ee01e`)

## Step Checklist

- [x] **Step 1 — Author & Branch Setup:** Ran `tools/set-author.ps1 omer` (`Omer Faruk Kuş <kusomer889@gmail.com>`) and branched `docs/sprint-1-start` from `develop`.
- [x] **Step 2 — Clean Up Old Sprint 1 Draft Artifacts:** Removed `docs/04-sprints/sprint-1/TRELLO_SPRINT1.md` (consolidated into `SPRINT_BACKLOG.md`) and reset `docs/process/SPRINT1_PLAN_PROGRESS.md`.
- [x] **Step 3 — Trello MCP Update & Read-Only Verification:** Renamed Sprint 1 list to `Sprint 1 (Dec 1–15)`, verified all `6` cards (`LMS-001`..`LMS-005`, `LMS-008`) remain in `To Do` with `6/6` owners and `30/30` checklist items from `TASKS.md`, zero extra labels, and `LMS-008` in `To Do`.
- [x] **Step 4 — Rewrite `docs/04-sprints/sprint-1/SPRINT_BACKLOG.md`:** Cleanly authored Sprint Goal, Demo Scenario, verbatim Acceptance Criteria, Implementation Order (`LMS-001 -> LMS-002 -> LMS-003 [adds Spring Security to pom.xml] -> LMS-004 -> LMS-005`), per-story `feature/lms-00x-*` branches, `30` assigned tasks (`14.0 h` Ibrahim / `14.5 h` Omer = `28.5 h`), script-verified capacity check against `SPRINT_PLAN.md`, consolidated Trello tracking section, and DoD.
- [x] **Step 5 — Process Logs (`PROJECT_STATE.md` & `ai-usage-log.md`):** Recorded clean Sprint 1 start baseline and exact model names (`Pending human review`), leaving `docs/02-inception/PRODUCT_BACKLOG.md`, `pom.xml`, and `src/` untouched.
- [x] **Step 6 — Automated Verification, Human Review & Merge to `develop`:** Ran `python tools/agile/validate_backlog.py` (`OVERALL: PASS`), verified headers/totals/links, confirmed human review by Omer Faruk Kuş, and merged `docs/sprint-1-start` into `develop`.
