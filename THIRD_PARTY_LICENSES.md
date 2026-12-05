# Lisensi dan Atribusi Pihak Ketiga

Hai👋

Di bawah ini daftar lisensi dan atribusi yang dipakai OsuLink untuk Android. Teks lisensi lengkap dan salinan offline-nya bisa kamu buka di [licenses.html](licenses.html), dan data mentahnya ada di `app/src/main/assets/license.json`.

## Software dan Build Tools

- **androidx.core:core-ktx 1.13.1** — Apache License 2.0; Google LLC / The Android Open Source Project; 2005–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/core)
- **androidx.lifecycle 2.8.6 (runtime-ktx / runtime-compose / viewmodel-compose)** — Apache License 2.0; Google LLC / The Android Open Source Project; 2017–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/lifecycle)
- **androidx.activity:activity-compose 1.9.2** — Apache License 2.0; Google LLC / The Android Open Source Project; 2018–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/activity)
- **androidx.navigation:navigation-compose 2.8.1** — Apache License 2.0; Google LLC / The Android Open Source Project; 2018–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/navigation)
- **Jetpack Compose (compose-bom 2024.09.03: ui / ui-graphics / foundation 1.7.3, material3 1.3.0)** — Apache License 2.0; Google LLC / The Android Open Source Project; 2019–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/compose)
- **androidx.compose.material:material-icons-extended** — Apache License 2.0; Google LLC (Material Design icons); 2014–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/compose-material)
- **OkHttp 4.12.0 (okhttp, logging-interceptor)** — Apache License 2.0; Square, Inc. (Jesse Wilson, Colin White, et al.); 2013–2024. [Sumber](https://square.github.io/okhttp/)
- **Retrofit 2.11.0 (retrofit, converter-kotlinx-serialization)** — Apache License 2.0; Square, Inc.; 2013–2024. [Sumber](https://square.github.io/retrofit/)
- **kotlinx.serialization-json 1.6.3** — Apache License 2.0; JetBrains s.r.o.; 2017–2024. [Sumber](https://github.com/Kotlin/kotlinx.serialization)
- **kotlinx.coroutines (transitive dependency)** — Apache License 2.0; JetBrains s.r.o.; 2017–2024. [Sumber](https://github.com/Kotlin/kotlinx.coroutines)
- **AppAuth-Android 0.11.1 (net.openid:appauth)** — Apache License 2.0; OpenID Foundation / The AppAuth for Android Authors; 2015–2024. [Sumber](https://github.com/openid/AppAuth-Android)
- **androidx.security:security-crypto 1.1.0-alpha06** — Apache License 2.0; Google LLC / The Android Open Source Project; 2018–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/security)
- **Coil 2.7.0 (coil-compose, coil-gif)** — Apache License 2.0; Coil Contributors (Colin White; now Chris Banes et al.); 2019–2024. [Sumber](https://coil-kt.github.io/coil/)
- **androidx.media3:media3-exoplayer 1.4.1** — Apache License 2.0; Google LLC / The Android Open Source Project; 2014–2024. [Sumber](https://developer.android.com/media/media3)
- **Kotlin Standard Library (org.jetbrains.kotlin)** — Apache License 2.0; JetBrains s.r.o.; 2010–2024. [Sumber](https://kotlinlang.org/)
- **com.caverock:androidsvg-aar 1.4** — Apache License 2.0; Paul LeBeau / Cave Rock Software Ltd.; 2013–2020. [Sumber](https://github.com/bigbadaboom/androidsvg)
- **androidx.browser:browser 1.8.0** — Apache License 2.0; Google LLC / The Android Open Source Project; 2018–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/browser)
- **androidx.work:work-runtime-ktx 2.9.1** — Apache License 2.0; Google LLC / The Android Open Source Project; 2018–2024. [Sumber](https://developer.android.com/jetpack/androidx/releases/work)
- **Android Gradle Plugin 8.5.2 (com.android.application) + Kotlin Gradle Plugin 1.9.24** — Apache License 2.0; Google LLC / The Android Open Source Project; 2013–2024. [Sumber](https://developer.android.com/build)

## Aset Pihak Ketiga

- **osu! country flags (derived from Twemoji 14.0.2)** — CC-BY 4.0; Twitter, Inc. / Twemoji contributors; 2012–2022. [Sumber](https://github.com/ppy/osu-resources/blob/master/osu.Game.Resources/Textures/Flags/README.md)
- **osu!lazer assets** — CC BY-NC 4.0; ppy Pty Ltd; 2016. [Sumber](https://github.com/ppy/osu-resources)

Bendera diambil dari osu-resources dan dibuat dari Twemoji 14.0.2. Lisensi asal benderanya CC BY 4.0. Mayoritas aset osu-resources pakai CC BY-NC 4.0; pengecualian dan font punya lisensi masing-masing. Lisensi CC tidak mencakup merek dagang osu! atau ppy.

## Font

- **Comfortaa font (Regular, Bold)** — SIL Open Font License 1.1; The Comfortaa Project Authors; 2011. [Sumber](https://github.com/google/fonts/tree/main/ofl/comfortaa)

## Proyek dan Kode Tambahan

- **osu-stats-signature** — MIT License; solstice23; 2021. [Sumber](https://github.com/solstice23/osu-stats-signature)
- **OsuLink** — GNU Affero General Public License v3.0; Zhyllan Fyllah (Jirankun); 2026. [Teks lisensi](LICENSE.md)

## Catatan

- Apache 2.0, MIT, GNU AGPLv3, CC BY 4.0, CC BY-NC 4.0, dan OFL 1.1 punya kewajiban yang beda-beda; tidak semuanya cuma butuh atribusi.
- Dependency transitif kecil yang ikut lisensi paket induknya tidak selalu saya tulis satu per satu.
- AGP dan Kotlin Gradle Plugin cuma dipakai saat build, bukan runtime APK.

Kalau kamu mau fork, modifikasi, atau pakai ulang proyek ini, jangan lupa ikuti lisensi masing-masing paketnya ya. Kalau ada lisensi yang terlewat atau ada pertanyaan soal atribusi, kabari saya. Salam dev dari Indonesia 🇮🇩
