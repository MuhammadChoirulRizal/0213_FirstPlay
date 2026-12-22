# 0213_FirstPlay - Aplikasi Android (Jetpack Compose & MVVM)

Aplikasi mobile Android **FirstPlay** untuk pemesanan ruangan privat (VIP 1–8, CHAPTER 1 SOFA, ROOF AC) dan katalog layanan tontonan, dibangun murni menggunakan **Kotlin + Jetpack Compose (Material 3)**, **Navigation Compose**, dan arsitektur **MVVM (`StateFlow`)** tanpa Room/XML layout.

## Kesesuaian Pedoman Project Akhir PAM 2026
| No | Aspek | Implementasi |
| :--- | :--- | :--- |
| 1 | Authentication | Login (Email/No. HP), Register, Access Token JWT, Refresh Token rotation otomatis (`TokenAuthenticator`) |
| 2 | Authorization | RBAC UI & API untuk `ADMIN` dan `CUSTOMER` |
| 3 | Navigasi | Multi-page app murni menggunakan `Navigation Compose` (`FirstPlayNavGraph`) |
| 4 | State Management | MVVM penuh (`AuthViewModel`, `CustomerViewModel`, `AdminViewModel`) dengan `StateFlow` |
| 5 | 4 Entitas + Field Dinamis | `Users`, `Categories`, `Movies`, `Bookings` + `DynamicMetadataEditor` & `DynamicMetadataViewer` |
| 6 | 5 Fitur CRUDS | Akun/Auth, Users (Admin), Categories (Admin), Movies, dan Bookings + Papan Jadwal 30 menit |
| 7 | REST API | Retrofit + OkHttp + Gson (`DynamicBaseUrlInterceptor`) ke backend Node.js |
| 8 | Database | PostgreSQL (tanpa Room / database relasional lokal) |
| 9 | File Storage | `LocalFileStorage` (Internal Storage untuk avatar/poster/bukti & `MediaStore` untuk struk `.txt`) |
| 10 | UI/UX | Material Design 3 Dark Midnight & Purple palette |

## Konfigurasi & Menjalankan Aplikasi
1. Pastikan backend Node.js berjalan pada port `3000` (`http://10.0.2.2:3000/api/` untuk Android Emulator).
2. Buka folder `android/` di Android Studio atau jalankan melalui Gradle CLI:
   ```bash
   ./gradlew testDebugUnitTest assembleDebug
   ```
3. Untuk mengganti alamat IP server tanpa rebuild APK, gunakan tombol **"Atur IP / URL Server API"** pada halaman Login atau bagian **Pengaturan IP** di menu Profil.

## Catatan Progress Mingguan
| Minggu | Target & Progress | Status |
| :--- | :--- | :--- |
| Minggu 1 | Setup proyek Compose Material 3, tema Midnight Purple, model data & `FormatUtils` | Selesai |
| Minggu 2 | DataStore terenkripsi AES-256-GCM, Retrofit + `TokenAuthenticator` JWT, Auth Screen & Profile | Selesai |
| Minggu 3 | Beranda Customer, Katalog & Detail Film, Papan Jadwal 30 menit, & `LocalFileStorage` | Selesai |
| Minggu 4 | Booking Stepper 4 tahap, Denah Kursi, Riwayat/Reschedule, Panel CRUDS Admin, & Unit Test | Selesai |
