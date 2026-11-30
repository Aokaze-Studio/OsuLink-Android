# Struktur Android — Setelah Modularisasi

Fokus: pemisahan kode tanpa mengubah logika.

## Environment, link, route

```
core/config/Env.kt            # environment: base URL, endpoint auth, timeout, scope
core/links/Links.kt           # builder URL: user, beatmapset, cover, store, privacy, mirror
core/links/Browser.kt         # membuka link (Custom Tabs / browser) + normalisasi URL
core/navigation/AppRoutes.kt  # pola & builder route navigasi
core/navigation/OsuLinkNavHost.kt
```

Aturan:
- `Env` tidak berisi builder link atau route.
- URL dibentuk lewat `Links`, tidak ada literal `https://` di feature.
- Route hanya dari `AppRoutes`.

## Komponen studio (di luar OsuLink)

```
net/aokaze/UpdateFeatures/
  UpdateChecker.kt
  UpdateCheckViewModel.kt
  UpdatePopup.kt
  UpdateEnv.kt
```

- Paket ini **tidak** mengimpor `net.aokaze.osulink.*`.
- String popup update dimiliki komponen studio (bukan `strings.xml` OsuLink).
- OsuLink hanya memanggil `UpdateCheckViewModel.checkForUpdate()` dan memakai hasil pembandingan versi.

## Dashboard

```
feature/home/
  DashboardViewModel.kt   # hanya berita (GET /api/v2/news)
  ui/DashboardScreen.kt   # header: refresh + avatar menu (profil/edit/logout)
  ui/DashboardNews.kt     # carousel EVENT + kartu berita gaya portal berita
  ui/DashboardContent.kt  # susunan: event, sorotan, grid, daftar, footer berita
```

- Elemen dashboard lama (skor, rank history, grade, badge/medal, statistik) dihapus.
- Event dan berita dipisah: event di carousel atas, berita di feed bawah.
- Semua kartu membuka halaman osu.ppy.sh lewat Custom Tab.

## Shared preview

```
ui/components/preview/
  PreviewScaffold.kt   # shell: top bar triangles, actions, dock, banner, FAB, LazyColumn
  PreviewHero.kt       # cover 300dp + gradient + slot konten
  PreviewSection.kt    # PreviewSectionTitle / PreviewSectionDivider
  PreviewState.kt      # PreviewLoadingScreen / PreviewErrorScreen
```

## Komponen bersama dikelompokkan

```
ui/components/banner/       # TopBanner + BannerQueueState + BannerHost
ui/components/navigation/   # AnimatedBottomNav + BottomNavItem
ui/components/preview/      # scaffold/hero/section/state
```

## Profile

```
feature/profile/ui/
  ProfileScreen.kt      # alur layar + kartu konten
  ProfileCover.kt       # hero cover + info user
  ProfileMiniStats.kt   # PP/Acc/Ranked/Lvl
  ProfileStats.kt       # section statistik
  ProfileDetails.kt
  ProfileMedals.kt
  ProfileScores.kt
core/util/ColorParsing.kt  # parseHexColor
```

## Beatmap detail

```
feature/beatmap/ui/
  BeatmapDetailScreen.kt       # alur layar
  BeatmapShare.kt              # share beatmap
  BeatmapAudioPlayer.kt        # cache audio + ExoPlayer bersama
  BeatmapDetailSections.kt     # hero/stat/section
  BeatmapDetailInfoSections.kt
  BeatmapDetailActionSections.kt
  BeatmapDetailScoreSections.kt
```

## Catatan

- Tidak ada perubahan perilaku audio, bridge, bookmark, navigasi, atau banner queue.
- Setiap fase diverifikasi dengan `./gradlew :app:compileDebugKotlin --offline`.
