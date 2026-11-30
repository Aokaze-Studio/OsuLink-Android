# Pedoman UI — Konsistensi Daftar & Kotak

Tujuan: semua layar terasa satu sistem. Dashboard sudah memakai pola berita/event
(lihat `docs/ANDROID_STRUCTURE.md`), bukan elemen skor lama.

## Daftar (LazyColumn / daftar baris)

- Baris **full-bleed**: `fillMaxWidth()`, tanpa `contentPadding` horizontal dan tanpa
  `Modifier.padding(horizontal = ...)` di luar `clickable`.
- Urutan modifier: `fillMaxWidth()` → `clickable { }` → `padding(horizontal = 16.dp, vertical = ...)`.
  Ripple menyentuh tepi layar; konten tetap berjarak 16dp.
- Tanpa kotak per baris: tidak ada `Card` berwarna, `clip(RoundedCornerShape(...))`, atau
  `background(surface)` pada baris daftar. Baris transparan, dipisah `HorizontalDivider`.
- Pemisah: `outlineVariant` alpha **0.35f** di semua daftar dan section.
- Baris yang memakai `Card` memakai `shape = RectangleShape` dan
  `containerColor = Color.Transparent` (Rankings, Maps) agar setara dengan baris flat.
- Thumbnail cover: `RoundedCornerShape(8.dp)`.

## Jarak & gutter

- Gutter konten/section: **16dp** kiri-kanan.
- Judul section: `PreviewSectionTitle` (16dp horizontal, 10dp vertikal, 12sp bold, primary).
- Section divider: `PreviewSectionDivider`.

## Animasi & carousel

- Semua carousel memakai `ui/components/carousel/AutoScrollPager`.
- Auto-scroll hanya berjalan saat halaman terlihat (`LocalScreenVisible`) dan
  lifecycle minimal `RESUMED`; pindah tab atau menutup layar menghentikan total.
- `trianglesLine` (outline) mengikuti aturan visibilitas yang sama; `trianglesFill` sudah dihapus.
- Search field memakai `ui/components/SearchField` agar gutter Rankings dan
  layar Search identik.

## Kotak

- Hindari kotak bertumpuk (box di dalam box) untuk daftar.
- Kotak yang tersisa hanya untuk kontrol/form (settings, pairing) dan mengikuti radius
  yang sudah dimiliki komponen tersebut.
- Tidak ada lagi baris daftar berbentuk kotak rounded.

## Layar yang sudah diselaraskan

| Layar | Perubahan |
|---|---|
| Rankings | daftar full-bleed, gutter 16dp, baris transparan |
| Maps (Best/Recent/Favourites/Most Played) | daftar full-bleed, gutter 16dp |
| Saved Maps | baris rounded box dihapus, full-bleed, gutter 16dp |
| Profile (Best Scores, Most Played, stats) | gutter 16dp, baris flat full-width |
| Search results | gutter 16dp, cover 8dp |
| Beatmap detail | sudah 16dp, dipertahankan |
| Dashboard | event carousel di atas, feed berita 16dp di bawah |
