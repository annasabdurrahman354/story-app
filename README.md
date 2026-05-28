# StoryApp - Android Intermediate Development Project

[![Dicoding Course](https://img.shields.io/badge/Dicoding-Android%20Intermediate-blue.svg)](https://www.dicoding.com)
[![Platform](https://img.shields.io/badge/Platform-Android-brightgreen.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.6%2B-purple.svg)](https://kotlinlang.org)

**StoryApp** adalah aplikasi Android tingkat mahir yang dirancang sebagai proyek akhir (*submission*) untuk kelas **Belajar Pengembangan Aplikasi Android Intermediate** yang disusun oleh **Dicoding Indonesia**. Aplikasi ini berfungsi sebagai platform berbagi cerita foto antar pengguna dengan mengintegrasikan komponen arsitektur modern dan penanganan data skala besar menggunakan Paging.

Proyek ini merepresentasikan pemahaman mendalam terhadap materi kurikulum komprehensif selama **100 jam pembelajaran** yang berfokus pada komponen-komponen *Advanced Android*.

---

## 📚 Kriteria Kurikulum & Implementasi Fitur

Aplikasi dalam repositori `annasabdurrahman354/story-app` ini dibangun dengan mengimplementasikan modul-modul utama berikut:

### 1. Advanced UI (11 Jam 50 Menit)
* **Custom View:** Implementasi komponen input kustom (`EmailEditText` dan `PasswordEditText`) yang memiliki validasi mandiri secara *real-time* untuk mengoptimalkan *User Experience* (UX).
* **UI Structure:** Pemisahan halaman autentikasi dan beranda yang bersih menggunakan `Activity`, `Fragment`, serta kustomisasi dialog popup/bottom sheet.

### 2. Animation (8 Jam 10 Menit)
* **Property Animation:** Penerapan efek transisi halus (seperti *fade-in*, *slide*, dan *stationary*) pada komponen form pendaftaran dan masuk untuk memberikan kesan aplikasi yang responsif dan interaktif.

### 3. Localization & Accessibility (11 Jam 35 Menit)
* **Localization:** Mendukung fitur multi-bahasa secara penuh (termasuk Bahasa Indonesia/`values-in-rID` dan Bahasa Inggris) agar aplikasi dapat menjangkau lebih banyak pengguna secara global.
* **Accessibility:** Memastikan komponen UI ramah terhadap pengguna berkebutuhan khusus dengan optimasi struktur layout.

### 4. Service & Background Thread (5 Jam 20 Menit)
* Pemahaman manajemen *Background Thread* untuk memastikan proses kompresi media berat dan operasi jaringan tidak mengganggu kelancaran *Main Thread* (UI).

### 5. Media & Multipart Upload (13 Jam 10 Menit)
* **Media Handling:** Mengelola pengambilan gambar melalui Kamera internal perangkat maupun pemilihan dari Galeri.
* **Multipart Form Data:** Memproses, mengompresi, dan mengunggah gambar (`ImageProcessor.kt`) ke server *back-end* bersama dengan deskripsi cerita pengguna menggunakan protokol Multipart.

### 6. Geo Location (7 Jam 20 Menit)
* **Google Maps API:** Integrasi peta interaktif (`MapFragment`) untuk menampilkan sebaran lokasi geografis (koordinat *latitude* dan *longitude*) dari cerita-cerita yang diunggah oleh pengguna lain.

### 7. Advanced Testing & Robust Verification (7 Jam 30 Menit)
* **Unit Testing:** Implementasi pengujian logika bisnis pada `AuthViewModel` dan `MainViewModel`.
* **UI Testing:** Pengujian alur antarmuka pengguna secara otomatis untuk memastikan fungsi kritis seperti registrasi, login, dan pemuatan data berjalan tanpa celah.

### 8. Advanced Database & Architecture Components (9 Jam 50 Menit)
* **MVVM Architecture:** Menggunakan arsitektur bersih berbasis `ViewModel`, `LiveData`, `ViewBinding`, dan `DataStore Preferences` untuk manajemen sesi token login.
* **Paging 3 Library:** Memenuhi evaluasi utama pembelajaran dengan menerapkan `StoryPagingSource` dan `LoadingStateAdapter` untuk mekanisme *infinite scroll* data cerita foto yang efisien tanpa membebani memori perangkat.

### 9. Firebase Services (3 Jam)
* Pemahaman dasar arsitektur layanan berbasis *cloud* mencakup autentikasi, database waktu nyata, dan pengiriman notifikasi (*Cloud Messaging*).

---

## 🛠️ Struktur Proyek

Arsitektur kode di dalam repositori `annasabdurrahman354/story-app` disusun secara modular dengan pola **MVVM (Model-View-ViewModel)**:

```text
com.bangkit.storyapp
├── App.kt                     # Application Class
├── model/                     # Data Model & Data Transfer Object (DTO) untuk API
├── utils/                     # Kelas Utility (Formatting, Image Processing)
│   ├── paging/                # Implementasi Paging 3 (StoryPagingSource)
│   └── retrofit/              # Konfigurasi Network & REST API Endpoint
├── view/                      # Komponen Antarmuka (Activity, Fragment)
│   ├── adapter/               # RecyclerView Adapter & Loading State
│   └── customview/            # Komponen Custom View untuk Form Input
└── viewmodel/                 # ViewModel & ViewModelFactory untuk State Management
