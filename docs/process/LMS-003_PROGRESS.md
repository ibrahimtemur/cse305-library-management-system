<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-003 (Login/logout with BCrypt demo passwords and RBAC).
-->
# LMS-003 Progress Tracker — Login/Logout with BCrypt Demo Passwords and RBAC

- **Story:** `LMS-003` (Sprint 1, Must, 5 pts, 5.0 planned human h)
- **Branch:** `feature/lms-003-auth-rbac` (from `develop`; not merged yet)
- **Owner:** Ibrahim Temur (`231805033`)
- **Reviewer:** Omer Faruk Kuş (`231805026`)
- **Status:** `In Progress` (awaiting `T-003-4` review and `T-003-5` manual test by Omer Faruk Kuş)

## Checklist & Milestones
- [x] Branch `feature/lms-003-auth-rbac` created from `develop`; local Git author set to `Ibrahim Temur`
- [x] `T-003-1` — Stitch login screen prototype (`docs/03-design/ui/sprint-1/LMS-003-login.html`) verified as design baseline
- [x] `T-003-2` — Write security, BCrypt, RBAC, and suspended member tests first (TDD Red)
- [ ] `T-003-3` — Implement BCrypt demo passwords (`OPEN-05`), `UserDetailsService`, `SecurityConfig`, and Thymeleaf login + shared fragments (TDD Green + Refactor)
- [ ] `T-003-6` — Document demo accounts handling in `data/README.md`, update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`
- [ ] `T-003-4` — Review security configuration (no secrets) by Omer Faruk Kuş *(remains open)*
- [ ] `T-003-5` — Manual test of each role by Omer Faruk Kuş *(remains open)*

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup & Dependencies | `44d8fa9` | Created `feature/lms-003-auth-rbac`, added Spring Security dependencies to `pom.xml`, initialized `LMS-003_PROGRESS.md`, moved Trello `LMS-003` card to `In Progress` |
| 2 | TDD Red | pending | Added 4 security/RBAC test classes and minimal compiling stubs (`src/test/resources/application.properties` sets `lms.auth.demo.enabled=false`); `.\mvnw.cmd test` confirmed TDD Red (`55` run, `10` failures, `2` errors, `0` skipped; `41` existing LMS-001/LMS-002 tests passing) |
