<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Root project documentation covering overview, team, HW01-HW05 deliverables, tech stack, offline run/test/demo instructions, and academic disclosures.
-->
# CSE305 — Library Management System

A standalone web-based **Library Management System** developed for **CSE305 Software Engineering** at **Adnan Menderes University (ADU)**, Department of Computer Engineering, following **Agile Scrum**, **Test-Driven Development (TDD)**, **GoF/GRASP Object-Oriented Design Patterns**, and an **agentic software engineering workflow**.

- **GitHub Repository:** [`https://github.com/ibrahimtemur/cse305-library-management-system`](https://github.com/ibrahimtemur/cse305-library-management-system)
- **Course Instructor:** Assoc. Prof. Dr. Fatih Soygazi (`fatih.soygazi@adu.edu.tr`)

---

## Team Members

| Name Surname | Student Number | Role |
|---|---|---|
| **Ibrahim Temur** | `231805033` | **Product Owner (PO)** & Full-Stack Developer / Architect / QA / Reviewer |
| **Omer Faruk Kuş** | `231805026` | **Scrum Master (SM)** & Full-Stack Developer / Architect / QA / Reviewer |

---

## HW05 Submission Deliverables (Option B: Agile Process — Sprint #3 / MVP `v1.0`, Due: Tuesday, January 12, 2027, 23:59)

Under [`DEC-34`](docs/process/PROJECT_STATE.md), HW05 completes **Option B (Agile Process — Transition / MVP `v1.0` — Sprint #3)**, delivering **`72/88 pts` (`17/21` stories = `80.95%`)** across Sprints 1–3 (`S1: 26`, `S2: 22`, `S3: 24`; `LMS-016`/`018`/`019`/`020` explicitly deferred to `v1.1`), packaged as `cse305_hw05_231805033_231805026.zip` and tagged **`v1.0`**:

- **[`HW05_MVP_Sprint3.pdf`](HW05_MVP_Sprint3.pdf)** *(Root-level consolidated Sprint 3 / MVP `v1.0` PDF report — complete 21-story Product Backlog, Sprint 3 Acceptance Criteria & Tasks, HW01–HW04 revisions, 3 official `testing.pdf` references, ROI Pyramid `280 > 243 > 28`, 6-column `ST-01`..`ST-28`, full `UC-01`..`UC-11` & `NFR-001`..`NFR-012` Traceability Matrix, full 29-defect Register w/ steps & fix commits, `v1.0` Domain/SSD/DCD, charts, Trello start/mid/end, `1440px`/`390px` UI gallery, step-by-step User Manual, Skydive+NVIDIA Demo Script, Codex `REVIEW.md` PASS & full `RETROSPECTIVE.md` w/ `ACT-S3-05` closed)*
- **[`docs/04-sprints/sprint-3/HW05_MVP_Sprint3.md`](docs/04-sprints/sprint-3/HW05_MVP_Sprint3.md)** & **[`docs/04-sprints/sprint-3/HW05_MVP_Sprint3.pdf`](docs/04-sprints/sprint-3/HW05_MVP_Sprint3.pdf)** *(Consolidated Markdown source & byte-identical PDF)*

- **Testing & QA (`docs/05-testing/`):** [`TEST_PLAN.md`](docs/05-testing/TEST_PLAN.md) (3 official `testing.pdf` references, ROI Test Pyramid, 6-column `ST-01`..`ST-28` table & `NFR-005` p95 timings) · [`TRACEABILITY_MATRIX.md`](docs/05-testing/TRACEABILITY_MATRIX.md) · [`DEFECT_REPORT.md`](docs/05-testing/DEFECT_REPORT.md)
- **Updated `v1.0` UML Diagrams (`docs/03-design/`):** [`DOMAIN_MODEL_V1.md`](docs/03-design/DOMAIN_MODEL_V1.md) (`8` entities incl. `Notification`, `7` enums / `24` values) · [`SPRINT3_SSD.md`](docs/03-design/SPRINT3_SSD.md) (`SSD-10`..`SSD-14`) · [`SPRINT3_DCD.md`](docs/03-design/SPRINT3_DCD.md) (`DCD-4a`..`DCD-4d`)
- **Sprint 3 Governance & Manuals (`docs/04-sprints/sprint-3/`):** [`SPRINT_BACKLOG.md`](docs/04-sprints/sprint-3/SPRINT_BACKLOG.md) · [`USER_MANUAL.md`](docs/04-sprints/sprint-3/USER_MANUAL.md) · [`DEMO_SCRIPT.md`](docs/04-sprints/sprint-3/DEMO_SCRIPT.md) · [`REVIEW.md`](docs/04-sprints/sprint-3/REVIEW.md) · [`RETROSPECTIVE.md`](docs/04-sprints/sprint-3/RETROSPECTIVE.md)
- **Charts & Trello Evidence:** [`sprint-3-burndown.svg`](docs/04-sprints/sprint-3/images/sprint-3-burndown.svg) · [`sprint-3-velocity.svg`](docs/04-sprints/sprint-3/images/sprint-3-velocity.svg) (via [`tools/agile/make_sprint3_charts.py`](tools/agile/make_sprint3_charts.py)) · [`TRELLO_BOARD.md`](docs/02-inception/TRELLO_BOARD.md) (§11–§13: `trello-start/mid/end.png`)
- **New Sprint 3 Routes:** `/desk/reservations` (FIFO queue, reserve-on-behalf, cancel, hold expiry), `/me/notifications` (in-app hold alerts + unread badge), `/desk/fines/{fineId}/settle` (`PAID`/`WAIVED`, closed loans only), `/me/loans/{loanId}/renew` & `/desk/loans/{loanId}/renew` (once-only renewal, `BR-004` reserved guard), `/admin/dashboard` (KPIs), `/admin/reports/overdue` (overdue/unpaid report parity).
- **Verified ROI Test Pyramid (`v1.0` final):** **`551/551` Maven tests (`280` Pure Unit > `243` Integration/Slice > `28` Selenium WebDriver 4 + NFR System)** + **`80/80` Python Seed v2 tests** + `validate_backlog.py` (`OVERALL: PASS`).

---

## HW04 Submission Deliverables (Option B: Agile Process — Sprint #2, Due: Tuesday, December 29, 2026, 23:59)

Under [`DEC-33`](docs/process/PROJECT_STATE.md), HW04 follows **Option B (Agile Process — Sprint #2)** and is packaged as `cse305_hw04_231805033_231805026.zip` containing the complete Sprint 1 + Sprint 2 Spring Boot increment, Sprint 2 Agile governance artifacts, updated UML diagrams, and the consolidated print-ready **`HW04_Sprint2.pdf`** report placed both at the repository root and under [`docs/04-sprints/sprint-2/`](docs/04-sprints/sprint-2/):

- **[`HW04_Sprint2.pdf`](HW04_Sprint2.pdf)** *(Root-level consolidated Sprint 2 PDF report — 5 portrait Sprint 2 SSDs + Sprint 1 SSD traceability table, 6 landscape Sprint 1+2 DCDs, Sprint 2 Burndown Chart, Trello `start`/`mid`/`end` evidence, QA review & retrospective)*
- **[`docs/04-sprints/sprint-2/HW04_Sprint2.md`](docs/04-sprints/sprint-2/HW04_Sprint2.md)** & **[`docs/04-sprints/sprint-2/HW04_Sprint2.pdf`](docs/04-sprints/sprint-2/HW04_Sprint2.pdf)** *(Consolidated Markdown source & byte-identical PDF)*
- **Sprint 1+2 UML Diagrams:** [`docs/03-design/SPRINT2_SSD.md`](docs/03-design/SPRINT2_SSD.md) (`5` new Sprint 2 SSDs + links to `4` Sprint 1 SSDs), [`docs/03-design/SPRINT2_DCD.md`](docs/03-design/SPRINT2_DCD.md) (`6` cohesive Sprint 1+2 DCD views), and [`docs/03-design/images/`](docs/03-design/images/README.md) (`15` `.mmd` sources + `30` `.svg`/`.png` exports)
- **Sprint 2 Delivery Status:** All `5/5` committed Must stories (**`22/22` story points**, `27/27` checklist items, **`6.0 h` actual human effort** vs. `24.5 h` frozen planned / `11.5 h` PO-calibrated, `RISK-H01 = 0.130`, cumulative `13.5/98.0 = 0.138`) are `Done` on Trello and merged into `develop` (`LMS-006`, `LMS-007`, `LMS-009`, `LMS-010`, `LMS-013`).
- **New Sprint 2 Routes:** `/admin/members` (CRUD, immutable `memberType`, suspend/reactivate, inspection), `/desk/checkout` (preview + transactional checkout), `/desk/fines` (dynamic uncapped ledger + idempotent `/desk/fines/sync`), `/desk/return` (preview + transactional return + atomic fine), `/me/account` (IDOR-safe member self-service portal), plus offline `templates/error.html` (`403`/`404`) and `< 1024px` mobile sidebar drawer.
- **Sprint 2 Governance:** [`SPRINT_BACKLOG.md`](docs/04-sprints/sprint-2/SPRINT_BACKLOG.md) · [`REVIEW.md`](docs/04-sprints/sprint-2/REVIEW.md) (`REV-S2-001`, `003`, `005`, `006`, `007` resolved; `002`, `004` deferred to Sprint 3) · [`RETROSPECTIVE.md`](docs/04-sprints/sprint-2/RETROSPECTIVE.md) (`ACT-S2-01`..`06` verification & `ACT-S3-*`)
- **Burndown & Trello Evidence:** [`sprint-2-burndown.svg`](docs/04-sprints/sprint-2/images/sprint-2-burndown.svg) (generated by [`tools/agile/make_burndown.py`](tools/agile/make_burndown.py)) · [`TRELLO_BOARD.md`](docs/02-inception/TRELLO_BOARD.md) (§8–§10: `trello-start.png`, `trello-mid.png`, `trello-end.png`)
- **Public Live Demo (`DEC-32`):** [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) *(Render Free Docker service tracks `main`; auto-updates upon HW04 `main` merge)*
- **Verified Automated Baseline (`2026-12-24`):** `269/269` JUnit 5 tests (`56` test classes), `80/80` Python Seed v2 tests, `validate_backlog.py` -> `OVERALL: PASS`, `113` main Java classes, `21` Thymeleaf templates, `0` external CDNs (`NFR-004`).

---

## HW03 Submission Deliverables (Option B: Agile Process — Sprint #1, Due: Tuesday, December 15, 2026)

Under [`DEC-25`](docs/process/PROJECT_STATE.md), HW03 follows **Option B (Agile Process — Sprint #1)** and is packaged as `cse305_hw03_231805033_231805026.zip` containing the working Sprint 1 Spring Boot increment, Sprint 1 Agile governance artifacts, and—for immediate grading parity with HW01 and HW02—the consolidated print-ready **`HW03_Sprint1.pdf`** report placed both at the repository root and under [`docs/04-sprints/sprint-1/`](docs/04-sprints/sprint-1/):

- **[`HW03_Sprint1.pdf`](HW03_Sprint1.pdf)** *(Root-level consolidated Sprint 1 PDF report — `v1.1`, 16 pages, 0 leaks, with portrait SSDs, landscape DCDs, Trello closure snapshot, and Render Live Demo details)*
- **[`docs/04-sprints/sprint-1/HW03_Sprint1.md`](docs/04-sprints/sprint-1/HW03_Sprint1.md)** & **[`docs/04-sprints/sprint-1/HW03_Sprint1.pdf`](docs/04-sprints/sprint-1/HW03_Sprint1.pdf)** *(Consolidated Markdown source & byte-identical PDF)*
- **Sprint 1 UML Diagrams:** [`docs/03-design/SPRINT1_SSD.md`](docs/03-design/SPRINT1_SSD.md) (`4` black-box SSDs), [`docs/03-design/SPRINT1_DCD.md`](docs/03-design/SPRINT1_DCD.md) (`3` white-box DCDs), and [`docs/03-design/images/`](docs/03-design/images/README.md) (`.mmd`, `.svg`, `.png`)
- **Public Live Demo (`DEC-32`):** [`https://cse305-library-management-system.onrender.com`](https://cse305-library-management-system.onrender.com) & [`docs/04-sprints/sprint-1/LIVE_DEMO.md`](docs/04-sprints/sprint-1/LIVE_DEMO.md) *(Render Free Docker service via [`Dockerfile`](Dockerfile) & [`.dockerignore`](.dockerignore); ephemeral in-memory H2, `/h2-console` disabled)*
- **Sprint 1 Delivery Status:** All `6/6` committed Must stories (`26` story points, `30/30` tasks, `7.5 h` actual human effort vs. `28.5 h` planned) are `Done` and integrated on `develop` (`LMS-001`..`LMS-005` + `LMS-008` spike).
- **Sprint 1 Planning & Execution:** [`docs/04-sprints/sprint-1/SPRINT_BACKLOG.md`](docs/04-sprints/sprint-1/SPRINT_BACKLOG.md)
- **Independent QA, Security & Process Audit:** [`docs/04-sprints/sprint-1/REVIEW.md`](docs/04-sprints/sprint-1/REVIEW.md) (`REV-S1-001`, `002`, `005`, `006`, `008` resolved; `003`, `004`, `007` deferred to Sprint 2)
- **Sprint 1 Retrospective:** [`docs/04-sprints/sprint-1/RETROSPECTIVE.md`](docs/04-sprints/sprint-1/RETROSPECTIVE.md)
- **Design Spike & Stitch UI System:** [`docs/03-design/SPIKE_LMS-008.md`](docs/03-design/SPIKE_LMS-008.md) (`DEC-31`) & [`docs/03-design/ui/UI_GUIDE.md`](docs/03-design/ui/UI_GUIDE.md) (`22` desktop prototypes)
- **Trello Sprint Board Evidence:** [`docs/02-inception/TRELLO_BOARD.md`](docs/02-inception/TRELLO_BOARD.md) (§7) & [`docs/04-sprints/sprint-1/images/trello-end.png`](docs/04-sprints/sprint-1/images/trello-end.png)
- **Verified Automated Baseline:** `132/132` JUnit 5 tests (`31` test classes), `80/80` Python Seed v2 tests, `validate_backlog.py` -> `OVERALL: PASS`

---

## HW02 Submission Deliverables (`v1.0` — Due: Tuesday, November 10, 2026)

For immediate inspection when opening the submission archive (`cse305_hw02_231805033_231805026.zip`), the consolidated two-part **HW02** document (**Part 1: UP Inception Overview** and **Part 2: Agile Scrum Product Backlog & Iteration Plan**) is placed both at the repository root and under [`docs/02-inception/`](docs/02-inception/README.md):

- **[`HW02_Inception_Agile.pdf`](HW02_Inception_Agile.pdf)** *(Root-level print-ready PDF with 4 rendered diagrams)*
- **[`docs/02-inception/HW02_Inception_Agile.md`](docs/02-inception/HW02_Inception_Agile.md)** & **[`docs/02-inception/HW02_Inception_Agile.pdf`](docs/02-inception/HW02_Inception_Agile.pdf)** *(Consolidated Markdown source & PDF)*
- **Agile Scrum Deliverables:** [`THEMES_EPICS.md`](docs/02-inception/THEMES_EPICS.md) (`4` themes, `9` epics), [`USER_STORIES.md`](docs/02-inception/USER_STORIES.md) (`21` stories `LMS-001`..`LMS-021`), [`PRODUCT_BACKLOG.md`](docs/02-inception/PRODUCT_BACKLOG.md) (`88` story points, `173.0` classic h, `90.0` human h, `FR`–`UC`–`BR`–Story traceability), [`SPRINT_PLAN.md`](docs/02-inception/SPRINT_PLAN.md) (`3`-sprint capacity model, accepted `+2.0 h` Must gap, Sprint 3 commitment line at `17.5 h <= 17.8 h`, dependency proof, DoR/DoD, risks), [`TASKS.md`](docs/02-inception/TASKS.md) (`105` technical tasks), [`PSI_AND_MVP.md`](docs/02-inception/PSI_AND_MVP.md) (`64 pts / 70.5 h` committed MVP), and [`tools/agile/validate_backlog.py`](tools/agile/validate_backlog.py)
- **UP Inception Deliverables:** [`VISION_AND_CONTEXT.md`](docs/02-inception/VISION_AND_CONTEXT.md), [`PERSONAS.md`](docs/02-inception/PERSONAS.md), [`REQUIREMENTS.md`](docs/02-inception/REQUIREMENTS.md) (`FR-001`..`FR-032`, `NFR-001`..`NFR-012`, `CON-001`..`CON-006`, `DR-001`..`DR-007`), [`BUSINESS_RULES.md`](docs/02-inception/BUSINESS_RULES.md) (`BR-001`..`BR-018`), [`DOMAIN_GLOSSARY.md`](docs/02-inception/DOMAIN_GLOSSARY.md), and [`USE_CASES.md`](docs/02-inception/USE_CASES.md) (`UC-01`..`UC-11`)
- **Rendered Diagrams:** [`docs/02-inception/images/`](docs/02-inception/images/README.md) (`system-context`, `use-case-diagram`, `themes-epics`, `sprint-roadmap` in `.mmd`, `.png`, `.svg`)

---

## HW01 Submission Deliverables (`v1.2` — Due: Tuesday, November 3, 2026)

For immediate inspection when opening the submission archive (`cse305_hw01_231805033_231805026.zip`), the consolidated three-part **HW01** document (**Part 1: Problem Description**, **Part 2: Solution Outline**, and **Part 3: Domain Model**) is placed both at the repository root and under [`docs/01-proposal/`](docs/01-proposal/README.md):

- **[`HW01_Problem_Solution_DomainModel.pdf`](HW01_Problem_Solution_DomainModel.pdf)** *(Root-level print-ready PDF with rendered diagrams)*
- **[`docs/01-proposal/HW01_Problem_Solution_DomainModel.md`](docs/01-proposal/HW01_Problem_Solution_DomainModel.md)** & **[`docs/01-proposal/HW01_Problem_Solution_DomainModel.pdf`](docs/01-proposal/HW01_Problem_Solution_DomainModel.pdf)** *(Consolidated Markdown source & PDF)*
- **[`docs/01-proposal/PROJECT_PROPOSAL.md`](docs/01-proposal/PROJECT_PROPOSAL.md)** (`v1.2`) — Detailed Problem Description, Stakeholders, Scope, MoSCoW Features, Confirmed ADU Rules & `ASSUMPTION-01`..`17`, Scrum Timeline, and Risk Matrix
- **[`docs/01-proposal/SOLUTION_OUTLINE.md`](docs/01-proposal/SOLUTION_OUTLINE.md)** (`v1.2`) — Detailed 5-Tier Layered Architecture, Technology Stack, Stitch MCP UI-First Workflow, `Seed v2` Data Strategy, and GoF/GRASP Design Patterns
- **[`docs/01-proposal/images/domain-model.png`](docs/01-proposal/images/domain-model.png)** / **[`.svg`](docs/01-proposal/images/domain-model.svg)** / **[`.mmd`](docs/01-proposal/images/domain-model.mmd)** — Larman (Ch. 9) Conceptual Domain Model Class Diagram

---

## Technology Stack

- **Language:** Java 17 (compiled with `--release 17`, compatible with JDK 17–25)
- **Framework:** Spring Boot 3.5.16 (`spring-boot-starter-web`, `spring-boot-starter-thymeleaf`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`, `thymeleaf-extras-springsecurity6`)
- **Security:** Spring Security 6 form login, CSRF protection on all state-changing forms, RBAC (`ROLE_LIBRARIAN`, `ROLE_MEMBER`), `BR-011` `SUSPENDED` circulation guard, and BCrypt (`$2a$10$...`) credentials in `account_credentials` (`DEC-29`)
- **UI & Offline Compliance (`NFR-004`):** Server-rendered Thymeleaf templates (`25` templates) + local `lms.css`, `sidebar.js`, & `favicon.svg` (zero external CDNs, fonts, or JS bundles); Stitch MCP prototypes stored in `docs/03-design/ui/`
- **Design Patterns:** GoF State (`edu.adu.lms.domain.state`: `BookCopyState` 5×5 copy lifecycle matrix, `DEC-30`), GoF Observer (`BookReturnedEvent` / `BookReturnedEventListener`, `DEC-31`), Specification (`BookSpecifications`, `MemberSpecifications`), Repository/Service layering (`spring.jpa.open-in-view=false`)
- **Database:** H2 Database (persistent file mode at `./data/db/lms` for local runtime; isolated in-memory mode for automated tests)
- **Testing:** JUnit 5 + Mockito + AssertJ (`280` Pure Unit + `243` Integration/Slice = `523` Surefire) + Selenium WebDriver 4.31.0 (`28` Failsafe system/NFR tests via `-Psystem`) + Python `unittest` (`80` Seed v2 validation tests)
- **Build Tool:** Apache Maven 3.9.16 (includes Maven Wrapper `mvnw` / `mvnw.cmd`)

---

## Repository Structure

```text
LibraryManagementSystem/
├── HW05_MVP_Sprint3.pdf                 # Root-level consolidated HW05 Sprint 3 / MVP v1.0 PDF
├── HW04_Sprint2.pdf                     # Root-level consolidated HW04 Sprint 2 submission PDF
├── HW03_Sprint1.pdf                     # Root-level consolidated HW03 Sprint 1 submission PDF (v1.1)
├── HW02_Inception_Agile.pdf             # Root-level consolidated HW02 submission PDF (v1.0)
├── HW01_Problem_Solution_DomainModel.pdf # Root-level consolidated HW01 submission PDF (v1.2)
├── AGENTS.md                            # Permanent AI agent & engineering governance rules
├── Dockerfile / .dockerignore           # Multi-stage Docker build for Render live demo (tracks main, DEC-32)
├── README.md                            # Project overview, run guide, demo logins, deliverables
├── pom.xml                              # Maven build configuration
├── mvnw / mvnw.cmd                      # Maven Wrapper scripts
├── docs/
│   ├── 00-course/                       # Course guidelines and assignment rubrics
│   ├── 01-proposal/                     # HW01 Problem Description, Solution Outline & Domain Model (v1.2)
│   ├── 02-inception/                    # HW02 UP Inception, Agile Backlog & TRELLO_BOARD.md (§7-§13)
│   ├── 03-design/                       # DOMAIN_MODEL_V1.md, SPRINT1/2/3_SSD.md, SPRINT1/2/3_DCD.md, images/ (25 .mmd/.svg/.png), SPIKE_LMS-008.md
│   │   └── ui/                          # 22 Stitch UI prototypes & UI_GUIDE.md
│   ├── 05-testing/                      # HW05 TEST_PLAN.md, TRACEABILITY_MATRIX.md, DEFECT_REPORT.md
│   ├── 04-sprints/
│   │   ├── sprint-1/                    # HW03_Sprint1.{md,pdf}, LIVE_DEMO.md, SPRINT_BACKLOG.md, REVIEW.md, RETROSPECTIVE.md, images/trello-end.png
│   │   ├── sprint-2/                    # HW04_Sprint2.{md,pdf}, SPRINT_BACKLOG.md, REVIEW.md, RETROSPECTIVE.md, images/{burndown,trello-start/mid/end}
│   │   └── sprint-3/                    # HW05 SPRINT_BACKLOG.md, USER_MANUAL.md, DEMO_SCRIPT.md, REVIEW.md, RETROSPECTIVE.md, images/{charts,trello,ui}
│   └── process/
│       ├── PROJECT_STATE.md             # Current phase, completed work, decisions, next steps
│       └── ai-usage-log.md              # Complete audit log of AI-assisted tasks
├── data/
│   └── seed/                            # Reproducible Open Library + synthetic Seed v2 JSON datasets
├── tools/
│   ├── agile/                           # Backlog validator, reconciliation & chart generators (make_burndown.py, make_sprint3_charts.py)
│   ├── data/                            # Reproducible seed data pipeline scripts & 80 unit tests
│   ├── export-pdf.py / .ps1             # Generalized leak-free Markdown-to-PDF exporter
│   ├── set-author.ps1 / .sh / .cmd      # Sets repository-local Git author (ibrahim | omer)
│   └── package.ps1 / .py / .cmd         # Builds homework zip: cse305_hwNN_231805033_231805026.zip
└── src/
    ├── main/
    │   ├── java/edu/adu/lms/            # 142 Java classes (domain, state, repository, seed, security, catalog, admin, circulation, web)
    │   └── resources/                   # 25 Thymeleaf templates, 3 offline static assets (lms.css, sidebar.js, favicon.svg), application.properties
    └── test/
        ├── java/edu/adu/lms/            # 97 Java test/helper classes (523 Surefire + 28 Selenium/NFR Failsafe = 551 tests)
        └── resources/                   # Test-specific configuration (lms.seed.enabled=false)
```

---

## Getting Started

### 1. Select Active Author (Shared Workspace Rule)
Before creating any Git commit, configure repository-local authorship for the active team member:

```powershell
# Windows (PowerShell):
.\tools\set-author.ps1 ibrahim
.\tools\set-author.ps1 omer
```

Linux/Bash equivalent: `tools/set-author.sh ibrahim` / `tools/set-author.sh omer`.

### 2. Run Automated Tests & Backlog Validation

The submission ZIP excludes the raw catalog cache and Git history. One optional Python cache check skips and the validator omits the historical comparison. The application uses the included seed files.
All checks run 100% offline:

```powershell
# Windows (PowerShell) — Unit + Integration (523 tests):
mvn.cmd -B test
# System / E2E + NFR Selenium WebDriver 4 (headless, 28 tests):
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem
# Live visible-browser demo mode (slowMo = 400 ms):
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=400"
python -m unittest discover -s tools/data/tests
python tools/agile/validate_backlog.py
```

- **Current verified baseline (`2027-01-01`):**
  - `mvn.cmd -B test` → **`523/523` Surefire tests passing** (`280` Pure Unit + `243` Integration/Slice across `90` classes)
  - `mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem` → **`28/28` Selenium/NFR tests passing** (`ST-01`..`ST-28`)
  - **ROI Test Pyramid:** **`280 Pure Unit > 243 Integration > 28 System = 551/551` automated Maven tests**
  - `python -m unittest discover -s tools/data/tests` → **`80/80` tests passing**
  - `python tools/agile/validate_backlog.py` → **`OVERALL: PASS`**
- Linux equivalent: `./mvnw -q test` and `python3 -m unittest discover -s tools/data/tests`.

> **VM-only workaround:** Inside a remote Linux VM where the JDK has an empty truststore and outbound HTTPS goes through a proxy, use `tools/mvnw-vm.sh -q test`. On standard Windows/Linux workstations, use `.\mvnw.cmd` or `./mvnw` directly.

### 3. Run the Application Offline (H2 + Seed v2)
```powershell
.\mvnw.cmd spring-boot:run
```
- **Application URL:** `http://localhost:8080` (redirects to `/login`; after login redirects to `/admin/dashboard` for librarians or `/me/account` for members)
- **Offline H2 Persistence & Seed v2 Auto-Load:** On first startup (`lms.seed.enabled=true`), `SeedStartupRunner` (`@Order(10)`) idempotently loads Seed v2 from `data/seed/` into `./data/db/lms` (`782` books [`779` circulating, `3` `referenceOnly`], `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations) with operational dates shifted to `LocalDate.now()`, followed by `DemoCredentialStartupRunner` (`@Order(20)`) seeding `63` BCrypt (`$2a$10$...`) accounts into `account_credentials` (`data/README.md` §8–§9).
- **H2 Console (`ROLE_LIBRARIAN` only):** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:file:./data/db/lms;AUTO_SERVER=TRUE`, user: `sa`, password: empty)

### 4. Synthetic Demo Login Accounts (`data/README.md` §9)
Login accepts case-insensitive `username`/`email` (librarians) or `memberId`/`email` (members):

| Role / Member Type | Synthetic Accounts | Demo Password | Example Login | Access & Notes |
|---|---|---|---|---|
| `ROLE_LIBRARIAN` | `syn-lib-0001`..`0003` (`3`) | `StaffPass2025!` | `syn-lib-0001` | Full admin (`/admin/dashboard`, `/admin/books/**`, `/admin/members/**`, `/admin/reports/overdue`), desk (`/desk/checkout`, `/desk/return`, `/desk/fines/**`, `/desk/reservations`, `/desk/loans/*/renew`), `/catalog/**`, local `/h2-console` |
| `ROLE_MEMBER` (`STUDENT`) | `SYN-STU-0001`..`0040` (`40`) | `StudentPass2025!` | `SYN-STU-0001` *(active)* / `SYN-STU-0018` *(`SUSPENDED`)* | Quota `3` books (`BR-002`); `SUSPENDED` accounts can view `/me/account` (`BR-011` alert) while circulation routes return `403` |
| `ROLE_MEMBER` (`ACADEMIC_STAFF`) | `SYN-STF-0001`..`0010` (`10`) | `FacultyPass2025!` | `SYN-STF-0001` | Quota `7` books (`BR-002`), `30`-day loan duration |
| `ROLE_MEMBER` (`ADMINISTRATIVE_STAFF`) | `SYN-ADM-0001`..`0010` (`10`) | `AdminStaffPass2025!` | `SYN-ADM-0001` | Quota `3` books (`BR-002`), `30`-day loan duration |

### 5. Package the HW05 Submission Archive
```powershell
.\tools\package.ps1 05
```
Linux/cross-platform equivalent: `python3 tools/package.py 05`.

Produces `dist/cse305_hw05_231805033_231805026.zip` with `target/`, `.git/`, `.venv/`, `dist/`, `data/db/`, `data/raw/`, `__pycache__/`, `*.pyc`, and IDE files excluded.
Per CSE305 course policy, **both** team members (`Ibrahim Temur` and `Omer Faruk Kuş`) must upload `cse305_hw05_231805033_231805026.zip` individually from their own personal ADUZEM accounts before the deadline (`2027-01-12 23:59`).

---

## Academic Integrity & Third-Party Notices

- All AI-assisted tasks are logged with human review notes in [`docs/process/ai-usage-log.md`](docs/process/ai-usage-log.md).
- All seed and test datasets are strictly synthetic (`BR-018`).
- `mvnw`, `mvnw.cmd`, and `.mvn/wrapper/maven-wrapper.properties` are generated by the Apache Maven Wrapper Plugin under the Apache License, Version 2.0.
