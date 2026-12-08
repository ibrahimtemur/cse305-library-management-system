<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Live progress tracker for user story LMS-005 (Book CRUD, copy registration and copy lifecycle).
-->
# LMS-005 Progress Tracker — Book CRUD, Copy Registration and Copy Lifecycle

- **Story:** `LMS-005` (Sprint 1, Must, 8 pts, 7.5 planned human h, **2.0 actual human h**)
- **Branch:** `feature/lms-005-book-copy-crud` (merged into `develop`)
- **Owner:** Ibrahim Temur (`231805033`)
- **Reviewer:** Omer Faruk Kuş (`231805026`)
- **Status:** `Done` (`T-005-4` state transition review, `T-005-5` live browser verification, and `referenceOnly` badge bugfix completed; merged into `develop`)

## Checklist & Milestones
- [x] Branch `feature/lms-005-book-copy-crud` created from `develop`; local Git author set to `Ibrahim Temur`
- [x] `T-005-1` — Stitch book form and copy table prototypes (`docs/03-design/ui/sprint-1/LMS-005-book-form.html`, `LMS-005-copy-management.html`) verified as design baseline
- [x] `T-005-2` — Write CRUD, copy registration, GoF State machine, and RBAC tests first (TDD Red)
- [x] `T-005-3` — Implement GoF `BookCopyState`, `BookAdminService`, `CopyLifecycleService`, `BookAdminController`, Thymeleaf views, and librarian catalog links (TDD Green + Refactor)
- [x] `T-005-4` — Review state transitions (Omer Faruk Kuş — completed)
- [x] `T-005-5` — Manual test (Ibrahim Temur — live browser verification of all 4 scenarios completed)
- [x] `T-005-6` — Update `SPRINT_BACKLOG.md`, `ai-usage-log.md`, and `PROJECT_STATE.md`

## Design Deviations from Stitch Prototypes (`UI_GUIDE.md` & Frozen HW01 Schema)
To preserve the frozen HW01 JPA schema (`Book`, `BookCopy`) and enforce strict `LMS-005` boundaries:
1. **Physical Delete vs. Soft Archive (AC-b):** `Book` has no `archived` column in the frozen HW01 schema. Safe physical deletion is enforced instead: `BookAdminService.delete(isbn13)` rejects deletion with `BookDeletionNotAllowedException` if any physical copy, loan, or reservation exists for the book, and deletes the `Book` only when none exist.
2. **Shelf Location / Aisle Omitted:** The Stitch copy-management mockup displays a Shelf Location field/column, which has no backing column in `BookCopy`; omitted to keep the HW01 schema frozen.
3. **"Remove Copy" Button Omitted:** Visible in the Stitch copy-management mockup, but outside `LMS-005` acceptance criteria; omitted.
4. **Server-Side Manual Transition Guard:** While `CopyLifecycleService.changeStatus` exposes all legal transitions in the GoF `BookCopyState` machine for circulation workflows (`LMS-007`/`LMS-010`), `POST /admin/books/{isbn13}/copies/{barcode}/status` (`changeStatusManually`) strictly rejects both UI and direct HTTP requests targeting `LOANED`/`RESERVED` or modifying `LOANED`/`RESERVED` copies.
5. **Offline Compliance (`NFR-004`):** External Google Fonts, Tailwind CDN, and Material Symbols CDN links from Stitch exports are replaced by `static/css/lms.css` and plain HTML/Thymeleaf fragments (`layout/base.html`, `fragments/flash-messages.html`, `fragments/status-badge.html`).

## TDD & Commit Log
| Step | Phase | Commit | Notes |
|---|---|---|---|
| 1 | Setup & Trello | `872edc7` | Created `feature/lms-005-book-copy-crud` from `develop`, set local author (`Ibrahim Temur`), initialized `LMS-005_PROGRESS.md`, moved Trello `LMS-005` card to `In Progress`, ticked `T-005-1` |
| 2 | TDD Red | `72330a3` | Added `edu.adu.lms.domain.state`, `edu.adu.lms.admin`, `BookAdminController` stubs, repository queries, and 7 JUnit 5/MockMvc test classes (`BookCopyStateTest`, `Isbn13ValidatorTest`, `BookAdminServiceTest`, `CopyLifecycleServiceTest`, `BookAdminControllerTest`, `BookAdminSecurityTest`, `CatalogLibrarianLinksTest`); `.\mvnw.cmd test` confirmed TDD Red (`Tests run: 126, Failures: 5, Errors: 43, Skipped: 0`; existing 74 tests passing); ticked `T-005-2` |
| 3 | TDD Green (Backend) | `ca6c4a4` | Implemented GoF `BookCopyState` (`AvailableState`, `LoanedState`, `ReservedState`, `MaintenanceState`, `LostState`, `BookCopyStates`, `BookCopy.transitionTo`), `Isbn13Validator`, `BookAdminService` (CRUD + safe physical delete guard), `CopyLifecycleService` (with server-side manual guard against `LOANED`/`RESERVED`), and `BookAdminController`; backend tests green (`Tests run: 43, Failures: 0, Errors: 0, Skipped: 0`) |
| 4 | TDD Green (UI) | `744fd76` | Created offline `admin/book-form.html` and `admin/copy-management.html`, added librarian-only action links/delete form on `catalog/list.html` and `catalog/detail.html`, and extended `lms.css`; full Maven suite green (`Tests run: 126, Failures: 0, Errors: 0, Skipped: 0`); ticked `T-005-3` |
| 5 | Verify & Docs | `abdf64e` | Audited `36` changed files for mandatory headers (0 missing), verified 0 external CDNs (`NFR-004`), verified `git ls-files data/db` empty, ran `validate_backlog.py` (`OVERALL: PASS`) and `.\mvnw.cmd -q test` (`126/126`); updated `SPRINT_BACKLOG.md`, `ai-usage-log.md`, `PROJECT_STATE.md` (`DEC-30`), and `LMS-005_PROGRESS.md`; ticked `T-005-6` on Trello (`T-005-4` & `T-005-5` left open) |
| 6 | Live Browser Test & Badge Fix | `1433e8f` | Executed 4 live browser verification scenarios (`T-005-5`), caught `th:if` + `th:replace` precedence bug on `REFERENCE ONLY` badge, wrapped badges in `<th:block th:if="${book.referenceOnly}">` in `catalog/detail.html` and `admin/copy-management.html`, added regression test; `.\mvnw.cmd test` green (`Tests run: 127, Failures: 0, Errors: 0, Skipped: 0`) |
| 7 | Closure & Merge | pending | Recorded `T-005-4`/`T-005-5` approval (`Reviewed by Ibrahim Temur & Omer Faruk Kus`), marked `LMS-005` `Done` (`2.0 h` actual vs `7.5 h` planned), ticked `T-005-4` & `T-005-5` and moved Trello card to `Done` with actual hours comment, merged into `develop`, verified `.\mvnw.cmd -q test` (`127/127`) and cleaned local `data/db/` |
