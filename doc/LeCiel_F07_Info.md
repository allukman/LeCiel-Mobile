# F07 — Profile / Information

## Implementasi

- Layar **Info** (`InfoLandingRoute` pada `:feature:info`, tab ke-4 pada `AppBottomBar`) menyediakan:
  - **F07.1 About brand:** kartu hero editorial Le Ciel Design (menggunakan aset terpusat `dikala_3.jpg` via `leCielAssetUri`) dan deskripsi brand.
  - **Showroom & Konsultasi:** menampilkan informasi showroom Jakarta & Surabaya dari sumber terpusat `ShowroomRepository` beserta tombol CTA `"Ajukan Konsultasi Showroom"` yang langsung membuka `ConsultationRoute` (F06).
  - **F07.2 Official links:** tautan langsung ke kanal publik resmi Le Ciel Design:
    - Instagram (`https://www.instagram.com/leciel.design/`)
    - Website (`https://lecieldesign.com/`)
    - Linktree & Kontak (`https://linktr.ee/leciel.design`)
    Dilengkapi penanganan `ActivityNotFoundException` dengan `Toast` jika tidak ada aplikasi yang dapat membuka tautan.
  - **F07.3 Settings / Privacy info (P1):** ringkasan privasi Guest Mode (wishlist tersimpan lokal di perangkat) dan versi aplikasi (`versionName`).
  - **F07.4 Account profile (P2):** out of scope MVP.

## Status acceptance F07

| Fitur | Status |
|---|---|
| F07.1 About brand | Tersedia |
| F07.2 Official links | Tersedia (Instagram, Website, Linktree) dengan fallback error |
| F07.3 Settings / Privacy info | Tersedia (info privasi & versi aplikasi) |
| F07.4 Account profile | Out of scope MVP (P2) |

## Verifikasi

- Unit test: `:core:data:testDebugUnitTest`.
- Build APK debug: `:app:assembleDebug`.
