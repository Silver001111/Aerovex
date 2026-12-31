# Aerovex — AgriHawk

**AgriHawk** is an Android companion app for autonomous agricultural drone field monitoring in Ahmedabad, Gujarat (IST), built with **Kotlin** and **Jetpack Compose (Material 3)**.

> **Current status:** All telemetry, field zones, checklist items, and initial scan logs use local **mock/sample data** persisted in `SharedPreferences` (`org.json`). There is no live drone backend, Gemini API integration, or network permission yet.

## Features

- **Overview** — Drone battery and telemetry card (battery reserve, signal, GPS lock, wind, altitude), strict 24-hour IST flight window scheduler with quick presets (`06:30`, `08:00`, `12:30`, `16:30`), 2-month calendar bottom sheet, and drone-only field checklist with 24-hour auto-clear.
- **Map** — Custom Compose `Canvas` vector parcel map for Zones A, B, and C with pulsing selection pins, crop/moisture/NDVI metrics, anomaly notes, and one-tap GPS coordinate copy.
- **Log** — Chronological scan log KPIs, Quick Scan logging for the selected zone, and localized JSON report export/share.
- **Multilingual UI** — Live in-app switching across **English (`EN`)**, **Gujarati (`ગુ`)**, and **Hindi (`हि`)** using bundled Noto Sans Gujarati and Noto Sans Devanagari fonts (Regular, Medium, Bold).
- **Adaptive layout** — Bottom navigation bar on phones and side `NavigationRail` on screens `>= 700.dp`.

## Tech Stack

- Kotlin `2.4.21` / AGP `9.1.1` / Gradle `9.3.1`
- Jetpack Compose BOM `2026.06.01`, Material 3, Edge-to-Edge UI
- `ViewModel` + `StateFlow` + Coroutines
- `SharedPreferences` + `org.json` local persistence
- JUnit 4 + Robolectric `4.16.1`

## Local Setup & Commands

### Prerequisites
- Android SDK with `platforms/android-37.0` and `build-tools/36.0.0`
- JDK 17–25 (Android Studio JBR works out of the box)

### First-time local config
Both files below are `.gitignore`d and must exist locally to assemble a signed debug APK:

1. **`local.properties`** (or set `ANDROID_HOME`):
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```
2. **`debug.keystore`** (expected by `signingConfigs.debugConfig` in `app/build.gradle.kts`):
   ```bash
   keytool -genkeypair -v -keystore debug.keystore \
     -storepass android -alias androiddebugkey -keypass android \
     -keyalg RSA -keysize 2048 -validity 10000 \
     -dname "CN=Android Debug,O=Android,C=US"
   ```

> **Release builds** require `KEYSTORE_PATH` (or `my-upload-key.jks`), `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables.

### Build, test & lint
```bash
./gradlew compileDebugKotlin   # Compile Kotlin sources
./gradlew testDebugUnitTest    # Run JVM + Robolectric unit tests
./gradlew lintDebug            # Run Android Lint (app/build/reports/lint-results-debug.html)
./gradlew assembleDebug        # Build app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt               # Edge-to-edge host, navigation shell, clipboard & share helpers
├── data/
│   ├── Models.kt                 # Immutable UI state & domain models
│   ├── TimeUtils.kt              # Strict 24-hour IST date/time helpers & calendar grid builder
│   ├── AgriHawkI18n.kt           # EN / GU / HI string tables & localization helpers
│   └── AgriHawkStorage.kt        # SharedPreferences JSON persistence & export builder
└── ui/
    ├── AgriHawkViewModel.kt      # State management, clock ticker, 24h auto-clear, toasts
    ├── components/               # Top bar, bottom bar, rail, toast host, bottom sheets
    ├── screens/                  # OverviewScreen, MapScreen, ScanLogScreen
    └── theme/                    # Material 3 colors, shapes, bundled typography
```

## Contributing

1. Fork this repository and create a feature branch from `main`.
2. Run `./gradlew compileDebugKotlin testDebugUnitTest lintDebug` before opening a Pull Request.
3. Keep keystores, `.env`, and `local.properties` out of commits.

