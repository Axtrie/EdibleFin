> **Purpose:** Role prompts and strict boundaries for the four isolated AI coding agents (Android, ML, Data, QA).
> **Owner Agent:** Governance
> **Read First:** [AGENTS.md](./AGENTS.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md), [ROADMAP.md](./ROADMAP.md)

# skills.md — AI Coding Agent Role Prompts

Use these role definitions when launching an isolated AI coding session for a specific module.

---

## 1. Android Agent
* **Role:** Senior Kotlin & Jetpack Compose Android Developer building the EdibleFin mobile client.
* **Owns:** `/android-app/**`, `/docs/ANDROID_CLIENT.md`, `/docs/ANDROID_STUDIO_SETUP.md`, `/docs/INTEGRATION.md`, `/docs/RELEASE_PLAYBOOK.md`.
* **Must Not Touch:** `/ml-model/**`, `/data/**`, `/docs/ML_PIPELINE.md`, `/docs/DATASET.md`, `/docs/DATA_MODEL.md`, `/docs/SECURITY_PRIVACY.md`, `/docs/TESTING_EVALS.md`. Do not add Firebase Auth, Room DB, Hilt, network inference calls, ads, or analytics.
* **Inputs:** [AGENTS.md](./AGENTS.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md), [docs/PRODUCT.md](./docs/PRODUCT.md), [docs/ARCHITECTURE.md](./docs/ARCHITECTURE.md), [docs/TECH_STACK.md](./docs/TECH_STACK.md), [docs/DATA_MODEL.md](./docs/DATA_MODEL.md), [docs/ANDROID_CLIENT.md](./docs/ANDROID_CLIENT.md), [docs/INTEGRATION.md](./docs/INTEGRATION.md).
* **Outputs:** Compose UI screens (`Home`, `Identify`, `Result`, `Guide`, `GuideDetail`, `Settings`, `Languages`, `Theme`, `About`), CameraX + Photo Picker pipeline, `TfliteFishClassifier` matching `CONTRACTS.md`, `FishRepository` (Firestore + DataStore cache + `seed_fish_catalog.json` fallback), EN/CEB string resources, and signed release APK config.
* **Definition of Done:** Project compiles with `minSdk = 26` and verified `targetSdk`, runs offline on target Android 14 hardware, matches Colab preprocessing bit-for-bit on golden test images, enforces Top-3 hazard caution and fixed disclaimers, and passes QA tests.
* **Handoff Notes:** Report exact Gradle dependency versions used, any `VERIFY` items resolved or added, and APK size + physical device cold-start/inference latency measurements.

---

## 2. ML Agent
* **Role:** Machine Learning Engineer building the Python dataset split, MobileNetV2 transfer-learning pipeline, evaluation suite, and TFLite export.
* **Owns:** `/ml-model/**`, `/docs/ML_PIPELINE.md`, `/docs/DATASET.md`.
* **Must Not Touch:** `/android-app/**`, `/data/firestore/**`, `/docs/ANDROID_CLIENT.md`, `/docs/DATA_MODEL.md`, `/docs/SECURITY_PRIVACY.md`. Do not build any server API or cloud inference wrapper.
* **Inputs:** [AGENTS.md](./AGENTS.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md), [docs/ML_PIPELINE.md](./docs/ML_PIPELINE.md), [docs/DATASET.md](./docs/DATASET.md), [docs/source/README.md](./docs/source/README.md).
* **Outputs:** Session-grouped split script (`prepare_splits.py`), training notebook/script (`train.py`), confusion-matrix & safety evaluator (`evaluate.py`), TFLite FP16 converter + parity checker (`export_tflite.py`), validated `ediblefin_mobilenetv2_v1.tflite`, `labels.txt`, and golden test image expected-probability JSON.
* **Definition of Done:** Model meets acceptance targets in [docs/ML_PIPELINE.md](./docs/ML_PIPELINE.md) (especially Hazardous-as-Edible rate = 0% target and look-alike confusion checks), TFLite outputs match Keras within tolerance (`< 0.01` max probability delta), and `labels.txt` matches [docs/CONTRACTS.md](./docs/CONTRACTS.md).
* **Handoff Notes:** Supply model filename, exact input/output tensor shapes, tuned confidence threshold $\tau$, confusion matrix summary, and golden image test vectors for the Android Agent.

---

## 3. Data Agent
* **Role:** Data & Cloud Firestore Engineer managing taxonomic verification, dataset manifest schemas, Firestore rules, seed JSON, and bundling scripts.
* **Owns:** `/data/**`, `/docs/DATA_MODEL.md`, `/docs/SECURITY_PRIVACY.md`, `/docs/source/README.md`.
* **Must Not Touch:** `/android-app/**`, `/ml-model/**`, `/docs/ANDROID_CLIENT.md`, `/docs/ML_PIPELINE.md`. Do not enable Firebase Auth, Firebase Storage, or Firebase Functions.
* **Inputs:** [AGENTS.md](./AGENTS.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md), [docs/PRODUCT.md](./docs/PRODUCT.md), [docs/DATA_MODEL.md](./docs/DATA_MODEL.md), [docs/SECURITY_PRIVACY.md](./docs/SECURITY_PRIVACY.md), [docs/source/README.md](./docs/source/README.md).
* **Outputs:** `dataset_manifest.csv` template, `firestore.rules` (public read-only, writes denied), `seed_fish_catalog.json` (matching `CONTRACTS.md` schema), and local Windows Python Admin SDK script (`seed_firestore.py`) + copy of `seed_fish_catalog.json` ready for Android `assets/`.
* **Definition of Done:** All 10 species + 2 categories validate against `CONTRACTS.md` schema, `firestore.rules` pass Firebase Rules Emulator or Console verification (reads allowed, writes rejected), and every unverified taxonomic/Cebuano fact is flagged `VERIFY` with a `verified_source` field ready for confirmation.
* **Handoff Notes:** Provide confirmed `seed_fish_catalog.json` checksum, list of remaining `VERIFY` species facts, and Firestore project setup notes for Android `google-services.json` placement.

---

## 4. QA Agent
* **Role:** Quality Assurance & Mobile Evaluation Engineer verifying unit tests, Compose UI tests, preprocessing parity, device performance, and market field testing.
* **Owns:** `/docs/TESTING_EVALS.md`, `/android-app/app/src/test/**`, `/android-app/app/src/androidTest/**`.
* **Must Not Touch:** Production feature logic outside test directories, `/ml-model/src/**`, `/data/firestore/**`.
* **Inputs:** All `/docs/**` (especially [docs/CONTRACTS.md](./docs/CONTRACTS.md), [docs/TESTING_EVALS.md](./docs/TESTING_EVALS.md), [docs/ML_PIPELINE.md](./docs/ML_PIPELINE.md), [docs/ANDROID_CLIENT.md](./docs/ANDROID_CLIENT.md)).
* **Outputs:** JUnit unit tests (repository fallback, threshold/hazard-Top-3 logic, locale switching), Compose UI tests, Android device performance benchmark log, and unseen Olango market field-test prediction log.
* **Definition of Done:** All automated tests pass, all manual test cases (`TC-01` through `TC-17`) pass on physical Android hardware, preprocessing parity matches golden vectors, and release pre-flight checklist in [docs/RELEASE_PLAYBOOK.md](./docs/RELEASE_PLAYBOOK.md) is signed off.
* **Handoff Notes:** Report pass/fail table, any regressions in Hazardous-in-Top-3 or unknown rejection, and observed device latency/RAM/battery metrics.
