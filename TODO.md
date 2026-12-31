# Aerovex (AgriHawk) — Project Status & TODO

Last updated: **2026-12-31**

## Current Verification Snapshot
- `:app:compileDebugKotlin` — **Passed** (0 errors, 0 warnings)
- `:app:testDebugUnitTest` — **Passed** (22 / 22 tests)
- `:app:lintDebug` — **Passed** (0 errors, 0 code/resource/manifest/icon warnings; 34 dependency/AGP version-update notices remain)
- `:app:assembleDebug` — **Passed** (`app-debug.apk` ~20.1 MiB, down from 26 MB initially)

## GitHub Status
- **Upstream:** `lucifer2059-coder/Aerovex` (`main`)
- **Fork:** `Silver001111/Aerovex` (`main` synced to `d8de24c`)
- **PR #1:** Merged (`d8de24c`) — https://github.com/lucifer2059-coder/Aerovex/pull/1
- **PR #2:** Open (`b60468c`, branch `chore/docs-ci-assets-tests`) — https://github.com/lucifer2059-coder/Aerovex/pull/2

---

## Done

### PR #1 — Fonts, Bug Fixes, Lint Cleanup & Initial Tests (Merged)
- [x] Replaced Latin-only `noto_sans_gujarati.ttf` and `noto_sans_devanagari.ttf` with full Noto Sans **Regular, Medium, and Bold** TTFs (0 missing glyphs for all UI strings in `AgriHawkI18n.kt`) and wired font weights in `Type.kt`.
- [x] Moved `ic_agrihawk_clean.png` and hero image into `res/drawable-nodpi/`.
- [x] Added vector monochrome launcher silhouette (`res/drawable/ic_launcher_monochrome.xml`) and wired `<monochrome>` into both adaptive icons.
- [x] Removed unused `res/values/colors.xml`, 16 unused entries in `res/values/strings.xml`, redundant `android:label` on `<activity>` in `AndroidManifest.xml`, dead helper `TimeUtils.formatRemainingAutoClear`, and 7 unused Kotlin imports.
- [x] Added `TimeUtils.isPartialOrValidTimeHm` so the flight time input does not flash an error while typing valid prefixes (e.g., `08:3`).
- [x] Replaced nested `38.dp` today border `Surface` in `CalendarBottomSheet.kt` with `Modifier.border` directly on the day cell.
- [x] Moved `StackedToastHost` below `AgriHawkTopBar` (fixes overlap) and backed visibility with `MutableTransitionState` + `key(toast.id)` (fixes enter/exit animations).
- [x] Added `TimeUtils.nowIstSnapshot()` so date and time reads never straddle midnight across `AgriHawkViewModel` and `AgriHawkStorage.buildExportJson`.
- [x] Localized `buildExportJson` fields for the active language, localized battery & north-indicator `contentDescription`s, and removed `"48dp"` from `mapSubtitle`.
- [x] Replaced Coil `AsyncImage` + conflicting `aspectRatio` on the local hero image with plain `Image(painterResource(...))` in `OverviewScreen.kt`.
- [x] Replaced deprecated `Icons.Outlined.HelpOutline` with `Icons.AutoMirrored.Outlined.HelpOutline`.
- [x] Moved `modifier` to the first optional parameter in `StatusPill`.
- [x] Migrated all 5 `SharedPreferences.edit()` calls in `AgriHawkStorage.kt` to KTX `prefs.edit { ... }`.
- [x] Commented out unused dependencies in `app/build.gradle.kts` (Room, KSP compilers, Retrofit, OkHttp, Logging Interceptor, Moshi, Coil, Firebase BOM/AI/AppCheck) and changed the commented `firebase-appcheck-debug` line to `debugImplementation`.
- [x] Added `AgriHawkLogicTest.kt` (9 unit tests covering `TimeUtils` and `AgriHawkI18n` across EN/GU/HI).
- [x] Configured local `.gitignore`d `local.properties` and `debug.keystore` so local debug APK builds work out of the box (without altering `signingConfigs`).

### PR #2 — Docs, CI, Assets, Backup Rules & Robolectric Tests (Open)
- [x] Added `README.md` with features, tech stack, local setup (`local.properties`, `debug.keystore`), Gradle commands, project structure, and contributing steps.
- [x] Added `.github/workflows/ci.yml` to run `compileDebugKotlin`, `testDebugUnitTest`, and `lintDebug` on pushes and PRs to `main` (uploads lint/test reports).
- [x] Added `.github/pull_request_template.md`.
- [x] Converted `img_field_hero_1798703492889.jpg` (1024 KB) to `img_field_hero.webp` (201 KB) and updated `OverviewScreen.kt`.
- [x] Downscaled `ic_agrihawk_clean.png` from `1024×1024` (644 KB) to `512×512` (195 KB).
- [x] Applied rounded-square alpha masks to all 5 legacy `mipmap-*/ic_launcher.png` icons (cleared the last 5 `IconLauncherShape` lint warnings).
- [x] Explicitly included `agrihawk_local_store.xml` in `backup_rules.xml` and `data_extraction_rules.xml`.
- [x] Added `AgriHawkStorageTest.kt` (5 Robolectric tests) and `AgriHawkViewModelTest.kt` (6 Robolectric tests).
- [x] Fixed a trailing-garbage JSON parsing bug caught by `AgriHawkStorageTest` (`org.json.JSONArray("[]nope")` silently returned `[]`) using strict `JSONTokener` helpers in `AgriHawkStorage.kt`.

---

## Remaining — Left for Lucifer to Decide

- [ ] **Choose a `LICENSE`** — decide which license to add (e.g., MIT vs. Apache-2.0); currently all-rights-reserved despite being public.
- [ ] **Permanent identifiers / naming** — decide whether to rename `com.example`, `com.aistudio.agrihawk.qxmrtk`, and `Theme.MyApplication` to a permanent reverse-domain ID, and whether to clarify/unify the `Aerovex` (repo) vs. `AgriHawk` (app) naming.
- [ ] **Release signing, R8 & major upgrades**
  - Configure release signing secrets (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) in GitHub Actions instead of sharing keystores manually.
  - Enable `isMinifyEnabled = true` and `isShrinkResources = true` for `release` builds (with tested ProGuard/R8 rules in `app/proguard-rules.pro`).
  - Plan and test upgrades for the remaining 34 dependency/AGP/Gradle version-update lint notices (`GradleDependency` × 23, `NewerVersionAvailable` × 9, `AndroidGradlePluginVersion` × 2).
- [ ] **Real `Inter` font weights** — download and bundle `Inter` Medium, SemiBold, and Bold weights (or a variable `Inter` TTF); currently `inter.ttf` is Regular-only for all weights in `Type.kt`.

---

## Remaining — Future Improvements & Nice-to-Haves

### Repo Hygiene
- [ ] Merge PR #2 once reviewed and delete the merged `chore/docs-ci-assets-tests` branch on the fork.
- [ ] Update GitHub repo description/topics (`android`, `jetpack-compose`, `kotlin`, `agritech`, `drone`) and add screenshots (EN/GU/HI) to `README.md`.
- [ ] Enable branch protection on `main` (require CI + PR review) and publish a tagged GitHub Release with an installable APK when ready.
- [ ] Decide whether `debug.keystore` should stay required as-is for AI Studio compatibility or fall back to Android's default debug keystore when missing locally.

### Codebase & Testing
- [ ] Prune unused entries from `gradle/libs.versions.toml` and remove unused Gradle plugins (`google-services`, `secrets`, `ksp`) + `.env.example` if Firebase/Gemini/KSP won't be used.
- [ ] Add Compose UI tests using the existing `testTag`s across `OverviewScreen`, `MapScreen`, `ScanLogScreen`, `CalendarBottomSheet`, and `HelpBottomSheet`.
- [ ] Add Compose `@Preview` functions (so UI can be previewed without an emulator on lower-RAM PCs) and consider a dark theme for early-morning/dusk field use.
- [ ] Decide on one long-term i18n strategy (keep `AgriHawkI18n.kt` for live in-app switching, or migrate to Android `values-gu/` and `values-hi/` resources).
- [ ] Test installing and running `app-debug.apk` on a physical Android phone (since the emulator is too heavy for 7.5 GiB RAM).

### Product / Architecture
- [ ] Abstract mock data (`DroneTelemetry`, `defaultZones()`, `defaultChecklist()`, `defaultScanLogs()`) behind a `FieldRepository` interface so real drone telemetry (MAVLink / MQTT / REST / Firebase) can be plugged in later without rewriting the UI or ViewModel.
- [ ] If real GPS polygons are needed, consider replacing the static `Canvas` parcel map with an offline-capable map engine (e.g., MapLibre).
- [ ] If Gemini API, location, camera, or live telemetry are added later, keep API keys server-side (not bundled in the APK), handle offline/stale telemetry states, and add a privacy note.

