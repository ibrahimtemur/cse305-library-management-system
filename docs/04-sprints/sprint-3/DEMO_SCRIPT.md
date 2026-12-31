<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Skydive-compatible 10-minute presentation and live Selenium visible-browser demo script for ADU Library Management System v1.0 (HW05 Option B).
-->
# Demo Script (Skydive-Compatible) — ADU Library Management System (`v1.0` MVP)

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Presenters:** Ibrahim Temur (`231805033` — Product Owner & QA Lead), Omer Faruk Kuş (`231805026` — Scrum Master & Release Manager)
- **Format:** `10`-minute live Skydive demo (manual walkthrough + optional visible-browser Selenium WebDriver 4 showcase)
- **Mode:** **100% Offline Local** (`http://localhost:8080`, zero external CDNs — `NFR-004`) *or* Public Render Demo (`https://cse305-library-management-system.onrender.com`)

---

## 1. Pre-Demo Checklist (T − 2 Minutes)

- [ ] Clean in-memory or freshly seeded local database (`782` books, `1,706` copies, `60` members, `59` active loans, `47` fines / `26` `UNPAID` = `187.50 TRY`, `22` reservations).
- [ ] Offline local start verified: `.\mvnw.cmd spring-boot:run` *(or Render URL warmed up in advance to avoid Free-tier cold start)*.
- [ ] Two browser profiles/windows ready (or Incognito): one for `ROLE_LIBRARIAN` (`syn-lib-0001` / `StaffPass2025!`) and one for `ROLE_MEMBER` (`SYN-STU-0001` / `StudentPass2025!`).
- [ ] Confirm offline `NFR-004`: open DevTools → Network tab → verify zero external CDN/font requests.
- [ ] Test terminal ready for optional live visible-browser Selenium automation run (Section 3).

---

## 2. Scene-by-Scene 10-Minute Walkthrough

| Scene | Duration | Actor | Route / Action | Demo Data | Narration Cues | Visual Verification |
|---:|---|---|---|---|---|---|
| **1. Intro & Login** | `1:00` | Public | `GET /login` → sign in as `syn-lib-0001` | `syn-lib-0001` / `StaffPass2025!` | Highlight `v1.0` MVP+ (`72/88 pts`, `17/21` stories), offline zero-CDN design (`NFR-004`), BCrypt `account_credentials` (`OPEN-05`). | Redirects to `/admin/dashboard`; identity pill `syn-lib-0001` visible; `© 2026` footer. |
| **2. Operational Dashboard (`LMS-015`)** | `1:00` | Librarian | `GET /admin/dashboard` | Live Seed v2 KPIs | Walk through `782` titles (`779` circ, `3` `referenceOnly`), `1,706` copies across `5` states, `59` active loans (`15` overdue, `12` due soon, `32` on-time), **`187.50 TRY`** unpaid fines (`26` unpaid), `22` open reservations. | Exact KPI cards match DB and `/admin/reports/overdue` identically (`FineSummaryService`). |
| **3. Catalog & Book/Copy Admin (`LMS-004`, `005`)** | `1:00` | Librarian | `GET /catalog` → open a `referenceOnly` book → `/admin/books/{isbn}/copies` | Search `"Algorithms"` or `referenceOnly` filter | Demonstrate hyphenated/plain ISBN search, `REFERENCE ONLY (BR-014)` badge, and GoF `BookCopyState` manual lock on `LOANED`/`RESERVED`/`LOST` copies (`BR-017`). | Copy table displays valid states only; inline badges render properly. |
| **4. Member Mgmt & Live Guard (`LMS-006`)** | `1:00` | Librarian | `GET /admin/members` → inspect `SYN-STU-0018` (`SUSPENDED`) | `SYN-STU-0018` | Show synthetic-only enforcement (`@synthetic.lms.local`, `BR-018`), immutable `memberId`/`memberType` (`REV-S2-001`), and live `BR-011` suspension guard without forced logout. | Profile shows `SUSPENDED` badge, quota `3`, and circulation blocks. |
| **5. Circulation Desk — Checkout & Return (`LMS-007`, `010`)** | `1:30` | Librarian | `GET /desk/checkout` → preview `SYN-STU-0001` + `referenceOnly` copy; then `GET /desk/return` | `SYN-STU-0001`, `referenceOnly` copy, active copy | Preview displays all `10` rules at once (quota `3`/`7`, unpaid fine, overdue loan, `30`-d cooldown, `referenceOnly`). Return closes loan, assesses `0.25 TRY/day` uncapped fine atomically, and fires **GoF Observer** `BookReturnedEvent`. | Rejection banner cites exact `BR-*` rule; return updates copy state cleanly. |
| **6. FIFO Reservations & Hold Expiry (`LMS-017`, `012`)** | `1:15` | Librarian + Member | `GET /desk/reservations` → reserve-on-behalf / `Run Expiry Check`; switch to Member `GET /me/notifications` | Seeded `RES-0001`..`RES-0022` | Explain title-level FIFO queue (`WAITING` never expires), librarian reserve-on-behalf (`POST /desk/reservations`, `UC-08`), `3`-day `READY` hold window (`Clock`-injected), in-app `HOLD_READY` alerts (`CON-004`), and `Cancel` promoting next waiting member. | `22 RECORD(S)` visible with `WAITING` & `READY` pills; `Run Expiry Check` shows `.alert-success`. |
| **7. Fine Settlement (`LMS-011`)** | `1:00` | Librarian | `GET /desk/fines` → open closed-loan `UNPAID` fine (`FINE-0032`) vs. active-loan fine | `FINE-0032` (`2.75 TRY`, `LOST` loan) | Demonstrate `BR-010`: active-loan fine hides Pay/Waive buttons with warning banner; closed-loan fine allows `Mark as PAID` or `Waive Fine` and shows live `BR-011` unblock status. | Clear settlement card and updated status pill. |
| **8. Overdue Report (`LMS-021`)** | `0:45` | Librarian | `GET /admin/reports/overdue` | Live Seed v2 | Confirm exact KPI parity with `/admin/dashboard` (`26` unpaid / `187.50 TRY`), sorted by `overdueDays` desc, with action links to Return & Settle. | Actionable overdue loans and unpaid fines tables align with dashboard KPIs. |
| **9. Member Self-Service & Renewal (`LMS-013`, `014`)** | `1:00` | Member | Sign in as `SYN-STU-0001` → `GET /me/account` → resize to `390px` | `SYN-STU-0001` / `StudentPass2025!` | Highlight IDOR-safe `@AuthenticationPrincipal` lookup, `Active Circulation Blocks`, `30`-day cooldowns, once-only renewal (`BR-004`/`BR-005`: `+30d` to `checkout + 60`), and clean `390px` responsive layout (`0 px` overflow). | `1/3` quota, `13.25 TRY` unpaid, overdue badge, `0 px` horizontal overflow at `390px`. |
| **10. Automated Quality Proof & Wrap-up** | `0:30` | QA Lead | Show test summary / run live Selenium snippet (Section 3) | `539/539` Maven + `80/80` Python | Summarize ROI Test Pyramid (`269 Pure Unit > 243 Integration > 27 Selenium/NFR System`), `ST-25` p95 (`67–92 ms <= 2000 ms`), and deferred `v1.1` scope (`LMS-016`, `018`, `019`, `020`). | Green `BUILD SUCCESS` output & visible Chrome automation run. |

---

## 3. Live Visible-Browser Selenium WebDriver 4 Showcase (`-Dselenium.headless=false`)

In PowerShell (note the quotes around `-D` properties containing dots):

```powershell
# Focused 2-test live showcase (~28 seconds, visible Chrome window, 500 ms slow-mo):
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=500" "-Dit.test=FunctionalFlowsSystemIT#st07AuthLoginLogoutHappy+st23DashboardAndReportConsistent"

# Full 27-test system + NFR suite (visible Chrome window):
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=500"
```

### Verified Live Visible-Browser Run (`2027-01-01`)
Executed on Windows 11 Pro (`java 21.0.13.1`, Chrome `148.0.7778.179`, Selenium WebDriver `4.31.0`, in-memory H2 `lms_selenium_system_it`):
- **Command:** `mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=500" "-Dit.test=FunctionalFlowsSystemIT#st07AuthLoginLogoutHappy+st23DashboardAndReportConsistent"`
- **Startup:** `Started FunctionalFlowsSystemIT in 9.243 seconds` · `Seed v2 loaded (782 books, 1706 copies, 60 members, 3 librarians, 164 loans, 47 fines, 22 reservations)` · `Initialized 63 BCrypt synthetic demo credential records`
- **Result:** **`Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 24.80 s — BUILD SUCCESS (Total time: 28.089 s)`**

---

## 4. Fallback / Troubleshooting Notes
- If `.\mvnw.cmd` reports Windows `Erişim engellendi`, invoke system `mvn.cmd` directly.
- If port `8080` is busy, pass `"-Dspring-boot.run.arguments=--server.port=8085"`.
- Headless vs. visible Chrome: omitting `-Dselenium.headless` defaults to `true` (CI/headless safe).
