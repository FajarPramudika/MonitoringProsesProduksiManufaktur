# Manufacturing Production Monitoring (MES Mobile App)

[![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](<https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white>)](https://developer.android.com/jetpack/compose)
[![Min SDK](<https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-3DDC84?style=flat-square&logo=android&logoColor=white>)](https://developer.android.com/about/versions/oreo)
[![Backend](<https://img.shields.io/badge/Backend-Node.js%20%2B%20Express%20%2B%20SQLite-339933?style=flat-square&logo=nodedotjs&logoColor=white>)](https://nodejs.org/)

Aplikasi mobile Android **Manufacturing Execution System (MES)** untuk memantau proses produksi manufaktur secara *real-time* pada **10 lini produksi** dan **100 mesin**. Dibangun dengan **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Retrofit**, dan **StateFlow**, serta dilengkapi *companion* REST API mandiri berbasis **Node.js + Express + SQLite**.

---

## Daftar Isi

- [Fitur Utama](#fitur-utama)
- [Arsitektur Sistem](#arsitektur-sistem)
- [Teknologi yang Digunakan](#teknologi-yang-digunakan)
- [Prasyarat &amp; Cara Menjalankan](#prasyarat--cara-menjalankan)
- [Konfigurasi Base URL](#konfigurasi-base-url)
- [Hak Akses Peran (RBAC)](#hak-akses-peran-rbac)
- [Matriks Kriteria Uji](#matriks-kriteria-uji)
- [Panduan Demonstrasi (&lt; 5 Menit)](#panduan-demonstrasi--5-menit)
- [Galeri Tangkapan Layar](#galeri-tangkapan-layar)
- [Dokumentasi Teknis](#dokumentasi-teknis)

---

## Fitur Utama

- **Pemantauan Real-Time 10 Lini & 100 Mesin**: Ringkasan KPI pabrik (output aktual, target, *achievement*, dan problem aktif) dengan *auto-refresh* setiap 20 detik saat aplikasi berada di *foreground*.
- **Role-Based Access Control (RBAC) dengan Login**: Sesi akun tersimpan hingga logout, token dikirim ke REST API, dan menu/aksi mengikuti role yang diberikan server.
- **Input Produksi & Kalkulasi Otomatis**: Perhitungan otomatis Total Output, *Reject Rate*, dan *Target Achievement* secara langsung saat operator mengisi data produksi.
- **Manajemen Siklus Hidup Problem**: Teknisi mengajukan perbaikan untuk verifikasi Supervisor (`IN_PROGRESS` -> `PENDING_APPROVAL` -> `CLOSED` atau kembali ke `IN_PROGRESS`); mesin tetap `MAINTENANCE` sampai disetujui.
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

| Lapisan                      | Teknologi                                               |
| ---------------------------- | ------------------------------------------------------- |
| **Bahasa & UI**        | Kotlin, Jetpack Compose, Material Design 3              |
| **Arsitektur & State** | MVVM, Clean Architecture, Kotlin Coroutines & StateFlow |
| **Jaringan**           | Retrofit 2, OkHttp, Gson                                |
| **Backend**            | Node.js, Express, SQLite (`node:sqlite`)              |
| **Build System**       | Gradle 9.4.1 (Kotlin DSL)                               |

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

Aplikasi menampilkan layar **Login** saat belum ada sesi. Admin pertama dibuat melalui setup backend; Admin lalu membuat satu akun untuk masing-masing role Operator, Leader, Teknisi, dan Supervisor. Role tidak dapat dipilih dari aplikasi.

| Peran                | Menu BottomNav                         | Hak Akses Utama                                                                                                     | Aksi Dibatasi                                                |
| -------------------- | -------------------------------------- | ------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------ |
| **Operator**   | Beranda, Input, Problem, Riwayat       | Input produksi mesin/lini, lapor kerusakan (+ foto), lihat riwayat kiriman sendiri                                  | Mengubah status tiket, menghapus tiket, mengatur maintenance |
| **Leader**     | Beranda, Line, Input, Problem, Riwayat | Input & rekap produksi lini/shift, pantau 10 lini produksi, lapor problem mesin                                     | Menghapus tiket problem, mengatur maintenance mesin          |
| **Teknisi**    | Beranda, Line, Problem, Riwayat        | Memantau antrean problem prioritas, mengubah status (`IN PROGRESS` -> `RESOLVED`), set mesin ke `MAINTENANCE` | Input data produksi harian                                   |
| **Supervisor** | Beranda, Line, Problem, Riwayat        | Pemantauan penuh 10 lini, validasi status problem, hapus laporan problem, atur status maintenance mesin             | -                                                            |
| **Admin** | Beranda, Line, Input, Problem, Riwayat | Kelola akun pengguna dan akses operasional administratif | Approval penyelesaian masalah tetap khusus Supervisor |
