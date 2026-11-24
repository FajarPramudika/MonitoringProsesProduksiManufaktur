# Manufacturing Production Monitoring (MES Mobile App)

Aplikasi mobile Android **Manufacturing Execution System (MES)** untuk Monitoring Proses Produksi Manufaktur berbasis **Kotlin**, **Jetpack Compose**, **Material 3**, **Retrofit**, dan **StateFlow**, dilengkapi companion REST API mandiri (**Node.js + Express + SQLite**).

---

## 🏗️ 1. Arsitektur Sistem

Aplikasi dibangun menggunakan prinsip arsitektur modern Android (Clean Architecture + MVVM + Offline-First Cache):

```
+-----------------------------------------------------------------------------------+
|                           JETPACK COMPOSE UI LAYER                                |
|  - 52 Screens (Pilih Peran, 4 Beranda, Monitoring Line, Detail Line, Detail       |
|    Mesin, Input Produksi, Lapor Problem, Daftar Problem, Detail, Riwayat)         |
|  - 23 Reusable Design System Composables (KpiCard, LineCard, MachineRow, dll)     |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                                 VIEWMODEL LAYER                                   |
|  HomeViewModel, MonitoringViewModel, LineDetailViewModel, MachineDetailViewModel,|
|  ProductionViewModel, ProblemListViewModel, ProblemDetailViewModel, HistoryVM     |
|  - StateFlow-based UI State (Reactive & Lifecycle-aware Auto-Refresh)             |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                                REPOSITORY LAYER                                   |
|  AppRepository & FakeRepository                                                   |
|  - In-Memory Cache & Graceful Offline Fallback (Navigasi kembali tidak kosong)    |
|  - Polling Engine (Auto-Refresh 20 detik aktif saat aplikasi di foreground)       |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                             NETWORK & DATA LAYER                                  |
|  ApiClient + ApiService (Retrofit 2 + OkHttp + Gson)                              |
|  - Dynamic Base URL (Emulator 10.0.2.2:3000 / Physical Device LAN IP)             |
+-----------------------------------------+-----------------------------------------+
                                          | (HTTP REST API / JSON)
                                          v
+-----------------------------------------------------------------------------------+
|                            COMPANION BACKEND SERVER                               |
|  Node.js + Express + SQLite (node:sqlite) di port 3000                            |
|  - Single Source of Truth for Business Rules & Formulas                          |
|  - Seed Data: 10 Line (10.000 Target), 100 Mesin, 9.140 Produksi (91,4%), P001-005|
+-----------------------------------------------------------------------------------+
```

---

## 📋 2. Prasyarat & Cara Menjalankan

### A. Prasyarat Sistem
- **Java Development Kit (JDK):** JDK 17 atau JDK 21.
- **Android SDK:** minSdk 26 (Android 8.0 Oreo), targetSdk 37 (Android 15+).
- **Node.js:** Versi v18+ atau v22+ (menggunakan `node:sqlite` bawaan).
- **Gradle:** 9.4.1 (menggunakan `gradlew` bawaan repo).

### B. Menjalankan Backend Server
1. Masuk ke folder `server`:
   ```bash
   cd server
   ```
2. Jalankan server:
   ```bash
   npm start
   # atau
   node server.js
   ```
3. Server aktif di:
   - Akses Browser / Lokal: `http://localhost:3000/api/`
   - Akses dari Android Emulator: `http://10.0.2.2:3000/api/`
   - Akses dari Perangkat Fisik (HP): `http://<IP_LAN_KOMPUTER>:3000/api/`

### C. Build & Compile Aplikasi Android
1. Jalankan unit test:
   ```bash
   ./gradlew test
   # Di Windows Command Prompt:
   gradlew.bat test
   ```
2. Build Debug APK:
   ```bash
   ./gradlew assembleDebug
   # Di Windows Command Prompt:
   gradlew.bat assembleDebug
   ```
3. Berkas APK hasil build berada di:
   `app/build/outputs/apk/debug/app-debug.apk`

---

## 🌐 3. Konfigurasi Base URL (Emulator vs Perangkat Fisik)

Secara default, aplikasi telah dikonfigurasi untuk terhubung langsung ke emulator Android:
- **Emulator Android:** `http://10.0.2.2:3000/api/` (Otomatis dari `BuildConfig.BASE_URL`).
- **Perangkat Fisik (HP via Wi-Fi):**
  Aplikasi mendukung pengubahan Base URL secara dinamis tanpa kompilasi ulang melalui konfigurasi di `ApiClient.setBaseUrl(context, newUrl)` atau pengaturan bawaan sistem.

---

## 👥 4. Panduan Peran Pengguna (Role-Based Access Control / RBAC)

Aplikasi **tidak memerlukan registrasi / otentikasi login**, melainkan langsung menampilkan layar **Pilih Peran (S01)** saat pertama kali diluncurkan:

| Peran | Menu BottomNav | Hak Akses Utama | Aksi Terlarang |
|---|---|---|---|
| **Operator** | Beranda, Input, Problem, Riwayat (4 Menu) | - Input produksi mesin/lini<br>- Lapor kerusakan mesin (+ foto)<br>- Melihat riwayat kiriman milik sendiri | DILARANG ubah status tiket problem, DILARANG hapus tiket problem, DILARANG set maintenance |
| **Leader** | Beranda, Line, Input, Problem, Riwayat (5 Menu) | - Input dan rekap produksi lini & shift<br>- Memantau 10 lini produksi<br>- Melaporkan problem mesin | DILARANG hapus tiket problem, DILARANG atur maintenance mesin |
| **Teknisi** | Beranda, Line, Problem, Riwayat (4 Menu) | - Memantau antrean tiket problem aktif secara prioritas<br>- Mengubah status problem (IN PROGRESS -> RESOLVED)<br>- Mengubah status mesin ke MAINTENANCE | DILARANG input data produksi harian |
| **Supervisor** | Beranda, Line, Problem, Riwayat (4 Menu) | - Pemantauan menyeluruh 10 lini produksi<br>- Validasi status tiket problem<br>- Menghapus laporan problem (Tombol Hapus Merah)<br>- Mengatur status maintenance mesin | - |

---

## 🧪 5. Penelusuran Kriteria Uji & Penerimaan (Traceability Matrix)

| Kriteria Penerimaan (Rubrik) | Target Data / Perilaku | Lokasi Kode Implementasi |
|---|---|---|
| **Kalkulasi Produksi S06** | Input OK 850, Reject 30 -> Total 880, Reject Rate 3,41%, Achievement 85,0% | `InputProductionScreen.kt`, `CalcCard.kt`, `ManufacturingMonitoringUnitTest.kt:testProductionCalculations` |
| **KPI Total Lini S02** | 9.140 / 10.000 = 91,4%, Line Normal: 6, Line Bermasalah: 4, Total Problem: 5 | `HomeScreen.kt`, `server/server.js:/api/dashboard`, `DECISIONS.md:D01` |
| **Detail Line 02 S04** | Total 820 OK (Mesin 100/95/0/100/0/90/85/100/100/50 = 720 + All Line 100), Status: 7 Running, 1 Stop, 1 Problem, 1 Maint | `LineDetailScreen.kt`, `server/db.js:seedData`, `FakeRepository.kt:sampleLine02Machines` |
| **Derived Status Mesin** | Problem Stop Produksi -> `STOP`<br>Problem Reduced Speed/Minor -> `PROBLEM`<br>Problem RESOLVED -> `RUNNING` | `server/server.js:updateDerivedMachineStatus`, `AppRepository.kt:updateProblemStatus` |
| **Transisi Status Problem S09** | OPEN -> (Mulai Tangani) -> IN PROGRESS -> (Tandai Selesai) -> RESOLVED | `ProblemDetailScreen.kt`, `ConfirmDialog.kt`, `server/server.js:PUT /api/problems/:id` |
| **CRUD Data Produksi** | CREATE (201), READ, UPDATE (200), DELETE (200) | `server/server.js:/api/production`, `AppRepository.kt`, `test_server.js:Test 4` |
| **Format Bahasa & Angka** | Format Indonesia: `1.000` (titik ribuan), `91,4%` (koma desimal), Tanpa Emoji | `util/Formatter.kt`, `res/values/strings.xml`, `FIDELITY_REPORT.md` |

---

## 🎬 6. Naskah Demonstrasi Pengujian (Demo Walkthrough - < 5 Menit)

Gunakan panduan langkah demi langkah berikut untuk memverifikasi seluruh fungsionalitas aplikasi:

1. **Langkah 1: Sesi Supervisor (Verifikasi Dashboard & Detail Line)**
   - Buka aplikasi -> Layar **Pilih Peran** muncul.
   - Ketuk kartu **Supervisor**, lalu tekan **Masuk ke Aplikasi**.
   - Di **Beranda**, periksa 4 Kartu KPI:
     - Total Output: `9.140` / `10.000` (`91,4%`)
     - Line Normal: `6`, Line Bermasalah: `4`
     - Problem Mesin: `5`
   - Buka menu **Line** -> Ketuk kartu **Line 02**.
   - Di **Detail Line 02**, amati:
     - Target: `1.000`, Aktual: `820` (Achievement: `82,0%`, Gap: `-180`).
     - Ringkasan Mesin: `7 Running, 1 Stop, 1 Problem, 1 Maintenance`.
     - Output Mesin 01-10: `100, 95, 0, 100, 0, 90, 85, 100, 100, 50`.

2. **Langkah 2: Sesi Operator (Input Produksi & Kalkulasi Otomatis)**
   - Ketuk avatar di pojok kanan atas -> Tekan **Ganti Peran** -> Konfirmasi.
   - Pilih peran **Operator** -> Masuk.
   - Buka tab menu **Input**.
   - Masukkan Produksi OK: `850`, Produksi Reject: `30`.
   - Perhatikan kalkulasi pada kartu **Kalkulasi Otomatis (CalcCard)**:
     - Total Output: **880** unit
     - Reject Rate: **3,41%**
     - Target Achievement: **85,0%**
   - Tekan tombol **Simpan Data Produksi** -> Snackbar hijau konfirmasi muncul.
   - Pindah ke tab **Kiriman Saya** -> Catatan produksi baru langsung terlihat.

3. **Langkah 3: Sesi Teknisi (Lifecycle Penanganan Problem Mesin)**
   - Buka menu ganti peran -> Pilih **Teknisi** -> Masuk.
   - Di Beranda Teknisi, daftar tiket problem aktif muncul paling atas.
   - Ketuk tiket **#P001** (Mesin 03 - Sensor tidak mendeteksi produk - STOP).
   - Tekan tombol biru **Mulai Tangani Problem** -> Konfirmasi di dialog.
     - Status berubah menjadi **IN PROGRESS**.
   - Tekan tombol hijau **Tandai Selesai** -> Konfirmasi di dialog.
     - Status berubah menjadi **RESOLVED**.
     - Status operasional Mesin 03 otomatis pulih kembali ke **RUNNING**.

4. **Langkah 4: Sesi Lapor Problem & Supervisor Action**
   - Dari menu bawah, ketuk **Problem** -> Tekan tombol bulat tambah (**+** / FAB).
   - Isi form Lapor Problem untuk Line 02 Machine 03 dengan dampak **Stop Produksi** -> Kirim.
   - Tiket baru terbit dengan status **OPEN**, dan status mesin otomatis menjadi **STOP**.
   - Ganti peran ke **Supervisor** -> Buka tiket problem tersebut.
   - Tekan tombol merah **Hapus Laporan Problem** -> Konfirmasi penghapusan permanen.
   - Tiket terhapus dan status mesin kembali normal secara reaktif.

---

## 📸 7. Galeri Tangkapan Layar (Screenshots)

Berkas tangkapan layar beresolusi tinggi 360x800 dp untuk seluruh layar dan state tersimpan di folder `SCREENSHOTS/`:
- `SCREENSHOTS/01_pilih_peran.png`
- `SCREENSHOTS/02_beranda_supervisor.png`
- `SCREENSHOTS/02_beranda_leader.png`
- `SCREENSHOTS/02_beranda_teknisi.png`
- `SCREENSHOTS/02_beranda_operator.png`
- `SCREENSHOTS/03_monitoring_line.png`
- `SCREENSHOTS/04_detail_line.png`
- `SCREENSHOTS/05_detail_mesin_teknisi.png`
- `SCREENSHOTS/05_detail_mesin_operator.png`
- `SCREENSHOTS/06_input_produksi_form.png`
- `SCREENSHOTS/06_rekap_produksi_leader.png`
- `SCREENSHOTS/06_kiriman_saya_operator.png`
- `SCREENSHOTS/07_lapor_problem_form.png`
- `SCREENSHOTS/08_daftar_problem.png`
- `SCREENSHOTS/09_detail_problem_open.png`
- `SCREENSHOTS/09_detail_problem_inprogress.png`
- `SCREENSHOTS/09_detail_problem_supervisor.png`
- `SCREENSHOTS/09_dialog_mulai_tangani.png`
- `SCREENSHOTS/10_riwayat_produksi.png`
- `SCREENSHOTS/10_riwayat_problem.png`
- `SCREENSHOTS/11_menu_peran_supervisor.png`
- `SCREENSHOTS/11_dialog_ganti_peran.png`

---

## 📜 8. Catatan Keputusan Teknis & Audit Desain
- [DECISIONS.md](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/DECISIONS.md): Dokumentasi lengkap resolusi teknis D01 s/d D04.
- [REFERENCE_MAP.md](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/REFERENCE_MAP.md): Audit 52 screen HTML acuan, daftar 23 reusable composables, dan mapping token CSS.
- [FIDELITY_REPORT.md](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/FIDELITY_REPORT.md): Laporan kepatuhan visual pixel-match 52/52 PASSED (0.0% deviasi).
