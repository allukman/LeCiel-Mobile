# F02 — Home editorial bridal

## Implementasi tahap awal

Home template diganti dengan halaman editorial: brand header, quick search entry, hero campaign, koleksi horizontal, produk unggulan dua kolom, dan CTA konsultasi. UI memakai DLS common dan warna theme; preview disimpan terpisah di `feature/home/src/main/java/com/leciel/design/feature/home/preview/HomePreview.kt`.

HomeRoute mengambil HomeViewModel melalui Hilt dan mengumpulkan StateFlow dengan lifecycle. HomeViewModel memuat data sekali saat dibuat dan menangani retry/muat ulang; permintaan yang tumpang tindih diabaikan. Refresh mempertahankan konten sebelumnya, termasuk saat gagal. Semua item lazy memakai stable key dan content type.

AppNavHost menggunakan Column dengan ruang terpisah untuk konten dan bottom bar sehingga bagian bawah Home tidak tertutup bottom navigation.

## Sumber konten

`HomeRepository` dipasangkan melalui Hilt ke `DemoHomeRepository`. Data demo dibaca dari `core/data/src/main/assets/home_demo.json` pada IO dispatcher. JSON dipetakan menjadi model Home, tidak dipakai langsung oleh UI. Produk/koleksi tanpa ID dibuang, ID duplikat disatukan; nama yang tidak tersedia tetap null dan memiliki fallback UI. Relasi koleksi produk yang tidak valid menjadi null. Banner dengan tujuan koleksi tidak valid tidak ditampilkan.

Seluruh nama koleksi/produk merupakan contoh dan diberi label di halaman Home. Tiga gambar konsep AI dari onboarding digunakan kembali sebagai ilustrasi demo, bukan katalog atau campaign resmi. Aset lokal di `feature/home/src/main/res/drawable-nodpi/`; provenance gambar mengacu pada `LeCiel_Onboarding_Editorial.md`. Tidak ada harga, stok, alamat atau nomor kontak yang dikarang.

Binding demo masih dipakai pada semua build. Penggantian dengan sumber katalog resmi dan izin aset wajib dilakukan sebelum publikasi.

## Status acceptance F02

| Fitur | Status |
|---|---|
| F02.1 Hero banner | Tampilan dan pembacaan banner demo tersedia; campaign resmi belum tersedia |
| F02.2 Featured collections | Daftar pilihan tersedia; katalog F03 belum terhubung |
| F02.3 Featured products | Grid tersedia; detail F04 dan wishlist F05 belum terhubung |
| F02.4 Quick search | Entry tersedia; pencarian F03 belum terhubung |
| F02.5 Contact CTA | CTA tersedia; form/WhatsApp F06 belum terhubung |

Untuk tahap ini, klik fitur tujuan menampilkan dialog yang menjelaskan bahwa fitur tersebut belum tersedia. Klik produk/koleksi membawa nama pilihan ke dialog; ini bukan navigasi menuju layar detail/katalog. Favorite tidak berubah menjadi tersimpan. CTA konsultasi tidak membuka nomor yang belum terverifikasi. Saat F03–F06 siap, ganti dialog tersebut dengan navigasi berbasis ID; jangan menganggap acceptance end-to-end sudah terpenuhi.

## States dan verifikasi

Tersedia initial loading, error/retry, empty Home, koleksi kosong, produk kosong, gambar fallback, refresh loading, dan refresh error dengan konten tetap terlihat. Preview mencakup light/dark, font 1.5x, loading, empty, error, dan refresh error.

Pengujian parser mencakup malformed JSON, identitas tidak valid/duplikat, field hilang, relasi banner invalid, konten kosong, serta konsistensi fixture lokal. Jalankan `:core:data:testDebugUnitTest` dan `:app:assembleDebug`.

Pengujian visual/interaksi pada emulator belum dijalankan; periksa scrolling sampai CTA, dialog fitur tujuan, muat ulang, rotasi, dan font besar setelah target emulator tersedia.
