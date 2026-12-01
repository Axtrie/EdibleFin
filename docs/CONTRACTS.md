> **Purpose:** Single source of truth for model labels, tensor contracts, preprocessing, thresholds, safety rules, and Firestore/JSON field mappings.
> **Owner Agent:** Shared (Propose/Append Only — Developer Approves Changes)
> **Read First:** [AGENTS.md](../AGENTS.md), [README.md](../README.md)

# CONTRACTS.md — System Contracts (Single Source of Truth)

All agents MUST import values from this contract rather than duplicating constants across files.

---

## 1. Model Label Order (`labels.txt`)

Training directories and TFLite output indices **must** follow exact alphabetical order (`image_dataset_from_directory` default):

```text
0: bangus
1: buliring
2: lionfish
3: mulmul
4: stonefish
5: tanigue
6: tulingan
7: unknown_not_in_dataset
```

* **`labels.txt` exact file content (8 lines, LF endings, no extra blank lines):**
```text
bangus
buliring
lionfish
mulmul
stonefish
tanigue
tulingan
unknown_not_in_dataset
```

* **Unknown Class Index:** `7` (`model_label = "unknown_not_in_dataset"`).
* **Hazardous Class Set:** `{"buliring", "stonefish", "lionfish"}` (indices `1, 2, 4`).
* **Edible Class Set:** `{"bangus", "mulmul", "tanigue", "tulingan"}` (indices `0, 3, 5, 6`).

---

## 2. Model Input / Output & Preprocessing Contract

| Parameter | Exact Contract Value | Notes |
| :--- | :--- | :--- |
| **Model Filename** | `ediblefin_mobilenetv2_v1.tflite` | Placed in `android-app/app/src/main/assets/` |
| **Input Tensor Shape** | `[1, 224, 224, 3]` | `batch=1`, `height=224`, `width=224`, `channels=3` |
| **Input Data Type** | `FLOAT32` | `ByteBuffer` in `ByteOrder.nativeOrder()` |
| **Color Channel Order** | `RGB` | Red, Green, Blue (never BGR) |
| **Orientation** | EXIF upright before crop/resize | Apply JPEG ExifInterface rotation first on Android |
| **Resize / Crop Method** | Center-crop square (`min(w, h)`) → Bilinear resize to `224x224` | Must match Python `prepare_and_eval` preprocessing |
| **Normalization Formula** | `(pixel_0_255 / 127.5f) - 1.0f` | Maps `[0, 255]` → `[-1.0, 1.0]` (`MobileNetV2` `preprocess_input`) |
| **Output Tensor Shape** | `[1, 8]` (`FLOAT32`) | Softmax probabilities summing to `1.0` |

> **Critical Parity Rule:** Do **not** embed a `Rescaling` layer inside the Keras model if Android already normalizes to `[-1.0, 1.0]`. Follow **one** convention: raw `[0, 255]` into `mobilenet_v2.preprocess_input` in Keras export **or** external normalization in both Python evaluation of `.tflite` and Android `Bitmap` conversion. This contract standardizes on **external `[-1.0, 1.0]` normalization** for TFLite inputs (no double-rescaling inside the graph).

---

## 3. Confidence Thresholds & Safety Post-Processing Rules

* **`CONFIDENCE_THRESHOLD` (Initial Baseline):** `0.72f` *(Tune on Phase 2 validation set PR/calibration curve; update this file if tuned.)*
* **`HAZARD_TOP3_THRESHOLD`:** `0.15f`
* **Unknown / Rejection Rule:**
  * Route to **`Unable to Identify`** screen/state if **ANY** of the following holds:
    1. `top1.model_label == "unknown_not_in_dataset"`
    2. `top1.confidence < CONFIDENCE_THRESHOLD`
* **Top-3 Alternatives Rule:**
  * Always sort all 8 class probabilities descending and retain Top-3 (`top_3`).
  * Filter or badge `unknown_not_in_dataset` clearly in UI explanations.
* **Hazardous-in-Top-3 Caution Rule:**
  * If **any** candidate in `top_3` has `model_label ∈ {"buliring", "stonefish", "lionfish"}` **and** `confidence >= HAZARD_TOP3_THRESHOLD`, **AND** the Top-1 result is not already categorized as `Not Recommended (Hazardous)` (including if Top-1 is `Edible` or `Unable to Identify`), the Result UI **must** display a high-visibility safety caution banner warning that a hazardous look-alike scored in the top predictions.
* **Image Quality Pre-Check (`ImageQualityChecker`) (`VERIFY` calibrated thresholds on physical Android camera photos):**
  * Minimum width/height: `224 px`
  * Dark/Overexposed mean luma bounds: `< 30f` or `> 240f` (0–255 scale, `VERIFY`)
  * Blur (Laplacian variance): `< 60.0` triggers soft retake warning (`VERIFY`)

---

## 4. Firestore Schema & `model_label`-to-Document-ID Mapping

### Collection 1: `fish_categories`
* **Document IDs:** `"edible"`, `"not_recommended_hazardous"`
* **Exact Field Names:**
  * `id` (`string`)
  * `name_en` (`string`: `"Edible"`, `"Not Recommended (Hazardous)"`)
  * `name_ceb` (`string`: `"Makaon"` `VERIFY`, `"Dili Irekomendar (Delikado)"` `VERIFY`)
  * `description_en` (`string`)
  * `description_ceb` (`string`)

### Collection 2: `fish_species`
* **Document IDs (8-Class ML Baseline vs. 10-Species Catalog v2):**
  * *Locked 8-Class ML `labels.txt` baseline:* `"bangus"`, `"buliring"`, `"lionfish"`, `"mulmul"`, `"stonefish"`, `"tanigue"`, `"tulingan"` *(Note: `unknown_not_in_dataset` has **no** Firestore document; handled in-app.)*
  * *Implemented Android `assets/seed_fish_catalog.json` (`schema_version = 2`):* currently bundles **10 species** (`"bangus"`, `"tamban_tuloy"`, `"danggit"`, `"tulingan"`, `"mulmul"`, `"buriring"`, `"gatasan"`, `"lionfish"`, `"taungan"`, `"mameng"`) with bundled `res/drawable/fish_<id>.jpg` images. Reconciling `labels.txt` / Phase 2 training classes with the 10-species catalog is tracked in [VERIFY_BEFORE_BUILD.md](./VERIFY_BEFORE_BUILD.md) (#15).
* **Exact Field Names:**
  * `id` (`string`, matches document ID)
  * `common_name` (`string`)
  * `local_names` (`map<string, list<string>>` with keys `"ceb"`, `"tl"`, `"en"` — e.g. `{"ceb": ["Molmol", "Mulmul"], "tl": ["Loro"], "en": ["Parrotfish"]}`)
  * `scientific_name` (`string`)
  * `description_en` (`string`)
  * `description_ceb` (`string`)
  * `habitat` (`string`)
  * `habitat_en` (`string`, optional `schema_version = 2` localized habitat)
  * `habitat_ceb` (`string`, optional `schema_version = 2` localized habitat)
  * `safety_info_en` (`string`)
  * `safety_info_ceb` (`string`)
  * `category` (`string`: strictly `"Edible"` or `"Not Recommended (Hazardous)"`)
  * `caution_label_en` (`string`, optional `schema_version = 2` secondary badge, e.g., `"Toxic"` on *Buriring*, rendered on `FishDetailScreen`)
  * `caution_label_ceb` (`string`, optional `schema_version = 2` secondary badge, e.g., `"Makahilo"`)
  * `model_label` (`string`: maps model output label to catalog entry)
  * `image_asset` (`string`: drawable/asset key, e.g. `"fish_bangus"` → `res/drawable/fish_bangus.jpg` or `.webp`)
  * `verified_source` (`string`: citation or `"VERIFY"` if pending confirmation)
  * `updated_at` (`string`: ISO-8601 UTC string or schema revision tag—no schedule/release promise)
