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

## 📅 Catatan Progress Pengerjaan (Setiap 2 Hari)

Jurnal pengembangan berkala (Android & Backend) yang dikerjakan setiap 2 hari sekali dari akhir November 2024 hingga pengerjaan akhir:

| Tanggal | Modul / Layar | Catatan Progress (Android & Backend) | Status |
| :--- | :--- | :--- | :--- |
| **25 Nov 2024** | **Database Schema** | Analisis kebutuhan sistem & perancangan ERD tabel PostgreSQL (`users`, `categories`, `movies`, `bookings`, `refresh_tokens`). | Selesai |
| **27 Nov 2024** | **Backend Setup** | Inisialisasi proyek Node.js/Express, koneksi `pg` pool, skrip inisialisasi database (`initDb.js`), & konfigurasi `.env`. | Selesai |
| **29 Nov 2024** | **Android Setup** | Setup proyek Android Studio Kotlin, dependensi Jetpack Compose M3, Navigation Compose, & Palette `Color.kt` / `Theme.kt`. | Selesai |
| **01 Des 2024** | **Backend Auth API** | Implementasi REST API `/api/auth/register`, `/api/auth/login`, `/api/auth/refresh` dengan hashing `bcrypt` & JWT. | Selesai |
| **03 Des 2024** | **Android DataStore** | Integrasi `DataStore Preferences` untuk penyimpanan token JWT terenkripsi & pembuatan `AuthInterceptor`. | Selesai |
| **05 Des 2024** | **Android Data Models** | Pembuatan Data DTO (`User`, `Category`, `Movie`, `Booking`) & utility formatter rupiah/tanggal (`FormatUtils`). | Selesai |
| **07 Des 2024** | **Android Auth UI** | Pembuatan `AuthScreen` (Form Login & Register dengan tab switcher & pesan toast error/sukses). | Selesai |
| **09 Des 2024** | **Token Rotation** | Pengembangan `TokenAuthenticator` pada OkHttp untuk rotasi Refresh Token otomatis secara transparan saat token kadaluwarsa. | Selesai |
| **11 Des 2024** | **Backend Users API** | Pembentukan endpoint REST API `/api/users` (CRUD User dengan filter role, status akun, dan pencarian query). | Selesai |
| **13 Des 2024** | **Android Profile UI** | Pembuatan `ProfileScreen` untuk ubah nama/telepon, ganti password, upload foto profil lokal, & tombol Logout. | Selesai |
| **15 Des 2024** | **Backend Category API**| Pembentukan endpoint REST API `/api/categories` & seed data awal ruangan VIP 1 s.d. 8. | Selesai |
| **17 Des 2024** | **Android Home UI** | Pembuatan `CustomerHomeScreen` menampilkan banner tontonan & kartu ruangan **VIP 1 s.d. VIP 9** secara berjejer. | Selesai |
| **19 Des 2024** | **Backend Movies API** | Pembentukan endpoint REST API `/api/movies` (CRUD Katalog film/game dengan status tayang & poster URL). | Selesai |
| **21 Des 2024** | **Android Catalog UI** | Pembuatan `MovieCatalogScreen` & `MovieDetailScreen` dengan pembacaan metadata JSONB (genre, platform, audio). | Selesai |
| **23 Des 2024** | **Backend Schedule API**| Pembentukan API `/api/bookings/schedule-board` yang menghitung slot operasional 30 menit (10:00 - 03:30). | Selesai |
| **25 Des 2024** | **Android Schedule UI** | Pembuatan `ScheduleBoardScreen` dengan chip filter **VIP 1 s.d. VIP 9** dan matriks waktu 30-menit interaktif. | Selesai |
| **27 Des 2024** | **Backend Booking API** | Pembentukan API `POST /api/bookings` dengan *Atomic Transaction* (`db.withTransaction`) & penanganan *Anti Double Booking*. | Selesai |
| **29 Des 2024** | **Android Booking Flow** | Pembuatan `BookingFlowScreen` (Stepper: Pilih Film/Ruangan → Waktu → Kursi A1-B4 → Ringkasan Detail). | Selesai |
| **31 Des 2024** | **Denah Kursi & Conflict**| Integrasi visual denah kursi interaktif & banner peringatan otomatis jika slot waktu ruangan yang dipilih bentrok. | Selesai |
| **02 Jan 2025** | **Backend History API** | Pembentukan endpoint `/api/bookings` & `/api/bookings/:id` untuk riwayat pesanan pengguna. | Selesai |
| **04 Jan 2025** | **Android History UI** | Pembuatan `BookingHistoryScreen` & `BookingDetailScreen` dengan status badge (Menunggu, Dikonfirmasi, Lunas). | Selesai |
| **06 Jan 2025** | **Backend Reschedule API**| Pembentukan API `PUT /api/bookings/:id` untuk ubah jadwal/ruangan & `DELETE /api/bookings/:id?mode=cancel` untuk pembatalan. | Selesai |
| **08 Jan 2025** | **Android Cancel Flow** | Integrasi alur Ubah Jadwal & Dialog Konfirmasi Pembatalan di layar detail pesanan. | Selesai |
| **10 Jan 2025** | **Backend Admin Stats** | Pembentukan endpoint `/api/bookings/stats` menghitung KPI Pendapatan, Total Booking, Ruangan, & Users. | Selesai |
| **12 Jan 2025** | **Android Dashboard UI**| Pembuatan `AdminDashboardScreen` (*FirstPlay Control Center*) dengan 4 kartu statistik KPI & modul navigasi CRUDS. | Selesai |
| **14 Jan 2025** | **Android Admin Users** | Pembuatan `AdminUsersScreen` (CRUD Pengguna, filter role Admin/Customer, status Aktif/Nonaktif, & dialog form). | Selesai |
| **16 Jan 2025** | **Android Admin Categories**| Pembuatan `AdminCategoriesScreen` (CRUD Ruangan VIP, kapasitas, tarif per kursi, & aturan merokok). | Selesai |
| **18 Jan 2025** | **Android Admin Movies**| Pembuatan `AdminMoviesScreen` (CRUD Film/Game, upload poster lokal, & toggle status tayang). | Selesai |
| **20 Jan 2025** | **Android Admin Bookings**| Pembuatan `AdminBookingsScreen` (Konfirmasi booking & ubah status pembayaran Lunas/Belum Bayar). | Selesai |
| **22 Jan 2025** | **Perbaikan Backend UUID**| Perbaikan pembuatan UUID otomatis (`randomUUID()`) pada registrasi user untuk mencegah error `null id_user`. | Selesai |
| **24 Jan 2025** | **Perbaikan Backend SQL**| Penambahan `created_at` & `updated_at` dengan `NOW()` pada query SQL INSERT untuk menghindari constraint not-null. | Selesai |
| **26 Jan 2025** | **Refactoring Form Admin** | Pembersihan field metadata dinamis pada form Tambah/Edit User Admin (`UserFormDialog`) agar lebih simpel. | Selesai |
| **28 Jan 2025** | **Validasi Input Ketat** | Penerapan validasi input: Nama lengkap (harus huruf & spasi), Nomor telepon (harus angka saja). | Selesai |
| **30 Jan 2025** | **Aturan Pembatalan** | Penyesuaian aturan pembatalan: Customer berhak membatalkan pesanan kapan saja tanpa batasan waktu 120 menit. | Selesai |
| **01 Feb 2025** | **Backend Delete Fix** | Pembaruan rute backend `DELETE /api/bookings/:id` agar mendukung penghapusan permanen pesanan yang telah dibatalkan. | Selesai |
| **03 Feb 2025** | **Android Hapus Booking**| Penambahan tombol merah **"Hapus"** pada kartu riwayat pesanan yang dibatalkan untuk menghapus data langsung dari list. | Selesai |
| **05 Feb 2025** | **Layout Ruangan VIP** | Penataan ulang tampilan ruangan di Home & Schedule Board: Ruangan **VIP 1 s.d. VIP 9** ditampilkan berjejer secara langsung. | Selesai |
| **07 Feb 2025** | **Official App Icon** | Pembuatan vektor ikon aplikasi resmi (`ic_launcher.xml`) dengan logo *Gold Play Button* pada latar *Dark Midnight*. | Selesai |
| **09 Feb 2025** | **Unit Testing** | Pelaksanaan pengujian unit pada ViewModel (`AuthViewModelTest`, `BookingDraftTest`, `FormatUtilsTest`). | Selesai |
| **11 Feb 2025** | **UI & Color Polishing**| Pemolesan akhir warna *Dark Midnight & Gold Accent*, pembulatan sudut card, & penyempurnaan Material 3. | Selesai |
| **13 Feb 2025** | **Final Verification** | Verifikasi build akhir (`BUILD SUCCESSFUL`), pengujian alur komprehensif, & penyelesaian dokumentasi `README.md`. | Selesai |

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
