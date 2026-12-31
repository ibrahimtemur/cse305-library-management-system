<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Cross-sprint defect register tracking defects discovered during Sprints 1-3, root causes, fixes, and regression test evidence.
-->
# Defect Report & Resolution Register — CSE305 Library Management System (`v1.0`)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Date:** `2027-01-01` *(updated post-`codex-review` in Step 7)*
- **Authors:** Ibrahim Temur (`231805033` — PO & QA Lead), Omer Faruk Kuş (`231805026` — SM & Release Manager)
- **Sources:** Sprint 1–3 TDD cycles, live browser smoke tests, Selenium `ST-27` console log checks, and independent read-only audits (`sprint-1/REVIEW.md`, `sprint-2/REVIEW.md`, `sprint-3/REVIEW.md`).

---

## 1. Defect Register (Sprints 1–3)

| Defect ID | Sprint | Severity | Component / File | Description & Reproduction | Root Cause | Resolution & Regression Test | Status |
|---|---|---|---|---|---|---|---|
| `DEF-S1-01` | S1 | **Medium** | `templates/layout/base.html` (`LMS-004`) | Logging in as `ROLE_MEMBER` rendered the Librarian sidebar container alongside member navigation. | Thymeleaf `th:if` + `th:replace` precedence on the same HTML element evaluates `th:replace` before `th:if`. | Wrapped `th:replace` inside `<th:block th:if="...">`. Verified in `CatalogAccessControlTest`. | **Closed** |
| `DEF-S1-02` | S1 | **Low** | `catalog/detail.html`, `admin/copy-management.html` (`LMS-005`) | `REFERENCE ONLY` badge rendered erroneously on circulating titles during live browser verification (`T-005-5`). | Same-tag `th:if` + `th:replace` Thymeleaf precedence bug. | Moved `th:if` to enclosing `<th:block>` wrapper; added regression assertion in `CatalogLibrarianLinksTest`. | **Closed** |
| `REV-S1-001` | S1 | **Medium** | `CopyLifecycleService.java`, `admin/copy-management.html` | Manual HTTP transition could move a copy with a closed `LOST` loan back to `AVAILABLE` (`BR-017`). | Copy lifecycle guard checked `LOANED`/`RESERVED` only, ignoring `LoanStatus.LOST` history. | Blocked manual `LOST -> AVAILABLE` when `existsByBookCopyBarcodeAndStatus(barcode, LOST)` (`b2bd928`/`6113e2c`/`a3a4e0e`). Verified by `CopyLifecycleServiceTest`. | **Closed** |
| `REV-S1-002` | S1 | **Medium** | `BookForm.java`, `BookAdminService.java`, `admin/book-form.html` | Submitting comma-separated authors/subjects exceeding `128` characters per element could trigger DB truncation/500 errors. | Bean Validation checked aggregate string length instead of individual parsed list entries. | Added per-entry `<= 128`-char validation with inline `th:errors` (`6113e2c`/`a3a4e0e`). Verified by `BookAdminControllerTest`. | **Closed** |
| `REV-S1-003` | S1 | **Low** | `MemberCirculationGuard.java` (`ACT-S2-01`) | Non-`LmsUserPrincipal` fallback and session-cached member status risked stale authorization after mid-session suspension. | Read login-time principal snapshot instead of live DB state. | Fail-closed `AuthorizationDecision(false)` + live `MemberRepository` lookup (`40b8c3e`/`b338a5b`). Verified by `MemberCirculationGuardLiveStatusTest`. | **Closed (S2)** |
| `REV-S1-004` | S1 | **Low** | `sidebar.js`, `lms.css` (`ACT-S2-02`) | Librarian sidebar had no `< 1024px` mobile drawer toggle. | Initial Sprint 1 layout implemented desktop shell only. | Offline accessible `< 1024px` drawer (`1d75d33`) + Sprint 2 routes wired. Verified by `MobileSidebarDrawerTest`. | **Closed (S2)** |
| `REV-S1-007` | S1 | **Info** | `templates/error.html`, `application.properties` (`ACT-S2-03`) | Missing custom styled error page (`403`/`404`/`400`) fell back to Spring Boot Whitelabel page. | Custom error template not yet scheduled in Sprint 1. | Added offline `error.html` + disabled stacktrace/message/whitelabel (`e6a0034`/`bd08c05`). Verified by `CustomErrorPageTest`. | **Closed (S2)** |
| `DEF-S2-01` | S2 | **Low** | `lms.css`, `navbar.html`, `error.html` (`LMS-013`) | `390px` mobile header spacing/wrapping issues, underline on `.btn-primary`, and bare `/error` label caught in live `/browser` smoke. | Missing narrow-viewport CSS overrides and button anchor styling. | Fixed across 4 surgical edits (`f4cd0da`); verified `0` overflow at `390×844` and `CustomErrorPageTest`. | **Closed** |
| `REV-S2-001` | S2 | **Medium** | `MemberAdminService.java`, `MemberAdminController.java`, `admin/member-form.html` | `POST /admin/members/{id}` allowed changing `memberType`, breaking immutable `SYN-(STU\|STF\|ADM)-####` prefix & quota alignment. | `update()` set `member.setMemberType(type)` without verifying immutability or prefix match. | Added `InvalidMemberTypeChangeException`, locked `<select>` in edit mode w/ hidden input (`2525b57`/`87df001`). Verified by 3 regression tests. | **Closed** |
| `REV-S2-003` | S2 | **Low** | `MemberAdminController.java` | Out-of-range `?page=5` showed inverted pagination text (`"Showing 101–100"`) and invalid enum filter returned HTTP `400`. | Direct `@RequestParam` enum binding and missing `safePage` upper-bound clamp. | Defensive string parsing + `safePage` clamping (`2525b57`/`87df001`). Verified by `MemberAdminControllerTest`. | **Closed** |
| `REV-S2-002` | S2 | **Low** | `OverdueFineService.java`, `MemberAccountService.java` (`ACT-S3-02`) | Multi-day persistent H2 runs before `/desk/fines/sync` could show different unpaid KPI semantics across `/desk/fines` and `/me/account`. | Live accrual delta mixed directly into persisted `UNPAID` total on `/desk/fines`. | Extracted shared `FineSummaryService` separating persisted `UNPAID` vs `pendingSyncDelta` across all 4 views (`17066f2`/`d9be640`, `0ce5368`). Verified by `FineSummaryServiceTest`. | **Closed (S3)** |
| `REV-S2-004` | S2 | **Low** | `OverdueFineService.java`, `CheckoutService.java` (`ACT-S3-03`) | Lazy `Book.authors` triggered `N+1` queries on fine ledger; JVM `max+1` ID scans lacked synchronization. | Missing batch `JOIN FETCH` and thread-safe generator before `RES-%04d`. | Added `BookRepository.findAllByIdInWithAuthors` batching (`d9be640`) and synchronized `NaturalIdGenerator` (`cfa95d6`). Verified by `NaturalIdGeneratorUnitTest`. | **Closed (S3)** |
| `DEF-S3-01` | S3 | **Low** | `static/images/favicon.svg`, `layout/base.html`, `auth/login.html`, `error.html` | `ST-27` caught Chrome issuing a `SEVERE` browser console error for `GET /favicon.ico` (`404 Not Found`). | No local favicon asset was linked in HTML `<head>` tags. | Added offline SVG favicon (`static/images/favicon.svg`) linked from all shells (`59d4b35`). Re-verified `ST-27` → `0` `SEVERE` console errors. | **Closed** |
| `DEF-S3-02` | S3 | **Low** | `src/test/java/edu/adu/lms/system/FunctionalFlowsSystemIT.java:95-190` | `@DisplayName` strings on `ST-03..ST-08` transpose frozen `USE_CASES.md` IDs (label `UC-02` on Book CRUD `LMS-005`, `UC-03` on Members `LMS-006`, `UC-04` on Auth `LMS-003`). | Author drafted labels from test execution order instead of frozen `USE_CASES.md`. | Correct labels in Step 7 (`fix/sprint-3-review-findings`): `ST-03/04` → `UC-03`, `ST-05/06` → `UC-04`, `ST-07/08` → `UC-02`. | **Open** *(Step 7)* |

---

## 2. Summary Metrics

| Severity | Found (S1–S3) | Closed | Open (Target Step 7) | Deferred |
|---|---:|---:|---:|---:|
| **Critical** | `0` | `0` | `0` | `0` |
| **High** | `0` | `0` | `0` | `0` |
| **Medium** | `4` | `4` | `0` | `0` |
| **Low** | `9` | `8` | `1` (`DEF-S3-02`) | `0` |
| **Info** | `1` | `1` | `0` | `0` |
| **Total** | **`14`** | **`13`** | **`1`** | **`0`** |

*(Step 7 Note: Any new `REV-S3-*` findings discovered by independent `codex-review` will be appended and closed in `fix/sprint-3-review-findings` before Step 8 packaging.)*
