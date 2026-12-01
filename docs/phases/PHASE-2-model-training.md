> **Purpose:** Phase 2 build playbook covering MobileNetV2 training on Colab/Kaggle, safety evaluation, unknown thresholding, and TFLite export.
> **Owner Agent:** ML Agent
> **Read First:** [../../AGENTS.md](../../AGENTS.md), [../CONTRACTS.md](../CONTRACTS.md), [../ML_PIPELINE.md](../ML_PIPELINE.md)

# PHASE-2: Model Training & TFLite Export

* **Owner Agent:** ML Agent
* **Current Status:** `Pending` — `/ml-model/` directory and `.tflite` model file have not yet been created; awaiting Phase 1 image dataset & label alignment ([../VERIFY_BEFORE_BUILD.md](../VERIFY_BEFORE_BUILD.md) #15).
* **Goal:** Train, evaluate, and export `ediblefin_mobilenetv2_v1.tflite` meeting all accuracy and hazardous-safety gates.

## Entry Criteria
- [ ] [PHASE-1](./PHASE-1-data-and-labels.md) exit criteria met (`data_splits/{train,val,test}` ready in Google Drive).

## Ordered Tasks (With Dependencies)
1. **Configure Colab/Kaggle Notebook:** Mount Google Drive and verify `train_ds.class_names` matches `labels.txt` in [../CONTRACTS.md](../CONTRACTS.md) alphabetically. *(Depends on: Phase 1)*
2. **Phase 1 Head Training:** Freeze MobileNetV2 base, apply class weights (`1.5x` boost on hazardous classes), train `15 epochs`. *(Depends on: Task 1)*
3. **Phase 2 Fine-Tuning:** Unfreeze top 30 layers (keep `BatchNormalization` frozen), train with `EarlyStopping` saving `best.keras` to Google Drive. *(Depends on: Task 2)*
4. **Validation Threshold Tuning:** Sweep `CONFIDENCE_THRESHOLD` on `data_splits/val` (`0.72f` baseline) to balance unknown rejection vs. valid recall; propose update to [../CONTRACTS.md](../CONTRACTS.md) if tuned. *(Depends on: Task 3)*
5. **Test Evaluation & Look-Alike Check:** Run `evaluate.py` on `data_splits/test`; inspect Hazardous-as-Edible errors and *Tulingan* vs *Tanigue* / look-alike confusion. *(Depends on: Task 4)*
6. **TFLite FP16 Export & Parity Vectors:** Run `export_tflite.py`, verify Keras-vs-TFLite max delta `< 0.01`, and output `labels.txt` + `golden_test_vectors.json`. *(Depends on: Task 5)*

## Parallel Work Allowed
- **Android Agent** has completed [PHASE-3](./PHASE-3-app-core.md) and the Android-side classifier/UI wiring of [PHASE-4](./PHASE-4-identify-and-integration.md).

## Exit Criteria
- [ ] Overall Test Accuracy $\ge 85\%$, Macro F1 $\ge 0.83$, Hazardous Recall $\ge 92\%$.
- [ ] Hazardous-as-Edible error rate $= 0\%$ (hard ceiling $< 2\%$).
- [ ] Pairwise look-alike cross-confusion $< 10\%$.
- [ ] `ediblefin_mobilenetv2_v1.tflite`, `labels.txt`, and `golden_test_vectors.json` verified and placed in `android-app/app/src/main/assets/`.
