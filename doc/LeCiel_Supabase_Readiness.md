# Kesiapan Integrasi Supabase (PRD v2.0)

Dokumen ini merangkum titik integrasi (*swap points*) pada modul `:core:data` agar transisi dari implementasi lokal (mobile-first) ke **Supabase + Google Sign-In** dapat dilakukan tanpa mengubah layar UI (`feature:*`).

## Peta Repository & Target Supabase

| Interface di `:core:data` | Implementasi Saat Ini | Target Supabase | DI Module (Swap Point) |
|---|---|---|---|
| `AuthRepository` | `LocalAuthRepository` (`AppDataStore`) | **Supabase Auth** (`signInWith(IDToken)` via Android Credential Manager Google Sign-In) | `AuthDataModule` |
| `CatalogRepository` | `DemoCatalogRepository` (`catalog_demo.json`) | **PostgREST** (`categories`, `products`, `product_images` — read-only publik) + **Supabase Storage** | `CatalogDataModule` |
| `HomeRepository` | `DemoHomeRepository` (`home_demo.json`) | **PostgREST** (featured categories/products) | `HomeDataModule` |
| `WishlistRepository` | `RoomWishlistRepository` (`wishlist_items`) | Guest → tetap **Room**; SignedIn → **PostgREST** (`wishlists` dengan RLS `auth.uid() = user_id`) | `WishlistDataModule` |
| `RequestRepository` | `RoomRequestRepository` (`customer_requests`) | SignedIn → **PostgREST** (`rental_requests`, `appointment_requests` dengan RLS `auth.uid() = user_id`); Guest → **Supabase Edge Function** (validasi, rate limit, anti-abuse, mengembalikan `reference_code`) | `RequestDataModule` |
| `ShowroomRepository` | `DefaultShowroomRepository` | **PostgREST** (`showrooms` dengan nomor WhatsApp resmi terverifikasi) | `ConsultationDataModule` |

## Checklist Keamanan Sebelum Integrasi Supabase
1. Simpan hanya `SUPABASE_URL` dan `SUPABASE_ANON_KEY` (mis. via `local.properties` / `BuildConfig`); **jangan pernah menanam `service_role` key** di dalam APK.
2. Aktifkan **Row Level Security (RLS)** pada tabel `profiles`, `wishlists`, `rental_requests`, dan `appointment_requests` (`auth.uid() = user_id`).
3. Jalur pengajuan **Guest** wajib melalui **Edge Function** (validasi field + rate limiting + idempotency key) tanpa membuka akses `SELECT` publik terhadap tabel request.
4. Pastikan nomor WhatsApp resmi showroom Jakarta & Surabaya telah dikonfirmasi pihak Le Ciel Design sebelum rilis.

## Status Verifikasi Mobile-First (Tahap 1–5)
- Unit test lulus (`:core:data:testDebugUnitTest`): `HomeContentParserTest`, `CatalogContentParserTest`, `CatalogFilterEngineTest`, `WishlistRepositoryTest`, `ConsultationFormatterTest`, `AuthSessionTest`, `RequestFormatterTest`, dan `PrdV2AcceptanceTest`.
- Build APK debug lulus (`:app:assembleDebug`).
