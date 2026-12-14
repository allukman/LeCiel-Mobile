# Le Ciel Design — Android Product Requirements Document (PRD)

**Versi:** 2.0  
**Tanggal pembaruan:** 14 Desember 2026  
**Status:** Draft kebutuhan produk berdasarkan keputusan percakapan; belum merupakan persetujuan formal pihak Le Ciel Design  
**Produk:** Le Ciel Design — Customer Android App  
**Konteks:** Kerja Praktik (KP)  
**Platform:** Android — Kotlin & Jetpack Compose  
**Backend yang dipilih:** Supabase

> **Aturan membaca dokumen**  
> **[DISETUJUI]** = pilihan yang telah ditegaskan oleh mahasiswa dalam percakapan.  
> **[SUMBER KP]** = keterangan dalam laporan orientasi KP Windhu, bukan verifikasi independen.  
> **[USULAN]** = detail produk/teknis yang direkomendasikan, tetapi belum diputuskan.  
> **[PERLU VALIDASI]** = membutuhkan konfirmasi pihak Le Ciel atau keputusan pengembang.
>
> PRD ini menggantikan usulan awal yang hanya berfokus pada katalog/konsultasi. **Fokus sekarang adalah Katalog + Rental + Appointment**. Jangan menyatakan sebuah fitur, integrasi, atau proses admin sudah dibangun hanya karena tertulis dalam rancangan.

---

## 1. Executive Summary

Le Ciel Design Android App adalah aplikasi **untuk pelanggan**, yang direncanakan untuk menelusuri aksesori, menyimpan wishlist, **mengajukan rental**, dan **mengajukan appointment** kunjungan/konsultasi studio. Pengajuan menggunakan pendekatan **hybrid**: data terlebih dahulu disimpan secara aman di **Supabase**, lalu pelanggan memperoleh opsi meneruskan komunikasi melalui **WhatsApp**. Keduanya tidak berarti pesanan langsung disetujui.

Pelanggan dapat menggunakan aplikasi sebagai **guest**, termasuk untuk mengirim rental request dan appointment request. Login **opsional** dan hanya melalui **Google Sign-In**. **Tracking status serta riwayat pengajuan dalam aplikasi hanya diberikan kepada pengguna yang login**. Pengguna guest berkomunikasi mengenai pengajuannya melalui WhatsApp; mekanisme pemantauan mandiri guest tidak masuk ruang lingkup yang telah dipilih.

### 1.1 Keputusan produk yang telah dikonfirmasi

| Aspek | Keputusan | Status |
|---|---|---|
| Platform | Aplikasi Android untuk pelanggan | [DISETUJUI] |
| Bahasa/UI | Kotlin, Jetpack Compose | [DISETUJUI] |
| Lingkup utama | Katalog aksesori + Rental Request + Appointment Request | [DISETUJUI] |
| Fitur katalog | Home, katalog, detail, search/filter, wishlist | [DISETUJUI sebagai paket B yang dipilih] |
| Mode akses | Guest Mode + login opsional | [DISETUJUI] |
| Metode login | Google Sign-In **saja** | [DISETUJUI] |
| Backend | Supabase | [DISETUJUI] |
| Pengajuan | Hybrid: tersimpan pada backend + opsi lanjut WhatsApp | [DISETUJUI] |
| Rental & appointment oleh guest | Diperbolehkan tanpa login | [DISETUJUI] |
| Tracking dan riwayat | Hanya pengguna login | [DISETUJUI] |
| Website admin Windhu | Proyek KP rekan secara terpisah | [KONTEKS DARI PENGGUNA] |
| Berbagi backend/API dengan website Windhu | **Belum disepakati** | [PERLU VALIDASI] |

### 1.2 Tujuan produk

1. Memberikan kanal Android untuk eksplorasi katalog aksesori Le Ciel Design.
2. Membuat pengajuan rental dan appointment lebih terstruktur melalui form dengan data yang tersimpan.
3. Mempertahankan kelanjutan komunikasi pelanggan melalui WhatsApp, tanpa menganggap pesan WhatsApp sebagai proses booking otomatis.
4. Memungkinkan pengguna yang login melihat pengajuan dan status miliknya.
5. Menyelesaikan MVP yang dapat diuji dan didokumentasikan sebagai hasil KP.

### 1.3 Di luar janji produk

Aplikasi **tidak** otomatis menjamin stok, memblokir tanggal rental, melakukan pembayaran, atau menyetujui booking. Proses konfirmasi operasional oleh pihak Le Ciel perlu disepakati; model konfirmasi manual adalah **asumsi rancangan**, bukan fakta yang sudah divalidasi.

---

## 2. Product Knowledge — Le Ciel Design

### 2.1 Organisasi

Menurut dokumen orientasi KP yang dibagikan dari Windhu:

| Atribut | Keterangan | Sumber/status |
|---|---|---|
| Nama | Le Ciel Design Jakarta | [SUMBER KP] |
| Alamat | Jl. Musi No. 35, Cideng, Gambir, Jakarta Pusat | [SUMBER KP] |
| Sektor | Penyewaan dan kustomisasi aksesori | [SUMBER KP] |
| Tahun berdiri | 2006 | [SUMBER KP] |
| Karyawan cabang Jakarta | 4 orang, termasuk co-founder | [SUMBER KP] |
| Co-Founder | Silvy Prajogo | [SUMBER KP] |
| Manager | Ninda Ramayani Rasum | [SUMBER KP] |
| Admin | Fitria Rachmawati | [SUMBER KP] |
| Staff | Putri Amalia | [SUMBER KP] |
| Visi/misi formal | Belum tercantum sebagai rumusan resmi dalam laporan orientasi | [PERLU VALIDASI] |

**Karakter bisnis:** aksesori untuk wedding, sanjit/lamaran, dan kegiatan lain; kustomisasi dapat mencakup penyesuaian warna atau komponen aksesori. Sumber publik yang pernah dibahas juga mencakup katalog bridal accessories dan beberapa lini koleksi.

**Kanal yang dibahas:** [Instagram @leciel.design](https://www.instagram.com/leciel.design/), [website lecieldesign.com](https://lecieldesign.com/), WhatsApp, kunjungan studio, dan pameran. Nama kategori koleksi seperti *LeCiel Design*, *Jalika*, *Oriental*, dan *Ready to Buy* adalah **contoh awal dari informasi publik**; taksonomi final harus mengikuti data katalog yang disetujui Le Ciel.

### 2.2 Proses operasional yang telah didokumentasikan

Menurut laporan Windhu, pelanggan dapat menghubungi Le Ciel lewat WhatsApp/Instagram atau datang langsung. Pelanggan memilih aksesori di studio; staf mencatat data pelanggan dan acara, kemudian ketersediaan diperiksa menggunakan catatan serta pengetahuan staf. Jadwal dicatat melalui **Teamup Calendar**, sementara karyawan juga mempunyai buku kalender masing-masing. Tim belum memiliki unit TI khusus di cabang Jakarta menurut laporan tersebut.

**Penting:** fakta bahwa operasi memakai WhatsApp atau Teamup **tidak** membuktikan bahwa aplikasi Android sudah terintegrasi dengan keduanya. Integrasi Teamup, sinkronisasi jadwal, serta kontrol stok/rental harus diputuskan dan divalidasi terpisah.

### 2.3 Pain points / peluang produk

| Pengamatan/hipotesis | Tingkat kepastian | Implikasi produk |
|---|---|---|
| Pelanggan menghubungi melalui beberapa kanal | [SUMBER KP] | Satu alur pengajuan dari aplikasi dapat mengurangi perpindahan konteks |
| Catatan jadwal tersebar di buku masing-masing, dibantu Teamup | [SUMBER KP] | Backend pengajuan dapat menjadi sumber data permintaan; **bukan** otomatis mengganti kalender operasional |
| Pengecekan ketersediaan aksesori bergantung pada catatan/staf | [SUMBER KP] | Jangan tampilkan ketersediaan real-time yang belum dapat dijamin |
| Informasi awal pengajuan pelanggan mungkin tidak lengkap/seragam | [HIPOTESIS] | Form rental/appointment berstruktur, perlu divalidasi lewat wawancara |
| Katalog/rujukan produk dan permintaan pelanggan belum berada dalam satu alur Android | [PELUANG PRODUK] | Detail produk → rental/appointment request |

**Rumusan masalah kerja [USULAN]:** Bagaimana merancang dan mengimplementasikan aplikasi Android untuk membantu pelanggan Le Ciel Design menelusuri katalog aksesori dan mengajukan rental maupun appointment secara terstruktur, dengan penyimpanan permintaan di backend serta opsi komunikasi lanjutan melalui WhatsApp?

---

## 3. Product Boundaries dan Persona

### 3.1 Persona

- **Guest customer:** ingin melihat katalog dan mengajukan rental/appointment secara cepat tanpa akun.
- **Signed-in customer:** menggunakan Google Sign-In; dapat menyimpan wishlist cloud serta melihat riwayat dan status pengajuannya.
- **Staf Le Ciel:** menerima dan menindaklanjuti permintaan; **aplikasi untuk staf bukan bagian dari produk Android ini**. Kanal/tool yang digunakan staf belum ditetapkan.

### 3.2 Batas aplikasi

**Dalam lingkup aplikasi Android:** pengalaman pelanggan, pengumpulan data permintaan, status pelanggan login, dan navigasi ke WhatsApp.  
**Di luar lingkup yang disepakati:** pengembangan website admin, dashboard operasional, pembaruan stok, sinkronisasi Teamup, pembayaran, atau otomasi chat. Jika dibutuhkan untuk demo status, mekanisme pembaruan data harus ditentukan tanpa mengasumsikan website Windhu sebagai dependensi.

---

## 4. Feature Breakdown

Label prioritas: **P0 = inti MVP**, **P1 = pendukung yang masuk rancangan namun rinciannya perlu diputuskan**, **P2 = fase berikutnya**.

### F-01 — App Entry & Guest Mode (P0)

- Splash / initial loading.
- Pengguna dapat melanjutkan ke Home sebagai guest.
- Tersedia opsi **Sign in with Google**.
- Tidak ada email/password atau registrasi manual.
- Logout mengembalikan pengguna ke mode guest tanpa menghapus data publik aplikasi.

**Acceptance criteria:** pengguna baru dapat membuka katalog tanpa login; login hanya memakai Google; kegagalan login tidak memblokir mode guest.

### F-02 — Home (P0)

- Menampilkan identitas brand dan shortcut ke koleksi/katalog.
- Section koleksi atau aksesori unggulan jika datanya tersedia.
- Akses mudah ke pencarian dan alur rental/appointment.

**Acceptance criteria:** Home menampilkan data yang tersedia, memuat loading/empty/error state, dan membuka katalog/detail dengan benar.

### F-03 — Katalog Aksesori (P0)

- Daftar aksesori dari Supabase menurut kategori/koleksi.
- Informasi pada kartu minimal nama, gambar, dan kategori (jika tersedia).
- Mendukung pagination bila volume data memerlukan; metode pagination **[USULAN]**.
- Kategori, nama, foto, dan metadata harus berasal dari data yang diizinkan Le Ciel; jangan scraping sebagai sumber produksi.

**Acceptance criteria:** daftar ditampilkan; memilih item membuka detail yang tepat; keadaan kosong/gagal ditangani.

### F-04 — Search & Filter (P0)

- Cari aksesori berdasarkan nama atau kata kunci yang tersedia.
- Filter menurut kategori/koleksi.
- Sort by paling relevan/terbaru/nama **[USULAN]**, bergantung metadata.

**Acceptance criteria:** hasil pencarian dan filter konsisten dengan katalog; tombol reset mengembalikan hasil awal.

### F-05 — Detail Aksesori (P0)

- Menampilkan nama, foto, deskripsi, kategori/koleksi.
- Galeri beberapa gambar bila tersedia.
- Tombol wishlist.
- CTA **Ajukan Rental** yang membawa konteks aksesori terpilih ke form.
- Harga, stok, syarat rental, durasi, dan informasi kustomisasi hanya ditampilkan jika telah disediakan/diizinkan.

**Acceptance criteria:** ID item sesuai data backend; konteks produk dipertahankan saat masuk ke form rental.

### F-06 — Wishlist (P0)

- Guest dapat menambah/menghapus wishlist yang disimpan lokal di perangkat.
- Pengguna login mendapatkan wishlist tersinkronisasi di Supabase.
- Daftar wishlist dapat dibuka dari navigasi aplikasi.
- Penggabungan wishlist guest → akun setelah login **[PERLU VALIDASI]**; jangan menjanjikan auto-merge tanpa aturan duplikasi.

**Acceptance criteria:** pilihan guest tetap tersedia setelah app restart pada perangkat yang sama; akun login hanya dapat melihat wishlist miliknya.

### F-07 — Rental Request (P0)

- Guest dan pengguna login boleh mengirim permintaan.
- Form minimum **[USULAN]**: aksesori, nama, nomor telepon, tanggal acara/mulai sewa, jenis acara, catatan tambahan, persetujuan pemrosesan data.
- Durasi/periode sewa dan lokasi showroom **[PERLU VALIDASI]**.
- Permintaan dibuat dengan status awal seperti `pending` **[USULAN]**.
- Setelah backend memastikan permintaan tersimpan, aplikasi menampilkan nomor referensi dan CTA ke WhatsApp.
- Tersimpan ≠ aksesori tersedia, tanggal terblokir, atau permintaan dikonfirmasi.

**Acceptance criteria:** validasi field, sekali submit tidak menghasilkan duplikat tak disengaja, sukses hanya ditampilkan setelah respons backend, dan kegagalan memberi opsi retry yang aman.

### F-08 — Appointment Request (P0)

- Guest dan pengguna login boleh mengirim permintaan appointment.
- Form minimum **[USULAN]**: nama, kontak, studio/lokasi, tanggal dan waktu preferensi, tujuan konsultasi, catatan.
- Lokasi Jakarta/Surabaya disebut dalam percakapan awal, tetapi apakah aplikasi KP melayani keduanya **[PERLU VALIDASI]**.
- Tanggal dan waktu dalam form adalah **preferensi**, bukan slot real-time yang dijamin tersedia.
- Setelah tersimpan, tampilkan nomor referensi dan opsi komunikasi WhatsApp.

**Acceptance criteria:** form valid, data tersimpan, nomor referensi ditampilkan, tidak mengklaim appointment terkonfirmasi.

### F-09 — Hybrid WhatsApp Handoff (P0)

- Setelah submit backend sukses, pengguna dapat memilih **Lanjut via WhatsApp**.
- Pesan awal yang telah disiapkan **[USULAN]** memuat jenis pengajuan dan nomor referensi; data pribadi diminimalkan.
- WhatsApp tidak menggantikan penyimpanan permintaan.
- Nomor resmi tujuan dan format template pesan **[PERLU VALIDASI]**.
- Jika WhatsApp tidak tersedia, pengajuan yang tersimpan tetap dinyatakan berhasil; sediakan alternatif penyalinan informasi jika diperlukan **[USULAN]**.

**Acceptance criteria:** aplikasi tidak membuka WhatsApp sebelum submit selesai; nomor referensi selaras dengan backend; kegagalan membuka WhatsApp tidak mengirim permintaan baru.

### F-10 — Google Sign-In & Profil (P0/P1)

- Google Sign-In adalah satu-satunya metode login yang dipilih (P0).
- Sesi dikelola aman dan sesuai Supabase Auth.
- Profil dasar untuk pengguna login **[USULAN/P1]**: nama tampilan dan kontak bila diperlukan.
- Guest tidak wajib membuat akun ataupun mengisi profil permanen.

**Acceptance criteria:** hanya pengguna login memperoleh akses data pribadinya; sesi berakhir ketika logout; email Google tidak dianggap sebagai verifikasi nomor telepon.

### F-11 — My Requests: History & Status (P0 untuk pengguna login)

- Pengguna login dapat melihat daftar pengajuan rental dan appointment yang **terikat pada identitas akun**.
- Detail meliputi nomor referensi, tanggal pengajuan, ringkasan, dan status.
- Guest **tidak mendapat** layar tracking/riwayat pengajuan dalam aplikasi.
- Pengajuan guest tidak otomatis muncul dalam akun setelah login; pengaitan membutuhkan verifikasi kepemilikan **[BELUM DISETUJUI untuk MVP]**.
- Tahapan status seperti `pending`, `confirmed`, `ongoing`, `completed`, `cancelled`, `rejected` merupakan **contoh rancangan**, bukan alur status final dari Le Ciel.

**Acceptance criteria:** pelanggan A tidak bisa melihat permintaan pelanggan B; akun tanpa pengajuan mendapat empty state; status berasal dari backend, bukan ditebak aplikasi.

### F-12 — Informasi Brand & Kontak (P1)

- Tampilkan informasi showroom, cara menghubungi, dan tautan Instagram/website.
- Alamat, jam layanan, dan nomor kontak final perlu dikonfirmasi sebelum publikasi.

### F-13 — Phase 2 / Bukan komitmen MVP (P2)

- Ketersediaan rental **real-time** per tanggal.
- Booking otomatis dengan locking slot.
- Pembayaran online/deposit.
- Push notification atau chat reminder otomatis.
- Custom order progress/production tracking.
- Review & rating, product recommendation, analytics lanjutan.
- Tool admin dan integrasi Teamup Calendar.

---

## 5. Matriks Hak Akses

| Kemampuan | Guest | Login Google |
|---|---|---|
| Lihat Home, katalog, detail | Ya | Ya |
| Search & Filter | Ya | Ya |
| Wishlist | Lokal pada perangkat | Cloud/Supabase |
| Kirim rental request | Ya | Ya |
| Kirim appointment request | Ya | Ya |
| Lanjut komunikasi WhatsApp | Ya | Ya |
| Melihat riwayat pengajuan dalam aplikasi | Tidak | Ya, miliknya sendiri |
| Tracking status pengajuan dalam aplikasi | Tidak | Ya, miliknya sendiri |
| Profil akun | Tidak | Ya |

**Catatan keamanan:** nomor referensi bukan kredensial dan tidak dapat digunakan untuk membuka seluruh detail pengajuan orang lain. Jangan membuat kebijakan Supabase yang membolehkan akses anonim membaca semua request.

---

## 6. User Journeys

### 6.1 Guest mengajukan rental

```text
Buka aplikasi → Continue as Guest → Katalog → Detail aksesori
→ Ajukan Rental → Isi data kontak dan acara → Validasi
→ Submit ke backend aman → Berhasil + nomor referensi
→ Opsional: lanjut WhatsApp → Konfirmasi oleh Le Ciel di luar aplikasi guest
```

### 6.2 Guest mengajukan appointment

```text
Buka aplikasi → Continue as Guest → Appointment
→ Pilih showroom (jika didukung) + preferensi tanggal/waktu
→ Isi kontak dan kebutuhan → Submit ke backend aman
→ Berhasil + nomor referensi → Opsional: lanjut WhatsApp
```

### 6.3 Pengguna login

```text
Sign in with Google → Home → Katalog/Wishlist
→ Ajukan Rental atau Appointment → Backend mengaitkan user_id
→ My Requests → Detail + status terkini
```

### 6.4 Failure paths utama

- Tidak ada jaringan → tampilkan pesan jelas, jangan klaim submit berhasil.
- Backend menolak validasi → tandai field bermasalah.
- Submit sebenarnya berhasil tetapi respons terputus → hindari pengajuan ganda dengan mekanisme idempotensi **[USULAN]**.
- WhatsApp tidak terpasang/tidak terbuka → pengajuan tetap aman di backend; tampilkan opsi kembali/salin referensi.
- Session berakhir → kembali ke mode guest; data privat tidak ditampilkan.

---

## 7. Sitemap / Navigasi (Usulan)

```text
Splash
└── Welcome (Continue as Guest / Google Sign-In)
    └── Main
        ├── Home
        ├── Catalog
        │   ├── Collection / Category
        │   ├── Search & Filter
        │   └── Accessory Detail
        │       ├── Wishlist
        │       └── Rental Request
        ├── Wishlist
        ├── Appointment Request
        └── Profile / More
            ├── Google Sign-In / Sign Out
            ├── My Rental Requests       [LOGIN]
            ├── My Appointment Requests  [LOGIN]
            ├── Request Status Detail    [LOGIN]
            └── Contact & About
```

Susunan bottom navigation (jumlah tab dan label) belum final. Hindari memaksa guest login hanya untuk melihat detail atau mengajukan permintaan.

---

## 8. Data Requirements (Rancangan Awal)

### 8.1 Entitas kandidat

| Entitas/tabel kandidat | Kolom inti usulan | Status |
|---|---|---|
| `categories` | `id`, `name`, `slug`, `sort_order` | [USULAN] |
| `products` | `id`, `category_id`, `name`, `description`, `is_active` | [USULAN] |
| `product_images` | `id`, `product_id`, `image_path`, `sort_order` | [USULAN] |
| `profiles` | `user_id`, `display_name`, `contact_phone` | [USULAN] |
| `wishlists` | `user_id`, `product_id`, `created_at` | [USULAN] |
| `rental_requests` | `id`, `reference_code`, `user_id nullable`, `customer_name`, `phone`, `product_id`, `event_date`, `status`, `created_at` | [USULAN] |
| `appointment_requests` | `id`, `reference_code`, `user_id nullable`, `customer_name`, `phone`, `showroom_id nullable`, `preferred_at`, `status`, `created_at` | [USULAN] |
| `showrooms` | `id`, `name`, `city`, `address`, `contact_phone` | [USULAN] |

Poin penting: `user_id nullable` memungkinkan request guest, **tetapi bukan berarti anonymous client boleh langsung INSERT tanpa proteksi**. Semua field dan hubungan akhir harus disesuaikan setelah validasi proses bisnis.

### 8.2 Status — kandidat, bukan keputusan bisnis

- **Rental:** `pending` → `confirmed` → `ongoing` → `completed`, dengan cabang `rejected`/`cancelled`.
- **Appointment:** `pending` → `confirmed` → `completed`, dengan cabang `cancelled`/`rejected`.
- Hak siapa yang dapat mengubah status dan media yang dipakai **belum ditentukan**.
- Status `confirmed` harus merefleksikan keputusan petugas, bukan otomatis diberikan setelah submit.

### 8.3 Media & sumber konten

Gunakan data dan foto katalog yang disediakan/diizinkan pemilik Le Ciel. Pengambilan gambar dari Google/Instagram tanpa hak penggunaan tidak otomatis boleh untuk aplikasi yang dipublikasikan. Storage bucket publik hanya untuk aset katalog yang memang ditujukan publik.

---

## 9. Solusi Teknis (Rancangan, tidak semuanya keputusan final)

### 9.1 Keputusan teknologi yang eksplisit

- Android, **Kotlin + Jetpack Compose** — **[DISETUJUI]**.
- **Supabase** — **[DISETUJUI]**.
- Google Sign-In saja untuk login, selain guest — **[DISETUJUI]**.

### 9.2 Teknologi pendukung yang direkomendasikan

| Kebutuhan | Kandidat | Status |
|---|---|---|
| Arsitektur | MVVM + Clean Architecture pragmatis | [USULAN] |
| DI | Hilt | [USULAN] |
| Navigation | Navigation Compose | [USULAN] |
| Async state | Coroutines, StateFlow | [USULAN] |
| Local wishlist | Room | [USULAN] |
| UI preferences | DataStore | [USULAN] |
| Images | Coil | [USULAN] |
| Auth UI Android | Credential Manager untuk Google Sign-In | [USULAN] |
| Data access | Supabase Kotlin SDK; Retrofit jika backend menyediakan REST khusus | [USULAN] |
| Backend services | Supabase Auth, PostgreSQL, Storage | [USULAN sesuai backend terpilih] |
| Guest submission | Server-side endpoint/Edge Function + rate limit + anti-abuse | [USULAN, perlu desain] |
| Testing | Unit tests, Compose UI tests, black-box testing | [USULAN] |

**Arsitektur awal:** aplikasi Android → akses publik read-only katalog di Supabase, akses login memakai identitas Supabase Auth, pengajuan guest melalui jalur write yang divalidasi di server → opsional membuka WhatsApp. Website admin Windhu **tidak diasumsikan** berjalan di Supabase atau memakai API yang sama.

### 9.3 Keamanan dan privasi — kebutuhan lintas fitur

1. Terapkan **Row Level Security (RLS)** untuk tabel data personal dan wishlist.
2. Hanya tampilkan request milik `auth.uid()` pada jalur akun login.
3. Untuk guest, gunakan server endpoint yang melakukan validasi input, rate limiting, dan mekanisme anti-spam; hindari akses baca request secara publik.
4. Jangan tanam `service_role` key atau secret backend dalam APK.
5. Nomor referensi tidak boleh menjadi autentikasi untuk membuka detail permintaan.
6. Minimalkan PII di pesan WhatsApp dan logs; informasikan penggunaan data kontak.
7. Bedakan keberhasilan penyimpanan di backend dari keberhasilan membuka/terkirimnya pesan WhatsApp.
8. Tetapkan retention/deletion data pribadi bersama mitra sebelum penggunaan produksi **[PERLU VALIDASI]**.

---

## 10. Non-Functional Requirements (Target Usulan)

| Aspek | Kriteria rancangan |
|---|---|
| Usability | Guest dapat menyelesaikan request tanpa akun; ada pesan validasi yang mudah dipahami |
| Reliability | Status berhasil muncul hanya jika backend membenarkan penyimpanan |
| Security | Tidak ada akses silang data pengguna; guest tidak bisa membaca daftar pengajuan |
| Performance | Daftar katalog memakai loading, caching gambar, dan pagination jika diperlukan |
| Maintainability | Pemisahan UI, domain, dan data agar fitur mudah diuji |
| Accessibility | Kontras, ukuran tap target, label aksesibilitas, dan state error yang jelas |
| Privacy | Hanya mengumpulkan data pribadi yang diperlukan untuk memproses pengajuan |
| Testability | Alur inti memiliki test case fungsional dan happy/error paths |

Angka spesifik seperti waktu respons API, target pengguna, dan coverage testing **belum disepakati**; sebaiknya ditentukan setelah baseline uji.

---

## 11. Acceptance Criteria & Test Matrix MVP

| ID | Skenario uji | Expected result |
|---|---|---|
| AC-01 | Buka aplikasi tanpa akun | Guest dapat masuk ke Home |
| AC-02 | Cari produk menurut nama/kategori | Hasil relevan, filter dapat direset |
| AC-03 | Buka detail dari katalog | Detail sesuai produk terpilih |
| AC-04 | Guest menambah wishlist lalu restart | Wishlist lokal tetap tersimpan |
| AC-05 | Login menggunakan Google | Sesi pengguna terbentuk; tidak ada login password |
| AC-06 | Guest submit rental lengkap | Record tersimpan aman, nomor referensi ditampilkan |
| AC-07 | Guest submit appointment lengkap | Record tersimpan aman, nomor referensi ditampilkan |
| AC-08 | Submit gagal karena jaringan | Tidak tampil sukses palsu; pengguna bisa retry |
| AC-09 | Setelah submit, klik WhatsApp | Chat dengan referensi permintaan dapat dibuka bila tersedia |
| AC-10 | WhatsApp gagal dibuka | Tidak menyebabkan request kedua atau hilangnya referensi |
| AC-11 | Pengguna login melihat My Requests | Hanya pengajuan yang terkait akunnya ditampilkan |
| AC-12 | Guest mencoba membuka My Requests | Tidak memperoleh akses ke data privat |
| AC-13 | Akun A mencoba membaca data akun B | Akses ditolak oleh backend/RLS |
| AC-14 | Guest submit berulang secara otomatis | Dilindungi pembatasan/validasi anti-abuse |
| AC-15 | Submit guest lalu login | Request guest tidak otomatis terekspos sebagai milik akun |

---

## 12. Proposed Milestones KP (Usulan, bukan jadwal resmi)

| Tahap | Output |
|---|---|
| 1. Validasi kebutuhan | Form data rental/appointment, penanggung jawab konfirmasi, daftar katalog |
| 2. UX & desain | Sitemap, wireframe, tema visual, definisi state UI |
| 3. Fondasi | Compose project, autentikasi guest/Google, setup Supabase dan RLS |
| 4. Katalog | Home, category/list, detail, search/filter, image loading |
| 5. Wishlist | Lokal guest + sinkronisasi akun login |
| 6. Pengajuan | Rental/appointment form, validasi, server-side safe submission |
| 7. Hybrid & tracking | WhatsApp handoff + My Requests bagi login |
| 8. Uji & dokumentasi | Test matrix, screenshots, hasil evaluasi, laporan KP |

Durasi dan prioritas sprint final bergantung jadwal KP, ketersediaan data, dan persetujuan pembimbing.

---

## 13. Risiko & Trade-offs

| Pilihan | Keuntungan | Trade-off / mitigasi |
|---|---|---|
| Guest tanpa login | Mengurangi hambatan mengirim pengajuan | Proteksi spam; tidak ada tracking guest di aplikasi |
| Google Sign-In saja | Pengalaman masuk sederhana | Bergantung Google; tidak mencakup pengguna tanpa Google untuk fitur login |
| Supabase | Mengurangi kebutuhan membangun backend dari nol | Perlu desain RLS, endpoint aman, biaya/limit platform |
| Hybrid + WhatsApp | Mempertahankan komunikasi yang familier | Proses verifikasi tidak sepenuhnya otomatis |
| Tracking hanya login | Ownership dan kebijakan akses lebih jelas | Guest tidak melihat status sendiri melalui aplikasi |
| Tanpa real-time availability | Scope realistis dan menghindari klaim stok tak akurat | Ketersediaan perlu dikonfirmasi petugas |

**Contoh ADR yang layak dibuat:** ADR-001 Supabase; ADR-002 Google Sign-In + Guest; ADR-003 Hybrid request + WhatsApp; ADR-004 Tracking hanya untuk login; ADR-005 Guest submission security.

---

## 14. Open Decisions — Jangan Asumsikan Sudah Diputuskan

1. Siapa yang memasok data katalog, foto berlisensi, kategori, dan detail rental?
2. Lokasi layanan aplikasi: hanya Jakarta atau termasuk Surabaya?
3. Field wajib rental: tanggal acara vs tanggal mulai–selesai, jumlah item, persyaratan deposit?
4. Field wajib appointment dan apakah waktu dianggap preferensi atau slot yang dikelola petugas?
5. Bagaimana pihak Le Ciel membaca, memverifikasi, dan memperbarui status request di backend?
6. Apakah dan bagaimana website admin Windhu akan terhubung ke backend? **Belum ada keputusan integrasi.**
7. Bagaimana data katalog dipublikasikan dan diubah oleh staf?
8. Bagaimana nomor resmi WhatsApp dipilih menurut showroom?
9. Apakah wishlist guest di-merge ke cloud setelah login, dan bagaimana konflik diatasi?
10. Bagaimana menangani pengaitan request guest ke akun login di masa depan? **Bukan otomatis dan bukan bagian komitmen MVP.**
11. Apa retensi data kontak, kebijakan privasi, dan prosedur penghapusan data?
12. Siapa pemilik deployment Supabase, konfigurasi Google OAuth, serta operasional setelah KP selesai?

**Aturan lanjutan:** sebelum menjadikan salah satu poin di atas bagian dari keputusan arsitektur/fitur final, tanyakan kepada mahasiswa atau konfirmasi pihak mitra. Hindari menuliskan rekomendasi sebagai keputusan yang telah terjadi.

---

## 15. Handoff Summary untuk Developer / AI Agent

> Bangun aplikasi **Le Ciel Design Android (Kotlin + Jetpack Compose)** untuk pelanggan. Fokus MVP yang dipilih: **katalog aksesori, detail, search/filter, wishlist, rental request, dan appointment request**. Backend **Supabase**, login **opsional** dan **hanya Google Sign-In**, dengan **guest mode** yang tetap boleh mengirim rental/appointment. Setiap pengajuan harus disimpan dengan aman ke backend **lebih dulu**, kemudian pelanggan dapat **melanjutkan melalui WhatsApp**; submit bukan konfirmasi booking. Hanya pengguna login yang boleh melihat **riwayat dan tracking status**, serta hanya untuk request terkait akunnya. Guest tidak memiliki tracking dalam aplikasi. Jangan mengasumsikan integrasi dengan website admin rekan bernama Windhu atau Teamup Calendar. Rincian admin/status/data/field form yang belum diputuskan harus diperlakukan sebagai usulan atau pertanyaan terbuka. Utamakan keamanan data pelanggan dan MVP realistis untuk KP.

### Riwayat revisi

- **v1.0 (9 Oktober 2026):** usulan katalog digital dan konsultasi.
- **v2.0 (14 Desember 2026):** diselaraskan dengan keputusan eksplisit terbaru: Katalog + Rental + Appointment, hybrid Supabase/WhatsApp, guest submission, Google Sign-In opsional, tracking login-only, serta pemisahan tegas usulan vs keputusan.
