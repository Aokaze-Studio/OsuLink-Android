# Plan Refactor — Shared Preview Screen + Env (Kotlin First)

Status: fase 1–2 selesai (Env/route + section bersama). Fokus tahap ini: **Kotlin**. XML & strings menyusul.

Progress:
- [x] Fase 1 — Env link builder + `Env.Routes`, URL literal diganti, `Routes.kt` dihapus.
- [x] Fase 2 — `ui/components/preview/PreviewSection.kt`; duplikat `SectionTitle`/`SectionDivider` dihapus, call site memakai alias import.
- [x] Fase 3 — `ui/components/preview/PreviewHero.kt`; `ProfileCover` dan `DetailCover` memakai hero yang sama.
- [x] Fase 4 — `ui/components/preview/PreviewState.kt`; loading/error profile & beatmap memakai `PreviewLoadingScreen`/`PreviewErrorScreen`.
- [x] Fase 5 — `PreviewScreen` dipindah menjadi `ui/components/preview/PreviewScaffold.kt`; file lama dihapus, call site diperbarui.

## 1. Tujuan

1. **Satu layar preview** untuk Profile dan Beatmap (nanti Skin/Saved Maps): structur, header, banner, state loading/error, dan section yang sama. Isi tiap layar berbeda lewat slot/DSL.
2. **Semua route dan bentuk link ada di `Env`** — tidak ada URL/route literal tersebar di feature.
3. **Logika tidak berubah**: ViewModel, repository, model, audio player, bridge, bookmark tidak disentuh.
4. Refactor bertahap, compile di setiap fase.

## 2. Prinsip

- Satu perilaku = satu komponen bersama.
- Layar hanya merakit: `state → scaffold → hero → sections`.
- Tidak ada abstraksi baru yang mengubah data flow.
- Setiap fase harus `BUILD SUCCESSFUL` sebelum lanjut.

## 3. Audit Kondisi Sekarang

### Sudah bersama
- `ui/components/PreviewScreen.kt` — shell `Scaffold`, `LazyColumn`, `PreviewTopBar` (triangles + back + actions), slot `dock`, `banner`, FAB, `bottomPadding`.
- `ui/components/TopBanner.kt` — `BannerQueueState`, `BannerHost` (satu pill, antri).
- Theme `OsuColors`, `osuPink`.

### Duplikasi yang akan dihapus
| Duplikat | Lokasi A | Lokasi B |
|---|---|---|
| `SectionTitle` | `feature/profile/ui/ProfileStats.kt:47` | `feature/beatmap/ui/BeatmapDetailSections.kt:209` |
| `SectionDivider` | `feature/profile/ui/ProfileStats.kt:58` | `feature/beatmap/ui/BeatmapDetailSections.kt:220` |
| Blok loading/error dalam `PreviewScreen` | `ProfileScreen.kt` (3 blok) | `BeatmapDetailScreen.kt` (2 blok) |
| Hero cover 300dp + gradient + placeholder | `ProfileHeader.kt:ProfileCover` | `BeatmapDetailSections.kt:DetailCover` |
| Pola aksi header (Refresh/Share/dll) | ProfileScreen | BeatmapDetailScreen |

### Route & link tersebar
- `core/navigation/Routes.kt` — konstanta route.
- `OsuLinkNavHost.kt` — seluruh navigasi.
- URL literal:
  - `BeatmapDetailScreen.kt:75` → `https://osu.ppy.sh/beatmapsets/{id}`
  - `BeatmapDetailSections.kt:57` → `https://assets.ppy.sh/beatmaps/{id}/covers/cover@2x.jpg`
  - `ProfileScreen.kt:243` → `https://osu.ppy.sh/users/{id}`
  - `DashboardScreen.kt:262` → `https://osu.ppy.sh/home/account/edit`
  - `SettingsScreenSections.kt:210,231` → privacy & terms
  - `SettingsScreen.kt:143` → GitHub repo
  - `SkillsFetcher.kt:39` → `https://osuskills.com/user/{name}`
  - `BridgeRepository.kt:120-122` → mirror download
  - `UpdateFeatures/Env.kt:15` → store page

## 4. Target Arsitektur Kotlin

### 4.1 `core/config/Env.kt` menjadi satu sumber

```
object Env {
    // API & auth (tetap)
    const val WORKER_API_BASE_URL = ...
    const val API_BASE_URL = ...
    const val AUTHORIZE_ENDPOINT = ...
    const val TOKEN_ENDPOINT = ...
    const val REDIRECT_URI = ...

    // Web & aset
    const val OSU_WEB = "https://osu.ppy.sh"
    const val OSU_ASSETS = "https://assets.ppy.sh"
    const val AOKAZE_WEB = "https://aokazestudio.zhyllanfyllah.my.id"
    const val GITHUB_REPO = "https://github.com/Aokaze-Studio/OsuLink-Android"
    const val SKILLS_WEB = "https://osuskills.com"

    // Builder link
    fun user(id: Int): String
    fun beatmapset(id: Int): String
    fun beatmapCover(id: Int): String
    fun accountEdit(): String
    fun skillsUser(name: String): String
    val privacyPolicy: String
    val termsOfService: String
    val storePage: String
    val beatmapDownloadMirrors: List<(Int) -> String>

    // Route
    object Routes {
        const val LOGIN, HOME, PROFILE, BEATMAP_DETAIL, LICENSES,
                  CONTRIBUTORS, LANGUAGE_PICKER, SAVED_MAPS, PAIRING
        const val PROFILE_ARG = "userId"
        const val BEATMAP_ARG = "beatmapsetId"
        fun profile(id: Int): String
        fun beatmapDetail(id: Int): String
        fun profilePattern(): String
        fun beatmapPattern(): String
    }
}
```

Lalu `core/navigation/Routes.kt` dihapus; `OsuLinkNavHost` memakai `Env.Routes`.

### 4.2 Paket bersama `ui/components/preview/`

```
PreviewScaffold.kt   // pindahan PreviewScreen + PreviewTopBar
PreviewHero.kt       // cover 300dp, Crop, gradient, placeholder + slot konten bawah
PreviewSection.kt    // SectionTitle, SectionDivider, SectionLabel (satu implementasi)
PreviewState.kt      // PreviewStateHost: Loading / Error+Retry / Content
```

Rencana API:

```
@Composable fun PreviewScaffold(
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    fab: @Composable () -> Unit = {},
    dock: (@Composable BoxScope.() -> Unit)? = null,
    banner: @Composable BoxScope.() -> Unit = {},
    bottomPadding: Dp = 24.dp,
    content: LazyListScope.() -> Unit,
)

@Composable fun PreviewHero(
    imageUrl: String?,
    isProfileStyle: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
)

@Composable fun PreviewStateHost(
    isLoading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable () -> Unit,
)
```

### 4.3 Layar menjadi tipis

- `ProfileScreen`
  - `PreviewStateHost` untuk loading/error (hapus 3 blok PreviewScreen manual).
  - `PreviewScaffold` + `PreviewHero` untuk cover + info user.
  - Section memakai `PreviewSectionTitle/Divider`.
  - Aksi header & FAB tetap.
- `BeatmapDetailScreen`
  - `PreviewStateHost` untuk loading/error (hapus 2 blok manual).
  - `PreviewScaffold` + `PreviewHero` untuk cover + badge/title/artist.
  - Section memakai komponen bersama.
  - Dock, audio, bridge, bookmark tetap.

### 4.4 Navigasi

- `OsuLinkNavHost` hanya memakai `Env.Routes.*`.
- `composable(Env.Routes.profilePattern(), ...)`.
- Hilangkan literal `"${Routes.PROFILE}/{userId}"`.
- Widget/deep link yang membaca route tetap kompatibel (nilai route tidak berubah).

## 5. Urutan Fase

| Fase | Isi | File utama | Verifikasi |
|---|---|---|---|
| 0 | Baseline | — | compile sukses |
| 1 | Env link + route builder; ganti URL literal | `Env.kt`, `OsuLinkNavHost.kt`, `BeatmapDetailScreen.kt`, `ProfileScreen.kt`, `DashboardScreen.kt`, `SettingsScreen*.kt`, `SkillsFetcher.kt`, `BridgeRepository.kt`, `UpdateFeatures/Env.kt` | compile |
| 2 | Satukan section title/divider | `PreviewSection.kt`, `ProfileStats.kt`, `BeatmapDetailSections.kt` | compile |
| 3 | `PreviewHero` bersama | `PreviewHero.kt`, `ProfileHeader.kt`, `BeatmapDetailSections.kt` | compile |
| 4 | `PreviewStateHost` | `PreviewState.kt`, `ProfileScreen.kt`, `BeatmapDetailScreen.kt` | compile |
| 5 | Rapikan `PreviewScaffold` + hapus kode mati | `PreviewScreen.kt` → `PreviewScaffold.kt`, dua layar | compile |
| 6 | XML & strings (nanti) | `strings.xml`, `values-*` | compile + review |

## 6. Kriteria Selesai

- [ ] Tidak ada `https://` di luar `Env` (kecuali komentar/test).
- [ ] Tidak ada literal route di luar `Env.Routes`.
- [ ] Profile & Beatmap memakai `PreviewScaffold`, `PreviewHero`, `PreviewStateHost`, `PreviewSection*` yang sama.
- [ ] Tidak ada perilaku yang berubah: audio, bridge, bookmark, navigasi, banner queue.
- [ ] `./gradlew :app:compileDebugKotlin --offline` sukses di tiap fase.

## 7. Risiko & Mitigasi

| Risiko | Mitigasi |
|---|---|
| Route berubah → deep link/widget rusak | Pertahankan nilai string route persis (`login`, `home`, `profile`, dst). |
| Hero berbeda tinggi/animasi | `PreviewHero` memakai tinggi & gradient yang sama; slot konten dipertahankan. |
| Rekomposisi berubah | Jangan ubah key `items`, state hoisting, atau `LaunchedEffect` yang ada. |
| Refactor terlalu besar sekali jalan | Satu fase satu commit/compile; fase 1 murni mekanis. |

## 8. Yang TIDAK diubah

- `ProfileViewModel`, `BeatmapDetailViewModel`, repository, DTO.
- `getSharedPlayer`, logika audio/progress.
- `BridgeRepository` alur pairing/download/import.
- `BookmarkStore`.
- Desain visual (kecuali pemindahan ke komponen bersama).
