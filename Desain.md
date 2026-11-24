# Desain.md - Manufacturing Production Monitoring (Android)

Dokumen spesifikasi desain UI/UX untuk dirancang di Pen.dev dan diimplementasikan di Android Studio (Kotlin). Dokumen ini merupakan turunan dari PRD (FR-D, FR-L, FR-M, FR-P, FR-PR, FR-H) dan rubrik penilaian praktikum.

---

## 1. Prinsip Desain

1. **Minimalis dan fungsional.** Satu tujuan per layar, ruang kosong lega, tanpa dekorasi. Tidak ada gradien, bayangan berat, ilustrasi, maupun emoji.
2. **Data lebih dulu.** Angka penting (aktual, target, achievement, jumlah problem) selalu menjadi elemen paling menonjol.
3. **Warna bermakna.** Warna hanya dipakai untuk status. Setiap status wajib memiliki label teks dan ikon, tidak hanya warna (aksesibilitas).
4. **Cepat dipakai di lapangan.** Operator memakai satu tangan, mungkin dengan sarung tangan: target sentuh minimal 48dp, tombol utama di bagian bawah, field sedikit.
5. **Role-aware.** Pengguna hanya melihat menu dan aksi yang boleh mereka lakukan (RBAC). Aksi terlarang disembunyikan, bukan dinonaktifkan.
6. **Mudah diimplementasikan.** Semua komponen memetakan langsung ke Material 3 (Jetpack Compose) tanpa custom drawing. Tidak ada komponen yang tidak tersedia di Android.

## 2. Ketentuan Wajib (Constraint)

| Aspek | Ketentuan |
|---|---|
| Emoji | Dilarang di seluruh desain, teks, nama layer, dan data contoh |
| Ikon | Hanya dari library: **Material Symbols (Outlined)**. Jika tidak tersedia di Pen.dev, gunakan **Lucide** dengan padanan pada bagian 6. Dilarang menggambar ikon manual atau memakai gambar bitmap |
| Ilustrasi | Tidak ada. Empty state memakai ikon library berukuran besar + teks |
| Frame | 360 x 800 dp (Android baseline). Uji tambahan 412 x 915 dp |
| Grid | Kelipatan 4dp. Margin layar 16dp |
| Font | **Roboto** (bawaan Android, tanpa dependensi font tambahan) |
| Tema | Material 3, light mode wajib; dark mode opsional (token disediakan) |
| Bahasa UI | Bahasa Indonesia, format angka lokal (1.000 dan 91,4%) |
| Data contoh | Wajib memakai data dari soal praktikum (10 line, 9.140 aktual, 5 problem, dst.) |

## 3. Peran Pengguna dan RBAC

### 3.1 Peran (dipilih tanpa login)

Aplikasi **tidak memakai autentikasi**. Layar awal adalah Pilih Peran: pengguna memilih satu peran, mengisi nama (opsional), lalu masuk ke Beranda sesuai peran dan melakukan tugasnya. Tombol kembali atau menu Ganti peran mengembalikan ke layar Pilih Peran.

| Peran | Tujuan utama | Beranda |
|---|---|---|
| **Operator** | Input produksi dan lapor problem dengan cepat | Aksi cepat + kiriman saya |
| **Leader** | Input produksi per line/shift, memantau line | Ringkasan produksi |
| **Teknisi** | Menangani problem dan memperbarui status | Problem aktif dahulu |
| **Supervisor** | Memantau seluruh pabrik, histori, rekap | Dashboard penuh |

### 3.2 Matriks Hak Akses

C = buat, R = lihat, U = ubah, D = hapus. Tanda "-" = tidak ada akses (menu/aksi disembunyikan).

| Fitur | Operator | Leader | Teknisi | Supervisor |
|---|---|---|---|---|
| Dashboard (seluruh line) | R (ringkas) | R | R | R |
| Monitoring Line (10 line) | R | R | R | R |
| Monitoring Mesin (10 mesin/line) | R | R | R | R |
| Input produksi | C | C | - | R |
| Ubah/hapus produksi | U/D milik sendiri, hari yang sama | U/D semua, hari yang sama | - | U/D semua |
| Rekap produksi (line, shift, tanggal) | - | R | - | R |
| Lapor problem | C | C | C | C |
| Daftar problem | R | R | R | R |
| Ubah status problem (OPEN, IN PROGRESS, RESOLVED) | - | - | U | U |
| Ubah status mesin ke MAINTENANCE | - | - | U | U |
| Hapus problem | - | - | - | D |
| Riwayat produksi | R milik sendiri | R | - | R |
| Riwayat problem | R milik sendiri | R | R | R |
| Ganti peran (kembali ke Pilih Peran) | Ya | Ya | Ya | Ya |

### 3.3 Navigasi per Peran (Bottom Navigation maksimal 5 item)

| Peran | Item navigasi |
|---|---|
| Operator | Beranda, Monitoring, Input, Riwayat |
| Leader | Beranda, Monitoring, Input, Problem, Riwayat |
| Teknisi | Beranda, Monitoring, Problem, Riwayat |
| Supervisor | Beranda, Monitoring, Problem, Riwayat |

Menu peran dibuka dari avatar di kanan atas top bar (semua peran): berisi nama, peran, hak akses singkat, dan aksi Ganti peran. Tombol "Lapor Problem" tersedia sebagai FAB pada layar Problem dan sebagai aksi cepat pada Detail Mesin untuk semua peran.

### 3.4 Aturan UI RBAC

- Menu dan tombol di luar hak akses **tidak dirender**.
- Badge peran ditampilkan pada menu peran dan di bawah judul top bar Beranda.
- Tombol kembali sistem pada Beranda membuka dialog "Ganti peran?" lalu kembali ke Pilih Peran.
- RBAC hanya berlaku di antarmuka (tanpa auth dan tanpa pengecekan server), cukup untuk kebutuhan tugas dan demo.

## 4. Design Tokens

### 4.1 Warna (light)

| Token | Hex | Penggunaan |
|---|---|---|
| primary | #1F4E9C | Tombol utama, item navigasi aktif, tautan |
| on-primary | #FFFFFF | Teks di atas primary |
| primary-container | #DCE6F7 | Chip terpilih, latar item aktif |
| background | #F6F7F9 | Latar layar |
| surface | #FFFFFF | Kartu, form, bottom bar |
| outline | #D9DDE3 | Border kartu dan input (1dp) |
| text-primary | #111827 | Judul dan angka utama |
| text-secondary | #5B6472 | Label, keterangan |
| text-disabled | #9AA3AF | Nonaktif |

### 4.2 Warna Semantik (status)

| Token | Hex | Container (latar badge) | Dipakai untuk |
|---|---|---|---|
| success | #1B7F3B | #E3F4E8 | RUNNING, ACHIEVED, RESOLVED, achievement 100% atau lebih |
| info | #1565C0 | #E3EEFB | ON PROGRESS |
| warning | #B45309 | #FDF0DC | PROBLEM (mesin), IN PROGRESS, achievement 85-99% |
| error | #B3261E | #FBE5E3 | STOP, BEHIND TARGET, OPEN, achievement di bawah 85% |
| neutral | #4B5563 | #ECEEF2 | MAINTENANCE |

### 4.3 Pemetaan Status ke Komponen

| Domain | Nilai | Warna | Ikon (Material Symbols) |
|---|---|---|---|
| Status mesin | RUNNING | success | play_circle |
| Status mesin | STOP | error | stop_circle |
| Status mesin | PROBLEM | warning | warning |
| Status mesin | MAINTENANCE | neutral | build |
| Status line | ACHIEVED | success | check_circle |
| Status line | ON PROGRESS | info | pending |
| Status line | BEHIND TARGET | error | trending_down |
| Status problem | OPEN | error | error |
| Status problem | IN PROGRESS | warning | schedule |
| Status problem | RESOLVED | success | task_alt |
| Dampak | Stop Produksi | error | block |
| Dampak | Reduced Speed | warning | speed |
| Dampak | Minor | neutral | info |

### 4.4 Tipografi (Roboto)

| Token | Ukuran / Berat | Penggunaan |
|---|---|---|
| display | 32 sp / Medium | Angka KPI utama |
| headline | 22 sp / Medium | Judul layar |
| title | 16 sp / Medium | Judul kartu, nama line |
| body | 14 sp / Regular | Isi, input |
| label | 12 sp / Medium | Label field, badge, caption |

Line height 1,4 kali ukuran. Angka tabel memakai tabular figures bila tersedia.

### 4.5 Spasi, Bentuk, dan Elevasi

| Token | Nilai |
|---|---|
| Spasi | 4, 8, 12, 16, 24, 32 dp |
| Radius kartu | 12 dp |
| Radius input dan tombol | 8 dp |
| Radius badge dan chip | 16 dp (pill) |
| Elevasi | 0. Pemisahan memakai border 1dp (outline). Hanya dialog, bottom sheet, dan FAB memakai elevasi bawaan M3 |
| Tinggi tombol | 48 dp |
| Tinggi input | 56 dp |
| Tinggi top bar | 56 dp |
| Tinggi bottom nav | 64 dp |
| Ukuran ikon | 24 dp (standar), 20 dp (dalam badge/baris), 48 dp (empty state) |

## 5. Komponen

Setiap komponen dibuat sebagai **component/instance dengan variant** di Pen.dev agar konsisten dan mudah dipetakan ke Composable.

| Komponen | Isi dan perilaku | Padanan Compose (M3) |
|---|---|---|
| AppTopBar | Judul, avatar peran di kanan (membuka menu Ganti peran), tombol kembali bila layar turunan | CenterAlignedTopAppBar / TopAppBar |
| BottomNav | 4-5 item, ikon + label, sesuai peran | NavigationBar |
| KpiCard | Label, angka besar, keterangan kecil | Card (outlined) |
| LineCard | Nama line, StatusBadge, bar achievement, Target / Aktual / Gap, jumlah mesin bermasalah | OutlinedCard + LinearProgressIndicator |
| LineRow (dashboard) | Nama, aktual/target, persen berwarna, jumlah problem | ListItem |
| StatusBadge | Ikon 20dp + label, latar container semantik, bentuk pill | Surface + Row (komponen sendiri) |
| MachineRow | Nama mesin, StatusBadge, produksi, chevron | ListItem |
| MachineStatusSummary | 4 hitungan per status (RUNNING, STOP, PROBLEM, MAINTENANCE) | Row dengan 4 Card kecil |
| FilterChipRow | Chip filter line, shift, status; chip "Filter" membuka bottom sheet | FilterChip, ModalBottomSheet |
| FormDropdown | Label, nilai, ikon panah | ExposedDropdownMenuBox |
| FormDateTime | Field tanggal/jam yang membuka picker sistem | OutlinedTextField + DatePicker/TimePicker |
| NumberField | Input angka, keyboard numerik, validasi | OutlinedTextField (KeyboardType.Number) |
| CalcCard | Total output dan Reject Rate otomatis, hanya baca | Card (surface-variant) |
| PhotoPicker | Kotak 'Tambah foto', pratinjau, tombol hapus | OutlinedCard + ActivityResult (kamera/galeri) |
| PrimaryButton / SecondaryButton | Tinggi 48dp, lebar penuh pada form | Button / OutlinedButton |
| Snackbar | Pesan sukses atau gagal singkat | Snackbar |
| ConfirmDialog | Konfirmasi hapus atau ubah status | AlertDialog |
| EmptyState | Ikon 48dp, judul, keterangan, aksi opsional | Column |
| ErrorState | Ikon, pesan, tombol "Coba lagi" | Column |
| SkeletonLoader | Placeholder abu-abu saat memuat | Modifier shimmer sederhana |
| RoleBadge | Pill nama peran | AssistChip |
| RoleCard | Kartu peran: ikon, nama peran, satu baris deskripsi tugas; dapat dipilih | OutlinedCard (clickable) |

## 6. Ikon (Library)

Gunakan **Material Symbols Outlined** (bobot 400, optical size 24). Di Android Studio: Vector Asset > Material Icons, atau dependensi `androidx.compose.material:material-icons-extended`.

| Kebutuhan | Material Symbols | Padanan Lucide (cadangan) |
|---|---|---|
| Beranda / Dashboard | dashboard | layout-dashboard |
| Monitoring line | factory | factory |
| Mesin | precision_manufacturing | cog |
| Input | edit_note | square-pen |
| Problem | report_problem | triangle-alert |
| Riwayat | history | history |
| Akun / menu peran | account_circle | circle-user |
| Ganti peran | switch_account | users |
| Peran Operator | person | user |
| Peran Leader | groups | users |
| Peran Teknisi | engineering | wrench |
| Peran Supervisor | supervisor_account | user-cog |
| Tambah | add | plus |
| Filter | filter_list | list-filter |
| Tanggal | calendar_today | calendar |
| Jam | schedule | clock |
| Kamera | photo_camera | camera |
| Galeri | image | image |
| Hapus | delete | trash-2 |
| Ubah | edit | pencil |
| Segarkan | refresh | refresh-cw |
| Keluar | logout | log-out |
| Cari | search | search |
| Tanpa koneksi | wifi_off | wifi-off |
| Kembali | arrow_back | arrow-left |
| Teknisi | engineering | wrench |
| Operator/Pelapor | person | user |
| Sukses | check_circle | circle-check |
| Gagal | error | circle-alert |

Ikon status mengikuti tabel pada bagian 4.3.

## 7. Spesifikasi Layar

Setiap layar menyebutkan peran yang dapat mengaksesnya, struktur, dan keterkaitan dengan kebutuhan PRD/rubrik.

### S01 Pilih Peran (tanpa login)

- Akses: layar awal aplikasi dan tujuan tombol kembali dari Beranda.
- Isi: judul aplikasi (teks saja), teks "Pilih peran Anda", empat **RoleCard** (Operator, Leader, Teknisi, Supervisor) yang tersusun vertikal, masing-masing dengan ikon peran, nama, dan satu baris tugas:
  - Operator: "Input produksi dan lapor problem"
  - Leader: "Input produksi, rekap, dan pantau line"
  - Teknisi: "Tangani problem dan ubah status"
  - Supervisor: "Pantau seluruh line dan histori"
- Field "Nama" (opsional, default nama peran) di atas daftar kartu; nilainya mengisi Nama operator, Pelapor, dan Diperbarui oleh.
- Memilih kartu langsung membuka S02 sesuai peran (tanpa tombol "Masuk" tambahan).
- Tidak ada username, kata sandi, atau pesan error autentikasi.

### S02 Beranda / Dashboard (Rubrik 15%)

Varian per peran, komponen yang sama.

**Supervisor dan Leader (penuh)**
1. Top bar: "Dashboard", tanggal hari ini, avatar.
2. Baris filter tanggal (chip "Hari ini").
3. Grid KPI 2 x 2: Produksi hari ini (9.140), Target (10.000), Achievement (91,4%, berwarna), Problem aktif (5).
4. Baris ringkas 4 hitungan: Total line (10), Total mesin (100), Line normal, Line bermasalah.
5. Judul "Per line" + 10 LineRow: nama, aktual/target, persen berwarna, jumlah problem. Ketuk membuka S04.
6. Judul "Problem aktif" + maksimal 3 baris terbaru + "Lihat semua".

**Teknisi**
- Urutan dibalik: "Problem aktif" (OPEN lalu IN PROGRESS) di atas, kemudian KPI ringkas.

**Operator**
- Salam + peran, dua tombol aksi besar ("Input Produksi", "Lapor Problem"), kartu ringkas achievement hari ini, "Kiriman saya" (3 input terakhir).

**State:** loading (skeleton), kosong, galat jaringan (ErrorState), tarik untuk menyegarkan.

### S03 Monitoring Line (Rubrik 20%)

- Akses: semua peran.
- Top bar "Monitoring Line" + chip filter Tanggal dan Shift.
- Daftar 10 LineCard (scroll vertikal). Setiap kartu:
  - Baris 1: Nama line (title) + StatusBadge (ACHIEVED / ON PROGRESS / BEHIND TARGET).
  - Baris 2: bar achievement + persen.
  - Baris 3: tiga kolom Target, Aktual, Gap (Gap negatif berwarna error).
  - Baris 4: "10 mesin" dan "n bermasalah" (ikon warning bila n lebih dari 0).
- Ketuk kartu membuka S04.

### S04 Detail Line / Monitoring Mesin (Rubrik 15%)

- Akses: semua peran.
- Top bar: "Line 02" + tombol kembali.
- Ringkasan line (Target, Aktual, Gap, Achievement, StatusBadge).
- MachineStatusSummary: empat hitungan per status.
- Daftar 10 MachineRow (Machine 01 sampai 10): nama, StatusBadge, produksi. Mesin PROBLEM/STOP menampilkan satu baris deskripsi problem (maksimal 1 baris, terpotong dengan elipsis).
- Ketuk baris membuka S05.

### S05 Detail Mesin

- Akses: semua peran.
- Isi: nama mesin + line, StatusBadge besar, produksi hari ini, kartu "Problem aktif" (kategori, deskripsi, dampak, status, pelapor, waktu, foto bila ada), daftar riwayat singkat.
- Aksi:
  - "Lapor Problem" (semua peran) membuka S07 dengan line dan mesin terisi.
  - "Ubah ke Maintenance" (Teknisi, Supervisor) memakai ConfirmDialog.

### S06 Input Produksi (Rubrik 15%)

- Akses: Operator, Leader (buat). Supervisor hanya lihat daftar.
- Satu layar dengan form berurutan dan tombol "Simpan" menempel di bawah:
  1. Line (dropdown Line 01-10)
  2. Mesin (dropdown Machine 01-10 atau "Semua mesin / All Line", bergantung pada line)
  3. Tanggal dan Jam (dua field berdampingan)
  4. Shift (segmented button: Shift 1, 2, 3)
  5. Produksi OK dan Reject (dua NumberField berdampingan)
  6. **CalcCard** otomatis: Total output, Reject rate, Achievement
  7. Nama operator (terisi dari Nama pada Pilih Peran, dapat diubah)
  8. Catatan (opsional, multi-baris)
- Validasi inline: wajib diisi, angka minimal 0, tanggal tidak boleh di masa depan.
- Sukses: Snackbar "Data produksi tersimpan" dan kembali ke daftar rekap.
- Tab kedua pada layar yang sama: **Rekap** (Leader, Supervisor): filter Line, Shift, Tanggal, daftar hasil dengan total di atas.
- Operator melihat tab "Kiriman saya" sebagai ganti Rekap.

### S07 Lapor Problem (Rubrik 20%)

- Akses: semua peran.
- Form: Line, Nomor mesin (bergantung line), Tanggal/Waktu kejadian (default sekarang), Kategori (chip: Electrical, Mechanical, Sensor, Quality, Other), Deskripsi (wajib), Dampak (segmented: Stop Produksi, Reduced Speed, Minor), Pelapor (terisi dari Nama pada Pilih Peran), Foto (opsional, PhotoPicker).
- Status awal otomatis OPEN dan ditampilkan sebagai teks informasi, bukan field.
- Tombol "Kirim Laporan". Saat memuat tombol menampilkan indikator dan dinonaktifkan (cegah kirim ganda).
- Jika foto gagal diunggah: pesan jelas dan opsi "Kirim tanpa foto".

### S08 Daftar Problem

- Akses: semua peran (aksi ubah status sesuai RBAC).
- FilterChipRow: Status, Line, Mesin (bottom sheet filter).
- Daftar kartu problem: ID (P001), line dan mesin, ringkasan deskripsi, StatusBadge, chip Dampak, waktu.
- FAB "Lapor Problem" (ikon add).
- Ketuk membuka S09.

### S09 Detail Problem

- Akses: semua peran.
- Isi lengkap, foto (bila ada), dan garis waktu perubahan status (sederhana, daftar vertikal).
- Aksi untuk **Teknisi dan Supervisor**: tombol "Mulai Tangani" (OPEN ke IN PROGRESS) atau "Tandai Selesai" (IN PROGRESS ke RESOLVED) dengan ConfirmDialog. Supervisor tambahan: "Hapus".
- Peran lain: tanpa tombol aksi.

### S10 Riwayat (Rubrik 15% bersama integrasi)

- Akses: semua peran kecuali Teknisi tidak melihat tab Produksi.
- Dua tab: **Produksi** dan **Problem**.
- Filter: Line, Mesin, Rentang tanggal, Shift (bottom sheet) dengan chip filter aktif di atas daftar.
- Operator hanya melihat data milik sendiri.
- Daftar dengan pagination (muat bertahap) dan state kosong.

### S11 Menu Peran (bottom sheet dari avatar)

- Akses: semua peran.
- Isi: nama, RoleBadge, daftar singkat hak akses peran (4 baris), tombol "Ganti peran" (ikon switch_account) yang membuka ConfirmDialog "Kembali ke pilih peran?" lalu menuju S01.
- Tombol kembali sistem pada Beranda memicu dialog yang sama.

### S12 State Global

- Loading: SkeletonLoader.
- Kosong: EmptyState dengan ikon library dan teks (contoh: "Belum ada problem").
- Galat jaringan: ikon wifi_off, "Tidak dapat terhubung ke server", tombol "Coba lagi"; tampilkan data cache terakhir dengan label "Data terakhir diperbarui pukul ...".
- Galat server (5xx): "Terjadi kesalahan pada server. Coba lagi nanti."
- Validasi (4xx): pesan pada field terkait.
- Tidak ada layar 403: fitur di luar hak akses peran tidak ditampilkan sama sekali.

## 8. Alur Utama (untuk Prototipe Pen.dev)

Hubungkan frame dengan prototype link agar skenario proyek akhir dapat didemokan.

1. Supervisor: Pilih Peran (Supervisor) > Beranda > ketuk Line 03 > S04 (10 mesin).
2. Operator: Ganti peran > Pilih Peran (Operator) > Beranda > Lapor Problem > S07 (Line 03, Machine 05, kategori, deskripsi, dampak, foto) > Kirim > Snackbar sukses.
3. Supervisor: Ganti peran > Pilih Peran (Supervisor) > Beranda menampilkan jumlah problem bertambah.
4. Teknisi: Ganti peran > Pilih Peran (Teknisi) > Problem > pilih problem > Mulai Tangani > Tandai Selesai (RESOLVED).
5. Supervisor: Ganti peran > Pilih Peran (Supervisor) > Riwayat > filter Line, Tanggal, Shift.
6. Operator: Ganti peran > Pilih Peran (Operator) > Input Produksi > isi OK 850, Reject 30 > CalcCard menampilkan 880, 3,41%, 85%.

## 9. Data Contoh untuk Desain

| Line | Target | Aktual | Achievement | Problem |
|---|---|---|---|---|
| Line 01 | 1.000 | 950 | 95% | 0 |
| Line 02 | 1.000 | 820 | 82% | 2 |
| Line 03 | 1.000 | 1.020 | 102% | 0 |
| Line 04 | 1.000 | 900 | 90% | 1 |
| Line 05 | 1.000 | 750 | 75% | 1 |
| Line 06 | 1.000 | 980 | 98% | 0 |
| Line 07 | 1.000 | 870 | 87% | 0 |
| Line 08 | 1.000 | 1.050 | 105% | 0 |
| Line 09 | 1.000 | 920 | 92% | 1 |
| Line 10 | 1.000 | 880 | 88% | 0 |
| **Total** | **10.000** | **9.140** | **91,4%** | **5** |

Mesin Line 02 (produksi): M01 100, M02 95, M03 0 (STOP), M04 100, M05 0 (PROBLEM), M06 90, M07 85, M08 100, M09 100, M10 50.

Problem: P001 L02-M03 "Sensor tidak mendeteksi produk" Stop OPEN; P002 L02-M05 "Motor conveyor panas" Stop IN PROGRESS; P003 L04-M07 "Tekanan pneumatik rendah" Reduced Speed OPEN; P004 L05-M02 "Hasil produk tidak sesuai" Minor OPEN; P005 L09-M04 "Mesin mengalami vibrasi" Stop RESOLVED.

Nama pengguna contoh (tanpa data pribadi nyata): Operator "Operator Budi", Leader "Leader Sari", Teknisi "Teknisi Andi", Supervisor "Supervisor Dewi".

## 10. Kemudahan Implementasi di Android Studio

### 10.1 Stack yang disarankan

- Kotlin, Jetpack Compose, Material 3, Navigation Compose, ViewModel + StateFlow, Retrofit + OkHttp, Coil (pratinjau foto), DataStore (opsional), Room atau file lokal (cache).
- Jika kelas memakai XML View: seluruh komponen tetap memiliki padanan (MaterialCardView, RecyclerView, BottomNavigationView, TextInputLayout, MaterialButtonToggleGroup, Chip).

### 10.2 Token ke kode

```kotlin
// Color.kt
val Primary = Color(0xFF1F4E9C)
val Success = Color(0xFF1B7F3B); val SuccessContainer = Color(0xFFE3F4E8)
val Info = Color(0xFF1565C0);    val InfoContainer = Color(0xFFE3EEFB)
val Warning = Color(0xFFB45309); val WarningContainer = Color(0xFFFDF0DC)
val Error = Color(0xFFB3261E);   val ErrorContainer = Color(0xFFFBE5E3)
val Neutral = Color(0xFF4B5563); val NeutralContainer = Color(0xFFECEEF2)
```

Warna semantik ditempatkan pada objek `StatusColors` dan dipanggil oleh satu fungsi `StatusBadge(status)` agar warna, ikon, dan label selalu konsisten.

### 10.3 Pemetaan status ke enum

```kotlin
enum class MachineStatus { RUNNING, STOP, PROBLEM, MAINTENANCE }
enum class LineStatus { ACHIEVED, ON_PROGRESS, BEHIND_TARGET }
enum class ProblemStatus { OPEN, IN_PROGRESS, RESOLVED }
enum class Impact { STOP_PRODUCTION, REDUCED_SPEED, MINOR }
enum class Role { OPERATOR, LEADER, TECHNICIAN, SUPERVISOR }
```

### 10.4 RBAC di klien (tanpa auth)

- Peran dan nama disimpan di memori: satu `SessionViewModel` (atau object singleton) dengan `StateFlow<Role?>`. Nilai awal `null` sehingga start destination NavGraph adalah layar Pilih Peran.
- Memilih peran mengisi `Role` dan menavigasi ke Beranda dengan `popUpTo(roleSelect)`. "Ganti peran" mengosongkan `Role` dan kembali ke Pilih Peran.
- Satu sumber kebenaran: fungsi `can(role, permission)`; daftar navigasi dan tombol dibangun dari fungsi ini.
- Tidak ada perubahan API; nama dikirim lewat field yang sudah ada (`operator_name`, `reported_by`, dan `updated_by` bila ditambahkan).

```kotlin
enum class Permission { INPUT_PRODUCTION, RECAP, UPDATE_PROBLEM, SET_MAINTENANCE, DELETE_PROBLEM }

fun can(role: Role, p: Permission) = when (p) {
    Permission.INPUT_PRODUCTION -> role in setOf(Role.OPERATOR, Role.LEADER)
    Permission.RECAP            -> role in setOf(Role.LEADER, Role.SUPERVISOR)
    Permission.UPDATE_PROBLEM,
    Permission.SET_MAINTENANCE  -> role in setOf(Role.TECHNICIAN, Role.SUPERVISOR)
    Permission.DELETE_PROBLEM   -> role == Role.SUPERVISOR
}
```

### 10.5 Struktur paket yang disarankan

```
app/
  ui/theme/        (Color, Type, Theme)
  ui/components/   (StatusBadge, LineCard, MachineRow, KpiCard, ...)
  ui/screens/      (roleselect, home, monitoring, machine, production, problem, history)
  data/api/        (Retrofit service, DTO)
  data/repo/       (repository, cache)
  domain/          (model, enum, rule: achievement, gap, reject rate, line status)
  navigation/      (NavGraph, role-based items)
```

### 10.6 Aturan rancangan yang memudahkan coding

- Satu komponen satu fungsi; maksimal 2 variant visual per komponen.
- Semua daftar memakai `LazyColumn` dengan item bertipe sama (LineCard, MachineRow, ProblemCard).
- Tanpa animasi kustom; gunakan transisi bawaan Navigation.
- Tanpa gambar bitmap; hanya vector icon.
- Teks status berasal dari enum, bukan string tersebar.
- Perhitungan (achievement, gap, reject rate) di lapisan `domain`, diuji dengan data contoh (850/30 menghasilkan 880, 3,41%, 85%).

## 11. Pemetaan ke Rubrik Penilaian

| Rubrik | Bobot | Layar dan komponen |
|---|---|---|
| Dashboard monitoring seluruh line | 15% | S02, KpiCard, LineRow, indikator warna, tautan ke detail |
| Monitoring produksi per line | 20% | S03, LineCard (target, aktual, gap, achievement, status, mesin bermasalah) |
| Monitoring mesin per line | 15% | S04, S05, MachineRow, MachineStatusSummary, deskripsi problem |
| Input produksi melalui mobile | 15% | S06, CalcCard, rekap filter line/shift/tanggal |
| Input problem mesin melalui mobile | 20% | S07, S08, S09, PhotoPicker, update status RBAC |
| Integrasi API dan database | 15% | S12 state global, filter pada S08/S10, pesan error yang sesuai |

Kebutuhan peran: Operator (S02 varian, S06, S07, S10), Leader (S02, S06 + Rekap, S10), Teknisi (S08, S09, status Maintenance), Supervisor (seluruh layar baca, S09 + hapus, rekap).

## 12. Daftar Periksa Kualitas Desain

- [ ] Tidak ada emoji di desain, teks, maupun nama layer
- [ ] Semua ikon dari Material Symbols/Lucide
- [ ] Setiap status memiliki ikon dan label teks selain warna
- [ ] Semua target sentuh minimal 48dp
- [ ] Kontras teks minimal 4,5:1
- [ ] Setiap layar memiliki state loading, kosong, dan galat
- [ ] Menu dan aksi sesuai matriks RBAC untuk keempat peran
- [ ] Data contoh sesuai soal (9.140, 91,4%, 5 problem)
- [ ] Komponen dibuat sebagai component dengan variant
- [ ] Nama komponen sesuai bagian 5 agar mudah dipetakan ke kode
- [ ] Prototype mencakup skenario proyek akhir (bagian 8)
