> **Purpose:** Decide how Fish Guide and Result metadata work offline on first launch and under Firestore quota limits.
> **Owner Agent:** Android Agent / Data Agent
> **Read First:** [README.md](./README.md), [../ARCHITECTURE.md](../ARCHITECTURE.md), [../DATA_MODEL.md](../DATA_MODEL.md)

# ADR-0005: Firestore Persistent Cache + Bundled JSON Fallback

* **Status:** Accepted
* **Context:** Relying solely on Firestore's built-in offline cache fails if a tourist launches the app for the very first time without internet, because the cache starts empty. Conversely, dropping Firestore completely violates the database decision.
* **Decision:** Keep Cloud Firestore persistent disk caching enabled **and** bundle an identical `assets/seed_fish_catalog.json` inside the APK. `FishRepository` reads once per cold start from Firestore (cache or server) and falls back automatically to `seed_fish_catalog.json` if Firestore returns empty or errors.
* **Consequences:**
  * (+) 100% functional Guide and Identification even on a fresh install in Airplane Mode, plus immunity to Spark daily quota exhaustion.
  * (-) Whenever `seed_fish_catalog.json` is updated in Firestore, the bundled `assets/` copy must also be synced before building the APK.
