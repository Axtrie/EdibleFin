> **Purpose:** Short list of remaining decisions and inputs needed strictly from the solo developer, mapped to the files and phases they block.
> **Owner Agent:** Governance (Solo Developer)
> **Read First:** [AGENTS.md](../AGENTS.md), [VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md)

# OPEN_QUESTIONS.md — Questions Needed From Developer

| # | Question | Files Affected | Status / Blocks Phase |
| :-: | :--- | :--- | :--- |
| **1** | **Confirm regional Cebuano spellings in `seed_fish_catalog.json`** *(e.g., *Buriring* vs *Buliring*, *Bantol*/*Noog-noog* for Stonefish, and *Tulingan* local usage around Olango Island)* | `docs/PRODUCT.md`, `docs/DATA_MODEL.md`, `android-app/app/src/main/assets/seed_fish_catalog.json` | Open (`PHASE-1`) |
| **2** | **Should `android-app/app/google-services.json` stay gitignored (with manual copy on your laptop) or will your GitHub repo be private?** *(Public repos expose project config if committed, though Firestore is read-only.)* | `.gitignore`, `docs/FOLDER_STRUCTURE.md`, `docs/DEVELOPMENT_SETUP.md` | Open (`PHASE-1`, `PHASE-3`) |
| **3** | **Android package name / `applicationId`** | `docs/ANDROID_CLIENT.md`, `docs/DEVELOPMENT_SETUP.md` | **Resolved:** `com.ediblefin.app` locked in Gradle |
| **4** | **Default launch language** | `docs/ANDROID_CLIENT.md`, `docs/PRODUCT.md` | **Resolved:** English default with in-app Cebuano switcher |
| **5** | **Clean photos for bundled Guide thumbnails** | `docs/FOLDER_STRUCTURE.md`, `android-app/app/src/main/res/drawable/` | **Resolved:** 10 bundled species images (`fish_*.jpg`) added to `res/drawable/` (optional `.webp` compression in Phase 5) |
| **6** | **Should the Phase 2 TFLite model (`labels.txt`) be trained for all 10 Guide species (`tamban_tuloy`, `danggit`, `buriring`, `gatasan`, `taungan`, `mameng`, etc.) or stay at the 8-class contract?** | `docs/CONTRACTS.md`, `android-app/app/src/main/assets/labels.txt`, `IdentifyViewModel.kt` | Open (`PHASE-1`, `PHASE-2`, `PHASE-4`) |
