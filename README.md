# EdibleFin

> Offline-first Android application built with **Kotlin**, **Jetpack Compose + Material 3**, and **on-device TensorFlow Lite** to help travelers and visitors on **Olango Island, Cebu** recognize local reef and market fish species and view bilingual (**English** / **Cebuano**) edibility awareness.

---

## Overview

EdibleFin opens directly to **Home** with zero login, zero accounts, and zero cloud inference dependency. Designed for bright coastal conditions and intermittent mobile data, it pairs local on-device AI image classification with an offline-first **Cloud Firestore + DataStore + bundled JSON** species catalog.

### Key Highlights
- **100% On-Device Inference:** MobileNetV2 TensorFlow Lite pipeline (`Interpreter` + Support Library) running locally with zero backend inference servers or user photo uploads.
- **Offline-First Catalog:** Public read-only **Cloud Firestore (Spark plan)** synced to **Jetpack DataStore** and backed by a bundled `seed_fish_catalog.json` (`schema_version = 2`) with bundled species photography.
- **Bilingual English & Cebuano UI:** Live language switcher across Android string resources (`values` / `values-b+ceb`) and localized species profiles (`_en` / `_ceb`).
- **Adaptive Monochrome UI:** Material 3 Stoic-inspired Light, Dark, and Automatic (`System`) themes, Plus Jakarta Sans typography, Solar vector icons, AndroidX Splash Screen, adaptive launcher icon, and a floating bottom navigation bar with synchronized transitions.
- **Safety-First Post-Processing:** Unknown-class rejection threshold, Top-3 prediction alternatives, Hazardous-in-Top-3 caution banner, and fixed non-dismissible disclaimers.

---

## Supported Dataset (10 Local Species)

| # | Common Name | Category | Scientific Name | Local Names |
| :-: | :--- | :--- | :--- | :--- |
| 1 | **Milkfish** | `Edible` | *Chanos chanos* | Bangus, Awa, Sabalo (adult) |
| 2 | **Indian Oil Sardine** | `Edible` | *Sardinella longiceps* | Tamban, Tunsoy, Hawol-hawol, Kasig |
| 3 | **Rabbitfish** | `Edible` | *Siganus canaliculatus* *(representative)* | Danggit, Samaral, Balawis |
| 4 | **Mackerel Tuna** | `Edible` | *Euthynnus affinis* | Tulingan, Tulingan Puti, Kawakawa, Barilis |
| 5 | **Parrotfish** | `Edible` | Subfamily *Scaridae* | Mol-mol, Mulmol, Loro |
| 6 | **Stonefish** | `Not Edible` (`Not Recommended (Hazardous)`) | *Synanceia verrucosa* | Stonefish, Bantol, Noog-noog |
| 7 | **Lionfish** | `Not Edible` (`Not Recommended (Hazardous)`) | *Pterois volitans* | Lionfish, Scorpionfish |
| 8 | **Bumphead Parrotfish** | `Not Edible` (`Not Recommended (Hazardous)`) | *Bolbometopon muricatum* | Mameng, Mulmol, Loro, Puputan |
| 9 | **Napoleon Wrasse** | `Not Edible` (`Not Recommended (Hazardous)`) | *Cheilinus undulatus* | Mameng, Humphead Wrasse, Napoleon Fish |
| 10 | **Pufferfish** | `Edible` *(with `Toxic` caution on Detail)* | *Arothron manilensis* | Buriring |

---

## Mandatory Disclaimer

> **English:** *"Species-based awareness only. EdibleFin cannot tell if this fish is fresh, safe, or properly prepared."*
>
> **Cebuano:** *"Kaalam base sa klase sa isda lamang. Ang EdibleFin dili makasulti kon presko ba, luwas, o maayo ang pagka-andam niini nga isda."*

---

## Scope & Safety Guardrails
- **Species-Level Awareness Only:** EdibleFin does **not** detect freshness, spoilage, ciguatera, environmental toxins, contamination, allergens, or disease.
- **Informational Only:** Results are AI-assisted informational guidance, never expert food-safety, medical, or regulatory determinations, and never include cooking or medical advice.
- **Privacy & Free-Tier Compliance:** Zero login, zero ads, zero telemetry/analytics SDKs, zero billing accounts, and zero persistent saving or uploading of user photos.
- **Target Compatibility:** `minSdk = 26` (Android 8.0) through `targetSdk = 36` (`VERIFY`), validated on physical Android 14 devices and trained on free Colab/Kaggle GPUs.

---

## Top Risks & Mitigations
1. **Preprocessing Parity:** Share identical crop, resize (`224x224`), RGB order, and `[-1.0, 1.0]` normalization across Python training and Android (`docs/CONTRACTS.md`) and validate with golden vectors.
2. **Dataset Leakage:** Group dataset splits strictly by `session_id` / source (`GroupShuffleSplit`), never randomly by image (`docs/DATASET.md`).
3. **Hazardous Misclassification:** Apply safety class weights, confidence thresholding, and the Top-3 hazardous caution rule.
4. **Look-Alike Confusion:** Collect diverse multi-angle samples for visually similar reef and pelagic species and evaluate pairwise confusion explicitly.
5. **Local Vernacular Verification:** Confirm regional Olango Island spellings and handling notes with local fish vendors and FishBase/BFAR (`docs/VERIFY_BEFORE_BUILD.md`).

---

## Quick Start

1. Read [AGENTS.md](./AGENTS.md) and [docs/CONTRACTS.md](./docs/CONTRACTS.md).
2. Follow **[docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md)** to install Android Studio, open `android-app/`, and run the app on a physical Android phone or emulator.
3. Follow **[docs/DEVELOPMENT_SETUP.md](./docs/DEVELOPMENT_SETUP.md)** for Windows 11 tooling, Python virtual environment, Colab/Kaggle GPU training, and Firebase Spark setup.
4. Track build dependencies and milestones in [ROADMAP.md](./ROADMAP.md) and [docs/phases/PHASE-1-data-and-labels.md](./docs/phases/PHASE-1-data-and-labels.md).

---

## Repository Map

| Category | Document | Description |
| :--- | :--- | :--- |
| **Governance** | [AGENTS.md](./AGENTS.md) | Universal project rules, locked architectural decisions, and path ownership boundaries |
| **Governance** | [skills.md](./skills.md) | Role specifications for Android, ML, Data, and QA workflows |
| **Governance** | [CONTRIBUTING.md](./CONTRIBUTING.md) | Branching rules, Conventional Commits, and pre-commit verification checklist |
| **Governance** | [CHANGELOG.md](./CHANGELOG.md) | Versioned change history (no calendar dates) |
| **Governance** | [ROADMAP.md](./ROADMAP.md) | Dependency-ordered build milestones and MVP scope |
| **Contracts** | [docs/CONTRACTS.md](./docs/CONTRACTS.md) | Single source of truth for labels, tensors, preprocessing, thresholds, and schemas |
| **Contracts** | [docs/VERIFY_BEFORE_BUILD.md](./docs/VERIFY_BEFORE_BUILD.md) | Master registry of open `VERIFY` items and verification steps |
| **Contracts** | [docs/OPEN_QUESTIONS.md](./docs/OPEN_QUESTIONS.md) | Remaining developer decisions mapped to blocked phases |
| **Setup & Structure** | [docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md) | Android Studio installation, SDK/JDK setup, and physical device/emulator run guide |
| **Setup & Structure** | [docs/DEVELOPMENT_SETUP.md](./docs/DEVELOPMENT_SETUP.md) | Windows 11, Python venv, Google Colab/Kaggle, and Firebase Spark setup |
| **Setup & Structure** | [docs/FOLDER_STRUCTURE.md](./docs/FOLDER_STRUCTURE.md) | Full workspace directory tree and Git tracking policy |
| **Product & Client** | [docs/PRODUCT.md](./docs/PRODUCT.md) | Target users, 10-species safety catalog, disclaimers, and UX principles |
| **Product & Client** | [docs/ARCHITECTURE.md](./docs/ARCHITECTURE.md) | End-to-end on-device architecture, offline fallback strategy, and performance targets |
| **Product & Client** | [docs/TECH_STACK.md](./docs/TECH_STACK.md) | Exact Gradle/Compose/TFLite/Firebase versions and planned Python tooling |
| **Product & Client** | [docs/ANDROID_CLIENT.md](./docs/ANDROID_CLIENT.md) | Kotlin package structure, screen specifications, motion constants, and Compose snippets |
| **ML & Data** | [docs/ML_PIPELINE.md](./docs/ML_PIPELINE.md) | MobileNetV2 training pipeline, safety evaluation gates, and FP16 TFLite export |
| **ML & Data** | [docs/DATASET.md](./docs/DATASET.md) | Olango field collection, Creative Commons sourcing, and manifest schema |
| **ML & Data** | [docs/DATA_MODEL.md](./docs/DATA_MODEL.md) | Cloud Firestore schemas and 10-species `seed_fish_catalog.json` dataset |
| **ML & Data** | [docs/INTEGRATION.md](./docs/INTEGRATION.md) | Bundling `.tflite` into Android, parity debugging, and golden-image tests |
| **Ops, Security & QA** | [docs/SECURITY_PRIVACY.md](./docs/SECURITY_PRIVACY.md) | Read-only Firestore rules, Spark quota protection, and device privacy stance |
| **Ops, Security & QA** | [docs/INFRASTRUCTURE.md](./docs/INFRASTRUCTURE.md) | Zero-cost free-tier services, quotas, and excluded paid services |
| **Ops, Security & QA** | [docs/TESTING_EVALS.md](./docs/TESTING_EVALS.md) | Build/lint checks, planned unit/UI tests, manual test matrix, and profiling targets |
| **Ops, Security & QA** | [docs/RELEASE_PLAYBOOK.md](./docs/RELEASE_PLAYBOOK.md) | Keystore generation, R8 rules, and release APK installation steps |
| **Reference** | [docs/RISK_REGISTER.md](./docs/RISK_REGISTER.md) | Project technical risks and mitigations |
| **Reference** | [docs/GLOSSARY.md](./docs/GLOSSARY.md) | Domain and technical terminology dictionary |
| **Decisions & Phases** | [docs/decisions/README.md](./docs/decisions/README.md) | Architecture Decision Records (`ADR-0001` through `ADR-0009`) |
| **Decisions & Phases** | [docs/phases/PHASE-1-data-and-labels.md](./docs/phases/PHASE-1-data-and-labels.md) | Ordered build phases (`PHASE-1` through `PHASE-5`) |
| **Decisions & Phases** | [docs/source/README.md](./docs/source/README.md) | Biological reference sources and `VERIFY` promotion workflow |
