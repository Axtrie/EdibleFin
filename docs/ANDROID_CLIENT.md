> **Purpose:** Complete Android client architecture, UI toolkit recommendation, implemented project layout, screen specs, English/Cebuano switching, CameraX/preprocessing, edge states, and reference snippets.
> **Owner Agent:** Android Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [PRODUCT.md](./PRODUCT.md), [DATA_MODEL.md](./DATA_MODEL.md), [ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md)

# ANDROID_CLIENT.md — Android App Design (Kotlin)

## 1. UI Toolkit & DI Recommendations
* **UI Toolkit Trade-Off (Compose vs XML):** Jetpack Compose + Material 3 eliminates XML layout/ViewBinding boilerplate, handles loading/result/error state transitions cleanly via `StateFlow`, and makes bilingual UI updates declarative. **Selected:** **Jetpack Compose + Material 3** (`ADR-0006`).
* **Dependency Injection Trade-Off (Manual DI vs Hilt):** Hilt adds annotation-processing build overhead (`ksp`/`kapt` version friction) for a compact app dependency graph. **Selected:** **Manual DI (`AppContainer` / `DefaultAppContainer`)** initialized in `EdibleFinApp.kt`.

---

## 2. Implemented Project Structure (MVVM + Repository, No Login Flow)
App launches via AndroidX `SplashScreen` (`Theme.EdibleFin.Starting`) straight into `Home`.

```text
android-app/app/src/main/
├── AndroidManifest.xml
├── assets/
│   ├── images/                       # logo.png, fish_placeholder_{light,dark}.jpg
│   ├── labels.txt                    # 8-class ML labels (CONTRACTS.md)
│   └── seed_fish_catalog.json        # schema_version = 2 (10 species + 2 categories)
├── res/
│   ├── drawable/                     # fish_*.jpg (10 bundled species photos), ic_solar_*.xml, logo.png
│   ├── drawable-nodpi/               # ic_launcher_foreground.png, ic_splash_logo.png, logo.png, fish_placeholder_{light,dark}.png
│   ├── font/                         # Plus Jakarta Sans weights (regular..extrabold + italic)
│   ├── mipmap-anydpi-v26/            # ic_launcher.xml, ic_launcher_round.xml
│   ├── values/                       # colors.xml, strings.xml (English), themes.xml
│   ├── values-b+ceb/strings.xml      # Cebuano strings (Android BCP-47 resource qualifier)
│   └── values-night/colors.xml       # Dark splash background (#121212)
└── java/com/ediblefin/app/
    ├── EdibleFinApp.kt               # Application subclass, AppContainer init, cold-start skeleton flag
    ├── MainActivity.kt               # ComponentActivity, installSplashScreen(), enableEdgeToEdge(), locale/theme init
    ├── data/
    │   ├── model/                    # FishSpecies.kt, FishCategory.kt, FishModels.kt
    │   ├── local/                    # CatalogDataStore.kt, SeedCatalogLoader.kt, FishAssetMapper.kt, LanguagePreferences.kt, ThemePreferences.kt
    │   ├── remote/                   # FirestoreDataSource.kt (conditional FirebaseApp + PersistentCacheSettings)
    │   ├── ml/                       # TfliteFishClassifier.kt, ImageQualityChecker.kt
    │   └── FishRepository.kt         # Memory -> Firestore (500ms timeout) -> DataStore -> Seed JSON
    ├── di/
    │   └── AppContainer.kt           # AppContainer interface & DefaultAppContainer + ViewModel factories
    └── ui/
        ├── MainScreen.kt             # Top-level shell, AnimatedVisibility FloatingBottomBar + fade scrim, tab tokens
        ├── LanguageManager.kt        # Context configuration locale helper + ProvideLanguageManager
        ├── LanguageState.kt          # ProvideLanguageState, appStringResource(), LocalizedText
        ├── LanguageViewModel.kt      # EN/CEB StateFlow holder
        ├── PreviewSampleData.kt      # Compose @Preview fixtures
        ├── navigation/               # AppNavigation.kt (NavHost, NavMotion, Screen routes), EdibleFinNavGraph.kt
        ├── components/               # CommonComponents.kt (AppLogo, FloatingBottomBar, DarkHeroCard, InfoCard, StatusChip, SegmentedPillTabs, FishCard, FishPlaceholderImage), RefreshIndicator.kt (RefreshIndicator, RotatingLoader), SkeletonComponents.kt
        ├── screens/                  # HomeScreen.kt, IdentifyScreen.kt, FishDetailScreen.kt
        ├── identify/                 # IdentifyViewModel.kt, ResultScreen.kt
        ├── guide/                    # GuideScreen.kt, GuideViewModel.kt
        ├── settings/                 # SettingsScreen.kt, LanguageScreen.kt, ThemeScreen.kt
        ├── about/                    # AboutScreen.kt
        └── theme/                    # AppIcons.kt (Solar icons), Color.kt, Dimens.kt, Shape.kt, Theme.kt, Type.kt
```

*(Note: `assets/ediblefin_mobilenetv2_v1.tflite` will be added to `assets/` once Phase 2 Colab training finishes.)*

---

## 3. Screen-by-Screen Specifications (Implemented)
1. **Splash & Launcher Icon:**
   * Adaptive icon in `mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml` using `drawable-nodpi/ic_launcher_foreground.png` over `#FFFFFF` background.
   * `MainActivity` calls `installSplashScreen()` before `super.onCreate()`, using `Theme.EdibleFin.Starting` (`#F3F3F3` light / `#121212` dark canvas background + `ic_splash_logo`, noting AndroidX Splash Screen follows system light/dark mode prior to Compose rendering).
2. **Home (`HomeScreen`):**
   * Pinned header (`statusBarsPadding()`) displaying `AppLogo(36.dp)` clipped with `CircleShape` + `1.04f` scale so vector edges cut cleanly with zero raster gray outline.
   * **Dark Hero Card (`DarkHeroCard`):** Deep ocean-blue gradient (`heroTop` to `heroBottom`), circular `AppLogo`, two-line headline (*"Know your fish.\nKnow what's safe."* / *"Ilha imong isda.\nIlha ang luwas."*), and white pill **Identify a fish** CTA button.
   * **Fish Guide Row:** Smooth horizontal `LazyRow` displaying **exclusively Edible species** (`guideState?.edibleList`) with "See all" action routing to `Guide`. Cold-start-only shimmer (`FishCardSkeleton`, ~400ms + 150ms fade) tracked via process-level `EdibleFinApp.homeFishRowSkeletonShown` (never re-shown on tab switches, theme/language changes, or pull-to-refresh).
   * **Features Section:** `NumberedRow` highlights for Identification, Information, and Edibility Awareness.
   * **Safety Alert Notice:** Non-dismissible `AwarenessNoticeCard` with megaphone icon.
   * **Pull-to-Refresh:** Custom `RefreshIndicator` using `AppIcons.Loader` (`ic_solar_loader_broken.xml`) rotating proportionally while pulling and spinning continuously (`800ms`/turn) on release (`600ms` min).
3. **Identify (`IdentifyScreen`):**
   * Live **CameraX** preview (`CameraXPreview`) OR selected photo preview (`FishPlaceholderImage` when empty).
   * **Image Tips** card (`NumberedRow` items for lighting, side profile, clean background).
   * Controls: **Capture**, **Upload Photo** (`PickVisualMedia(ImageOnly)`), **Identify**, **Remove**, camera permission denied fallback with **Open Settings**, quality pre-check banner, and pull-to-refresh reset.
4. **Result (`ResultScreen`):**
   * Shows `CenteredLoadingState` (using `RotatingLoader`, zero skeletons) while `TfliteFishClassifier` runs; reports missing-model message cleanly if `.tflite` is not yet bundled (`isModelAvailable()`).
   * Captured photo + bundled reference image (`FishReferenceThumbnail`) side-by-side.
   * Common name, local names (`LocalNameChipsRow`), italicized *Scientific Name*, `StatusChip` (`Edible` green+check vs `Not Recommended (Hazardous)` red+warning), and confidence bar.
   * **Top-3 Alternatives** + **Hazardous-in-Top-3 Caution Banner** ([CONTRACTS.md](./CONTRACTS.md)).
   * Language-selected Description, Habitat, Safety Information, and fixed `DisclaimerCard`.
   * Low-confidence / `unknown_not_in_dataset`: routes to **"Unable to Identify"** card showing Top-3 possibilities and advice to verify with local vendors.
5. **Guide (`GuideScreen` + `FishDetailScreen`):**
   * **Zero skeleton loading** (instant content on tab entry and pull-to-refresh).
   * Live search `OutlinedTextField` across common/local/scientific names (accent-normalized) with clear button and balanced empty-search `InfoCard` (`SolarIcon(AppIcons.Magnifier)` with `padding(bottom = 8.dp)`).
   * **Facebook-style Swipeable Tabs:** 2-page `HorizontalPager` between **Edible** (page 0) and **Not Recommended (Hazardous)** (page 1), synced bidirectionally with `SegmentedPillTabs` via continuous `indicatorBias = pageOffset * 2f - 1f` and independent `LazyGridState` scroll preservation.
   * **`FishDetailScreen`:** 1:1 fish photo card, `FlowRow` status chips (**renders *Buriring*'s `Toxic` / `Makahilo` `StatusChipType.Caution` chip exclusively on Detail**, keeping Home and Guide cards visually balanced), local name chips, Description, Habitat, Safety Info, Verified Source, and fixed `DisclaimerCard`.
6. **Settings (`SettingsScreen`) & Sub-Screens (`LanguageScreen`, `ThemeScreen`, `AboutScreen`):**
   * `SettingsScreen` header includes a round back button returning to `Home`, plus grouped Stoic list cards (`SettingsGroup`, `SettingsRow`, `SettingsDivider`): **Preferences** (`Languages`, `Theme`) and **About** (`About EdibleFin`).
   * `LanguageScreen` switches live between English and Cebuano; `ThemeScreen` switches live between `Automatic`, `Light`, and `Dark`; `AboutScreen` presents scope facts, disclaimer, and solo-developer scope (no team roster card).

### 3.1 Universal Navigation, Motion & Floating Nav Bar
* **Universal Motion (`NavMotion` in `AppNavigation.kt`):**
  * Tab switch fades: `TabFadeOutMs = 90`, `TabFadeInMs = 180` (`scaleIn(0.98f)`).
  * Push / Pop transitions: `PushDurationMs = 280`, `PopDurationMs = 240` (`popExitTransition` slides out 100% horizontally), `FastOutSlowInEasing`.
  * Bottom bar visibility (`AnimatedVisibility`): `BottomBarEnterDelayMs = 200`, `BottomBarEnterDurationMs = 200`, `BottomBarExitDurationMs = 200`.
* **Floating Bottom Bar (`FloatingBottomBar`):** Floating pill bar with 16.dp screen margin, soft shadow, Solar icons, active dot indicator, and 3-stop canvas fade scrim (`Brush.verticalGradient`). Hidden on pushed sub-screens (`Languages`, `Theme`, `About`) and fades back in synchronized with the returning `Settings` screen.
* **Tab Refresh Tokens:** `tabRefreshTokens` in `MainScreen` resets scroll/search filters cleanly on tab entry/re-tap.

---

## 4. English / Cebuano Language Switching & Theme Support
* **Language Support:**
  * Static UI labels live in `res/values/strings.xml` and `res/values-b+ceb/strings.xml` (BCP-47 qualifier).
  * `LanguagePreferences` (`ediblefin_prefs`) persists `"en"` or `"ceb"` synchronously; `LanguageManager` builds locale-configured `Resources` via `createConfigurationContext(...)` and exposes `StateFlow<Language>` to `ProvideLanguageState` / `appStringResource()`.
  * Dynamic fish profile text (`description_en`/`description_ceb`, `habitat_en`/`habitat_ceb`, `safety_info_en`/`safety_info_ceb`, `caution_label_en`/`caution_label_ceb`) is resolved by the UI using the active language.
* **Theme Support:**
  * `ThemePreferences` manages `ThemeMode` (`System`, `Light`, `Dark`) persisted synchronously in `ediblefin_prefs`.
  * Monochrome palette (`EdibleFinColors`, `LightEdibleFinColors`, `DarkEdibleFinColors`) with ocean-blue Hero card gradient (`heroTop` / `heroBottom`) and bundled **Plus Jakarta Sans** typography.

---

## 5. CameraX, Orientation, Preprocessing & Edge States
* **Runtime Permissions:** Requests `CAMERA` only on-demand in `IdentifyScreen`; gallery selection via `PickVisualMedia` requires **zero** storage permissions.
* **Orientation & Preprocessing (`CameraHandler` & `TfliteFishClassifier`):** Applies `ExifInterface` rotation upright → center-crop square → bilinear resize `224x224` → RGB `[-1.0, 1.0]` `Float32` `ByteBuffer` ([CONTRACTS.md](./CONTRACTS.md)).
* **Edge States:**
  * *Low Confidence / Unknown:* Shows `"Unable to Identify"` state with Top-3 and safety reminder.
  * *Missing `.tflite` Asset:* `TfliteFishClassifier.isModelAvailable()` reports missing bundle message cleanly instead of crashing.
  * *Blurry / Dark Image:* `ImageQualityChecker` warns user (`< 224px`, luma `< 30` or `> 240`, Laplacian variance `< 60.0`).
  * *Camera Permission Denied:* Shows rationale + **Open Settings** shortcut + **Upload Photo** fallback.
  * *Firestore Unreachable / Offline:* `FishRepository` falls back to `DataStoreCatalogCache` or `assets/seed_fish_catalog.json`.

---

## 6. Key Implemented Kotlin Components (Reference Snippets)

```kotlin
// MainActivity.kt (ComponentActivity + AndroidX SplashScreen + Edge-to-Edge)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as EdibleFinApp).container
        appContainer.languageManager.applySavedLocale()
        val initialThemeMode = appContainer.themePreferences.readSavedThemeMode()

        setContent {
            val themeMode by appContainer.themePreferences.themeMode.collectAsState(initial = initialThemeMode)
            EdibleFinTheme(themeMode = themeMode) {
                val navController = rememberNavController()
                MainScreen(appContainer = appContainer, navController = navController)
            }
        }
    }
}
```

```kotlin
// data/local/LanguagePreferences.kt (Synced with app's SharedPreferences + Locale flow)
enum class AppLanguage(val tag: String, val label: String) {
    ENGLISH("en", "EN"),
    CEBUANO("ceb", "CEB")
}
```

```kotlin
// data/ml/TfliteFishClassifier.kt
class TfliteFishClassifier(private val context: Context) {
    private var interpreter: Interpreter? = null
    private var labels: List<String> = emptyList()

    fun isModelAvailable(): Boolean = runCatching {
        context.assets.open(BuildConfig.TFLITE_MODEL_FILE).use { true }
    }.getOrDefault(false)

    @Synchronized
    fun initialize() {
        if (interpreter != null) return
        val modelBuffer = FileUtil.loadMappedFile(context, BuildConfig.TFLITE_MODEL_FILE)
        interpreter = Interpreter(modelBuffer, Interpreter.Options().apply { setNumThreads(4) })
        labels = FileUtil.loadLabels(context, BuildConfig.TFLITE_LABELS_FILE)
    }

    fun classify(uprightBitmap: Bitmap): List<PredictionCandidate> {
        initialize()
        val inputBuffer = CameraHandler.bitmapToNormalizedTfliteBuffer(uprightBitmap)
        val output = Array(1) { FloatArray(labels.size) }
        interpreter?.run(inputBuffer, output)

        return output[0].mapIndexed { idx, score ->
            val label = labels.getOrElse(idx) { UNKNOWN_LABEL }
            PredictionCandidate(modelLabel = label, displayName = label, confidence = score)
        }.sortedByDescending { it.confidence }.take(3)
    }
}
```

```kotlin
// data/FishRepository.kt (Memory -> Firestore w/ 500ms timeout -> DataStore -> Seed JSON)
suspend fun getAllSpecies(forceRefresh: Boolean = false): List<FishSpecies> = mutex.withLock {
    if (cachedSpecies.isNotEmpty() && !forceRefresh) return@withLock cachedSpecies
    val remoteSpecies = if (isNetworkAvailable() && FirebaseApp.getApps(context).isNotEmpty()) {
        try {
            withTimeoutOrNull(REMOTE_FETCH_TIMEOUT_MS) {
                firestoreDataSource.fetchAllSpecies().takeIf { it.isNotEmpty() }
            }
        } catch (_: Exception) { null }
    } else null
    // Persists remote fetches to DataStoreCatalogCache; falls back offline to DataStore or SeedCatalogLoader
    ...
}
```
