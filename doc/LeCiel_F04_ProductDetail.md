# F04 — Product Detail

## Implementasi

- Layar **Product Detail** (`ProductDetailRoute(productId)` pada `:feature:catalog`) menampilkan detail produk berdasarkan `productId` dari `CatalogRepository.loadProductDetail(productId)`.
- **F04.1 Product information:** menampilkan nama koleksi (dapat diklik untuk membuka katalog koleksi tersebut), nama produk, notice data demo, deskripsi, tag produk, dan section atribut opsional (hanya dirender jika tersedia dari data resmi; tidak mengarang harga, stok, bahan, atau dimensi).
- **F04.2 Image gallery:** galeri foto menggunakan `HorizontalPager` dengan indikator nomor foto (`1 / N`) dan dot indicator, fallback saat foto tidak tersedia, serta **Full-screen Image Viewer** opsional (ketuk foto untuk membuka layar penuh dengan pinch-to-zoom dan tombol reset zoom).
- **F04.3 Favorite action & F04.4 Consultation CTA:** tersedia pada bottom action bar (`LeCielFavoriteButton` + `LeCielButton` `"Konsultasi Produk Ini"`). Keduanya menampilkan dialog placeholder yang membawa nama produk hingga F05 (Wishlist Room) dan F06 (Consultation & Showroom) diimplementasikan.
- **F04.5 Related products (P1):** menampilkan `LazyRow` produk serupa dari koleksi yang sama (mengecualikan produk aktif); klik produk serupa membuka `ProductDetailRoute(productId)` terkait.
- **Integrasi navigasi:** klik produk dari Home (F02) dan Product Catalog (F03) kini langsung membuka `ProductDetailRoute(productId)`.
- **States:** initial loading, error/retry, produk tidak ditemukan (`notFound` dengan aksi kembali), serta preview di `feature/catalog/src/main/java/com/leciel/design/feature/catalog/preview/CatalogPreview.kt`.

## Status acceptance F04

| Fitur | Status |
|---|---|
| F04.1 Product information | Tersedia dengan data demo; atribut opsional didukung tanpa mengarang fakta |
| F04.2 Image gallery | `HorizontalPager` + indikator + full-screen zoom viewer tersedia |
| F04.3 Favorite action | Tombol tersedia; penyimpanan Room menunggu F05 |
| F04.4 Consultation action | CTA tersedia; form & handoff WhatsApp menunggu F06 |
| F04.5 Related products | Tersedia berdasarkan koleksi yang sama |

## Verifikasi

- Unit test: `:core:data:testDebugUnitTest` (termasuk parsing `galleryImageKeys`, `attributes`, dan `CatalogFilterEngine.resolveProductDetail` untuk produk ditemukan, produk serupa, dan produk tidak ditemukan).
- Build APK debug: `:app:assembleDebug`.
- Pengujian perangkat/emulator yang disarankan: swipe galeri, buka/zoom/tutup full-screen viewer, klik nama koleksi, klik produk serupa, rotasi layar, font 1.5x, dan tombol kembali ke Home/Catalog.
