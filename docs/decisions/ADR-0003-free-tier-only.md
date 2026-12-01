> **Purpose:** Enforce zero-billing free-tier-only tooling and bundled local species images.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [README.md](./README.md), [../INFRASTRUCTURE.md](../INFRASTRUCTURE.md)

# ADR-0003: Free-Tier-Only Infrastructure & Bundled Species Drawables

* **Status:** Accepted
* **Context:** This solo academic project has zero budget and must never require a credit card or billing account. New Firebase projects require the paid Blaze plan for Firebase Cloud Storage buckets and Cloud Functions (`VERIFY`), and Google Play publishing costs $25 USD (`VERIFY`).
* **Decision:** Restrict all services to free tiers only: Firebase Spark (Firestore only), Google Colab/Kaggle free GPUs, Google Drive (15 GB free), GitHub free, and direct APK sideloading. Bundle all 7 species reference images inside `res/drawable/*.webp`.
* **Consequences:**
  * (+) Zero financial cost and zero billing-surprise risk; instant offline image rendering in Guide and Result.
  * (-) Updating species reference images requires shipping a new APK build rather than swapping files in Cloud Storage.
