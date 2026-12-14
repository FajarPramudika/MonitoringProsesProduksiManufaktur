# Companion REST API – Manufacturing Production Monitoring

Backend REST API mandiri berbasis **Node.js + Express + SQLite (node:sqlite)** untuk aplikasi mobile Android Manufacturing Execution System (MES) Monitoring Proses Produksi Manufaktur.

---

## 🚀 Cara Menjalankan Server

1. Buka terminal dan masuk ke folder `server`:
   ```bash
   cd server
   ```
2. Jalankan server:
   ```bash
   npm start
   # atau
   node server.js
   ```
3. Server akan berjalan di port `3000`:
   - Akses Browser / Lokal: `http://localhost:3000/api/`
   - Akses dari Android Emulator: `http://10.0.2.2:3000/api/`
   - Akses dari Perangkat Fisik (HP): `http://<IP_KOMPUTER_ANDA>:3000/api/`

### Setup akun Admin pertama

Jalankan sekali dari folder `server`, lalu masukkan username, nama, dan kata sandi awal saat diminta:

```bash
node server.js --setup-admin
```

Setelah itu jalankan `npm start`, login sebagai Admin di aplikasi, lalu buat masing-masing satu akun Operator, Leader, Teknisi, dan Supervisor melalui menu **Kelola Akun**. Kata sandi disimpan sebagai hash; sesi API berlaku hingga logout atau server dimulai ulang.

Database dimigrasikan otomatis saat server mulai. Migrasi mempertahankan nama pelapor/pengubah lama di kolom legacy dan menambahkan relasi foreign key untuk akun yang cocok.

---

## 📊 Data Awal (Seed PRD Sesuai Soal)
- **10 Line Produksi**: Line 01 s/d Line 10 (Target harian: 1.000 pcs per line, Total target = 10.000 pcs).
- **100 Mesin**: Machine 01 s/d Machine 10 per Line.
- **Total Produksi Awal**: **9.140 pcs** (Line 01: 950, Line 02: 820, Line 03: 1020, Line 04: 900, Line 05: 750, Line 06: 980, Line 07: 870, Line 08: 1050, Line 09: 920, Line 10: 880).
- **Total Achievement Awal**: **91,4%** (9.140 / 10.000).
- **Detail Line 02**: Total 820 pcs (Mesin 01-10: 100, 95, 0, 100, 0, 90, 85, 100, 100, 50 = 720 pcs + All Line 100 pcs).
- **Status Mesin Line 02**: 7 Running, 1 Stop (M03), 1 Problem (M05), 1 Maintenance (M10).
- **5 Problem Mesin Awal**:
  - `P001` (Line 02 Machine 03, Sensor, Stop Produksi, OPEN)
  - `P002` (Line 02 Machine 05, Mechanical, Reduced Speed, IN PROGRESS)
  - `P003` (Line 04 Machine 07, Mechanical, Reduced Speed, OPEN)
  - `P004` (Line 05 Machine 02, Quality, Minor, OPEN)
  - `P005` (Line 09 Machine 04, Mechanical, Stop Produksi, RESOLVED)

---

## 📡 Daftar Endpoint REST API

| Method | Endpoint | Keterangan | Parameter / Body |
|---|---|---|---|
| `POST` | `/api/auth/login` | Login dan menerbitkan token Bearer | `username`, `password` |
| `POST` | `/api/auth/logout` | Mengakhiri sesi aktif | Header `Authorization: Bearer <token>` |
| `GET` | `/api/users` | Daftar akun (Admin) | Header token |
| `POST` | `/api/users` | Membuat akun role (Admin; satu akun per role non-Admin) | `username`, `display_name`, `password`, `role` |
| `GET` | `/api/audit-logs` | Audit request/response API (Admin) | `?limit`, `?offset`, `?user_id`, `?response_status`, `?from_date`, `?to_date` |
| `GET` | `/api/dashboard` | 8 Ringkasan utama, data 10 line, dan daftar problem aktif | `?date=YYYY-MM-DD` |
| `GET` | `/api/lines` | Data 10 line (Target, Aktual, Gap, Achievement, Status) | `?date`, `?shift` |
| `GET` | `/api/lines/:id/machines` | Daftar 10 mesin dan ringkasan status operasional | `?date` |
| `GET` | `/api/production` | Riwayat log produksi | `?line_id`, `?machine_id`, `?date`, `?shift` |
| `POST` | `/api/production` | Simpan catatan input produksi baru (201 Created) | `line_id`, `machine_id`, `production_date`, `shift`, `production_time`, `production_ok`, `reject_qty`, `operator_name`, `notes` |
| `PUT` | `/api/production/:id` | Edit catatan produksi | Body update |
| `DELETE` | `/api/production/:id` | Hapus catatan produksi | - |
| `GET` | `/api/problems` | Daftar problem mesin | `?line_id`, `?machine_id`, `?status`, `?date` |
| `GET` | `/api/problems/:id` | Detail single problem mesin | - |
| `POST` | `/api/problems` | Lapor kerusakan mesin baru (Status awal OPEN) | `line_id`, `machine_id`, `problem_category`, `description`, `impact`, `reported_by`, `photo_url` |
| `PUT` | `/api/problems/:id` | Ubah status penanganan (`OPEN`, `IN PROGRESS`, `RESOLVED`) | `problem_status`, `updated_by` |
| `PATCH` | `/api/problems/:id/resolve` | Teknisi mengajukan perbaikan untuk persetujuan Supervisor | Header token Teknisi |
| `PATCH` | `/api/problems/:id/approve` | Supervisor menyetujui/menolak perbaikan | `action` (`APPROVE`/`REJECT`), `approval_note` |
| `DELETE` | `/api/problems/:id` | Hapus tiket problem mesin (Supervisor) | - |
| `POST` | `/api/uploads` | Upload foto bukti kerusakan mesin (multipart/form-data) | File `photo` |
| `PUT` | `/api/machines/:id/status` | Atur status mesin langsung | `status` (`RUNNING`/`STOP`/`PROBLEM`/`MAINTENANCE`) |
| `POST` | `/api/reset` | Reset database kembali ke seed awal | - |

### Audit request dan response

Setiap request API dicatat pada tabel `request_audit_logs` dengan ID request, akun dan role, method, path, query, body request, status HTTP, body response, durasi, alamat klien, dan waktu. Endpoint audit hanya dapat diakses Admin dan mendukung pagination serta filter akun, status HTTP, dan tanggal. Nilai password, token, authorization, cookie, API key, dan credential disamarkan sebelum disimpan. Log mulai terkumpul setelah server dijalankan dengan versi ini; request lama tidak dibuat ulang.

---

## 🧪 Pengujian API (.http)
Gunakan file `server/api_tests.http` dengan ekstensi REST Client di VS Code / Android Studio untuk mencoba seluruh endpoint secara interaktif.
