<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Final v1.0 ChatGPT Skydive + NVIDIA App recording demo script and live Selenium visible-browser showcase for ADU Library Management System (HW05 Option B).
-->
# Demo Script (Skydive + NVIDIA Recording) — ADU Library Management System (`v1.0` MVP)

## Header Metadata

- **Course:** CSE305 Software Engineering — Adnan Menderes University (ADU)
- **Presenters:** Ibrahim Temur (`231805033` — Product Owner & QA Lead), Omer Faruk Kuş (`231805026` — Scrum Master & Release Manager)
- **Desktop:** ChatGPT Skydive on Windows 11 with NVIDIA App / GeForce Experience.
- **Target recording duration:** `7:30 – 9:00` minutes. Eight scenes total `8:20`, approximately `8:30` with start/end pauses. The HW05 Assignment #5 PDF requires `5–10 minutes`.
- **Mode:** **100% Offline Local** (`http://localhost:8080`, zero external CDNs — `NFR-004`) recommended. Public Render demo: `https://cse305-library-management-system.onrender.com`.

## NVIDIA Recording Control Protocol

1. **Start recording:** Press **`Alt+F9`** directly. Fallback: **`Alt+Z`** → **Record** → **Start**. Wait **`2` seconds** after the NVIDIA recording indicator appears before acting.
2. **Target duration:** Stay within **`7:30 – 9:00` minutes**, inside the mandatory **`5–10 minutes`** in the HW05 Assignment #5 PDF.
3. **Stop & save recording:** After the final visible Selenium **`BUILD SUCCESS`** has remained on screen for **`3` seconds**, press **`Alt+F9`** again. Fallback: **`Alt+Z`** → **Record** → **Stop and Save**.
4. **Recording location & verification:** Check `%USERPROFILE%\Videos\NVIDIA\...` or the configured Gallery folder. Once writing finishes, name the clip `cse305_hw05_demo_v1.0_231805033_231805026.mp4`. Play it back to verify a `5–10` minute duration, clear audio and video, readable Chrome and PowerShell text, and a visible final `BUILD SUCCESS`.

## Pre-Flight Setup

1. In Windows PowerShell at the repository root, choose **one** launch command. Standard local startup is `.\mvnw.cmd spring-boot:run`. For Windows access denied (`Erişim engellendi`), use `mvn.cmd spring-boot:run`. The default H2 database persists on disk. For a clean Seed v2 recording, use this isolated in-memory launch:

   ```powershell
   mvn.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:lms_demo"
   ```

   If `8080` is busy, append `"-Dspring-boot.run.arguments=--server.port=8085"` to the standard command. For the in-memory launch, add ` --server.port=8085` inside the existing quoted argument. Use `http://localhost:8085` throughout.
2. Maximize Chrome at `http://localhost:8080`. Prefer local offline startup for deterministic Seed v2 data and zero Render cold start. Before going offline, rehearse with cached Maven dependencies and a working Chrome driver. Verify desktop capture includes both Chrome and PowerShell, check the microphone, and silence notifications.
3. Verify **Seed v2** against startup output and the dashboard: `782` books, `1,706` copies, `60` members, `59` active loans, `47` fines / `26` `UNPAID` = `187.50 TRY`, `22` reservations. Sign out and leave `/login` ready.
4. Position a second Windows PowerShell window at the repository root for Scene 8. Enlarge the font, stage the matching three-test command below without pressing Enter, and keep the app terminal separate.

### Synthetic accounts (`BR-018`)

| Account | Role | Username | Password |
|---|---|---|---|
| Librarian | `ROLE_LIBRARIAN` | `syn-lib-0001` | `StaffPass2025!` |
| Active Student | `ROLE_MEMBER` | `SYN-STU-0001` | `StudentPass2025!` |
| Suspended Student | `ROLE_MEMBER` | `SYN-STU-0018` | `StudentPass2025!` |

## Deterministic Scene-by-Scene Table

Allow `8:20` for the scenes and about `10` seconds for the opening and closing pauses. The final three-second hold counts toward the closing pause.

| Scene | Duration | Actor | Route / Action | Exact Data / Inputs | Narration / Key Points | Expected Visual Verification |
|---|---|---|---|---|---|---|
| 1. Login and dashboard | `0:45` | Librarian | At `/login`, fail once, then sign in to `/admin/dashboard`. | `syn-lib-0001` + `IncorrectPass!`, then `syn-lib-0001` / `StaffPass2025!` | The generic error protects account details. Read the `LMS-015` baseline aloud. | "Invalid username or password" followed by `782` titles, `1,706` copies, `59` active loans, `26` unpaid / `187.50 TRY`. |
| 2. Catalog and copies | `0:50` | Librarian | Search `/catalog`, clear the query, filter **Reference Only**, open the detail, then **Manage Copies** → `/admin/books/{isbn}/copies`. | Search "Algorithms", then select `referenceOnly` title **World War II**, barcode `LMS-COPY-2010`. | `LMS-004` search and `LMS-005` copy management. GoF `BookCopyState` locks manual changes for `LOANED`, `RESERVED` and `LOST` copies. | Point to the `BR-014` reference badge and the copy table. Keep the barcode for Scene 4. |
| 3. Member safeguards | `0:45` | Librarian | Open `/admin/members` and inspect the student profile without saving changes. | `SYN-STU-0018` | `LMS-006` keeps `memberId` and `memberType` immutable. Suspension triggers a live `BR-011` circulation block. | Show the `SUSPENDED` badge and student quota `3`. |
| 4. Checkout and return | `1:15` | Librarian | On `/desk/checkout` preview the blocked pair, then preview and confirm the eligible pair. On `/desk/return` preview and return the newly borrowed copy. | `SYN-STU-0001` + `LMS-COPY-2010`, then `SYN-STU-0015` + `LMS-COPY-1001`. If needed, use another eligible synthetic member and available circulating copy. | `LMS-007` checks quota, arrears, overdue loans, cooldown and copy eligibility. `LMS-010` calculates `0.25 TRY/day` overdue atomically and publishes GoF Observer `BookReturnedEvent`. | Show `BR-014` for the `referenceOnly` copy, successful preview, checkout and same-day return receipts. Explain that returning a renewed loan adds a `BR-006` cooldown receipt. |
| 5. FIFO holds | `1:00` | Librarian | Open `/desk/reservations`. Point out the reserve-on-behalf form (`POST /desk/reservations`), then run **Run Hold Expiry Check** via **Run Expiry Check** (`POST /desk/reservations/expire`). | Show `22 RECORD(S)` and `WAITING` / `READY` pills before the check. Leave the form unsubmitted. | `LMS-017` and `LMS-012` use title-level FIFO. Only ready holds have a three-day pickup window. Explain staff assistance under `UC-08` / `REV-S3-012`. | Hold on the `.alert-success` banner beginning "Hold expiry check complete". |
| 6. Fines and report | `1:00` | Librarian | In `/desk/fines` compare two `UNPAID` fines without settling either. Open `/admin/reports/overdue`. | Active loan `FINE-0033`, then closed `LOST` loan `FINE-0032` (`2.75 TRY`). | `LMS-009` and `LMS-011` protect settlement. Compare `LMS-021` with Scene 1. | `BR-010` warning hides Pay/Waive on the active loan. **Mark as PAID** and **Waive Fine** appear for the closed loan. Verify `26` unpaid / `187.50 TRY`. |
| 7. Member and mobile | `1:00` | Member | Sign out (`POST /logout` with CSRF), sign in at `/login`, visit `/me/account` and `/me/notifications`. Open DevTools → Network, reload, then toggle device mode and open the drawer. | `SYN-STU-0001` / `StudentPass2025!`, viewport about `390px`. | `LMS-013` shows **Active Loans** and **30-Day Post-Renewal Cooldowns**. Explain once-only renewal (`LMS-014`) and in-app `HOLD_READY` alerts (`LMS-017`). Transition with “550 automated Maven tests: 280 pure unit, 243 integration, 27 Selenium system tests”. | Show notifications or the empty inbox if no hold is ready. Verify `0` external CDN requests (`NFR-004`) and a readable mobile drawer. |
| 8. Live Visible-Browser Selenium WebDriver 4 Execution | `1:45` | QA Lead | Switch to PowerShell, show the focused command below clearly, press Enter and allow Chrome to run unattended. Return to the terminal when Chrome closes. | ST-07, ST-08, ST-23 at `slowMoMs=400`. | Watch successful login/logout, wrong-password rejection and dashboard/report KPI parity. Explain each assertion while the browser runs. | Require the green success summary `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0 — BUILD SUCCESS`. Hold for `3` seconds, then press `Alt+F9`. |

## Selenium WebDriver 4 Commands & Reference Run

**Scene 8.** This branch uses `st08AuthWrongPasswordRejected` for ST-08. Run the following PowerShell command and confirm all three tests ran.

```powershell
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=400" "-Dit.test=FunctionalFlowsSystemIT#st07AuthLoginLogoutHappy+st08AuthWrongPasswordRejected+st23DashboardAndReportConsistent"
```

**Full 27-test visible system and NFR suite** for rehearsal outside the recording:

```powershell
mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=400"
```

Suite context: **`550/550` automated Maven tests** (`280` Pure Unit + `243` Integration/Slice = `523` Surefire + `27` Selenium WebDriver 4 + NFR Failsafe) + **`80/80` Python Seed v2 tests**. See the [test plan](../../05-testing/TEST_PLAN.md) for layer coverage.

### Previous verified live visible-browser run (`2027-01-01`)

- **Environment:** Windows 11 Pro (`java 21.0.13.1`, Chrome `148.0.7778.179`, Selenium WebDriver `4.31.0`, in-memory H2 `lms_selenium_system_it`)
- **Command:** `mvn.cmd -B test-compile failsafe:integration-test failsafe:verify -Psystem "-Dselenium.headless=false" "-Dselenium.slowMoMs=500" "-Dit.test=FunctionalFlowsSystemIT#st07AuthLoginLogoutHappy+st23DashboardAndReportConsistent"`
- **Startup:** `Started FunctionalFlowsSystemIT in 9.243 seconds` · `Seed v2 loaded (782 books, 1706 copies, 60 members, 3 librarians, 164 loans, 47 fines, 22 reservations)` · `Initialized 63 BCrypt synthetic demo credential records`
- **Result:** **`Tests run: 2, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 24.80 s — BUILD SUCCESS (Total time: 28.089 s)`**

The previous run verified **two tests** only. Scene 8 adds ST-08, the wrong-password negative test. The three-test summary above is the acceptance criterion for the recording.

## Skydive Execution Guardrails & Troubleshooting

- Pause **`2` seconds** on key alerts, validation banners, KPI cards and success receipts. Budget these pauses within each scene.
- Aim for **`7:30 – 9:00`**. Never exceed **`10` minutes**. Rehearse Scene 8 first. If it runs quickly, use the remaining time to explain the three results before the final hold. If a take fails or runs long, discard the take and retry.
- Keep the command readable. Wait **`3` seconds** on the final `BUILD SUCCESS` before pressing **`Alt+F9`**. Confirm the NVIDIA recording indicator disappears and the file in `%USERPROFILE%\Videos\NVIDIA\...` or Gallery grows past 0 bytes and finishes writing.
- **Startup:** If `.\mvnw.cmd` reports access denied, use `mvn.cmd`. If `8080` is busy, use `--server.port=8085` as shown in pre-flight.
- **No visible Chrome:** Omitting the headless property defaults to `-Dselenium.headless=true`. Keep `"-Dselenium.headless=false"` and quote each dotted PowerShell property.
- **Seed v2 reset:** Before repeating checkout, return or expiry actions, stop the demo app with Ctrl+C and restart using the in-memory H2 command. Recheck the baseline. Restarting the default file-backed database preserves prior changes.
