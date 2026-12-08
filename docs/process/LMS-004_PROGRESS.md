<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-004 (Catalog search and book detail).
-->
# LMS-004 Progress Tracker — Catalog Search and Book Detail

- **Story:** `LMS-004` (Sprint 1, Must, 3 pts, 3.5 planned human h, **1.0 actual human h**)
- **Branch:** `feature/lms-004-catalog-search` (merged into `develop`)
- **Owner:** Omer Faruk Kuş (`231805026`)
- **Reviewer:** Ibrahim Temur (`231805033`)
- **Status:** `Done` (`T-004-4` live browser catalog verification & peer review completed; merged into `develop`)

## Checklist & Milestones
- [x] Branch `feature/lms-004-catalog-search` created from `develop`; local Git author set to `Omer Faruk Kuş`
- [x] `T-004-1` — Stitch search and detail screen prototypes (`docs/03-design/ui/sprint-1/LMS-004-catalog-search.html`, `LMS-004-book-detail.html`) verified as design baseline
- [x] `T-004-2` — Write catalog search, detail, 404, and RBAC tests first (TDD Red)
- [x] `T-004-3` — Implement specifications, `CatalogService`, `CatalogController`, pagination fragment, and Thymeleaf catalog/detail views (TDD Green + Refactor)
- [x] `T-004-4` — Manual search checks (Ibrahim Temur — verified live in browser across Member/Librarian/404/BR-014 scenarios)
- [x] `T-004-5` — Update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`

## Design Deviations from Stitch Prototypes (`UI_GUIDE.md` & Model Scope)
To stay strictly within `LMS-004` scope and the frozen HW01 JPA domain model (`Book`, `BookCopy`), the following elements visible in the Stitch mockups (`LMS-004-catalog-search.html`, `LMS-004-book-detail.html`) were intentionally omitted or adapted:
1. **Unmodeled bibliographic/location fields omitted:** Campus/Branch filter, Shelf Location / Call Number search mode, Binding/Format, Edition/Dimensions, MARC21 ID, and `Next due` inline borrower preview have no backing columns in `Book`/`BookCopy` and are excluded.
2. **Out-of-scope action buttons omitted:** `Export Catalog` (`LMS-019`), `Import MARC/CSV`, `+ Add New Book` / `Edit Book` / `+ Register Copy` / `Set Maintenance` / `Mark Available` (`LMS-005`), and `Place Hold` / `Place Reservation` (`LMS-012` / `LMS-017`) belong to other stories and are omitted.
3. **Simulated widgets omitted:** Hardcoded "14 Categories", "Circulation & Consultation Summary" (`48 Sessions Total`), and "Circulation Regulations" / `Librarian Override Key` panels were replaced with live database counts (`782` titles, `1,706` copies, `11` distinct categories) and real `BR-014` (`REFERENCE ONLY - NOT FOR LOAN`) banner enforcement.
4. **Offline compliance (`NFR-004`):** External Google Fonts, Tailwind CDN, and Material Symbols CDN links from Stitch exports are replaced with `static/css/lms.css` and inline/plain HTML UI elements.

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup & Trello | `bd86120` | Created `feature/lms-004-catalog-search`, set local author (`Omer Faruk Kuş`), initialized `LMS-004_PROGRESS.md`, moved Trello `LMS-004` card to `In Progress`, ticked `T-004-1` |
| 2 | TDD Red | `08779de` | Added catalog DTOs/repository signatures/stubs and 5 JUnit 5/MockMvc test classes (`BookSpecificationsTest`, `CatalogServiceTest`, `CatalogControllerSearchTest`, `CatalogControllerDetailTest`, `CatalogAccessControlTest`); `.\mvnw.cmd test` confirmed TDD Red (`Tests run: 74, Failures: 10, Errors: 7, Skipped: 0`; existing 55 tests passing); ticked `T-004-2` |
| 3 | TDD Green (Backend) | `85593c0` | Implemented `BookSpecifications` (correlated `EXISTS` subqueries + LIKE escaping), `CatalogService` (batch author & copy loading inside `@Transactional(readOnly=true)`), `CatalogController` (`GET /catalog`, `GET /catalog/{isbn13}`), removed `RoleLandingController` placeholder and `catalog/placeholder.html`; `BookSpecificationsTest` & `CatalogServiceTest` green (`Tests run: 7, Failures: 0, Errors: 0, Skipped: 0`) |
| 4 | TDD Green (UI) | `0b53998` | Created `fragments/pagination.html`, `catalog/list.html`, `catalog/detail.html`; updated `fragments/status-badge.html`, `static/css/lms.css`, `BookDetail.countForStatus`, and fixed `layout/base.html` `th:if` + `th:replace` precedence; `.\mvnw.cmd test` green (`Tests run: 74, Failures: 0, Errors: 0, Skipped: 0`) |
| 5 | Verify & Audits | `0b53998` | Audited 24 modified/added files for 3-line CSE305 headers (0 missing), verified 0 external CDNs in templates/static (`NFR-004`), ran `.\mvnw.cmd -q test` (exit 0), `80/80` Python seed tests, `validate_backlog.py` (`OVERALL: PASS`), and empty `git ls-files data/db`; ticked `T-004-3` on Trello |
| 6 | Docs & Process | `b0f995e` | Updated `SPRINT_BACKLOG.md`, `ai-usage-log.md`, `PROJECT_STATE.md`, and `LMS-004_PROGRESS.md`; ticked `T-004-5` on Trello |
| 7 | Closure & Merge | pending | Recorded `T-004-4` live browser verification & peer review approval (`Reviewed by Ibrahim Temur & Omer Faruk Kus`), marked `LMS-004` `Done` (`1.0 h` actual vs `3.5 h` planned), merged into `develop`, verified `.\mvnw.cmd -q test` (`74/74`), ticked `T-004-4` & moved Trello card to `Done` |
