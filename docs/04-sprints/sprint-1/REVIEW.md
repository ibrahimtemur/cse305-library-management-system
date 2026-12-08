<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Independent read-only QA, architecture, security, UI/offline, and process audit report for the Sprint 1 increment (HW03 Option B).
-->
# Sprint 1 Independent Code, Security & Process Review — CSE305 Library Management System

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW03 — Option B: Agile Process (Sprint #1)**
- **Audit Date:** `2026-12-08`
- **Auditor (Active Student & Hat):** Omer Faruk Kuş (`231805026` — Scrum Master / Independent QA & Security Reviewer)
- **Audit Scope:** Read-only audit of the complete Sprint 1 increment integrated on `develop` (`LMS-001`..`LMS-005` and `LMS-008`, diff range `hw02-final..develop` @ `82dff15`: `73` commits, `182` changed files [`173` added, `9` modified], `74` main Java classes, `31` test Java classes, `13` Thymeleaf templates, `1` offline CSS stylesheet)
- **Review Branch:** `docs/sprint-1-review` (branched from `develop`; zero production or test code files modified)
- **Models Used:** `Claude Sonnet 5.5 Medium` (audit planning) + `Gemini 4 Carbon High` (read-only execution & verification)

---

## 1. Executive Summary & Category Pass/Fail Matrix

The Sprint 1 increment on `develop` delivers all `6` committed Must user stories (`26` story points, `7.5 h` actual human effort vs. `28.5 h` planned) with `127/127` passing JUnit 5 tests, `80/80` passing Python Seed v2 validation tests, `OVERALL: PASS` on `validate_backlog.py`, strict 5-tier layer separation, zero external CDN dependencies (`NFR-004`), and `100%` mandatory 3-line CSE305 header compliance across all `267` tracked repository files (`data/seed/*.json` and third-party Maven Wrapper bootstrap files exempt per `AGENTS.md` §2).

The independent audit identified **`0` Critical**, **`0` High**, **`2` Medium**, **`4` Low**, and **`2` Info** items. Neither `Medium` item blocks the Sprint 1 demo happy path, but both are recommended as quick pre-HW03-closure / pre-Sprint-2 hardening fixes.

| # | Audit Category | Verdict | Findings Summary |
|---|---|---|---|
| 1 | **Definition of Done (`SPRINT_PLAN.md` §7) & Acceptance Criteria (`LMS-001..005`, `LMS-008`)** | **PASS** *(with minor domain guard note)* | All `21` story acceptance criteria across `LMS-001`..`LMS-005` & `LMS-008` verified by automated tests (`127` JUnit 5, `80` Python); `REV-S1-001` (`Medium`) notes manual `LOST` copy status transitions vs. `BR-017`, and `REV-S1-008` (`Info`) lists remaining HW03 sprint-closure ceremony artifacts (`RETROSPECTIVE.md`, Trello end snapshots). |
| 2 | **Architecture & Design Patterns** | **PASS** | Clean `Thymeleaf -> Controller -> Service -> Repository -> H2` layering with `spring.jpa.open-in-view=false`; batch author/copy-count queries prevent `N+1`; stateless GoF `BookCopyState` pattern covers all `25` transitions; frozen HW01 conceptual schema (`7` entities, `6` enums / `18` values) preserved intact without password columns or redundant FKs. |
| 3 | **Security & Data Privacy** | **PASS** *(with defensive hardening notes)* | BCrypt (`$2a$10$...`) enforced in technical `account_credentials` table (`63` rows, plaintext rejected); CSRF active on all `7` POST forms; RBAC & `BR-011` `SUSPENDED` guard enforced; `0` `th:utext` XSS sinks; `0` string-concatenated SQL/JPQL queries (`LIKE` wildcards escaped); H2 console restricted to `ROLE_LIBRARIAN`; `0` secrets or real PII; `git ls-files data/db` empty. See `REV-S1-002` (`Medium` per-item length validation) and `REV-S1-003` (`Low` `MemberCirculationGuard` fail-closed & live-session suspension note). |
| 4 | **UI & Offline Compliance (`NFR-004` & `UI_GUIDE.md`)** | **PASS** *(with responsive note)* | `0` external CDN/font/script URLs in `templates/**` and `static/**`; `0` same-tag `th:if` + `th:replace` precedence bugs (`<th:block th:if="...">` wrapper verified by regression tests); tokens and badges match `UI_GUIDE.md` §4. See `REV-S1-004` (`Low` `< 1024px` sidebar drawer toggle & Sprint 2 placeholder links), `REV-S1-005` (`Low` hyphenated ISBN search), and `REV-S1-007` (`Info` custom `error.html`). |
| 5 | **Process, Authorship & Repository Hygiene** | **PASS** *(with minor doc sync)* | `0` missing CSE305 3-line headers across `160` non-binary/non-JSON changed files (`267` tracked total); strict TDD commit order (`test:` before `feat:`) and accurate per-student `--local` Git authorship; `ai-usage-log.md` contains no unconfirmed human review claims. See `REV-S1-006` (`Low` stale pre-coding text in `SPRINT_BACKLOG.md` line 34 & `UI_GUIDE.md` line 12). |

**Overall Sprint 1 Audit Verdict:** **PASS WITH MINOR FINDINGS (`0` Critical, `0` High, `2` Medium, `4` Low, `2` Info)**

---

## 2. Automated Verification Command Outputs

All verification suites were executed offline on `docs/sprint-1-review` (commit `82dff15` from `develop`) on `2026-12-08`:

| Verification Check | Command Executed | Exact Recorded Result | Verdict |
|---|---|---|---|
| **Maven JUnit 5 Suite** (`31` test classes) | `.\mvnw.cmd test` | `Tests run: 127, Failures: 0, Errors: 0, Skipped: 0` — `BUILD SUCCESS` (`30.047 s`) | **PASS** |
| **Python Seed v2 Validation Suite** | `python -m unittest discover -s tools/data/tests` | `Ran 80 tests in 0.595s` — `OK` | **PASS** |
| **Backlog, Capacity, Dependency & Seed Cross-Check** | `python tools/agile/validate_backlog.py` | `Totals (21 stories): 88 pts, 90.0 human h (173.0 classic h)` · `Mismatches: none` · `OVERALL: PASS` (`exit 0`) | **PASS** |
| **Untracked Runtime H2 Database Guard** | `git ls-files data/db` | `0` tracked files (empty output) | **PASS** |
| **Mandatory CSE305 3-Line Header Scan** | Repository-wide + `hw02-final..develop` scan | `160/160` changed text files (`267` tracked files repo-wide, JSON & `mvnw*` exempt): `0` missing headers | **PASS** |
| **Offline Asset / External CDN Scan (`NFR-004`)** | Regex scan over `src/main/resources/{templates,static}/**` | `0` external `http://` / `https://` / `@import` URLs (only XML namespace `xmlns:th` declarations) | **PASS** |
| **Thymeleaf Security & Precedence Scan** | Tag & attribute scan over `src/main/resources/templates/**` | `0` `th:utext` / `[(...)]` sinks; `0` same-tag `th:if` + `th:replace` tags; `7/7` POST forms use `th:action` (`_csrf` injected) | **PASS** |

---

## 3. Structured Findings Table (`Critical` / `High` / `Medium` / `Low` / `Info`)

| ID | Severity | Category | File & Line(s) | Problem Description | Suggested Fix |
|---|---|---|---|---|---|
| `REV-S1-001` | **Medium** | Domain Invariant / Copy Lifecycle (`BR-017`, `BR-015`) | `src/main/java/edu/adu/lms/admin/CopyLifecycleService.java:32-33, 79-97, 99-110`<br>`src/main/resources/templates/admin/copy-management.html:125-138` | `MANUAL_LOCKED_STATUSES` locks only `LOANED` and `RESERVED` copies, allowing manual UI/HTTP transitions `LOST -> AVAILABLE` and `AVAILABLE/MAINTENANCE -> LOST`. Under `BR-017`, `LOST` copies correspond to closed `LOST` loans (`5` seeded copies in Seed v2). Manually transitioning a seeded `LOST` copy back to `AVAILABLE` leaves its closed `LOST` `Loan` (and future Sprint 3 `LostCompensation` per `DEC-31`) attached to an `AVAILABLE` circulating copy; manually marking an `AVAILABLE` copy `LOST` creates a `LOST` copy with no `LOST` loan. | Inject `LoanRepository` into `CopyLifecycleService` and reject manual `LOST -> AVAILABLE` when `loanRepository.findByBookCopyBarcodeAndStatus(barcode, LoanStatus.LOST).isPresent()` (or include `BookCopyStatus.LOST` in `MANUAL_LOCKED_STATUSES` if shelf-inventory loss without a borrower is outside `BR-017`, delegating `LOST` transitions to `LMS-016`). |
| `REV-S1-002` | **Medium** | Input Validation / Error Handling (`LMS-005`) | `src/main/java/edu/adu/lms/admin/BookForm.java:28-29, 42, 68-86`<br>`src/main/java/edu/adu/lms/admin/BookAdminService.java:52-53, 82, 86, 137-142`<br>`src/main/java/edu/adu/lms/web/BookAdminController.java:90-107, 134-149, 256-263`<br>`src/main/resources/templates/admin/book-form.html:155-161` | `Book.authors` (`book_authors.author`) and `Book.subjects` (`book_subjects.subject`) enforce `@Column(nullable = false, length = 128)` in H2 (`Book.java:44, 59`). While `BookForm` puts `@Size` on `title`, `subtitle`, `publisher`, `category`, and `openLibraryWorkKey`, neither `BookForm` nor `BookAdminController`/`BookAdminService` validates per-author length (`<= 128`), per-subject length (`<= 128`), or maximum subject count, and `book-form.html` lacks a `th:errors="*{subjectsText}"` element. Submitting a `> 128`-char author or subject throws an uncaught `DataIntegrityViolationException` (HTTP `500`) instead of re-rendering the form with validation feedback. | Validate in `BookAdminController` and `BookAdminService` that each parsed author and subject has length `<= 128` (and cap subjects, e.g., `<= 10`), bind violations via `bindingResult.rejectValue("authorsText", ...)` / `bindingResult.rejectValue("subjectsText", ...)`, and render `th:errors="*{subjectsText}"` in `admin/book-form.html`. |
| `REV-S1-003` | **Low** | Security / Session Freshness (`BR-011`, `LMS-003`, `LMS-006`) | `src/main/java/edu/adu/lms/security/MemberCirculationGuard.java:44-49` | (1) Line `48` defaults to `new AuthorizationDecision(true)` (fail-open) if an authenticated `ROLE_MEMBER` principal is not an `LmsUserPrincipal`. (2) `lmsPrincipal.isSuspended()` checks the `MemberStatus` snapshot loaded at login; once Sprint 2 (`LMS-006`) enables live member suspension, an already-authenticated member session would retain `ACTIVE` until re-login. | Return `new AuthorizationDecision(false)` (fail-closed) when `principal` is not `LmsUserPrincipal`, and in Sprint 2 (`LMS-006`/`LMS-007`) verify live `Member.status` via `MemberRepository` (or expire the suspended member's sessions). |
| `REV-S1-004` | **Low** | UI & Responsive Layout (`UI_GUIDE.md` §5) | `src/main/resources/static/css/lms.css:198-201`<br>`src/main/resources/templates/fragments/navbar.html:21-28`<br>`src/main/resources/templates/fragments/sidebar.html:18-26` | `lms.css` hides `.sidebar` (`display: none`) below `1024px`, whereas `UI_GUIDE.md` §5 specifies a slide-over drawer triggered by a top-bar hamburger toggle. While Sprint 1 librarian workflows remain reachable via `Catalog` in `navbar.html`, Sprint 2 desk links (`/admin/members`, `/desk/checkout`, `/desk/return`, `/desk/fines`) exist only in `sidebar.html` (and currently lead to HTTP `404` if clicked in Sprint 1). | Add a lightweight offline CSS/JS mobile sidebar toggle in `navbar.html` for `ROLE_LIBRARIAN` before Sprint 2 desk views ship, and either mark unimplemented Sprint 2 sidebar links as disabled/upcoming for the HW03 demo or provide a styled `404` page. |
| `REV-S1-005` | **Low** | Catalog Usability (`LMS-004` vs. `LMS-005`) | `src/main/java/edu/adu/lms/catalog/BookSpecifications.java:47-66`<br>`src/main/java/edu/adu/lms/admin/Isbn13Validator.java:13-18` | `Isbn13Validator` accepts hyphenated ISBN-13 input (`978-0-8247-2287-6`) and persists normalized 13-digit values, whereas `BookSpecifications.matchesText` compares `books.isbn13` only against the raw query string, returning zero matches when a user pastes a hyphenated ISBN-13 into `/catalog?q=...`. | When `rawQuery` stripped of hyphens/spaces contains `>= 4` digits (and only digits), add an `OR cb.like(root.get("isbn13"), "%" + digitsOnly + "%")` clause in `BookSpecifications.matchesText`. |
| `REV-S1-006` | **Low** | Documentation Sync & Markdown Formatting | `docs/04-sprints/sprint-1/SPRINT_BACKLOG.md:34`<br>`docs/03-design/ui/UI_GUIDE.md:12`<br>`docs/process/PROJECT_STATE.md:67, 72-73`<br>`docs/process/ai-usage-log.md:48` | `SPRINT_BACKLOG.md:34` still states *"All 6 Sprint 1 Must stories ... start Sprint 1 in To Do ... LMS-008 is not yet completed ... No application code has been written yet"* right above the completed table (`6/6 Done`). `UI_GUIDE.md:12` retains `(no application code written yet)`. `ai-usage-log.md:48` had a blank line splitting the GFM table before `LMS-005`/`LMS-008` *(fixed in this branch's log update along with `PROJECT_STATE.md` §2)*. | Update `SPRINT_BACKLOG.md:34` and `UI_GUIDE.md:12` during the HW03 closure pass so all submitted documents reflect completed Sprint 1 status consistently. |
| `REV-S1-007` | **Info** | Error UX Polish | `src/main/resources/templates/`<br>`src/main/java/edu/adu/lms/web/BookAdminController.java:198, 217` | `404` (`BookNotFoundException`, `CopyNotFoundException`, unknown routes), `403` (RBAC denial), and `400` (crafted invalid `BookCopyStatus` enum parameter) responses render Spring Boot's default Whitelabel Error Page rather than the ADU LMS shell. | Add an offline `templates/error.html` (or `error/403.html` and `error/404.html`) using `layout/base.html` and `lms.css` with a safe return link to `/catalog` or `/login`. |
| `REV-S1-008` | **Info** | Sprint 1 Closure & HW03 Option B Packaging Checklist | `docs/04-sprints/sprint-1/` (`RETROSPECTIVE.md`, `images/trello-*.png`) | Per `SPRINT_PLAN.md` §7 DoD and `SPRINT_BACKLOG.md` §6–§7, `RETROSPECTIVE.md`, Trello board snapshots (`trello-start.png`, `trello-mid.png`, `trello-end.png` + `Dec 9–10` Free-plan public visibility check), and `tools/package.ps1 03` (`cse305_hw03_231805033_231805026.zip` + dual individual ADUZEM uploads) remain to be completed on `2026-12-14`–`15`. | Complete `RETROSPECTIVE.md`, capture Trello snapshots, resolve selected pre-closure fixes (`REV-S1-001`, `REV-S1-002`, `REV-S1-006`), package `03`, and upload individually from both team members' ADUZEM accounts. |

---

## 4. Detailed Audit Evidence by Category

### 4.1 Definition of Done & Story Acceptance Criteria (`LMS-001`..`LMS-005` + `LMS-008`)

| Story | Pts | Planned / Actual h | Acceptance Criteria Verification | Automated Test Evidence | Status |
|---|---:|---:|---|---|---|
| **`LMS-001`** Domain model & persistence skeleton | `3` | `3.5 h` / `1.0 h` | **AC-1:** All `7` domain tables (`books`, `book_copies`, `members`, `librarians`, `loans`, `fines`, `reservations`) + `book_authors`/`book_subjects` generated on H2 with `6` enums (`18` values).<br>**AC-2:** Second `ACTIVE` loan for same `copyBarcode` rejected via `loans.active_copy_barcode` unique column.<br>**AC-3:** Persistence suite runs 100% offline. | `EnumValuesTest`, `SchemaGenerationTest`, `EntityMappingTest`, `AssociationTest`, `ConstraintTest`, `SingleActiveLoanInvariantTest`, `RepositoryQueryTest` (`25` tests + `LibraryManagementApplicationTests`) | **PASS** |
| **`LMS-002`** Seed loader with date shifting | `5` | `5.0 h` / `1.0 h` | **AC-1:** Exact Seed v2 counts loaded & verified against JSON (`782` books [`779`/`3`], `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines [`26` `UNPAID` = `187.50 TRY`], `22` reservations).<br>**AC-2:** Uniform `LocalDate.now(clock) - 2026-10-22` shift across operational dates; `firstPublishYear` untouched.<br>**AC-3:** Idempotent skip when any of the 7 tables is non-empty.<br>**AC-4:** `LOST` loans retain `returnDate = null` with shifted `lostReportedOn`. | `SeedDateShifterTest`, `SeedDataLoaderCountsTest`, `SeedDataLoaderDateShiftTest`, `SeedDataLoaderLostLoanTest`, `SeedDataLoaderIdempotencyTest`, `SeedDataLoaderIntegrityTest`, `SeedDataLoaderGuardTest` (`15` tests) | **PASS** |
| **`LMS-003`** Login/logout, BCrypt & RBAC | `5` | `5.0 h` / `1.5 h` | **AC-a:** `63` BCrypt credentials seeded at startup (`OPEN-05`, zero passwords in `data/seed/`); role home redirects (`/admin/dashboard`, `/me/account`).<br>**AC-b:** Wrong user/password rejected via `/login?error` with generic message and no session.<br>**AC-c:** CSRF-protected `POST /logout` invalidates session and redirects protected routes to `/login`.<br>**AC-d:** `ROLE_MEMBER` receives `403` on `/admin/**` & `/desk/**`; `ROLE_GUEST` redirects to `/login`.<br>**AC-e:** `SUSPENDED` member (`SYN-STU-0018`) logs in, views `BR-011` alert, and receives `403` on borrow/renew/reserve endpoints. | `DemoCredentialSeederTest`, `AuthenticationFlowIntegrationTest`, `RbacAccessControlIntegrationTest`, `SuspendedMemberAuthIntegrationTest` (`14` tests) | **PASS** |
| **`LMS-004`** Catalog search & book detail | `3` | `3.5 h` / `1.0 h` | **AC-a:** Partial case-insensitive search across `title`, `authors` (`EXISTS` subquery), and `isbn13` with category & availability filters (`ALL`, `AVAILABLE_ONLY`, `REFERENCE_ONLY`) and server pagination.<br>**AC-b:** Book detail displays full bibliographic metadata and all `5` `BookCopyStatus` states.<br>**AC-c:** All `3` `referenceOnly` titles render `"REFERENCE ONLY - NOT FOR LOAN"` (`BR-014`).<br>**AC-d:** Unmatched queries render empty-state guidance. | `BookSpecificationsTest`, `CatalogServiceTest`, `CatalogControllerSearchTest`, `CatalogControllerDetailTest`, `CatalogAccessControlTest` (`19` tests) | **PASS** |
| **`LMS-005`** Book CRUD, copy registration & copy lifecycle | `8` | `7.5 h` / `2.0 h` | **AC-a:** Checksum-validated unique `isbn13` required on create, immutable on edit, `referenceOnly` persisted, invalid/duplicate `isbn13` rejected.<br>**AC-b:** Safe physical delete guard (`DEC-30`) blocks deleting books with active/historical loans, reservations, or copies.<br>**AC-c:** Unique `LMS-COPY-\d{4,8}` barcode registration defaults to `AVAILABLE`, rejects duplicates.<br>**AC-d:** GoF `BookCopyState` enforces `5x5` transition matrix (`LOANED -> MAINTENANCE` rejected with clear message) + manual endpoint guard blocks `LOANED`/`RESERVED` *(see `REV-S1-001` for `LOST`)*.<br>**AC-e:** Copy totals and status counts stay synchronized. | `BookCopyStateTest` (`27` parameterized/unit tests), `Isbn13ValidatorTest`, `BookAdminServiceTest`, `CopyLifecycleServiceTest`, `BookAdminControllerTest`, `BookAdminSecurityTest`, `CatalogLibrarianLinksTest` (`53` tests) | **PASS** *(see `REV-S1-001`, `REV-S1-002`)* |
| **`LMS-008`** Design spike: compensation & reservation states | `2` | `4.0 h` / `1.0 h` | **AC-1:** `DEC-31` & `SPIKE_LMS-008.md` §2 specify `LostCompensation` (`lost_compensations`) + `CompensationStatus` (`UNPAID`/`PAID`/`WAIVED`) delegating `2.00 * appraisedValue` to `Loan` while preserving `Fine` (`BR-010`).<br>**AC-2:** Mermaid `stateDiagram-v2` & `erDiagram` specify `WAITING -> READY -> FULFILLED` / `CANCELLED` / `EXPIRED`, `open_member_book_key` H2 guard, `Notification` entity (`CON-004`), and Sprint 3 `EnumValuesTest` (`18 -> 21`) impact.<br>**AC-3:** Sprint 3 estimate calibration for `LMS-016` (`5.5 h`, unchanged) & `LMS-017` (`8.5 h`, `+0.5 h` absorbed) recorded in `SPRINT_BACKLOG.md`. | `python tools/agile/validate_backlog.py` (`OVERALL: PASS`); zero mutations to frozen `src/`, `pom.xml`, `data/seed/`, `docs/01-proposal/`, or `docs/02-inception/`. | **PASS** |

- **Velocity & `RISK-H01` Trigger Evaluation (`SPRINT_PLAN.md` §3):** Actual Sprint 1 human effort is `7.5 h` across `26` story points (`52.0` classic hours), yielding `actual human hours / classic effort = 7.5 / 52.0 = 0.144` (well below the `0.45` re-plan trigger threshold). No scope reduction is needed entering Sprint 2.

---

### 4.2 Architecture & Design Patterns

1. **Strict Layered Architecture & OSIV Off:**
   - `spring.jpa.open-in-view=false` is enforced in both `src/main/resources/application.properties` (line `15`) and `src/test/resources/application.properties` (line `10`), preventing lazy-loading leaks into Thymeleaf templates.
   - Controllers (`AuthController`, `RoleLandingController`, `CatalogController`, `BookAdminController`) never inject JPA `*Repository` interfaces directly; all persistence flows through `@Transactional` services (`CatalogService`, `BookAdminService`, `CopyLifecycleService`, `SeedDataLoader`, `DemoCredentialSeeder`, `LmsUserDetailsService`).
   - `CatalogService.search` batches `@ElementCollection` author loading (`BookRepository.findAllByIdInWithAuthors`) and grouped copy-status aggregation (`BookCopyRepository.countCopiesByBookIdsAndStatus`) in `3` bounded queries per page, avoiding `N+1` queries across the `782`-book catalog.
2. **GoF State Pattern (`edu.adu.lms.domain.state`):**
   - `BookCopyState` is cleanly implemented via five immutable stateless singletons (`AvailableState`, `LoanedState`, `ReservedState`, `MaintenanceState`, `LostState`) registered in `BookCopyStates` (`EnumMap<BookCopyStatus, BookCopyState>`) and delegated from `BookCopy.transitionTo(targetStatus)`.
   - Keeping state objects stateless avoids polluting the frozen HW01 `book_copies` table while encapsulating state-specific legal targets (`LMS-005` AC-d, `DEC-30`).
3. **Frozen HW01 Conceptual Domain Model Integrity:**
   - Verified via `SchemaGenerationTest` and `DemoCredentialSeederTest`: `Librarian` (`librarians`) and `Member` (`members`) have **zero** `password` or `password_hash` columns; `Fine` (`fines`) has **zero** `member_id` column (navigating `Fine -> Loan -> Member` per HW01 §3.5 and validating `FineSeedDto.memberId` at load time); `Loan.getCompensationAmount()` is `@Transient` (`2.00 * appraisedValue`, `HALF_UP`, scale `2`).
   - All `7` entities implement natural-key `equals` and constant per-class `hashCode` (`getClass().hashCode()`), following Vlad Mihalcea / Hibernate best practices for mutable JPA entities.

---

### 4.3 Security & Data Privacy

1. **BCrypt Hashing (`OPEN-05`, `NFR-008`):**
   - `SecurityConfig` registers `BCryptPasswordEncoder` (strength `10`, `$2a$10$...`).
   - `AccountCredential.setPasswordHash` enforces `^\$2[aby]\$\d{2}\$.{53}$` at the entity boundary, throwing `IllegalArgumentException` if any caller attempts to store a plaintext password.
2. **CSRF Protection:**
   - Enabled across all application routes (`SecurityConfig.java:37-42`); `/h2-console/**` is exempted **only** when `spring.h2.console.enabled=true`.
   - Every state-changing `<form method="post">` across all `13` templates (`auth/login.html`, `fragments/sidebar.html`, `fragments/navbar.html`, `catalog/detail.html`, `admin/book-form.html`, and both forms in `admin/copy-management.html` = `7/7` POST forms) uses `th:action="@{...}"`, guaranteeing automatic hidden `_csrf` token injection. Verified via `AuthenticationFlowIntegrationTest` and `BookAdminControllerTest.missingCsrfIsRejected` (`403 Forbidden`).
3. **RBAC Matrix (`BR-001`) & `SUSPENDED` Member Guard (`BR-011`):**
   - `/login`, `/css/**`, `/js/**`, `/images/**`, `/favicon.ico`, `/error`: public (`permitAll`).
   - `/h2-console/**`: `hasRole("LIBRARIAN")` (only registered when `spring.h2.console.enabled=true`, plus `sameOrigin` frame options).
   - `/admin/**`, `/desk/**`: `hasRole("LIBRARIAN")` (`ROLE_MEMBER` -> `403`, `ROLE_GUEST` -> `302 /login`).
   - `/me/loans/**`, `/me/reservations/**`: `MemberCirculationGuard.activeMemberAuthorizationManager()` (`ACTIVE` `ROLE_MEMBER` allowed; `SUSPENDED` `ROLE_MEMBER` -> `403` per `BR-011`).
   - `/me/**`: `hasRole("MEMBER")`.
   - `/catalog/**`: `hasAnyRole("LIBRARIAN", "MEMBER")`.
   - `anyRequest().authenticated()` serves as a deny-by-default catch-all.
4. **XSS & Injection Safety:**
   - **XSS:** Zero occurrences of `th:utext` or unescaped `[(...)]` inline expressions exist anywhere in `src/main/resources/templates/**`. Inline `onclick` handlers in `auth/login.html` use static string literals only (zero user-controlled values interpolated into JavaScript contexts).
   - **SQL / JPQL Injection:** Zero `createNativeQuery`, `JdbcTemplate` (in main source), or string-concatenated JPQL queries exist. All `3` `@Query` methods use named `:ids`/`:bookIds` parameters, and `BookSpecifications.escapeLike` escapes `\`, `%`, and `_` with explicit `LIKE_ESCAPE_CHAR = '\\'`.
5. **Secrets, Synthetic PII & Untracked DB Files:**
   - `data/seed/members.json` (`60` records) and `data/seed/librarians.json` (`3` records) contain `0` credential fields and `100%` `@synthetic.lms.local` addresses (`BR-018`).
   - Demo passwords in `DemoAuthProperties` (`StaffPass2025!`, `StudentPass2025!`, `FacultyPass2025!`, `AdminStaffPass2025!`) are explicitly documented synthetic local-demo defaults (`ASSUMPTION-16`, `data/README.md` §9), never real credentials.
   - `git ls-files data/db` is empty, and `.gitignore` + `tools/package.{ps1,py}` exclude `data/db/`, `data/raw/`, and `target/`.

---

### 4.4 UI & Offline Compliance (`NFR-004` & `UI_GUIDE.md`)

1. **100% Offline Asset Delivery (`NFR-004`):**
   - `templates/**` and `static/css/lms.css` make zero network calls to `cdn.tailwindcss.com`, `fonts.googleapis.com`, `fonts.gstatic.com`, or Material Symbols CDNs. Icons in `auth/login.html` are inline `<svg>` elements, and typography falls back cleanly through `'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif` with `tabular-nums` monospace identifiers (`.mono`).
2. **Thymeleaf `th:if` + `th:replace` Precedence Discipline:**
   - Because Thymeleaf evaluates `th:insert`/`th:replace` at higher precedence than `th:if` on the same element, placing both on one tag renders the fragment unconditionally. Our automated multi-line tag scanner confirmed **`0` occurrences** of `th:if`/`th:unless` combined with `th:replace`/`th:insert` on the same tag across all `13` templates (`layout/base.html:16-18`, `catalog/detail.html:35-37`, and `admin/copy-management.html:30-32` all wrap conditional fragments in `<th:block th:if="...">`, guarded by `CatalogAccessControlTest` and `BookAdminControllerTest.referenceOnlyBadgeHiddenForCirculatingBooksAcrossViews`).
3. **Alignment with `UI_GUIDE.md`:**
   - Color tokens (`#1E3A5F` Deep Blue, `#0F766E` Teal, `#F8FAFC` page canvas, `#FFFFFF` cards) and the 5-family semantic badge matrix (`badge-success`, `badge-warning`, `badge-danger`, `badge-info`, `badge-neutral` in `fragments/status-badge.html`) match `UI_GUIDE.md` §4.1–§4.2.
   - Schema-preserving deviations from the Stitch prototypes (physical safe delete instead of unmodeled `archived` column, omission of unmodeled `shelfLocation`, omission of out-of-scope copy deletion) are transparently documented in `DEC-30` and `LMS-005_PROGRESS.md`.

---

### 4.5 Process, Authorship & Hygiene

- **Mandatory File Headers (`AGENTS.md` §2):** `160/160` non-binary, non-JSON files created or modified since `hw02-final` (`267` tracked files across the entire repository) carry the exact 3-line CSE305 authorship header (`Ibrahim Temur, Omer Faruk Kuş` / `231805033, 231805026` / `General Comments`).
- **Git Branching, TDD & Shared-Computer Attribution (`AGENTS.md` §3–§5):** All `6` Sprint 1 stories were developed on dedicated `feature/lms-00x-*` branches from `develop` with failing TDD test commits preceding implementation commits (`b135b43 -> 68e5fb9/0b6a308/7882913`, `aa52ae1 -> f1a7260`, `083eac0 -> e513f64/d1873aa`, `08779de -> 85593c0/0b53998`, `72330a3 -> ca6c4a4/744fd76`), authored under the exact story owner's repository-local Git identity (`Ibrahim Temur` for `LMS-001`, `LMS-003`, `LMS-005`; `Omer Faruk Kuş` for `LMS-002`, `LMS-004`, `LMS-008`).
- **AI Transparency (`AGENTS.md` §7):** Every Sprint 1 task is logged in `docs/process/ai-usage-log.md` with exact Antigravity model selector names, commit hashes, and peer-review sign-offs matching explicit review commits (`1e73832`, `a87aec9`, `d1bcfda`, `837c162`, `dbcd436`, `3fc42d9`).

---

## 5. Recommended Pre-HW03 Closure Action Plan

Before packaging `cse305_hw03_231805033_231805026.zip` (`2026-12-14`–`15`), the team should consider a short follow-up fix branch (`fix/sprint-1-review-findings` from `develop`) addressing:
1. **`REV-S1-001` (`Medium`):** Guard `LOST` copy transitions in `CopyLifecycleService.changeStatusManually` against closed `LOST` loans (`BR-017`).
2. **`REV-S1-002` (`Medium`):** Enforce `<= 128`-character per-author and per-subject validation in `BookAdminController`/`BookAdminService` and display `th:errors="*{subjectsText}"` on `admin/book-form.html`.
3. **`REV-S1-003` & `REV-S1-005` (`Low`, optional quick wins):** Fail closed in `MemberCirculationGuard` when `principal` is not `LmsUserPrincipal`, and support hyphenated ISBN-13 queries in `BookSpecifications.matchesText`.
4. **`REV-S1-006` & `REV-S1-008` (`Low` / `Info`, HW03 closure):** Remove stale `"no application code written yet"` sentences in `SPRINT_BACKLOG.md:34` and `UI_GUIDE.md:12`, author `docs/04-sprints/sprint-1/RETROSPECTIVE.md`, and embed Trello Sprint 1 progression screenshots (`trello-start.png`, `trello-mid.png`, `trello-end.png`).

---

## 6. Resolution Status (`fix/sprint-1-review-findings`)

- **Resolution Date:** `2026-12-08`
- **Active Developer:** Ibrahim Temur (`231805033` — Product Owner & Developer / QA); closure verified by Omer Faruk Kuş (`231805026` — Scrum Master / Release Manager)
- **Fix Branch:** `fix/sprint-1-review-findings` (merged into `develop` at `550ace8`; Sprint 1 closure completed on `docs/sprint-1-closure`)
- **Post-Fix Verification:** `.\mvnw.cmd test` -> `Tests run: 132, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`); `python -m unittest discover -s tools/data/tests` -> `Ran 80 tests in 0.401s` (`OK`); `python tools/agile/validate_backlog.py` -> `OVERALL: PASS`; `git ls-files data/db` -> empty (`0` tracked files).

| ID | Severity | Status | Evidence & Resolution Notes |
|---|---|---|---|
| `REV-S1-001` | **Medium** | **Resolved** | Fixed in `6113e2c` (TDD Red test in `b2bd928`). Added `LoanRepository.existsByBookCopyBarcodeAndStatus(String, LoanStatus)` and guarded `CopyLifecycleService.changeStatusManually` plus `BookAdminController`/`admin/copy-management.html` (`manualTargetsByBarcode`, `lostLoanLockedBarcodes`) against manual `LOST -> AVAILABLE` when a closed `LOST` loan exists (`BR-017`). GoF `BookCopyState` / `LostState` rules and `CopyLifecycleService.changeStatus` remain untouched; manual `AVAILABLE`/`MAINTENANCE -> LOST` remains intentionally permitted for shelf/inventory loss per Product Owner decision. Verified by `CopyLifecycleServiceTest.revS1001RejectsManualLostToAvailableWhenClosedLostLoanExists` and `BookAdminControllerTest.revS1001CopyManagementLocksLostCopyWithClosedLostLoan`. |
| `REV-S1-002` | **Medium** | **Resolved** | Fixed in `a3a4e0e` (TDD Red test in `b2bd928`). Added `BookForm.MAX_AUTHOR_LENGTH` / `MAX_SUBJECT_LENGTH` (`128`), `BookAdminService` per-item length validation on create and update, `BookAdminController.validateAuthorAndSubjectFields` field errors, and `<div class="field-error" th:errors="*{subjectsText}">` in `admin/book-form.html`. Subject count cap intentionally omitted per Product Owner decision. Verified by `BookAdminServiceTest.revS1002RejectsAuthorOrSubjectExceeding128CharactersOnCreateAndUpdate` and `BookAdminControllerTest.revS1002OversizedAuthorOrSubjectReturnsFormValidationErrors`. |
| `REV-S1-003` | **Low** | **Deferred to Sprint 2** | Tracked for Sprint 2 (`LMS-006` / `LMS-007`) alongside live member suspension checks and session invalidation. |
| `REV-S1-004` | **Low** | **Deferred to Sprint 2** | Tracked for Sprint 2 (`UI_GUIDE.md` §5 mobile sidebar drawer toggle and Sprint 2 circulation desk routes). |
| `REV-S1-005` | **Low** | **Resolved** | Fixed in `c65423b` (TDD Red test in `b2bd928`). Updated `BookSpecifications.matchesText` with `extractIsbnDigits` to match hyphenated and space-separated ISBN-13 queries (`>= 4` digits) while preserving `LIKE` wildcard escaping. Verified by `BookSpecificationsTest.revS1005MatchesHyphenatedAndSpacedIsbnQueries`. |
| `REV-S1-006` | **Low** | **Resolved** | Fixed in the documentation closure commit on `fix/sprint-1-review-findings`. Updated `docs/04-sprints/sprint-1/SPRINT_BACKLOG.md` (§2) and `docs/03-design/ui/UI_GUIDE.md` (status header) to reflect completed Sprint 1 implementation status; `validate_backlog.py` re-verified (`OVERALL: PASS`). |
| `REV-S1-007` | **Info** | **Deferred to Sprint 2** | Custom offline Thymeleaf `error.html` / `403` / `404` shell templates deferred to Sprint 2 UI polish. |
| `REV-S1-008` | **Info** | **Resolved** | Sprint 1 closure artifacts completed on `docs/sprint-1-closure` (`2026-12-08`): authored [`docs/04-sprints/sprint-1/RETROSPECTIVE.md`](RETROSPECTIVE.md), archived [`docs/04-sprints/sprint-1/images/trello-end.png`](images/trello-end.png) and updated [`docs/02-inception/TRELLO_BOARD.md`](../../02-inception/TRELLO_BOARD.md) §7 + `SPRINT_BACKLOG.md`, updated root [`README.md`](../../../README.md), and verified `tools/package.ps1 03` (`cse305_hw03_231805033_231805026.zip`) ahead of `develop -> main` release approval and dual individual ADUZEM uploads (`2026-12-15` deadline). |
