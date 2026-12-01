> **Purpose:** Prevent data leakage by splitting fish datasets strictly by photo session or online source ID.
> **Owner Agent:** ML Agent / Data Agent
> **Read First:** [README.md](./README.md), [../DATASET.md](../DATASET.md)

# ADR-0009: Group-Split Dataset by Session / Source ID

* **Status:** Proposed
* **Context:** Taking multiple photos of the same fish specimen at Olango markets creates near-identical background, lighting, and scale patterns. Randomly shuffling individual images across Train/Val/Test splits leaks specimen features into evaluation and masks overfitting.
* **Decision:** Tag every image in `dataset_manifest.csv` with a `session_id` (same fish specimen, vendor batch, or online observation ID) and split 70/15/15 exclusively via `GroupShuffleSplit(groups=session_id)`.
* **Consequences:**
  * (+) Reported test accuracy reflects true generalization to unseen fish and backgrounds.
  * (-) Requires disciplined `session_id` logging during photo collection and slightly more effort to collect distinct specimens.
