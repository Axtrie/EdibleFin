> **Purpose:** Lock no-login architecture and public read-only Cloud Firestore access rules.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [README.md](./README.md), [../SECURITY_PRIVACY.md](../SECURITY_PRIVACY.md)

# ADR-0001: No User Accounts & Public Read-Only Cloud Firestore

* **Status:** Accepted
* **Context:** EdibleFin serves tourists looking up immediate fish awareness at Olango Island markets. Requiring sign-in, registration, or Firebase Authentication (even anonymous auth) adds friction and unnecessary complexity. All fish catalog documents (`fish_categories`, `fish_species`) are non-sensitive public educational records.
* **Decision:** Exclude Firebase Authentication and any account/login flow permanently. Open directly to `Home`. Configure Cloud Firestore (Spark plan) with public read-only rules (`allow get, list: if true;`) on `fish_categories` and `fish_species`, and deny all writes (`if false`).
* **Consequences:**
  * (+) Zero onboarding friction; simpler Android client and zero PII storage.
  * (-) Anyone with the APK config can read the 9 public documents, and Play Integrity App Check is skipped due to Play Console billing ($25). Mitigated via one-read-per-session caching and bundled JSON fallback.
