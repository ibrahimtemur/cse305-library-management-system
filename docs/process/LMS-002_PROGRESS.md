<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-002 (Seed loader with date shifting).
-->
# LMS-002 Progress Tracker — Seed Loader with Date Shifting

- **Story:** `LMS-002` (Sprint 1, Must, 5 pts, 5.0 planned human h, **1.0 actual human h**)
- **Branch:** `feature/lms-002-seed-loader` (merged into `develop`)
- **Owner:** Omer Faruk Kuş (`231805026`)
- **Reviewer:** Ibrahim Temur (`231805033`)
- **Status:** `Done` (peer review completed; merged into `develop`)

## Checklist & Milestones
- [x] Branch `feature/lms-002-seed-loader` created from `develop`; local Git author set to `Omer Faruk Kuş`
- [x] Trello card `LMS-002` moved to `In Progress`, then to `Done` after review
- [x] `T-002-1` — Write loader count, date-shift, lost-loan, idempotency, and integrity tests first (TDD Red)
- [x] `T-002-2` — Implement `SeedProperties`, `SeedConfiguration`, `SeedDateShifter`, DTOs, `SeedDataLoader`, and `SeedStartupRunner` (TDD Green + Refactor)
- [x] `T-002-4` — Verify loaded counts against `data/seed/*.json`, offline `.\mvnw.cmd -q test`, Python seed checks, and `git ls-files data/db`
- [x] `T-002-5` — Document startup seeding in `data/README.md`, update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`
- [x] `T-002-3` — Peer review of date shifting (`OPEN-04`) and idempotency completed (`Reviewed by Ibrahim Temur & Omer Faruk Kus`)

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup | `72909f1` | Initialized `feature/lms-002-seed-loader` and `LMS-002_PROGRESS.md` |
| 2 | Trello | — | Moved `LMS-002` card to `In Progress`; checked `T-002-1`, `T-002-2`, `T-002-4`, `T-002-5` |
| 3 | TDD Red | `aa52ae1` | Added 7 JUnit 5 test classes and seed stubs (`src/test/resources/application.properties` sets `lms.seed.enabled=false`); `.\mvnw.cmd test` confirmed TDD Red (`41` run, `2` failures, `12` errors; `26` existing LMS-001 tests passing) |
| 4 | TDD Green | `f1a7260` | Implemented `SeedDateShifter`, 7 DTO records (`edu.adu.lms.seed.dto`), `SeedDataLoader`, `SeedStartupRunner`, and `lms.seed.*` main properties; aligned `referenceCopyCount` test expectation from stale `7` (`data/README.md`) to actual `4` (`data/seed/copies.json`); `.\mvnw.cmd test` -> `41` run, `0` failures, `0` errors, `0` skipped |
| 5 | Refactor | `6f0be41` | Tightened `SeedDataLoader` method signatures (`255` lines < 300); re-verified `.\mvnw.cmd test` -> `41` run, `0` failures, `0` errors, `0` skipped |
| 6 | Docs & Verify | `030b3c4` | Updated `data/README.md`, `SPRINT_BACKLOG.md`, `ai-usage-log.md`, `PROJECT_STATE.md` (`DEC-28`, `OPEN-04`), and `LMS-002_PROGRESS.md`; verified `.\mvnw.cmd -q test`, `80` Python seed tests, `validate_backlog.py` -> `OVERALL: PASS`, and `git ls-files data/db` empty |
| 7 | Closure & Merge | pending | Recorded `T-002-3` peer review approval, marked `LMS-002` `Done`, merged into `develop`, and moved Trello card to `Done` with actual hours (`1.0 h`) |
