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
- [Prasyarat dan Cara Menjalankan](#prasyarat-dan-cara-menjalankan)
- [Konfigurasi Base URL](#konfigurasi-base-url)
- [Hak Akses Peran (RBAC)](#hak-akses-peran-rbac)
- [Struktur Proyek](#struktur-proyek)
- [Data Lokal dan Keamanan](#data-lokal-dan-keamanan)
- [Dokumentasi Backend](#dokumentasi-backend)

---

## Fitur Utama

- **Dashboard dan monitoring produksi**: Ringkasan KPI, 10 lini produksi, dan 100 mesin diperbarui berkala setiap 20 detik selama sesi aktif.
- **Login dan RBAC**: Menu dan aksi ditentukan oleh role dari server. Admin mengelola akun Operator, Leader, Teknisi, dan Supervisor.
- **Pencatatan produksi**: Operator dan Leader dapat memasukkan serta melihat data produksi sesuai hak aksesnya.
- **Pelaporan dan penanganan problem**: Laporan dapat menyertakan foto. Teknisi mengajukan penyelesaian (`PENDING_APPROVAL`), lalu Supervisor menyetujui (`CLOSED`) atau menolak dan mengembalikannya ke `IN_PROGRESS`.
- **Audit API**: Request dan response dicatat di backend; field sensitif seperti password dan token disamarkan.
- **Cache saat offline**: Aplikasi mempertahankan data terakhir di memori saat koneksi ke server terputus.

---

## Arsitektur Sistem

Aplikasi Android memakai pola **MVVM**. Screen Compose mengamati state dari ViewModel; `AppRepository` mengelola data dan komunikasi dengan REST API. Backend memvalidasi akses dan menyimpan data ke SQLite.

```mermaid
flowchart TB
    subgraph android["Aplikasi Android · Kotlin dan Jetpack Compose"]
        direction LR
        ui["Compose screens dan components"] --> vm["ViewModels<br/>StateFlow"] --> repo["AppRepository<br/>cache in-memory dan fallback"] --> client["ApiClient dan ApiService<br/>Retrofit dan OkHttp"]
        session["SessionManager<br/>user dan token lokal"] -. "Bearer token" .-> client
    end

    subgraph backend["Backend · Node.js dan Express"]
        direction LR
        routes["REST API routes<br/>/api/*"] --> access["Authentication dan RBAC<br/>untuk endpoint terlindungi"] --> handlers["Endpoint handlers<br/>produksi, problem, akun"]
        access --> upload["Multer<br/>upload foto problem"]
        audit["Audit request/response<br/>field sensitif disamarkan"]
        routes -. "merekam request dan response" .-> audit
    end

    subgraph storage["Penyimpanan backend"]
        direction LR
        db[("SQLite<br/>akun, produksi, problem, audit")]
        sessions[("Session map<br/>in-memory")]
        uploads[("Foto problem<br/>server/uploads/")]
    end

    client -->|"HTTP · JSON atau multipart"| routes
    routes -->|"JSON dan URL foto"| client
    access <--> sessions
    handlers --> db
    audit --> db
    upload --> uploads

    classDef mobile fill:#eaf2ff,stroke:#2563eb,color:#1e3a8a
    classDef service fill:#ecfdf3,stroke:#16a34a,color:#14532d
    classDef persistence fill:#fff7ed,stroke:#ea580c,color:#7c2d12
    class ui,vm,repo,client,session mobile
    class routes,access,handlers,upload,audit service
    class db,sessions,uploads persistence
```

Endpoint login dan health bersifat publik. Endpoint lain memakai Bearer token dan pemeriksaan role di server.

---

## Teknologi yang Digunakan

| Lapisan | Teknologi |
| --- | --- |
| **Bahasa dan UI** | Kotlin, Jetpack Compose, Material Design 3 |
| **Arsitektur dan state** | MVVM, Repository, Kotlin Coroutines, StateFlow |
| **Jaringan** | Retrofit 2, OkHttp, Gson |
| **Backend** | Node.js, Express, SQLite (`node:sqlite`), Multer |
| **Build system** | Gradle wrapper 9.6.0, Kotlin DSL |

---

## Prasyarat dan Cara Menjalankan

### 1. Prasyarat Sistem

- **JDK**: Java Development Kit 17 atau lebih baru
- **Android SDK**: `minSdk 26` (Android 8.0 Oreo), `targetSdk 37`
- **Node.js**: v22.5.0 atau lebih baru untuk modul bawaan `node:sqlite`
- **Gradle**: wrapper 9.6.0 sudah tersedia di repositori

### 2. Menjalankan Backend Server

```bash
cd server
npm ci
node server.js --setup-admin  # jalankan sekali untuk membuat akun Admin pertama
npm start
```

Perintah setup meminta username, nama tampilan, dan password awal melalui terminal. Setelah Admin dibuat, jalankan `npm start`. Server berjalan pada port `3000`:

- **Lokal / Browser**: `http://localhost:3000/api/`
- **Android Emulator**: `http://10.0.2.2:3000/api/`
- **Perangkat Fisik (LAN)**: `http://<IP_LAN_KOMPUTER>:3000/api/`

### 3. Build dan Test Aplikasi Android

```bash
# Windows PowerShell
.\gradlew.bat test
.\gradlew.bat assembleDebug

# Linux / macOS
./gradlew test
./gradlew assembleDebug
```

Berkas APK hasil build tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

---

## Konfigurasi Base URL

Base URL bawaan mengarah ke backend pada Android Emulator: `http://10.0.2.2:3000/api/`. Pada perangkat fisik, pastikan server dan ponsel berada pada jaringan yang sama, lalu atur URL menggunakan alamat IP komputer melalui pengaturan koneksi di aplikasi. Perubahan ini tidak memerlukan build ulang.

---

## Hak Akses Peran (RBAC)

Aplikasi menampilkan layar **Login** saat belum ada sesi. Admin pertama dibuat melalui setup backend; Admin lalu membuat satu akun untuk masing-masing role Operator, Leader, Teknisi, dan Supervisor. Role tidak dapat dipilih dari aplikasi.

| Peran | Hak akses utama |
| --- | --- |
| **Operator** | Input dan lihat data produksi, lapor problem, unggah foto, lihat riwayat sendiri. |
| **Leader** | Input dan rekap produksi lini/shift, pantau lini, lapor problem. |
| **Teknisi** | Tangani problem, ajukan penyelesaian untuk persetujuan, atur status mesin. |
| **Supervisor** | Setujui atau tolak penyelesaian, kelola tiket problem dan status mesin. |
| **Admin** | Kelola akun dan akses operasional. Persetujuan penyelesaian tetap khusus Supervisor. |

## Struktur Proyek

```text
app/src/main/java/.../
├── data/          model, repository, dan komunikasi REST API
├── domain/        enum dan tipe domain
├── navigation/    navigasi aplikasi
└── ui/            screens, ViewModels, components, dan theme

server/
├── server.js      REST API, autentikasi, RBAC, dan audit
├── db.js          skema, migrasi, dan seed SQLite
└── uploads/       foto problem saat runtime
```

## Data Lokal dan Keamanan

- Database SQLite dibuat dan di-seed oleh backend saat pertama kali dijalankan. Berkas database lokal tidak disimpan di Git.
- Foto laporan disimpan di `server/uploads/`; direktori ini juga diabaikan oleh Git.
- Password akun di-hash menggunakan `scrypt`. Token sesi disimpan di memori server dan sesi berakhir saat server dimulai ulang.
- Log audit menyamarkan field sensitif seperti password, token, authorization, cookie, dan API key.

## Dokumentasi Backend

Panduan setup Admin, daftar endpoint, dan detail audit tersedia di [`server/README.md`](server/README.md).
