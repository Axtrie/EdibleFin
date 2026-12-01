> **Purpose:** Lock species-level edibility boundaries, safe category naming, and mandatory bilingual disclaimers.
> **Owner Agent:** Governance / Data Agent
> **Read First:** [README.md](./README.md), [../PRODUCT.md](../PRODUCT.md)

# ADR-0004: Species-Level Edibility Scope, Category Labels & Fixed Disclaimer

* **Status:** Accepted
* **Context:** A photo-based species classifier cannot detect bacterial spoilage, ciguatera toxin accumulation, histamine levels, heavy metals, or personal allergies. Labeling hazardous fish simply `"Non-Edible"` also fails to communicate envenomation/handling risks (e.g., *Stonefish*, *Lionfish*).
* **Decision:** Use strictly `"Edible"` and `"Not Recommended (Hazardous)"` as categories. Display a non-dismissible English/Cebuano disclaimer on every Result and Guide Detail screen clarifying `"Species-based awareness only"` and never include cooking or medical advice.
* **Consequences:**
  * (+) Protects users against over-trusting AI output and clarifies handling hazards vs. dietary toxicity.
  * (-) Requires disciplined UI layout so the disclaimer remains visible without cluttering small screens.
