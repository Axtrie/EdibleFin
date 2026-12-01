> **Purpose:** Define unknown-class rejection, confidence threshold tuning, and hazardous-in-Top-3 safety rule.
> **Owner Agent:** ML Agent / Android Agent
> **Read First:** [README.md](./README.md), [../CONTRACTS.md](../CONTRACTS.md), [../ML_PIPELINE.md](../ML_PIPELINE.md)

# ADR-0008: Unknown Class, Confidence Threshold & Top-3 Hazard Caution

* **Status:** Proposed
* **Context:** Standard 7-class softmax classifiers always force every input (a hand, plate, or *Tilapia*) into one of the 7 trained fish species, creating dangerous false identifications. Furthermore, if a hazardous fish (*Stonefish*, *Buliring*, *Lionfish*) scores 20–30% as #2 while an edible fish scores 65% as #1, hiding Top-3 risks misleads the user.
* **Decision:** Include an explicit 8th class (`unknown_not_in_dataset`), enforce `CONFIDENCE_THRESHOLD = 0.72f` (tuned on validation split) routing uncertain outputs to `"Unable to Identify"`, display Top-3 alternatives, and show a mandatory Safety Caution banner whenever any hazardous class appears in Top-3 with `confidence >= 0.15f`.
* **Consequences:**
  * (+) Prevents forced wrong identifications on non-dataset inputs and surfaces look-alike hazard risks.
  * (-) Some valid low-light fish photos may route to `"Unable to Identify"`, requiring users to retake clearer shots.
