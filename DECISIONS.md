# DECISIONS.md - Decision Log

Dokumen pencatatan keputusan arsitektur, resolusi konflik data/desain, dan penanganan edge-case pada aplikasi Manufacturing Production Monitoring.

---

### D01: Resolusi Jumlah Problem pada Dashboard (Line 09 P005 RESOLVED)
- **Konteks:** Pada seed data PDF dan HTML reference `S02_Beranda_Supervisor.html`, tabel Beranda menampilkan Line 09 memiliki 1 Problem, dan total Problem aktif di KPI card adalah 5 (Line 02: 2, Line 04: 1, Line 05: 1, Line 09: 1). Namun pada problem seed, P005 (Line 09 Mesin 04) berstatus `RESOLVED`.
- **Keputusan:** Sumber kebenaran visual (reference & PDF) menang. Dashboard menghitung `problem_count` per line sebagai total problem yang tercatat untuk tanggal/shift tersebut (sehingga Line 09 tetap menampilkan 1, total 5). Endpoint `/api/dashboard` menyediakan field `total_problems: 5` dan `active_problems: 4` sehingga UI menampilkan angka 5 persis seperti pada reference, sementara status mesin Line 09 Mesin 04 tetap `RUNNING` karena problemnya sudah diselesaikan.
- **Sumber Menang:** Reference & PDF Soal.

---

### D02: Rumus Perhitungan Achievement, Gap, dan Reject Rate
- **Konteks:** Terdapat dua variasi rumus pada soal (Aktual/Target vs OK/Target).
- **Keputusan:**
  1. `Total Output = production_ok + reject_qty`
  2. `Reject Rate (%) = (reject_qty / Total Output) * 100` (jika Total = 0, maka 0.0%)
  3. `Achievement (%) = (production_ok / Target) * 100`
  4. `Gap = actual - target` (dihitung otomatis, bernilai negatif jika aktual < target, diberi styling error `#B3261E`).
- **Verifikasi Data Uji:** Input OK 850 + Reject 30 -> Total 880, Reject Rate 3,41%, Achievement 85,0% (Target 1.000). Hasil tepat sesuai kriteria kelulusan.
- **Sumber Menang:** PRD.md §6.2 & Kriteria Penerimaan.

---

### D03: Skema Status Mesin Otomatis (Derived Status) & Status Line
- **Konteks:** Status mesin di tabel `machines` perlu merefleksikan problem di lapangan.
- **Keputusan:**
  1. Status mesin diturunkan secara reaktif:
     - Jika terdapat problem berstatus `OPEN` atau `IN_PROGRESS` dengan dampak `Stop Produksi` (`STOP_PRODUCTION`) -> status mesin menjadi `STOP`.
     - Jika terdapat problem aktif dengan dampak `Reduced Speed` atau `Minor` -> status mesin menjadi `PROBLEM`.
     - Status `MAINTENANCE` diatur secara manual oleh Teknisi atau Supervisor melalui dialog konfirmasi / endpoint khusus.
     - Jika tidak ada problem aktif dan tidak sedang maintenance -> status mesin kembali ke `RUNNING`.
  2. Status Line:
     - `ACHIEVED`: aktual >= target.
     - `BEHIND_TARGET`: aktual < target dan achievement < persentase jam kerja berjalan - toleransi 10% (atau shift berakhir tanpa target).
     - `ON_PROGRESS`: selain kondisi di atas.
- **Sumber Menang:** PRD.md §8.3 & §8.4.

---

### D04: RBAC & Arsitektur Navigasi Klien (Tanpa Auth)
- **Konteks:** Aplikasi tidak menggunakan autentikasi username/password. Pengguna memilih peran di S01 Pilih Peran.
- **Keputusan:**
  - Status peran disimpan di `SessionViewModel` (dalam memori StateFlow).
  - Bottom navigation secara reaktif hanya merender menu sesuai peran yang diizinkan (Operator: 4, Leader: 5, Teknisi: 4, Supervisor: 4).
  - Tombol aksi terlarang tidak dirender sama sekali (bukan hanya didisabled).
  - Tombol kembali sistem atau aksi avatar "Ganti Peran" memunculkan `ConfirmDialog` dan kembali ke `role_select` dengan membersihkan session.
- **Sumber Menang:** Desain.md §3 & §10.4.

---

### D05: Konvensi Format Angka dan Mata Uang
- **Konteks:** Standard lokalisasi angka Indonesia.
- **Keputusan:** Seluruh angka menggunakan titik sebagai pemisah ribuan (contoh: `1.000`, `9.140`, `10.000`) dan koma sebagai pemisah desimal (contoh: `91,4%`, `3,41%`). Implementasi menggunakan utility formatter `NumberFormat.getInstance(Locale("id", "ID"))`.
- **Sumber Menang:** Hard Constraint & Desain.md §2.

---

### D06: Penanganan Status Bar Inset pada Device Fisik
- **Konteks:** Pada device fisik Android (edge-to-edge), status bar sistem menimpa header `AppTopBar`.
- **Keputusan:** Menambahkan modifier `.statusBarsPadding()` pada container utama `AppTopBar.kt` dengan background `Surface`. Ini memastikan konten header (judul dan avatar) tetap sejajar sempurna di bawah status bar jam/notifikasi pada semua jenis layar (punch-hole, notch, pill).
- **Sumber Menang:** Evaluasi Device Fisik & User Feedback.

---

### D07: Modal Status Koneksi API & Kustomisasi Endpoint Multi-Mode
- **Konteks:** Pengujian pada perangkat fisik memerlukan pemilihan metode koneksi yang fleksibel (USB adb reverse, Wi-Fi LAN, atau Android Studio Emulator loopback 10.0.2.2). Pengguna juga memerlukan visibilitas status API secara langsung (online/offline, HTTP code, dan latensi).
- **Keputusan:**
  1. Membuat komponen `ApiConfigDialog.kt` dengan 3 preset siap pakai:
     - Kabel Data USB (ADB Reverse): `http://localhost:3000/api/` (via `adb reverse tcp:3000 tcp:3000`).
     - Wi-Fi / LAN: `http://192.168.0.219:3000/api/` (IP Wi-Fi komputer).
     - Android Emulator: `http://10.0.2.2:3000/api/`.
  2. Menyediakan fungsi pengujian koneksi langsung (`AppRepository.testConnection()`) yang mengembalikan status koneksi, latensi dalam milidetik, dan pesan diagnosis error.
  3. Menyediakan input teks untuk kustomisasi manual URL API dan persistensi ke `SharedPreferences` via `ApiClient`.
  4. Titik akses modal dibuat intuitif:
     - Ketukan pada banner offline ("Data terakhir diperbarui...").
     - Tombol "Status & Pengaturan Server API" pada `RoleSelectScreen` dan `RoleMenuBottomSheet`.
- **Sumber Menang:** User Request & Observasi Deployment Device Fisik.

