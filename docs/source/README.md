> **Purpose:** Source-of-truth taxonomic and licensing guidelines (FishBase, NFRDI, iNaturalist/GBIF, Wikimedia Commons) and workflow to promote `VERIFY` fish facts to verified.
> **Owner Agent:** Data Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../DATA_MODEL.md](../DATA_MODEL.md), [../VERIFY_BEFORE_BUILD.md](../VERIFY_BEFORE_BUILD.md)

# docs/source/README.md — Source-of-Truth & Fact Verification

## 1. Approved Biological & Vernacular References
1. **FishBase (`fishbase.se`):** Primary reference for valid scientific names (*Auxis rochei*, *Scomberomorus commerson*, *Chanos chanos*, subfamily *Scarinae*, family *Tetraodontidae*, genus *Synanceia*, genus *Pterois*), habitat, and Philippine vernacular entries.
2. **NFRDI (National Fisheries Research and Development Institute):** Parrotfish (*Molmol*) stock assessment supporting group-level treatment of *Mulmul / Molmol* (`Scarinae`).
3. **BFAR (Bureau of Fisheries and Aquatic Resources) & Local Olango Island Vendors:** Required to confirm regional Cebuano vernacular names (*Tanigue* Cebuano variant, *Buliring* local pufferfish species, *Bantol*/*Lupo* for stonefish, *Lalong* for lionfish) and local handling/storage cautions.
4. **iNaturalist / GBIF & Wikimedia Commons:** Secondary image sources strictly filtered for `CC0`, `CC-BY`, `CC-BY-SA`, or `CC-BY-NC` (academic/non-commercial) with attribution logged in `dataset_manifest.csv`.

---

## 2. How a Fish Fact Moves from `VERIFY` to Verified
1. **Check Primary Source:** Confirm the biological claim (e.g., Scombridae histamine risk, Tetraodontidae tetrodotoxin note, *Synanceia*/*Pterois* venom note) or Cebuano translation with a native Cebuano speaker + FishBase/BFAR reference.
2. **Record `verified_source`:** Update the species' `verified_source` field in `data/firestore/seed_fish_catalog.json` with the exact citation (e.g., `"FishBase; BFAR Region VII; Olango Santa Rosa vendor check"`).
3. **Remove `VERIFY` Tag:** Delete the `(VERIFY)` marker from `seed_fish_catalog.json` and Android `strings.xml`, re-run `seed_firestore.py`, sync `assets/seed_fish_catalog.json`, and mark the row resolved in [../VERIFY_BEFORE_BUILD.md](../VERIFY_BEFORE_BUILD.md).
