# Android Build & Testing Guide — The Boy & Nimo: Lost in the Jungle

## Project Overview
- **Engine:** Kotlin `2.0.21` + LibGDX `1.13.1` + `gdx-freetype`
- **Targets:** `minSdk = 29` (Android 10+), `targetSdk = 35`, `compileSdk = 35`
- **Orientation:** Landscape (`sensorLandscape`), immersive edge-to-edge cutout handling (`shortEdges`)
- **Offline Architecture:** Zero `INTERNET` permission, zero analytics, zero ads/IAP

## Opening & Building in Android Studio
1. Open Android Studio (**Ladybug / 2024.2+**) with **JDK 17** and Android SDK Platform 35 installed.
2. Select **Open** and choose the `/android/` directory (not the outer web-book root directory).
3. Allow Gradle sync (`8.9` + AGP `8.7.3`) to fetch dependencies and invoke the `:android:copyAndroidNatives` task (`armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`).

## Command Line Build Commands (Inside `/android/`)
If Gradle wrapper JAR is generated locally via `gradle wrapper --gradle-version 8.9` (or run through Android Studio's embedded Gradle):
```bash
# Run core unit tests (ArabicShaperTest, SaveAndInventoryTest, PuzzleAndHintTest)
./gradlew :core:test

# Build debug APK (copies LibGDX .so natives automatically)
./gradlew :android:assembleDebug

# Install directly to connected Android 10+ device / emulator
./gradlew :android:installDebug
```

## Release Play Store Bundle (`.aab`) / Signed APK
1. Create a release upload keystore cleanly outside version control:
   ```bash
   keytool -genkey -v -keystore boyandnimo-upload.jks -keyalg RSA -keysize 2048 -validity 10000 -alias boyandnimo
   ```
2. Configure signing properties in `~/.gradle/gradle.properties` (never commit secrets into the repo) and wire `signingConfigs` in `/android/android/build.gradle.kts`.
3. Build release bundle with R8 shrinking enabled (`isMinifyEnabled = true`, `proguard-rules.pro` preserves LibGDX JNI/JSON reflection classes):
   ```bash
   ./gradlew :android:bundleRelease
   ```
4. Play Store app icon asset is prepared at `android/android/src/main/assets/generated/icons/playstore_icon_512.png` (512×512 PNG), with adaptive/legacy mipmaps under `android/android/src/main/res/mipmap-*`.

## Verification Note
The workspace container used to author this codebase provides Linux/Node/Python/ImageMagick/FFmpeg tools without JDK, Gradle, Android SDK, or `adb`. Therefore:
- Core unit tests, Gradle sync, APK compilation, and live HarfBuzz `AndroidTextBridge` Arabic rendering **must be verified locally** in Android Studio / Android 10+ hardware.
