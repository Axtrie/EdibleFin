> **Purpose:** Lock 100% on-device TensorFlow Lite inference and permanently exclude cloud inference servers.
> **Owner Agent:** Governance / ML Agent / Android Agent
> **Read First:** [README.md](./README.md), [../ARCHITECTURE.md](../ARCHITECTURE.md), [../CONTRACTS.md](../CONTRACTS.md)

# ADR-0002: 100% On-Device TensorFlow Lite Inference

* **Status:** Accepted
* **Context:** Coastal markets and beaches on Olango Island have unreliable cellular data. Server-based inference (Hugging Face Spaces, Cloud Run, Firebase Functions, custom FastAPI servers) also introduces cold-start delays, maintenance overhead, potential billing, and photo-privacy concerns.
* **Decision:** Execute all image classification 100% on-device using TensorFlow Lite (`Interpreter` + Support Library) with a bundled `.tflite` model in `assets/`. Exclude all cloud inference endpoints and backend servers permanently.
* **Consequences:**
  * (+) `< 250 ms` warm inference on physical Android devices, 100% offline identification, and user photos never leave the device.
  * (-) APK size increases by ~5 MB for the model weights (well within `< 45 MB` budget).
