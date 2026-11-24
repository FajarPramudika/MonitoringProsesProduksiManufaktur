# PRD – Aplikasi Mobile Manufacturing Production Monitoring

**Versi:** 1.0 (Draft) · **Tanggal:** 24 November 2026 · **Platform:** Android (Kotlin) + REST API · **Sumber:** Soal Praktikum Pengembangan Aplikasi Mobile – Monitoring Proses Produksi Manufaktur

---

## 1. Ringkasan Produk

Aplikasi mobile Android untuk memantau output produksi dan status mesin pada perusahaan manufaktur dengan **10 line produksi × 10 mesin (total 100 mesin)**, serta mencatat permasalahan mesin langsung dari lapangan. Aplikasi adalah miniatur *Manufacturing Execution System* (MES) yang berfokus pada sisi monitoring: output produksi, status mesin, dan pelaporan gangguan.

Data disimpan di server (database + REST API) sehingga dapat diakses lintas pengguna (operator, leader, teknisi, supervisor) secara konsisten.

## 2. Latar Belakang dan Masalah

- Pencatatan produksi dan gangguan mesin cenderung manual sehingga lambat dan rawan salah.
- Supervisor sulit melihat kondisi 10 line secara ringkas dan real-time.
- Laporan gangguan tidak terstruktur (kategori, dampak, foto, status penanganan tidak terlacak).
- Tidak ada histori terpusat berdasarkan line, mesin, tanggal, dan shift.

## 3. Tujuan dan Metrik Keberhasilan

| Tujuan | Indikator keberhasilan |
| --- | --- |
| Dashboard ringkas kondisi produksi | Dashboard memuat 8 ringkasan utama dari data server (bukan angka statis) |
| Monitoring line & mesin | 10 line dan 10 mesin/line tampil dengan status berwarna dan perhitungan otomatis |
| Input produksi dari mobile | Data OK/Reject tersimpan via API dan langsung tampil di Monitoring Line |
| Pelaporan problem | Problem terkirim dengan kategori, dampak, foto opsional, dan siklus status OPEN → IN PROGRESS → RESOLVED |
| Integrasi API | Semua operasi GET/POST/PUT berjalan dengan penanganan error yang jelas |
| Kesiapan demo | Skenario end-to-end proyek akhir dapat didemonstrasikan (video 5–10 menit) |

## 4. Pengguna (Persona)

Soal tidak mendefinisikan autentikasi, namun skenario menyebut empat peran. Diasumsikan peran sederhana (pilih peran/nama saat masuk atau login ringan).

| Peran | Kebutuhan utama |
| --- | --- |
| **Operator** | Input produksi, lapor problem mesin (dengan foto) |
| **Leader** | Input produksi per line/shift, memantau line |
| **Teknisi** | Melihat problem, memperbarui status (IN PROGRESS / RESOLVED) |
| **Supervisor** | Dashboard, monitoring line/mesin, histori, rekap |

## 5. Ruang Lingkup

**In scope (wajib):** Dashboard, Monitoring Line, Monitoring Mesin, Input Produksi, Input Problem Mesin, Riwayat, integrasi REST API + database, penanganan error.

**Bonus (opsional):** grafik produksi, notifikasi problem, analisis downtime, OEE sederhana.

**Out of scope (diasumsikan):** integrasi sensor/PLC real-time, manajemen user penuh dan RBAC server-side, multi-pabrik, perencanaan target dinamis per hari (target tetap 1.000/line/hari), aplikasi iOS.

## 6. Hasil Analisis Dokumen Sumber

### 6.1 Struktur dan bobot

Enam praktikum dengan bobot total 100: Dashboard 15, Monitoring Line 20, Monitoring Mesin 15, Input Produksi 15, Input Problem 20, Integrasi API/DB 15. Fitur Monitoring Line dan Input Problem berbobot terbesar, sehingga perlu prioritas kualitas tertinggi.

### 6.2 Verifikasi data contoh (konsisten)

- Total aktual dashboard: 950+820+1.020+900+750+980+870+1.050+920+880 = **9.140** (91,4% dari target 10.000) ✔
- Total problem: 2+1+1+1 = **5**, sesuai 5 contoh problem (P001–P005) ✔
- Produksi 10 mesin Line 02 pada contoh = 100+95+0+100+0+90+85+100+100+50 = **820**, sama dengan aktual Line 02 ✔. Artinya **aktual line = jumlah produksi seluruh mesinnya**.
- Contoh perhitungan: Total 850+30 = 880; Reject Rate 30/880 = 3,41%; Achievement 850/1.000 = 85% ✔

### 6.3 Ambiguitas, ketidakkonsistenan, dan asumsi keputusan

| # | Temuan | Asumsi/keputusan untuk PRD |
| --- | --- | --- |
| A1 | **Rumus Achievement berbeda**: Praktikum 2 = Aktual/Target; Praktikum 4 = Produksi **OK**/Target | Gunakan satu definisi: **Achievement = Produksi OK ÷ Target × 100%** (hanya produk baik yang dihitung). *Aktual* = Total OK per hari. Catatan: angka contoh dashboard (950, 820, …) diperlakukan sebagai produksi OK |
| A2 | Kriteria **BEHIND TARGET** tidak didefinisikan ("berdasarkan waktu/kriteria") | Hitung target proporsional berjam kerja: bila achievement < persentase waktu shift/hari yang sudah berjalan (dengan toleransi 10 poin) → BEHIND TARGET; lihat §8.3 |
| A3 | **Line normal/bermasalah** tidak didefinisikan; Line 09 tercatat 1 problem padahal P005 sudah RESOLVED | Line **bermasalah** = punya ≥1 problem berstatus OPEN/IN PROGRESS. Kolom "Problem" dashboard menampilkan problem aktif. *Konsekuensi:* data contoh Line 09 (1 problem) tidak cocok dengan aturan ini; seed data perlu disesuaikan atau jumlah problem menghitung semua problem hari ini. **Perlu konfirmasi dosen (lihat §15)** |
| A4 | Status mesin (RUNNING/STOP/PROBLEM/MAINTENANCE) tersimpan di tabel `machines`, tetapi tidak ada endpoint update status mesin | Status mesin **diturunkan otomatis** dari problem: problem aktif dengan dampak Stop Produksi → STOP/PROBLEM; MAINTENANCE diatur manual oleh teknisi/supervisor (endpoint tambahan) |
| A5 | **Upload foto**: tabel punya `photo_url`, tapi API hanya JSON | Tambah endpoint upload (multipart) `POST /api/problems/{id}/photo` atau `POST /api/uploads`; `photo_url` diisi dari hasil upload |
| A6 | Pilihan "**All Line**" pada field Mesin; `machine_id` opsional | Bila mesin tidak dipilih, record dianggap produksi level line dan dihitung ke aktual line |
| A7 | Tidak ada autentikasi/otorisasi | Gunakan pemilihan peran sederhana di aplikasi; autentikasi token adalah peningkatan opsional |
| A8 | Target hanya ada di contoh (1.000/line) dan tidak ada di skema tabel | Tambah kolom `daily_target` pada `production_lines` (default 1.000) |
| A9 | `shift` dan `jam produksi` ada di form, jam tidak ada di tabel | Simpan jam di `created_at`/tambah kolom `production_time` |
| A10 | Contoh machine status "Stop" vs "Stop Produksi" (dampak) dan "Sensor"/"Quality" kategori | Gunakan nilai enum tetap: `STOP_PRODUCTION`, `REDUCED_SPEED`, `MINOR` |

## 7. Arsitektur Tingkat Tinggi

- **Klien:** Android native, Kotlin, arsitektur MVVM (ViewModel + Repository), Retrofit + OkHttp + Gson/Moshi/kotlinx.serialization, Coroutines/Flow, Navigation Component, RecyclerView/Compose list, Material Design 3.
- **Server:** REST API (framework bebas, mis. Laravel, Node/Express, atau Spring Boot) + database relasional (MySQL/PostgreSQL).
- **Penyimpanan lokal (tahap 4 rekomendasi):** cache sederhana (Room/SharedPreferences/file) untuk data line & mesin agar aplikasi tetap menampilkan data terakhir saat offline.
- **Foto:** diambil dari kamera/galeri, dikompres sebelum upload.

## 8. Kebutuhan Fungsional

Prioritas: **P0** = wajib, **P1** = penting, **P2** = bonus.

### 8.1 Dashboard (P0) – 15%

| ID | Kebutuhan |
| --- | --- |
| FR-D1 | Menampilkan: total line (10), total mesin (100), produksi hari ini, target total, achievement total, jumlah line normal, jumlah line bermasalah, jumlah problem mesin aktif |
| FR-D2 | Indikator warna pada achievement dan status line (hijau ≥ 100%, kuning 85–99%, merah < 85% — ambang dapat dikonfigurasi) |
| FR-D3 | Tabel/daftar ringkas 10 line: Target, Aktual, Achievement, Problem |
| FR-D4 | Tap pada line membuka detail line (Monitoring Mesin line tersebut) |
| FR-D5 | Data dari `GET /api/dashboard`; ada pull-to-refresh dan *loading/empty/error state* |
| FR-D6 | Daftar problem terbaru/aktif ditampilkan dan bisa difilter berdasarkan line/mesin |

**Acceptance criteria:** dengan data contoh, dashboard menampilkan total target 10.000, aktual 9.140, achievement 91,4%, dan 5 problem; nilai berubah setelah input produksi/problem baru tanpa mengubah kode.

### 8.2 Monitoring Line (P0) – 20%

| ID | Kebutuhan |
| --- | --- |
| FR-L1 | Menampilkan 10 line (Line 01–10) dalam RecyclerView/Card |
| FR-L2 | Setiap kartu: nama line, target, aktual, gap, achievement, jumlah mesin, jumlah mesin bermasalah, status |
| FR-L3 | **Achievement = OK ÷ Target × 100%; Gap = Aktual − Target** dihitung otomatis (di server atau klien, konsisten) |
| FR-L4 | Status: **ACHIEVED** (aktual ≥ target), **ON PROGRESS**, **BEHIND TARGET** (lihat aturan §8.3) dengan warna berbeda |
| FR-L5 | Memilih line membuka detail 10 mesin |
| FR-L6 | Data hasil Input Produksi langsung tercermin di halaman ini |
| FR-L7 | Filter tanggal (default hari ini) dan shift |

### 8.3 Aturan Status Line (asumsi)

- ACHIEVED: Aktual ≥ Target.
- BEHIND TARGET: Aktual < Target **dan** achievement lebih rendah dari persentase waktu kerja yang telah berjalan dikurangi toleransi (default 10 poin); atau hari/shift sudah berakhir tanpa mencapai target.
- ON PROGRESS: selain kondisi di atas.
- Parameter (jam kerja, toleransi) disimpan sebagai konfigurasi.

### 8.4 Monitoring Mesin per Line (P0) – 15%

| ID | Kebutuhan |
| --- | --- |
| FR-M1 | Menampilkan 10 mesin (Machine 01–10) untuk line terpilih: nama, status, produksi |
| FR-M2 | Status: RUNNING (hijau), STOP (merah), PROBLEM (oranye), MAINTENANCE (biru/abu) |
| FR-M3 | Ringkasan jumlah mesin per status (mis. Running 7, Stop 1, Problem 1, Maintenance 0) |
| FR-M4 | Tap mesin membuka detail: status, produksi hari ini, histori ringkas, problem aktif |
| FR-M5 | Mesin bermasalah menampilkan deskripsi problem, dampak, dan status penanganan |
| FR-M6 | Tombol cepat "Lapor Problem" dari detail mesin dengan line & mesin terisi otomatis |

**Acceptance criteria (Line 02):** 7 RUNNING, 1 STOP (M03), 1 PROBLEM (M05), total produksi 820, dan deskripsi problem tampil untuk M03 dan M05.

### 8.5 Input Produksi (P0) – 15%

| Field | Tipe/validasi |
| --- | --- |
| Line produksi | Dropdown Line 01–10, wajib |
| Mesin | Dropdown Machine 01–10 atau **All Line**, wajib |
| Tanggal produksi | Date picker, default hari ini, tidak boleh masa depan |
| Shift | Shift 1/2/3, wajib |
| Jam produksi | Time picker, wajib |
| Produksi OK | Integer ≥ 0, wajib |
| Reject | Integer ≥ 0, wajib |
| Nama operator | Teks, wajib |
| Catatan | Teks opsional |

| ID | Kebutuhan |
| --- | --- |
| FR-P1 | Total output dihitung otomatis (OK + Reject) dan ditampilkan real-time pada form |
| FR-P2 | Reject Rate = Reject ÷ Total × 100% (hindari pembagian nol saat total = 0) |
| FR-P3 | Simpan via `POST /api/production`; tampilkan sukses/gagal |
| FR-P4 | Setelah tersimpan, Monitoring Line dan Dashboard ter-refresh |
| FR-P5 | Rekap produksi berdasarkan line, shift, dan tanggal (filter + total) |
| FR-P6 | Mencegah *double submit* (tombol disabled saat loading) |

**Acceptance criteria:** input OK 850, Reject 30 → Total 880, Reject Rate 3,41%, Achievement 85% (target 1.000).

### 8.6 Input Problem Mesin (P0) – 20%

| Field | Tipe/validasi |
| --- | --- |
| Line produksi | Dropdown, wajib |
| Nomor mesin | Dropdown Mesin 01–10 sesuai line, wajib |
| Tanggal/waktu kejadian | Date-time picker, default sekarang |
| Kategori | Electrical, Mechanical, Sensor, Quality, Other |
| Deskripsi | Teks, wajib (min. 10 karakter) |
| Dampak | Stop Produksi / Reduced Speed / Minor |
| Pelapor | Nama operator, wajib |
| Foto | Opsional (kamera/galeri) |
| Status | OPEN (default saat dibuat); IN PROGRESS / RESOLVED saat diperbarui |

| ID | Kebutuhan |
| --- | --- |
| FR-PR1 | Form lapor problem dengan pemilihan line → mesin berjenjang |
| FR-PR2 | Foto opsional dengan pratinjau dan kompresi; gagal upload tidak membatalkan laporan tanpa pemberitahuan |
| FR-PR3 | Simpan via `POST /api/problems` |
| FR-PR4 | Daftar problem dengan filter line/mesin/status/tanggal; tampil juga di dashboard |
| FR-PR5 | Teknisi/supervisor dapat memperbarui status via `PUT /api/problems/{id}` (OPEN → IN PROGRESS → RESOLVED); saat RESOLVED, `resolved_at` terisi |
| FR-PR6 | Dampak Stop Produksi mengubah status mesin menjadi STOP/PROBLEM; saat RESOLVED status kembali RUNNING bila tidak ada problem aktif lain |
| FR-PR7 | Detail problem: semua field + foto + riwayat perubahan status |

**Data contoh (seed):** P001 (L02-M03, Sensor tidak mendeteksi produk, Stop, OPEN); P002 (L02-M05, Motor conveyor panas, Stop, IN PROGRESS); P003 (L04-M07, Tekanan pneumatik rendah, Reduced Speed, OPEN); P004 (L05-M02, Hasil produk tidak sesuai, Minor, OPEN); P005 (L09-M04, Mesin mengalami vibrasi, Stop, RESOLVED).

### 8.7 Riwayat (P0)

| ID | Kebutuhan |
| --- | --- |
| FR-H1 | Histori produksi dan problem dengan filter line, mesin, tanggal (rentang), dan shift |
| FR-H2 | Pagination/infinite scroll untuk data besar |
| FR-H3 | Tab terpisah: Histori Produksi dan Histori Problem |

### 8.8 Bonus (P2)

- **Grafik produksi:** output per jam/shift/hari (line/bar chart).
- **Notifikasi problem:** push (FCM) atau polling lokal saat mesin PROBLEM/STOP.
- **Analisis downtime:** durasi downtime per mesin/line/shift dari `reported_at`–`resolved_at`.
- **OEE sederhana:** Availability × Performance × Quality; Quality = OK ÷ Total.

## 9. Alur Pengguna Utama (Skenario Proyek Akhir)

1. Supervisor membuka **Dashboard** dan melihat 10 line beserta ringkasan.
2. Memilih **Line 03** → melihat 10 mesin dan status masing-masing.
3. Operator menemukan masalah pada **Machine 05** → membuka **Input Problem**, memilih kategori, mengisi deskripsi dan dampak, mengambil foto → kirim ke server.
4. **Dashboard** menunjukkan jumlah problem bertambah dan status mesin berubah.
5. Teknisi membuka daftar problem → mengubah status ke **IN PROGRESS**, lalu **RESOLVED**.
6. Supervisor membuka **Riwayat** dan memfilter berdasarkan line, tanggal, dan shift.

## 10. Navigasi dan Struktur Layar

Bottom navigation: **Dashboard · Monitoring · Input · Problem · Riwayat**

| Layar | Isi utama |
| --- | --- |
| Dashboard | Kartu ringkasan, daftar 10 line, problem aktif |
| Monitoring Line | Daftar 10 kartu line |
| Detail Line / Monitoring Mesin | Ringkasan status + 10 mesin |
| Detail Mesin | Status, produksi, problem, tombol lapor |
| Input Produksi | Form + kalkulasi otomatis + rekap |
| Input Problem | Form + foto |
| Daftar & Detail Problem | Filter, update status (teknisi/supervisor) |
| Riwayat | Tab produksi/problem + filter |

**Panduan UI:** Material Design 3, kontras warna status memadai (jangan hanya mengandalkan warna — tambahkan label/ikon), UI ringkas, dukungan mode terang/gelap opsional.

## 11. Model Data

Mengikuti skema yang disarankan soal, dengan penyesuaian (**tebal** = tambahan).

**production\_lines:** id, line\_code, line\_name, description, is\_active, **daily\_target (default 1000)**

**machines:** id, line\_id (FK), machine\_code, machine\_name, status (RUNNING/STOP/PROBLEM/MAINTENANCE)

**production\_records:** id, line\_id (FK), machine\_id (FK, nullable), production\_date, shift, **production\_time**, production\_ok, reject\_qty, operator\_name, **notes**, created\_at

**machine\_problems:** id, line\_id (FK), machine\_id (FK), problem\_category, description, impact, reported\_by, photo\_url (nullable), problem\_status, reported\_at, resolved\_at (nullable), **updated\_by**

**Data awal (seed):** 10 line, 100 mesin (Machine 01–10 per line), contoh produksi per line sesuai tabel dashboard, 5 problem contoh.

**Aturan integritas:** reject\_qty dan production\_ok ≥ 0; shift ∈ {1,2,3}; kombinasi line–mesin harus valid; `resolved_at` hanya terisi saat status RESOLVED.

## 12. Spesifikasi REST API

| Method | Endpoint | Fungsi | Parameter/Body |
| --- | --- | --- | --- |
| GET | /api/lines | Semua line (dengan agregat achievement, gap, status) | ?date, ?shift |
| GET | /api/lines/{id}/machines | Mesin per line | ?date |
| GET | /api/production | Data produksi | ?line\_id, ?date, ?shift, ?machine\_id |
| POST | /api/production | Input produksi | line\_id, machine\_id?, production\_date, shift, production\_time, production\_ok, reject\_qty, operator\_name, notes |
| GET | /api/problems | Daftar problem | ?line\_id, ?machine\_id, ?status, ?date |
| POST | /api/problems | Input problem | line\_id, machine\_id, problem\_category, description, impact, reported\_by, reported\_at, photo\_url? |
| PUT | /api/problems/{id} | Update problem/status | problem\_status, updated\_by |
| GET | /api/dashboard | Ringkasan dashboard | ?date |
| POST | /api/uploads *(tambahan)* | Upload foto (multipart) → mengembalikan photo\_url | file |
| PUT | /api/machines/{id}/status *(tambahan, opsional)* | Set MAINTENANCE | status |

**Format respons:** JSON; kode HTTP standar (200/201/400/404/422/500); body error berisi `message` dan (bila validasi) `errors` per field.

**Penanganan error di klien:** tidak ada koneksi, timeout, 4xx (tampilkan pesan validasi), 5xx (pesan server error + tombol coba lagi), data kosong; tidak boleh crash.

## 13. Kebutuhan Non-Fungsional

| Area | Kebutuhan |
| --- | --- |
| Performa | Dashboard tampil < 3 detik pada jaringan normal; list 10 line/100 mesin lancar |
| Keandalan | Cache data terakhir; retry sederhana; timeout 15–30 detik |
| Keamanan | HTTPS, validasi input di server, batas ukuran & tipe foto, tidak menyimpan kredensial di source code |
| Kompatibilitas | Android 8.0 (API 26) ke atas; layar ponsel 5–7 inci |
| Akurasi data | Perhitungan identik antara server dan klien; satu sumber kebenaran (disarankan di server) |
| Pemeliharaan | MVVM, pemisahan layer, penamaan konsisten, base URL dapat dikonfigurasi |
| Aksesibilitas | Label teks pada status, ukuran sentuh minimal 48dp |
| Lokalisasi | Bahasa Indonesia, format angka (1.000) dan tanggal lokal |

## 14. Rencana Implementasi

Selaras dengan enam tahap rekomendasi soal:

| Tahap | Fokus | Output |
| --- | --- | --- |
| 1 | UI Android | Kerangka navigasi, layar Dashboard dan menu |
| 2 | Array/ArrayList | Data line dan mesin lokal (dummy) |
| 3 | Form input | Form produksi dan problem dengan validasi + kalkulasi |
| 4 | File storage | Cache/penyimpanan lokal |
| 5 | REST API | Retrofit GET dan POST |
| 6 | CRUD & integrasi | PUT status, filter, riwayat, penyempurnaan, pengujian, demo |

**Deliverable pengumpulan:** source code Android Studio (Kotlin), APK, screenshot (dashboard, monitoring line, monitoring mesin, input produksi, input problem, database/API), laporan PDF, video demo 5–10 menit.

## 15. Pemetaan Rubrik Penilaian

| Komponen | Bobot | Bukti pemenuhan |
| --- | --- | --- |
| Dashboard monitoring seluruh line | 15% | FR-D1–D6 |
| Monitoring produksi per line | 20% | FR-L1–L7 |
| Monitoring mesin per line | 15% | FR-M1–M6 |
| Input produksi via mobile | 15% | FR-P1–P6 |
| Input problem mesin via mobile | 20% | FR-PR1–PR7 |
| Integrasi API dan database | 15% | §11, §12, penanganan error |

Target nilai: 85–100 (aplikasi lengkap, API berhasil, UI baik, data akurat).

## 16. Risiko dan Mitigasi

| Risiko | Mitigasi |
| --- | --- |
| Server/API tidak tersedia saat demo | Siapkan server lokal/hosting stabil, data seed, dan cache lokal |
| Perhitungan tidak konsisten (rumus achievement ganda) | Tetapkan satu definisi (A1) dan uji dengan angka contoh |
| Upload foto gagal/berat | Kompresi gambar, batas ukuran, laporan tetap terkirim tanpa foto |
| Definisi status/line bermasalah ambigu | Dokumentasikan asumsi di laporan, konfirmasi ke dosen |
| Cakupan terlalu besar untuk waktu praktikum | Kerjakan P0 lebih dulu; bonus hanya bila tersisa waktu |

## 17. Pertanyaan Terbuka (perlu konfirmasi)

1. Rumus Achievement mana yang berlaku: Aktual/Target (Praktikum 2) atau OK/Target (Praktikum 4)?
2. Apakah "Problem" pada dashboard menghitung semua problem hari itu atau hanya yang masih aktif (Line 09 memiliki P005 yang sudah RESOLVED)?
3. Kriteria pasti BEHIND TARGET (jam kerja per shift, toleransi)?
4. Apakah diperlukan login/otorisasi per peran, atau cukup pemilihan peran sederhana?
5. Apakah backend wajib dibuat sendiri atau tersedia API/server dari dosen?
6. Apakah target 1.000 unit berlaku per hari, per shift, atau per line saja?

## 18. Definition of Done

- Semua fitur P0 berjalan dengan data dari server.
- Skenario proyek akhir dapat didemonstrasikan dari awal sampai akhir tanpa error.
- Perhitungan lolos uji dengan data contoh (9.140 / 10.000 = 91,4%; 850/30 → 880, 3,41%, 85%).
- Error API ditangani dengan pesan yang sesuai.
- Seluruh deliverable pengumpulan lengkap.
