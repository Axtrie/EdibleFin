> **Purpose:** Step-by-step Windows 11 development setup for Android Studio, Python virtual environment, Colab/Kaggle workflow, Firebase Spark project, and Firestore connection.
> **Owner Agent:** Governance / Android Agent / Data Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md), [TECH_STACK.md](./TECH_STACK.md), [INFRASTRUCTURE.md](./INFRASTRUCTURE.md)

# DEVELOPMENT_SETUP.md — Windows 11 Setup Guide

> **Android Studio Users:** For detailed Android Studio installation, SDK API 36 / JDK setup, Gradle Sync, physical phone USB/wireless debugging, and running the app, see the dedicated **[ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md)** guide.

---

## 1. Core Tools on Windows 11 (16 GB RAM)
1. **Git:** Install Git for Windows; configure `git config --global user.name` and `user.email`.
2. **Visual Studio Code:** Install VS Code for editing Python scripts, JSON seed data, and Markdown docs.
3. **Android Studio:** Install current stable Android Studio (`Ladybug` / `Meerkat` or newer, `VERIFY`) and open **`android-app/`** as the Gradle root ([ANDROID_STUDIO_SETUP.md](./ANDROID_STUDIO_SETUP.md)). Via **SDK Manager**, install:
   * Android SDK Platform matching `compileSdk = 36` / `targetSdk = 36` (`VERIFY`) and optional `API 26` system image (`minSdk = 26`).
   * Android SDK Build-Tools + Platform-Tools (`adb`).
   * Bundled JetBrains Runtime / **JDK 17+** (`app/build.gradle.kts` targets Java 17 bytecode; check `org.gradle.java.home` in `android-app/gradle.properties`).
4. **Physical Device Debugging:** On your Android device (`Android 14` or `8.0+`), enable *Developer Options* (tap Build Number 7 times) → enable **USB Debugging** (or **Wireless debugging**) → verify with `adb devices`.

---

## 2. Local Python Virtual Environment (Windows PowerShell) *(Planned — `/ml-model` & `/data` scripts)*
Used for `prepare_splits.py`, local `.tflite` sanity checks, and `seed_firestore.py` once `/ml-model` and `/data` directories are created (heavy CNN training runs in Colab/Kaggle, not locally):

```powershell
# From repository root (install Python 3.10 or 3.11 first, VERIFY TF Windows compatibility)
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r ml-model/requirements.txt
pip install firebase-admin
```

---

## 3. Google Colab / Kaggle + Google Drive Workflow *(Phase 2)*
1. Create `MyDrive/EdibleFin_Dataset/raw/<8_class_folders>/` and `MyDrive/EdibleFin_Dataset/checkpoints/` in Google Drive.
2. Open `ml-model/notebooks/ediblefin_colab.ipynb` in **Google Colab**, select **Runtime → Change runtime type → T4 GPU**, and mount Google Drive (`drive.mount('/content/drive')`).
3. After training and running `evaluate.py` + `export_tflite.py`, download `ediblefin_mobilenetv2_v1.tflite`, `labels.txt`, and `golden_test_vectors.json` from Drive into `android-app/app/src/main/assets/`.

---

## 4. Firebase Spark Project & Android Connection *(Optional for Offline Dev)*
* **Offline Mode Works Without Firebase Config:** `android-app/app/build.gradle.kts` checks `if (file("google-services.json").exists())` before applying `com.google.gms.google-services`, and reads non-secret runtime defaults from `android-app/.env.example` (or gitignored `.env`). The Android app builds and runs 100% offline via `assets/seed_fish_catalog.json`.
* **When Connecting Live Cloud Firestore:**
  1. Open [Firebase Console](https://console.firebase.google.com/) → **Add Project** (disable Google Analytics during creation to keep zero telemetry) → verify plan stays **Spark (No-Cost)**.
  2. Click **Firestore Database → Create database** → choose nearest Asia/Southeast Asia region (e.g., `asia-southeast1`, `VERIFY`) → start in **Production mode** → paste rules from `data/firestore/firestore.rules` ([SECURITY_PRIVACY.md](./SECURITY_PRIVACY.md)) and **Publish**.
  3. Register an **Android App** in Firebase Project Settings using package name `com.ediblefin.app`, download `google-services.json`, and place it at `android-app/app/google-services.json` (gitignored).
  4. Seed the categories and species once using `python data/scripts/seed_firestore.py` ([DATA_MODEL.md](./DATA_MODEL.md)), then verify live sync on a physical Android device.
