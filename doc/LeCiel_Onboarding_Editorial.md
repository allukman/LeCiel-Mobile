# Onboarding — editorial bridal

## Visual

Revisi F01.3 menggunakan foto lokal besar, headline serif, label chapter kecil, copy singkat, indikator tiga halaman, dan CTA bawah yang tetap terlihat. Body dapat discroll pada layar pendek/font besar. Tombol sebelumnya menjadi text action. Penyimpanan onboarding dan guest entry tetap menggunakan alur F01 yang ada.

Preview setiap chapter, dark, font besar, landscape, dan error ada di `feature/entry/src/main/java/com/leciel/design/feature/entry/preview/EntryPreview.kt`.

## Aset dan provenance

Ketiga gambar merupakan konsep editorial yang dibuat dengan built-in image_gen, bukan foto katalog resmi atau dokumentasi showroom Le Ciel. Disimpan di `feature/entry/src/main/res/drawable-nodpi/` dan tidak membutuhkan jaringan. Ganti dengan aset resmi yang disetujui brand sebelum publikasi.

| File | Prompt |
|---|---|
| onboarding_discover.png | Portrait 2:3 editorial bridal photograph. Unbranded pearl and crystal bridal hair comb on flowing ivory silk, sheer veil and softly blurred white orchid; warm champagne light, realistic texture, centered composition; no text, logos, watermark, borders, or UI. Fictional concept, not an existing brand product. |
| onboarding_keepsake.png | Portrait 2:3 editorial still life. Open ivory linen keepsake box with unbranded pearl earrings and delicate gold hairpin on cream silk and veil; soft window light, champagne and ivory palette, centered jewelry; no text, logos, watermark, or UI. Fictional concept. |
| onboarding_consult.png | Portrait 2:3 bridal editorial photograph. Close crop of adult bride's hands holding an unbranded pearl and crystal accessory over ivory satin, sheer veil, no face; natural skin, warm window light, centered accessory; no text, logos, watermark, or UI. Fictional concept. |

## Verifikasi

- Build: `:app:assembleDebug`.
- Pastikan setiap chapter menampilkan foto dan copy yang sesuai.
- Pastikan tombol next/back/lewati dan guest tetap berfungsi.
- Periksa dark mode, font 1.5x, dan landscape melalui preview atau emulator.
- Pengujian perangkat belum dilakukan saat revisi ditulis; perangkat fisik yang terhubung tidak digunakan, dan tidak ada AVD tersedia.
