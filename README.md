# SungutLele - Aplikasi Pencatatan Keuangan Ternak Lele 🐟

SungutLele adalah aplikasi Android (frontend) yang dirancang khusus untuk mempermudah pencatatan keuangan dan aktivitas bagi para peternak lele skala kecil. Aplikasi ini mengutamakan antarmuka yang sederhana, tulisan yang besar, dan kemudahan penggunaan, sehingga cocok digunakan oleh siapa saja, termasuk orang tua.

Aplikasi ini menggunakan teknologi **Jetpack Compose** dan berkomunikasi dengan backend **FastAPI**.

---

## 📱 Fitur Utama

Aplikasi ini memiliki 3 menu utama di bagian bawah layar:

1. **Catat (Menu Tengah - Tombol Hijau Besar)**
   - Fungsi utama untuk mencatat transaksi keuangan (pemasukan/pengeluaran).
   - Mendukung **input suara** (Speech-to-Text). Anda cukup berbicara (contoh: *"Beli pakan 1 sak 410 ribu"*), dan aplikasi akan otomatis mengekstrak datanya.
   - Tetap mendukung input teks biasa menggunakan keyboard.
   - Menampilkan layar konfirmasi (Draft) sebelum data benar-benar disimpan ke server.

2. **Laporan (Menu Kanan)**
   - Menampilkan ringkasan keuangan (Total Masuk, Total Keluar, Saldo).
   - Memiliki dua mode tampilan:
     - **Ringkasan:** Hanya menampilkan total angka.
     - **Detail:** Menampilkan daftar riwayat transaksi secara lengkap.
   - Filter periode: Harian, Mingguan, Bulanan, Tahunan, dan Kustom.

3. **Pengaturan (Menu Kiri)**
   - Mengatur profil pengguna (Nama Pengguna dan Nama Usaha/Kolam).
   - Pengaturan akan disimpan langsung ke server.

---

## 🛠️ Teknologi yang Digunakan

- **Bahasa Pemrograman:** Kotlin
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Arsitektur:** MVVM (Model-View-ViewModel) dengan StateFlow
- **Networking:** Retrofit 2 & Gson (untuk komunikasi HTTP ke API)
- **Minimum Android SDK:** API 24 (Android 7.0 Nougat)

---

## 🚀 Cara Menjalankan Aplikasi

Karena Anda adalah pemula, ikuti langkah-langkah detail berikut untuk menjalankan aplikasi ini:

### 1. Persiapan Awal
Pastikan Anda sudah menginstal **Android Studio** di komputer/laptop Anda.
Buka folder proyek `SungutLele` ini di Android Studio.

### 2. Mengatur Koneksi ke Backend (PENTING!)
Aplikasi ini membutuhkan backend (server) untuk menyimpan data. Anda perlu mengatur alamat IP server di aplikasi Android:

1. Buka file: `app/src/main/java/com/example/sungutlele/data/api/RetrofitClient.kt`
2. Cari baris kode berikut:
   ```kotlin
   private const val BASE_URL = "http://10.0.2.2:8000/api/v1/"
   ```
3. **Jika Anda menggunakan Emulator Android (di laptop):**
   Biarkan saja kodenya seperti itu. Angka `10.0.2.2` adalah cara emulator memanggil `localhost` (komputer Anda).
4. **Jika Anda menggunakan HP Android Asli (dicolok kabel/WiFi):**
   - Pastikan HP dan Laptop terhubung ke jaringan **WiFi yang sama**.
   - Cari IP Address Laptop Anda (buka Command Prompt / Terminal, ketik `ipconfig` untuk Windows atau `ifconfig` untuk Mac). Cari tulisan IPv4 Address (contoh: `192.168.1.15`).
   - Ubah kode di Android Studio menjadi IP laptop Anda:
     ```kotlin
     private const val BASE_URL = "http://192.168.1.15:8000/api/v1/"
     ```

### 3. Menjalankan Backend (FastAPI)
Pastikan proyek backend FastAPI Anda sudah berjalan di laptop. Biasanya dengan perintah:
```bash
uvicorn main:app --reload
```
Pastikan backend berjalan di port `8000` (atau sesuaikan dengan `BASE_URL` di atas).

### 4. Menjalankan Aplikasi di HP / Emulator
1. Di Android Studio, tunggu sampai proses "Sync" selesai (loading bar di kanan bawah hilang).
2. Colokkan HP Anda ke laptop, atau jalankan Emulator Android.
3. Di bagian atas Android Studio, pastikan nama HP/Emulator Anda sudah terpilih di kotak "Device".
4. Klik tombol **Play (segitiga hijau)** atau tekan **Shift + F10**.
5. Tunggu proses *build* selesai, dan aplikasi akan otomatis terbuka di HP/Emulator Anda.

---

## 📝 Struktur Folder Penting

Jika Anda ingin mempelajari atau mengubah kodenya, berikut adalah panduan isi foldernya (berada di dalam `app/src/main/java/com/example/sungutlele/`):

- `data/`
  - `api/` : Berisi konfigurasi Retrofit (`RetrofitClient.kt`) dan daftar alamat API backend (`ApiService.kt`).
  - `model/` : Berisi bentuk data (struktur JSON) yang dikirim/diterima dari backend (`ApiModels.kt`).
  - `repository/` : Berisi kode untuk mengambil data dari internet dan menangani error (`SungutLeleRepository.kt`).
- `ui/`
  - `catat/` : Kode untuk layar utama (input suara/teks).
  - `laporan/` : Kode untuk layar laporan keuangan.
  - `pengaturan/` : Kode untuk layar pengaturan profil.
  - `theme/` : Pengaturan warna, tulisan (font), dan tema aplikasi.
- `SungutLeleApp.kt` : Kode untuk mengatur navigasi bawah (tab menu bar).

---

## ⚠️ Troubleshooting (Masalah Umum)

- **Aplikasi Crash / Tidak bisa ambil data:**
  Pastikan backend sudah menyala dan URL/IP Address di `RetrofitClient.kt` sudah benar (terutama jika pakai HP asli).
- **Tombol Run (Play) warna abu-abu:**
  Klik tulisan **"Sync Now"** di peringatan atas layar, atau klik menu `File` -> `Sync Project with Gradle Files`.
- **Tidak bisa input suara:**
  Pastikan Anda menekan tombol "Izinkan" (Allow) saat aplikasi meminta izin menggunakan Mikrofon pertama kali.

---
Dibuat dengan ❤️ untuk kemudahan beternak.
