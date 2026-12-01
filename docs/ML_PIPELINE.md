> **Purpose:** End-to-end CNN training pipeline on free Colab/Kaggle GPUs, architecture comparison, evaluation targets, unknown thresholding, and TFLite FP16 export + parity verification.
> **Owner Agent:** ML Agent
> **Read First:** [AGENTS.md](../AGENTS.md), [CONTRACTS.md](./CONTRACTS.md), [DATASET.md](./DATASET.md), [decisions/ADR-0007-model-architecture.md](./decisions/ADR-0007-model-architecture.md)

# ML_PIPELINE.md — CNN Training, Evaluation & TFLite Conversion

> **Current Status (`Blueprint — Pending Phase 1/2`):** `/ml-model/` scripts and `ediblefin_mobilenetv2_v1.tflite` have not yet been generated on disk. All Android-side classifier/preprocessing code (`TfliteFishClassifier.kt`, `CameraHandler.kt`, `ImageQualityChecker.kt`) is already implemented and matches this contract.

All tensor shapes, class order (`labels.txt`), normalization formulas, and threshold baselines are governed by [CONTRACTS.md](./CONTRACTS.md).

---

## 1. Model Architecture Trade-Off & Recommendation

| Candidate | Approx. Params | TFLite FP16 Size | Android CPU Speed | Small-Dataset Transfer Fit | Decision |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **Small Custom CNN (from scratch)** | ~1–2M | ~4–8 MB | Fast | Poor — overfits badly at 150–300 imgs/class | Reject |
| **EfficientNet-Lite0** | ~4.7M | ~6–8 MB | Moderate (~110–180 ms) | Good, slightly slower on mid-range ARM CPUs | Alternative |
| **MobileNetV3-Large** | ~5.4M | ~7 MB | Fast | Good, Hard-Swish can add quantization edge cases | Alternative |
| **MobileNetV2 (`alpha=1.0`, ImageNet)** | **~3.5M** | **~4.5–5 MB** | **Fast (`< 120 ms`)** | **Best convergence, stability & TFLite support** | **Recommended (`ADR-0007`)** |

**Justification:** MobileNetV2 is a Convolutional Neural Network (CNN) built on depthwise separable convolutions and inverted residual blocks—preserving `"CNN-based classification"` while keeping APK size and on-device latency tiny.

---

## 2. Leakage-Free Splits & Tourist-Realistic Augmentation
* **Anti-Leakage Split (`prepare_splits.py`):** Group images by `session_id` / `source_id` (`70% Train / 15% Validation / 15% Test`) via `GroupShuffleSplit` so frames from the same fish specimen or market stall never cross splits ([DATASET.md](./DATASET.md)).
* **Training Augmentation:** Horizontal flip, rotation ($\pm 25^\circ$), zoom (`0.8–1.2x`), contrast/brightness jitter ($\pm 20\%$), and slight blur/noise to mimic wet-scale specular glare, market ice, baskets, underwater tints, and coastal sunlight.

---

## 3. Training Stages, Class Weights & Checkpointing (Colab / Kaggle)
* **Class Weights for Imbalance:** Compute inverse-frequency weights with an additional **1.5x safety multiplier** on hazardous classes (`buliring`, `stonefish`, `lionfish` — indices `1, 2, 4` in [CONTRACTS.md](./CONTRACTS.md)).
* **Phase 1 (Frozen Backbone):** Freeze `MobileNetV2`, train `GlobalAveragePooling2D → Dropout(0.35) → Dense(8, softmax)` for `15 epochs` (`Adam lr=1e-3`, `batch_size=32`).
* **Phase 2 (Fine-Tuning):** Unfreeze top `30` layers (`BatchNormalization` kept frozen for stability on small batches), train `20 epochs` (`Adam lr=1e-5`, `EarlyStopping(patience=5, restore_best_weights=True)`), saving `best.keras` checkpoints directly to Google Drive (`/content/drive/MyDrive/EdibleFin/checkpoints/`).

---

## 4. Evaluation Protocol & Acceptance Targets
Report all metrics on the held-out **15% Test Split**:
* **Overall Accuracy:** $\ge 85\%$
* **Macro F1-Score:** $\ge 0.83$
* **Per-Class Recall (Hazardous: `buliring`, `stonefish`, `lionfish`):** $\ge 92\%$
* **Critical Safety Gate — Hazardous-as-Edible Error Rate:** **Target `0%` (hard ceiling `< 2%`)** — hazardous fish must never be predicted as `bangus`, `mulmul`, `tanigue`, or `tulingan`.
* **Look-Alike Pair Gate (`tulingan` vs `tanigue`):** Report pairwise confusion explicitly; target `< 10%` cross-confusion between *Tulingan* and *Tanigue*.
* **Unknown Rejection Gate:** Tune `CONFIDENCE_THRESHOLD` ([CONTRACTS.md](./CONTRACTS.md)) on the **Validation Split** to maximize unknown rejection while preserving $\ge 85\%$ recall on valid species.

---

## 5. TFLite Export & Keras-vs-TFLite Parity Verification
* Export **Float16 quantized `.tflite`** (`~4.5–5 MB`, `< 0.2%` accuracy drop vs Float32) without embedding a second `Rescaling` layer so TFLite inputs match the external `[-1.0, 1.0]` contract in [CONTRACTS.md](./CONTRACTS.md).
* Run `export_tflite.py` parity verification across 50 test images: assert `max(abs(keras_probs - tflite_probs)) < 0.01` and generate `golden_test_vectors.json` for Android parity tests.

---

## 6. Python Commented Skeletons

```python
# ml-model/src/prepare_splits.py
# Splits dataset strictly by session_id / source_id to prevent near-duplicate leakage
import shutil
from pathlib import Path
import pandas as pd
from sklearn.model_selection import GroupShuffleSplit

MANIFEST = Path("data/metadata/dataset_manifest.csv")
RAW_ROOT = Path("data/raw")
OUT_ROOT = Path("data_splits")

def main():
    df = pd.read_csv(MANIFEST)
    # Require verified_label and session_id on every row
    df = df[df["verified_label"].notna() & df["session_id"].notna()].reset_index(drop=True)

    gss1 = GroupShuffleSplit(n_splits=1, test_size=0.30, random_state=42)
    train_idx, temp_idx = next(gss1.split(df, df["verified_label"], groups=df["session_id"]))
    train_df, temp_df = df.iloc[train_idx], df.iloc[temp_idx].reset_index(drop=True)

    gss2 = GroupShuffleSplit(n_splits=1, test_size=0.50, random_state=42)
    val_idx, test_idx = next(gss2.split(temp_df, temp_df["verified_label"], groups=temp_df["session_id"]))
    val_df, test_df = temp_df.iloc[val_idx], temp_df.iloc[test_idx]

    for split_name, split_df in [("train", train_df), ("val", val_df), ("test", test_df)]:
        for _, row in split_df.iterrows():
            src = RAW_ROOT / row["verified_label"] / row["filename"]
            dst = OUT_ROOT / split_name / row["verified_label"] / row["filename"]
            dst.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(src, dst)
        print(f"{split_name}: {len(split_df)} images")

if __name__ == "__main__":
    main()
```

```python
# ml-model/src/train.py
# Execute on Google Colab / Kaggle GPU with checkpoints saved to Google Drive
import numpy as np
import tensorflow as tf
from tensorflow.keras import layers, models
from tensorflow.keras.applications import MobileNetV2
from sklearn.utils.class_weight import compute_class_weight

IMG_SIZE = (224, 224)  # Per docs/CONTRACTS.md
BATCH_SIZE = 32
DRIVE_CKPT = "/content/drive/MyDrive/EdibleFin/checkpoints/best.keras"

train_ds = tf.keras.utils.image_dataset_from_directory(
    "data_splits/train", image_size=IMG_SIZE, batch_size=BATCH_SIZE, label_mode="categorical"
)
val_ds = tf.keras.utils.image_dataset_from_directory(
    "data_splits/val", image_size=IMG_SIZE, batch_size=BATCH_SIZE, label_mode="categorical"
)
class_names = train_ds.class_names  # Must match labels.txt in docs/CONTRACTS.md

# Compute balanced class weights + 1.5x safety boost for hazardous classes
y_train_idx = np.concatenate([np.argmax(y.numpy(), axis=1) for _, y in train_ds])
weights = compute_class_weight("balanced", classes=np.arange(len(class_names)), y=y_train_idx)
class_weights = {i: float(w) for i, w in enumerate(weights)}
for idx, name in enumerate(class_names):
    if name in {"buliring", "stonefish", "lionfish"}:
        class_weights[idx] *= 1.5

# External normalization contract: scale [0, 255] -> [-1.0, 1.0] ONLY in dataset map
# so the exported TFLite graph expects [-1.0, 1.0] directly (matching Android ByteBuffer)
def normalize_fn(images, labels):
    return (tf.cast(images, tf.float32) / 127.5) - 1.0, labels

train_norm = train_ds.map(normalize_fn).prefetch(tf.data.AUTOTUNE)
val_norm = val_ds.map(normalize_fn).prefetch(tf.data.AUTOTUNE)

aug = tf.keras.Sequential([
    layers.RandomFlip("horizontal"),
    layers.RandomRotation(0.12),
    layers.RandomZoom(0.15),
    layers.RandomContrast(0.2),
])

base = MobileNetV2(input_shape=(224, 224, 3), include_top=False, weights="imagenet")
base.trainable = False

inputs = layers.Input(shape=(224, 224, 3))
x = aug(inputs)
x = base(x, training=False)
x = layers.GlobalAveragePooling2D()(x)
x = layers.Dropout(0.35)(x)
outputs = layers.Dense(len(class_names), activation="softmax")(x)
model = models.Model(inputs, outputs)

# Phase 1: Train classification head
model.compile(optimizer=tf.keras.optimizers.Adam(1e-3), loss="categorical_crossentropy", metrics=["accuracy"])
model.fit(train_norm, validation_data=val_norm, epochs=15, class_weight=class_weights)

# Phase 2: Fine-tune top 30 layers (keep BatchNorm frozen)
base.trainable = True
for layer in base.layers[:-30]:
    layer.trainable = False
for layer in base.layers:
    if isinstance(layer, layers.BatchNormalization):
        layer.trainable = False

model.compile(optimizer=tf.keras.optimizers.Adam(1e-5), loss="categorical_crossentropy", metrics=["accuracy"])
callbacks = [
    tf.keras.callbacks.EarlyStopping(patience=5, restore_best_weights=True),
    tf.keras.callbacks.ModelCheckpoint(DRIVE_CKPT, save_best_only=True, monitor="val_loss"),
]
model.fit(train_norm, validation_data=val_norm, epochs=20, class_weight=class_weights, callbacks=callbacks)
```

```python
# ml-model/src/evaluate.py
import numpy as np
import tensorflow as tf
from sklearn.metrics import classification_report, confusion_matrix

model = tf.keras.models.load_model("checkpoints/best.keras")
raw_test = tf.keras.utils.image_dataset_from_directory(
    "data_splits/test", image_size=(224, 224), batch_size=32, shuffle=False
)
names = raw_test.class_names
test_norm = raw_test.map(lambda x, y: ((tf.cast(x, tf.float32) / 127.5) - 1.0, y))

y_true = np.concatenate([y.numpy() for _, y in raw_test])
y_probs = model.predict(test_norm)
y_pred = np.argmax(y_probs, axis=1)

print(classification_report(y_true, y_pred, target_names=names, digits=4))
cm = confusion_matrix(y_true, y_pred)
print("Confusion Matrix:\n", cm)

hazardous = {"buliring", "stonefish", "lionfish"}
edible = {"bangus", "mulmul", "tanigue", "tulingan"}
haz_as_edible = sum(cm[i, j] for i, t in enumerate(names) if t in hazardous for j, p in enumerate(names) if p in edible)
print(f"Hazardous misclassified as Edible: {haz_as_edible}")

# Specific Scombridae pair check
t_idx, g_idx = names.index("tulingan"), names.index("tanigue")
print(f"Tulingan->Tanigue: {cm[t_idx, g_idx]} | Tanigue->Tulingan: {cm[g_idx, t_idx]}")
```

```python
# ml-model/src/export_tflite.py
import json
from pathlib import Path
import numpy as np
from PIL import Image
import tensorflow as tf

KERAS_PATH = "checkpoints/best.keras"
TFLITE_OUT = Path("exports/ediblefin_mobilenetv2_v1.tflite")
LABELS = ["bangus", "buliring", "lionfish", "mulmul", "stonefish", "tanigue", "tulingan", "unknown_not_in_dataset"]

model = tf.keras.models.load_model(KERAS_PATH)
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
converter.target_spec.supported_types = [tf.float16]
tflite_bytes = converter.convert()

TFLITE_OUT.parent.mkdir(parents=True, exist_ok=True)
TFLITE_OUT.write_bytes(tflite_bytes)
(TFLITE_OUT.parent / "labels.txt").write_text("\n".join(LABELS) + "\n", encoding="utf-8")

# Parity verification against Keras model on sample image
interpreter = tf.lite.Interpreter(model_path=str(TFLITE_OUT))
interpreter.allocate_tensors()
in_idx = interpreter.get_input_details()[0]["index"]
out_idx = interpreter.get_output_details()[0]["index"]

def preprocess_center_crop(img_path: str) -> np.ndarray:
    img = Image.open(img_path).convert("RGB")
    side = min(img.size)
    left, top = (img.width - side) // 2, (img.height - side) // 2
    img = img.crop((left, top, left + side, top + side)).resize((224, 224), Image.Resampling.BILINEAR)
    arr = (np.asarray(img, dtype=np.float32) / 127.5) - 1.0
    return np.expand_dims(arr, axis=0)

# Compare sample vectors and save golden_test_vectors.json for Android QA
```
