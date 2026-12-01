> **Purpose:** Phase 5 build playbook covering automated tests, Olango market field testing, Android device profiling, fixes, and release APK signing.
> **Owner Agent:** QA Agent & Android Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../TESTING_EVALS.md](../TESTING_EVALS.md), [../RELEASE_PLAYBOOK.md](../RELEASE_PLAYBOOK.md)

# PHASE-5: Hardening, Field Test & Release APK

* **Owner Agent:** QA Agent (testing & profiling) & Android Agent (bug fixes & signed release APK)
* **Current Status:** `In Progress (Build & UI Verified; Tests, Profiling & Release Pending)` — `compileDebugKotlin`, `assembleDebug`, `lintDebug` (0 errors), and physical Android device UI/UX verification pass; automated unit/UI tests, TFLite field test, profiling, and release keystore signing remain pending Phase 2 `.tflite`.
* **Goal:** Validate app quality across automated tests, physical device performance checks, and unseen Olango market photos, then build the signed release `.apk`.

## Entry Criteria
- [ ] [PHASE-4](./PHASE-4-identify-and-integration.md) exit criteria met (all Identify and Guide flows working end-to-end with bundled `.tflite`).

## Ordered Tasks (With Dependencies)
1. **Automated Unit & Compose UI Tests (`Pending`):** Create and run `IdentifyLogicTest`, `FishRepositoryTest`, `ImageQualityCheckerTest`, and `EdibleFinUiTest` in `src/test/` and `src/androidTest/`. *(Depends on: Phase 4)*
2. **Manual Test Matrix Execution (`In Progress`):** Core UI/UX checks (`Home`, `Guide` swipe/search, `FishDetail`, `Settings`, `Theme`, `Languages`, `About`, Splash) verified on Android 14 physical hardware; TFLite-dependent cases (`TC-03`, `TC-04`, `TC-06`, `TC-07`, `TC-11`) pending bundled `.tflite` ([../TESTING_EVALS.md](../TESTING_EVALS.md)). *(Depends on: Task 1)*
3. **Physical Device Performance Profiling (`Pending`):** Measure cold/warm inference latency (`< 250 ms` warm target), peak RAM (`< 220 MB`), APK size (`< 45 MB`), and thermal/battery stability. *(Depends on: Task 2)*
4. **Release APK Build & R8 Verification (`Pending Keystore`):** Generate local keystore (`app/proguard-rules.pro` & R8 minification already enabled in `build.gradle.kts`), run `assembleRelease`, and re-test `TC-03` & `TC-10` on the release APK. *(Depends on: Tasks 2, 3)*
5. **Unseen Market Field Test (`Pending`):** Test signed release APK on brand-new Olango Island fish photos and log predicted vs. actual results ([../TESTING_EVALS.md](../TESTING_EVALS.md)). *(Depends on: Task 4)*

## Parallel Work Allowed
- **Data Agent** audits [../VERIFY_BEFORE_BUILD.md](../VERIFY_BEFORE_BUILD.md) and resolves open `VERIFY` items.

## Exit Criteria
- [ ] All unit, UI, and manual test cases (`TC-01`–`TC-17`) pass on the signed release APK.
- [ ] Target Android device performance metrics meet all non-functional targets in [../ARCHITECTURE.md](../ARCHITECTURE.md).
- [ ] Unseen market field test log completed with zero unhandled crashes.
