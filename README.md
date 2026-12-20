# My Note App

Aplikasi Notepad Android: Kotlin, Jetpack Compose, Material 3, MVVM, Room. Offline penuh.

Fitur: buat/edit/hapus catatan, simpan otomatis, pencarian, judul, tanggal dan waktu, favorit,
kategori, kunci PIN, mode gelap/terang, bagikan, salin, urut tanggal, daftar kartu.

APK debug dibangun otomatis oleh GitHub Actions (`.github/workflows/build-apk.yml`) pada setiap push ke `main`.
Unduh dari tab **Releases** (tag `latest-debug`) atau dari **Actions -> run terbaru -> Artifacts**.

Catatan: PIN disimpan dalam bentuk hash di perangkat dan tidak bisa dipulihkan jika lupa.
