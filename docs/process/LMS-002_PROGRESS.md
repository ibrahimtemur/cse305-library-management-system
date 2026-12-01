<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-002 (Seed loader with date shifting).
-->
# LMS-002 Progress Tracker — Seed Loader with Date Shifting

- **Story:** `LMS-002` (Sprint 1, Must, 5 pts, 5.0 planned human h)
- **Branch:** `feature/lms-002-seed-loader` (from `develop`)
- **Owner:** Omer Faruk Kuş (`231805026`)
- **Reviewer:** Ibrahim Temur (`231805033`)
- **Status:** `In Progress` (awaiting `T-002-3` peer review)

## Checklist & Milestones
- [x] Branch `feature/lms-002-seed-loader` created from `develop`; local Git author set to `Omer Faruk Kuş`
- [ ] Trello card `LMS-002` moved to `In Progress`
- [ ] `T-002-1` — Write loader count, date-shift, lost-loan, idempotency, and integrity tests first (TDD Red)
- [ ] `T-002-2` — Implement `SeedProperties`, `SeedConfiguration`, `SeedDateShifter`, DTOs, `SeedDataLoader`, and `SeedStartupRunner` (TDD Green + Refactor)
- [ ] `T-002-4` — Verify loaded counts against `data/seed/*.json`, offline `.\mvnw.cmd -q test`, Python seed checks, and `git ls-files data/db`
- [ ] `T-002-5` — Document startup seeding in `data/README.md`, update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`
- [ ] `T-002-3` — Peer review of date shifting (`OPEN-04`) and idempotency by Ibrahim Temur (remains open until reviewed)

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup | pending | Initialized `feature/lms-002-seed-loader` and `LMS-002_PROGRESS.md` |
