> **Purpose:** Project entry point, 10-line executive summary, top 5 risks/recommendations, scope limits, and links to all `/docs` blueprints.
> **Owner Agent:** Solo Developer (All Agents Read)
> **Read First:** [AGENTS.md](./AGENTS.md), [docs/PRODUCT.md](./docs/PRODUCT.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md)

# EdibleFin

An offline-first Android application built with **Kotlin (Jetpack Compose + Material 3)** and **on-device TensorFlow Lite** to help tourists on Olango Island, Cebu identify seven local fish species and view species-level edibility awareness in English and Cebuano.

## Executive Summary (Section 0)
1. **EdibleFin** is a solo-developed Android app for tourists on Olango Island, Cebu covering local edible and hazardous reef/market fish species plus an unknown rejection class.
2. **Primary AI Inference** runs 100% on-device using a **MobileNetV2** CNN exported to **TensorFlow Lite** (`Interpreter` + Support Library) with zero servers or cloud APIs *(TFLite classifier integration is wired in Kotlin; `.tflite` model weights await Phase 2 Colab training)*.
3. **UI & Architecture** use **Jetpack Compose + Material 3**, MVVM + Repository pattern, manual `AppContainer` DI, adaptive launcher icon + `androidx.core:core-splashscreen`, clean monochrome Stoic design with Automatic/Light/Dark `ThemeMode`, Plus Jakarta Sans typography, Solar vector icons, floating pill bottom bar with smooth fade scrim, and 4-tab navigation (`Home`, `Identify`, `Guide`, `Settings` with pushed `Languages`, `Theme`, and `About` screens) opening directly to `Home`.
4. **Data Storage** uses **Cloud Firestore (Spark free plan)** with public read-only security rules and zero authentication, paired with `DataStoreCatalogCache` and an identical bundled JSON catalog (`seed_fish_catalog.json` `schema_version = 2`, currently seeded offline with 10 local species and bundled `fish_*.jpg` drawables) so the app works offline on first launch.
5. **Bilingual Support** provides English and Cebuano/Bisaya UI strings via Android string resources (`values` / `values-b+ceb`) and dual-language Firestore/JSON fish profiles (`_en` / `_ceb`).
6. **Safety Guardrails** classify species strictly into `Edible` or `Not Recommended (Hazardous)` (with a `Toxic` caution chip on *Buriring* detail view), tune an `unknown` rejection threshold, warn if a hazardous fish appears in the Top-3, and display a fixed disclaimer.
7. **Dataset Strategy** starts from zero with Olango Island market/landing-site photos supplemented by Creative Commons sources (iNaturalist/GBIF, Roboflow Universe, Kaggle, Wikimedia Commons) with full license tracking.
8. **Leakage Prevention** splits datasets strictly by photo session or source (`GroupShuffleSplit`), never randomly by image.
9. **Target Hardware** is `minSdk = 26` (Android 8.0), `targetSdk = 36` (`VERIFY`), validated on an **Honor X7a (RKY-LX2, Android 14, 6 GB RAM)** and trained on free Colab/Kaggle GPUs from a Windows 11 laptop.
10. **Strict Academic Scope** excludes login, ads, analytics, cloud inference, paid billing plans, and non-development tasks.

### Top 5 Risks & Recommendations
1. **Preprocessing Mismatch ("Works in Colab, Fails on Phone"):** Always share the exact crop, resize, color order, and normalization formula in [docs/CONTRACTS.md](./docs/CONTRACTS.md) and test with identical golden images on Colab and the Honor X7a.
2. **Dataset Leakage from Burst Photos:** Never run a random image split on market photos of the same fish; split strictly by `session_id` / source ([docs/DATASET.md](./docs/DATASET.md)).
3. **Hazardous Misclassified as Edible:** Missing *Buliring*, *Stonefish*, or *Lionfish* is the worst failure mode. Use class weights, confidence thresholding, and the Top-3 hazardous caution rule.
4. **Scombridae Look-Alike Confusion (*Tulingan* vs *Tanigue*):** Explicitly evaluate and report this pair in the confusion matrix and ensure varied angles/tails during collection.
5. **Unverified Cebuano Taxonomy & Copy:** Confirm *Tanigue* and *Buliring* local names with Olango vendors/FishBase and review all `VERIFY`-marked Cebuano text before release ([docs/VERIFY_BEFORE_BUILD.md](./docs/VERIFY_BEFORE_BUILD.md)).

---

## Mandatory Disclaimer

* **English:** *"Species-based awareness only. EdibleFin cannot tell if this fish is fresh, safe, or properly prepared."*
* **Cebuano (`VERIFY`):** *"Kaalam base sa klase sa isda lamang. Ang EdibleFin dili makasulti kon presko ba, luwas, o maayo ang pagka-andam niini nga isda."*

---

## Scope Limits
- Identifies **only** the 7 supported species + `unknown_not_in_dataset`.
- Species-level awareness only: does **not** detect freshness, spoilage, ciguatera, toxins, contamination, allergens, or disease.
- No medical advice, cooking/preparation instructions, or personalized recommendations.
- Results are **AI-assisted information**, not an expert determination.
- No login, no cloud inference, no ads, no analytics, no paid tiers.

---

## Quick Start
1. Review [AGENTS.md](./AGENTS.md) and [docs/CONTRACTS.md](./docs/CONTRACTS.md).
2. Follow [docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md) to install Android Studio, open `android-app/`, and run the app on an Honor X7a or emulator.
3. Follow [docs/DEVELOPMENT_SETUP.md](./docs/DEVELOPMENT_SETUP.md) for Python venv, Colab/Kaggle, and Firebase Spark setup.
4. Follow [ROADMAP.md](./ROADMAP.md) and [docs/phases/PHASE-1-data-and-labels.md](./docs/phases/PHASE-1-data-and-labels.md) in dependency order.

---

## Repository Map
- **Governance:** [AGENTS.md](./AGENTS.md) | [skills.md](./skills.md) | [CONTRIBUTING.md](./CONTRIBUTING.md) | [CHANGELOG.md](./CHANGELOG.md) | [ROADMAP.md](./ROADMAP.md) | [BACKLOG_V2.md](./BACKLOG_V2.md)
- **Single Source of Truth:** [docs/CONTRACTS.md](./docs/CONTRACTS.md) | [docs/VERIFY_BEFORE_BUILD.md](./docs/VERIFY_BEFORE_BUILD.md) | [docs/OPEN_QUESTIONS.md](./docs/OPEN_QUESTIONS.md)
- **Architecture & Client:** [docs/PRODUCT.md](./docs/PRODUCT.md) | [docs/ARCHITECTURE.md](./docs/ARCHITECTURE.md) | [docs/TECH_STACK.md](./docs/TECH_STACK.md) | [docs/ANDROID_CLIENT.md](./docs/ANDROID_CLIENT.md)
- **ML & Data:** [docs/ML_PIPELINE.md](./docs/ML_PIPELINE.md) | [docs/DATASET.md](./docs/DATASET.md) | [docs/DATA_MODEL.md](./docs/DATA_MODEL.md) | [docs/INTEGRATION.md](./docs/INTEGRATION.md)
- **Ops, Security & QA:** [docs/SECURITY_PRIVACY.md](./docs/SECURITY_PRIVACY.md) | [docs/INFRASTRUCTURE.md](./docs/INFRASTRUCTURE.md) | [docs/TESTING_EVALS.md](./docs/TESTING_EVALS.md) | [docs/RELEASE_PLAYBOOK.md](./docs/RELEASE_PLAYBOOK.md)
- **Setup, Risks & Glossary:** [docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md) | [docs/DEVELOPMENT_SETUP.md](./docs/DEVELOPMENT_SETUP.md) | [docs/FOLDER_STRUCTURE.md](./docs/FOLDER_STRUCTURE.md) | [docs/RISK_REGISTER.md](./docs/RISK_REGISTER.md) | [docs/GLOSSARY.md](./docs/GLOSSARY.md)
- **Decisions & Phases:** [docs/decisions/README.md](./docs/decisions/README.md) | [docs/phases/PHASE-1-data-and-labels.md](./docs/phases/PHASE-1-data-and-labels.md) | [docs/source/README.md](./docs/source/README.md)
