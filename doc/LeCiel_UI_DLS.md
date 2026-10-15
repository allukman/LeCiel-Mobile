# Analisis UI dan Design Language System

Mengacu pada `LeCiel_Product_Requirements.md` versi 1.0. DLS berarti Design Language System. Arah visual ini merupakan usulan, menunggu validasi brand.

## Kebutuhan layar MVP

| Layar | Elemen UI | Interaksi dan state penting |
|---|---|---|
| Splash / entry | Logo resmi, background theme | Inisialisasi lalu masuk tanpa login |
| Home | Banner campaign, section koleksi, produk unggulan, search, CTA konsultasi | Loading, empty, error/retry; navigasi berdasarkan ID |
| Collections | Collection cards | Buka daftar produk koleksi; empty/error |
| Product list / search | Search field, filter chips, pemilih sort, grid produk | Query, reset filter, no results, loading/error |
| Product detail | Galeri, indikator foto, nama, koleksi, deskripsi, atribut opsional, favorite, CTA konsultasi | Foto gagal, produk tidak ditemukan, favorite sinkron |
| Wishlist | Grid produk tersimpan, favorite toggle, pesan offline | Empty state; persistensi lokal; metadata/foto offline bergantung cache |
| Showroom selection | Pilihan Jakarta/Surabaya, alamat dan kontak resmi | Satu pilihan aktif; jangan mengarang alamat atau nomor |
| Consultation form | Nama, kontak, referensi produk, tanggal preferensi opsional, catatan, CTA WhatsApp | Validasi field, pilih tanggal, keyboard, fallback WhatsApp |
| Info | About, kanal resmi, showroom/contact | Buka tautan eksternal dan tangani aplikasi tujuan tidak tersedia |

Navigasi utama: Home, Collections, Wishlist, Info. Gunakan `AppTopBar` dan `AppBottomBar` yang telah tersedia; route dan ikon lengkap disusun saat fitur diimplementasikan. Search, detail, dan konsultasi adalah layar turunan. Full-screen image viewer opsional MVP.

## Fondasi visual di common

- `LeCielDesignTheme`: color scheme terang/gelap, Material typography, shapes. Dynamic color tetap opt-in agar arah brand konsisten.
- Warna: ivory untuk background, cream untuk surface variant, champagne gelap untuk primary yang terbaca, charcoal untuk teks. Gold dekoratif jangan dipakai sebagai teks kecil di atas ivory.
- Tipografi: serif sistem untuk headline editorial; Poppins lokal untuk body, label, dan form. API `AppTheme.typography` lama tetap kompatibel.
- `LeCielSpacing`: 4, 8, 16, 24, 32, 48 dp; padding layar 24 dp; target sentuh minimal 48 dp.
- `LeCielShapes`: radius 4–24 dp. Foto menjadi fokus; gunakan dekorasi dan elevasi secukupnya.

## Komponen reusable yang dibuat

| Komponen | Penggunaan |
|---|---|
| LeCielButton | Primary, secondary, text; enabled, disabled, loading |
| LeCielTextField | Form satu/multibaris, helper/error, keyboard configuration |
| LeCielSearchField | Pencarian dengan tombol hapus |
| LeCielFilterChip | Filter koleksi/kategori |
| LeCielChoiceRow | Pilihan showroom atau sort; parent menggunakan selectableGroup |
| LeCielProductImage | Foto crop, loading, fallback tanpa foto |
| LeCielProductCard | Nama, koleksi, foto, aksi detail dan favorite terpisah |
| LeCielFavoriteButton | Toggle aksesibel dengan label tambah/hapus |
| LeCielCollectionCard | Entry koleksi |
| LeCielSectionHeader | Judul bagian dan action opsional |
| LeCielCampaignBanner | Campaign dengan CTA dan gambar opsional |
| LeCielLoadingState | Indikator muat dan label |
| LeCielMessageState | Empty, no results, error/retry |
| LeCielNotice | Informasi offline atau batasan konsultasi |

Semua komponen menerima data dan callback. Common tidak menangani repository, navigasi, validasi bisnis, Room, atau WhatsApp intent. String default Indonesia dapat dioverride dari feature/resource saat lokalisasi diterapkan.

## Preview

File terpisah: `core/common/src/main/java/com/leciel/design/core/common/ui/preview/LeCielDlsPreview.kt`.
Buka melalui Android Studio Design/Split. Tersedia showcase light/dark, katalog, form konsultasi, font besar 1.5x, loading/empty/error/offline. Gunakan Interactive Preview untuk mencoba query, pilihan showroom, filter, dan favorite. Data preview adalah contoh; tidak menggunakan gambar/nomor/alamat yang diklaim resmi.

## Tanggung jawab implementasi layar berikutnya

- Hubungkan empat tujuan navigasi utama dengan state pilihan yang benar.
- Galeri memakai pager; viewer/zoom opsional. Date picker dan sort sheet memakai Material 3 pada feature masing-masing.
- Validasi nama/kontak, tanggal preferensi, pembuatan pesan dan fallback WhatsApp berada di feature konsultasi. Jangan tampilkan status pesan terkirim atau jadwal terkonfirmasi hanya karena intent dibuka.
- Wishlist menyimpan ID di Room; perubahan favorit harus sinkron antar layar. Simpan/cache metadata jika detail produk harus dapat dibaca offline.
- Gunakan LazyColumn/LazyVerticalGrid untuk list nyata, hindari nested scroll tanpa batas, serta beri key ID stabil.
- Uji TalkBack, kontras, font besar, landscape, keyboard/IME, dan error jaringan pada layar yang sudah terintegrasi. Preview hanya membantu pemeriksaan visual, bukan pengujian perangkat.
- Login, profil akun, appointment history, admin, dan checkout tidak dibuat untuk MVP ini.
