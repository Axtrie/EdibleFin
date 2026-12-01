> **Purpose:** Step-by-step guide to build, sign with a local keystore, install on a physical Android device, and run pre-release checks (zero Play Store assumptions).
> **Owner Agent:** Android Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md), [TESTING_EVALS.md](./TESTING_EVALS.md), [INTEGRATION.md](./INTEGRATION.md)

# RELEASE_PLAYBOOK.md — Release APK & Physical Device Installation

EdibleFin is distributed directly as a signed release `.apk` (no Google Play Console account or store submission required).

---

## 1. Local Keystore Generation (One-Time, Outside Git)
`android-app/app/build.gradle.kts` already enables `isMinifyEnabled = true`, `isShrinkResources = true`, and `proguard-rules.pro` for `release`, currently pointing to `signingConfigs.getByName("debug")` as a temporary placeholder.

Before distributing a release APK, generate `ediblefin-release.jks` and `key.properties` strictly outside Git (backup securely to your personal Drive/USB):

```powershell
keytool -genkey -v -keystore ediblefin-release.jks `
  -keyalg RSA -keysize 2048 -validity 10000 -alias ediblefin
```

Then configure `signingConfigs.release` in `android-app/app/build.gradle.kts` to read `key.properties` cleanly (`VERIFY` keep rules in `app/proguard-rules.pro` for `org.tensorflow.lite.*`, Firebase Firestore, `kotlinx.serialization`, and CameraX).

---

## 2. Build & Install on Physical Android Device (Android 14)

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
cd android-app
.\gradlew.bat assembleRelease
adb install -r app\build\outputs\apk\release\app-release.apk
```

---

## 3. Pre-Release Checklist
- [ ] `labels.txt` and `ediblefin_mobilenetv2_v1.tflite` inside `assets/` match [CONTRACTS.md](./CONTRACTS.md) and pass golden-vector parity (`TC-11`).
- [ ] `seed_fish_catalog.json` inside `assets/` is identical to `data/firestore/seed_fish_catalog.json` and aligned with ML labels (`VERIFY_BEFORE_BUILD.md` #15).
- [ ] `R8` / ProGuard release build runs CameraX + TFLite + Firestore + JSON fallback with zero obfuscation crashes (`VERIFY` keep rules).
- [ ] Release APK size `< 45 MB` verified in Android Studio APK Analyzer (consider converting `res/drawable/fish_*.jpg` to `.webp` if size budget tightens).
- [ ] Airplane Mode first-launch test (`TC-10`), EN/CEB toggle (`TC-02`), and all manual test cases (`TC-01`–`TC-17`) pass on the target Android device.
- [ ] No debug logs printing sensitive or noisy stack traces in release build.
