# Build & Rilis Android lewat GitHub Actions

Dokumen ini menjelaskan alur CI/CD Android OsuLink. Semuanya ada di dalam repo
supaya bisa diatur lewat Secrets tanpa menyimpan keystore.

## File yang terlibat

| File | Fungsi |
| --- | --- |
| `.github/workflows/android.yml` | CI manual: build debug APK saat dijalankan dari tab Actions. Tidak menandatangani dan tidak membuat release. |
| `.github/workflows/android-release.yml` | Rilis manual: build APK release bertanda tangan lalu menerbitkan GitHub Release. |
| `.github/release.yml` | Kategori catatan rilis dari pull request/kontributor. |
| `scripts/release-notes.mjs` | Membuat, menggabungkan, dan memverifikasi blok catatan commit. |
| `app/build.gradle.kts` | Membaca `SIGN_KEY`, `SIGN_ALIAS`, `SIGN_KEY_PASS`, `SIGN_STORE_PASS` dari environment. |

## Secret yang wajib diisi

Buka **Settings → Secrets and variables → Actions → New repository secret**.

| Nama secret | Isi |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | File `.keystore` / `.jks` yang di-encode base64 menjadi **satu baris**. |
| `SIGN_ALIAS` | Alias key di dalam keystore. |
| `SIGN_KEY_PASS` | Password key (bukan password keystore). |
| `SIGN_STORE_PASS` | Password keystore. |

Membuat base64 satu baris:

```bash
# Linux
base64 -w0 osulink-release.jks > keystore.b64

# macOS
base64 -i osulink-release.jks | tr -d '\n' > keystore.b64
```

Lalu salin seluruh isi `keystore.b64` ke secret `ANDROID_KEYSTORE_BASE64`.
Workflow menulisnya kembali ke file sementara di runner, jadi keystore tidak
pernah masuk repo.

> Ingin memakai Environment GitHub (mis. `release`)? Buat environment tersebut
> di **Settings → Environments**, pindahkan keempat secret ke environment itu,
> lalu tambahkan `environment: release` pada job `release` di
> `.github/workflows/android-release.yml`. Tanpa environment, secret level repo
> sudah cukup.

## Cara merilis

Tidak ada build otomatis dari commit, push, PR, atau tag. Rilis hanya berjalan
saat Anda menekan tombol run.

1. Buka **Actions → Android Release → Run workflow**.
2. Pilih branch/commit, lalu isi versi tanpa awalan `v` (mis. `0.2.0`).
3. Isi `version_code` hanya kalau ingin menimpa perhitungan otomatis.
4. Klik **Run workflow**.

Workflow akan:

1. Menghitung `VERSION_NAME=0.2.0` dan `VERSION_CODE=10200`.
2. Men-decode keystore dari secret.
3. Menjalankan `./gradlew :app:assembleRelease` dengan signing dari environment.
4. Memverifikasi tanda tangan memakai `apksigner verify --print-certs`.
5. Mengunggah `OsuLink-0.2.0-10200.apk` + `.sha256` ke GitHub Release
   `v0.2.0`.
6. Menulis catatan PR/kontributor dan blok catatan commit, lalu memverifikasi
   blok itu lewat `github-actions[bot]`.

Tag `v0.2.0` dibuat otomatis pada commit yang dipilih saat workflow berjalan.

### Aturan version code

`VERSION_CODE = major * 10000 + minor * 100 + patch`

Contoh: `1.4.2` → `10402`. Nilai ini deterministik supaya pembaruan sideload
tidak salah urutan. Kalau perlu melompati angka, isi manual lewat input
`version_code` pada workflow_dispatch, atau ubah `APP_VERSION_CODE` di
`gradle.properties` untuk build lokal.

## Catatan rilis: PR, commit, dan verifikasi bot

Workflow menggabungkan dua bagian:

1. **Catatan PR/kontributor** dari endpoint `releases/generate-notes` GitHub,
   dikelompokkan lewat `.github/release.yml`.
2. **Blok Catatan Commit** dari `scripts/release-notes.mjs`, berisi hash pendek,
   judul commit, penulis, tanggal, dan tautan ke commit. Rentangnya adalah
   commit sejak tag rilis sebelumnya.

Blok commit memakai penanda HTML. Saat workflow dijalankan ulang, hanya blok itu
yang diganti; teks manual di luar blok tetap. Setelah release diterbitkan,
langkah verifikasi membaca body release dan memastikan setiap hash commit ada.
Kalau ada yang hilang, workflow gagal. Baris verifikasi ditulis oleh
`github-actions[bot]`.

Atur pengelompokan PR lewat `.github/release.yml`:

- Beri label `feature`, `enhancement`, `bug`, `ui`, `docs`, dan seterusnya
  pada PR.
- Label `ignore-for-release` / `dependencies` tidak akan ditampilkan.
- PR dari `dependabot`, `renovate`, dan `github-actions` dikecualikan.

Supaya hasilnya rapi, biasakan judul PR deskriptif, misalnya
`Perbaiki grid skin yang bergeser di layar kecil`.

## Build lokal dengan signing yang sama

```bash
export SIGN_KEY=/path/keystore.jks
export SIGN_ALIAS=osulink
export SIGN_KEY_PASS='...'
export SIGN_STORE_PASS='...'

./gradlew :app:assembleRelease \
  -PAPP_VERSION_NAME=0.2.0 \
  -PAPP_VERSION_CODE=10200
```

Tanpa keempat environment variable tersebut, build release tetap berjalan
tetapi APK-nya **unsigned** (tidak bisa dipasang sampai ditandatangani ulang).

## Pemecahan masalah

- **`Secret ANDROID_KEYSTORE_BASE64 belum diisi`** → secret belum dibuat atau
  masih ada baris baru saat menempel. Encode ulang dengan `base64 -w0`.
- **`Keystore was tampered with, or password was incorrect`** →
  `SIGN_STORE_PASS` salah, atau file base64 terpotong.
- **`Cannot recover key`** → `SIGN_KEY_PASS` atau `SIGN_ALIAS` salah.
- **`SigningConfig "release" is missing`** → salah satu dari empat environment
  variable kosong. Workflow release sudah mengecek ini lebih dulu.
- **Release sudah ada** → workflow mengunggah ulang aset dengan `--clobber`
  dan memperbarui blok Catatan Commit. Teks manual di luar blok tetap.
