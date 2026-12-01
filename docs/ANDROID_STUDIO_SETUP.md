> **Purpose:** Complete step-by-step guide to install Android Studio, configure SDKs and JDK, open the `android-app/` Gradle project, and run EdibleFin on an Honor X7a physical phone or emulator.
> **Owner Agent:** Android Agent / Governance
> **Read First:** [AGENTS.md](../AGENTS.md), [DEVELOPMENT_SETUP.md](./DEVELOPMENT_SETUP.md), [TECH_STACK.md](./TECH_STACK.md)

# ANDROID_STUDIO_SETUP.md — Android Studio Installation & Run Guide

This guide covers installing **Android Studio** on Windows 11, syncing the **EdibleFin** Gradle project (`android-app/`), and building/running the app on a physical Android device or emulator.

---

## 1. Prerequisites

| Requirement | Verified Repo Target / Notes |
| :--- | :--- |
| **OS** | Windows 11 (64-bit, 16 GB RAM recommended) |
| **Git** | [Git for Windows](https://git-scm.com/downloads) |
| **Android Studio** | Ladybug / Meerkat or newer ([developer.android.com/studio](https://developer.android.com/studio)) |
| **Gradle Wrapper** | `8.10.2` (bundled in `android-app/gradle/wrapper/gradle-wrapper.properties`) |
| **AGP / Kotlin** | AGP `8.7.3` / Kotlin `2.0.21` (`android-app/gradle/libs.versions.toml`) |
| **Compile / Target / Min SDK** | `compileSdk = 36` (`VERIFY`), `targetSdk = 36` (`VERIFY`), `minSdk = 26` (Android 8.0) |
| **Target Physical Device** | Honor X7a (`RKY-LX2`, Android 14, 6 GB RAM) or any Android 8.0+ phone |

---

## 2. Installing Android Studio & SDK Components

1. Download and run the **Android Studio** installer for Windows from [developer.android.com/studio](https://developer.android.com/studio).
2. During the **Setup Wizard**, choose **Standard** installation so Android Studio installs:
   - Android SDK
   - Android SDK Platform-Tools (`adb`)
   - Default Android Virtual Device (AVD) / Emulator components
3. Once Android Studio opens to the Welcome screen, open **More Actions → SDK Manager** (or **File → Settings → Languages & Frameworks → Android SDK**):
   - **SDK Platforms tab:**
     - Check **Android 16 / API 36** (`compileSdk = 36` and `targetSdk = 36`, `VERIFY` exact SDK availability in your SDK Manager).
     - *(Optional)* Check **Android 8.0 (Oreo) / API 26** if you want to test `minSdk = 26` in an emulator.
   - **SDK Tools tab:**
     - Check **Android SDK Build-Tools** (latest matching API 36).
     - Check **Android SDK Platform-Tools** (`adb`).
     - Check **Android Emulator** and **Google USB Driver** (Windows).
   - Click **Apply** and wait for downloads to finish.

---

## 3. Opening the EdibleFin Project Correctly

> **Important:** The repository root (`EdibleFin/`) contains docs and metadata. The Android Gradle root is **`EdibleFin/android-app/`**.

1. Clone or pull the repository:
   ```powershell
   git clone <your-repo-url> EdibleFin
   ```
2. In Android Studio, click **Open** (not *New Project*), browse to **`EdibleFin\android-app`**, and click **OK**.
3. Wait for Android Studio to run **Gradle Sync**:
   - Android Studio automatically creates `android-app/local.properties` pointing `sdk.dir` to your Windows Android SDK path.
   - `android-app/app/build.gradle.kts` loads `BuildConfig` defaults automatically from `android-app/.env.example` (no manual `.env` creation is required unless overriding collection/asset names).
   - `android-app/gradle.properties` includes `android.suppressUnsupportedCompileSdk=36` and JVM settings (`-Xmx2048m`).

### Check the Gradle JDK Setting (If Sync Complains About Java)
- `android-app/app/build.gradle.kts` compiles with **Java 17 bytecode** (`JavaVersion.VERSION_17`), while `android-app/gradle.properties` may specify a local `org.gradle.java.home` path from the original workstation.
- If Gradle Sync reports that `org.gradle.java.home` points to a missing folder on your machine:
  1. Open **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**.
  2. Set **Gradle JDK** to Android Studio's embedded **JetBrains Runtime (jbr-17 or jbr-21)**.
  3. Either update `org.gradle.java.home` in `android-app/gradle.properties` to match your local Android Studio `jbr` path (e.g., `C:/Program Files/Android/Android Studio/jbr`) or remove that line so Android Studio manages the JDK automatically.
  4. Click **Sync Project with Gradle Files**.

### Optional: Firebase (`google-services.json`)
- **Offline Out-of-the-Box:** You do **not** need `google-services.json` to build or run EdibleFin. `android-app/app/build.gradle.kts` checks `if (file("google-services.json").exists())` before applying `com.google.gms.google-services`. Without it, `FishRepository` seamlessly loads all 10 bundled species and 2 categories from `assets/seed_fish_catalog.json` and `DataStoreCatalogCache`.
- **With Live Firestore Sync:** If connecting to your Firebase Spark project ([DEVELOPMENT_SETUP.md](./DEVELOPMENT_SETUP.md)), place `google-services.json` at `android-app/app/google-services.json` (gitignored) and click **Sync Now**.

---

## 4. Running the App from Android Studio

### Option A: Physical Android Phone (Recommended — Honor X7a / Android 14)

#### Via USB Cable:
1. On your phone, go to **Settings → About phone** and tap **Build number** 7 times to enable **Developer options**.
2. Go to **Settings → System & updates → Developer options** and enable **USB debugging**.
3. Connect the phone to your Windows 11 PC via USB and accept the **"Allow USB debugging?"** RSA prompt on the phone screen.
4. Confirm your phone appears in Android Studio's top device dropdown (or run `adb devices` in Terminal).
5. Select **`app`** in the run configuration dropdown and click **Run** (**▶** or `Shift+F10`).

#### Via Wireless Debugging (Android 11+):
1. Connect your phone and Windows 11 PC to the **same Wi-Fi network**.
2. Enable **Developer options → Wireless debugging** on your phone.
3. In Android Studio's device dropdown, choose **Pair Devices Using Wi-Fi** (or use `adb pair <ip>:<pairing_port>` followed by `adb connect <ip>:<port>` in PowerShell).
4. Once connected, select the wireless device and click **Run (`Shift+F10`)**.

### Option B: Android Emulator (AVD)
1. In Android Studio, open **Tools → Device Manager → Create Virtual Device (+)**.
2. Pick a phone profile (e.g., **Medium Phone** or **Pixel 7**) and download a system image (API `34`–`36`, or API `26` for `minSdk` verification).
3. Finish setup, start the AVD, select it in the device dropdown, and click **Run (`Shift+F10`)**.
   - *Note:* On an emulator, CameraX uses the virtual camera scene; you can also test **Identify → Upload Photo** by dragging JPG/PNG fish images onto the emulator window to populate the gallery.

---

## 5. Building, Installing & Checking via Windows PowerShell CLI

Run all Gradle wrapper commands from the `android-app/` directory:

```powershell
# Point JAVA_HOME to Android Studio's bundled JetBrains Runtime if not set globally
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"

cd android-app

# 1. Verify Kotlin compilation
.\gradlew.bat compileDebugKotlin

# 2. Build debug APK (app/build/outputs/apk/debug/app-debug.apk)
.\gradlew.bat assembleDebug

# 3. Install & launch directly on a connected device via Gradle
.\gradlew.bat installDebug

# Or install explicitly with adb:
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n com.ediblefin.app/.MainActivity

# 4. Run Android Lint checks
.\gradlew.bat lintDebug

# 5. Run local unit tests (when unit test sources are added in app/src/test/)
.\gradlew.bat testDebugUnitTest
```

---

## 6. What Works Immediately on Launch (Current App Scope)

| Feature | Current Behavior When Running |
| :--- | :--- |
| **Launcher Icon & Splash Screen** | Adaptive launcher icon (`ic_launcher`) and `androidx.core:core-splashscreen` launch theme transitioning cleanly to `Home`. |
| **Home Screen** | Pinned header with crisp circular logo, ocean-blue Hero card, one-time cold-start shimmer skeleton fading to horizontal Edible fish cards, Features list, Safety Notice, and pull-to-refresh loader. |
| **Fish Guide (`Guide`)** | Swipeable `HorizontalPager` + `SegmentedPillTabs` (**Edible** / **Not Recommended (Hazardous)**), instant search across English/Cebuano/Tagalog/scientific names, 10 offline species (`schema_version = 2`) with bundled photos, and full `FishDetailScreen` (including *Toxic* caution badge on *Buriring*). |
| **Settings & Bilingual / Theme UI** | `Settings` → `Languages` switches live between English (`values`) and Cebuano (`values-b+ceb`); `Theme` switches live between `Automatic`, `Light`, and `Dark`; `About` shows scope & disclaimer. |
| **Identify & TFLite Inference** | CameraX preview, gallery `PickVisualMedia` picker, EXIF rotation, and `ImageQualityChecker` run locally. **Note:** `assets/ediblefin_mobilenetv2_v1.tflite` is not yet bundled (pending Phase 2 Colab training), so tapping **Identify** will show *"Model file ediblefin_mobilenetv2_v1.tflite not yet bundled in assets/."* until the trained `.tflite` file is placed in `android-app/app/src/main/assets/`. |

---

## 7. Common Troubleshooting

* **`JAVA_HOME is not set` or JDK version mismatch:** Verify `File → Settings → Build Tools → Gradle → Gradle JDK` uses Android Studio's embedded JDK (17 or 21), or set `$env:JAVA_HOME` in PowerShell and inspect `org.gradle.java.home` in `android-app/gradle.properties`.
* **SDK Platform 36 not found:** Open **SDK Manager → SDK Platforms**, check **Show Package Details** if needed, install API 36, or confirm `local.properties` points to the same SDK directory configured in Android Studio.
* **ADB wireless connection drops after phone sleeps:** Re-check the active port in **Developer options → Wireless debugging**, then run `adb kill-server; adb start-server` and `adb connect <ip>:<port>`.
* **Windows PowerShell `adb` screenshot tip:** Never use `adb exec-out screencap -p > shot.png` in PowerShell (text redirection corrupts PNG binary bytes); use `adb shell screencap -p /sdcard/shot.png` followed by `adb pull /sdcard/shot.png .`.
