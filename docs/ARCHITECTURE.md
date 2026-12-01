> **Purpose:** High-level system architecture, component interaction diagram, on-device data flow, offline strategy evaluation/recommendation, and non-functional targets.
> **Owner Agent:** Android Agent (Shared Architectural Reference)
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [DATA_MODEL.md](./DATA_MODEL.md)

# ARCHITECTURE.md — System Architecture

## 1. Architecture Diagram (100% On-Device Inference)

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│                 ANDROID DEVICE (Android 8.0+ / minSdk 26)                    │
│                                                                              │
│  ┌────────────────────────────────────────────────────────────────────────┐  │
│  │ Jetpack Compose + Material 3 UI (Home | Identify | Guide | Settings)   │  │
│  │ - EN/CEB Strings, ThemeMode (System/Light/Dark), Settings Sub-screens  │  │
│  │ - core-splashscreen, Adaptive Icon, FloatingBottomBar + Fade Scrim     │  │
│  └───────────────┬────────────────────────────────────────┬───────────────┘  │
│                  │                                        │                  │
│                  ▼                                        ▼                  │
│  ┌───────────────────────────────┐        ┌───────────────────────────────┐  │
│  │ CameraHandler / Photo Picker  │        │ IdentifyViewModel / GuideVM   │  │
│  │ (CameraX + PickVisualMedia)   │        │ (StateFlow UI State)          │  │
│  └───────────────┬───────────────┘        └───────────────┬───────────────┘  │
│                  │ Bitmap (RAM only)                      │                  │
│                  ▼                                        ▼                  │
│  ┌───────────────────────────────┐        ┌───────────────────────────────┐  │
│  │ CameraHandler (Crop/Resize) + │───────▶│ TfliteFishClassifier          │  │
│  │ ImageQualityChecker           │        │ (TFLite Interpreter + Support)│  │
│  │ - EXIF rotate, center-crop    │        │ - assets/*.tflite + labels.txt│  │
│  │ - 224x224 RGB [-1.0, 1.0]     │        └───────────────┬───────────────┘  │
│  └───────────────────────────────┘                        │ model_label +    │
│                                                           │ top_3 probs      │
│                                                           ▼                  │
│  ┌────────────────────────────────────────────────────────────────────────┐  │
│  │ FishRepository (Manual DefaultAppContainer DI)                         │  │
│  │  1. In-Memory Session Cache                                            │  │
│  │  2. Cloud Firestore SDK (500ms timeout, Persistent Disk Cache, opt.)   │  │
│  │  3. DataStoreCatalogCache (Preferences DataStore synced snapshot)      │  │
│  │  4. Bundled Fallback: assets/seed_fish_catalog.json + drawable/*.jpg   │  │
│  └──────────────────────────────────────┬─────────────────────────────────┘  │
└─────────────────────────────────────────┼────────────────────────────────────┘
                                          │ HTTPS (Read-Only Sync when online & configured)
                                          ▼
                       ┌──────────────────────────────────────┐
                       │ Firebase Cloud Firestore (Spark Plan)│
                       │ - fish_categories (2 docs)           │
                       │ - fish_species (catalog docs)        │
                       │ - Public Read-Only, All Writes Denied│
                       └──────────────────────────────────────┘
```

---

## 2. Primary Data Flow (Capture/Upload → Result)
1. **Input Acquisition:** User captures an image with CameraX or picks an image via Android `PickVisualMedia` on **Identify**.
2. **Quality Pre-Check & Preprocessing:** Bitmap stays in RAM; EXIF rotation is applied, image dimensions/brightness/blur are checked (`ImageQualityChecker`), and `CameraHandler.bitmapToNormalizedTfliteBuffer()` center-crops and resizes to `224x224` RGB normalized to `[-1.0, 1.0]`.
3. **On-Device TFLite Inference:** `TfliteFishClassifier` verifies `isModelAvailable()`, runs `Interpreter.run(...)` using bundled `ediblefin_mobilenetv2_v1.tflite` *(pending Phase 2 export)*, and maps indices via bundled `labels.txt`.
4. **Safety Post-Processing:** `IdentifyViewModel` evaluates `CONFIDENCE_THRESHOLD` (`0.72f`), `unknown_not_in_dataset`, and the `HAZARD_TOP3_THRESHOLD` (`0.15f`) rule from [CONTRACTS.md](./CONTRACTS.md).
5. **Catalog Resolution:** `FishRepository` resolves `model_label` to a `FishSpecies` record and displays the **Result** screen with bundled `res/drawable/fish_<label>.jpg` image, bilingual profile text, Top-3 bars, and fixed `DisclaimerCard`.

---

## 3. Offline Strategy Evaluation & Implementation

| Option | Behavior on First Launch Offline | Live Update Support | Implementation Complexity | Verdict |
| :--- | :--- | :--- | :--- | :--- |
| **A. Firestore Persistent Cache Only** | **Fails** — cache is empty until at least one online fetch succeeds. | Yes | Low | Insufficient alone |
| **B. Bundled JSON Only (No Firestore)** | Works 100% offline immediately. | None (requires APK rebuild) | Lowest | Violates Firestore DB requirement |
| **C. Firestore + DataStore + Bundled JSON Fallback** | **Works 100% offline** immediately via `assets/seed_fish_catalog.json`, persists updates in `DataStoreCatalogCache`, and reads Firestore when online/configured. | Yes (read-only Firestore updates sync automatically) | Low | **Implemented (`ADR-0005`)** |

**Implemented Behavior (`FishRepository`):** Uses `FirebaseApp.getApps(context)` check + `500 ms` remote timeout so offline devices or builds without `google-services.json` never block; persists synced catalogs in Jetpack Preferences DataStore (`CURRENT_CATALOG_VERSION = 2`) and falls back seamlessly to `SeedCatalogLoader`.

---

## 4. Non-Functional Targets (Target Physical Android Device)

| Target | Metric / Budget | Verification Status / Method |
| :--- | :--- | :--- |
| **Inference Latency (On-Device)** | `< 250 ms` warm average (`< 500 ms` cold init) | Pending Phase 2 `.tflite` model (`TESTING_EVALS.md`) |
| **APK Size** | `< 35 MB` release APK (`< 45 MB` max) | Current debug APK ~45.2 MB (`assembleDebug`, pre-R8 shrink, pre-WebP optimization) |
| **Peak RAM Footprint** | `< 220 MB` during CameraX + TFLite | Android Studio Profiler on physical Android device (Phase 5) |
| **API Compatibility** | `minSdk = 26` (Android 8.0), `targetSdk = 36` (`VERIFY`) | Configured in `app/build.gradle.kts`; verified on Android 14 physical phone |
| **Accessibility** | `48dp` min touch targets (`MinTouch`), `Role.Tab` semantics, non-color-only `StatusChip`s | Implemented in Compose UI; manual TalkBack check in Phase 5 |
