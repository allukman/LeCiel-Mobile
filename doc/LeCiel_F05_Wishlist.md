# F05 — Wishlist

## Implementasi

- **F05.3 Offline persistence (Room):**
  - `WishlistEntity` (`tableName = "wishlist_items"`, `@PrimaryKey val productId: String`, `val createdAt: Long`) menjamin tidak ada duplikasi ID favorit.
  - `WishlistDao` (`observeProductIds()`, `exists()`, `insert(IGNORE)`, `deleteByProductId()`).
  - `LeCielDatabase` (`leciel_design.db`, version 1, `exportSchema = true`) disediakan melalui Hilt (`WishlistDatabaseModule` & `WishlistDataModule`).
  - `WishlistRepository` / `RoomWishlistRepository` menangani `observeFavoriteIds()`, `observeOrderedFavoriteIds()`, `toggle(productId)`, dan `remove(productId)` pada `Dispatchers.IO`.
- **F05.2 Wishlist screen & F05.4 Empty state:**
  - Tab **Wishlist** (`WishlistLandingRoute`) ditambahkan pada `AppBottomBar` sehingga 4 tab utama MVP (`Home`, `Koleksi`, `Wishlist`, `Info`) kini lengkap.
  - `WishlistScreen` & `WishlistViewModel` menggabungkan `observeOrderedFavoriteIds()` dengan katalog secara reaktif, menampilkan grid 2 kolom produk favorit (urutan terbaru disimpan di atas), notice penyimpanan lokal offline, serta empty state dengan CTA `"Jelajahi Koleksi"`.
- **F05.1 Add/remove sinkron antar layar:**
  - `HomeViewModel` (F02), `ProductCatalogViewModel` (F03), dan `ProductDetailViewModel` (F04) semuanya mengobservasi `WishlistRepository.observeFavoriteIds()`.
  - Menekan ikon hati di Home, Product Catalog, Product Detail, Related Products, maupun Wishlist langsung menyimpan/menghapus di Room dan memperbarui status favorit secara real-time di seluruh layar.

## Status acceptance F05

| Fitur | Status |
|---|---|
| F05.1 Add/remove | Tersedia & sinkron antar Home, Catalog, Detail, dan Wishlist |
| F05.2 Wishlist screen | Tersedia pada tab Wishlist dengan grid 2 kolom |
| F05.3 Offline persistence | Tersedia dengan Room Database (`leciel_design.db`) |
| F05.4 Empty state | Tersedia dengan arahan & CTA ke Koleksi |
| F05.5 Account sync | Out of scope MVP (P2) |

## Verifikasi

- Unit test: `:core:data:testDebugUnitTest` (`WishlistRepositoryTest`, `CatalogContentParserTest`, `CatalogFilterEngineTest`, `HomeContentParserTest`).
- Build APK debug: `:app:assembleDebug`.
- Verifikasi manual perangkat: simpan produk dari Home/Catalog/Detail → cek tab Wishlist → tutup paksa & buka ulang aplikasi → pastikan wishlist tetap ada → hapus dari Wishlist dan cek ikon hati pada Home/Catalog/Detail langsung tidak aktif.
