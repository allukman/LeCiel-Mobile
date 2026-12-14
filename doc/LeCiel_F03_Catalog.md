# F03 — Collections & Product Catalog

## Implementasi

- Modul baru `:feature:catalog` menyediakan dua layar utama:
  - **Collections** (`CollectionsLandingRoute`, tab **Koleksi** pada `AppBottomBar`): menampilkan daftar koleksi beserta deskripsi singkat, jumlah produk per koleksi, tombol cepat pencarian, dan tombol **Lihat semua produk**.
  - **Product Catalog / Search** (`ProductCatalogRoute(collectionId, initialSearchFocus)`): menampilkan kolom pencarian (`LeCielSearchField`), filter chips koleksi (`LeCielFilterChip`), pemilih urutan via Material 3 `ModalBottomSheet` (`LeCielChoiceRow` dalam `selectableGroup`), dan grid produk dua kolom (`LeCielProductCard`).
- Integrasi navigasi dari Home (F02):
  - Quick Search di Home membuka `ProductCatalogRoute(initialSearchFocus = true)`.
  - Hero banner dan kartu koleksi di Home membuka `ProductCatalogRoute(collectionId = ...)`.
  - "Lihat semua" pada section Koleksi di Home berpindah ke tab `CollectionsLandingRoute`.
  - "Lihat semua" pada section Produk di Home membuka `ProductCatalogRoute()`.
- Preview terpisah tersedia di `feature/catalog/src/main/java/com/leciel/design/feature/catalog/preview/CatalogPreview.kt`.

## Sumber konten & logika filter/sort

- `CatalogRepository` diikat melalui Hilt (`CatalogDataModule`) ke `DemoCatalogRepository` yang membaca `core/data/src/main/assets/catalog_demo.json` pada `Dispatchers.IO`.
- `CatalogContentParser` membuang koleksi/produk tanpa ID, menyatukan ID duplikat, menjadikan relasi `collectionId` tidak valid sebagai `null`, serta membersihkan `tags`/`createdAt` kosong.
- `CatalogFilterEngine` menangani pencarian lintas nama produk, deskripsi, tag, dan nama koleksi (case-insensitive), filter berdasarkan `collectionId`, serta pengurutan **Nama A–Z**, **Nama Z–A**, dan **Terbaru** (opsi **Terbaru** hanya muncul jika minimal satu produk memiliki tanggal `createdAt`).
- Seluruh nama koleksi dan produk diberi label **Contoh** dan notice demo ditampilkan di layar; tidak ada harga, stok, alamat, atau nomor kontak yang dikarang.

## Status acceptance F03

| Fitur | Status |
|---|---|
| F03.1 Collection list | Tersedia pada tab Koleksi dengan data demo |
| F03.2 Product grid | Grid 2 kolom tersedia; klik produk masih menampilkan dialog placeholder F04 |
| F03.3 Search | Pencarian real-time berdasarkan nama, deskripsi, tag, dan koleksi tersedia |
| F03.4 Filter | Filter koleksi via horizontal filter chips + reset filter tersedia |
| F03.5 Sort | Urutkan Nama A–Z, Nama Z–A, dan Terbaru (saat tanggal tersedia) via bottom sheet |
| F03.6 Pagination | Belum diimplementasikan (P1) |
| F03.7 Availability | Belum diimplementasikan (P2) |

Klik produk dan tombol favorit pada grid katalog menampilkan dialog bahwa F04 (Detail Produk) dan F05 (Wishlist) belum tersedia.

## Verifikasi

- Unit test: `:core:data:testDebugUnitTest` (`CatalogContentParserTest`, `CatalogFilterEngineTest`, dan `HomeContentParserTest`).
- Build APK debug: `:app:assembleDebug`.
- Pengujian visual/interaksi pada perangkat atau emulator perlu dilakukan secara manual (scrolling, filter chips, sort bottom sheet, pencarian tanpa hasil + reset filter, rotasi, font 1.5x, dan navigasi balik dari Home → Catalog).
