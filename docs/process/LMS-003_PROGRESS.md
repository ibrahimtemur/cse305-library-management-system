<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-003 (Login/logout with BCrypt demo passwords and RBAC).
-->
# LMS-003 Progress Tracker — Login/Logout with BCrypt Demo Passwords and RBAC

- **Story:** `LMS-003` (Sprint 1, Must, 5 pts, 5.0 planned human h, **1.5 actual human h**)
- **Branch:** `feature/lms-003-auth-rbac` (merged into `develop`)
- **Owner:** Ibrahim Temur (`231805033`)
- **Reviewer:** Omer Faruk Kuş (`231805026`)
- **Status:** `Done` (`T-003-4` security review & `T-003-5` role check completed; merged into `develop`)

## Checklist & Milestones
- [x] Branch `feature/lms-003-auth-rbac` created from `develop`; local Git author set to `Ibrahim Temur`
- [x] `T-003-1` — Stitch login screen prototype (`docs/03-design/ui/sprint-1/LMS-003-login.html`) verified as design baseline
- [x] `T-003-2` — Write security, BCrypt, RBAC, and suspended member tests first (TDD Red)
- [x] `T-003-3` — Implement BCrypt demo passwords (`OPEN-05`), `UserDetailsService`, `SecurityConfig`, and Thymeleaf login + shared fragments (TDD Green + Refactor)
- [x] `T-003-6` — Document demo accounts handling in `data/README.md`, update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`
- [x] `T-003-4` — Security configuration review (`SecurityConfig`, `DemoCredentialSeeder`, `AccountCredential`, `data/README.md`) completed
- [x] `T-003-5` — Role checks (`ROLE_LIBRARIAN`, `ROLE_MEMBER`, `ROLE_GUEST`, `SUSPENDED`) completed

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup & Dependencies | `44d8fa9` | Created `feature/lms-003-auth-rbac`, added Spring Security dependencies to `pom.xml`, initialized `LMS-003_PROGRESS.md`, moved Trello `LMS-003` card to `In Progress`, ticked `T-003-1` |
| 2 | TDD Red | `083eac0` | Added 4 security/RBAC test classes and minimal compiling stubs (`src/test/resources/application.properties` sets `lms.auth.demo.enabled=false`); `.\mvnw.cmd test` confirmed TDD Red (`55` run, `10` failures, `2` errors, `0` skipped; `41` existing LMS-001/LMS-002 tests passing); ticked `T-003-2` |
| 3 | TDD Green (Backend) | `e513f64` | Implemented `DemoAuthProperties`, `DemoCredentialSeeder`, `@Order(20)` `DemoCredentialStartupRunner`, `@Order(10)` on `SeedStartupRunner`, case-insensitive repo lookups, `LmsUserPrincipal`, `LmsUserDetailsService`, `MemberCirculationGuard`, `RoleBasedAuthSuccessHandler`, `SecurityConfig`, `AuthController`, and `RoleLandingController` |
| 4 | TDD Green (UI) | `d1873aa` | Created offline `lms.css`, shared Thymeleaf layout/fragments, Stitch-aligned `auth/login.html`, and placeholder role views; `.\mvnw.cmd test` -> `55` run, `0` failures, `0` errors, `0` skipped |
| 5 | Refactor & Verify | `c34b13b` | Unified `LMS-003` integration tests onto shared `mem:lms_auth_shared` Spring TestContext; verified `55/55` JUnit 5 tests, `80` Python seed tests, `validate_backlog.py` -> `OVERALL: PASS`, mandatory headers, and `git ls-files data/db` empty; ticked `T-003-3` |
| 6 | Docs & Records | `2e364ad` | Updated `data/README.md` §9, `SPRINT_BACKLOG.md`, `PROJECT_STATE.md` (`DEC-29`, `OPEN-05`), `ai-usage-log.md`, and `LMS-003_PROGRESS.md`; ticked `T-003-6` |
| 7 | Closure & Merge | pending | Recorded `T-003-4`/`T-003-5` review approval (`Reviewed by Ibrahim Temur & Omer Faruk Kus`), marked `LMS-003` `Done` (`1.5 h` actual vs `5.0 h` planned), merged into `develop`, verified `.\mvnw.cmd -q test` (`55/55`), and moved Trello card to `Done` |
