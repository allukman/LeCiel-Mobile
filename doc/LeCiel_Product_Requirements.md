# Le Ciel Design — Android Application

> **Dokumen:** Product Summary, Product Knowledge & Feature Breakdown  
> **Platform:** Android (Kotlin + Jetpack Compose)  
> **Konteks:** Proyek Kerja Praktek (KP)  
> **Status:** Draft perencanaan — memerlukan validasi dengan pihak Le Ciel Design  
> **Versi:** 1.0 | 9 Oktober 2026

---

## 1. Executive Summary

**Le Ciel Design Android App** adalah rancangan aplikasi mobile untuk membantu pelanggan menjelajahi koleksi bridal accessories dan jewelry, menemukan produk yang diminati, menyimpan wishlist, serta menghubungi tim Le Ciel atau mengajukan konsultasi di showroom.

Aplikasi direncanakan sebagai kanal **customer-facing (B2C)** yang melengkapi Instagram, website, dan WhatsApp; **bukan** pengganti ketiga kanal tersebut. Scope utama Kerja Praktek adalah membangun **MVP katalog digital dan konsultasi pelanggan** menggunakan Kotlin dan Jetpack Compose.

### Objectives

1. Menyediakan katalog produk mobile yang terstruktur menurut koleksi.
2. Memudahkan eksplorasi produk melalui pencarian, filter, detail, dan galeri gambar.
3. Menyediakan wishlist yang dapat digunakan tanpa login.
4. Mempermudah pelanggan menghubungi Le Ciel terkait produk atau konsultasi showroom.
5. Menghasilkan aplikasi yang dapat diuji dan didokumentasikan sebagai implementasi Kerja Praktek.

### Target Users

| Pengguna | Kebutuhan |
|---|---|
| Calon pelanggan / bride-to-be | Melihat aksesori bridal, menyimpan referensi, konsultasi |
| Pelanggan produk jewelry | Menelusuri koleksi dan menghubungi brand |
| Tim Le Ciel (fase lanjutan) | Mengelola katalog dan permintaan appointment |

### Value Proposition

**Explore collections → discover products → save favorites → consult / request appointment**, dalam satu pengalaman mobile.

---

## 2. Product Knowledge: Le Ciel Design

### 2.1 Brand Overview

Le Ciel Design dikenal melalui kanal publiknya sebagai brand aksesori bridal dan jewelry dengan fokus pada produk untuk pernikahan dan acara spesial, termasuk aksesori custom. Kanal yang relevan meliputi:

- Instagram: https://www.instagram.com/leciel.design/
- Website: https://lecieldesign.com/
- Linktree: https://linktr.ee/leciel.design

**Catatan validasi:** Ringkasan ini didasarkan pada informasi publik yang telah dibahas, bukan wawancara, katalog internal, atau akses terhadap data operasional Le Ciel. Nama koleksi, alamat showroom, gambar, stok, harga, dan prosedur appointment harus dikonfirmasi sebelum publikasi aplikasi.

### 2.2 Koleksi yang Dapat Dijadikan Struktur Awal

- LeCiel Design
- Jalika by LeCiel
- Oriental by LeCiel
- Ready to Buy
- LeCiel Collection

Daftar di atas adalah **referensi kategori awal dari kanal publik**. Struktur kategori final mengikuti persetujuan pemilik brand dan data katalog resmi.

### 2.3 Kanal dan Customer Journey

```text
Instagram / Website / Referral
            |
            v
     Interested Customer
            |
            v
   Browse Collections / Products
            |
            v
     View Product Details
            |
      +-----+------+
      |            |
      v            v
   Wishlist     Consultation
                   |
                   v
           WhatsApp / Showroom
```

### 2.4 Peluang Perbaikan yang Diusulkan

Informasi koleksi, promosi, dan kontak pelanggan tersebar di berbagai kanal publik. Aplikasi mobile **berpotensi** menghadirkan pengalaman eksplorasi yang lebih terstruktur dan alur konsultasi yang lebih singkat.

Ini adalah **hipotesis kebutuhan**, bukan temuan bahwa proses Le Ciel bermasalah. Validasi melalui observasi/wawancara diperlukan untuk menjadi rumusan masalah final KP.

---

## 3. Product Scope

### 3.1 MVP — Wajib untuk Kerja Praktek

- Guest browsing tanpa autentikasi.
- Home dengan banner, koleksi, dan produk unggulan.
- Daftar koleksi dan katalog produk.
- Product search, filter sederhana, dan sorting.
- Product detail dengan galeri foto.
- Wishlist offline dengan Room.
- Informasi showroom Jakarta/Surabaya (kontak dan alamat hanya dari sumber resmi terverifikasi).
- Form konsultasi yang menghasilkan pesan WhatsApp terstruktur.
- About, contact, dan tautan ke kanal resmi.
- Loading, empty, dan error state; pengujian fungsional.

### 3.2 Phase 2 — Opsional

- Onboarding, login/register, profil pengguna.
- Sinkronisasi wishlist antarperangkat.
- Appointment terintegrasi backend beserta status/riwayat.
- Manajemen slot/jadwal showroom oleh admin.
- Push notification untuk konfirmasi dan pengingat.
- CMS/admin dashboard untuk produk, koleksi, dan banner.
- Product availability jika data stok resmi tersedia.

### 3.3 Out of Scope untuk MVP

- Checkout, pembayaran, pengiriman, dan refund.
- Live stock tanpa integrasi sistem resmi.
- Custom order production tracking.
- Replikasi fitur Instagram atau otomatis mengambil seluruh konten Instagram.
- Pemesanan appointment otomatis dengan klaim slot terkonfirmasi.

---

## 4. Feature Breakdown Detail

**Prioritas:** P0 = MVP wajib; P1 = enhancement; P2 = future.

### F01 — Splash & Entry

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F01.1 | Splash screen | Logo Le Ciel dan inisialisasi aplikasi | P0 |
| F01.2 | Guest mode | Masuk ke katalog tanpa login | P0 |
| F01.3 | Onboarding | Pengenalan brand dan aplikasi | P1 |
| F01.4 | Authentication | Login/register berbasis email/Google | P2 |

### F02 — Home

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F02.1 | Hero banner | Materi campaign yang disediakan brand | P0 |
| F02.2 | Featured collections | Koleksi pilihan dengan tautan detail | P0 |
| F02.3 | Featured products | Produk pilihan/unggulan | P0 |
| F02.4 | Quick search | Entry point ke pencarian katalog | P0 |
| F02.5 | Contact CTA | Tombol konsultasi/WhatsApp | P0 |

### F03 — Collections & Product Catalog

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F03.1 | Collection list | Menampilkan koleksi berdasarkan data resmi | P0 |
| F03.2 | Product grid | Thumbnail, nama, dan informasi ringkas | P0 |
| F03.3 | Search | Cari produk menurut nama/kata kunci | P0 |
| F03.4 | Filter | Berdasarkan koleksi/kategori | P0 |
| F03.5 | Sort | Urutan nama atau terbaru jika tanggal tersedia | P0 |
| F03.6 | Pagination | Muat data bertahap untuk katalog besar | P1 |
| F03.7 | Availability | Ketersediaan berdasarkan data brand | P2 |

### F04 — Product Detail

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F04.1 | Product information | Nama, koleksi, deskripsi, atribut tersedia | P0 |
| F04.2 | Image gallery | Beberapa foto dan zoom/viewer opsional | P0 |
| F04.3 | Favorite action | Tambah/hapus wishlist | P0 |
| F04.4 | Consultation action | Pesan WhatsApp dengan referensi produk | P0 |
| F04.5 | Related products | Rekomendasi produk sejenis | P1 |

### F05 — Wishlist

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F05.1 | Add/remove | Simpan/hapus produk favorit | P0 |
| F05.2 | Wishlist screen | Lihat daftar produk yang disukai | P0 |
| F05.3 | Offline persistence | Simpan ID produk menggunakan Room | P0 |
| F05.4 | Empty state | Tampilkan arahan jika wishlist kosong | P0 |
| F05.5 | Account sync | Sinkronisasi wishlist ke cloud | P2 |

### F06 — Consultation & Showroom

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F06.1 | Showroom selection | Pilih Jakarta atau Surabaya | P0 |
| F06.2 | Showroom information | Lokasi dan kontak yang terverifikasi | P0 |
| F06.3 | Consultation form | Nama, kontak, produk, tanggal preferensi, catatan | P0 |
| F06.4 | WhatsApp handoff | Buka WhatsApp dengan teks terisi otomatis | P0 |
| F06.5 | Appointment history | Status permintaan tersimpan di backend | P2 |
| F06.6 | Schedule management | Admin menentukan slot dan konfirmasi | P2 |
| F06.7 | Push notifications | Pengingat/konfirmasi appointment | P2 |

**Definisi MVP:** Pengguna mengisi tanggal **preferensi**, lalu aplikasi membuka WhatsApp untuk melanjutkan komunikasi. Tanggal tersebut **bukan slot yang telah dikonfirmasi**; pengiriman WhatsApp dan konfirmasi ditangani oleh pengguna dan tim showroom.

### F07 — Profile / Information

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F07.1 | About brand | Deskripsi brand dan informasi publik | P0 |
| F07.2 | Official links | Instagram, website, dan kanal kontak | P0 |
| F07.3 | Settings | Pengaturan informasi/privasi sederhana | P1 |
| F07.4 | Account profile | Data akun pengguna login | P2 |

### F08 — Admin / Content Management (Phase 2)

| ID | Fitur | Deskripsi | Prioritas |
|---|---|---|---|
| F08.1 | Manage products | CRUD produk dan galeri | P2 |
| F08.2 | Manage collections | CRUD koleksi | P2 |
| F08.3 | Manage banners | Atur banner Home | P2 |
| F08.4 | Manage appointments | Lihat dan perbarui status konsultasi | P2 |

---

## 5. Screen List & Navigation

### Main Navigation

1. **Home**
2. **Collections**
3. **Wishlist**
4. **Profile / Info**

### Additional Screens

- Search
- Product List by Collection
- Product Detail
- Full-screen Image Viewer (opsional MVP)
- Showroom Selection
- Consultation Form
- About / Contact

```text
Splash
  └── Main
      ├── Home
      │   ├── Collection Detail → Product List → Product Detail
      │   └── Search → Search Result → Product Detail
      ├── Collections → Product List → Product Detail
      ├── Wishlist → Product Detail
      └── Profile / Info → About / Contact

Product Detail → Consultation Form → WhatsApp
Home → Showroom Selection → Consultation Form → WhatsApp
```

---

## 6. Key User Flows & Acceptance Criteria

### Flow A — Explore Catalog

1. Customer membuka Home tanpa login.
2. Customer memilih koleksi.
3. Aplikasi menampilkan produk dalam koleksi tersebut.
4. Customer dapat membuka detail dan melihat galeri.

**Acceptance criteria:** Produk berasal dari data katalog yang tersedia; loading, data kosong, dan gagal memuat mempunyai state yang jelas; membuka produk membawa `productId` yang tepat.

### Flow B — Save Wishlist

1. Customer membuka detail produk.
2. Customer menekan ikon favorit.
3. Produk muncul pada Wishlist.
4. Wishlist tetap tersimpan setelah aplikasi ditutup dan dibuka kembali.

**Acceptance criteria:** Tidak ada ID favorit duplikat, status favorite sinkron antar layar, penghapusan langsung tercermin pada UI.

### Flow C — Consultation via WhatsApp

1. Customer memilih produk atau menu konsultasi.
2. Customer memilih showroom dan mengisi form.
3. Aplikasi memvalidasi isian wajib.
4. Aplikasi membentuk pesan berisi identitas dasar, produk, lokasi, dan tanggal preferensi.
5. Aplikasi membuka WhatsApp menggunakan nomor resmi showroom.

**Acceptance criteria:** Nomor kontak disediakan brand, produk referensi sesuai, tanggal tidak diklaim sudah dipesan, ada fallback jika WhatsApp tidak tersedia, dan aplikasi tidak menampilkan status sukses sebelum pesan benar-benar dikirim.

---

## 7. Product Data & Entities

| Entity | Field minimum | Keterangan |
|---|---|---|
| `Collection` | id, name, description, imageUrl | Kategori/koleksi produk |
| `Product` | id, collectionId, name, description, imageUrls, tags | Konten katalog utama |
| `WishlistItem` | productId, createdAt | Disimpan lokal di Room |
| `Showroom` | id, city, address, whatsappNumber | Data kontak showroom resmi |
| `ConsultationDraft` | customerName, contact, showroomId, productId?, preferredDate?, notes | Form lokal sebelum WhatsApp |
| `AppointmentRequest` | id, customerId?, showroomId, preferredDate, status | **Phase 2**, hanya jika backend booking tersedia |

**Perhatian:** Harga, stok, bahan, dimensi, dan status custom-made **jangan diisi sebagai fakta tanpa data resmi**. Gunakan field opsional jika relevan dan telah disediakan brand.

---

## 8. Technical Architecture

### Recommended Stack

| Area | Technology |
|---|---|
| Programming language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| State | ViewModel + StateFlow |
| DI | Hilt |
| Navigation | Navigation Compose |
| Network | Retrofit + OkHttp |
| JSON | Kotlinx Serialization |
| Local DB | Room |
| Settings | DataStore |
| Image loading | Coil |
| Async | Coroutines + Flow |
| Backend | Supabase / existing REST API (pilih berdasarkan akses data) |
| Unit testing | JUnit + MockK |
| UI testing | Compose UI Test |

---

## 9. Design Guidelines

- **Visual direction:** minimalist luxury / editorial bridal.
- **Proposed palette:** ivory, cream, champagne-gold, charcoal, white.
- **Typography:** editorial-style headline dipadukan dengan body font yang mudah dibaca.
- **Components:** large product photography, cards minim dekorasi, tombol CTA jelas.
- **Accessibility:** content descriptions, contrast memadai, touch target nyaman.
- **App states:** skeleton/loading, empty, error, retry, offline wishlist.

Palet dan tipografi adalah **usulan**, belum merupakan brand guideline resmi Le Ciel Design.

---

## 10. Delivery Plan (6 Weeks)

| Week | Fokus | Deliverables |
|---|---|---|
| 1 | Discovery & Design | Wawancara, kebutuhan, user flow, wireframe, skema data |
| 2 | Foundation | Compose theme, Hilt, navigation, data layer, backend dummy/real |
| 3 | Catalog | Home, collections, listing, search, product detail |
| 4 | Engagement | Wishlist Room, showroom, form konsultasi, WhatsApp intent |
| 5 | Quality | Unit test, black-box test, UI refinement, error handling |
| 6 | KP Documentation | Screenshot, evaluasi, laporan KP, demo aplikasi |

### Definition of Done (MVP)

- [ ] Android app dapat dipasang dan dijalankan di perangkat/emulator.
- [ ] Pengunjung dapat browse katalog tanpa login.
- [ ] Home, collections, search, dan product detail berfungsi.
- [ ] Wishlist tersimpan secara lokal dan tetap ada setelah restart.
- [ ] Kontak/showroom menggunakan data terverifikasi.
- [ ] Form konsultasi menghasilkan WhatsApp intent yang sesuai.
- [ ] Loading/empty/error state tersedia.
- [ ] Pengujian utama terdokumentasi.
- [ ] Screenshot, arsitektur, diagram, dan hasil implementasi tersedia untuk laporan KP.

---

## 11. Kerja Praktek (KP) Documentation

### Usulan Judul

**Perancangan dan Implementasi Aplikasi Mobile Katalog Produk dan Konsultasi Pelanggan Le Ciel Design Menggunakan Kotlin dan Jetpack Compose**

### Latar Belakang (Ringkasan)

Le Ciel Design memanfaatkan kanal digital untuk memperkenalkan koleksi dan berkomunikasi dengan pelanggan. Aplikasi mobile berpotensi melengkapi kanal tersebut dengan pengalaman katalog yang terstruktur, wishlist lokal, serta akses konsultasi yang terintegrasi. Kebutuhan riil dan efektivitas solusi harus dikonfirmasi lewat observasi dan wawancara.

### Rumusan Masalah (Draft)

1. Bagaimana merancang aplikasi Android yang menyajikan katalog produk Le Ciel Design secara terstruktur?
2. Bagaimana mengimplementasikan pencarian, filter, detail produk, dan wishlist offline?
3. Bagaimana memfasilitasi permintaan konsultasi pelanggan melalui aplikasi Android dan WhatsApp?
4. Bagaimana mengevaluasi kesesuaian fungsi aplikasi melalui pengujian?

### Artefak Laporan

- **BAB I:** Pendahuluan, latar belakang, rumusan masalah, tujuan, batasan.
- **BAB II:** Profil usaha, kegiatan, dan alur bisnis (hasil wawancara resmi).
- **BAB III:** Metode, analisis kebutuhan, use case, activity diagram, rancangan data/arsitektur, UI design.
- **BAB IV:** Screenshot implementasi, uraian fitur, hasil unit/black-box testing.
- **BAB V:** Kesimpulan, keterbatasan, dan saran pengembangan.

Pola ini mengikuti kerangka umum laporan KP referensi yang memuat analisis masalah, perancangan sistem, implementasi, pengujian, dan evaluasi; isinya harus berdasarkan pekerjaan yang benar-benar dilakukan pada proyek Le Ciel.

---

## 12. Open Questions / Validation Checklist

Sebelum finalisasi requirement, konfirmasi kepada Le Ciel Design:

- [ ] Siapa pemilik aplikasi dan siapa yang berhak memberi persetujuan penggunaan brand?
- [ ] Apakah katalog produk resmi tersedia sebagai API, CMS, spreadsheet, atau file?
- [ ] Apakah foto produk dan logo boleh digunakan pada aplikasi KP?
- [ ] Apa saja koleksi dan kategori final yang ingin ditampilkan?
- [ ] Data apa yang boleh ditampilkan (harga, bahan, dimensi, ketersediaan)?
- [ ] Nomor dan alamat resmi showroom Jakarta/Surabaya apa yang digunakan?
- [ ] Bagaimana alur konsultasi dan appointment berjalan saat ini?
- [ ] Apakah integrasi WhatsApp saja sudah cukup untuk MVP?
- [ ] Apakah aplikasi khusus Android memang sesuai kebutuhan pengguna Le Ciel?
- [ ] Bagaimana izin pengolahan data kontak pelanggan dan kebijakan privasinya?

---

## 13. Success Metrics (Target Usulan)

| Area | Metrik | Cara Verifikasi |
|---|---|---|
| Functional | Seluruh fitur MVP utama lulus pengujian | Test case & laporan black-box |
| Catalog | Pengguna dapat menemukan dan membuka produk | Usability scenario |
| Wishlist | Favorit tidak hilang setelah restart | Persistence test Room |
| Consultation | Pesan membawa konteks produk/showroom yang benar | Intent / manual test |
| Reliability | Error jaringan ditangani dengan aman | Simulasi jaringan offline |

**Catatan:** Tidak ada data baseline bisnis untuk menyatakan peningkatan konversi, penjualan, atau kepuasan secara kuantitatif. Metrik seperti itu hanya layak dipakai setelah tersedia pengukuran sebelum/sesudah implementasi.

---

## 14. References

- Instagram publik Le Ciel Design — https://www.instagram.com/leciel.design/
- Website Le Ciel Design — https://lecieldesign.com/
- Linktree Le Ciel Design — https://linktr.ee/leciel.design
- Referensi struktur akademik: *Laporan Kerja Praktek — Perancangan dan Implementasi Aplikasi Berbasis Web untuk Otomatisasi Backup Konfigurasi Perangkat Jaringan*, Aditya Widia Alfisa (2025), dokumen yang diberikan pengguna.

> **Dokumen ini merupakan rancangan produk dan spesifikasi awal.** Fitur yang direncanakan tidak boleh disajikan sebagai sistem yang sudah dimiliki atau digunakan Le Ciel Design.
