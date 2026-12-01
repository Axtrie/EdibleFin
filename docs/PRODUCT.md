> **Purpose:** Product vision, target tourist persona, supported species matrix, scope boundaries, bilingual disclaimers, and UX principles.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [README.md](../README.md), [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md)

# PRODUCT.md — EdibleFin Product Specification

## 1. Purpose & Target Users
EdibleFin helps tourists visiting **Olango Island, Cebu** (markets, coastal landing sites, and reef-adjacent dining spots) quickly identify unfamiliar fish from a photo and view clear, species-level edibility awareness in **English** or **Cebuano/Bisaya**.

* **Primary Persona:** Domestic or international tourist with an Android 8.0+ phone, unfamiliar with local Visayan fish names, operating in bright outdoor conditions with intermittent or zero mobile data.
* **Entry Experience:** Opens directly to **Home** with zero login, registration, or onboarding wall.

---

## 2. Supported Classes (Fixed Scope)
Exact class indices and field mappings are governed by [CONTRACTS.md](./CONTRACTS.md).

| Class (`model_label`) | Scientific Name (Database) | Category | Product & Safety Notes |
| :--- | :--- | :--- | :--- |
| `mulmul` | Parrotfish, subfamily Scarinae (family Labridae) | `Edible` | Group-level class (*Molmol*/*Mulmul*). Many parrotfish species share this name; reference and training photos cover multiple species. |
| `tulingan` | *Auxis rochei* (FishBase, Cebuano vernacular) | `Edible` | May cover related small tunas (e.g., *Auxis thazard*). Mention in description; include Scombridae histamine/storage caution (`VERIFY` wording). |
| `tanigue` | *Scomberomorus commerson* (FishBase, Tagalog vernacular) | `Edible` | Replaces earlier `"Tangisan"`. Confirm Cebuano local name with Olango vendors (`VERIFY`); include Scombridae storage caution (`VERIFY`). |
| `bangus` | *Chanos chanos* | `Edible` | Widely recognized milkfish; note fine intramuscular bones in description. |
| `buliring` | Family Tetraodontidae (`VERIFY` exact local species) | `Not Recommended (Hazardous)` | Pufferfish can carry potent tetrodotoxin (`VERIFY` wording). |
| `stonefish` | Genus *Synanceia* | `Not Recommended (Hazardous)` | Venomous dorsal spines (`VERIFY` wording). |
| `lionfish` | Genus *Pterois* | `Not Recommended (Hazardous)` | Venomous fin spines (`VERIFY` wording). |
| `unknown_not_in_dataset` | `n/a` | `n/a` | Rejection class for non-target fish, market clutter, hands, plates, and backgrounds; routes to `"Unable to identify"`. |

> **Current Catalog Status (`schema_version = 2`):** The bundled Android offline Guide catalog (`android-app/app/src/main/assets/seed_fish_catalog.json`) currently includes **10 local species** (`bangus`, `tamban_tuloy`, `danggit`, `tulingan`, `mulmul`, `buriring` with a `Toxic`/`Makahilo` caution badge on `FishDetailScreen`, `gatasan`, `lionfish`, `taungan`, `mameng`) while `assets/labels.txt` retains the 8-class ML contract pending Phase 2 training ([VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md) #15).

---

## 3. Hard Scope Limits
1. Identifies **only** the 7 supported fish classes (fails gracefully on anything else).
2. **Species-level awareness only:** Cannot detect freshness, spoilage, ciguatera, environmental toxins, contamination, parasites, or human allergens.
3. **No medical advice, cooking/preparation recipes, or personalized dietary recommendations.**
4. **AI-assisted information only:** Never framed as an expert, veterinary, or regulatory food-safety determination.
5. **Fish only, non-commercial:** Zero ads, zero monetization, zero analytics/telemetry SDKs.

---

## 4. Fixed Result & Detail Disclaimers
Every **Result** screen (including `Unable to Identify`) and **Guide Detail** screen displays a non-dismissible disclaimer banner:

* **English:** `"Species-based awareness only. EdibleFin cannot tell if this fish is fresh, safe, or properly prepared."`
* **Cebuano (`VERIFY`):** `"Kaalam base sa klase sa isda lamang. Ang EdibleFin dili makasulti kon presko ba, luwas, o maayo ang pagka-andam niini nga isda."`

---

## 5. UX Principles
* **Safety First, Never Color-Only:** Always pair `Edible` (green + checkmark icon) and `Not Recommended (Hazardous)` (red/amber + warning triangle icon) with explicit text labels for color-blind accessibility and outdoor sunlight contrast.
* **Transparency Over False Certainty:** Always display the confidence score and Top-3 alternatives, and warn explicitly if a hazardous species appears in the Top-3.
* **Offline-First Trust:** Never block the Fish Guide or Fish Identification behind an internet connection check.
* **Ephemeral Photos:** User-captured or selected photos stay strictly in RAM for inference and are never uploaded or saved.
