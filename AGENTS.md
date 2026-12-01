> **Purpose:** Universal governance rules, non-negotiable final decisions, path ownership boundaries, `VERIFY` policy, and agent handoff protocol.
> **Owner Agent:** Governance (Shared — Read Before Any Work)
> **Read First:** [README.md](./README.md), [skills.md](./skills.md), [docs/CONTRACTS.md](./docs/CONTRACTS.md)

# AGENTS.md — Universal Rules for All Coding Agents

Every AI coding agent (`Android`, `ML`, `Data`, `QA`) operates in its own isolated context. Read this file and [docs/CONTRACTS.md](./docs/CONTRACTS.md) completely before creating or modifying any file.

---

## 1. Final Decisions — DO NOT REOPEN
1. **No Login / No Authentication:** Zero user accounts, zero sign-in, zero registration, zero anonymous Firebase Auth. The app opens directly to `Home`.
2. **100% On-Device Inference:** Classification runs locally on Android using **TensorFlow Lite (`Interpreter` + Support Library)**. Do **not** propose or build cloud inference, Hugging Face Spaces, Cloud Run, Firebase Functions, or any backend server.
3. **Database:** **Cloud Firestore (Spark / free plan)** used **read-only** by the Android app, paired with a bundled JSON fallback (`assets/seed_fish_catalog.json`) and bundled species drawables. Do **not** introduce SQLite/Room as the primary database or Firebase Cloud Storage.
4. **Free Tiers Only:** Zero credit cards, zero billing accounts, zero paid plans. Flag anything requiring billing immediately.
5. **Development Environment:** Built on Windows 11 (16 GB RAM) + physical Android 14 test hardware + Colab/Kaggle free GPUs. Agent roles in [skills.md](./skills.md) are for isolated AI coding assistants—never invent human team roles.
6. **No Schedule / No Dates:** Never write timelines, week plans, sprints, deadlines, or calendar dates anywhere (including `CHANGELOG.md`, `ROADMAP.md`, and phase files). Use ordered steps and dependencies only.
7. **Development-Only Scope:** Do **not** generate thesis chapters, academic surveys, statistical tests, or manuscript diagrams. Build only the app, ML model, and data assets.
8. **Languages:** English UI + Cebuano/Bisaya support via Android string resources and dual-language Firestore/JSON fields (`_en` and `_ceb`).
9. **SDK Targets:** `minSdk = 26` (Android 8.0), `targetSdk = 36` (`VERIFY`).
10. **UI & DI Architecture:** Jetpack Compose + Material 3, MVVM + Repository, manual `AppContainer` DI.

---

## 2. Hard Scope Limits
- Supported dataset covers the local coastal/reef fish catalog defined in [docs/DATA_MODEL.md](./docs/DATA_MODEL.md) and the model classes governed by [docs/CONTRACTS.md](./docs/CONTRACTS.md) (plus `unknown_not_in_dataset` rejection).
- Edibility categories are strictly **`Edible`** and **`Not Recommended (Hazardous)`** (shown as **`Not Edible`** in Guide tabs).
- Species-level awareness only: **never** claim freshness, spoilage, ciguatera, contamination, allergen, or disease detection, and **never** include cooking instructions or medical advice.
- Zero ads, zero monetization, zero analytics/telemetry SDKs, zero persistent saving of user-captured photos.

---

## 3. Coding & Documentation Conventions
- **Single Source of Truth:** [docs/CONTRACTS.md](./docs/CONTRACTS.md) defines label order, tensor dimensions, preprocessing math, thresholds, Top-3 rules, and Firestore field names. **Never** duplicate magic constants elsewhere—link to `CONTRACTS.md`.
- **`VERIFY` Policy:** Never guess uncertain library versions, taxonomic details, Cebuano translations, or free-tier caps. Mark them `VERIFY` inline **and** register every item in [docs/VERIFY_BEFORE_BUILD.md](./docs/VERIFY_BEFORE_BUILD.md).
- **Relative Links:** Always use relative Markdown links across repo files.
- **No Unsolicited Refactors:** Agents must only modify files within their owned paths.

---

## 4. Path Ownership Matrix (Prevent Merge/Edit Conflicts)

| Agent | Exclusive Owned Paths (Write Access) | Read-Only Inputs | Shared Append/Propose Only |
| :--- | :--- | :--- | :--- |
| **Android Agent** | `/android-app/**`, `/docs/ANDROID_CLIENT.md`, `/docs/ANDROID_STUDIO_SETUP.md`, `/docs/INTEGRATION.md`, `/docs/RELEASE_PLAYBOOK.md` | `/docs/CONTRACTS.md`, `/docs/DATA_MODEL.md`, `/docs/PRODUCT.md`, `/docs/TECH_STACK.md` | `/docs/CONTRACTS.md`, `/docs/VERIFY_BEFORE_BUILD.md`, `/CHANGELOG.md` |
| **ML Agent** | `/ml-model/**`, `/docs/ML_PIPELINE.md`, `/docs/DATASET.md` | `/docs/CONTRACTS.md`, `/docs/source/README.md` | `/docs/CONTRACTS.md`, `/docs/VERIFY_BEFORE_BUILD.md`, `/CHANGELOG.md` |
| **Data Agent** | `/data/**`, `/docs/DATA_MODEL.md`, `/docs/SECURITY_PRIVACY.md`, `/docs/source/README.md` | `/docs/CONTRACTS.md`, `/docs/PRODUCT.md` | `/docs/CONTRACTS.md`, `/docs/VERIFY_BEFORE_BUILD.md`, `/CHANGELOG.md` |
| **QA Agent** | `/docs/TESTING_EVALS.md`, `/android-app/app/src/test/**`, `/android-app/app/src/androidTest/**` | All `/docs/**`, `/ROADMAP.md` | `/docs/VERIFY_BEFORE_BUILD.md`, `/CHANGELOG.md` |

*Shared Files Rule:* Non-owners must **not** overwrite `/docs/CONTRACTS.md`, `/docs/VERIFY_BEFORE_BUILD.md`, or `/CHANGELOG.md` directly—propose an exact diff or append an entry under `## [Unreleased]` / table rows for the developer to approve.

---

## 5. Agent Handoff Procedure
1. Read `AGENTS.md`, `skills.md` (your role), `docs/CONTRACTS.md`, and the active `/docs/phases/PHASE-*.md` file.
2. Verify all entry criteria for your phase are met before coding.
3. Produce deliverables strictly within your owned paths.
4. Record any new `VERIFY` assumptions in `/docs/VERIFY_BEFORE_BUILD.md` (proposed row) and summarize changes in `/CHANGELOG.md` under `## [Unreleased]`.
5. Explicitly output a **Handoff Note** listing: (a) files modified, (b) contract dependencies verified, (c) remaining `VERIFY` blockers.
