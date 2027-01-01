<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Bidirectional v1.0 traceability matrix linking UC-01..UC-11, FR-001..FR-032, NFR-001..NFR-012, BR-001..BR-018, LMS-001..LMS-021, and exact Unit/Integration/System tests.
-->
# Requirements & Test Traceability Matrix — CSE305 Library Management System (`v1.0`)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Date:** `2027-01-01`
- **Authors:** Ibrahim Temur (`231805033` — PO & QA Lead), Omer Faruk Kuş (`231805026` — SM & Release Manager)
- **Scope:** Full `v1.0` MVP+ (`17/21` stories = `72/88 pts` implemented; `4` stories deferred to `v1.1` per `DEC-34`).

---

## 1. End-to-End Traceability Matrix (`UC` ↔ `FR` ↔ `BR` ↔ `Story` ↔ `Tests`)

| UC ID | Use Case | `FR-*` IDs | `BR-*` IDs | Story (`Status`) | Pure Unit Tests (Level 1) | Integration / Slice Tests (Level 2) | System Tests (Level 3) |
|---|---|---|---|---|---|---|---|
| **`UC-01`** | Search and Browse Catalog | `FR-002`, `FR-003`, `FR-030` *(deferred)* | `BR-001`, `BR-014`, `BR-017` | `LMS-004` (**Done**, S1)<br>`LMS-018` *(Deferred `v1.1`)* | `CatalogServiceUnitTest` | `BookSpecificationsTest`, `CatalogServiceTest`, `CatalogControllerSearchTest`, `CatalogControllerDetailTest`, `CatalogAccessControlTest` | `ST-01`, `ST-02`, `ST-25`, `ST-27` |
| **`UC-02`** | Log In and Log Out | `FR-016`, `FR-017` | `BR-001`, `BR-018` | `LMS-003` (**Done**, S1) | `MemberCirculationGuardUnitTest`, `LmsUserDetailsServiceUnitTest` | `DemoCredentialSeederTest`, `AuthenticationFlowIntegrationTest`, `RbacAccessControlIntegrationTest`, `SuspendedMemberAuthIntegrationTest`, `MemberCirculationGuardLiveStatusTest`, `CustomErrorPageTest` | `ST-07`, `ST-08`, `ST-24`, `ST-26` |
| **`UC-03`** | Manage Bibliographic Catalog & Physical Copies | `FR-001`, `FR-004`, `FR-005`, `FR-031` *(deferred)* | `BR-001`, `BR-014`, `BR-017` | `LMS-001` (**Done**, S1)<br>`LMS-005` (**Done**, S1)<br>`LMS-020` *(Deferred `v1.1`)* | `BookAdminServiceUnitTest`, `CopyLifecycleServiceUnitTest`, `DomainBoundaryMatrixUnitTest`, `Isbn13ValidatorTest`, `BookCopyStateTest`, `EnumValuesTest` | `SchemaGenerationTest`, `EntityMappingTest`, `AssociationTest`, `ConstraintTest`, `SingleActiveLoanInvariantTest`, `BookAdminServiceTest`, `CopyLifecycleServiceTest`, `BookAdminControllerTest`, `BookAdminSecurityTest`, `CatalogLibrarianLinksTest` | `ST-03`, `ST-04` |
| **`UC-04`** | Manage Library Members | `FR-006`, `FR-007`, `FR-008` | `BR-001`, `BR-002`, `BR-011`, `BR-018` | `LMS-006` (**Done**, S2) | `MemberAdminServiceUnitTest`, `DomainBoundaryMatrixUnitTest` | `MemberAdminServiceTest`, `MemberSpecificationsTest`, `MemberAdminControllerTest`, `MemberAdminSecurityTest`, `MemberInspectionSecurityTest`, `MemberTemplatesTest`, `MobileSidebarDrawerTest` | `ST-05`, `ST-06` |
| **`UC-05`** | Borrow a Book (Checkout Copy) | `FR-005`, `FR-009`, `FR-010`, `FR-011`, `FR-013` | `BR-002`, `BR-003`, `BR-006`, `BR-011`, `BR-013`, `BR-014`, `BR-016`, `BR-017` | `LMS-007` (**Done**, S2) | `CheckoutServiceUnitTest`, `LoanPolicyUnitTest`, `NaturalIdGeneratorUnitTest`, `DomainBoundaryMatrixUnitTest` | `CheckoutServiceTest`, `CirculationDeskControllerTest`, `CirculationDeskSecurityTest`, `CheckoutTemplatesTest`, `Sprint3ReviewFindingsRegressionTest` | `ST-09`, `ST-10` |
| **`UC-06`** | Return a Book Copy | `FR-005`, `FR-012`, `FR-013`, `FR-014`, `FR-015`, `FR-022` | `BR-006`, `BR-007`, `BR-008`, `BR-009`, `BR-010`, `BR-013`, `BR-017` | `LMS-010` (**Done**, S2)<br>`LMS-017` (**Done**, S3) | `ReturnServiceUnitTest`, `BookReturnedEventListenerUnitTest`, `FineCalculatorTest` | `ReturnServiceTest`, `ReturnControllerTest`, `ReturnSecurityTest`, `ReturnTemplatesTest`, `ReservationFlowIntegrationTest`, `Sprint3ReviewFindingsRegressionTest` | `ST-11`, `ST-12`, `ST-15` |
| **`UC-07`** | Renew an Active Loan | `FR-024` | `BR-003`, `BR-004`, `BR-005`, `BR-006`, `BR-011` | `LMS-014` (**Done**, S3 Stretch IN) | `LoanRenewalServiceUnitTest`, `LoanPolicyUnitTest`, `DomainBoundaryMatrixUnitTest` | `LoanRenewalServiceTest`, `LoanRenewalControllerTest`, `LoanRenewalSecurityTest`, `Sprint3ReviewFindingsRegressionTest` | `ST-13`, `ST-14`, `ST-26` |
| **`UC-08`** | Reserve a Book (Place or Cancel Hold) | `FR-020`, `FR-021`, `FR-022`, `FR-023` | `BR-011`, `BR-012`, `BR-013`, `BR-014` | `LMS-008` (**Done**, S1 Spike)<br>`LMS-017` (**Done**, S3)<br>`LMS-012` (**Done**, S3) | `ReservationServiceUnitTest`, `ReservationExpiryServiceUnitTest`, `NotificationServiceUnitTest`, `BookReturnedEventListenerUnitTest`, `NaturalIdGeneratorUnitTest`, `EnumValuesTest` | `ReservationFlowIntegrationTest`, `RepositoryQueryTest`, `AssociationTest`, `MemberCirculationGuardLiveStatusTest`, `Sprint3ReviewFindingsRegressionTest` | `ST-15`, `ST-16`, `ST-17`, `ST-18`, `ST-26`, `ST-27` |
| **`UC-09`** | Pay or Waive Overdue Fine & Assess Lost Copy | `FR-005`, `FR-014`, `FR-015`, `FR-025`, `FR-026`, `FR-027` *(deferred)* | `BR-007`, `BR-008`, `BR-009`, `BR-010`, `BR-011`, `BR-015`, `BR-017` | `LMS-009` (**Done**, S2)<br>`LMS-011` (**Done**, S3)<br>`LMS-016` *(Deferred `v1.1`)* | `OverdueFineServiceUnitTest`, `FineSettlementServiceUnitTest`, `FineSummaryServiceUnitTest`, `FineCalculatorTest`, `DomainBoundaryMatrixUnitTest` | `OverdueFineServiceTest`, `FineSettlementServiceTest`, `FineSummaryServiceTest`, `FinesControllerTest`, `FineSettlementControllerTest`, `FinesSecurityTest`, `FineSettlementSecurityTest`, `FinesTemplatesTest`, `Sprint3ReviewFindingsRegressionTest` | `ST-19`, `ST-20`, `ST-25` |
| **`UC-10`** | View Member Self-Service Portal & History | `FR-008`, `FR-018` | `BR-001`, `BR-002`, `BR-006`, `BR-010`, `BR-013` | `LMS-013` (**Done**, S2) | `MemberAccountServiceUnitTest`, `FineSummaryServiceUnitTest` | `MemberAccountServiceTest`, `MemberAccountControllerTest`, `MemberAccountTemplatesTest`, `MemberInspectionSecurityTest`, `SuspendedMemberAuthIntegrationTest` | `ST-21`, `ST-22`, `ST-28` |
| **`UC-11`** | View Operational Dashboard & Export Reports | `FR-014`, `FR-015`, `FR-028`, `FR-029`, `FR-032` *(deferred)* | `BR-001`, `BR-007`, `BR-008`, `BR-011` | `LMS-015` (**Done**, S3)<br>`LMS-021` (**Done**, S3 Stretch IN)<br>`LMS-019` *(Deferred `v1.1`)* | `DashboardServiceUnitTest`, `OperationalReportServiceUnitTest`, `FineSummaryServiceUnitTest` | `DashboardServiceTest`, `OperationalReportServiceTest`, `DashboardAndReportControllerTest` | `ST-23`, `ST-24`, `ST-25`, `ST-27` |
| **Startup** | Seed Data Initialization (`DR-001`..`DR-007`) | `FR-019` | `BR-017`, `BR-018` | `LMS-002` (**Done**, S1) | `SeedDateShifterTest` | `SeedDataLoaderCountsTest`, `SeedDataLoaderDateShiftTest`, `SeedDataLoaderGuardTest`, `SeedDataLoaderIdempotencyTest`, `SeedDataLoaderIntegrityTest`, `SeedDataLoaderLostLoanTest`, `LibraryManagementApplicationTests` | All `ST-01`..`ST-28` (loaded via `lms.seed.enabled=true`) + `80/80` Python `tools/data/tests/` |

---

## 2. Non-Functional Requirements Traceability (`NFR-001`..`NFR-012`)

| NFR ID | Category | Verification Evidence / Test Artifacts | Status |
|---|---|---|---|
| **`NFR-001`** | Usability (UI-First Stitch MCP) | `22` exported Stitch HTML/PNG prototypes under `docs/03-design/ui/` + `UI_GUIDE.md` | **PASS** |
| **`NFR-002`** | Usability (Desk Efficiency) | `CheckoutTemplatesTest`, `ReturnTemplatesTest`, `ST-09`..`ST-12`, `ST-19`..`ST-20`, `USER_MANUAL.md` | **PASS** |
| **`NFR-003`** | Reliability & ACID Integrity | `@MockitoSpyBean` rollback tests in `CheckoutServiceTest`, `ReturnServiceTest`, `ReservationFlowIntegrationTest`, `SingleActiveLoanInvariantTest` | **PASS** |
| **`NFR-004`** | Offline Runtime Reliability | `ST-27` (`0` external CDN requests, `0` JS errors, overflow `<= 1 px` at `1440px`/`390px`) + regex scan (`0` external URLs across `25` templates & `3` static files) | **PASS** |
| **`NFR-005`** | Performance (Latency) | `ST-25` Chrome timings (`5` warmup + `20` timed, limit `<= 2000 ms`): `/catalog` `p95=57 ms`, `/admin/dashboard` `p95=60 ms`, `/desk/fines` `p95=63 ms` *(all **> 20× below** limit)* | **PASS** |
| **`NFR-006`** | Performance (Startup & Seed) | Verified in `LibraryManagementApplicationTests` and Render/local startup logs (`< 10 s` target) | **PASS** |
| **`NFR-007`** | Security (RBAC/CSRF/XSS/IDOR) | `ST-26`, `RbacAccessControlIntegrationTest`, `MemberCirculationGuardLiveStatusTest`, `LoanRenewalSecurityTest`, `FineSettlementSecurityTest`, `CustomErrorPageTest`, `0` `th:utext` sinks | **PASS** |
| **`NFR-008`** | Credential & Secret Hygiene | `DemoCredentialSeederTest` (BCrypt hashes in `account_credentials`), `test_seed_data.py` (`0` password fields in JSON), git scan | **PASS** |
| **`NFR-009`** | Privacy & Synthetic Data | `test_seed_data.py` (`@synthetic.lms.local` enforcement, `SYN-*` IDs, `0` real PII) + `MemberAdminServiceUnitTest` (`BR-018`) | **PASS** |
| **`NFR-010`** | Maintainability & Patterns | 5-tier layering (`open-in-view=false`), GoF State (`BookCopyState`), GoF Observer (`BookReturnedEvent`), Specification (`BookSpecifications`, `MemberSpecifications`), `SPRINT3_DCD.md` | **PASS** |
| **`NFR-011`** | Testability (TDD) | **`551/551` Maven tests (`280` Pure Unit > `243` Integration > `28` System)** + **`80/80` Python Seed v2 tests** | **PASS** |
| **`NFR-012`** | Portability & DB Safety | `--release 17` compatibility, `git ls-files data/db` empty, `tools/package.py` + `.ps1`, `tools/set-author.sh` + `.ps1` | **PASS** |

---

## 3. Coverage Summary

| Scope Metric | Count | Covered by Automated Tests | Notes |
|---|---:|---:|---|
| In-scope `v1.0` user stories | `17` / `21` (`72/88 pts`) | **`17` / `17` (`100%`)** | Deferred to `v1.1` (`DEC-34`): `LMS-016` (`8 pts`), `LMS-018` (`2 pts`), `LMS-019` (`3 pts`), `LMS-020` (`3 pts`) |
| Use Cases (`UC-01`..`UC-11`) | `11` | **`11` / `11` (`100%` of in-scope flows)** | Deferred subflows: `UC-01` public guest (`LMS-018`), `UC-03` OpenLibrary lookup (`LMS-020`), `UC-09` lost-copy petition/2× (`LMS-016`), `UC-11` CSV export (`LMS-019`) |
| Functional Requirements (`FR-001`..`FR-032`) | `32` (`28` in-scope, `4` deferred) | **`28` / `28` (`100%`)** | Deferred: `FR-027`, `FR-030`, `FR-031`, `FR-032` |
| Business Rules (`BR-001`..`BR-018`) | `18` | **`18` / `18` (`100%`)** | `BR-015` covered via `FineCalculator` freeze + `SeedDataLoaderLostLoanTest` + `CopyLifecycleService` `LOST` guard; runtime 2× UI deferred with `LMS-016` |
| Non-Functional Requirements (`NFR-001`..`NFR-012`) | `12` | **`12` / `12` (`100%`)** | Quantitatively verified (`ST-25`, `ST-26`, `ST-27`) |
