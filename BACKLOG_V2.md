> **Purpose:** Nice-to-have features and future enhancements explicitly deferred outside the EdibleFin MVP.
> **Owner Agent:** Governance (Solo Developer)
> **Read First:** [ROADMAP.md](./ROADMAP.md), [docs/PRODUCT.md](./docs/PRODUCT.md)

# BACKLOG_V2.md — Post-MVP & Deferred Ideas

Do **not** implement any item below until every exit criterion in [PHASE-5](./docs/phases/PHASE-5-hardening-release.md) passes on the Honor X7a.

1. **Additional Local Reef & Market Species:** Expand beyond the initial 7 classes (e.g., *Danggit*, *Lapu-lapu*, *Kitong*) after validating dataset availability.
2. **Real-Time Viewfinder Bounding/Live Classification:** Continuous CameraX `ImageAnalysis` frame preview instead of single-capture confirmation.
3. **Sub-Species / Look-Alike Comparison Carousel:** Side-by-side visual cues differentiating *Tulingan* (*Auxis rochei*) vs *Tanigue* (*Scomberomorus commerson*).
4. **Offline Text-to-Speech (Android TTS):** Read safety warnings aloud in English/Cebuano for bright-glare coastal usage.
5. **Recent Local Scan History (Session-Only in RAM):** Temporary in-memory list of scans during the active app session (never persisting user photos).
6. **INT8 Full Integer Quantization:** Shrink `.tflite` from ~5 MB to ~2.5 MB using a representative dataset *only if* post-quantization testing confirms zero regression on hazardous recall.
