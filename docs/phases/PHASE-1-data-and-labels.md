> **Purpose:** Phase 1 build playbook covering species verification, dataset collection, license tracking, labels, and Firestore seeding.
> **Owner Agent:** Data Agent & ML Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../CONTRACTS.md](../CONTRACTS.md), [../DATASET.md](../DATASET.md), [../DATA_MODEL.md](../DATA_MODEL.md)

# PHASE-1: Data, Labels & Seed Catalog

* **Owner Agent:** Data Agent (`seed_fish_catalog.json`, `firestore.rules`) & ML Agent (`dataset_manifest.csv`, `prepare_splits.py`)
* **Current Status:** `In Progress` — Android offline catalog (`assets/seed_fish_catalog.json`, `schema_version = 2`, 10 species + 2 categories) and 10 bundled `res/drawable/fish_*.jpg` photos are implemented. `/data` scripts, Firebase Spark seeding, and image dataset collection/splits remain pending.
* **Goal:** Produce a verified, leakage-free image dataset in Google Drive and populate Cloud Firestore (Spark) + bundled JSON fallback with verified species profiles.

## Entry Criteria
- [ ] Firebase Spark project created and `firestore.rules` published ([../DEVELOPMENT_SETUP.md](../DEVELOPMENT_SETUP.md)).
- [ ] Google Drive dataset folder structure created ([../DATASET.md](../DATASET.md)).

## Ordered Tasks (With Dependencies)
1. **Taxonomic & Vernacular Confirmation (`In Progress`):** Verify Cebuano local names (*Tanigue* / *Buriring* / *Gatasan* / *Taungan* / *Mameng*) and safety wordings against [../source/README.md](../source/README.md). *(Depends on: None)*
2. **Finalize Seed Catalog & Drawables (`Done in assets/ — Pending /data mirror`):** Expanded `assets/seed_fish_catalog.json` to `schema_version = 2` (10 species + 2 categories) and bundled 10 `res/drawable/fish_*.jpg` photos. Mirror to `data/firestore/seed_fish_catalog.json` when `/data/` is created. *(Depends on: Task 1)*
3. **Seed Cloud Firestore (`Pending`):** Create `data/scripts/seed_firestore.py`, run once from Windows 11, and verify read-only access in Firebase Console. *(Depends on: Task 2)*
4. **Olango Field Photo Collection (`Pending`):** Photograph whole fish at Olango Island markets/landing sites across angles and lighting, tagging unique `session_id`s. *(Depends on: Task 1)*
5. **Online CC Supplementation (`Pending`):** Download CC-licensed images (iNaturalist/GBIF, Wikimedia Commons, Roboflow Universe, Kaggle) for rare hazardous classes and `unknown_not_in_dataset`. *(Depends on: Task 1)*
6. **Curate & Split Dataset (`Pending`):** Record all images in `data/metadata/dataset_manifest.csv`, drop duplicates/watermarks, and run `prepare_splits.py` (`70/15/15` by `session_id`). *(Depends on: Tasks 4, 5)*

## Parallel Work Allowed
- **Android Agent** implemented [PHASE-3](./PHASE-3-app-core.md) (`Home`, `Identify`, `Guide`, `Settings`, `FishRepository`, EN/CEB string resources) using the bundled `assets/seed_fish_catalog.json` and `fish_*.jpg` drawables.

## Exit Criteria
- [ ] All categories + species documents exist in Firestore and match `assets/seed_fish_catalog.json` (`data/firestore/seed_fish_catalog.json`).
- [ ] Minimum `150` unique images per class organized in `data_splits/{train,val,test}` with zero `session_id` overlap across splits.
- [ ] `dataset_manifest.csv` tracks source and license for 100% of images.
