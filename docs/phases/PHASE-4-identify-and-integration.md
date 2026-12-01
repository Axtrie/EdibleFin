> **Purpose:** Phase 4 build playbook covering CameraX, gallery picker, TFLite classifier integration, Result screen, and edge-case handling.
> **Owner Agent:** Android Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../CONTRACTS.md](../CONTRACTS.md), [../ANDROID_CLIENT.md](../ANDROID_CLIENT.md), [../INTEGRATION.md](../INTEGRATION.md)

# PHASE-4: Identify Flow & TFLite Integration

* **Owner Agent:** Android Agent
* **Current Status:** `Code Implemented — Awaiting Phase 2 .tflite Model` — CameraX, gallery picker, EXIF orientation, `ImageQualityChecker`, `TfliteFishClassifier`, `IdentifyViewModel`, `IdentifyScreen`, and `ResultScreen` are implemented in `android-app/`; waiting on `ediblefin_mobilenetv2_v1.tflite` from Phase 2 to execute on-device inference & golden parity.
* **Goal:** Integrate `ediblefin_mobilenetv2_v1.tflite` into the Identify flow with CameraX, gallery upload, quality checks, Result screen, Top-3 hazard warnings, and golden-image parity.

## Entry Criteria
- [ ] [PHASE-2](./PHASE-2-model-training.md) exit criteria met (`.tflite`, `labels.txt`, `golden_test_vectors.json` delivered).
- [x] [PHASE-3](./PHASE-3-app-core.md) exit criteria met (App core builds and runs on physical Android hardware).

## Ordered Tasks (With Dependencies)
1. **Bundle Assets & Gradle `noCompress` (`Partial — Gradle & labels.txt Done, .tflite Pending`):** `noCompress += "tflite"`, TFLite dependencies (`2.16.1` / `support:0.4.4`), and `assets/labels.txt` are configured. Remaining: copy trained `ediblefin_mobilenetv2_v1.tflite` into `android-app/app/src/main/assets/`. *(Depends on: Phase 2, Phase 3)*
2. **Preprocessing & Classifier (`Done`):** Implemented `ExifInterface` orientation correction, `CameraHandler.bitmapToNormalizedTfliteBuffer` (`224x224` RGB `[-1, 1]`), `ImageQualityChecker`, and `TfliteFishClassifier` (with `isModelAvailable()` safety guard) matching [../CONTRACTS.md](../CONTRACTS.md). *(Depends on: Task 1)*
3. **Identify Screen (`Done`):** Implemented `IdentifyScreen` with runtime `CAMERA` permission handling, `CameraXPreview` / capture, `PickVisualMedia`, `NumberedRow` image tips, **Identify** and **Remove** buttons, `RefreshIndicator` pull-to-refresh, and `RotatingLoader` analysis state. *(Depends on: Task 2)*
4. **Result & Unable-to-Identify Screens (`Done`):** Implemented `IdentifyViewModel` and `ResultScreen` showing `CenteredLoadingState`, captured + reference thumbnail, edibility `StatusChip`, confidence bar, Top-3 list, Hazardous-in-Top-3 caution banner, `"Unable to Identify"` state, and `DisclaimerCard`. *(Depends on: Tasks 2, 3)*
5. **Golden Parity Check (`Pending .tflite`):** Run `golden_test_vectors.json` images on target Android hardware and confirm Top-1 + probability parity (`< 0.02` delta), plus reconcile `HAZARDOUS_LABELS` if catalog/model class names update (`VERIFY_BEFORE_BUILD.md` #15). *(Depends on: Task 4)*

## Parallel Work Allowed
- **QA Agent** may draft unit tests for `IdentifyViewModel` thresholds and `FishRepository` mocks while Phase 2 model training proceeds.

## Exit Criteria
- [ ] CameraX capture and Gallery Pick both produce accurate on-device identifications on physical Android hardware using bundled `.tflite`.
- [ ] Golden-image parity passes (`TC-11`).
- [x] Missing-model guard (`isModelAvailable()`), camera denied, quality warning, and offline fallback UI states behave cleanly without crashes.
