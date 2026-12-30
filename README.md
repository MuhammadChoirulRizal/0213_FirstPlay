# FirstPlay - Private Cinema & VIP Gaming Lounge App

Aplikasi Mobile Android **FirstPlay** adalah platform pemesanan ruangan privat (*VIP 1 s.d. VIP 9*) dan katalog layanan tontonan & game (Movies/Consoles). Aplikasi ini dibangun murni menggunakan **Kotlin + Jetpack Compose (Material 3)**, arsitektur **MVVM (`StateFlow`)**, dan terhubung dengan backend REST API **Node.js (Express) + PostgreSQL**.

---

## 🎨 Branding & App Icon
Aplikasi FirstPlay dilengkapi dengan ikon aplikasi vektor resmi (`ic_launcher.xml`):
- **Logo Icon**: *Gold Play Button* dengan gradien *Champagne Gold* (`#FBBF24` → `#F5B841` → `#D97706`).
- **Tema Utama**: *Obsidian Dark Midnight* (`#090A0F`) dipadukan dengan aksen emas mewah.

---

## 📋 Kesesuaian Pedoman Project Akhir PAM 2026
| No | Aspek | Implementasi |
| :--- | :--- | :--- |
| 1 | **Authentication** | Login (Email/No. HP), Register, Access Token JWT, Refresh Token rotation otomatis via `TokenAuthenticator` |
| 2 | **Authorization (RBAC)** | Role-Based Access Control UI & API untuk `ADMIN` dan `CUSTOMER` |
| 3 | **Navigasi** | Single-Activity Multi-Page murni menggunakan `Navigation Compose` (`FirstPlayNavGraph`) |
| 4 | **State Management** | Arsitektur MVVM Penuh (`AuthViewModel`, `CustomerViewModel`, `AdminViewModel`) dengan `StateFlow` |
| 5 | **Entitas Database** | 4 Entitas utama: `Users`, `Categories`, `Movies`, `Bookings` |
| 6 | **Fitur CRUDS** | Manajemen Akun, Users (Admin), Categories (Admin), Movies (Admin), dan Bookings + Papan Jadwal Matrix 30 menit |
| 7 | **REST API** | Retrofit + OkHttp + Gson dengan `AuthInterceptor` & `TokenAuthenticator` ke Backend Node.js |
| 8 | **Database** | PostgreSQL Relasional |
| 9 | **Storage File** | `LocalFileStorage` untuk foto profil, poster film, dan pencetakan bukti struk `.txt` |
| 10 | **UI/UX & Validasi** | Material 3 Dark Midnight & Gold palette, validasi input (Nama: huruf/spasi, No. Telp: angka) |

---

## 📐 Diagram Arsitektur Sistem & ERD

### 1. Arsitektur Sistem (System Architecture Diagram)

```text
+-----------------------------------------------------------------------+
|                    CLIENT APP (Android Mobile)                        |
|                                                                       |
|  +-----------------------+       +---------------------------------+  |
|  | Jetpack Compose M3 UI | ----> | ViewModels (Auth/Customer/Admin)|  |
|  +-----------------------+       +---------------------------------+  |
|                                           |               |           |
|                                           v               v           |
|                                   +---------------+ +---------------+ |
|                                   | DataStore JWT | | Retrofit REST | |
|                                   +---------------+ +---------------+ |
+-------------------------------------------------------------|---------+
                                                              |
                                                      HTTPS / REST API
                                                              v
+-----------------------------------------------------------------------+
|                    BACKEND SERVER (Node.js + Express)                 |
|                                                                       |
|  +-----------------------+       +---------------------------------+  |
|  | Express REST Routes   | ----> | JWT Auth & RBAC Middleware      |  |
|  +-----------------------+       +---------------------------------+  |
|                                                           |           |
|                                                           v           |
|                                          +--------------------------+ |
|                                          | Atomic Transaction Handler| |
|                                          +--------------------------+ |
+-------------------------------------------------------|---------------+
                                                        |
                                                    SQL Queries
                                                        v
+-----------------------------------------------------------------------+
|                    DATABASE (PostgreSQL Relational DB)                 |
|                                                                       |
|  [users]      [categories]      [movies]      [bookings]      [tokens] |
+-----------------------------------------------------------------------+
```

```mermaid
graph TD
    UI[Android Client: Jetpack Compose M3 UI]
    VM[ViewModels: Auth, Customer, Admin]
    DS[Encrypted DataStore: Token Store]
    RETRO[Retrofit + OkHttp Client]
    API[Backend Server: Express REST API]
    AUTH[JWT Middleware & RBAC Router]
    TX[Atomic Transaction Handler]
    DB[(Database: PostgreSQL Relational)]

    UI --> VM
    VM --> DS
    VM --> RETRO
    RETRO <-->|HTTPS REST API| API
    API --> AUTH
    AUTH --> TX
    TX <-->|SQL Queries| DB
```

---

### 2. ERD (Entity Relationship Diagram - PostgreSQL)
```mermaid
erDiagram
    users ||--o{ refresh_tokens : "has"
    users ||--o{ bookings : "places"
    categories ||--o{ movies : "contains"
    categories ||--o{ bookings : "category_for"
    movies ||--o{ bookings : "selected_in"

    users {
        uuid id_user PK
        string nama
        string email UK
        string no_telepon
        string password_hash
        string role
        string status_akun
        jsonb metadata
        timestamp created_at
        timestamp updated_at
    }

    refresh_tokens {
        uuid id_token PK
        uuid id_user FK
        string token_hash UK
        timestamp expires_at
        timestamp revoked_at
        timestamp created_at
    }

    categories {
        uuid id_category PK
        string nama UK
        string deskripsi
        integer kapasitas
        bigint harga_per_kursi
        jsonb metadata
        timestamp created_at
        timestamp updated_at
    }

    movies {
        uuid id_movie PK
        string judul
        string sinopsis
        integer durasi_menit
        uuid id_category FK
        string poster_url
        string rating_usia
        string status_tayang
        jsonb metadata
        timestamp created_at
        timestamp updated_at
    }

    bookings {
        uuid id_booking PK
        string kode_booking UK
        uuid id_user FK
        uuid id_movie FK
        uuid id_category FK
        string nama_ruang
        date tanggal_tayang
        time jam_tayang
        string nomor_kursi
        integer jumlah_kursi
        bigint total_harga
        string status_booking
        string status_pembayaran
        jsonb metadata
        timestamp created_at
        timestamp updated_at
    }
```

---

### 3. Use Case Diagram
```mermaid
graph LR
    subgraph Actors
        C[Customer]
        A[Admin]
    end

    subgraph "FirstPlay System Use Cases"
        UC1["Login & Register JWT"]
        UC2["Lihat Papan Jadwal Matrix 30-Menit"]
        UC3["Katalog & Detail Tontonan / Game"]
        UC4["Formulir Booking & Denah Kursi A1-B4"]
        UC5["Ubah Jadwal & Batalkan / Hapus Pesanan"]
        UC6["Riwayat & E-Ticket Struk"]
        UC7["Dashboard Overview KPI"]
        UC8["CRUDS Data Users"]
        UC9["CRUDS Categories & Ruangan VIP"]
        UC10["CRUDS Katalog Movies"]
        UC11["CRUDS Semua Bookings & Konfirmasi"]
    end

    C --> UC1
    C --> UC2
    C --> UC3
    C --> UC4
    C --> UC5
    C --> UC6

    A --> UC1
    A --> UC7
    A --> UC8
    A --> UC9
    A --> UC10
    A --> UC11
```

---

### 4. Sequence Diagram (Authentication & Token Rotation)
```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant App as Android Client
    participant API as Express API Server
    participant DB as PostgreSQL DB

    Customer->>App: Input Email/Phone & Password
    App->>API: POST /api/auth/login
    API->>DB: SELECT * FROM users WHERE email = $1
    DB-->>API: User Data & Password Hash
    API->>API: Verify Password (bcrypt) & Sign JWT Access/Refresh Tokens
    API->>DB: INSERT INTO refresh_tokens (id_user, token_hash, expires_at)
    API-->>App: 200 OK (access_token, refresh_token, user)
    App->>App: Save tokens to Encrypted DataStore

    Note over App,API: Automatic Token Rotation on HTTP 401
    App->>API: API Request with expired Access Token
    API-->>App: 401 Unauthorized
    App->>API: POST /api/auth/refresh (refresh_token)
    API->>DB: Check & revoke old token, insert new refresh_token
    API-->>App: 200 OK (new access_token, new refresh_token)
    App->>API: Retry API Request with new Access Token
```

---

### 5. Sequence Diagram (Booking & Anti-Double Booking Conflict Check)
```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant App as Android Client
    participant API as Express API Server
    participant DB as PostgreSQL DB (Transaction)

    Customer->>App: Select Movie, VIP Room (VIP 1-9), Time & Seats (A1-B4)
    App->>API: POST /api/bookings (id_movie, id_category, nama_ruang, jam_tayang, seats)
    API->>DB: BEGIN Transaction
    API->>DB: SELECT * FROM bookings WHERE tanggal = $1 AND nama_ruang = $2 FOR UPDATE
    DB-->>API: Existing Bookings
    API->>API: Check Interval Overlap (startMin < existingEnd && endMin > existingStart)
    
    alt Overlap Conflict Detected
        API->>DB: ROLLBACK Transaction
        API-->>App: 409 Conflict ("Slot Bentrok!")
        App-->>Customer: Display Red Conflict Warning Banner
    else No Overlap (Slot Available)
        API->>DB: INSERT INTO bookings VALUES (...)
        API->>DB: COMMIT Transaction
        API-->>App: 201 Created (Booking Data & Code)
        App-->>Customer: Display Success Summary & E-Ticket
    end
```

---

### 6. Activity Diagram (Customer Booking & Cancellation Lifecycle)
```mermaid
flowchart TD
    Start([Buka Aplikasi FirstPlay]) --> Auth{Sudah Login?}
    Auth -- Belum --> Login["Form Login / Register"]
    Login --> Main["Halaman Utama / Home"]
    Auth -- Sudah --> Main

    Main --> SelectRoom["Pilih Ruangan VIP 1 - 9"]
    SelectRoom --> SelectTime["Pilih Tanggal, Jam Tayang & Durasi"]
    SelectTime --> SelectSeats["Pilih Kursi A1 - B4"]
    SelectSeats --> ConfirmBooking["Konfirmasi Booking"]

    ConfirmBooking --> ConflictCheck{Slot Bentrok?}
    ConflictCheck -- Ya --> ErrorBanner["Tampilkan Warning Slot Bentrok!"]
    ErrorBanner --> SelectTime

    ConflictCheck -- Tidak --> SubmitBooking["Simpan Booking ke Database"]
    SubmitBooking --> ETicket["Tampilkan E-Ticket & Struk"]

    ETicket --> MyBookings["Layar Pesanan Saya"]
    MyBookings --> ActionChoice{Pilih Aksi}
    ActionChoice -- Batal Pesanan --> CancelBooking["Ubah Status menjadi DIBATALKAN"]
    ActionChoice -- Hapus Booking Dibatalkan --> DeleteBooking["Hapus Permanen dari Database"]
    
    CancelBooking --> MyBookings
    DeleteBooking --> End([Selesai])
```

---

## 📅 Catatan Progress Pengerjaan (Setiap 2 Hari)

Jurnal pengembangan berkala (Android & Backend) yang dikerjakan setiap 2 hari sekali dari akhir November 2026 hingga hari ini (**31 Desember 2026**):

| Tanggal | Modul / Layar | Catatan Progress (Android & Backend) | Status |
| :--- | :--- | :--- | :--- |
| **25 Nov 2026** | **Database Schema** | Analisis kebutuhan sistem PAM 2026, spesifikasi SRS, dan perancangan ERD PostgreSQL (`users`, `categories`, `movies`, `bookings`, `refresh_tokens`). | Selesai |
| **27 Nov 2026** | **Backend Setup** | Inisialisasi proyek Node.js/Express, koneksi `pg` pool, skrip inisialisasi database (`initDb.js`), & konfigurasi `.env`. | Selesai |
| **29 Nov 2026** | **Android Setup** | Setup proyek Android Studio Kotlin, Compose Material 3, Navigation Compose, DataStore, Retrofit, & Palette `Color.kt` / `Theme.kt`. | Selesai |
| **01 Des 2026** | **Backend Auth API** | Implementasi REST API `/api/auth/register`, `/api/auth/login`, & `/api/auth/refresh` dengan JWT & hashing `bcrypt`. | Selesai |
| **03 Des 2026** | **Android DataStore** | Integrasi `DataStore Preferences` terenkripsi untuk token JWT, pembentukan `AuthInterceptor`, & setup Data DTO models. | Selesai |
| **05 Des 2026** | **Token Rotation & Formatter**| Pengembangan `TokenAuthenticator` pada OkHttp untuk rotasi Refresh Token otomatis & pembuatan utility `FormatUtils`. | Selesai |
| **07 Des 2026** | **Android Auth UI** | Pembuatan `AuthScreen` (Form Login & Register dengan tab switcher, validasi input, & toast pemberitahuan). | Selesai |
| **09 Des 2026** | **Backend Users API** | Pembentukan endpoint REST API `/api/users` (CRUD Data User dengan filter role Admin/Customer & status akun Aktif/Nonaktif). | Selesai |
| **11 Des 2026** | **Android Profile UI** | Pembuatan `ProfileScreen` untuk ubah nama/telepon, ganti password, upload foto profil lokal, & tombol Logout. | Selesai |
| **13 Des 2026** | **Backend Category API** | Pembentukan endpoint REST API `/api/categories` & seed data awal ruangan VIP 1 s.d. VIP 9. | Selesai |
| **15 Des 2026** | **Android Home UI** | Pembuatan `CustomerHomeScreen` menampilkan banner tontonan & kartu ruangan **VIP 1 s.d. VIP 9** secara berjejer. | Selesai |
| **17 Des 2026** | **Backend Movies API** | Pembentukan endpoint REST API `/api/movies` (CRUD Katalog film/game dengan status tayang & TMDB poster URL). | Selesai |
| **19 Des 2026** | **Android Catalog UI** | Pembuatan `MovieCatalogScreen` & `MovieDetailScreen` dengan pembacaan metadata JSONB (genre, platform, audio). | Selesai |
| **21 Des 2026** | **Backend Schedule API** | Pembentukan API `/api/bookings/schedule-board` yang menghitung slot operasional 30 menit (10:00 - 03:30). | Selesai |
| **23 Des 2026** | **Android Schedule UI** | Pembuatan `ScheduleBoardScreen` dengan chip navigasi horizontal **VIP 1 s.d. VIP 9** dan matriks jadwal interaktif. | Selesai |
| **25 Des 2026** | **Backend Booking API** | Pembentukan API `POST /api/bookings` dengan *Atomic Transaction* (`db.withTransaction`) & penanganan *Anti Double Booking*. | Selesai |
| **27 Des 2026** | **Android Booking Flow** | Pembuatan `BookingFlowScreen` (Stepper: Pilih Film/Ruangan → Waktu → Kursi A1-B4 → Ringkasan Detail). | Selesai |
| **29 Des 2026** | **Backend Booking Actions**| Pembentukan API `/api/bookings` & `/api/bookings/:id` (Riwayat, Reschedule `PUT`, Pembatalan `DELETE?mode=cancel`, & Hapus Permanen `DELETE`). | Selesai |
| **31 Des 2026** | **Penyelesaian Final (Hari Ini)**| Integrasi tombol **Hapus** pada booking dibatalkan, validasi input ketat, ikon aplikasi vektor (`ic_launcher.xml`), diagram Mermaid, & penyerahan final. | Selesai |

---

## 🛠️ Cara Menjalankan Proyek

### 1. Menjalankan Backend (Node.js & PostgreSQL)
1. Buka folder `backend/` di terminal.
2. Pastikan database PostgreSQL aktif dan variabel lingkungan pada file `.env` sudah sesuai:
   ```env
   PORT=3000
   DATABASE_URL=postgres://postgres:password@localhost:5432/firstplay_db
   JWT_SECRET=super_secret_jwt_key
   JWT_REFRESH_SECRET=super_secret_refresh_jwt_key
   ```
3. Jalankan inisialisasi & seed database:
   ```bash
   node src/db/initDb.js --reset
   ```
4. Jalankan server backend:
   ```bash
   npm start
   ```

### 2. Menjalankan Aplikasi Android
1. Buka folder `android/` menggunakan **Android Studio**.
2. Hubungkan Android Emulator atau HP Android via USB Debugging.
3. Jalankan skrip build / test via Gradle:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
4. Klik **Run** (`Shift + F10`) pada Android Studio untuk menginstal aplikasi **FirstPlay** ke perangkat.
