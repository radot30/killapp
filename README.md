# KillOne — 1-Tap Background App Killer (Jetpack Compose)

Aplikasi Android native berbasis **Kotlin + Jetpack Compose** untuk menutup paksa (*Force Stop*) semua aplikasi yang berjalan di latar belakang hanya dengan satu ketukan menggunakan **Accessibility Service** (tanpa Root dan tanpa PC).

## Fitur Utama
- **1-Tap Force Stop (Accessibility Service)**: Membuka halaman App Info tiap aplikasi aktif dan menekan tombol *Paksa Berhenti / Force Stop* serta dialog konfirmasi secara otomatis (mendukung bahasa Indonesia & Inggris, termasuk ColorOS/Oppo, AOSP, One UI, dan HyperOS).
- **Monitor RAM Real-Time**: Menampilkan penggunaan RAM, RAM tersedia, persentase beban memori, serta estimasi RAM yang berhasil dibebaskan setelah pembersihan.
- **Lingkup Aplikasi Fleksibel**: Mendukung pembersihan **Aplikasi Pengguna** secara default, dengan opsi toggle untuk menyertakan **Aplikasi Sistem** (dengan perlindungan otomatis untuk komponen inti sistem & launcher).
- **Whitelist (Pengecualian)**: Lindungi aplikasi penting (misalnya WhatsApp, perbankan, musik) agar tidak pernah ikut ditutup.
- **Quick Settings Tile**: Jalankan pembersihan langsung dari panel Quick Settings / Control Center.
- **Home Screen Widget**: Widget ringan di layar utama yang menampilkan status RAM dan tombol 1-Tap Kill.

## Cara Build APK dengan GitHub Actions
1. Ekstrak folder `KillOne` lalu push seluruh isinya ke repository GitHub baru (branch `main`).
2. Workflow `.github/workflows/build-apk.yml` akan otomatis berjalan (atau jalankan manual lewat tab **Actions -> Build KillOne Android APK -> Run workflow**).
3. Setelah build selesai, unduh salah satu artefak berikut dari bagian **Artifacts**:
   - `KillOne-release-apk` (`KillOne-release-signed.apk` — ukuran kecil, sudah minify & signed, siap langsung install).
   - `KillOne-debug-apk` (`app-debug.apk` — untuk debugging).

## Catatan Pengaturan Izin (Android 13 / 14 / ColorOS)
Karena APK dipasang di luar Play Store (*sideload*), Android 13+ membatasi izin Aksesibilitas secara default:
1. Buka **Setelan -> Aplikasi -> Manajemen Aplikasi -> KillOne**.
2. Ketuk ikon **titik tiga (⋮)** di pojok kanan atas -> pilih **Izinkan setelan terbatas (Allow restricted settings)**.
3. Kembali ke aplikasi KillOne -> ketuk **Buka Pengaturan Aksesibilitas** -> aktifkan **KillOne Auto Force-Stop**.
