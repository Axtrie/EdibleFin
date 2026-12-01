> **Purpose:** Technical and execution risk register with concrete mitigations across dataset, ML safety, hardware, free tiers, and workflow.
> **Owner Agent:** Governance / QA Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [ROADMAP.md](../ROADMAP.md), [ML_PIPELINE.md](./ML_PIPELINE.md)

# RISK_REGISTER.md — Project Risk Register

| Risk ID | Risk | Impact | Likelihood | Concrete Mitigation |
| :--- | :--- | :--- | :--- | :--- |
| **R-01** | **Small or imbalanced dataset** (especially *Stonefish*, *Lionfish*, *Buriring*, *Taungan*, *Mameng*) | High | High | Capture multi-angle specimens at Olango markets + supplement via CC-licensed iNaturalist/GBIF/Wikimedia/Roboflow; use MobileNetV2 transfer learning + balanced class weights. |
| **R-02** | **Dataset leakage from burst photos** (same fish in train & test) | High | High | Enforce `session_id` grouping in `prepare_splits.py` (`GroupShuffleSplit`) and validate with unseen market field photos (`PHASE-5`). |
| **R-03** | **Hazardous fish misclassified as Edible** | Critical | Medium | Apply `1.5x` loss weight penalty on hazardous classes, tune `CONFIDENCE_THRESHOLD`, and surface the Top-3 hazardous caution banner ([CONTRACTS.md](./CONTRACTS.md)). |
| **R-04** | **Look-alike confusion (e.g., Parrotfish vs Bumphead Parrotfish, Tuna/Mackerel pairs)** | Medium | Medium | Collect `200+` varied photos of each species, emphasize full-body framing in Identify tips, and evaluate pairwise confusion explicitly in `evaluate.py`. |
| **R-05** | **Preprocessing mismatch ("Colab works, phone fails")** | High | Medium | Lock single external `[-1.0, 1.0]` normalization + center-crop + EXIF orientation in [CONTRACTS.md](./CONTRACTS.md) and run golden-vector parity tests on target Android hardware. |
| **R-06** | **Poor field lighting, wet glare, or blurry camera shots** | Medium | High | Add blur/brightness `ImageQualityChecker` warning before inference and include glare/shade augmentations during Colab training. |
| **R-07** | **Spark plan daily quota exhaustion or offline first boot** | Medium | Low | Fetch catalog docs once per cold start, persist to `DataStoreCatalogCache`, keep Firestore persistent cache ON, and bundle `assets/seed_fish_catalog.json` fallback. |
| **R-08** | **Colab GPU disconnect or Windows 11 16 GB RAM bottleneck** | Medium | Medium | Save `.keras` checkpoints directly to Google Drive every epoch; keep training exclusively on Colab/Kaggle and use Android Studio Profiler to keep app RAM `< 220 MB`. |
| **R-09** | **Scope creep / schedule slippage** | High | Medium | Keep MVP strictly aligned with [ROADMAP.md](../ROADMAP.md); run UI core build in parallel with dataset gathering. |
