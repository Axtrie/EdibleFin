> **Purpose:** Complete free-tier infrastructure setup (Firebase Spark, Google Colab/Kaggle, Google Drive, GitHub), quota limits, and explicitly excluded paid services.
> **Owner Agent:** Data Agent / Governance
> **Read First:** [AGENTS.md](../AGENTS.md), [SECURITY_PRIVACY.md](./SECURITY_PRIVACY.md), [decisions/ADR-0003-free-tier-only.md](./decisions/ADR-0003-free-tier-only.md)

# INFRASTRUCTURE.md — Free-Tier Services & Quotas

EdibleFin runs strictly at **$0 cost** with zero credit cards or billing accounts linked.

---

## 1. Approved Free-Tier Services & Quotas

| Service | Plan | Key Free Limits (`VERIFY` current limits) | EdibleFin Expected Usage |
| :--- | :--- | :--- | :--- |
| **Firebase Cloud Firestore** | **Spark (No-Cost)** | `50,000` reads/day, `20,000` writes/day, `20,000` deletes/day, `1 GiB` storage, `10 GiB/mo` egress (`VERIFY`) | `9` reads/cold launch (`< 1%` daily quota); `< 1 MB` storage; `0` client writes. |
| **Google Colab** | **Free Tier** | Dynamic free T4 GPU sessions with idle timeouts (`VERIFY`) | ~20–30 min training runs with checkpoints saved to Google Drive. |
| **Kaggle Notebooks** | **Free Tier** | ~30 hrs/week free GPU quota (`VERIFY`) | Backup GPU environment if Colab GPU quota temporarily throttles. |
| **Google Drive** | **Free Account** | `15 GB` storage (`VERIFY`) | Holds raw Olango/CC fish dataset (`~1–3 GB`) and `.keras` checkpoints. |
| **GitHub** | **Free Personal** | Unlimited public/private repos (`VERIFY`) | Stores source code, governance docs, metadata CSV, and compact `.tflite` (`< 10 MB`). |

---

## 2. Explicitly Excluded Services (Require Billing or Violate Final Decisions)
* **Firebase Cloud Storage:** Excluded because new Firebase projects require upgrading to the **Blaze** billing plan (`VERIFY`). Replaced by bundled APK drawables (`res/drawable/fish_*.webp`).
* **Firebase Cloud Functions / Cloud Run:** Excluded (require Blaze billing and violate 100% on-device inference decision).
* **Hugging Face Spaces / Any Cloud Inference API:** Excluded by final decision (100% on-device TFLite inference only).
* **Firebase Authentication:** Excluded by final decision (zero login/accounts).
* **Google Play Console Distribution:** Excluded ($25 USD one-time fee, `VERIFY`); APK is installed directly on target Android hardware via USB/sideloading.
* **Google Play Integrity / App Check Enforcement:** Excluded because Play Integrity requires Play Console linking (`$25` fee, `VERIFY`) for non-debug release builds.
