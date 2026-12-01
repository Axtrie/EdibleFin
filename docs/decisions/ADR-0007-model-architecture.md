> **Purpose:** Select MobileNetV2 ImageNet transfer learning + FP16 TFLite export over custom CNN, MobileNetV3, or EfficientNet-Lite.
> **Owner Agent:** ML Agent
> **Read First:** [README.md](./README.md), [../ML_PIPELINE.md](../ML_PIPELINE.md)

# ADR-0007: MobileNetV2 Transfer Learning & FP16 TFLite Export

* **Status:** Proposed
* **Context:** With 150–300+ images per class and a target device latency budget of `< 250 ms` on mid-range Android CPUs, training a custom CNN from scratch overfits severely. `EfficientNet-Lite0` is slightly slower on mid-range CPUs, and `MobileNetV3` Hard-Swish layers occasionally complicate TFLite quantization.
* **Decision:** Use **MobileNetV2 (`alpha=1.0`, ImageNet weights)** with two-phase fine-tuning (head training → top 30 layers), exported as **Float16 quantized `.tflite`** (`~4.5–5 MB`).
* **Consequences:**
  * (+) Fast convergence on free Colab/Kaggle GPUs, `< 120 ms` CPU inference on target Android hardware, negligible FP16 accuracy loss (`< 0.2%`), and preserves `"CNN-based classification"` accuracy.
  * (-) Slightly larger file (~5 MB) than INT8 (~2.5 MB), which remains acceptable within the `< 45 MB` APK target.
