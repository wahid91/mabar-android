# Mabar — RC Adventure (Android TWA App)

Proyek aplikasi Android berbasis **Trusted Web Activity (TWA)** menggunakan Google **`androidbrowserhelper:2.5.0`** untuk menjalankan [https://mabar-rc.ai.studio/](https://mabar-rc.ai.studio/) sebagai aplikasi Android native — dengan **dukungan penuh Login Google (`signInWithGoogle` / Firebase Auth)**.

## Kenapa Trusted Web Activity (TWA)?

- **Login Google 100% Berfungsi**: Berbeda dengan WebView biasa yang diblokir Google (`403: disallowed_useragent`), TWA berjalan menggunakan engine **Google Chrome asli** di perangkat pengguna sehingga proses login Google aman, mulus, dan langsung mengenali sesi Google yang sudah login di HP.
- **Full-Screen Native Experience**: Setelah file `assetlinks.json` dipasang di server web, address bar browser **hilang sepenuhnya** dan aplikasi tampil full-screen seperti aplikasi native.
- **Splash Screen & Branding Resmi**: Logo resmi Mabar RC, latar `#0B111F`, ikon adaptif (`mipmap-*` + monochrome Android 13+), dan orientasi **portrait**.
- **Otomatis Ikut Update Website**: Setiap perubahan di `https://mabar-rc.ai.studio/` langsung tersedia tanpa perlu rebuild APK.
- **Upload Foto, WhatsApp, `tel:`, Google Maps, Clipboard**: Semuanya berjalan native lewat engine Chrome.
- **Fallback Aman (`customtabs`)**: Jika Chrome bukan browser utama, tetap membuka lewat Custom Tabs — tidak jatuh ke WebView agar Login Google tetap berfungsi.

## Struktur Proyek

```text
Android Mabar/
├── .github/workflows/build-apk.yml     # Build APK + tampilkan SHA-256 otomatis
├── digital-asset-links/
│   └── assetlinks.json                 # Template untuk server web (.well-known/assetlinks.json)
├── app/
│   ├── build.gradle.kts                # Konfigurasi modul & placeholder URL/host
│   ├── proguard-rules.pro              # Aturan R8/ProGuard untuk build release
│   └── src/main/
│       ├── AndroidManifest.xml         # Konfigurasi TWA LauncherActivity & autoVerify
│       └── res/                        # Ikon adaptif, logo splash, warna, strings, filepaths
├── gradle/
│   ├── libs.versions.toml              # Katalog versi (androidbrowserhelper 2.5.0)
│   └── wrapper/gradle-wrapper.properties
├── twa-manifest.json                   # Konfigurasi kompatibel Bubblewrap CLI
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

## Langkah 1 — Build File `.apk`

> **Catatan lingkungan saat ini**: Komputer ini belum memiliki JDK / Android SDK / Gradle terpasang, jadi file `.apk` belum dikompilasi langsung dari sini.

### Opsi A — Android Studio (Direkomendasikan)
1. Buka folder **`Android Mabar`** di [Android Studio](https://developer.android.com/studio).
2. Tunggu proses **Gradle Sync** selesai (otomatis mengunduh Gradle 8.10.2 & SDK 35).
3. Pilih **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   - Lokasi APK debug: `app/build/outputs/apk/debug/app-debug.apk`.
4. Untuk rilis Play Store / distribusi publik: **Build → Generate Signed Bundle / APK...** (simpan file keystore dengan aman!).

### Opsi B — GitHub Actions (Tanpa Install SDK)
1. Push folder ini ke repository GitHub Anda.
2. Buka tab **Actions** → pilih workflow **Build Android TWA APK**.
3. Setelah selesai:
   - Unduh file **`mabar-rc-twa-debug-apk`** dari bagian **Artifacts**.
   - Salin nilai **SHA-256 Fingerprint** yang otomatis dicetak pada halaman **Summary** workflow.

## Langkah 2 — Pasang `assetlinks.json` (Agar Tampil Full-Screen Tanpa Address Bar)

> **Tanpa langkah ini pun Login Google sudah langsung berfungsi 100%** — hanya saja akan muncul bar tipis URL di bagian atas layar. Pasang file berikut agar bar tersebut hilang total dan aplikasi terasa 100% native.

Saat ini `https://mabar-rc.ai.studio/.well-known/assetlinks.json` masih mengembalikan halaman HTML SPA (`index.html`). Gunakan template di [digital-asset-links/assetlinks.json](digital-asset-links/assetlinks.json):

### 1. Ambil SHA-256 Fingerprint APK Anda
Jalankan perintah berikut pada komputer yang memiliki JDK/Android Studio (atau lihat Summary di GitHub Actions):

```bash
# Untuk Debug APK:
keytool -printcert -jarfile app/build/outputs/apk/debug/app-debug.apk | grep SHA256

# Untuk Release Keystore:
keytool -list -v -keystore android.keystore -alias mabar-release | grep SHA256
```

*(Jika menerbitkan lewat Google Play Store dengan Play App Signing, gunakan SHA-256 dari **Play Console → Setup → App integrity → App signing key certificate**.)*

### 2. Sajikan File di Server Website (`https://mabar-rc.ai.studio/.well-known/assetlinks.json`)
Karena server situs Anda berjalan di **Express**, pastikan route `.well-known/assetlinks.json` diletakkan **sebelum** fallback `app.get('*', ...)` yang mengembalikan `index.html`:

```js
app.get('/.well-known/assetlinks.json', (_req, res) => {
  res.setHeader('Content-Type', 'application/json');
  res.send([
    {
      relation: ['delegate_permission/common.handle_all_urls'],
      target: {
        namespace: 'android_app',
        package_name: 'id.mabar.rcadventure',
        sha256_cert_fingerprints: ['SHA256_RELEASE_ANDA'],
      },
    },
    {
      relation: ['delegate_permission/common.handle_all_urls'],
      target: {
        namespace: 'android_app',
        package_name: 'id.mabar.rcadventure.debug',
        sha256_cert_fingerprints: ['SHA256_DEBUG_ANDA'],
      },
    },
  ]);
});
```

### 3. Verifikasi
Setelah di-deploy, buka di browser:
- `https://mabar-rc.ai.studio/.well-known/assetlinks.json` → harus mengembalikan JSON dengan `Content-Type: application/json` (bukan HTML).
- Uji lewat [Digital Asset Links Tester Google](https://developers.google.com/digital-asset-links/tools/generator).
- Install ulang APK di HP Android — address bar Chrome akan hilang otomatis!

## Mengubah Konfigurasi
- **URL / Host / FileProvider**: Edit `manifestPlaceholders` di [app/build.gradle.kts](app/build.gradle.kts).
- **Nama aplikasi**: Edit `app_name` di [app/src/main/res/values/strings.xml](app/src/main/res/values/strings.xml).
- **Package ID**: Edit `namespace` dan `applicationId` di [app/build.gradle.kts](app/build.gradle.kts), `twa-manifest.json`, dan `assetlinks.json`.
