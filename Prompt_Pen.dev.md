# Prompt untuk AI Pen.dev - Manufacturing Production Monitoring

Cara pakai:

1. Lampirkan atau tempel isi `Desain.md` sebagai konteks (bagian 4 token, bagian 5 komponen, bagian 7 layar).
2. Jalankan **Prompt 0** terlebih dahulu (fondasi: token, komponen, ikon).
3. Jalankan Prompt 1 sampai 10 satu per satu, periksa hasil sebelum lanjut.
4. Jalankan **Prompt 11** (prototipe) dan **Prompt 12** (audit akhir).

Prompt ditulis dalam bahasa Inggris agar instruksi lebih presisi; seluruh teks pada antarmuka tetap Bahasa Indonesia.

---

## Prompt 0 - Fondasi (jalankan pertama)

```
You are a senior mobile product designer. Design an Android mobile app called
"Manufacturing Production Monitoring" for a factory with 10 production lines,
each with 10 machines (100 machines total). The UI language is Indonesian.

HARD CONSTRAINTS
- Minimalist, clean, and user-friendly. Material Design 3 conventions.
- NO emoji anywhere (UI text, layer names, sample data).
- NO illustrations or bitmap images. Use only vector icons from the
  Material Symbols (Outlined) library. If unavailable, use Lucide.
  Never draw custom icons.
- Frame: 360 x 800 (Android). 4dp spacing grid. Screen margin 16.
- Font: Roboto only. Sizes: display 32, headline 22, title 16, body 14, label 12.
- No gradients, no heavy shadows. Cards use 1dp border #D9DDE3, radius 12.
  Inputs and buttons radius 8, badges and chips pill radius 16.
- Minimum touch target 48dp. Button height 48, input height 56,
  top bar 56, bottom navigation 64.
- Every status must show icon + text label + color (never color only).
- Everything must be buildable with standard Jetpack Compose Material 3
  components, no exotic custom components.

COLOR TOKENS (create as variables/styles)
primary #1F4E9C, on-primary #FFFFFF, primary-container #DCE6F7,
background #F6F7F9, surface #FFFFFF, outline #D9DDE3,
text-primary #111827, text-secondary #5B6472, text-disabled #9AA3AF.
Semantic: success #1B7F3B (container #E3F4E8), info #1565C0 (#E3EEFB),
warning #B45309 (#FDF0DC), error #B3261E (#FBE5E3), neutral #4B5563 (#ECEEF2).

STATUS MAPPING
Machine: RUNNING=success+play_circle, STOP=error+stop_circle,
PROBLEM=warning+warning, MAINTENANCE=neutral+build.
Line: ACHIEVED=success+check_circle, ON PROGRESS=info+pending,
BEHIND TARGET=error+trending_down.
Problem: OPEN=error+error, IN PROGRESS=warning+schedule, RESOLVED=success+task_alt.
Impact: Stop Produksi=error+block, Reduced Speed=warning+speed, Minor=neutral+info.
Achievement color: 100 percent or more = success, 85 to 99 = warning,
below 85 = error.

ROLES (RBAC, NO authentication): the app starts on a role picker screen with
four role cards (Operator, Leader, Teknisi, Supervisor) and an optional "Nama"
field. Picking a role opens that role's Beranda. The back button on Beranda and
an "Ganti peran" action in the avatar menu return to the role picker.
Bottom navigation per role (hide items the role cannot access, do not disable):
- Operator: Beranda, Monitoring, Input, Riwayat
- Leader: Beranda, Monitoring, Input, Problem, Riwayat
- Teknisi: Beranda, Monitoring, Problem, Riwayat
- Supervisor: Beranda, Monitoring, Problem, Riwayat
Account is opened from an avatar in the top bar.

TASK NOW
1) Create color and text styles from the tokens above.
2) Create reusable components WITH VARIANTS: AppTopBar, BottomNav (4 role
   variants), KpiCard, LineCard, LineRow, StatusBadge (all statuses above),
   MachineRow, MachineStatusSummary, FilterChipRow, FormDropdown, FormDateTime,
   NumberField, CalcCard, PhotoPicker (empty/filled), PrimaryButton,
   SecondaryButton, Snackbar, ConfirmDialog, EmptyState, ErrorState,
   SkeletonLoader, RoleBadge, RoleCard.
3) Use clear component names exactly as listed. Do not create screens yet.
```

---

## Prompt 1 - Pilih Peran dan Menu Peran

```
Using the existing components and tokens, design two screens (360x800).
There is NO login, no username, no password.

S01 Pilih Peran: app name at top (text only, no logo image), subtitle
"Pilih peran Anda", an optional "Nama" text field (default = role name), and
four RoleCard items stacked vertically, each with a library icon, role name and
one-line duty:
- Operator (person): "Input produksi dan lapor problem"
- Leader (groups): "Input produksi, rekap, dan pantau line"
- Teknisi (engineering): "Tangani problem dan ubah status"
- Supervisor (supervisor_account): "Pantau seluruh line dan histori"
Tapping a card opens that role's Beranda directly (no extra "Masuk" button).

S11 Menu Peran (bottom sheet opened from the avatar in the top bar): name,
RoleBadge, a short "Hak akses" list (4 short lines) and a secondary button
"Ganti peran" (switch_account icon). Show variants for all four roles. Also
create a ConfirmDialog "Kembali ke pilih peran?" with actions "Batal" and
"Ganti peran" (shown when the system back button is pressed on Beranda).
```

## Prompt 2 - Beranda per peran

```
Design S02 Beranda in four role variants.

Supervisor and Leader (full dashboard):
- Top bar title "Dashboard", subtitle with today's date, avatar at right.
- Chip "Hari ini".
- 2x2 KpiCard grid: "Produksi hari ini" 9.140, "Target" 10.000,
  "Achievement" 91,4% (colored per achievement rule), "Problem aktif" 5.
- A compact row of four small stats: Total line 10, Total mesin 100,
  Line normal 6, Line bermasalah 4.
- Section "Per line": 10 LineRow items with name, actual/target, achievement
  percent colored, and problem count. Use this data:
  Line 01 950/1.000 95% 0; Line 02 820/1.000 82% 2; Line 03 1.020/1.000 102% 0;
  Line 04 900/1.000 90% 1; Line 05 750/1.000 75% 1; Line 06 980/1.000 98% 0;
  Line 07 870/1.000 87% 0; Line 08 1.050/1.000 105% 0; Line 09 920/1.000 92% 1;
  Line 10 880/1.000 88% 0.
- Section "Problem aktif": 3 latest problem cards and a "Lihat semua" link.
- Bottom navigation per role.

Teknisi variant: put "Problem aktif" first (OPEN then IN PROGRESS), then compact KPIs.

Operator variant: greeting with RoleBadge, two large action buttons
"Input Produksi" (edit_note icon) and "Lapor Problem" (report_problem icon),
one achievement summary card, and a "Kiriman saya" list with 3 recent entries.

Also create state variants: loading (SkeletonLoader), error (ErrorState with
"Coba lagi"), and offline banner "Data terakhir diperbarui pukul 08.15".
```

## Prompt 3 - Monitoring Line

```
Design S03 Monitoring Line. Top bar "Monitoring Line" with filter chips for
Tanggal and Shift. Show a vertical scroll list of 10 LineCard items
(Line 01 to Line 10). Each card: line name + StatusBadge; achievement
progress bar with percent; three columns Target, Aktual, Gap (negative gap in
error color); a footer "10 mesin" and "n bermasalah" with a warning icon when
n > 0. Use the same data as the dashboard. Assign statuses: Line 03 and 08 =
ACHIEVED; Line 02, 05, 07 = BEHIND TARGET; others = ON PROGRESS.
Include an empty state and an error state. All roles can view this screen.
```

## Prompt 4 - Detail Line dan Monitoring Mesin

```
Design S04 Detail Line (example: Line 02) and S05 Detail Mesin.

S04: back button, title "Line 02", summary block (Target 1.000, Aktual 820,
Gap -180, Achievement 82%, StatusBadge). Then MachineStatusSummary with four
counts. Use this data: Machine 03 = STOP, Machine 05 = PROBLEM, all others
RUNNING (so Running 8, Stop 1, Problem 1, Maintenance 0). Then 10 MachineRow
items Machine 01 to 10 with production values 100, 95, 0, 100, 0, 90, 85, 100,
100, 50. For STOP and PROBLEM rows show one line of problem description
("Sensor tidak mendeteksi produk", "Motor conveyor panas").

S05: machine name + line, large StatusBadge, production today, a card
"Problem aktif" (category, description, impact chip, status badge, reporter,
time, photo thumbnail), short history list. Buttons: "Lapor Problem" (all roles).
For Teknisi and Supervisor variant also show "Ubah ke Maintenance".
```

## Prompt 5 - Input Produksi dan Rekap

```
Design S06 Input Produksi (roles: Operator, Leader) as a single scrolling form
with a sticky bottom primary button "Simpan":
Line (dropdown), Mesin (dropdown: Machine 01-10 or "Semua mesin"),
Tanggal and Jam (side by side), Shift (segmented: Shift 1, Shift 2, Shift 3),
Produksi OK and Reject (side by side numeric fields), a read-only CalcCard
showing Total output, Reject rate, Achievement (sample: OK 850, Reject 30,
Total 880, Reject rate 3,41%, Achievement 85%), Nama operator (prefilled),
Catatan (optional multiline).
Add variants: validation errors under fields, saving (button loading),
success snackbar "Data produksi tersimpan".

Add a second tab "Rekap" for Leader/Supervisor: filters Line, Shift, Tanggal,
a total summary at top, and a list of records. For Operator the second tab is
"Kiriman saya" (own entries only, with edit and delete icons for same-day
entries).
```

## Prompt 6 - Lapor Problem

```
Design S07 Lapor Problem (all roles). Fields: Line, Nomor mesin (depends on
line), Tanggal/Waktu kejadian (default now), Kategori as selectable chips
(Electrical, Mechanical, Sensor, Quality, Other), Deskripsi (required
multiline), Dampak as segmented control (Stop Produksi, Reduced Speed, Minor),
Pelapor (prefilled, read-only), Foto (optional PhotoPicker: empty state with
photo_camera icon and "Tambah foto"; filled state with thumbnail and delete
icon). Show an info row "Status awal: OPEN". Sticky bottom button "Kirim
Laporan". Variants: validation error, sending, success snackbar, photo upload
failed with option "Kirim tanpa foto". Opening from a machine detail should
prefill Line and Mesin (show this variant with Line 03 / Machine 05).
```

## Prompt 7 - Daftar dan Detail Problem

```
Design S08 Daftar Problem and S09 Detail Problem.

S08: FilterChipRow (Status, Line, Mesin; chip "Filter" opens a bottom sheet
with Line, Mesin, Status). List of problem cards with ID, "Line 02 / Machine 03",
short description, StatusBadge, impact chip, time. Add FAB "Lapor Problem"
(add icon). Sample data: P001 L02-M03 "Sensor tidak mendeteksi produk" Stop
OPEN; P002 L02-M05 "Motor conveyor panas" Stop IN PROGRESS; P003 L04-M07
"Tekanan pneumatik rendah" Reduced Speed OPEN; P004 L05-M02 "Hasil produk
tidak sesuai" Minor OPEN; P005 L09-M04 "Mesin mengalami vibrasi" Stop RESOLVED.

S09: full details, photo, and a simple vertical status timeline.
RBAC variants:
- Teknisi and Supervisor: primary button "Mulai Tangani" when OPEN, or
  "Tandai Selesai" when IN PROGRESS, each with a ConfirmDialog.
- Supervisor additionally has a "Hapus" action (error text button).
- Operator and Leader: read-only, no action buttons.
```

## Prompt 8 - Riwayat

```
Design S10 Riwayat with two tabs: "Produksi" and "Problem" (Teknisi sees only
"Problem"). Filter chips for Line, Mesin, Rentang tanggal, Shift, opening a
bottom sheet; show active filters as removable chips. Lists with clear row
layout (date, line, machine, shift, values or status). Operator variant shows
only own records with a note "Menampilkan data milik Anda". Include empty state
and loading-more indicator at the end of the list.
```

## Prompt 9 - State global dan RBAC

```
Create a "States" page showing: skeleton loading for list and dashboard,
EmptyState (icon + title + description) for problems, history, and
recap, ErrorState for network ("Tidak dapat terhubung ke server" with
wifi_off and "Coba lagi"), server error ("Terjadi kesalahan pada server.
Coba lagi nanti."). Also create ConfirmDialog examples: ubah status, hapus,
keluar, ubah ke Maintenance.
```

## Prompt 10 - Tema gelap (opsional)

```
Create a dark theme variant of the tokens (Material 3 dark scheme): background
#111418, surface #1A1D23, outline #343A44, text-primary #ECEFF4, text-secondary
#A6AEBB; keep semantic hues but lighten for contrast (success #6FD08C, info
#7DB3F5, warning #F0B36A, error #F2A29C) with dark containers. Apply to
Dashboard, Monitoring Line, and Lapor Problem only.
```

## Prompt 11 - Prototipe

```
Link the frames into interactive prototypes (tap flows) for this scenario:
1. Supervisor: Pilih Peran (tap Supervisor) > Beranda > tap Line 03 > Detail Line (10 mesin).
2. Operator: avatar menu > Ganti peran > Pilih Peran (Operator) > Beranda > Lapor Problem (Line 03, Machine 05) > Kirim > success snackbar.
3. Teknisi: Ganti peran > Pilih Peran (Teknisi) > Problem > P001 > Mulai Tangani > Tandai Selesai.
4. Supervisor: Ganti peran > Pilih Peran (Supervisor) > Riwayat > open filter sheet > apply Line, Tanggal, Shift.
5. Operator: Ganti peran > Pilih Peran (Operator) > Input Produksi > fill OK 850 and Reject 30 > CalcCard shows result > Simpan.
Use standard push transitions between screens and no custom animations.
```

## Prompt 12 - Audit akhir (jalankan terakhir)

```
Audit the entire design file and fix every issue directly:
1. Remove any emoji from text, layer names, and sample data.
2. Replace any non-library icon with a Material Symbols (Outlined) or Lucide icon.
3. Verify all touch targets are at least 48dp, spacing is a multiple of 4,
   and text contrast is at least 4.5:1.
4. Verify every status shows icon + label + color.
5. Verify all screens exist: Pilih Peran, Beranda (4 role variants), Monitoring Line,
   Detail Line, Detail Mesin, Input Produksi + Rekap, Lapor Problem,
   Daftar Problem, Detail Problem, Riwayat, Menu Peran, and global states.
6. Verify the RBAC matrix: Operator and Leader can input production; only
   Teknisi and Supervisor can change problem status and set Maintenance;
   only Supervisor can delete problems; Teknisi has no production input or
   production history; hidden actions are not rendered.
7. Verify sample data matches: total 9.140 of 10.000 = 91,4%, 5 problems,
   OK 850 + Reject 30 = 880, reject rate 3,41%, achievement 85%.
8. Verify every component is a reusable component with variants and named as
   in the component list.
Report a short checklist of what was fixed.
```

---

## Prompt Ringkas Satu Kali (jika hanya boleh satu prompt)

```
Design a minimalist Android app (Material 3, 360x800, Roboto, 4dp grid, no
emoji, vector icons only from Material Symbols or Lucide, no illustrations)
named "Manufacturing Production Monitoring" for a factory with 10 lines x 10
machines. UI text in Indonesian. Roles with RBAC: Operator (input production,
report problems), Leader (production input and recap, monitoring), Teknisi
(update problem status, set machine to Maintenance), Supervisor (everything
read-only plus update status, delete problem, recap). Hide actions a role
cannot use.

Screens: Pilih Peran (role picker, no login, back button returns here); Beranda dashboard (KPI: produksi hari ini 9.140, target 10.000,
achievement 91,4%, problem aktif 5; list of 10 lines with actual, target,
achievement, problems; tap opens line detail); Monitoring Line (10 cards:
target, aktual, gap, achievement, status ACHIEVED / ON PROGRESS / BEHIND
TARGET, jumlah mesin, mesin bermasalah); Detail Line (status counts and 10
machines with RUNNING / STOP / PROBLEM / MAINTENANCE, production, problem
description); Detail Mesin; Input Produksi (line, mesin, tanggal, shift, jam,
OK, reject, operator, catatan, automatic total, reject rate, achievement) with
Rekap by line/shift/date; Lapor Problem (line, mesin, waktu, kategori
Electrical/Mechanical/Sensor/Quality/Other, deskripsi, dampak Stop
Produksi/Reduced Speed/Minor, pelapor, optional foto, status OPEN);
Daftar and Detail Problem with status update OPEN > IN PROGRESS > RESOLVED;
Riwayat with filters (line, mesin, tanggal, shift); Menu Peran with "Ganti
peran"; and states (loading, empty, network error, server error).

Colors: primary #1F4E9C; success #1B7F3B; info #1565C0; warning #B45309;
error #B3261E; neutral #4B5563; background #F6F7F9; surface #FFFFFF;
outline #D9DDE3. Every status uses icon + label + color. Build reusable
components with variants that map to Jetpack Compose Material 3. Add prototype
links for: supervisor views Line 03, operator reports Machine 05 problem,
teknisi resolves it, supervisor filters history.
```
