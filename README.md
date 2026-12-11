# CanteenKu

**Nama aplikasi (rencana):** CanteenKu  
**Kategori:** Marketplace katalog menu & ulasan makanan kantin multi-stand

CanteenKu adalah platform informasi katalog makanan dan minuman di area kantin kampus untuk membantu pengguna menjelajahi menu dari berbagai stand serta melihat maupun membagikan rating dan ulasan makanan.

Aplikasi dirancang untuk dua role, yaitu **user** dan **admin**. User menggunakan aplikasi untuk menjelajahi katalog menu, melihat daftar stand, dan memberikan ulasan, sedangkan admin mengelola katalog menu maupun stand kantin dan memantau ulasan melalui dashboard sesuai hak aksesnya.

## Kontribusi Anggota

Tabel berikut mencatat pembagian fitur utama yang menjadi tanggung jawab anggota.

| No. | NIM | Nama Lengkap | Fitur Utama yang Ditangani |
|---:|---|---|---|
| 1 | 245150401111010 | Cantika Putri Permatasari | Modul Katalog Menu Makanan & Upload Gambar |
| 2 | 245150401111004 | Farah Aliya Rochman | Modul Pemesanan & Status Antrean |
| 3 | 245150407111012 | Achmad Hasbil Wafi Rahmawan | Modul Rating & Ulasan Makanan |
| 4 | 245150400111010 | Dimas Naufal Danusela | Modul Menu Favorit & Langganan |
| 5 | 245150400111038 | Farah Fadhilah Abhad | Modul Manajemen Stand Kantin |
| 6 | 245150407111067 | Naufal Baruna Abhinaya | Modul Saldo & Top-Up Kantin (CanteenPay) |

## Spesifikasi Project

| Komponen | Versi / konfigurasi |
|---|---|
| Bahasa | Kotlin 2.2.10 |
| UI | Jetpack Compose, Material 3 |
| Android Gradle Plugin | 9.3.0 |
| Gradle Wrapper | 9.6.0 |
| Compile SDK | Android API 37 |
| Target SDK | Android API 37 |
| Minimum SDK | Android API 24 |
| Java source/target compatibility | Java 11 |
| JVM untuk menjalankan Gradle | JDK 17 atau lebih baru |
| Compose BOM | 2026.02.01 |
| Application ID | `yk.example.pamproject` |

Versi dependency dikelola melalui `gradle/libs.versions.toml`. Koneksi ke Supabase (Auth, stand, katalog, ulasan, serta saldo CanteenPay) tersedia melalui `data/remote/supabase/`; kredensial diisi di `local.properties` atau `.env` (lihat `local.properties.example`, `.env.example`, dan `docs/supabase-setup.md`).

## Struktur Project

```text
pamproject/
├── AGENTS.md                                      # Panduan kontribusi dan aturan struktur
├── README.md                                      # Deskripsi, spesifikasi, struktur, dan cara menjalankan project
├── app/
│   ├── build.gradle.kts                           # Konfigurasi module Android app
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml                # Deklarasi aplikasi dan Activity
│       │   ├── java/yk/example/pamproject/
│       │   │   ├── MainActivity.kt                # Activity utama; entry point UI Compose
│       │   │   ├── navigation/                    # Route/NavHost aplikasi
│       │   │   ├── di/                            # AppContainer dan ViewModelProvider.Factory
│       │   │   ├── data/                          # Sumber data dan implementasi repository
│       │   │   │   ├── remote/supabase/           # Konfigurasi client dan pemilihan repository Supabase/dummy
│       │   │   │   ├── auth/                      # Data autentikasi
│       │   │   │   ├── profile/                   # Data profil
│       │   │   │   ├── catalog/                   # Data katalog/menu
│       │   │   │   ├── canteen_pay/               # Data saldo/top-up CanteenPay
│       │   │   │   ├── stands/                    # Data stand kantin
│       │   │   │   └── reviews/                   # Data rating/ulasan
│       │   │   ├── domain/                        # Model dan kontrak bisnis
│       │   │   │   ├── common/                    # Error dengan pesan aman untuk pengguna
│       │   │   │   ├── auth/{model,repository,usecase}/
│       │   │   │   ├── profile/{model,repository,usecase}/
│       │   │   │   ├── catalog/{model,repository,usecase}/
│       │   │   │   ├── canteen_pay/{model,repository,usecase}/
│       │   │   │   ├── stands/{model,repository}/
│       │   │   │   └── reviews/{model,repository,usecase}/
│       │   │   └── ui/                            # Tampilan dikelompokkan per fitur
│       │   │       ├── theme/                     # Warna, typography, dan tema Compose
│       │   │       ├── components/                # Komponen UI lintas fitur
│       │   │       ├── util/                      # Mapping error teknis ke pesan pengguna
│       │   │       ├── auth/                      # Login dan register
│       │   │       ├── profile/                   # Profil dan edit profil
│       │   │       ├── home/{user,admin}/         # Beranda dan dashboard berdasarkan role
│       │   │       ├── catalog/{list,detail,form,components}/
│       │   │       ├── canteen_pay/{balance,top_up,components}/
│       │   │       ├── stands/{list,detail,form}/
│       │   │       └── reviews/{list,detail,form}/
│       │   └── res/                               # Resource Android
│       │       ├── drawable/                      # Gambar statis dan drawable
│       │       ├── mipmap-*/                      # Ikon launcher berbagai ukuran
│       │       ├── values/                        # String, warna, tema XML
│       │       └── xml/                           # Backup/data extraction rules
│       ├── test/                                  # Unit test
│       └── androidTest/                           # Instrumented test Android
├── gradle/
│   ├── libs.versions.toml                         # Versi plugin dan dependency
│   └── wrapper/                                   # Gradle Wrapper
├── build.gradle.kts                               # Konfigurasi Gradle root
└── settings.gradle.kts                            # Daftar module project
```

Folder `data`, `domain`, dan subfolder yang belum memiliki file berisi `.gitkeep`. Saat logic mulai dibuat, repository implementation berada di `data`, kontrak repository/model berada di `domain`, sedangkan ViewModel dan state UI diletakkan dekat tampilan fitur terkait.

Arsitektur memakai MVVM + Repository. ViewModel menerima repository lewat `CanteenViewModelFactory`, mengekspos `StateFlow` immutable, dan UI mengamatinya dengan `collectAsStateWithLifecycle()`. Seleksi menu/stand disimpan sebagai argumen navigasi agar tetap ada saat proses aplikasi dimulai ulang.

Modul Manajemen Stand Kantin memakai route `StandList`, `StandDetail`, dan `StandForm`. Daftar stand dapat dilihat semua pengguna; tambah, ubah, dan hapus stand hanya tersedia untuk admin dan dijaga kembali oleh RLS Supabase.

Modul Rating & Ulasan memakai route `Reviews?menuId`, `ReviewDetail/{reviewId}?menuId`, dan `ReviewForm?menuId&reviewId`. Tombol "Lihat ulasan" di detail menu mengarah ke daftar ulasan sesuai `menu.id`, dan dari halaman tersebut user dapat menambah ulasan untuk menu itu. Setiap user hanya dapat memiliki satu ulasan per menu: setelah ulasan dibuat, tombol tulis disembunyikan dan user hanya dapat mengedit atau menghapus ulasannya sendiri. Semua role dapat melihat ulasan; menulis, mengedit, dan menghapus hanya tersedia untuk user dan dijaga di UI, navigasi, serta filter `author_id` di Supabase. Form katalog menyediakan dropdown kategori Makanan/Minuman.

Modul Saldo & Top-Up (CanteenPay) memakai route `Balance`, `TopUp`, dan `MutationDetail/{transactionId}`, serta membaca tabel `public.wallets` (kolom `user_id`, `balance`, `updated_at`) dan `public.balance_transactions` (kolom `id`, `user_id`, `amount`, `type`, `created_at`, `order_id`). Data difilter berdasarkan user yang sedang login dan tetap dijaga RLS. Top up memanggil RPC `top_up_balance` yang disediakan oleh [`sql/canteen_pay_top_up.sql`](sql/canteen_pay_top_up.sql), karena RLS menolak penulisan saldo langsung dari client. Selama kredensial Supabase belum diisi, layar memakai `DummyBalanceRepository` (termasuk simulasi top-up di memori) sebagai fallback.

## Asset

Letakkan gambar statis di `app/src/main/res/drawable/`. Resource Android tidak mendukung pengelompokan subfolder bebas di dalam `drawable`, jadi gunakan nama berawalan fitur, contohnya `catalog_sample_menu.webp` atau `profile_default_avatar.webp`.

## Menjalankan project

Buka folder project ini di Android Studio, lakukan Gradle Sync, lalu jalankan konfigurasi `app` pada perangkat Android yang terhubung. Dari terminal:

```bash
./gradlew assembleDebug
```

Unit test ViewModel dan repository:

```bash
./gradlew testDebugUnitTest
```

Untuk install, perangkat Android harus terdeteksi oleh `adb devices`, kemudian jalankan:

```bash
./gradlew installDebug
```
