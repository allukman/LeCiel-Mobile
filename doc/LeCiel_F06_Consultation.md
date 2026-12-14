# F06 — Consultation & Showroom

## Implementasi

- Modul baru `:feature:consultation` menyediakan layar **Konsultasi Showroom** (`ConsultationRoute(productId, productName)`):
  - **F06.1 Showroom selection & F06.2 Showroom information:** pilihan **Jakarta** dan **Surabaya** menggunakan `LeCielChoiceRow` dalam `selectableGroup()` dari sumber terpusat `ShowroomRepository` (`DefaultShowroomRepository`). Nomor WhatsApp dan alamat lengkap dapat diisi terpusat di satu file setelah terverifikasi resmi oleh Le Ciel Design.
  - **F06.3 Consultation form:** input Nama lengkap (wajib), Nomor WhatsApp/email (wajib + validasi format), kartu konteks Produk referensi otomatis jika dibuka dari Product Detail, Tanggal preferensi opsional via Material 3 `DatePickerDialog` (+ notice bahwa tanggal bukan slot terkonfirmasi), dan Catatan tambahan opsional.
  - **F06.4 WhatsApp handoff:** membentuk pesan terstruktur melalui `ConsultationFormatter.buildMessage(...)` dan membuka `https://wa.me/<nomor>?text=<pesan>` bila nomor resmi showroom tersedia dan aplikasi dapat menanganinya. Bila nomor belum dikonfigurasi atau WhatsApp tidak tersedia, menampilkan dialog fallback dengan isi pesan lengkap, tombol **Salin Pesan**, dan tombol **Buka Kanal Resmi** (`https://linktr.ee/leciel.design`). Aplikasi tidak pernah menampilkan status "pesan terkirim" atau "jadwal terkonfirmasi".
- **Integrasi navigasi:** CTA konsultasi pada **Home** (F02) dan **Product Detail** (F04) kini langsung membuka `ConsultationRoute` (dengan `productId` & `productName` otomatis terbawa dari Product Detail).

## Status acceptance F06

| Fitur | Status |
|---|---|
| F06.1 Showroom selection | Tersedia (Jakarta & Surabaya) |
| F06.2 Showroom information | Tersedia (konfigurasi terpusat di `ShowroomRepository`, siap diisi nomor/alamat resmi) |
| F06.3 Consultation form | Tersedia dengan validasi field & Material 3 DatePicker |
| F06.4 WhatsApp handoff | Tersedia dengan fallback salin pesan & kanal resmi |
| F06.5–F06.7 Backend appointment / push | Out of scope MVP (P2) |

## Verifikasi

- Unit test: `:core:data:testDebugUnitTest` (`ConsultationFormatterTest` mencakup validasi field, format pesan, dan normalisasi URI WhatsApp).
- Build APK debug: `:app:assembleDebug`.
