---------------------------------------------------------------------
DAFTAR LISENSI PAKET PIHAK KETIGA
OsuLink (Android Native — Jetpack Compose + Material 3)
---------------------------------------------------------------------

Daftar ini mencantumkan nama paket (dependency), jenis lisensi,
pemilik/hak cipta paket, dan tahun lisensi dibuat. Lisensi lengkap
tiap paket tersedia di sumber resmi masing-masing.

---------------------------------------------------------------------
RUNTIME DEPENDENCIES
---------------------------------------------------------------------

[1] androidx.core:core-ktx 1.13.1
    Lisensi : Apache License 2.0
    Pemilik : Google LLC / The Android Open Source Project
    Tahun   : 2005–2024

[2] androidx.lifecycle (lifecycle-runtime-ktx, -runtime-compose,
    -viewmodel-compose) 2.8.6
    Lisensi : Apache License 2.0
    Pemilik : Google LLC / The Android Open Source Project
    Tahun   : 2017–2024

[3] androidx.activity:activity-compose 1.9.2
    Lisensi : Apache License 2.0
    Pemilik : Google LLC / The Android Open Source Project
    Tahun   : 2018–2024

[4] androidx.navigation:navigation-compose 2.8.1
    Lisensi : Apache License 2.0
    Pemilik : Google LLC / The Android Open Source Project
    Tahun   : 2018–2024

[5] Jetpack Compose (compose-bom 2024.09.03 → ui / ui-graphics /
    foundation 1.7.3, material3 1.3.0)
    Lisensi : Apache License 2.0
    Pemilik : Google LLC / The Android Open Source Project
    Tahun   : 2019–2024

[6] androidx.compose.material:material-icons-extended
    (ikon Material Design)
    Lisensi : Apache License 2.0
    Pemilik : Google LLC (Material Design icons)
    Tahun   : 2014–2024

[7] OkHttp 4.12.0 (com.squareup.okhttp3:okhttp,
    com.squareup.okhttp3:logging-interceptor)
    Lisensi : Apache License 2.0
    Pemilik : Square, Inc. (Jesse Wilson, Colin White, dkk.)
    Tahun   : 2013–2024

[8] Retrofit 2.11.0 (com.squareup.retrofit2:retrofit,
    com.squareup.retrofit2:converter-kotlinx-serialization)
    Lisensi : Apache License 2.0
    Pemilik : Square, Inc.
    Tahun   : 2013–2024

[9] kotlinx.serialization-json 1.6.3
    (org.jetbrains.kotlinx:kotlinx-serialization-json)
    Lisensi : Apache License 2.0
    Pemilik : JetBrains s.r.o.
    Tahun   : 2017–2024

[10] kotlinx.coroutines (dependency transitif, dipakai langsung
     untuk coroutine/flow)
     Lisensi : Apache License 2.0
     Pemilik : JetBrains s.r.o.
     Tahun   : 2017–2024

[11] AppAuth-Android 0.11.1 (net.openid:appauth)
     Lisensi : Apache License 2.0
     Pemilik : OpenID Foundation / The AppAuth for Android Authors
     Tahun   : 2015–2024

[12] androidx.security:security-crypto 1.1.0-alpha06
     (Enkripsi token via Android Keystore)
     Lisensi : Apache License 2.0
     Pemilik : Google LLC / The Android Open Source Project
     Tahun   : 2018–2024

[13] Coil 2.7.0 (io.coil-kt:coil-compose, io.coil-kt:coil-gif)
     Lisensi : Apache License 2.0
     Pemilik : Coil Contributors (dibuat oleh Colin White;
               kini dikelola Chris Banes dkk.)
     Tahun   : 2019–2024

[14] androidx.media3:media3-exoplayer 1.4.1
     (pemutar audio preview, penerus ExoPlayer)
     Lisensi : Apache License 2.0
     Pemilik : Google LLC / The Android Open Source Project
     Tahun   : 2014–2024

[15] Kotlin Standard Library (org.jetbrains.kotlin)
     Lisensi : Apache License 2.0
     Pemilik : JetBrains s.r.o.
     Tahun   : 2010–2024

[16] androidx.browser:browser 1.8.0
     (Custom Tabs — halaman web in-app)
     Lisensi : Apache License 2.0
     Pemilik : Google LLC / The Android Open Source Project
     Tahun   : 2018–2024

[17] androidx.work:work-runtime-ktx 2.9.1
     (refresh widget berkala)
     Lisensi : Apache License 2.0
     Pemilik : Google LLC / The Android Open Source Project
     Tahun   : 2018–2024

[18] com.caverock:androidsvg-aar 1.4
     (render SVG → Bitmap untuk widget signatur)
     Lisensi : Apache License 2.0
     Pemilik : Paul LeBeau / Cave Rock Software Ltd.
     Tahun   : 2013–2020

[19] Android Gradle Plugin 8.5.2 + Kotlin Gradle Plugin 1.9.24
     (build-time, tidak ikut di APK)
     Lisensi : Apache License 2.0
     Pemilik : Google LLC / JetBrains s.r.o.
     Tahun   : 2013–2024

[20] osu-lazer assets and strings
     Lisensi : MIT License
     Pemilik : ppy Pty Ltd
     Tahun : 2025

[21] osu-stats-signature
     Lisensi : MIT License
     Pemilik : solstice23
     Tahun : 2021

[22] OsuLink
    Lisensi : MIT License
    Pemilik : Zhyllan Fyllah (Jirankun)
    Tahun : 2026

---------------------------------------------------------------------
ASSET PIHAK KETIGA (di-bundle di app/src/main/assets)
---------------------------------------------------------------------

[23] Twemoji 14.0.2 — bendera negara
     (app/src/main/assets/icon/Flags/*.png)
     Lisensi : CC-BY 4.0
     Pemilik : Twitter, Inc. / Twemoji contributors
     Tahun   : 2012–2022
     Catatan : digenerate dari aset Twemoji via
               app/src/main/assets/icon/Flags/osu_flags.sh

---------------------------------------------------------------------
CATATAN
---------------------------------------------------------------------
- Semua lisensi di atas adalah lisensi permisif (boleh dipakai,
  dimodifikasi, dan didistribusikan ulang dengan mencantumkan
  pemberitahuan hak cipta — inilah file pemberitahuan tersebut).
- Aset dalam folder app/src/main/assets (medal, ikon) diambil dari
  osu!lazer (ppy/osu) — lisensi MIT — dan dari osu! (game),
  digunakan untuk keperluan tampilan non-komersial.
- Bendera negara (app/src/main/assets/icon/Flags) digenerate dari
  Twemoji 14.0.2 — CC-BY 4.0 (lihat entri [23] di atas).
- Daftar ini sudah dicocokkan dengan dependency yang benar-benar
  di-resolve: `./gradlew :app:dependencies --configuration
  releaseRuntimeClasspath` (transitive kecil seperti okio, androidx
  annotation/collection tidak dicantumkan satu per satu karena memakai
  lisensi yang sama dengan paket induknya).
- Font & ikon Material Design: Apache License 2.0 (Google LLC).
