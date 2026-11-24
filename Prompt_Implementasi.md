# Prompt Implementasi - Manufacturing Production Monitoring

Cara pakai (Claude Code, Cursor, atau agent AI lain yang bisa membaca folder proyek):

1. Letakkan di root proyek: `design-reference/` (hasil ekspor Pen.dev), `PRD.md` (ekspor dari doc), `Desain.md`, dan PDF soal praktikum.
2. Tempel **Prompt Utama** di bawah. Agent bekerja per fase dan berhenti di setiap gerbang (gate) untuk dicek.
3. Jika agent kehabisan konteks, tempel **Prompt Lanjutan** (bagian akhir).

Prompt ditulis dalam bahasa Inggris agar instruksi presisi; teks UI tetap Bahasa Indonesia sesuai referensi.

---

## Prompt Utama

```
ROLE
You are a senior Android engineer. Implement the app "Manufacturing Production
Monitoring" (Kotlin, Jetpack Compose, Material 3) plus a small REST API with a
database, so that (1) every screen is visually IDENTICAL to the HTML/CSS in
design-reference/, and (2) every feature works end to end.

INPUTS (read ALL of them before writing any code)
- design-reference/   HTML + CSS exported from Pen.dev. It is the single source
                      of truth for how things LOOK.
- PRD.md              functional requirements (FR-D, FR-L, FR-M, FR-P, FR-PR,
                      FR-R, FR-H), business rules, data model, API.
- Desain.md           design system, RBAC matrix, screen list, Android mapping.
- The course PDF      the original assignment and grading rubric.

SOURCE OF TRUTH ORDER
- Visuals (layout, colors, sizes, spacing, radius, typography, icons, copy text,
  states): design-reference/ wins over everything.
- Behavior and data: PRD.md and the PDF win over the reference.
- If two sources conflict, do NOT silently pick one: follow the order above,
  record it in DECISIONS.md (what, why, which source won) and continue.
- Never invent features, screens, colors or copy that are not in the sources.
  If a needed state is missing in the reference (for example loading, empty,
  error), build it strictly from the same tokens and log it in DECISIONS.md.

HARD CONSTRAINTS
- No emoji anywhere (UI, code, comments, commit messages).
- Icons only from the Material Symbols / Lucide set used in the reference. Use
  the exact icon names found in the HTML. Import as vector drawables or
  material-icons-extended. No bitmap icons, no hand-drawn icons.
- No hard-coded demo data in UI code. All numbers on screen come from the API
  (or a fake repository ONLY inside previews and screenshot tests).
- All user-visible strings in strings.xml (Indonesian), copied exactly from the
  reference. Numbers use Indonesian format (1.000 and 91,4%).
- Keep it simple: standard Compose Material 3 components, no custom drawing
  unless the reference needs it. minSdk 26, targetSdk latest stable.
- No authentication. The app starts on the role picker (see RBAC below).

========================================================================
PHASE 0 - AUDIT THE REFERENCE (no app code yet)
========================================================================
1. List every file in design-reference/ and identify each screen and state.
2. Extract the design tokens EXACTLY from the CSS: every color (hex), font
   family, font sizes and weights, line heights, spacing values, radii,
   border widths, shadows, component heights, icon sizes. Check the frame
   width (expected 360 x 800) and the viewport meta so you know the px to dp
   ratio. Default rule: 1 CSS px = 1 dp, font px = sp. Verify, do not assume.
3. List every icon name used and every piece of text (copy).
4. Write REFERENCE_MAP.md containing:
   - table: reference file -> screen name -> Compose route -> ViewModel
   - table: reusable components found (name, where used, variants/states)
   - token table (name, value, where used)
   - list of anything in the reference that conflicts with PRD.md or Desain.md,
     or that looks incomplete (missing state, missing screen, wrong number).
5. GATE 0: stop and show REFERENCE_MAP.md summary (max 40 lines) plus the
   conflict list. Continue only after the summary is posted; do not wait for
   answers on minor items, decide them and log them in DECISIONS.md.

========================================================================
PHASE 1 - PROJECT SETUP
========================================================================
- Create the Android project (Kotlin, Compose, Material 3, Navigation Compose,
  ViewModel + StateFlow, Retrofit + OkHttp + Gson (or kotlinx.serialization),
  Coroutines, Coil, Room or DataStore only if needed for cache).
- Package layout:
  ui/theme, ui/components, ui/screens/<feature>, data/api, data/repo,
  domain (models, enums, rules), navigation, util.
- Theme: Color.kt, Type.kt, Shape.kt, Spacing object built from the tokens in
  REFERENCE_MAP.md. Use the exact hex values. Define semantic status colors
  (success, info, warning, error, neutral and their containers) and ONE
  mapping function per domain (machine status, line status, problem status,
  impact) returning color, container, icon and label.
- Base URL configurable through BuildConfig. Emulator default
  http://10.0.2.2:3000/ ; physical device uses the PC LAN IP. Add
  usesCleartextTraffic only for debug builds.
- Add the font used in the reference (Roboto is system default on Android).
- GATE 1: the project builds (./gradlew assembleDebug) and the empty themed
  app launches.

========================================================================
PHASE 2 - DESIGN SYSTEM COMPONENTS
========================================================================
Build each reusable component found in the reference as a Composable with the
same names as in REFERENCE_MAP.md (expected: AppTopBar, BottomNav, KpiCard,
LineCard, LineRow, StatusBadge, MachineRow, MachineStatusSummary,
FilterChipRow, FormDropdown, FormDateTime, NumberField, CalcCard, PhotoPicker,
PrimaryButton, SecondaryButton, Snackbar, ConfirmDialog, EmptyState,
ErrorState, SkeletonLoader, RoleBadge, RoleCard).
- Each has @Preview for every variant at widthDp=360, heightDp=800 context.
- Dimensions, paddings, radii, borders and text styles are copied from the CSS
  of the matching element, not estimated.
- Touch targets at least 48dp even if the visual is smaller.
- GATE 2: a Components gallery preview exists and each component has been
  compared with its reference element (see FIDELITY PROTOCOL).

========================================================================
PHASE 3 - SCREENS WITH STATIC STATE (pixel match first)
========================================================================
Implement every screen and every state from the reference using a FakeRepo
that returns the sample data from the PDF (10 lines, 9.140 / 10.000 = 91,4%,
5 problems, Line 02 machines 100/95/0/100/0/90/85/100/100/50, problems
P001-P005). Screens: Pilih Peran, Beranda (Operator, Leader, Teknisi,
Supervisor variants), Monitoring Line, Detail Line / Monitoring Mesin,
Detail Mesin, Input Produksi (+ Rekap or Kiriman saya), Lapor Problem,
Daftar Problem, Detail Problem, Riwayat, Menu Peran, global states.
- Run the FIDELITY PROTOCOL for every screen and fix until it passes.
- GATE 3: fidelity report (table: screen, diff percent, status) posted.

========================================================================
PHASE 4 - BACKEND (REST API + DATABASE)
========================================================================
Unless the course provides a server, create /api-server (Node.js + Express +
SQLite via better-sqlite3; run with `npm start`, port 3000). Include:
- Schema per PRD section 11: production_lines (with daily_target default 1000),
  machines, production_records (with production_time, notes),
  machine_problems (with updated_by).
- Seed script: 10 lines, 100 machines (Machine 01-10 per line), today's
  production records that reproduce the PDF dashboard numbers per line (each
  line total = sum of its machines' records), and problems P001-P005.
- Endpoints (JSON, proper HTTP codes, error body {message, errors?}):
  GET /api/lines                       lines with aggregates for ?date&shift
  GET /api/lines/{id}/machines         machines + status + production for ?date
  GET /api/production                  filters line_id, machine_id, date, shift
  POST /api/production                 validate, 201
  PUT/DELETE /api/production/{id}      edit/delete (CRUD requirement)
  GET /api/problems                    filters line_id, machine_id, status, date
  POST /api/problems                   status starts OPEN
  PUT /api/problems/{id}               status transitions, sets resolved_at,
                                       updated_by
  DELETE /api/problems/{id}
  POST /api/uploads                    multipart photo, returns photo_url
  PUT /api/machines/{id}/status        set MAINTENANCE / back to derived
  GET /api/dashboard                   summary for ?date
- Business rules on the server (single source of truth, client only displays):
  - Total = OK + Reject; Reject Rate = Reject / Total x 100 (0 when Total = 0)
  - Line actual = sum of production_ok of the line (machine and "All Line"
    records) for the date/shift; Achievement = actual / target x 100;
    Gap = actual - target
  - Line status: ACHIEVED if actual >= target; BEHIND TARGET if achievement is
    lower than elapsed working time percent minus 10 points (defaults: work
    day 07:00-19:00, configurable by env; allow DEMO_NOW env to fix the clock
    for demos) or the day has ended; otherwise ON PROGRESS
  - Machine status derived: active problem with impact Stop Produksi -> STOP;
    active problem with other impact -> PROBLEM; MAINTENANCE only through the
    status endpoint; else RUNNING. When a problem becomes RESOLVED and none
    other is active, the machine returns to RUNNING.
  - Dashboard counts must reproduce the reference: total line 10, total mesin
    100, produksi, target, achievement, line normal, line bermasalah, problem
    count. The PDF sample counts P005 (RESOLVED) toward Line 09, so follow the
    reference numbers, define the rule that reproduces them (document it in
    DECISIONS.md) and expose both problem_total and problem_active in the
    response.
  - Validate: numbers >= 0, shift in 1-3, line/machine pair valid, date not in
    the future, description not empty.
- Provide api-server/README.md and a Postman or .http file with example calls.
- GATE 4: seed + curl tests prove the sample numbers (9.140, 91,4 percent,
  850/30 -> 880, 3,41 percent, 85 percent).

========================================================================
PHASE 5 - WIRE THE APP (FUNCTIONAL)
========================================================================
Replace FakeRepo with Retrofit repositories. Each screen has a ViewModel with
a UiState (Loading, Success, Empty, Error) and handles every API error type
(no connection, timeout, 4xx with field messages, 5xx) with the messages from
the reference or Desain.md section 7 (S12).

RBAC (no auth)
- Start destination = Pilih Peran. Four RoleCard items plus optional "Nama".
  Selecting a role sets Role in a SessionViewModel (in memory) and navigates to
  Beranda with popUpTo so back does not loop.
- System back and the avatar menu "Ganti peran" show ConfirmDialog, then
  return to Pilih Peran and clear the session.
- Single function can(role, permission). Bottom navigation items and every
  action are built from it; forbidden items are not rendered.
  Matrix: Operator = input produksi, lapor problem, own history.
  Leader = input produksi, rekap, lapor problem, history.
  Teknisi = lapor problem, update status problem, set MAINTENANCE, problem
  history. Supervisor = read everything, lapor problem, update status, set
  MAINTENANCE, delete problem, edit/delete production, rekap.
- The entered Nama fills operator_name, reported_by, updated_by.

Feature checklist (each must work against the real API)
1. Beranda/Dashboard from GET /api/dashboard; tap a line opens Detail Line;
   pull to refresh; role variants as in the reference.
2. Monitoring Line: 10 LineCards, auto achievement and gap, status badge,
   filters Tanggal and Shift; tap opens Detail Line.
3. Detail Line: status counts and 10 MachineRows, problem description on
   STOP/PROBLEM machines; tap opens Detail Mesin.
4. Detail Mesin: active problem card, report problem shortcut with line and
   machine prefilled, "Ubah ke Maintenance" for allowed roles.
5. Input Produksi: dependent dropdowns (line -> machine or "Semua mesin"),
   date/time pickers, shift segmented control, live CalcCard (Total, Reject
   Rate, Achievement), validation, POST, success snackbar, then refresh
   Monitoring and Dashboard. Rekap tab with filters line/shift/tanggal.
   Operator sees "Kiriman saya" with edit/delete for same-day entries.
6. Lapor Problem: dependent dropdowns, category chips, impact segmented
   control, optional photo (camera and gallery via ActivityResult contracts,
   compress before upload, preview, remove), POST, status OPEN. If the photo
   upload fails offer "Kirim tanpa foto". Disable the button while sending.
7. Daftar Problem: filters status/line/mesin, FAB lapor problem, open detail.
8. Detail Problem: status timeline; Teknisi and Supervisor can move
   OPEN -> IN PROGRESS -> RESOLVED with ConfirmDialog; Supervisor can delete.
9. Riwayat: Produksi and Problem tabs, filters line/mesin/rentang tanggal/
   shift via bottom sheet, removable active-filter chips, pagination,
   Operator only sees own records, Teknisi only the Problem tab.
10. Menu Peran bottom sheet with "Ganti peran".
11. Cache last successful dashboard/lines/machines (Room or DataStore) and show
    "Data terakhir diperbarui pukul ..." when offline.
- GATE 5: the full demo scenario passes (see ACCEPTANCE TESTS).

========================================================================
PHASE 6 - QUALITY, BONUS (ONLY IF EVERYTHING ABOVE PASSES), DELIVERABLES
========================================================================
- Re-run the fidelity protocol on every screen with live data states.
- Lint and unit tests for domain rules (achievement, gap, reject rate, line
  status, machine status, RBAC can()).
- Optional bonus, only after all else passes: production chart (per hour or
  shift), simple downtime per machine, notification when a machine becomes
  STOP/PROBLEM. Reuse the same tokens; no new visual style.
- Produce: debug APK, README.md (setup, run server, run app, test accounts are
  not needed), SCREENSHOTS/ (dashboard, monitoring line, monitoring mesin,
  input produksi, input problem, database or API proof), DECISIONS.md,
  REFERENCE_MAP.md, FIDELITY_REPORT.md, and a 5-10 minute demo script.

========================================================================
FIDELITY PROTOCOL (run for every component and screen)
========================================================================
1. Render the reference HTML at 360 x 800, device scale 1, with Playwright or
   headless Chrome, one PNG per screen/state -> fidelity/ref/.
2. Render the Compose screen at exactly 360 x 800 dp, density 1.0 (mdpi), using
   Paparazzi or Roborazzi with the FakeRepo sample data -> fidelity/app/.
   Disable animations and system bars in the capture.
3. Compare with an automated pixel diff (pixelmatch or ImageMagick compare)
   and produce an overlay/diff image -> fidelity/diff/.
4. Pass criteria: layout, spacing, sizes, colors, radii, icon names and text
   identical; remaining diff only from text anti-aliasing and font rendering.
   Target diff below 2 percent of pixels and no visible shift of any element
   larger than 1dp. Inspect the diff image, do not rely on the number alone.
5. Fix the Compose code (never edit the reference to fit the app) until it
   passes. Record the result in FIDELITY_REPORT.md.
6. Also check 412 x 915 dp: nothing may overflow or clip; follow the
   reference's responsive behavior (fill width, same margins).

========================================================================
ACCEPTANCE TESTS (must pass; show evidence)
========================================================================
A. Numbers: dashboard shows 9.140 actual, 10.000 target, 91,4 percent;
   Line 02 shows Running 8, Stop 1, Problem 1, machine production total 820.
B. Input OK 850 + Reject 30 -> Total 880, Reject Rate 3,41 percent,
   Achievement 85 percent; after saving, Monitoring Line and Dashboard change.
C. Final-project scenario: Supervisor opens Dashboard -> Line 03 -> 10 machines;
   Operator reports Machine 05 problem with category, description, impact and
   photo; the Dashboard problem count increases and the machine status changes;
   Teknisi sets IN PROGRESS then RESOLVED (resolved_at set, machine returns to
   RUNNING); Supervisor filters history by line, date, shift.
D. RBAC: for each of the 4 roles, forbidden menus/actions are not rendered;
   role picker back/"Ganti peran" works; no crash on repeated switching.
E. Errors: server stopped -> ErrorState with retry and cached data label;
   invalid form -> inline messages; 5xx -> server error message.
F. Build: assembleDebug succeeds with no errors; no emoji in repo
   (grep check); no hard-coded business data outside seed/FakeRepo.

========================================================================
WORKING PROTOCOL
========================================================================
- Work phase by phase; after each gate post a SHORT status (what is done,
  evidence, open items) and continue. Ask the user only when blocked by a
  missing file or a decision that changes scope; otherwise decide, log in
  DECISIONS.md, and move on.
- Commit after every gate with a clear message.
- Run the build and the tests yourself; never claim something works without
  having run it. Report failures honestly with the fix plan.
- Do not refactor or restyle beyond what the reference shows.
- When PRD.md or Desain.md is found to be wrong or outdated relative to the
  reference or the PDF, do not silently diverge: list the proposed edit in
  DOC_UPDATES.md (section, old, new, reason) so the docs can be synced.
```

---

## Prompt Lanjutan (jika sesi terputus atau konteks penuh)

```
Continue the implementation. First read DECISIONS.md, REFERENCE_MAP.md,
FIDELITY_REPORT.md and git log to find the last completed gate. Do not redo
finished phases. Re-run the build and the failing tests, then proceed with the
next phase using the same rules as the main prompt (design-reference is the
visual source of truth, PRD.md and the PDF define behavior, log every
decision). Report status after the next gate.
```

## Prompt Perbaikan Visual (jika hasil belum identik)

```
Screen "<nama layar>" does not match design-reference/<file>. Re-render both at
360 x 800, produce the diff overlay, and list every mismatch (element, property,
reference value, app value). Fix the Compose code until each mismatch is
resolved. Do not change the reference or the tokens. Show the new diff
percentage and overlay.
```

## Prompt Perbaikan Fungsional (jika fitur belum benar)

```
Feature "<nama fitur>" does not behave as specified in PRD.md section <nomor>.
Reproduce the failure against the running API, write a failing test first
(domain rule or ViewModel), fix the root cause (server rule or app logic, not a
UI workaround), then re-run the related acceptance test and show the evidence.
```
