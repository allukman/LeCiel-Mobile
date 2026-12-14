---
description: Project-specific development rules and UI conventions for Le Ciel Design Android app.
---

# Le Ciel Design — Workspace Rules

## Database (Room)
- Selama tahap development, jika ada perubahan skema Room yang memerlukan migrasi, **jangan membuat `Migration`**. Langsung perbarui entity/database dan beri tahu pengguna secara eksplisit bahwa mereka perlu melakukan **clear storage** aplikasi.

## Media & Assets
- Gunakan aset gambar yang tersedia di folder `media/` secara terpusat di `core/common/src/main/assets/media/` dan muat melalui `leCielAssetUri(...)`.
- **Jangan menduplikasi** file gambar yang sama ke beberapa modul (`feature:*`).

## Naming & UI Copy
- **Jangan gunakan** kata `"Contoh"`, `"Dummy"`, atau `"Demo"` pada nama produk, nama koleksi, atau teks UI yang terlihat oleh pengguna. Gunakan penamaan yang realistis dan selaras dengan brand Le Ciel Design.

## Navigation & Motion
- Gunakan transisi navigasi dan *back* yang normal/standar (crossfade singkat di `AppNavHost` dan `AppBottomBar`); hindari animasi slide atau transisi *back* yang berlebihan.
