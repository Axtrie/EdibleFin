> **Purpose:** Complete inventory of languages, Android/ML/Data libraries, tools, and exact Gradle versions with justifications and `VERIFY` tags.
> **Owner Agent:** Governance / Android Agent / ML Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [ARCHITECTURE.md](./ARCHITECTURE.md), [ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md)

# TECH_STACK.md — Libraries, Tools, and Versions

Android dependency versions below match `android-app/gradle/libs.versions.toml` and `android-app/gradle/wrapper/gradle-wrapper.properties`. Items marked **`VERIFY`** (such as target SDK validation or planned Phase 1/2 Python packages) are tracked in [VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md).

---

## 1. Android Client Stack (Implemented in `android-app/`)

| Component | Package / Artifact | Configured Version | Justification |
| :--- | :--- | :--- | :--- |
| **Build System** | Gradle Wrapper / AGP | Gradle `8.10.2`, AGP `8.7.3` | Standard Android Studio build pipeline via Kotlin DSL (`build.gradle.kts`). |
| **Language** | Kotlin | `2.0.21` | Official modern Android language with Compose compiler plugin (`kotlin.plugin.compose`). |
| **Android SDK** | `compileSdk` / `targetSdk` / `minSdk` | `minSdk = 26`, `compileSdk = 36` (`VERIFY`), `targetSdk = 36` (`VERIFY`) | `minSdk 26` covers Android 8.0+; `targetSdk 36` targets latest Android release (`suppressUnsupportedCompileSdk=36`). |
| **Splash & AppCompat** | `androidx.core:core-splashscreen`, `androidx.appcompat:appcompat`, `material` | `core-splashscreen:1.0.1`, `appcompat:1.7.0`, `material:1.12.0` | Smooth Android 8–14 splash experience (`Theme.EdibleFin.Starting`) + Material 3 DayNight base theme. |
| **UI Toolkit** | Jetpack Compose BOM + Material 3 + Icons | `compose-bom:2024.12.01` | Declarative UI, state-driven cards/pager/animations (`ADR-0006`). |
| **Navigation** | `androidx.navigation:navigation-compose` | `2.8.5` | Bottom bar navigation across `Home`, `Identify`, `Guide`, `Settings` + pushed `GuideDetail`, `Result`, `Languages`, `Theme`, `About`. |
| **Lifecycle & Activity** | `androidx.lifecycle:*`, `androidx.activity:activity-compose` | `lifecycle:2.8.7`, `activity-compose:1.9.3` | ViewModel + `StateFlow` + `enableEdgeToEdge()` + `PickVisualMedia`. |
| **Local Cache** | `androidx.datastore:datastore-preferences` | `1.1.1` | Offline catalog `DataStoreCatalogCache` + SharedPreferences for instant theme/language sync. |
| **Camera & EXIF** | `androidx.camera:camera-*`, `androidx.exifinterface:exifinterface`, `guava` | `camerax:1.4.1`, `exifinterface:1.3.7`, `guava:33.3.1-android` | Lifecycle-aware CameraX preview, single-frame `ImageCapture`, and upright JPEG orientation. |
| **On-Device ML** | `org.tensorflow:tensorflow-lite`, `tensorflow-lite-support` | `2.16.1`, `support:0.4.4` | Local `Interpreter` + `FileUtil` execution with zero network/cloud dependency. |
| **Database** | `com.google.firebase:firebase-bom`, `firebase-firestore` | `firebase-bom:33.7.0`, `google-services:4.4.2` | Read-only Cloud Firestore with persistent disk cache (applied conditionally if `google-services.json` exists). **No Auth or Storage.** |
| **JSON & Async** | `kotlinx-serialization-json`, `kotlinx-coroutines-android`, `kotlinx-coroutines-play-services` | `serialization:1.7.3`, `coroutines:1.9.0` | Parses bundled `assets/seed_fish_catalog.json` cleanly; runs TFLite inference & I/O off the main thread. |
| **Fonts & Icons** | **Plus Jakarta Sans** TTFs + **Solar** vector XMLs | Bundled in `res/font/` & `res/drawable/` | Cohesive Stoic monochrome typography & crisp scalable vector icons (`AppIcons`, `SolarIcon`). |
| **Testing** | JUnit 4 (`4.13.2`), `kotlinx-coroutines-test`, `androidx.test.ext:junit` (`1.2.1`), `espresso` (`3.6.1`), `ui-test-junit4` | Configured in Gradle | Configured in `libs.versions.toml`; test sources in `src/test/` and `src/androidTest/` are planned for Phase 5. |

---

## 2. ML Training & Data Pipeline Stack *(Planned — Phase 1/2, Python / Colab / Kaggle)*

| Component | Package / Tool | Target Version | Justification |
| :--- | :--- | :--- | :--- |
| **Training Cloud** | Google Colab / Kaggle Notebooks | Free T4 / P100 GPU (`VERIFY`) | Required because Windows 11 laptop has no dedicated GPU. |
| **Local Python** | Python (Windows 11) | `3.10.x` or `3.11.x` (`VERIFY`) | Best compatibility with TensorFlow and `firebase-admin` on Windows (`VERIFY`). |
| **ML Framework** | `tensorflow` (Keras 3 / TF 2.x) | `2.16.x` – `2.18.x` (`VERIFY` Colab default) | MobileNetV2 ImageNet transfer learning + built-in `TFLiteConverter`. |
| **Data & Metrics** | `scikit-learn`, `numpy`, `pandas`, `Pillow` | Latest compatible (`VERIFY`) | `GroupShuffleSplit` anti-leakage splits, confusion matrix, F1 metrics, manifest CSV. |
| **Firestore Seeder** | `firebase-admin` | `6.x` (`VERIFY`) | One-time Windows CLI script to upload `seed_fish_catalog.json` to Firestore. |

---

## 3. Developer Tooling (Free Tier Only)
* **IDE:** Android Studio (`Ladybug` / `Meerkat` or newer, `VERIFY`) + Visual Studio Code
* **Version Control:** Git + GitHub (Free)
* **Dataset Storage:** Google Drive (15 GB free quota)
* **Design/Prototyping:** Figma (Free starter)
