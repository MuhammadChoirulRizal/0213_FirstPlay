# Panduan Pengguna (User Manual) FirstPlay

## 1. Instalasi & Konfigurasi Server
1. Jalankan backend REST API Node.js (`npm run dev` di folder `backend/`) dan pastikan database PostgreSQL sudah diinisialisasi (`npm run db:init`).
2. Pasang APK debug (`android/app/build/outputs/apk/debug/app-debug.apk`) pada Emulator Android atau perangkat fisik.
3. Secara default, aplikasi terhubung ke `http://10.0.2.2:3000/api/`. Untuk server cloud atau IP LAN lain, sesuaikan `BASE_URL` pada `android/app/build.gradle.kts`.

## 2. Registrasi & Login
- **Customer baru**: Buka tab **Daftar**, isi Nama Lengkap, Email, Nomor Telepon, Password (minimal 6 karakter), dan Konfirmasi Password, lalu ketuk **Daftar**. Setelah pendaftaran berhasil, pengguna otomatis diarahkan ke tab **Masuk** untuk login ke Dashboard.
- **Login**: Masukkan Email atau Nomor HP serta Password pada tab **Masuk**. Tersedia juga tombol cepat **Demo Customer** (`rizal@gmail.com` / `Customer123!`) dan **Demo Admin** (`admin@firstplay.id` / `Admin123!`).

## 3. Alur Pemesanan Customer
1. **Beranda & Katalog Film**: Cari film berdasarkan judul/sinopsis, saring menurut genre (`Action`, `Comedy`, `Drama`, `Horror`, `Sci-Fi`) atau kategori ruangan. Ketuk film untuk melihat detail sinopsis, pemain, durasi, serta menandai bookmark.
2. **Papan Jadwal Ruangan**: Pilih tanggal (7 hari ke depan) dan filter kategori ruangan (`VIP 1 - 8`, `CHAPTER 1 SOFA`, `ROOF AC`). Perhatikan status slot 30 menit (`Tersedia`, `Terpesan`, `Maintenance`) serta aturan rokok dan fasilitas masing-masing ruangan.
3. **Pilih Slot & Kursi**: Ketuk slot awal lalu ketuk slot akhir untuk menentukan durasi (mendukung pemesanan melintasi tengah malam `10.00–03.00`), kemudian ketuk **Pilih Kursi**.
4. **Konfirmasi & File Lokal**: Pilih kursi pada denah, isi catatan atau field dinamis tambahan, unggah bukti pembayaran dari galeri (tersimpan di Internal Storage), dan ketuk **Konfirmasi Pesanan**.
5. **Riwayat, Reschedule & Struk**: Buka tab **Pesanan** untuk mencari riwayat booking, melihat detail kode booking, menjadwalkan ulang (**Ubah Jadwal**), membatalkan pesanan, atau menyimpan struk ke folder `Download/FirstPlay` melalui **MediaStore**.

## 4. Fitur Manajemen Admin
Admin memiliki akses khusus ke **Dashboard Admin** beserta 4 menu CRUDS lengkap:
- **Kelola Users**: Tambah user baru, saring berdasarkan peran (`ADMIN`/`CUSTOMER`), lihat detail & metadata, ubah peran/status akun, serta hapus/nonaktifkan user (dilindungi dari penghapusan akun sendiri).
- **Kelola Kategori & Ruangan**: Atur tarif per kursi, tarif per jam, kapasitas, fasilitas, aturan rokok, daftar nama ruangan (`ruangan_list`), serta field dinamis `JSONB`.
- **Kelola Film**: Tambah/ubah katalog film, unggah poster dari penyimpanan lokal atau URL, atur status tayang (`AKTIF`/`NONAKTIF`), dan hapus film (ditolak jika masih ada booking aktif).
- **Kelola Booking**: Pantau KPI harian, cari transaksi, konfirmasi booking (`MENUNGGU` → `DIKONFIRMASI`), perbarui status pembayaran (`BELUM_BAYAR` → `LUNAS`), atau hapus permanen.
