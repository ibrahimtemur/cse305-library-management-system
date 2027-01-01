<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Master v1.0 Test Plan integrating the 3 official CSE305 testing.pdf references, ROI Test Pyramid (551/551 Maven + 80/80 Python), NFR measurements, and 6-column System Test table ST-01..ST-28.
-->
# Master Test Plan — CSE305 Library Management System (`v1.0` / `HW05`)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Assignment:** **HW05 — Option B: Agile Process (Transition Phase / MVP – Sprint #3)**
- **Version:** `1.0`
- **Date:** `2027-01-01`
- **Authors:** Ibrahim Temur (`231805033` — Product Owner & QA Lead), Omer Faruk Kuş (`231805026` — Scrum Master & Release Manager)
- **Target Release:** `v1.0` (`17/21` stories = `72/88 pts` delivered; `LMS-016`, `LMS-018`, `LMS-019`, `LMS-020` deferred to `v1.1` per `DEC-34`)

---

## 1. Objectives & Testing Philosophy

This test plan establishes a rigorous, reproducible, **100% offline** verification strategy for the ADU Library Management System `v1.0` MVP. It guarantees that:
1. Every confirmed ADU Library lending rule (`BR-001`..`BR-018`), boundary condition, and security invariant (`RBAC`, `CSRF`, `IDOR`, live `BR-011` suspension) is verified automatically.
2. Tests follow an **ROI-optimized Test Pyramid** (`Pure Unit > Integration > System`), providing fast developer feedback alongside real-browser end-to-end verification.
3. Both **functional correctness** (what the system does) and **non-functional quality attributes** (latency, security, offline zero-CDN compliance, responsive layout) are measured objectively.

---

## 2. Theoretical Framework & Official Course References (`testing.pdf`)

This plan aligns directly with the three official articles distributed in CSE305 `testing.pdf`:

1. **Segue Technologies — *"The Four Levels of Software Testing"***
   URL: `https://www.seguetech.com/the-four-levels-of-software-testing/`
   Defines the **four main testing levels** executed sequentially before release:
   - **Unit Testing** (smallest functions/methods/classes in isolation, typically white-box),
   - **Integration Testing** (combined modules/components to uncover interface defects),
   - **System Testing** (complete integrated application in a production-like environment against technical, functional, and business requirements), and
   - **Acceptance Testing (UAT)** (final validation confirming the software satisfies end-user/business needs and is ready for release).
   > **Key Distinction — Regression Testing:** As emphasized by Segue Technologies, **Regression Testing is NOT a fifth separate level of testing**. It is a **type of testing** performed *across any of the four main levels* after every bug fix, refactoring, or feature addition to guarantee that existing behavior remains unaffected.

2. **BrowserStack — *"Differences between Functional and Non-Functional Testing"***
   URL: `https://www.browserstack.com/guide/functional-vs-non-functional-testing`
   Categorizes verification along two complementary axes:
   - **Functional Testing Types** (*"what the system does"*): Unit, Component, Integration, System (E2E), **Regression**, Sanity, and Smoke testing — covering positive scenarios, business logic, and edge cases.
   - **Non-Functional Testing Types** (*"how well the system performs"*): **Performance** (`ST-25` / `NFR-005`), **Security** (`ST-26` / `NFR-007`), **Visual / Responsive** (`ST-27` / `NFR-004`, `1440px` & `390px`), Stress, Scalability, Load, and Offline Portability.

3. **SoftwareTestingHelp — *"Unit Testing Vs Integration Testing Vs Functional Testing"***
   URL: `https://www.softwaretestinghelp.com/the-difference-between-unit-integration-and-functional-testing/`
   Establishes the **ROI Test Pyramid** principle: to maximize return on investment (ROI), minimize execution time, and reduce maintenance cost, the test suite must contain **as many fast isolated Unit tests as possible, fewer Integration tests, and the fewest expensive System/Functional E2E tests**. It also contrasts:
   - **White-Box vs. Black-Box Techniques:** White-box unit tests validate internal branches/boundaries with mocked collaborators; black-box functional/system tests validate user-visible behavior against requirements (`UC-01`..`UC-11`, `BR-001`..`BR-018`).
   - **Integration Strategies:** *Big Bang*, *Top-Down* (using Stubs), and *Bottom-Up* (using Drivers). Our Spring Boot codebase uses a **Bottom-Up / incremental slice strategy**: pure domain/policy units are verified first, then JPA repository + service slices against in-memory H2, then MockMvc web/security slices, and finally full-stack embedded-Tomcat Selenium system tests.

---

## 3. Mapping the Four Levels & ROI Test Pyramid to This Repository

Baseline verified on `fix/hw05-submission-audit` after adding `LmsUserDetailsServiceUnitTest` (`11` pure Mockito executions including `4` parameterized blank/null invocations): **90 Surefire classes** (`32` unit + `58` integration) and **92 Maven test classes** including `2` Failsafe classes (`97` total test/helper Java files). Exact counts: **`280` pure unit + `243` integration = `523` Surefire + `28` Selenium/NFR Failsafe = `551/551` automated Maven tests (`0` fail/err/skip)**.

| Testing Level (Segue) | Functional / Non-Functional Scope | Strategy / Tooling | Classes | Tests | Share of Maven Suite |
|---|---|---|---:|---:|---:|
| **Level 1 — Unit Testing** *(Pure, zero Spring/H2)* | White-box isolated logic, mocks, boundary values (`BR-002`..`BR-017`), `BookCopyState`, `FineCalculator`, `LoanPolicy`, `Isbn13Validator`, `NaturalIdGenerator`, `SeedDateShifter`, `LmsUserDetailsService`, `EnumValuesTest` | JUnit 5 + Mockito + AssertJ | **32** | **280** | **50.8%** |
| **Level 2 — Integration Testing** *(Spring Boot slices & H2)* | Bottom-Up JPA repositories, transactions & rollback (`@MockitoSpyBean`), Seed v2 startup loader, Spring Security 6 RBAC/CSRF/IDOR, Thymeleaf templates, GoF Observer return promotion, `Sprint3ReviewFindingsRegressionTest` | JUnit 5 + `@SpringBootTest` / `@DataJpaTest` / `@WebMvcTest` / MockMvc + in-memory H2 | **58** | **243** | **44.1%** |
| **Level 3 — System Testing** *(Full-stack E2E + NFR)* | Black-box functional flows (`ST-01`..`ST-24` and `ST-28`) + measurable non-functional checks (`ST-25` `NFR-005` p95 latency, `ST-26` `NFR-007` RBAC/CSRF/IDOR/SUSPENDED, `ST-27` `NFR-004` zero CDN/JS errors/`1440px`+`390px` overflow) | Selenium WebDriver 4.31.0 (BOM-resolved) + Page Object Model + `HttpClient` + real Chrome + `RANDOM_PORT` Tomcat (`-Psystem` Failsafe profile) | **2** | **28** | **5.1%** |
| **Level 4 — Acceptance Testing (UAT)** | End-to-end validation of all `17` implemented stories (`72/88 pts`), Skydive live demo walkthrough, PO/SM cross-reviews, and visual UI checks | Manual UAT + `DEMO_SCRIPT.md` + visible-browser Selenium (`"-Dselenium.headless=false" "-Dselenium.slowMoMs=400"`) + `REVIEW.md` | — | `17` stories | Release gate |
| **Cross-Cutting Type — Regression Testing** *(Across Levels 1–4)* | Re-executed automatically on every story merge, TDD bug fix, and pre-release gate | Full `mvn.cmd -B test` (`523/523`), `mvn.cmd -B verify -Psystem` (`28/28`), Python seed tests (`80/80`) and backlog validation (`OVERALL: PASS`) | **92** | **551 + 80** | Continuous |

```text
          /\         Level 3: System / E2E + NFR   (28 tests,  5.1%,  2 classes)
         /  \
        /----\       Level 2: Integration / Slice (243 tests, 44.1%, 58 classes)
       /      \
      /--------\     Level 1: Pure Unit / Mockito (280 tests, 50.8%, 32 classes)
     ------------
     Surefire: 90 classes (32 + 58)    Maven: 92 classes (90 + 2)
     ROI Pyramid Check: 280 > 243 > 28  ==>  PASS (Optimal ROI Distribution)
```

*(Complementary offline suites outside Maven: **`80/80`** Python `unittest` Seed v2 validation tests under `tools/data/tests/`, plus `python tools/agile/validate_backlog.py` → `OVERALL: PASS`.)*

### 3.1 Responsible Team Members

| Team member | Role | Responsibilities |
|---|---|---|
| Ibrahim Temur (`231805033`) | Product Owner & QA Lead | Pure unit and Mockito suites, Selenium E2E and NFR checks, `TEST_PLAN.md`, `TRACEABILITY_MATRIX.md` and remediation of `REVIEW.md` findings |
| Omer Faruk Kuş (`231805026`) | Scrum Master & Release Manager | Sprint 2 and 3 integration and controller tests, `DEFECT_REPORT.md`, `RETROSPECTIVE.md`, Trello and charts, and PDF, ZIP and Render release QA |

Each team member reviews the other member's work. For AI-assisted implementation, a separate agent performs the independent read-only review.

### 3.2 Functional vs. Non-Functional Testing Comparison

The BrowserStack distinction in `testing.pdf` (§2) guides the choice of assertions for each flow.

| Dimension | Functional testing | Non-functional testing |
|---|---|---|
| Purpose | Verify business rules and observable outcomes. | Measure quality attributes under defined conditions. |
| Key question | Does checkout create the correct loan and update the copy? | Does the application respond promptly and protect restricted actions? |
| Test types | Unit, integration, end-to-end, smoke, sanity and regression | Performance, security, offline operation and responsive layout |
| Repository examples | `FunctionalFlowsSystemIT` checks checkout and rejection in ST-09 and ST-10. | `NonFunctionalNfrSystemIT` measures latency, access control and browser behavior in ST-25 through ST-27. |
| Tools | JUnit 5, Mockito, AssertJ, MockMvc, H2 and Selenium | Selenium, Chrome DevTools Protocol, Resource Timing and Java HttpClient |
| Metrics | Expected loan count and copy status, validation errors and passing scenarios | Route p95 ≤ 2,000 ms, all five security probes passing, overflow ≤ 1 px, zero external requests and severe console errors |

### 3.3 Smoke & Sanity Testing

**Smoke testing** checks whether a build is usable. Start the application against in-memory H2 and use `/browser` at `1440px` and `390px` to open login, catalog, dashboard and member account pages with the appropriate roles. Check navigation, horizontal overflow, JavaScript errors and HTTP 500 responses. After a Render deployment, repeat the login and read-only navigation checks on the live demo to confirm the deployed build starts and serves its assets.

**Sanity testing** checks the specific behavior affected by a change before merging. For a login change, run `mvn.cmd -B "-Dtest=LmsUserDetailsServiceUnitTest,AuthenticationFlowIntegrationTest" test` to check lookup and authentication. For controller changes, select the corresponding MockMvc slice. Once the focused checks pass, run the full regression commands in §4.2.

### 3.4 Unit Testing Isolation & Boundary Strategy

The **32 pure unit classes** comprise **22** under `edu.adu.lms.unit.*`, including `LmsUserDetailsServiceUnitTest`, and **10** standalone domain, validator and policy classes. They start no Spring context or H2 database. Service tests use `@ExtendWith(MockitoExtension.class)`, `@Mock` repositories and `@InjectMocks` to isolate service decisions.

Use valid, invalid and boundary values. For login, verify the principal and lookup order for a padded mixed-case identifier and email fallback. Reject unknown identifiers and missing credentials. At the input boundary, verify that null, empty and whitespace-only values trigger zero repository calls. For numeric policy limits, check values immediately below, at and above the threshold.

---

## 4. Test Environment & Execution Commands

### 4.1 Workstation & Runtime Environment
- **OS:** Windows 11 Pro (`64-bit`)
- **Java:** JDK 25 LTS compiling with `--release 17` (`java.version=17`, Spring Boot `3.5.16`)
- **Build Tool:** Apache Maven `3.9.16` (`.\mvnw.cmd`, fallback `mvn.cmd` if Windows reports `Erişim engellendi`)
- **Browser Automation:** Google Chrome + Selenium WebDriver 4 (BOM-resolved `4.31.0`, implicit wait = `0`, explicit `WebDriverWait(10s)`, automatic failure screenshot capture to `target/selenium-screenshots/`)
- **Database Isolation:** In-memory H2 (`jdbc:h2:mem:lms_test` for Surefire; `jdbc:h2:mem:lms_selenium_system_it;DB_CLOSE_DELAY=-1` for Failsafe with full Seed v2 & `63` BCrypt demo accounts; `./data/db/lms` never touched during automated tests)
- **Python Environment:** Python `3.11.9` (`unittest` + `tools/agile/validate_backlog.py`)

### 4.2 Reproducible Commands
```powershell
# Level 1 & Level 2 — Surefire (523 tests: 280 Pure Unit + 243 Integration/Slice across 90 classes)
mvn.cmd -B test

# Level 3 — Failsafe Selenium WebDriver 4 + NFR System Suite (headless, 28 tests)
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem

# Level 3 / Level 4 — Live Visible-Browser Demo Mode (slowMo = 400 ms per step)
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=400"

# Offline Seed v2 Validation (80 Python unittest checks)
python -m unittest discover -s tools/data/tests

# Backlog, Capacity, Dependency & Seed Cross-Check
python tools/agile/validate_backlog.py
```

---

## 5. System Tests Table (`ST-01`..`ST-28` — Mandatory 6-Column Format)

> **UC-ID Alignment Note:** Use Case IDs below strictly follow the frozen [`docs/02-inception/USE_CASES.md`](../02-inception/USE_CASES.md) contract (`UC-02` = Login/Logout, `UC-03` = Book/Copy CRUD, `UC-04` = Member Management). The `@DisplayName` transposition previously logged as `DEF-S3-02` (`REV-S3-013`) in `FunctionalFlowsSystemIT.java` (`ST-03`..`ST-08`) was **resolved in `fix/sprint-3-review-findings` (`80d06ba`)**.

| ID | Use case / Story | Steps and test data | Expected result | Actual result | Status |
|---|---|---|---|---|---|
| `ST-01` | `UC-01` / `LMS-004` | Sign in as `syn-lib-0001` / `StaffPass2025!`; open `/catalog`; search by ISBN-13 of seeded book #0; open `/catalog/{isbn13}`. | Matching book title appears in catalog results and book detail displays full metadata and ISBN-13. | Matching book title rendered in search list and detail view loaded with exact ISBN-13. | PASS |
| `ST-02` | `UC-01` / `LMS-004` | Sign in as `syn-lib-0001`; navigate directly to `/catalog/9999999999999`. | Custom offline `404` error page (`templates/error.html`) renders without stacktrace leakage. | Response body displayed `404` inside styled offline error layout with zero stacktrace. | PASS |
| `ST-03` | `UC-03` / `LMS-005` | Sign in as `syn-lib-0001`; open `/admin/books/new`; submit ISBN `9781999999001`, title `Refactoring Selenium E2E`, author `Martin Fowler`, category `Computer Science`; register copy barcode `LMS-COPY-99881`. | Redirects to `/admin/books/9781999999001/copies`; copy `LMS-COPY-99881` appears and persists in H2 (`AVAILABLE`). | Redirected cleanly; `LMS-COPY-99881` displayed in table and `existsByBarcode == true`. | PASS |
| `ST-04` | `UC-03` / `LMS-005` | Sign in as `syn-lib-0001`; open `/admin/books/new`; submit malformed ISBN `123-INVALID`, title `Bad ISBN Book`, author `Author`, category `CS`. | Validation rejects submission, displays inline `.field-error` / `.alert-error`, and keeps user on `/admin/books`. | Rejected with inline validation error; URL remained on `/admin/books`. | PASS |
| `ST-05` | `UC-04` / `LMS-006` | Sign in as `syn-lib-0001`; create synthetic `STUDENT` `SYN-STU-9801` (`syn-stu-9801@synthetic.lms.local`); edit profile; click Suspend, then Reactivate. | Member created (`ACTIVE`); suspend persists `SUSPENDED`; reactivate restores `ACTIVE` with success banner. | Success banner displayed; H2 confirmed `SUSPENDED` then restored `ACTIVE`. | PASS |
| `ST-06` | `UC-04` / `LMS-006` | Sign in as `syn-lib-0001`; open `/admin/members/new`; submit `SYN-STU-9802` with non-synthetic email `real.user@gmail.com` (`BR-018`). | Form rejects email with `.field-error`/`.alert-error`; member is NOT persisted. | Rejected with validation error; `existsByMemberIdIgnoreCase("SYN-STU-9802") == false`. | PASS |
| `ST-07` | `UC-02` / `LMS-003` | Open `/login`; submit `syn-lib-0001` / `StaffPass2025!`; verify dashboard identity pill; click Sign Out (`POST /logout` w/ CSRF). | Redirects to `/admin/dashboard` showing `syn-lib-0001`; logout clears session and redirects to `/login?logout`. | Redirected to `/admin/dashboard` with `syn-lib-0001`; logout landed on `/login?logout`. | PASS |
| `ST-08` | `UC-02` / `LMS-003` | Open `/login`; submit `syn-lib-0001` / `IncorrectPass!`. | Redirects to `/login?error` with generic message `"Invalid username or password"`. | Redirected to `/login?error` showing `"Invalid username or password"`. | PASS |
| `ST-09` | `UC-05` / `LMS-007` | Sign in as `syn-lib-0001`; open `/desk/checkout`; preview and confirm checkout for `SYN-STU-9801` and `LMS-COPY-99881`. | Atomic loan created; copy `LMS-COPY-99881` transitions `AVAILABLE -> LOANED`. | Loan persisted; H2 verified copy status `LOANED`. | PASS |
| `ST-10` | `UC-05` / `LMS-007` | Sign in as `syn-lib-0001`; open `/desk/checkout`; preview `SYN-STU-9801` with first seeded `referenceOnly == true` book copy (`BR-014`). | Preview blocks checkout and displays `referenceOnly` rule violation message. | Checkout preview rendered violation containing `"reference"`. | PASS |
| `ST-11` | `UC-06` / `LMS-010` | Sign in as `syn-lib-0001`; open `/desk/return`; preview and confirm return of `LMS-COPY-99881` (no `WAITING` reservations). | Active loan closed (`RETURNED`); copy transitions `LOANED -> AVAILABLE`. | Return completed; H2 verified copy status `AVAILABLE`. | PASS |
| `ST-12` | `UC-06` / `LMS-010` | Sign in as `syn-lib-0001`; open `/desk/return`; preview `LMS-COPY-99881` while status is already `AVAILABLE`. | Preview rejects return with message indicating copy `"cannot be returned"`. | Return preview displayed rejection text containing `"cannot be returned"`. | PASS |
| `ST-13` | `UC-07` / `LMS-014` | Check out `LMS-COPY-99881` to `SYN-STU-9801`; sign in as `SYN-STU-9801` (`StudentPass2025!`); click Renew on `/me/account`. | Loan extended once (`renewalCount = 1`, `dueDate = checkoutDate + 60`) with `.alert-success`. | `.alert-success` rendered; H2 verified `renewalCount == 1`. | PASS |
| `ST-14` | `UC-07` / `LMS-014` | While signed in as `SYN-STU-9801`, inspect renewed loan from `ST-13` on `/me/account` (`BR-005`). | Renew button is absent/disabled and UI displays `"Max 1 renewal used"`. | Renew form count == `0`; page displayed `"Max 1 renewal used"`. | PASS |
| `ST-15` | `UC-08` / `LMS-017` | Create `SYN-STU-9803`; sign in as `SYN-STU-9803`; reserve fully-loaned `9781999999001`; return `LMS-COPY-99881` as `syn-lib-0001`. | Reservation created (`WAITING` pos 1); return fires GoF Observer `BookReturnedEvent`, promotes copy to `RESERVED` and reservation to `READY`. | Success banner shown; copy status transitioned to `RESERVED` upon return. | PASS |
| `ST-16` | `UC-08` / `LMS-017` | Sign in as `SYN-STU-9801`; open `/catalog/{isbn13}` for a circulating book having `>= 1` `AVAILABLE` copy (`BR-012`). | Reservation form (`POST /me/reservations`) is NOT rendered when copies are available. | Zero `form[action$='/me/reservations']` elements rendered. | PASS |
| `ST-17` | `UC-08` / `LMS-012` | Sign in as `SYN-STU-9803`; open `/me/notifications`; open `/me/account` and cancel the `READY` reservation on `LMS-COPY-99881`. | Notification shows `HOLD_READY`; cancelling `READY` hold releases copy back to `AVAILABLE`. | `HOLD_READY` visible on `/me/notifications`; cancel showed `.alert-success` and copy became `AVAILABLE`. | PASS |
| `ST-18` | `UC-08` / `LMS-012` | Sign in as `syn-lib-0001`; open `/desk/reservations`; click Run Hold Expiry Check (`POST /desk/reservations/expire`). | Expiry job runs cleanly via injected `Clock` and shows `"Hold expiry check complete"`. | `.alert-success` displayed `"Hold expiry check complete"` with zero errors. | PASS |
| `ST-19` | `UC-09` / `LMS-009`, `LMS-011` | Sign in as `syn-lib-0001`; open `/desk/fines/{fineId}/settle` for a closed-loan `UNPAID` fine; submit Pay Fine (`POST .../pay`). | Fine status transitions `UNPAID -> PAID` with `.alert-success` (`BR-010`). | `.alert-success` rendered; H2 verified fine status `PAID`. | PASS |
| `ST-20` | `UC-09` / `LMS-011` | Sign in as `syn-lib-0001`; open `/desk/fines/{fineId}/settle` for an `ACTIVE`-loan `UNPAID` fine (`BR-010`). | Settlement UI displays `.alert-error` citing `BR-010` and hides the Pay form. | `.alert-error` cited `BR-010`; zero `form[action$='/pay']` elements rendered. | PASS |
| `ST-21` | `UC-10` / `LMS-013` | Sign in as `SYN-STU-9801`; inspect `/me/account`. | Displays `SYN-STU-9801`, `Active Loans`, `30-Day Post-Renewal Cooldowns`, fines, and reservations. | All sections rendered with accurate personal data. | PASS |
| `ST-22` | `UC-10` / `LMS-013` | Sign in as a seeded `SUSPENDED` member; inspect `/me/account` (`BR-011`). | Login allowed; read-only `/me/account` displays `SUSPENDED` badge and `BR-011` banner. | Page displayed both `SUSPENDED` and `BR-011` notices cleanly. | PASS |
| `ST-23` | `UC-11` / `LMS-015`, `LMS-021` | Sign in as `syn-lib-0001`; open `/admin/dashboard` then `/admin/reports/overdue`; compare live book count, `UNPAID` fine count, and `BigDecimal` unpaid fine total via `data-testid` hooks against `FineSummaryService`. | Both pages show exact matching live repository counts (`bookRepository.count()`), `UNPAID` fine counts, and `BigDecimal` unpaid totals. | Dashboard and overdue report displayed identical live book counts, `UNPAID` counts, and `BigDecimal` unpaid totals matching `FineSummaryService` (`REV-S3-010`). | PASS |
| `ST-24` | `UC-11` / `LMS-015`, `LMS-021` | Sign in as `SYN-STU-9801` (`ROLE_MEMBER`); navigate directly to `/admin/dashboard` and `/admin/reports/overdue`. | Both routes return custom HTTP `403` error page (`BR-001`, `FR-017`). | Both routes rendered `403` Forbidden error page. | PASS |
| `ST-25` | `NFR-005` *(Performance)* | Sign in as `syn-lib-0001`; run `5` warmup + `20` timed Chrome `driver.get()` loads each for `/catalog`, `/admin/dashboard`, and `/desk/fines` (asserting URL + `main` rendered). | `p95 <= 2000 ms` across all three core routes (seeded H2 dataset). | `/catalog`: `median=49 ms, p95=57 ms` · `/admin/dashboard`: `median=48 ms, p95=60 ms` · `/desk/fines`: `median=57 ms, p95=63 ms` (all **> 20× below** `2000 ms` limit). | PASS |
| `ST-26` | `NFR-007` *(Security)* | Via `HttpClient` (no redirects): (1) unauth `GET /admin/dashboard`; (2) `SYN-STU-0001` `GET /admin/dashboard`, `/desk/fines`, `/admin/reports/overdue`; (3) CSRF-less `POST /me/reservations`; (4) IDOR `POST /me/loans/{otherId}/renew` with valid CSRF; (5) `SUSPENDED` member `POST /me/reservations`. | (1) `302 -> /login`; (2) `403`; (3) `403`; (4) `403` and target `renewalCount` stays `0`; (5) `403`. | All 5 security probes returned exact expected HTTP status codes (`302`, `403`, `403`, `403`, `403`) with zero state mutation. | PASS |
| `ST-27` | `NFR-004` *(Offline & Responsive)* | Sign in as `syn-lib-0001` and `SYN-STU-0001`; visit librarian routes plus `/me/account` & `/me/notifications` using CDP `Emulation.setDeviceMetricsOverride` (`1440×900` & `390×844`, asserting `window.innerWidth`). Check Performance Resource Timing API, horizontal overflow, `HttpClient` HTTP 200 status, and `SEVERE` browser console logs. | `0` external CDN requests, overflow `<= 1 px`, HTTP `200`, `0` `"Internal Server Error"`, `0` `SEVERE` JS console logs at both viewports. | `0` external requests, overflow `<= 1 px`, HTTP `200` on all checked routes, `0` HTTP 500s, `0` `SEVERE` console logs (`REV-S3-011`). | PASS |
| `ST-28` | `UC-10` / `LMS-013` | Sign in as `syn-lib-0001` and open `/me/account`. | 403 denial without member cooldown section. | 403 visible and cooldown heading absent. | PASS |

---

## 6. Entry, Exit & Pass Criteria

- **Entry Criteria (Met):** All `6/6` Sprint 3 stories implemented via strict TDD (`test:` before `feat:`/`fix:`), all `25` Thymeleaf templates offline (`0` CDNs), Seed v2 & `63` BCrypt accounts loading cleanly into H2.
- **Exit Criteria:**
  1. `mvn.cmd -B test` → `100%` pass (`0` failures, `0` errors, `0` skipped).
  2. `mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem` → `28/28` pass (`0` failures, `0` errors, `0` skipped).
  3. ROI Test Pyramid holds strictly (`Pure Unit > Integration > System`).
  4. `python -m unittest discover -s tools/data/tests` → `80/80` `OK`.
  5. `python tools/agile/validate_backlog.py` → `OVERALL: PASS`.
  6. `ST-25` (`p95 <= 2000 ms`), `ST-26` (all security probes), and `ST-27` (`0` CDN, `0` JS console errors, overflow `<= 1 px`) pass.
  7. Independent read-only `codex-review` (`docs/04-sprints/sprint-3/REVIEW.md`) completed with all `Critical`, `High`, and `Medium` findings closed via TDD prior to `v1.0` tagging.
