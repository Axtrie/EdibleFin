> **Purpose:** Product vision, target tourist persona, 10-species dataset matrix, scope boundaries, bilingual disclaimers, and UX principles.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [README.md](../README.md), [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md)

# PRODUCT.md — EdibleFin Product Specification

## 1. Purpose & Target Users
EdibleFin helps tourists visiting **Olango Island, Cebu** (markets, coastal landing sites, and reef-adjacent dining spots) quickly identify unfamiliar fish from a photo and view clear, species-level edibility awareness in **English** or **Cebuano/Bisaya**.

* **Primary Persona:** Domestic or international tourist with an Android 8.0+ phone, unfamiliar with local Visayan fish names, operating in bright outdoor conditions with intermittent or zero mobile data.
* **Entry Experience:** Opens directly to **Home** with zero login, registration, or onboarding wall.

---

## 2. Supported Species Dataset (10 Species + Rejection Class)
Catalog schema and model contracts are governed by [CONTRACTS.md](./CONTRACTS.md) and [DATA_MODEL.md](./DATA_MODEL.md).

| # | Species (`id` / `model_label`) | Common Name | Scientific Name | Category (UI / DB) | Product & Safety Notes |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `bangus` | Milkfish | *Chanos chanos* | `Edible` | Elongated silvery fish with deeply forked tail; note numerous small bones and freshness handling. |
| 2 | `tamban_tuloy` | Indian Oil Sardine | *Sardinella longiceps* | `Edible` | Slender silvery sardine with dark gill-cover spot; requires proper refrigeration to prevent rapid spoilage. |
| 3 | `danggit` | Rabbitfish | *Siganus canaliculatus* *(representative)* | `Edible` | Oval compressed body; dorsal, pelvic, and anal spines can cause painful puncture wounds during cleaning. |
| 4 | `tulingan` | Mackerel Tuna | *Euthynnus affinis* | `Edible` | Streamlined tuna with dark wavy back markings; scombroid histamine caution if unchilled. |
| 5 | `mulmul` | Parrotfish | Subfamily *Scaridae* | `Edible` | Colorful reef fish with beak-like fused teeth; note location-dependent ciguatera risk in reef fish. |
| 6 | `gatasan` | Stonefish | *Synanceia verrucosa* | `Not Recommended (Hazardous)` *(Not Edible)* | Heavily camouflaged reef fish with potent venomous dorsal spines; never touch or handle. |
| 7 | `lionfish` | Lionfish | *Pterois volitans* | `Not Recommended (Hazardous)` *(Not Edible)* | Striped reef fish with venomous dorsal, pelvic, and anal fin spines; avoid bare-handed handling. |
| 8 | `taungan` | Bumphead Parrotfish | *Bolbometopon muricatum* | `Not Recommended (Hazardous)` *(Not Edible)* | Vulnerable (IUCN VU) conservation species with slow recovery; avoid harvest/consumption. |
| 9 | `mameng` | Napoleon Wrasse | *Cheilinus undulatus* | `Not Recommended (Hazardous)` *(Not Edible)* | Endangered (IUCN EN) & CITES Appendix II species; also carries potential ciguatera risk. |
| 10 | `buriring` | Pufferfish | *Arothron manilensis* | `Edible` *(with `Toxic` caution on Detail)* | Can contain heat-stable tetrodotoxin neurotoxin; safety note strongly warns consumption is dangerous and not recommended. |
| — | `unknown_not_in_dataset` | Unknown | `n/a` | `n/a` | Rejection class for non-target fish, market clutter, hands, plates, and backgrounds; routes to `"Unable to identify"`. |

*(Note: `assets/labels.txt` currently holds the initial 8-class ML baseline awaiting Phase 2 retraining/alignment with all 10 catalog species; see [VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md) #15.)*

---

## 3. Hard Scope Limits
1. **Species-level awareness only:** Cannot detect freshness, spoilage, ciguatera, environmental toxins, contamination, parasites, or human allergens.
2. **No medical advice, cooking/preparation recipes, or personalized dietary recommendations.**
3. **AI-assisted information only:** Never framed as an expert, veterinary, or regulatory food-safety determination.
4. **Fish awareness only, non-commercial:** Zero ads, zero monetization, zero analytics/telemetry SDKs.

---

## 4. Fixed Result & Detail Disclaimers
Every **Result** screen (including `Unable to Identify`) and **Guide Detail** screen displays a non-dismissible disclaimer banner:

* **English:** `"Species-based awareness only. EdibleFin cannot tell if this fish is fresh, safe, or properly prepared."`
* **Cebuano:** `"Kaalam base sa klase sa isda lamang. Ang EdibleFin dili makasulti kon presko ba, luwas, o maayo ang pagka-andam niini nga isda."`

---

## 5. UX Principles
* **Safety First, Never Color-Only:** Always pair `Edible` (green + checkmark icon), `Not Edible` / `Not Recommended (Hazardous)` (red + warning triangle icon), and `Toxic` caution (amber + warning icon on Detail) with explicit text labels for color-blind accessibility and outdoor sunlight contrast.
* **Transparency Over False Certainty:** Always display the confidence score and Top-3 alternatives, and warn explicitly if a hazardous species appears in the Top-3.
* **Offline-First Trust:** Never block the Fish Guide or Fish Identification behind an internet connection check.
* **Ephemeral Photos:** User-captured or selected photos stay strictly in RAM for inference and are never uploaded or saved.
