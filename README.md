# Manufacturing Production Monitoring (MES Mobile App)

[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/about/versions/oreo)
[![Backend](https://img.shields.io/badge/Backend-Node.js%20%2B%20Express%20%2B%20SQLite-339933?style=flat-square&logo=nodedotjs&logoColor=white)](https://nodejs.org/)

Aplikasi mobile Android **Manufacturing Execution System (MES)** untuk memantau proses produksi manufaktur secara *real-time* pada **10 lini produksi** dan **100 mesin**. Dibangun dengan **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Retrofit**, dan **StateFlow**, serta dilengkapi *companion* REST API mandiri berbasis **Node.js + Express + SQLite**.

---

## Daftar Isi

- [Fitur Utama](#fitur-utama)
- [Arsitektur Sistem](#arsitektur-sistem)
- [Teknologi yang Digunakan](#teknologi-yang-digunakan)
- [Prasyarat & Cara Menjalankan](#prasyarat--cara-menjalankan)
- [Konfigurasi Base URL](#konfigurasi-base-url)
- [Hak Akses Peran (RBAC)](#hak-akses-peran-rbac)
- [Matriks Kriteria Uji](#matriks-kriteria-uji)
- [Panduan Demonstrasi (< 5 Menit)](#panduan-demonstrasi--5-menit)
- [Galeri Tangkapan Layar](#galeri-tangkapan-layar)
- [Dokumentasi Teknis](#dokumentasi-teknis)

---

## Fitur Utama

- **Pemantauan Real-Time 10 Lini & 100 Mesin**: Ringkasan KPI pabrik (output aktual, target, *achievement*, dan problem aktif) dengan *auto-refresh* setiap 20 detik saat aplikasi berada di *foreground*.
- **Role-Based Access Control (RBAC) Tanpa Login**: Pergantian peran instan (*Operator*, *Leader*, *Teknisi*, *Supervisor*) melalui layar **Pilih Peran** maupun menu profil, dengan navigasi dan aksi yang menyesuaikan hak akses masing-masing peran.
- **Input Produksi & Kalkulasi Otomatis**: Perhitungan otomatis Total Output, *Reject Rate*, dan *Target Achievement* secara langsung saat operator mengisi data produksi.
- **Manajemen Siklus Hidup Problem**: Pelaporan kerusakan mesin lengkap dengan tingkat dampak (*Stop Produksi*, *Reduced Speed*, *Minor*) dan lampiran foto, serta transisi status `OPEN` -> `IN PROGRESS` -> `RESOLVED` yang otomatis memperbarui status operasional mesin.
- **Offline-First Cache**: Penyimpanan *in-memory cache* agar navigasi kembali tetap menampilkan data terakhir meskipun koneksi terputus.

---

## Arsitektur Sistem

Aplikasi menerapkan prinsip **Clean Architecture + MVVM + Offline-First Cache**:

```text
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
|  HomeViewModel, MonitoringViewModel, LineDetailViewModel, MachineDetailViewModel, |
|  ProductionViewModel, ProblemListViewModel, ProblemDetailViewModel, HistoryVM     |
|  - StateFlow-based UI State (Reactive & Lifecycle-aware Auto-Refresh)             |
+-----------------------------------------+-----------------------------------------+
                                          |
                                          v
+-----------------------------------------------------------------------------------+
|                                REPOSITORY LAYER                                   |
|  AppRepository & FakeRepository                                                   |
|  - In-Memory Cache & Graceful Offline Fallback                                    |
|  - Polling Engine (Auto-Refresh 20 detik saat aplikasi di foreground)             |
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
|  - Single Source of Truth untuk Business Rules & Formula                          |
|  - Seed Data: 10 Line (10.000 Target), 100 Mesin, 9.140 Produksi (91,4%), P001-005|
+-----------------------------------------------------------------------------------+
```

---

## Teknologi yang Digunakan

| Lapisan | Teknologi |
|---|---|
| **Bahasa & UI** | Kotlin, Jetpack Compose, Material Design 3 |
| **Arsitektur & State** | MVVM, Clean Architecture, Kotlin Coroutines & StateFlow |
| **Jaringan** | Retrofit 2, OkHttp, Gson |
| **Backend** | Node.js, Express, SQLite (`node:sqlite`) |
| **Build System** | Gradle 9.4.1 (Kotlin DSL) |

---

## Prasyarat & Cara Menjalankan

### 1. Prasyarat Sistem
- **JDK**: Java Development Kit 17 atau 21
- **Android SDK**: `minSdk 26` (Android 8.0 Oreo), `targetSdk 37`
- **Node.js**: v18+ atau v22+ (menggunakan `node:sqlite` bawaan)
- **Gradle**: 9.4.1 (gunakan `./gradlew` atau `gradlew.bat` bawaan repositori)

### 2. Menjalankan Backend Server
```bash
cd server
npm start
# atau
node server.js
```
Server akan berjalan pada port `3000`:
- **Lokal / Browser**: `http://localhost:3000/api/`
- **Android Emulator**: `http://10.0.2.2:3000/api/`
- **Perangkat Fisik (LAN)**: `http://<IP_LAN_KOMPUTER>:3000/api/`

### 3. Build & Test Aplikasi Android
```bash
# Menjalankan unit test
./gradlew test        # Windows: gradlew.bat test

# Build Debug APK
./gradlew assembleDebug   # Windows: gradlew.bat assembleDebug
```
Berkas APK hasil build tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

---

## Konfigurasi Base URL

Secara default, aplikasi dikonfigurasi untuk terhubung ke Android Emulator melalui `http://10.0.2.2:3000/api/` (`BuildConfig.BASE_URL`). Untuk pengujian pada perangkat fisik melalui Wi-Fi/LAN, Base URL dapat diubah secara dinamis melalui `ApiClient.setBaseUrl(context, newUrl)` atau menu pengaturan aplikasi tanpa perlu kompilasi ulang.

---

## Hak Akses Peran (RBAC)

Aplikasi langsung menampilkan layar **Pilih Peran (S01)** tanpa memerlukan registrasi atau login:

| Peran | Menu BottomNav | Hak Akses Utama | Aksi Dibatasi |
|---|---|---|---|
| **Operator** | Beranda, Input, Problem, Riwayat | Input produksi mesin/lini, lapor kerusakan (+ foto), lihat riwayat kiriman sendiri | Mengubah status tiket, menghapus tiket, mengatur maintenance |
| **Leader** | Beranda, Line, Input, Problem, Riwayat | Input & rekap produksi lini/shift, pantau 10 lini produksi, lapor problem mesin | Menghapus tiket problem, mengatur maintenance mesin |
| **Teknisi** | Beranda, Line, Problem, Riwayat | Memantau antrean problem prioritas, mengubah status (`IN PROGRESS` -> `RESOLVED`), set mesin ke `MAINTENANCE` | Input data produksi harian |
| **Supervisor** | Beranda, Line, Problem, Riwayat | Pemantauan penuh 10 lini, validasi status problem, hapus laporan problem, atur status maintenance mesin | - |

---

## Matriks Kriteria Uji

| Kriteria Penerimaan | Target Data / Perilaku | Lokasi Implementasi |
|---|---|---|
| **Kalkulasi Produksi S06** | OK `850`, Reject `30` -> Total `880`, Reject Rate `3,41%`, Achievement `85,0%` | `InputProductionScreen.kt`, `CalcCard.kt`, `ManufacturingMonitoringUnitTest.kt` |
| **KPI Total Lini S02** | `9.140 / 10.000` (`91,4%`), Line Normal: `6`, Line Bermasalah: `4`, Problem: `5` | `HomeScreen.kt`, `server/server.js:/api/dashboard`, `DECISIONS.md` |
| **Detail Line 02 S04** | Total `820` OK, Status: `7` Running, `1` Stop, `1` Problem, `1` Maintenance | `LineDetailScreen.kt`, `server/db.js`, `FakeRepository.kt` |
| **Derived Status Mesin** | Stop Produksi -> `STOP`, Reduced Speed/Minor -> `PROBLEM`, RESOLVED -> `RUNNING` | `server/server.js`, `AppRepository.kt` |
| **Transisi Status Problem S09** | `OPEN` -> (Mulai Tangani) -> `IN PROGRESS` -> (Tandai Selesai) -> `RESOLVED` | `ProblemDetailScreen.kt`, `ConfirmDialog.kt`, `server/server.js` |
| **CRUD Data Produksi** | `CREATE (201)`, `READ`, `UPDATE (200)`, `DELETE (200)` | `server/server.js:/api/production`, `AppRepository.kt`, `test_server.js` |
| **Format Bahasa & Angka** | Format Indonesia: `1.000` (ribuan), `91,4%` (desimal koma), tanpa emoji | `util/Formatter.kt`, `res/values/strings.xml`, `FIDELITY_REPORT.md` |

---

## Panduan Demonstrasi (< 5 Menit)

1. **Sesi Supervisor (Dashboard & Detail Line)**:
   - Buka aplikasi -> pilih kartu **Supervisor** -> masuk ke **Beranda**.
   - Verifikasi KPI: Total Output `9.140 / 10.000` (`91,4%`), Line Normal `6`, Line Bermasalah `4`, Problem `5`.
   - Buka menu **Line** -> pilih **Line 02** -> verifikasi Target `1.000`, Aktual `820`, Gap `-180`, dan output Mesin 01-10 (`100, 95, 0, 100, 0, 90, 85, 100, 100, 50`).
2. **Sesi Operator (Input Produksi & Kalkulasi Otomatis)**:
   - Ketuk avatar di pojok kanan atas -> **Ganti Peran** -> pilih **Operator**.
   - Buka tab **Input**, masukkan Produksi OK `850` dan Reject `30`.
   - Verifikasi **CalcCard** menampilkan Total `880`, Reject Rate `3,41%`, Achievement `85,0%`.
   - Tekan **Simpan Data Produksi**, lalu cek di tab **Kiriman Saya**.
3. **Sesi Teknisi (Penanganan Problem)**:
   - Ganti peran ke **Teknisi** -> buka tiket **#P001** (Mesin 03 - `STOP`).
   - Tekan **Mulai Tangani Problem** (`IN PROGRESS`), lalu **Tandai Selesai** (`RESOLVED`).
   - Status Mesin 03 otomatis kembali ke `RUNNING`.
4. **Sesi Lapor Problem & Aksi Supervisor**:
   - Buka menu **Problem** -> ketuk **+** (FAB) -> lapor problem untuk Line 02 Machine 03 dengan dampak **Stop Produksi**.
   - Ganti peran ke **Supervisor** -> buka tiket tersebut -> tekan **Hapus Laporan Problem** -> konfirmasi.

---

## Galeri Tangkapan Layar

<details>
<summary>Lihat seluruh tangkapan layar aplikasi (22 layar utama, 360x800 dp)</summary>

| Pilih Peran | Beranda Supervisor | Beranda Operator | Beranda Teknisi |
| :---: | :---: | :---: | :---: |
| ![Pilih Peran](SCREENSHOTS/01_pilih_peran.png) | ![Beranda Supervisor](SCREENSHOTS/02_beranda_supervisor.png) | ![Beranda Operator](SCREENSHOTS/02_beranda_operator.png) | ![Beranda Teknisi](SCREENSHOTS/02_beranda_teknisi.png) |

| Monitoring Line | Detail Line 02 | Detail Mesin (Teknisi) | Input Produksi |
| :---: | :---: | :---: | :---: |
| ![Monitoring Line](SCREENSHOTS/03_monitoring_line.png) | ![Detail Line](SCREENSHOTS/04_detail_line.png) | ![Detail Mesin Teknisi](SCREENSHOTS/05_detail_mesin_teknisi.png) | ![Input Produksi](SCREENSHOTS/06_input_produksi_form.png) |

| Lapor Problem | Daftar Problem | Detail Problem (Open) | Riwayat Produksi |
| :---: | :---: | :---: | :---: |
| ![Lapor Problem](SCREENSHOTS/07_lapor_problem_form.png) | ![Daftar Problem](SCREENSHOTS/08_daftar_problem.png) | ![Detail Problem Open](SCREENSHOTS/09_detail_problem_open.png) | ![Riwayat Produksi](SCREENSHOTS/10_riwayat_produksi.png) |

</details>

---

## Dokumentasi Teknis

- [DECISIONS.md](DECISIONS.md) — Dokumentasi resolusi teknis (`D01` s.d. `D04`).
- [REFERENCE_MAP.md](REFERENCE_MAP.md) — Audit 52 *screen* HTML acuan, daftar 23 *reusable composables*, dan pemetaan token CSS.
- [FIDELITY_REPORT.md](FIDELITY_REPORT.md) — Laporan kepatuhan visual *pixel-match* (`52/52 PASSED`).
- [Desain.md](Desain.md) — Spesifikasi desain sistem, token warna, tipografi, dan komponen.
- [design-reference/index.html](design-reference/index.html) — Katalog referensi interaktif hasil ekspor HTML + CSS.
