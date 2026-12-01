> **Purpose:** Unit tests, Compose UI tests, build/lint verification status, manual test cases, unseen market field-test protocol, and Android device performance checks.
> **Owner Agent:** QA Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [ML_PIPELINE.md](./ML_PIPELINE.md), [ANDROID_CLIENT.md](./ANDROID_CLIENT.md)

# TESTING_EVALS.md — Testing & Evaluation Plan

All ML acceptance targets (`>= 85%` accuracy, `>= 0.83` macro F1, `0%` Hazardous-as-Edible target, `< 10%` *Tulingan*/*Tanigue* cross-confusion) are defined in [ML_PIPELINE.md](./ML_PIPELINE.md).

---

## 1. Automated Build, Lint & Test Status

### Verified Build & Static Checks (Current Codebase)
* **`.\gradlew.bat compileDebugKotlin`:** Passes with 0 errors.
* **`.\gradlew.bat assembleDebug`:** Builds `android-app/app/build/outputs/apk/debug/app-debug.apk`.
* **`.\gradlew.bat lintDebug`:** Passes with 0 errors.
* **`.\gradlew.bat testDebugUnitTest`:** Task completes (`NO-SOURCE` — unit test files below are still planned).

### Planned Automated Unit & Compose UI Tests *(Not Yet Created in `src/test` / `src/androidTest`)*

| Test File | Scope | Assertions Planned |
| :--- | :--- | :--- |
| `IdentifyLogicTest.kt` (JUnit) | Post-processing rules (`CONTRACTS.md`) | Triggers `isUnableToIdentify` when `confidence < 0.72f` or label is `unknown_not_in_dataset`; triggers `hazardousInTop3Warning` when hazardous class $\ge 0.15f$ in Top-3. |
| `FishRepositoryTest.kt` (JUnit) | Offline fallback | Returns `DataStoreCatalogCache` or bundled `seed_fish_catalog.json` when Firestore fails/times out; caches after first read. |
| `ImageQualityCheckerTest.kt` (JUnit) | Quality gate | Flags `< 224px` images and extreme dark/white bitmaps; passes normal well-lit test bitmaps. |
| `EdibleFinUiTest.kt` (Compose UI) | Navigation & Guide | Starts on `Home` (no login); switches bottom tabs (`Home`, `Identify`, `Guide`, `Settings`); swipes Guide `HorizontalPager` between `Edible` and `Not Recommended (Hazardous)`; filters search with balanced empty state; renders disclaimer on Result & Detail. |

---

## 2. Manual Test Cases (Physical Android Device, Android 14)

| ID | Screen / Area | Steps | Expected Result |
| :--- | :--- | :--- | :--- |
| **TC-01** | App Launch | Fresh install → open app | Opens directly to `Home` via AndroidX Splash Screen with zero login/account prompt; cold-start shimmer plays once on Home fish row. |
| **TC-02** | Language Switch | Navigate to `Settings` → `Languages` → select `Cebuano` → visit `Home` & `Guide` | UI labels switch to Cebuano strings (`values-b+ceb`); species descriptions/habitat/safety/caution switch to `*_ceb`. |
| **TC-03** | Identify (CameraX) | Grant `CAMERA` → photograph *Bangus* → tap **Identify** | Shows `CenteredLoadingState` → `Result` displays *Bangus*, *Chanos chanos*, `Edible`, confidence bar, Top-3, and fixed disclaimer *(requires bundled `.tflite`)*. |
| **TC-04** | Identify (Gallery) | Tap **Upload Photo** → pick *Lionfish* → **Identify** | Displays *Lionfish*, *Pterois volitans*, `Not Recommended (Hazardous)`, venom safety info, and disclaimer *(requires bundled `.tflite`)*. |
| **TC-05** | Remove Action | Select photo → tap **Remove** | Clears preview image and resets state cleanly to transparent `FishPlaceholderImage` without crash. |
| **TC-06** | Unknown Input | Upload photo of hand, table, or *Tilapia* | Displays `"Unable to Identify"` screen with Top-3 alternatives and disclaimer *(requires bundled `.tflite`)*. |
| **TC-07** | Hazard Top-3 Rule | Test image where *Mulmul* is Top-1 (`0.74`) and *Stonefish* is Top-2 (`0.18`) | Displays **Safety Caution** banner warning that a hazardous species scored in Top-3. |
| **TC-08** | Blurry / Dark Gate | Capture lens-covered dark photo or shaken blurry photo | Displays soft quality warning offering **Retake** or **Identify Anyway**. |
| **TC-09** | Permission Denied | Deny `CAMERA` permission twice | Shows rationale, **Open Settings** shortcut, and working **Upload Photo** option. |
| **TC-10** | First Launch Offline | Fresh install → enable Airplane Mode → launch app → open `Guide` & `Home` | `Guide` & `Home` load all bundled species from `seed_fish_catalog.json` cleanly on first launch; TFLite runs offline once `.tflite` is bundled. |
| **TC-11** | Golden Parity | Run 5 golden test vectors from `ML_PIPELINE.md` on physical Android device | Top-1 matches Colab `.tflite` on 5/5 images; probability delta `< 0.02`. |
| **TC-12** | Accessibility | Enable TalkBack → inspect `Result` badges, `SegmentedPillTabs`, and buttons | Spoken labels describe fish photo and edibility status; `Role.Tab` selected states read aloud; touch targets $\ge 48\text{dp}$. |
| **TC-13** | Theme Mode Switch | Navigate to `Settings` → `Theme` → toggle `Light`, `Dark`, `Automatic` | Entire UI palette and transparent `FishPlaceholderImage` switch immediately; persisted across restarts. |
| **TC-14** | Nav Bar Return Motion | From `Settings`, open `Languages`, `Theme`, or `About` → tap back arrow | Subscreen pops out; `FloatingBottomBar` and `Settings` appear together smoothly (`BottomBarEnterDelayMs = 200`). |
| **TC-15** | Guide Swipe & Search | In `Guide`, swipe horizontally between `Edible` & `Not Edible`; type non-matching query `"zzz"` | `HorizontalPager` & `SegmentedPillTabs` glide smoothly in sync; empty search state centers magnifier icon with balanced spacing + **Clear Search**. |
| **TC-16** | Pull-to-Refresh | Pull down on `Home`, `Identify`, or `Guide` past threshold (`72.dp`) | `RefreshIndicator` rotates proportionally while pulling, spins smoothly on release (`600ms` min), and resets screen state without skeleton reload. |
| **TC-17** | Caution Chip Scope | Inspect *Buriring* card on `Home`/`Guide` vs opening `FishDetailScreen` | Caution chip (`Toxic` / `Makahilo`) appears only on `FishDetailScreen` so grid cards remain balanced. |

---

## 3. Unseen Market Field-Test Protocol *(Pending Phase 5)*
1. After locking `ediblefin_mobilenetv2_v1.tflite`, visit an Olango Island market/landing site and photograph **3–5 brand-new specimens per available species** (never seen in train/val/test).
2. Scan each photo on a **physical Android device** using the release APK and record every trial in the log below:

| Field ID | Market Site | Lighting / Surface | Actual Species (Vendor + Visual) | Top-1 Predicted | Confidence | Top-3 Included Actual? | Latency (ms) | Pass / Fail |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| `FT-01` | *e.g., Santa Rosa* | *Shade, plastic crate* | *Tulingan* | *...* | *...* | *Yes/No* | *...* | *...* |

---

## 4. Physical Android Device Performance Checks *(Pending Phase 5)*
* **Inference Latency:** Record cold first-scan latency (`< 500 ms` target) and 10-scan warm average (`< 250 ms` target) via `SystemClock.elapsedRealtime()`.
* **Memory (Android Studio Profiler):** Run 15 consecutive CameraX captures + classifications; confirm Java/Native heap stays `< 220 MB` with zero `OutOfMemoryError` or bitmap leaks.
* **Battery & Thermal:** Run 20 continuous scans over ~5 minutes and confirm minimal battery drain (`< 3%`) and no thermal throttling warning.
