> **Purpose:** Firestore read-only security rules without authentication, risk analysis, Spark quota protection, App Check feasibility, and device privacy stance.
> **Owner Agent:** Data Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [DATA_MODEL.md](./DATA_MODEL.md), [decisions/ADR-0001-no-accounts-public-readonly-firestore.md](./decisions/ADR-0001-no-accounts-public-readonly-firestore.md)

# SECURITY_PRIVACY.md — Security Rules & Privacy Architecture

## 1. Firestore Security Rules (`data/firestore/firestore.rules`)
Because EdibleFin has **zero login, zero accounts, and zero anonymous authentication**, security rules enforce **public read-only access** exclusively on the two static catalog collections and **deny every write and all other paths**:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /fish_categories/{categoryId} {
      allow get, list: if true;
      allow create, update, delete: if false;
    }

    match /fish_species/{speciesId} {
      allow get, list: if true;
      allow create, update, delete: if false;
    }

    match /{document=**} {
      allow read, write: if false;
    }
  }
}
```

---

## 2. Risk Analysis & Free-Plan Quota Protection

| Risk | Severity | Explanation | Mitigation on Spark Plan |
| :--- | :--- | :--- | :--- |
| **Public Config Scraping** | Low | Anyone inspecting the APK can read `google-services.json` (API key + project ID) and query the 9 public fish documents. | Acceptable because catalog data is non-sensitive public educational text; all writes are blocked at Firestore rule level. |
| **Read Quota Abuse** | Medium | Spark plan caps Firestore at **50,000 reads/day** (`VERIFY`). A malicious script looping `GET` requests could exhaust the daily quota and return `RESOURCE_EXHAUSTED` to real users. | 1) App caches catalog in memory + Firestore persistent disk cache.<br>2) App falls back transparently to `assets/seed_fish_catalog.json` whenever Firestore fails or quota is hit—the app **never breaks**. |
| **Unauthorized Writes** | Critical (Prevented) | Without auth, writable collections would allow vandalism/spam. | `allow create, update, delete: if false;` blocks 100% of client writes; updates happen only via local Admin SDK (`seed_firestore.py`). |

---

## 3. Read-Minimizing Strategy (Staying Well Inside Spark Free Quotas)
* **Catalog Size:** 2 documents (`fish_categories`) + 7 documents (`fish_species`) = **9 documents total**.
* **Fetch Once Per Cold Start:** `FishRepository` fetches the 9 documents at most once per app launch and holds them in an in-memory list (`memoryCatalog`). Navigating between Guide, Search, Detail, and Result uses **0 Firestore reads**.
* **Firestore Persistent Disk Cache:** Enabled by default (`PersistentCacheSettings`) so offline/reopened sessions serve locally without network reads unless refreshed.
* **Daily Quota Math:** Even 500 cold app launches per day = `500 × 9 = 4,500` reads/day (**9%** of the 50,000/day Spark limit, `VERIFY`).

---

## 4. App Check Practicality Without Login
* Firebase App Check (Play Integrity) does **not** require user login, as it attests the app binary/device rather than a user account.
* **Why App Check is NOT used here:** Play Integrity requires linking your app through **Google Play Console / Play App Signing** (which requires a **$25 USD** developer registration fee, `VERIFY`) or provisioning per-device debug tokens manually. On a strictly **$0 sideloaded APK**, Play Integrity will fail attestation on user devices.
* **Decision:** Do **not** enable App Check enforcement; rely on read-only rules + tiny document footprint + bundled JSON fallback.

---

## 5. Privacy Stance (Zero Personal Data, Zero Analytics)
* **User Photos Never Leave the Device:** Camera captures and gallery picks are decoded into an in-memory `Bitmap`, preprocessed, passed to the on-device TFLite `Interpreter`, and garbage-collected. Photos are **never** uploaded, logged, or saved to external storage.
* **Zero Telemetry / Tracking:** No Firebase Analytics, no Crashlytics PII, no advertising IDs (`AD_ID` permission not requested), no GPS/location permissions requested.
