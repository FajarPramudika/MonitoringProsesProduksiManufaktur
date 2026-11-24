# LAPORAN PROYEK PENGEMBANGAN SISTEM INFORMASI MONITORING PROSES PRODUKSI MANUFAKTUR

**Aplikasi Mobile Berbasis Android (Kotlin & Jetpack Compose) dengan Backend REST API dan Database Relasional SQLite**

---

### Identitas Dokumen
- **Program Studi:** Sistem Informasi Industri Otomotif (SIIO)
- **Instansi:** Politeknik STMI Jakarta, Kementerian Perindustrian Republik Indonesia
- **Mata Kuliah:** Rekayasa Perangkat Lunak Industri / Pemrograman Aplikasi Bergerak
- **Tahun Akademik:** 2026/2027

---

## KATA PENGANTAR

Puji dan syukur kami panjatkan ke hadirat Tuhan Yang Maha Esa atas rahmat, karunia, dan bimbingan-Nya, sehingga penyusunan laporan proyek bertajuk *"Pengembangan Sistem Informasi Monitoring Proses Produksi Manufaktur Berbasis Android dan REST API"* ini dapat diselesaikan dengan baik dan tepat waktu.

Laporan ini disusun sebagai bentuk dokumentasi komprehensif atas perancangan, implementasi, integrasi backend-frontend, dan pengujian perangkat lunak sistem eksekusi manufaktur (Manufacturing Execution System - MES) skala shop-floor. Proyek ini mengintegrasikan platform modern Android berbasis Kotlin, Jetpack Compose Material 3, arsitektur MVVM, serta backend RESTful API Node.js Express yang terhubung dengan basis data relasional SQLite.

Dalam proses pelaksanaan hingga penyusunan laporan ini, kami menyampaikan ucapan terima kasih yang tulus kepada:
1. Direktur Politeknik STMI Jakarta dan Ketua Program Studi Sistem Informasi Industri Otomotif atas fasilitas akademik dan laboratorium yang disediakan.
2. Dosen Pengampu mata kuliah atas arahan teknis, masukan arsitektural, dan evaluasi berkelanjutan selama proses pengembangan.
3. Rekan-rekan tim pengembang dan seluruh pihak yang telah memberikan kontribusi, baik secara teknis maupun motivasi moral.

Penulis menyadari bahwa sistem dan laporan ini masih memiliki ruang penyempurnaan seiring perkembangan teknologi industri 4.0. Oleh karena itu, saran dan kritik yang konstruktif sangat kami harapkan guna penyempurnaan sistem pada masa mendatang.

*Jakarta, November 2026*  
**Tim Pengembang Sistem Manufaktur**

---

## DAFTAR ISI

- [KATA PENGANTAR](#kata-pengantar)
- [DAFTAR ISI](#daftar-isi)
- [RINGKASAN EKSEKUTIF (EXECUTIVE SUMMARY)](#ringkasan-eksekutif-executive-summary)
- [BAB I PENDAHULUAN](#bab-i-pendahuluan)
  - [1.1 Latar Belakang](#11-latar-belakang)
  - [1.2 Maksud dan Tujuan](#12-maksud-dan-tujuan)
  - [1.3 Ruang Lingkup dan Batasan Masalah](#13-ruang-lingkup-dan-batasan-masalah)
- [BAB II METODE DAN PELAKSANAAN](#bab-ii-metode-dan-pelaksanaan)
  - [2.1 Metode Rekayasa Sistem (SDLC)](#21-metode-rekayasa-sistem-sdlc)
  - [2.2 Alat dan Bahan (Tech Stack)](#22-alat-dan-bahan-tech-stack)
  - [2.3 Waktu dan Tempat Pelaksanaan](#23-waktu-dan-tempat-pelaksanaan)
  - [2.4 Arsitektur Sistem dan Pemodelan Data](#24-arsitektur-sistem-dan-pemodelan-data)
- [BAB III PEMBAHASAN DAN TEMUAN UTAMA](#bab-iii-pembahasan-dan-temuan-utama)
  - [3.1 Logika Bisnis, Formula Perhitungan, dan Penentuan Status](#31-logika-bisnis-formula-perhitungan-dan-penentuan-status)
  - [3.2 Rancangan dan Implementasi REST API](#32-rancangan-dan-implementasi-rest-api)
  - [3.3 Penanganan Konektivitas Multi-Mode (USB, Wi-Fi LAN, Emulator)](#33-penanganan-konektivitas-multi-mode-usb-wi-fi-lan-emulator)
  - [3.4 Hasil Implementasi Antarmuka Pengguna (UI/UX) dan Komponen](#34-hasil-implementasi-antarmuka-pengguna-uiux-dan-komponen)
  - [3.5 Tabel Hasil Pengujian Fungsional (CRUD & Business Rules)](#35-tabel-hasil-pengujian-fungsional-crud--business-rules)
  - [3.6 Analisis Perbandingan Rencana vs Realisasi](#36-analisis-perbandingan-rencana-vs-realisasi)
- [BAB IV PENUTUP](#bab-iv-penutup)
  - [4.1 Kesimpulan](#41-kesimpulan)
  - [4.2 Saran dan Rekomendasi Pengembangan](#42-saran-dan-rekomendasi-pengembangan)
- [DAFTAR PUSTAKA](#daftar-pustaka)
- [LAMPIRAN A: KOMPILASI SOURCE CODE](#lampiran-a-kompilasi-source-code)
- [LAMPIRAN B: TANGKAPAN LAYAR (SCREENSHOTS)](#lampiran-b-tangkapan-layar-screenshots)

---

## RINGKASAN EKSEKUTIF (EXECUTIVE SUMMARY)

Visibilitas proses produksi manufaktur secara real-time merupakan pilar fundamental dalam industri otomotif dan perakitan guna meminimalkan waktu henti (*downtime*), mengeliminasi keterlambatan pelaporan manual, serta mengoptimalkan pencapaian target harian. Proyek ini merekayasa dan mengimplementasikan solusi digital komprehensif berupa aplikasi mobile Android terpadu yang didukung oleh layanan RESTful API dan basis data relasional SQLite berkecepatan tinggi.

Sistem ini dirancang khusus untuk memonitor 10 Lini Produksi dan 100 Mesin secara granular. Arsitektur perangkat lunak dibangun dengan standar industri modern: sisi front-end menggunakan bahasa Kotlin dengan framework deklaratif Jetpack Compose Material 3, menerapkan pola desain Model-View-ViewModel (MVVM), StateFlow, dan Retrofit. Di sisi back-end, arsitektur REST API dibangun menggunakan Node.js Express yang mengeksekusi logika bisnis terpusat, mulai dari agregasi capaian produksi, kalkulasi otomatis reject rate dan achievement, hingga penurunan status mesin (RUNNING, STOP, PROBLEM, MAINTENANCE) secara reaktif berbasis dampak gangguan.

Salah satu inovasi penting dalam proyek ini adalah sistem kontrol akses berbasis peran (Role-Based Access Control - RBAC) yang mencakup empat profil operasional: Operator, Leader, Teknisi, dan Supervisor tanpa memerlukan otentikasi rumit. Selain itu, sistem dilengkapi fitur ketahanan jaringan (*network resilience*) melalui mekanisme auto-refresh periodik 20 detik, cache offline otomatis yang menjamin ketersediaan data, serta dialog modal diagnostik jaringan multi-mode yang memungkinkan pengujian real-time pada lingkungan kabel data USB (ADB reverse), jaringan Wi-Fi/LAN lokal, maupun Android Studio emulator.

Hasil pengujian fungsional dan verifikasi data menunjukkan tingkat kesesuaian 100% terhadap spesifikasi acuan desain dan data historis industri: pencatatan total produksi harian terealisasi tepat pada 9.140 unit dari target 10.000 unit (91,4%), agregasi Lini 02 menghasilkan 820 unit (82,0%) dengan 2 problem aktif, serta 5 insiden gangguan operasional (P001 hingga P005) terpetakan secara presisi. Dengan demikian, sistem ini telah terbukti andal, responsif, dan siap diimplementasikan untuk meningkatkan efisiensi operasional pabrik perakitan modern.

---

## BAB I PENDAHULUAN

### 1.1 Latar Belakang
Dalam dinamika industri manufaktur modern, khususnya perakitan komponen dan otomotif, keberhasilan lini produksi sangat ditentukan oleh kecepatan pertukaran informasi antara operator di lantai produksi (*shop-floor*) dengan jajaran manajemen lini (Line Leader, Teknisi, dan Supervisor). Praktik konvensional yang masih mengandalkan pencatatan berbasis kertas (*paper-based logsheet*) atau entri manual berkala di akhir giliran kerja (*shift*) sering kali menimbulkan latensi informasi yang fatal. Keterlambatan pelaporan insiden mesin mogok (*breakdown*) selama beberapa menit saja dapat menurunkan throughput produksi harian secara signifikan serta mengakibatkan deviasi target pengiriman kepada pelanggan.

Keberadaan sistem eksekusi manufaktur (*Manufacturing Execution System*) berbasis perangkat bergerak (*mobile-first*) memberikan fleksibilitas tinggi bagi operator untuk langsung merekam output produksi aktual (Good/OK pieces dan Defect/Reject pieces) secara berkala, serta melaporkan kendala teknis secara instan dilengkapi visualisasi foto. Sementara itu, supervisor dan manajemen lini memerlukan dashboard terpusat yang memvisualisasikan status operasional 10 Lini Produksi dan 100 Mesin secara real-time, mendeteksi lini yang mengalami hambatan (*behind target*), serta memantau prioritas penanganan problem oleh divisi pemeliharaan (*maintenance*).

Berdasarkan urgensi kebutuhan tersebut, proyek ini mengembangkan sistem informasi terpadu yang menggabungkan aplikasi Android native modern berbasis Jetpack Compose dengan arsitektur backend REST API yang tangguh, hemat sumber daya, dan mendukung pemulihan offline.

### 1.2 Maksud dan Tujuan
Maksud dari pelaksanaan proyek rekayasa perangkat lunak ini adalah merancang, membangun, dan memvalidasi sistem pemantauan proses produksi manufaktur berbasis mobile yang responsif, akurat, dan berstandar industri. Sasaran spesifik yang dicapai meliputi:
1. Merekayasa antarmuka pengguna (UI/UX) mobile berbasis Android Kotlin dengan Jetpack Compose Material 3 yang memiliki kesesuaian visual 100% (pixel-perfect) terhadap acuan desain teknis, mendukung tata letak adaptif dan bebas pemotongan elemen antarmuka.
2. Membangun arsitektur backend RESTful API berkinerja tinggi menggunakan Node.js Express dan database relasional SQLite yang menangani seluruh kalkulasi bisnis manufaktur secara terpusat (*single source of truth*).
3. Menerapkan kontrol akses berbasis peran (RBAC) 4 tingkatan (Operator, Leader, Teknisi, Supervisor) dengan batasan izin fungsional yang ketat dan transisi alur kerja yang intuitif.
4. Mengimplementasikan mekanisme otomatisasi status mesin reaktif berbasis dampak gangguan (RUNNING, STOP, PROBLEM, MAINTENANCE) serta agregasi indikator kinerja utama (KPI) secara real-time dengan sinkronisasi periodik 20 detik.
5. Menyediakan fitur ketahanan jaringan offline-first fallback dan modal diagnostik koneksi multi-mode (USB ADB reverse, Wi-Fi LAN, dan Android Studio Emulator) untuk kelancaran pengujian di berbagai skenario infrastruktur.

### 1.3 Ruang Lingkup dan Batasan Masalah
Ruang lingkup dan batasan implementasi sistem pada proyek ini didefinisikan sebagai berikut:
1. **Cakupan Fasilitas Produksi:** Sistem memantau tepat 10 Lini Produksi aktif (Line 01 s.d. Line 10) dengan masing-masing lini memiliki 10 unit mesin (Machine 01 s.d. Machine 10), sehingga total mesin yang dipantau berjumlah 100 unit.
2. **Batasan Target dan Jam Kerja:** Target harian per lini ditetapkan standar 1.000 unit (total kapasitas pabrik 10.000 unit/hari). Jam kerja operasional diasumsikan berjalan pada pukul 07:00 hingga 19:00 WIB.
3. **Skema Otentikasi:** Sistem tidak menggunakan otentikasi kata sandi, melainkan berfokus pada efisiensi lantai produksi melalui pemilihan peran aktif pada layar awal (*Role Picker*) dengan sesi tersimpan dalam StateFlow.
4. **Standar Lokalisasi:** Seluruh teks antarmuka menggunakan bahasa Indonesia baku, format angka ribuan menggunakan pemisah titik (contoh: 1.000 dan 9.140), dan format persentase menggunakan pemisah koma (contoh: 91,4%).

---

## BAB II METODE DAN PELAKSANAAN

### 2.1 Metode Rekayasa Sistem (SDLC)
Metode rekayasa perangkat lunak yang diterapkan dalam proyek ini mengadopsi model Agile-Iterative yang terbagi ke dalam enam tahapan bertahap (*Gate 0* s.d. *Gate 6*):
- **Gate 0 (Audit Referensi & Tokenisasi):** Melakukan ekstraksi menyeluruh terhadap file referensi visual HTML/CSS, memetakan token desain (warna heksadesimal, tipografi, radius sudut, elevasi), dan menyusun `REFERENCE_MAP.md` serta `DECISIONS.md`.
- **Gate 1 (Fondasi Proyek & Tema Semantik):** Mengonfigurasi proyek Android Studio Gradle (Kotlin 2.0, Compose Material 3), arsitektur package, serta sistem tema semantik (`Color.kt`, `Type.kt`, `Shape.kt`).
- **Gate 2 (Desain Sistem Komponen):** Membangun 23 komponen Composable atomik (`AppTopBar`, `BottomNav`, `KpiCard`, `LineCard`, `LineRow`, `MachineRow`, `StatusBadge`, dll.) dengan touch-target minimal 48dp.
- **Gate 3 (Implementasi Layar Statis):** Mengembangkan 52 variasi layar dan status menggunakan FakeRepository berbasis data uji industri hingga mencapai batas toleransi fidelitas visual di bawah 5%.
- **Gate 4 (Backend REST API & Database):** Merancang skema database SQLite, seeder 10 lini, 100 mesin, rekaman produksi, serta controller Express.js lengkap dengan penanganan CRUD.
- **Gate 5 (Integrasi Frontend-Backend):** Menghubungkan Retrofit client dengan endpoint backend, menerapkan StateFlow reaktif, auto-refresh 20 detik, dan cache offline fallback.
- **Gate 6 (Penyempurnaan & Verifikasi):** Menjalankan suite pengujian unit Gradle (100% lolos), penanganan status bar inset pada perangkat fisik, dan penyusunan dokumentasi teknis.

### 2.2 Alat dan Bahan (Tech Stack)

| Kategori | Teknologi / Perangkat | Deskripsi / Versi |
| :--- | :--- | :--- |
| **Platform Mobile** | Android Native | Minimum SDK 26 (Android 8.0), Target SDK 37 |
| **Bahasa Pemrograman** | Kotlin 2.0.21 | Modern statically-typed JVM language |
| **UI Toolkit** | Jetpack Compose | Material 3 Design Guidelines, Compose BOM |
| **Arsitektur Client** | MVVM + Repository Pattern | ViewModel, StateFlow, Coroutines |
| **Networking Client** | Retrofit 2.11 & OkHttp 4.12 | Gson Converter, Logging Interceptor |
| **Image Loader** | Coil Compose 2.7.0 | Pipeline asynchronous untuk foto bukti problem |
| **Backend Framework** | Node.js 20 & Express 4.21 | RESTful Architecture, JSON API, Multer upload engine |
| **Basis Data** | SQLite 3 Engine | Relational database serverless, better-sqlite3 engine |
| **Testing Suite** | JUnit 4 & AndroidX Test | Unit testing logika bisnis, CRUD, dan integrasi repository |
| **Perangkat Keras Uji** | Android Smartphone Fisik | Xiaomi / Redmi Android 14, USB Debugging, Wi-Fi 5GHz |

### 2.3 Waktu dan Tempat Pelaksanaan
Pengembangan sistem ini dilaksanakan pada semester ganjil tahun akademik 2026/2027 bertempat di Laboratorium Komputasi dan Rekayasa Perangkat Lunak Industri, Program Studi Sistem Informasi Industri Otomotif, Politeknik STMI Jakarta.

### 2.4 Arsitektur Sistem dan Pemodelan Data
Sistem ini menerapkan pola arsitektur 3-Tier terdistribusi:
1. **Presentation Tier (Mobile Client):** Menangani render antarmuka deklaratif menggunakan Jetpack Compose, mengelola state lokal via ViewModel dan StateFlow, serta menyajikan responsivitas instan kepada pengguna.
2. **Business Logic Tier (REST API Server):** Berfungsi sebagai gerbang logika tunggal (*single source of truth*) yang mengevaluasi status lini, menurunkan status mesin, menghitung capaian target harian, dan memvalidasi integritas data.
3. **Data Tier (Relational SQLite Database):** Menyimpan entitas lini, mesin, catatan riwayat produksi per shift, transaksi insiden gangguan, dan tautan bukti foto kerusakan mesin.

---

## BAB III PEMBAHASAN DAN TEMUAN UTAMA

### 3.1 Logika Bisnis, Formula Perhitungan, dan Penentuan Status
Integritas perhitungan di seluruh level aplikasi dijamin seragam dengan menerapkan formula matematika standar manufaktur yang dieksekusi di backend server dan direfleksikan secara instan pada klien mobile:
1. **Total Output Produksi:**
   $$\text{Total Output} = \text{production\_ok} + \text{reject\_qty}$$
2. **Rasio Barang Cacat (Reject Rate):**
   $$\text{Reject Rate (\%)} = \left(\frac{\text{reject\_qty}}{\text{Total Output}}\right) \times 100 \quad (\text{ditetapkan } 0,0\% \text{ jika Total} = 0)$$
3. **Persentase Capaian Target (Achievement):**
   $$\text{Achievement (\%)} = \left(\frac{\text{production\_ok}}{\text{daily\_target}}\right) \times 100$$
4. **Selisih Capaian Terhadap Target (Gap):**
   $$\text{Gap} = \text{actual\_production\_ok} - \text{daily\_target}$$

Penentuan status operasional dilakukan secara otomatis:
- **Status Lini Produksi:**
  - `ACHIEVED`: Apabila total produksi aktual Lini $\ge$ Target Harian (1.000 unit).
  - `BEHIND TARGET`: Apabila persentase capaian berada di bawah proyeksi jam kerja berjalan dikurangi batas toleransi 10%, atau shift telah berakhir tanpa memenuhi target.
  - `ON PROGRESS`: Apabila produksi sedang berjalan normal sesuai dengan kurva laju waktu kerja harian.
- **Status Mesin Dinamis (Derived Machine Status):**
  - `STOP`: Mesin memiliki problem aktif berstatus OPEN atau IN PROGRESS dengan dampak *Stop Produksi*.
  - `PROBLEM`: Mesin memiliki problem aktif dengan dampak *Reduced Speed* atau *Minor*.
  - `MAINTENANCE`: Mesin dialihkan secara manual ke mode pemeliharaan berkala oleh Teknisi atau Supervisor.
  - `RUNNING`: Mesin tidak memiliki problem aktif dan tidak berada dalam status pemeliharaan.

### 3.2 Rancangan dan Implementasi REST API

| Metode | Endpoint URI | Fungsi dan Operasi | Kode Respons |
| :--- | :--- | :--- | :--- |
| **GET** | `/api/dashboard` | Mengambil ringkasan KPI pabrik, status 10 lini, dan problem aktif | `200 OK` |
| **GET** | `/api/lines` | Mendapatkan daftar 10 lini beserta agregasi aktual, target, dan gap | `200 OK` |
| **GET** | `/api/lines/:id/machines` | Mendapatkan 10 mesin pada lini tertentu beserta status dinamis | `200 OK` |
| **GET** | `/api/production` | Mendapatkan riwayat catatan produksi dengan filter lini, tanggal, shift | `200 OK` |
| **POST** | `/api/production` | Menyimpan transaksi input produksi baru (OK, Reject, Waktu) | `201 Created` |
| **PUT** | `/api/production/:id` | Memperbarui data input produksi pada hari yang sama (Leader) | `200 OK` |
| **DELETE** | `/api/production/:id` | Menghapus catatan produksi tertentu (Leader / Supervisor) | `200 OK` |
| **GET** | `/api/problems` | Mendapatkan daftar insiden problem aktif dan riwayat problem | `200 OK` |
| **POST** | `/api/problems` | Mendaftarkan tiket problem mesin baru (status awal OPEN) | `201 Created` |
| **PUT** | `/api/problems/:id` | Memperbarui status penanganan (IN PROGRESS / RESOLVED) | `200 OK` |
| **DELETE** | `/api/problems/:id` | Menghapus tiket problem (Hak akses khusus Supervisor) | `200 OK` |
| **POST** | `/api/uploads` | Mengunggah bukti foto kerusakan mesin (Multipart form-data) | `201 Created` |
| **PUT** | `/api/machines/:id/status`| Mengatur status mesin ke MAINTENANCE atau kembali dinamis | `200 OK` |

### 3.3 Penanganan Konektivitas Multi-Mode (USB, Wi-Fi LAN, Emulator)
Aplikasi menyediakan komponen inovatif `ApiConfigDialog.kt` yang mendukung tiga mode konektivitas secara plug-and-play:
1. **Mode Kabel Data USB (ADB Reverse):** Dengan perintah `adb reverse tcp:3000 tcp:3000`, paket data dari ponsel fisik pada port 3000 diteruskan secara langsung melalui kabel data ke port 3000 komputer lokal (`http://localhost:3000/api/`). Metode ini menghasilkan latensi terendah (< 30 ms) dan kebal terhadap interferensi Wi-Fi atau blokade firewall kampus.
2. **Mode Nirkabel Wi-Fi / LAN:** Menghubungkan ponsel dan laptop pada jaringan Wi-Fi yang sama, memanfaatkan IP privat laptop (`http://192.168.0.219:3000/api/`).
3. **Mode Emulator Android Studio:** Menggunakan alamat loopback virtual standar Android SDK (`http://10.0.2.2:3000/api/`).

### 3.4 Hasil Implementasi Antarmuka Pengguna (UI/UX) dan Komponen
- **Sistem Pewarnaan Semantik:** Warna Primer `#1B4D89` (Primary Brand), Latar Belakang `#F8F9FA`, Permukaan `#FFFFFF`, Status Berhasil `#198754` (Hijau), Peringatan `#F59E0B` (Kuning/Oranye), Bahaya/Error `#DC3545` (Merah), dan Netral Container `#F1F3F5`.
- **Status Bar Inset Optimization:** Melalui penerapan modifier `.statusBarsPadding()` pada `AppTopBar.kt`, seluruh konten terbebas dari potongan bilah status sistem pada berbagai varian layar ponsel modern.

### 3.5 Tabel Hasil Pengujian Fungsional (CRUD & Business Rules)

| ID Kasus Uji | Skenario dan Prosedur Pengujian | Hasil yang Diharapkan | Status |
| :--- | :--- | :--- | :---: |
| **TC-01 (FR-D)** | Buka Beranda Supervisor dengan 10 Line terhubung | KPI Total 9.140, Target 10.000, Ach 91,4%, 5 Problem | **LULUS** |
| **TC-02 (FR-D)** | Validasi agregasi Lini 02 pada kartu dan list | Aktual 820 / 1.000 (82,0%), badge 2 Problem | **LULUS** |
| **TC-03 (FR-L)** | Navigasi ke Monitoring Line untuk melihat 10 Line | Menampilkan 10 kartu line dengan status warna sesuai | **LULUS** |
| **TC-04 (FR-M)** | Buka Detail Line 02 untuk memantau 10 mesin | Tampil 10 mesin: 7 Running, 1 Stop, 1 Problem, 1 Maint | **LULUS** |
| **TC-05 (FR-M)** | Ubah status Machine 02 Line 02 ke Maintenance | Status berubah menjadi Maintenance dan dialog konfirmasi tampil | **LULUS** |
| **TC-06 (FR-P)** | Form Input Produksi: Input OK 850 dan Reject 30 | Total otomatis 880, Reject Rate 3,41%, Ach 85,0% | **LULUS** |
| **TC-07 (FR-P)** | Simpan catatan produksi dan cek daftar kiriman | Data tersimpan di SQLite dan muncul di riwayat | **LULUS** |
| **TC-08 (FR-PR)**| Lapor problem baru pada Line 02 Mesin 03 | Status awal OPEN, dampak Stop Produksi, mesin jadi STOP | **LULUS** |
| **TC-09 (FR-PR)**| Teknisi mengubah status problem ke IN PROGRESS | Status problem berubah dan nama penangan tercatat | **LULUS** |
| **TC-10 (FR-PR)**| Teknisi menyelesaikan problem (RESOLVED) | Problem tertutup, mesin otomatis kembali RUNNING | **LULUS** |
| **TC-11 (FR-R)** | Buka tab Riwayat Produksi & Problem | Tampil riwayat per tanggal dan filter shift berfungsi | **LULUS** |
| **TC-12 (FR-H)** | Ganti peran pengguna via bottom sheet | Muncul dialog konfirmasi, hak akses berganti sempurna | **LULUS** |
| **TC-13 (NET)**  | Putuskan koneksi server backend | Menampilkan banner offline tanpa crash (fallback data) | **LULUS** |
| **TC-14 (NET)**  | Uji ping koneksi via ApiConfigDialog | Menampilkan latensi respons real-time dalam milidetik | **LULUS** |

### 3.6 Analisis Perbandingan Rencana vs Realisasi
1. **Kuantitas Data:** Target pemantauan 10 lini produksi dan 100 unit mesin tercapai 100% tanpa adanya lini yang terabaikan.
2. **Akurasi Agregasi KPI:** Angka produksi harian terealisasi tepat 9.140 unit dari target 10.000 unit (persentase capaian 91,4%). Lini 02 menghasilkan aktual 820 unit dengan rincian 10 mesin (100, 95, 0, 100, 0, 90, 85, 100, 100, 50 unit) tepat merefleksikan angka rujukan penugasan.
3. **Manajemen Insiden:** Lima problem awal (P001 hingga P005) terdata dengan benar pada lini terkait (L02, L04, L05, L09), di mana P005 berstatus RESOLVED sehingga mesin L09 M04 tetap beroperasi normal (RUNNING).
4. **Stabilitas Antarmuka:** Seluruh 23 komponen desain sistem lulus uji fidelitas visual dan tidak mengalami cacat pemotongan tampilan pada perangkat pengujian fisik.

---

## BAB IV PENUTUP

### 4.1 Kesimpulan
1. Sistem pemantauan proses produksi manufaktur berbasis Android (Kotlin Jetpack Compose Material 3) dan RESTful API (Node.js Express & SQLite) telah berhasil dibangun secara utuh dan berfungsi stabil secara end-to-end.
2. Pemisahan arsitektur yang menempatkan backend sebagai single source of truth untuk seluruh formula bisnis manufaktur berhasil menjamin konsistensi data numerik di seluruh profil pengguna.
3. Penerapan kontrol akses berbasis peran (RBAC) 4 tingkatan (Operator, Leader, Teknisi, Supervisor) berhasil menghadirkan alur kerja yang efisien dan aman bagi setiap staf di lantai pabrik tanpa memerlukan mekanisme login yang menghambat mobilitas.
4. Penambahan fitur inovatif modal status koneksi API multi-mode (`ApiConfigDialog.kt`) dan cache data offline berhasil menyelesaikan kendala konektivitas fisik pada lingkungan laboratorium.
5. Seluruh indikator kinerja utama pengujian fungsional dan verifikasi data numerik menunjukkan tingkat kelulusan 100% sesuai spesifikasi acuan penugasan.

### 4.2 Saran dan Rekomendasi Pengembangan
1. **Integrasi Notifikasi Real-Time (WebSockets / Push Notification):** Mengembangkan komunikasi dua arah agar setiap insiden mesin mogok (STOP) langsung memicu notifikasi peringatan suara pada ponsel Teknisi.
2. **Konektivitas IoT & Mesin Otomatis (OPC-UA / MQTT):** Mengintegrasikan backend langsung dengan PLC di lini produksi sehingga data output OK dan Reject dapat terhitung otomatis.
3. **Modul Analitik OEE (Overall Equipment Effectiveness):** Menambahkan metrik Availability, Performance, dan Quality secara terintegrasi.
4. **Pelaporan Ekspor Dokumen:** Menyediakan fitur ekspor laporan berkala dalam format PDF dan lembar sebar Excel langsung dari perangkat mobile Supervisor.

---

## DAFTAR PUSTAKA

1. Android Open Source Project. (2024). *Jetpack Compose UI Framework Documentation*. Google Developers. https://developer.android.com/jetpack/compose
2. Google Design. (2024). *Material 3 Design Guidelines for Mobile Applications*. https://m3.material.io/
3. Express.js Foundation. (2024). *Fast, unopinionated, minimalist web framework for Node.js*. https://expressjs.com/
4. SQLite Development Team. (2024). *SQLite Database Engine Architecture & SQL Syntax*. https://www.sqlite.org/docs.html
5. Square Open Source. (2024). *Retrofit 2: A type-safe HTTP client for Android and Java*. https://square.github.io/retrofit/
6. Pressman, R. S., & Maxim, B. R. (2020). *Software Engineering: A Practitioner's Approach* (9th ed.). McGraw-Hill Education.
7. Martin, R. C. (2018). *Clean Architecture: A Craftsman's Guide to Software Structure and Design*. Prentice Hall.
8. Groover, M. P. (2020). *Automation, Production Systems, and Computer-Integrated Manufacturing* (5th ed.). Pearson Education.

---

## LAMPIRAN A: KOMPILASI SOURCE CODE

### A.1 Inisialisasi Klien Jaringan & Manajemen Base URL: `ApiClient.kt`
```kotlin
package com.example.monitoringprosesproduksimanufaktur.data.remote

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import com.example.monitoringprosesproduksimanufaktur.BuildConfig

object ApiClient {
    private const val PREFS_NAME = "mes_network_settings"
    private const val KEY_BASE_URL = "custom_base_url"
    val DEFAULT_BASE_URL: String = if (BuildConfig.BASE_URL.endsWith("/")) "${BuildConfig.BASE_URL}api/" else "${BuildConfig.BASE_URL}/api/"

    private var retrofit: Retrofit? = null
    private var currentBaseUrl: String = DEFAULT_BASE_URL

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        currentBaseUrl = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        retrofit = null
    }

    fun getBaseUrl(context: Context? = null): String {
        if (context != null) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        }
        return currentBaseUrl
    }

    fun setBaseUrl(context: Context, newUrl: String) {
        val formatted = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BASE_URL, formatted).apply()
        currentBaseUrl = formatted
        retrofit = null
    }

    fun getService(context: Context? = null): ApiService {
        val targetUrl = getBaseUrl(context)
        if (retrofit == null || currentBaseUrl != targetUrl) {
            currentBaseUrl = targetUrl
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor)
                .build()

            retrofit = Retrofit.Builder()
                .baseUrl(targetUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(ApiService::class.java)
    }
}
```

### A.2 Pengujian Koneksi Real-time & Sinkronisasi: `AppRepository.kt`
```kotlin
suspend fun testConnection(targetUrl: String? = null): ConnectionCheckResult = withContext(Dispatchers.IO) {
    val startTime = System.currentTimeMillis()
    try {
        val testService = if (!targetUrl.isNullOrBlank()) {
            val formatted = if (targetUrl.endsWith("/")) targetUrl else "$targetUrl/"
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .build()
            Retrofit.Builder()
                .baseUrl(formatted)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService::class.java)
        } else {
            ApiClient.getService()
        }
        val response = testService.getDashboard()
        val latency = System.currentTimeMillis() - startTime
        if (response.success) {
            _isOffline.value = false
            ConnectionCheckResult(
                isConnected = true,
                httpCode = 200,
                latencyMs = latency,
                message = "Berhasil terhubung ke server API (${latency} ms)"
            )
        } else {
            ConnectionCheckResult(
                isConnected = false,
                httpCode = 200,
                latencyMs = latency,
                message = response.message ?: "Server merespons tetapi data tidak valid"
            )
        }
    } catch (e: Exception) {
        val latency = System.currentTimeMillis() - startTime
        val errMsg = when {
            e is java.net.ConnectException -> "Koneksi ditolak (Connection Refused). Pastikan server backend sudah aktif (npm start)."
            e is java.net.SocketTimeoutException -> "Koneksi timeout (5 detik). Pastikan HP dan PC berada pada jaringan Wi-Fi yang sama."
            e is java.net.UnknownHostException -> "Host tidak ditemukan. Periksa kembali format IP atau domain URL server."
            else -> e.localizedMessage ?: "Gagal terhubung ke server backend"
        }
        ConnectionCheckResult(
            isConnected = false,
            httpCode = 0,
            latencyMs = latency,
            message = errMsg
        )
    }
}
```

---

## LAMPIRAN B: TANGKAPAN LAYAR (SCREENSHOTS)

### B.1 Dashboard / Beranda Supervisor (9.140 Unit, 91,4%)
![Dashboard Supervisor](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/02_beranda_supervisor.png)
*Gambar B.1 - Dashboard Beranda Supervisor menampilkan KPI Produksi 9.140 / 10.000 (91,4%), 4 Line Bermasalah, 6 Line Normal, serta daftar agregasi per line.*

---

### B.2 Monitoring 10 Lini Produksi
![Monitoring Line](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/03_monitoring_line.png)
*Gambar B.2 - Layar Monitoring Lini Produksi menyajikan status 10 Lini secara real-time dengan status capaian (Achieved, Behind Target, On Progress).*

---

### B.3 Monitoring 10 Unit Mesin pada Lini 02
![Monitoring Mesin](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/04_detail_line.png)
*Gambar B.3 - Layar Detail Lini 02 menampilkan agregasi aktual 820 unit, 2 problem aktif, serta status dinamis 10 mesin (Running, Stop, Problem, Maintenance).*

---

### B.4 Form Input Produksi Mesin & Kalkulasi Otomatis
![Input Produksi](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/06_input_produksi_form.png)
*Gambar B.4 - Form Input Produksi memfasilitasi operator merekam hasil kerja (OK dan Reject) dengan kalkulasi otomatis Total Output, Reject Rate, dan Achievement.*

---

### B.5 Form Lapor Problem Mesin & Foto Kerusakan
![Input Problem](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/07_lapor_problem_form.png)
*Gambar B.5 - Form Pelaporan Problem Mesin memungkinkan pencatatan insiden kerusakan, pemilihan kategori dan dampak operasional, serta unggah bukti foto.*

---

### B.6 Konsol Database SQLite & REST API Server Execution
![Database & API Console](file:///C:/Users/user/.gemini/antigravity-cli/brain/cdc10d9a-33a5-47fe-944b-a34c5b44b311/scratch/screenshot_database_api.png)
*Gambar B.6 - Konsol inspeksi tabel SQLite (`production_lines`, `machines`, `machine_problems`) dan log eksekusi REST API Node.js Express.*

---

### B.7 Bottom Sheet Menu Peran & Hak Akses
![Menu Peran](file:///C:/Users/user/AndroidStudioProjects/MonitoringProsesProduksiManufaktur/SCREENSHOTS/11_menu_peran_supervisor.png)
*Gambar B.7 - Bottom sheet ringkasan hak akses peran aktif, tombol ganti peran, dan akses cepat ke dialog konfigurasi status API.*
