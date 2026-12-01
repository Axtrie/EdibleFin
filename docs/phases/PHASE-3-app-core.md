> **Purpose:** Phase 3 build playbook covering Android project skeleton, Compose navigation, Firestore + DataStore + JSON fallback, Guide, Settings, About, and EN/CEB switching.
> **Owner Agent:** Android Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../CONTRACTS.md](../CONTRACTS.md), [../ANDROID_CLIENT.md](../ANDROID_CLIENT.md), [../DATA_MODEL.md](../DATA_MODEL.md), [../ANDROID_STUDIO_SETUP.md](../ANDROID_STUDIO_SETUP.md)

# PHASE-3: Android App Core

* **Owner Agent:** Android Agent
* **Current Status:** `Done` — All Phase 3 app shell, theme, splash/launcher icon, offline repository, Guide, FishDetail, Settings/Languages/Theme/About, and EN/CEB features are implemented and verified on physical Android hardware (with live Firestore sync remaining optional until `google-services.json` is added).
* **Goal:** Build the offline-capable Jetpack Compose shell, floating bottom navigation, Firestore read-only + DataStore + JSON fallback repository, Fish Guide, Settings screen (with Languages, Theme, About), and EN/CEB language switcher.

## Entry Criteria
- [x] `assets/seed_fish_catalog.json` (`schema_version = 2`) and 10 `fish_*.jpg` drawables bundled in `android-app/`.
- [ ] *(Optional for live Firestore)* Firebase Spark Android app registered (`google-services.json` placed locally; offline builds work without it via conditional Gradle plugin).

## Ordered Tasks (With Dependencies)
1. **Gradle & AppContainer Setup (`Done`):** Configured Compose BOM `2024.12.01`, Material 3, Navigation `2.8.5`, `core-splashscreen:1.0.1`, Firebase Firestore (NO Auth), Kotlinx Serialization, DataStore Preferences, `minSdk = 26`, `targetSdk = 36` (`VERIFY`), adaptive launcher icon (`mipmap-anydpi-v26`), Plus Jakarta Sans font, Solar icons, and `DefaultAppContainer`. *(Depends on: None)*
2. **Data Layer & Offline Fallback (`Done`):** Implemented `FishSpecies`, `FishCategory`, `SeedCatalogLoader` (with load-time validation), `FirestoreDataSource`, `DataStoreCatalogCache`, and `FishRepository` (memory cache → Firestore with 500ms timeout → DataStore cache → `seed_fish_catalog.json`). *(Depends on: Task 1)*
3. **Bilingual Resources & Theme Preferences (`Done`):** Added `res/values/strings.xml` and `res/values-b+ceb/strings.xml` (`VERIFY` API 26 behavior), `LanguagePreferences`, `LanguageManager`, `ThemePreferences` (`System`/`Light`/`Dark`), and transparent `FishPlaceholderImage`. *(Depends on: Task 1)*
4. **Navigation & Screens (`Done`):** Built `MainActivity` (`installSplashScreen()`, `enableEdgeToEdge()`, zero login) opening directly to `HomeScreen` (with cold-start-only shimmer, two-line hero CTA, Edible-only horizontal guide row, and `RefreshIndicator`), `GuideScreen` (swipeable `HorizontalPager` + continuous `SegmentedPillTabs` + zero skeletons + balanced empty search), `FishDetailScreen` (exclusive `Toxic`/`Makahilo` caution chip for *Buriring*), and `SettingsScreen` (`LanguageScreen`, `ThemeScreen`, `AboutScreen` without team roster card) with synchronized `FloatingBottomBar` fade motion. *(Depends on: Tasks 2, 3)*

## Parallel Work Allowed
- Ran in parallel with [PHASE-1](./PHASE-1-data-and-labels.md) and [PHASE-2](./PHASE-2-model-training.md).

## Exit Criteria
- [x] App launches straight to `Home` on physical Android devices with zero login/auth.
- [x] Fresh install in Airplane Mode loads all 10 bundled species in `Home`, `Guide`, and `GuideDetail`.
- [x] EN/CEB switch and ThemeMode (`Automatic`/`Light`/`Dark`) update UI and species profiles live.
