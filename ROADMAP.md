> **Purpose:** Dependency-ordered solo build checklist, critical path, parallel work tracks, and MVP vs. post-MVP boundaries (zero dates or schedules).
> **Owner Agent:** Governance (Solo Developer)
> **Read First:** [AGENTS.md](./AGENTS.md), [BACKLOG_V2.md](./BACKLOG_V2.md), [docs/phases/PHASE-1-data-and-labels.md](./docs/phases/PHASE-1-data-and-labels.md)

# ROADMAP.md — Ordered Build Plan & Dependencies

## 1. Critical Path & Parallel Tracks

```text
[M1: Windows/Android/Firebase Spark Setup]
        │
        ├──▶ [M2: Taxonomic Check & Seed Firestore + JSON] ──▶ [M4: App Core UI, Guide, EN/CEB (Parallel)]
        │                                                               │
        └──▶ [M3: Olango + CC Dataset Collection] ──▶ [M5: Colab CNN Training & TFLite Export]
                                                                        │
                                                                        ▼
                                                     [M6: CameraX + TFLite + Result Integration]
                                                                        │
                                                                        ▼
                                                     [M7: Honor X7a QA, Field Test & Release APK]
```

---

## 2. Ordered Build Checklist & Current Status (No Dates)

1. **M1 — Environment & Repo Baseline (`In Progress`):** Android Studio + Gradle `8.10.2` project (`android-app/`) and `.env.example` / `.gitignore` baseline are set up ([docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md)). Remaining: local Python venv (`/ml-model`), `/data` scripts, and Firebase Spark project `google-services.json` + `firestore.rules` ([docs/DEVELOPMENT_SETUP.md](./docs/DEVELOPMENT_SETUP.md)).
   * *Depends on:* None.
2. **M2 — Fact Verification & Catalog Seeding (`In Progress` — [PHASE-1](./docs/phases/PHASE-1-data-and-labels.md)):** Android bundled catalog expanded to `schema_version = 2` (10 local species + 2 categories in `assets/seed_fish_catalog.json` and 10 `res/drawable/fish_*.jpg` images). Remaining: create `/data/firestore/seed_fish_catalog.json` + `seed_firestore.py`, seed Cloud Firestore, and finalize vendor/adviser `VERIFY` checks.
   * *Depends on:* M1.
3. **M3 — Dataset Collection & Manifest (`Pending` — [PHASE-1](./docs/phases/PHASE-1-data-and-labels.md)):** Collect 150–300+ photos per class (Olango markets + licensed online sources), create `data/metadata/dataset_manifest.csv`, and run `prepare_splits.py` by `session_id`.
   * *Depends on:* M1, M2 (taxonomy check).
4. **M4 — Android Core Shell (`Done` — [PHASE-3](./docs/phases/PHASE-3-app-core.md)):** Implemented Compose navigation (`Home`, `Identify`, `Guide`, `Settings` with `Languages`, `Theme`, `About`), adaptive launcher icon & `core-splashscreen`, Light/Dark/System `ThemePreferences`, `FishRepository` (`FirestoreDataSource` + `DataStoreCatalogCache` + `seed_fish_catalog.json`), swipeable `HorizontalPager` Guide + search, and EN/CEB string switching.
   * *Depends on:* M2.
5. **M5 — CNN Training, Thresholding & Export (`Pending` — [PHASE-2](./docs/phases/PHASE-2-model-training.md)):** Create `/ml-model/src/*`, train MobileNetV2 on Colab/Kaggle, align 8-class vs. 10-species labels (`VERIFY_BEFORE_BUILD.md` #15), verify acceptance gates (especially 0% Hazardous-as-Edible and *Tulingan* vs *Tanigue*), tune $\tau$, export FP16 `.tflite`, `labels.txt`, and golden vectors.
   * *Depends on:* M3.
6. **M6 — Identify Flow & TFLite Integration (`Code Ready — Awaiting .tflite` — [PHASE-4](./docs/phases/PHASE-4-identify-and-integration.md)):** `CameraHandler` (CameraX + `224x224` RGB `[-1, 1]`), `PickVisualMedia`, `ImageQualityChecker`, `TfliteFishClassifier` (with `isModelAvailable()` safety check), `IdentifyViewModel`, `ResultScreen`, Top-3 hazard caution, and fixed disclaimers are implemented in Kotlin. Remaining: drop trained `ediblefin_mobilenetv2_v1.tflite` into `assets/` and run golden-image parity on Honor X7a.
   * *Depends on:* M4, M5.
7. **M7 — Hardening, Field Test & Signed APK (`In Progress` — [PHASE-5](./docs/phases/PHASE-5-hardening-release.md)):** `compileDebugKotlin`, `assembleDebug`, `lintDebug` (0 errors), and Honor X7a UI/UX verification completed for Splash, Home, Guide, Settings, Theme, Languages, and About. Remaining: write JUnit & Compose UI tests (`src/test`, `src/androidTest`), run unseen market photo field test, measure Honor X7a TFLite latency/RAM, and sign release `.apk` ([docs/RELEASE_PLAYBOOK.md](./docs/RELEASE_PLAYBOOK.md)).
   * *Depends on:* M6.

---

## 3. MVP Definition (Must Ship)
* Launches straight to `Home` (zero login) via AndroidX Splash Screen.
* **Identify:** CameraX capture + Gallery Photo Picker + 100% on-device TFLite inference + quality warning + `Unable to Identify` rejection + Top-3 + Hazardous-in-Top-3 caution + fixed disclaimer.
* **Guide & Settings:** Local species + 2 categories from Firestore with `DataStoreCatalogCache` + `seed_fish_catalog.json` offline first-launch fallback, swipeable tabs (`Edible` / `Not Recommended (Hazardous)`), search, detail screen, and Settings page (with Languages, Theme, and About sub-screens).
* **Language:** Working EN / CEB switch across UI strings and species descriptions/safety info.
