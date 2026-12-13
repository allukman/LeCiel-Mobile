# F01 — Splash, guest entry, onboarding

## Implementasi

- `feature:entry` menyediakan UI, state, dan ViewModel entry; `MainActivity` memasangnya sebelum `AppNavHost`.
- F01.1: splash Compose menampilkan wordmark teks dan indikator selama preferensi lokal dibaca. Tidak ada timer buatan atau kebutuhan jaringan. Wordmark sementara perlu diganti logo resmi saat aset tersedia. Splash sistem Android tetap mengikuti launcher/theme aplikasi.
- F01.2: penyelesaian/lewati onboarding membuka Home tanpa login, akun, atau sesi autentikasi. Home masih merupakan layar template sebelum F02 dikerjakan.
- F01.3: tiga halaman pengenalan (koleksi, wishlist, konsultasi), tombol selanjutnya/sebelumnya/lewati, dan CTA guest. Halaman aktif bertahan saat rotasi melalui rememberSaveable.
- Status selesai disimpan dengan Preferences DataStore (`onboarding_completed`). Lewati juga menandai selesai. Tidak ada onboarding di back stack Home.
- Kegagalan baca memiliki retry. Kegagalan tulis menampilkan error dan dapat dicoba ulang; aplikasi baru membuka Home setelah penyimpanan berhasil. Klik berulang diblokir selama penyimpanan.
- F01.4 tidak diimplementasikan.

Preview terpisah: `feature/entry/src/main/java/com/leciel/design/feature/entry/preview/EntryPreview.kt` (splash, onboarding interaktif, dark, font besar, error).

## Skenario verifikasi perangkat

Checklist berikut adalah pengujian manual yang perlu dijalankan, bukan klaim hasil pengujian perangkat:

- [ ] Instalasi/data bersih: splash → halaman 1 onboarding; bottom navigation belum muncul.
- [ ] Selanjutnya/sebelumnya mengubah judul dan isi dengan indikator halaman yang sesuai.
- [ ] Lewati dari halaman mana pun membuka Home guest.
- [ ] CTA halaman 3 membuka Home tanpa form login.
- [ ] Setelah masuk, tutup/buka aplikasi: langsung Home setelah inisialisasi.
- [ ] Back dari Home tidak membuka onboarding lagi.
- [ ] Rotasi pada halaman 2/3 tidak mereset halaman aktif.
- [ ] Mode pesawat: entry tetap berfungsi; tidak membutuhkan API.
- [ ] Font 1.5x/landscape: konten dapat discroll dan CTA tetap dapat dijangkau.
- [ ] TalkBack: heading, label tombol, dan indikator halaman terbaca.
- [ ] Hapus data aplikasi: onboarding muncul kembali.

Tidak ada alamat atau nomor kontak yang dikarang. Wordmark masih berupa teks. Revisi editorial memakai gambar konsep AI untuk atmosfer bridal, bukan foto katalog resmi; provenance dan prompt disimpan di `LeCiel_Onboarding_Editorial.md`.
