<!--
  Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
  Student No(s)#: 231805033, 231805026
  General Comments: Public live demo access details, synthetic accounts, known limitations, and Vercel-vs-Render hosting decision for Sprint 1.
-->
# Sprint 1 Live Demo — ADU Library Management System

- **Public Demo URL:** `https://cse305-library-management-system.onrender.com`
- **Hosting Platform:** Render (Free Web Service, Docker runtime)
- **Tracked Git Branch:** `chore/vercel-deploy` (branched from `develop`; `main`, `hw03-v2` tag, `REVIEW.md`, and submitted PDFs are untouched)
- **Container Build:** Root [`Dockerfile`](../../../Dockerfile) (multi-stage Maven 3.9 + Eclipse Temurin 17 JRE build, copying `data/seed` into `/app/data/seed`) + [`.dockerignore`](../../../.dockerignore)
- **Verified Date:** `2026-12-11`

> [!NOTE]
> **Update (`2026-12-20`):** The Render live demo service (`https://cse305-library-management-system.onrender.com`) now tracks **`main`** directly. The temporary branches `chore/vercel-deploy` and `submission-archives` were retired on GitHub in favor of **GitHub Releases** for archived assignment deliverables. The Sprint 1 verification details below are preserved as historical evidence from `2026-12-11`.

---

## 1. Runtime Configuration & Startup Baseline

| Setting | Value / Behavior | Notes |
|---|---|---|
| `SPRING_DATASOURCE_URL` | In-memory H2 (`jdbc:h2:mem:lms;DB_CLOSE_DELAY=-1`) | Ephemeral in-memory database; resets cleanly to Seed v2 on every container start |
| `SPRING_H2_CONSOLE_ENABLED` | `false` | Disables `/h2-console` on the public demo (`HTTP 404` even when authenticated as librarian) |
| `PORT` | Managed by Render | Passed into JVM via `-Dserver.port=${PORT:-8080}` |
| JVM Flags | `-XX:MaxRAMPercentage=75 -XX:+UseSerialGC -XX:TieredStopAtLevel=1` | Tuned for container memory bounds and faster cold startup |
| Startup Seed (`SeedStartupRunner` `@Order(10)`) | `lms.seed.enabled=true`, `lms.seed.location=data/seed` | Loaded `782` books, `1,706` copies, `60` members, `3` librarians, `164` loans, `47` fines, `22` reservations |
| Auth Credentials (`DemoCredentialStartupRunner` `@Order(20)`) | `lms.auth.demo.enabled=true` | Generates `63` BCrypt synthetic credential records (`OPEN-05`) |
| Keep-Awake Monitor | 5-minute UptimeRobot check on `/login` | Temporary monitor active until the Sprint 1 review ends |

---

## 2. Synthetic Demo Accounts

All accounts below are 100% synthetic (`data/README.md` §9, [`HW03_Sprint1.md`](HW03_Sprint1.md), `ASSUMPTION-16`). No real ADU student or staff records exist in the repository or live demo.

| Role / Member Type | Synthetic Accounts | Demo Password | Example Login | Access & Behavior Notes |
|---|---|---|---|---|
| `ROLE_LIBRARIAN` | `syn-lib-0001`..`0003` (`3`) | `StaffPass2025!` | `syn-lib-0001` | Full catalog CRUD (`/admin/books/**`), copy lifecycle, `/catalog/**`, `/admin/dashboard` (`/h2-console` disabled on public demo) |
| `ROLE_MEMBER` (`STUDENT`) | `SYN-STU-0001`..`0040` (`40`) | `StudentPass2025!` | `SYN-STU-0001` *(active)* / `SYN-STU-0018` *(`SUSPENDED`)* | Quota `3` books (`BR-002`); `SUSPENDED` members view `/me/account` (`BR-011` alert) while circulation endpoints return `403` |
| `ROLE_MEMBER` (`ACADEMIC_STAFF`) | `SYN-STF-0001`..`0010` (`10`) | `FacultyPass2025!` | `SYN-STF-0001` | Quota `7` books (`BR-002`), `30`-day loan duration |
| `ROLE_MEMBER` (`ADMINISTRATIVE_STAFF`) | `SYN-ADM-0001`..`0010` (`10`) | `AdminStaffPass2025!` | `SYN-ADM-0001` | Quota `3` books (`BR-002`), `30`-day loan duration |

---

## 3. Known Limitations

1. **Free-tier idle sleep (~15 min):** Render Free Web Services spin down after roughly 15 minutes without HTTP traffic. During the Sprint 1 review window, a 5-minute UptimeRobot ping on `/login` keeps the instance warm.
2. **Slow cold start (1–2 minutes):** Once spun down, the first request must wait for container boot, Spring Boot 3.5 startup, Seed v2 ingestion (`782` books / `1,706` copies), and `63` BCrypt password hashes.
3. **Ephemeral in-memory H2 state:** Any books, copies, or status changes created during a live demo session live only in RAM and reset to the Seed v2 baseline on every restart or redeploy.
4. **Branch-coupled deployment:** The live demo tracks branch `chore/vercel-deploy` rather than `main` (`hw03-v2`), keeping the HW03 submission release frozen.
5. **H2 console disabled:** `/h2-console` is explicitly turned off (`SPRING_H2_CONSOLE_ENABLED=false`) for public security.
6. **Sprint 1 scope only:** Sprint 2 circulation links in the librarian sidebar (`/admin/members`, `/desk/checkout`, `/desk/return`, `/desk/fines`) are not implemented yet and return `404` if navigated directly.

---

## 4. Platform Note: Vercel Container Runtime vs. Render (`DEC-32`)

Vercel's Container runtime (beta) was tested first on `chore/vercel-deploy` (see [`DEC-32`](../../process/PROJECT_STATE.md#3-architectural--process-decisions)):
- Both the Vercel **Container** preset (with `Dockerfile.vercel` renamed to `Dockerfile`) and a `vercel.json` `services` declaration failed during deployment with `"Container service must specify an entrypoint"`.
- Switching to the **Other** preset completed the build in `32 ms` without running Docker and served HTTP `404`.
- As the approved fallback, the same root `Dockerfile` was deployed to a **Render Free Web Service (Docker)** with zero modifications to `src/`, achieving a clean build and startup.
- After confirming the Render deployment, the unused `vercel.json` file from the Vercel trial was removed and the `Dockerfile` header comment was simplified for Render/Docker.

---

## 5. Live Endpoint Verification (`2026-12-11`)

Verified via `curl.exe` against `https://cse305-library-management-system.onrender.com`:

| Check | Result |
|---|---|
| `GET /login` | `HTTP 200` (`Sign In — ADU Library Management System`, `1.49 s` warm) |
| Unauthenticated `GET /catalog` | `HTTP 302` → `/login` (RBAC active) |
| Unauthenticated `GET /h2-console` | `HTTP 302` → `/login` |
| `POST /login` as `SYN-STU-0001` (CSRF + session) | `HTTP 200` → `/me/account` (`My Account — ADU Library Management System`) |
| Authenticated `GET /catalog` (`SYN-STU-0001`) | `HTTP 200` (`Catalog — ADU Library Management System`, `20` paginated book links on page 1) |
| `POST /login` as `syn-lib-0001` | `HTTP 200` → `/admin/dashboard` (`Librarian Dashboard — ADU Library Management System`) |
| Authenticated `GET /h2-console` (`syn-lib-0001`) | `HTTP 404` (confirmed disabled) |
