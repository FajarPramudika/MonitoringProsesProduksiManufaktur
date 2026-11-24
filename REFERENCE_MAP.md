# REFERENCE_MAP.md - Manufacturing Production Monitoring

Dokumen audit menyeluruh atas aset desain (`design-reference/`), pemetaan ke Jetpack Compose, token desain, dan resolusi konflik terhadap PRD.md & Desain.md.

---

## 1. Pemetaan Layar (52 Reference Screens) ke Compose Route & ViewModel

| File Referensi | Nama Layar | Compose Route | ViewModel | Peran Akses | Keterangan & State |
|---|---|---|---|---|---|
| `S01_PilihPeran.html` | Pilih Peran | `role_select` | `SessionViewModel` | Semua | Layar pembuka (tanpa auth), 4 RoleCard, input Nama opsional |
| `S02_Beranda_Supervisor.html` | Beranda Supervisor | `home` | `HomeViewModel` | Supervisor | 4 KPI cards, ringkasan 4 status, tabel 10 line, problem aktif |
| `S02_Beranda_Leader.html` | Beranda Leader | `home` | `HomeViewModel` | Leader | 4 KPI cards, ringkasan 4 status, tabel 10 line, problem aktif |
| `S02_Beranda_Teknisi.html` | Beranda Teknisi | `home` | `HomeViewModel` | Teknisi | Problem aktif di atas, disusul KPI ringkas |
| `S02_Beranda_Operator.html` | Beranda Operator | `home` | `HomeViewModel` | Operator | Aksi cepat (Input Produksi, Lapor Problem), KPI hari ini, Kiriman Saya |
| `S02_Beranda_Loading.html` | Beranda Loading | `home` | `HomeViewModel` | Semua | Skeleton loader untuk KPI dan daftar baris |
| `S02_Beranda_Error.html` | Beranda Error | `home` | `HomeViewModel` | Semua | ErrorState: pesan gagal terhubung + tombol Coba lagi |
| `S02_Beranda_Offline.html` | Beranda Offline | `home` | `HomeViewModel` | Semua | Data cache lokal + banner "Data terakhir diperbarui pukul ..." |
| `S02_Beranda_DarkTheme.html` | Beranda Dark | `home` | `HomeViewModel` | Semua | Varian tema gelap untuk Beranda |
| `S03_MonitoringLine.html` | Monitoring Line | `monitoring_line` | `MonitoringViewModel` | Semua | 10 LineCard vertikal, filter Tanggal & Shift |
| `S03_MonitoringLine_Empty.html` | Monitoring Line Kosong | `monitoring_line` | `MonitoringViewModel` | Semua | EmptyState ketika data filter tidak ditemukan |
| `S03_MonitoringLine_Error.html` | Monitoring Line Error | `monitoring_line` | `MonitoringViewModel` | Semua | ErrorState saat gagal mengambil data agregat line |
| `S03_MonitoringLine_DarkTheme.html` | Monitoring Line Dark | `monitoring_line` | `MonitoringViewModel` | Semua | Varian tema gelap untuk Monitoring Line |
| `S04_DetailLine.html` | Detail Line (Monitoring Mesin) | `line_detail/{lineId}` | `LineDetailViewModel` | Semua | Ringkasan KPI line, MachineStatusSummary, 10 MachineRow |
| `S05_DetailMesin_Teknisi.html` | Detail Mesin (Teknisi) | `machine_detail/{machineId}` | `MachineDetailViewModel` | Teknisi | Status mesin, produksi, problem aktif, tombol Ubah ke Maintenance & Lapor Problem |
| `S05_DetailMesin_Operator.html` | Detail Mesin (Operator) | `machine_detail/{machineId}` | `MachineDetailViewModel` | Operator | Status mesin, produksi, problem aktif, shortcut Lapor Problem |
| `S06_InputProduksi_Form.html` | Input Produksi Form | `input_production` | `ProductionViewModel` | Operator, Leader | Form dropdown Line & Mesin, Tanggal/Jam, Shift, OK/Reject, CalcCard |
| `S06_InputProduksi_ValidationError.html` | Input Produksi Validasi | `input_production` | `ProductionViewModel` | Operator, Leader | Pesan validasi inline pada field wajib / angka negatif |
| `S06_InputProduksi_Success.html` | Input Produksi Sukses | `input_production` | `ProductionViewModel` | Operator, Leader | Snackbar hijau konfirmasi data produksi tersimpan |
| `S06_InputProduksi_Saving.html` | Input Produksi Menyimpan | `input_production` | `ProductionViewModel` | Operator, Leader | Button disabled + loading indicator mencegah double submit |
| `S06_RekapProduksi_Leader.html` | Rekap Produksi | `input_production` (tab rekap) | `ProductionViewModel` | Leader, Supervisor | Tab rekap produksi dengan filter Line, Shift, Tanggal |
| `S06_KirimanSaya_Operator.html` | Kiriman Saya Produksi | `input_production` (tab kiriman) | `ProductionViewModel` | Operator | Tab daftar riwayat kiriman milik operator pada hari yang sama |
| `S07_LaporProblem_Form.html` | Lapor Problem Form | `report_problem` | `ReportProblemViewModel` | Semua | Form berjenjang Line -> Mesin, Kategori, Deskripsi, Dampak, PhotoPicker |
| `S07_LaporProblem_Prefilled.html` | Lapor Problem Prefilled | `report_problem?lineId={}&machineId={}` | `ReportProblemViewModel` | Semua | Form dengan Line dan Mesin terisi otomatis dari Detail Mesin |
| `S07_LaporProblem_ValidationError.html` | Lapor Problem Validasi | `report_problem` | `ReportProblemViewModel` | Semua | Pesan validasi error pada deskripsi (< 10 karakter) atau field kosong |
| `S07_LaporProblem_Sending.html` | Lapor Problem Mengirim | `report_problem` | `ReportProblemViewModel` | Semua | Tombol "Mengirim..." disabled dengan spinner |
| `S07_LaporProblem_Success.html` | Lapor Problem Sukses | `report_problem` | `ReportProblemViewModel` | Semua | Konfirmasi sukses tersimpan + status otomatis OPEN |
| `S07_LaporProblem_PhotoUploadFailed.html` | Lapor Problem Gagal Foto | `report_problem` | `ReportProblemViewModel` | Semua | Dialog error upload foto dengan opsi "Kirim tanpa foto" |
| `S07_LaporProblem_DarkTheme.html` | Lapor Problem Dark | `report_problem` | `ReportProblemViewModel` | Semua | Varian tema gelap untuk form lapor problem |
| `S08_DaftarProblem.html` | Daftar Problem | `problems` | `ProblemListViewModel` | Semua | Daftar kartu problem, chip filter Status/Line/Mesin, FAB lapor |
| `S08_DaftarProblem_FilterSheet.html` | Filter Sheet Problem | `problems` (BottomSheet) | `ProblemListViewModel` | Semua | BottomSheet untuk memilih filter multi-kriteria problem |
| `S09_DetailProblem_Teknisi_Open.html` | Detail Problem (Teknisi OPEN) | `problem_detail/{problemId}` | `ProblemDetailViewModel` | Teknisi, Supervisor | Detail info, foto, timeline, tombol "Mulai Tangani" (ke IN PROGRESS) |
| `S09_DetailProblem_Teknisi_InProgress.html` | Detail Problem (Teknisi IN PROGRESS) | `problem_detail/{problemId}` | `ProblemDetailViewModel` | Teknisi, Supervisor | Detail info, timeline, tombol "Tandai Selesai" (ke RESOLVED) |
| `S09_DetailProblem_Supervisor.html` | Detail Problem (Supervisor) | `problem_detail/{problemId}` | `ProblemDetailViewModel` | Supervisor | Detail problem dengan tombol update status dan tombol "Hapus Laporan" |
| `S09_DetailProblem_Operator.html` | Detail Problem (Operator) | `problem_detail/{problemId}` | `ProblemDetailViewModel` | Operator | Mode read-only detail problem tanpa tombol aksi mutasi |
| `S09_ConfirmDialog_MulaiTangani.html` | Dialog Mulai Tangani | Dialog pada `problem_detail` | `ProblemDetailViewModel` | Teknisi, Supervisor | ConfirmDialog konfirmasi pergantian status ke IN PROGRESS |
| `S10_Riwayat_Produksi.html` | Riwayat Produksi | `history` (tab produksi) | `HistoryViewModel` | Op, Leader, Spv | Tab histori produksi dengan pagination dan filter chip |
| `S10_Riwayat_Problem.html` | Riwayat Problem | `history` (tab problem) | `HistoryViewModel` | Semua | Tab histori problem mesin dengan pagination |
| `S10_Riwayat_Teknisi.html` | Riwayat Teknisi | `history` | `HistoryViewModel` | Teknisi | Tampilan riwayat teknisi (hanya tab Problem) |
| `S10_Riwayat_Operator.html` | Riwayat Operator | `history` | `HistoryViewModel` | Operator | Riwayat produksi & problem yang hanya berisi kiriman milik operator sendiri |
| `S10_Riwayat_Empty.html` | Riwayat Kosong | `history` | `HistoryViewModel` | Semua | EmptyState ketika histori tidak ditemukan |
| `S10_Riwayat_FilterSheet.html` | Filter Sheet Riwayat | `history` (BottomSheet) | `HistoryViewModel` | Semua | BottomSheet filter rentang tanggal, shift, line, mesin |
| `S11_MenuPeran_Operator.html` | Menu Peran Operator | BottomSheet pada Avatar | `SessionViewModel` | Operator | BottomSheet info peran Operator & tombol Ganti Peran |
| `S11_MenuPeran_Leader.html` | Menu Peran Leader | BottomSheet pada Avatar | `SessionViewModel` | Leader | BottomSheet info peran Leader & tombol Ganti Peran |
| `S11_MenuPeran_Teknisi.html` | Menu Peran Teknisi | BottomSheet pada Avatar | `SessionViewModel` | Teknisi | BottomSheet info peran Teknisi & tombol Ganti Peran |
| `S11_MenuPeran_Supervisor.html` | Menu Peran Supervisor | BottomSheet pada Avatar | `SessionViewModel` | Supervisor | BottomSheet info peran Supervisor & tombol Ganti Peran |
| `S11_ConfirmDialog_GantiPeran.html` | Dialog Ganti Peran | Global Dialog | `SessionViewModel` | Semua | AlertDialog konfirmasi kembali ke S01 Pilih Peran |
| `States_Dashboard_Skeleton.html` | Dashboard Skeleton | Komponen state | `HomeViewModel` | Semua | Placeholder shimmering visual pada saat memuat Beranda |
| `States_Empty_Problem.html` | Empty State Problem | Komponen state | `ProblemListViewModel` | Semua | Tampilan kosong dengan ikon `inbox` / `report_problem` |
| `States_Error_Network.html` | Error Network | Komponen state | Global | Semua | Tampilan error koneksi dengan ikon `wifi_off` & tombol coba lagi |
| `States_Error_Server.html` | Error Server | Komponen state | Global | Semua | Tampilan error 5xx dengan pesan kesalahan server |
| `States_ConfirmDialogs.html` | Gallery Dialogs | Komponen showcase | N/A | Semua | Katalog variasi ConfirmDialog (hapus, mulai tangani, selesai, ganti peran) |

---

## 2. Pemetaan Komponen Reusable (23 Komponen)

| Nama Komponen | Digunakan Di | Varian & State | Spesifikasi CSS Reference |
|---|---|---|---|
| `AppTopBar` | Seluruh layar utama | Standard (Avatar), WithBack (Kembali), WithSubtitle | Height 56dp, Title 18sp Regular, Subtitle 12sp, Avatar 48x48dp target |
| `BottomNav` | Seluruh layar Beranda/Monitoring/Input/Problem/Riwayat | 4 varian peran: Operator (4 item), Leader (5 item), Teknisi (4 item), Supervisor (4 item) | Height 64dp, Active indicator 52x28dp (#DCE6F7, radius 14dp), Icon 22dp, Text 11dp |
| `KpiCard` | Beranda, Detail Line | Default, Compact, Colored (Success, Warning, Error) | Radius 12dp, Border 1dp #D9DDE3, Label 11sp #5B6472, Value 28-32sp Medium, Subtitle 11sp |
| `LineCard` | Monitoring Line | Normal, Behind Target, Achieved | Radius 12dp, Padding 16dp, Title 16sp Bold, LinearProgress 6dp, Grid 3 kolom target/aktual/gap |
| `LineRow` | Beranda (Tabel Ringkas Line) | Default, Highlight Bermasalah | Height 48dp, Line name 13sp Bold, Aktual/Target 12sp, Persen berwarna pill, Problem count badge |
| `StatusBadge` | MachineRow, LineCard, Problem, Detail | Machine (RUNNING, STOP, PROBLEM, MAINTENANCE), Line (ACHIEVED, ON PROGRESS, BEHIND TARGET), Problem (OPEN, IN PROGRESS, RESOLVED), Impact (Stop Produksi, Reduced Speed, Minor) | Height 28dp, Pill radius 14-16dp, Icon 16-18dp, Text 11-12sp Bold/Medium, container colors |
| `MachineRow` | Detail Line (10 mesin) | RUNNING, STOP, PROBLEM, MAINTENANCE | Height 56-72dp, Machine name 14sp Bold, StatusBadge, Production qty 13sp, Error text under name |
| `MachineStatusSummary` | Detail Line | 4 kolom kartu ringkas: Running, Stop, Problem, Maint | Radius 8dp, Padding 8dp, Count 16sp Bold, Label 10sp |
| `FilterChipRow` | Monitoring Line, Problem, Riwayat | Tanggal, Shift, Status, Filter sheet button | Height 32dp, Radius 16dp, Border 1dp #D9DDE3, Selected: #DCE6F7 + #1F4E9C border |
| `FormDropdown` | Input Produksi, Lapor Problem | Line selector, Machine selector, Disabled | Height 56dp, Radius 8dp, Border 1dp #D9DDE3, Label 11sp, Value 14sp, Arrow drop down |
| `FormDateTime` | Input Produksi, Lapor Problem | Date field, Time field, Combined DateTime | Height 56dp, Radius 8dp, Border 1dp #D9DDE3, Calendar/Clock icon |
| `NumberField` | Input Produksi | Normal, Focused, Error (Validation message) | Height 56dp, Radius 8dp, Numeric keyboard, Helper error text 11sp #B3261E |
| `CalcCard` | Input Produksi | Read-only calculation preview | Background #F6F7F9, Radius 8dp, Total Output, Reject Rate %, Achievement % |
| `PhotoPicker` | Lapor Problem | Empty ("Tambah Foto"), Selected (Preview + Hapus) | Height 120dp, Dashed/Solid border 1dp, Preview image thumbnail, Delete icon |
| `PrimaryButton` | S01, Form Produksi, Form Problem, Dialog | Normal, Disabled, Loading (Spinner) | Height 48dp, Radius 8dp, Background #1F4E9C, Text 14-15sp Bold #FFFFFF |
| `SecondaryButton` | Dialog, Detail Problem, Action | Outlined, Text-only | Height 48dp, Radius 8dp, Border 1dp #1F4E9C / #D9DDE3, Text 14sp Medium |
| `RoleBadge` | Beranda, Menu Peran | Operator, Leader, Teknisi, Supervisor | Pill radius 14dp, Background #DCE6F7, Text #1F4E9C 11sp |
| `RoleCard` | S01 Pilih Peran | Unselected, Selected | Height ~72dp, Radius 12dp, Border 1dp, Icon 24dp, Title 15sp Bold, Description 12sp |
| `Snackbar` | Input Produksi, Lapor Problem | Success, Error | Height 48dp, Radius 8dp, Background #111827 / #1B7F3B, Text 13sp #FFFFFF |
| `ConfirmDialog` | Detail Problem, S05, S11 | Mulai Tangani, Selesai, Hapus, Ganti Peran, Maintenance | AlertDialog M3, Radius 16dp, Title 18sp Bold, Message 14sp Regular |
| `EmptyState` | Monitoring Line, Problem, Riwayat | Problem kosong, Riwayat kosong | Icon 48dp #9AA3AF, Title 16sp Bold, Subtitle 13sp Regular, Action button |
| `ErrorState` | Seluruh layar saat API error | Network (wifi_off), Server (500) | Icon 48dp #B3261E, Title 16sp Bold, Message 13sp Regular, Button "Coba Lagi" |
| `SkeletonLoader` | Beranda, Monitoring, Riwayat | Card shimmer, Row shimmer | Shimmer modifier pada surface shape dengan background #ECEEF2 |

---

## 3. Tabel Token Desain (Design Tokens)

| Token | Nilai CSS / Hex | Nilai Compose / Android | Digunakan Pada |
|---|---|---|---|
| `primary` | `#1F4E9C` | `Color(0xFF1F4E9C)` | Tombol utama, item navigasi aktif, link, headline judul app |
| `on-primary` | `#FFFFFF` | `Color(0xFFFFFFFF)` | Teks/ikon di atas warna primary |
| `primary-container` | `#DCE6F7` | `Color(0xFFDCE6F7)` | Active nav indicator pill, RoleBadge, chip terpilih |
| `background` | `#F6F7F9` | `Color(0xFFF6F7F9)` | Latar belakang seluruh layar (Light theme) |
| `surface` | `#FFFFFF` | `Color(0xFFFFFFFF)` | Latar kartu, modal bottom sheet, form field, top bar |
| `outline` | `#D9DDE3` | `Color(0xFFD9DDE3)` | Garis batas kartu (1dp), divider, border input non-aktif |
| `text-primary` | `#111827` | `Color(0xFF111827)` | Teks judul utama, angka KPI display, teks isi penting |
| `text-secondary` | `#5B6472` | `Color(0xFF5B6472)` | Teks label, subtitle, jam, keterangan tambahan |
| `text-disabled` | `#9AA3AF` | `Color(0xFF9AA3AF)` | Placeholder text, ikon non-aktif, chevron disabled |
| `success` | `#1B7F3B` | `Color(0xFF1B7F3B)` | RUNNING, ACHIEVED, RESOLVED, achievement >= 100% |
| `success-container` | `#E3F4E8` | `Color(0xFFE3F4E8)` | Background StatusBadge success |
| `info` | `#1565C0` | `Color(0xFF1565C0)` | ON PROGRESS, status informasi umum |
| `info-container` | `#E3EEFB` | `Color(0xFFE3EEFB)` | Background StatusBadge info |
| `warning` | `#B45309` | `Color(0xFFB45309)` | PROBLEM (mesin), IN PROGRESS (problem), achievement 85-99% |
| `warning-container` | `#FDF0DC` | `Color(0xFFFDF0DC)` | Background StatusBadge warning |
| `error` | `#B3261E` | `Color(0xFFB3261E)` | STOP (mesin), BEHIND TARGET, OPEN, achievement < 85%, validasi |
| `error-container` | `#FBE5E3` | `Color(0xFFFBE5E3)` | Background StatusBadge error, card gap negatif |
| `neutral` | `#4B5563` | `Color(0xFF4B5563)` | MAINTENANCE (mesin), Minor (dampak) |
| `neutral-container` | `#ECEEF2` | `Color(0xFFECEEF2)` | Background StatusBadge neutral, skeleton shimmer base |
| **Dark Theme Tokens** | | | |
| `dark-background` | `#111418` | `Color(0xFF111418)` | Latar belakang layar dark mode |
| `dark-surface` | `#1A1D23` | `Color(0xFF1A1D23)` | Kartu dan topbar dark mode |
| `dark-outline` | `#343A44` | `Color(0xFF343A44)` | Border kartu dark mode |
| `dark-text-primary` | `#FFFFFF` | `Color(0xFFFFFFFF)` | Teks utama dark mode |
| `dark-text-secondary`| `#A6AEBB` | `Color(0xFFA6AEBB)` | Teks sekunder dark mode |
| `dark-primary` | `#7DB3F5` | `Color(0xFF7DB3F5)` | Aksen warna primary dark mode |
| `dark-primary-container`| `#1F3A66` | `Color(0xFF1F3A66)` | Kontainer primary dark mode |

### Tipografi, Dimensi & Radius
- **Font Family:** Roboto (Sistem default Android).
- **Font Sizes:** Display (32sp), Title/Headline (20sp, 18sp), Section/Button (16sp, 15sp), Body (14sp, 13sp), Label/Badge (12sp, 11sp), Tiny (10sp).
- **Line Heights:** 1.3 - 1.4x font size (`line-height: normal` pada CSS).
- **Border Radii:** Card/Dialog: `12dp` (atau `16dp` pada M3 Dialog), Button/Input: `8dp`, Pill Badge/Chip: `14-16dp`, BottomSheet: `24dp top`.
- **Sentuh / Touch Target:** Minimal `48dp` (TopBar icons 48x48dp, Buttons 48dp tinggi).

---

## 4. Daftar Icon Names (54 Material Symbols Outlined)

`account_circle`, `add`, `arrow_back`, `arrow_drop_down`, `badge`, `battery_full`, `block`, `build`, `calculate`, `calendar_today`, `cancel`, `check`, `check_circle`, `chevron_right`, `close`, `cloud_off`, `dashboard`, `delete`, `download`, `edit`, `edit_note`, `engineering`, `error`, `factory`, `filter_list`, `groups`, `history`, `history_toggle_off`, `image`, `inbox`, `info`, `list_alt`, `lock`, `pending`, `person`, `photo_camera`, `play_circle`, `precision_manufacturing`, `refresh`, `schedule`, `search`, `send`, `signal_cellular_alt`, `speed`, `stop_circle`, `supervisor_account`, `switch_account`, `task_alt`, `trending_down`, `trending_up`, `tune`, `warning`, `wifi`, `wifi_off`.

---

## 5. Daftar Konflik & Inkonsistensi (Reference vs PRD vs Desain.md)

| ID | Topik Konflik | Reference | PRD.md / PDF | Resolusi (Aturan Single Source of Truth) |
|---|---|---|---|---|
| **C1** | Jumlah Problem Dashboard (Line 09 P005 RESOLVED) | Dashboard menampilkan **5** problem (L02: 2, L04: 1, L05: 1, L09: 1). | PRD A3: Line bermasalah = problem OPEN/IN PROGRESS. P005 statusnya RESOLVED. | **Reference & PDF menang**: Kolom problem dashboard menghitung total problem hari ini (atau P005 tetap dihitung untuk Line 09 agar total persis 5). API menyediakan `problem_total` (5) dan `problem_active` (4). |
| **C2** | Rumus Achievement | Rumus visual: OK / Target x 100%. Contoh 850/1.000 = 85%. | PRD A1: Menetapkan Achievement = Produksi OK ÷ Target × 100%. | **Konsisten**: Produksi OK / Target x 100%. Total Actual = Sum of OK. |
| **C3** | Operator Beranda Layout | Layout khusus Operator: Aksi Cepat (Input Produksi, Lapor Problem), KPI hari ini, Kiriman Saya (tanpa 10 baris line). | Desain.md S02 varian Operator selaras dengan HTML reference. | **Reference menang**: HomeScreen memiliki percabangan komposisi dinamis per peran sesuai file `S02_Beranda_*.html`. |
| **C4** | Pemilihan "All Line" pada Input Produksi | Dropdown mesin memiliki pilihan "Semua Mesin (All Line)". | PRD A6: `machine_id` opsional di skema DB. | **Konsisten**: Jika "Semua Mesin" dipilih, `machine_id` dikirim `null` dan record dicatat untuk line level. |
| **C5** | Navigasi BottomNav per Peran | Operator: 4 item, Leader: 5 item, Teknisi: 4 item, Supervisor: 4 item. | Desain.md 3.3 mencatat hal yang sama persis. | **Konsisten**: Navigasi dinamis menyesuaikan role aktif dalam Session. |
| **C6** | Tinggi TopBar | CSS: `height: 55.5px; border-bottom: 1px` -> total 56px. | Desain.md 4.5: Tinggi top bar 56 dp. | **Konsisten**: Compose TopAppBar menggunakan standard Material 3 height `56.dp`. |
