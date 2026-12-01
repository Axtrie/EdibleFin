> **Purpose:** Keep-a-Changelog formatted change log using version numbers only (strictly zero dates).
> **Owner Agent:** Shared (Append Only under Unreleased)
> **Read First:** [AGENTS.md](./AGENTS.md), [CONTRIBUTING.md](./CONTRIBUTING.md)

# Changelog

All notable changes to EdibleFin are documented in this file using [Keep a Changelog](https://keepachangelog.com/) conventions. **Version numbers only—no calendar dates.**

## [Unreleased]
### Added
- **Android Studio Setup Guide:** Created [docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md) with Windows 11 installation, SDK Platform API 36 & JDK configuration, opening `android-app/`, USB & wireless physical device debugging, emulator setup, Gradle CLI commands, and troubleshooting.
- **Project Governance & Blueprints:** Added [README.md](./README.md), [AGENTS.md](./AGENTS.md), [skills.md](./skills.md), [CONTRIBUTING.md](./CONTRIBUTING.md), [ROADMAP.md](./ROADMAP.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md), technical specs (`docs/*.md`), ADRs (`ADR-0001`–`ADR-0009`), and ordered phase guides (`PHASE-1`–`PHASE-5`).
- **Android App Project (`android-app/`):**
  - Gradle 8.10.2 / AGP 8.7.3 / Kotlin 2.0.21 project with version catalog (`gradle/libs.versions.toml`), `.env.example`-backed `BuildConfig`, conditional `google-services` plugin application, `noCompress += "tflite"`, and R8/ProGuard keep rules (`app/proguard-rules.pro`).
  - Manual DI (`AppContainer` / `DefaultAppContainer`) in `EdibleFinApp`, `MainActivity` (`ComponentActivity` + `installSplashScreen()` + `enableEdgeToEdge()`), and `Theme.EdibleFin.Starting` splash screen (`#F3F3F3` light / `#121212` dark).
  - Adaptive launcher icon (`mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_round.xml`, `drawable-nodpi/ic_launcher_foreground.png`), `drawable-nodpi/ic_splash_logo.png`, and `AppLogo` vector-clipped circular logo (`CircleShape` + `1.04f` interior crop) eliminating edge outline artifacts.
  - Monochrome Stoic theme (`EdibleFinColors`, `LightEdibleFinColors`, `DarkEdibleFinColors`, `ThemePreferences` `System`/`Light`/`Dark`), ocean-blue `DarkHeroCard` gradient, bundled **Plus Jakarta Sans** font family, and **Solar** vector icons (`AppIcons` + `SolarIcon`).
  - Theme-aware transparent fish placeholders (`FishPlaceholderImage` switching between `fish_placeholder_light` and `fish_placeholder_dark`).
  - Bilingual English (`values/strings.xml`) and Cebuano/Bisaya (`values-b+ceb/strings.xml`) switching via `LanguagePreferences`, `LanguageManager`, `LanguageViewModel`, `ProvideLanguageState`, and `appStringResource()`.
  - Offline-first `FishRepository` (session cache → 500ms-guarded `FirestoreDataSource` → `DataStoreCatalogCache` → `SeedCatalogLoader` loading `assets/seed_fish_catalog.json` with load-time validation) plus `isOfflineMode` tracking.
  - Expanded `assets/seed_fish_catalog.json` (`schema_version = 2`) with 2 categories and 10 local species (`bangus`, `tamban_tuloy`, `danggit`, `tulingan`, `mulmul`, `buriring`, `gatasan`, `lionfish`, `taungan`, `mameng`) and bundled `res/drawable/fish_*.jpg` images.
  - 4-tab `FloatingBottomBar` with 3-stop canvas fade scrim (`Home`, `Identify`, `Guide`, `Settings`) and pushed routes (`GuideDetail`, `Result`, `Languages`, `Theme`, `About`) governed by `NavMotion` transitions and `tabRefreshTokens`.
  - Interactive screens: `HomeScreen` (pinned logo header, two-line Hero CTA, cold-start-only shimmer `FishCardSkeleton` via `EdibleFinApp.homeFishRowSkeletonShown`, smooth horizontal Edible-only Fish Guide `LazyRow`, `NumberedRow` features, non-dismissible megaphone safety notice), `IdentifyScreen` (CameraX preview/capture, `PickVisualMedia` gallery picker, `ImageQualityChecker`, EXIF orientation correction, `TfliteFishClassifier` wrapper), `ResultScreen` (`CenteredLoadingState` using `RotatingLoader`, side-by-side preview, confidence bar, Top-3 + hazardous caution banner, `"Unable to Identify"` state, `DisclaimerCard`), `GuideScreen` (Facebook-style swipeable `HorizontalPager` synced with `SegmentedPillTabs`, live search, balanced empty search state), `FishDetailScreen` (`FlowRow` status + `Toxic`/`Makahilo` caution chip for *Buriring*, bilingual description/habitat/safety/source, fixed disclaimer), `SettingsScreen` (with back arrow to Home), `LanguageScreen`, `ThemeScreen`, and `AboutScreen`.
  - Custom broken-loader pull-to-refresh (`RefreshIndicator` using `AppIcons.Loader`) on `HomeScreen`, `IdentifyScreen`, and `GuideScreen`, plus reusable `RotatingLoader` for `Identify`/`Result` analysis.

### Changed
- Removed skeleton loading from `GuideScreen`, `FishDetailScreen`, `ResultScreen`, tab switches, and pull-to-refresh, retaining only the single cold-start shimmer row on `HomeScreen`.
- Fixed `SegmentedPillTabs` pill width to 50% of inner track width with live `HorizontalPager` `indicatorBias` tracking, `Role.Tab` semantics, and non-wrapping `FlowRow` status chips inside `FishCard`.
- Scoped *Buriring* `Toxic` / `Makahilo` caution chip exclusively to `FishDetailScreen` (removed from Home and Guide cards).
- Removed the Research & Development team card from `AboutScreen`.
- Split Home hero headline across two lines (*"Know your fish.\nKnow what's safe."* / *"Ilha imong isda.\nIlha ang luwas."*), balanced Guide empty search icon spacing (`padding(bottom = 8.dp)`), and synchronized `FloatingBottomBar` return fade-in (`NavMotion.BottomBarEnterDelayMs = 200`, `BottomBarEnterDurationMs = 200`) with `SettingsScreen` pop transitions.
- Modernized [README.md](./README.md) with a 10-species dataset summary, confirmed bilingual mandatory disclaimers, and a tabular Repository Map; removed the deferred backlog file and synchronized all Markdown documentation with the 10-species catalog and generic device terminology.

## [0.1.0]
### Added
- Initial planning baseline for EdibleFin (100% on-device TFLite, Jetpack Compose + Material 3, read-only Cloud Firestore Spark + bundled JSON fallback, EN/CEB bilingual support).
