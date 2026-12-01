> **Purpose:** Dataset collection protocol at Olango Island, online Creative Commons sourcing, license-tracking spreadsheet schema, labeling rules, and Google Drive / `/data` folder layout.
> **Owner Agent:** ML Agent (Collaborates with Data Agent)
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [source/README.md](./source/README.md)

# DATASET.md — Dataset Collection, Labeling & License Tracking

> **Current Status (`Blueprint — Pending Phase 1`):** `/data/` folders and `dataset_manifest.csv` have not yet been created on disk. Note that the Android Guide catalog (`assets/seed_fish_catalog.json`) currently includes 10 species (`schema_version = 2`); align final training class folders with [VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md) (#15).

Because no ready-made dataset exists for these exact local Olango Island classes, the dataset is built from scratch in **Google Drive** (never committed to Git).

---

## 1. Volume Targets & Class Balance
* **Minimum Target:** `150` unique images per class (`1,200` total across 8 classes).
* **Ideal Target:** `300–500` images per class. Uneven class counts are acceptable and handled via class weights in [ML_PIPELINE.md](./ML_PIPELINE.md).
* **Special Focus Pairs:** Ensure at least `200+` diverse photos each for **`tulingan`** (*Auxis rochei*) and **`tanigue`** (*Scomberomorus commerson*) showing whole bodies, tail keels, and side bars to minimize cross-confusion.
* **`unknown_not_in_dataset` Composition:** Include other local non-target fish (*lapu-lapu*, *tilapia*, *danggit*), empty market stalls, ice boxes, plates, hands, coral/sand, and non-fish objects.

---

## 2. Primary Collection (Olango Island Markets & Landing Sites)
* Capture photos with the **Honor X7a** rear camera across varied angles (`side profile`, `45-degree`, `top-down`), lighting (`bright sun`, `tarp shade`), and backgrounds (`wooden table`, `plastic crate`, `ice`, `hand-held`).
* **Critical Rule:** Assign a unique `session_id` per individual fish specimen or market vendor batch (e.g., `olango_santarosa_tulingan_s04`). Never put bursts of the same fish into different splits.

---

## 3. Secondary Online Sources & Licensing Rules
Supplement rare hazardous classes (`buliring`, `stonefish`, `lionfish`) and add background diversity from:
1. **iNaturalist / GBIF:** Filter strictly for research-grade observations with `CC0`, `CC-BY`, or `CC-BY-NC` licenses (`VERIFY` export filter settings).
2. **Wikimedia Commons:** Use verified `CC0`, `Public Domain`, or `CC-BY-SA` marine photos.
3. **Roboflow Universe / Kaggle:** Only use datasets with explicit open licenses (`CC-BY 4.0`, `MIT`, `CC0`) and manually re-verify every fish label before ingestion.
* **Rejected Sources:** Watermarked stock photos, illustrations/drawings, aquarium cartoons, and unlicensed web scrapes.

---

## 4. License & Labeling Spreadsheet (`data/metadata/dataset_manifest.csv`)

| Column Name | Example Value | Required? | Purpose |
| :--- | :--- | :--- | :--- |
| `filename` | `olango_tulingan_s04_001.jpg` | Yes | Exact image filename inside `raw/<verified_label>/` |
| `verified_label` | `tulingan` | Yes | Must match one of the 8 labels in [CONTRACTS.md](./CONTRACTS.md) |
| `session_id` | `olango_santarosa_s04` | Yes | Grouping key for `GroupShuffleSplit` (prevents burst leakage) |
| `source_type` | `olango_field` / `inaturalist` / `wikimedia` / `kaggle` / `roboflow` | Yes | Tracks origin |
| `source_url_or_site` | `Santa Rosa Fish Landing, Olango` or URL | Yes | Audit trail |
| `license` | `Own Photo` / `CC-BY-4.0` / `CC0` | Yes | Academic license compliance |
| `photographer_or_author` | `Solo Developer` or iNaturalist username | Yes | Attribution tracking |
| `verified_by` | `Olango Vendor + FishBase` | Yes | Taxonomic verification record |
| `notes` | `Whole fish on ice, slight glare` | Optional | Quality/edge-case notes |

---

## 5. Folder Layout (Google Drive & Local Workspace)

```text
Google Drive: MyDrive/EdibleFin_Dataset/   (Gitignored locally under data/raw/)
├── raw/
│   ├── bangus/
│   ├── buliring/
│   ├── lionfish/
│   ├── mulmul/
│   ├── stonefish/
│   ├── tanigue/
│   ├── tulingan/
│   └── unknown_not_in_dataset/
└── checkpoints/
    └── best.keras

Git-Tracked Metadata (/data/metadata/):
└── dataset_manifest.csv                   (Header + tracking rows, zero raw images)
```
