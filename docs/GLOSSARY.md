> **Purpose:** Shared terminology dictionary across Android, ML, Data, and QA agents.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [CONTRACTS.md](./CONTRACTS.md), [PRODUCT.md](./PRODUCT.md)

# GLOSSARY.md — Domain & Technical Terms

| Term | Definition |
| :--- | :--- |
| **`Edible`** | Species-level edibility category for *Mulmul*, *Tulingan*, *Tanigue*, and *Bangus*. Does **not** guarantee freshness, absence of ciguatera/histamine, or safe preparation. |
| **`Not Recommended (Hazardous)`** | Safety category replacing `"Non-Edible"` for *Buliring*, *Stonefish*, and *Lionfish* due to toxins or venomous spines. |
| **`model_label`** | Exact lowercase string output class in `labels.txt` (`bangus`, `buliring`, `lionfish`, `mulmul`, `stonefish`, `tanigue`, `tulingan`, `unknown_not_in_dataset`), mapped to catalog species via `FishRepository.getByModelLabel()`. *(Catalog v2 in `assets/seed_fish_catalog.json` also includes `tamban_tuloy`, `danggit`, `buriring`, `gatasan`, `taungan`, and `mameng` pending Phase 2 label alignment.)* |
| **`unknown_not_in_dataset`** | 8th CNN class (index `7`) trained on non-target fish, market clutter, hands, and backgrounds to trigger `"Unable to Identify"`. |
| **Top-3 Rule (Hazardous-in-Top-3)** | Safety post-processing rule requiring a high-visibility caution banner if any hazardous species scores $\ge 15\%$ in the Top-3 predictions. |
| **Species-Level Awareness** | Knowing what species a fish belongs to biologically, distinct from assessing spoilage, bacteria, parasites, or toxins inside an individual specimen. |
| **TFLite (`Interpreter`)** | TensorFlow Lite on-device runtime executing `.tflite` neural networks offline on Android via `ByteBuffer` tensors. |
| **FP16 Quantization** | Post-training quantization storing weights in 16-bit floating point (`~5 MB`), cutting model size roughly in half with negligible accuracy loss. |
| **`session_id`** | Grouping identifier assigned to all photos from a single fish specimen, market stall batch, or online observation so splits never leak near-duplicates. |
| **Scombridae Caution** | Storage/histamine awareness note attached to *Tulingan* and *Tanigue* because dark-fleshed scombrids can develop histamine when left unchilled (`VERIFY` wording). |
| **Olango Local Names** | Cebuano/Visayan vernacular fish names (*Molmol*, *Tulingan*, *Tangigue* `VERIFY`, *Bangus*, *Buliring*, *Bantol* `VERIFY`, *Lalong* `VERIFY`). |
