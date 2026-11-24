# Companion REST API – Manufacturing Production Monitoring

Backend REST API mandiri berbasis **Node.js + Express + SQLite** untuk aplikasi mobile Android Manufacturing Execution System (MES) Monitoring Proses Produksi Manufaktur.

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
   - Akses Browser / Lokal: `http://localhost:3000`
   - Akses dari Android Emulator: `http://10.0.2.2:3000/api/`
   - Akses dari Perangkat Fisik (HP): `http://<IP_KOMPUTER_ANDA>:3000/api/` (Dapat diubah langsung via tombol konfigurasi di toolbar atas aplikasi mobile).

---

## 📊 Data Awal (Seed PRD Sesuai Soal)
- **10 Line Produksi**: Line 01 s/d Line 10 (Target harian: 1.000 pcs per line).
- **100 Mesin**: Machine 01 s/d Machine 10 per Line.
- **Total Produksi Awal**: **9.140 pcs** (Line 01: 950, Line 02: 820, Line 03: 1020, Line 04: 900, Line 05: 750, Line 06: 980, Line 07: 870, Line 08: 1050, Line 09: 920, Line 10: 880).
- **Total Achievement Awal**: **91,4%** (9.140 / 10.000).
- **5 Problem Mesin Awal**:
  - `P001` (Line 02 Machine 03, Sensor, Stop Produksi, OPEN)
  - `P002` (Line 02 Machine 05, Mechanical, Stop Produksi, IN PROGRESS)
  - `P003` (Line 04 Machine 07, Mechanical, Reduced Speed, OPEN)
  - `P004` (Line 05 Machine 02, Quality, Minor, OPEN)
  - `P005` (Line 09 Machine 04, Mechanical, Stop Produksi, RESOLVED)

---

## 📡 Daftar Endpoint REST API

| Method | Endpoint | Keterangan | Parameter / Body |
|---|---|---|---|
| `GET` | `/api/dashboard` | 8 Ringkasan utama, data 10 line, dan daftar problem aktif | `?date=YYYY-MM-DD` |
| `GET` | `/api/lines` | Data 10 line (Target, Aktual, Gap, Achievement, Status) | `?date`, `?shift` |
| `GET` | `/api/lines/:id/machines` | Daftar 10 mesin dan ringkasan status operasional | `?date` |
| `GET` | `/api/production` | Riwayat log produksi | `?line_id`, `?machine_id`, `?date`, `?shift` |
| `POST` | `/api/production` | Simpan catatan input produksi baru | `line_id`, `machine_id`, `production_date`, `shift`, `production_time`, `production_ok`, `reject_qty`, `operator_name`, `notes` |
| `GET` | `/api/problems` | Daftar problem mesin | `?line_id`, `?machine_id`, `?status`, `?date` |
| `POST` | `/api/problems` | Lapor kerusakan mesin baru | `line_id`, `machine_id`, `problem_category`, `description`, `impact`, `reported_by`, `photo_url` |
| `PUT` | `/api/problems/:id` | Ubah status penanganan (`OPEN`, `IN PROGRESS`, `RESOLVED`) | `problem_status`, `updated_by` |
| `POST` | `/api/uploads` | Upload foto bukti kerusakan mesin (multipart/form-data) | File `photo` |
| `PUT` | `/api/machines/:id/status` | Atur status mesin langsung | `status` (`RUNNING`/`STOP`/`PROBLEM`/`MAINTENANCE`) |
