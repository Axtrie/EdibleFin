> **Purpose:** Select Jetpack Compose (Material 3) + MVVM + Manual DI over XML Views and Hilt.
> **Owner Agent:** Android Agent
> **Read First:** [README.md](./README.md), [../ANDROID_CLIENT.md](../ANDROID_CLIENT.md)

# ADR-0006: Jetpack Compose (Material 3), MVVM & Manual DI

* **Status:** Accepted
* **Context:** A solo beginner-to-intermediate developer needs fast UI iteration, clean state transitions (Loading / Identified / Unable to Identify / Quality Warning), bilingual switching, theme switching (Automatic/Light/Dark), and minimal Gradle annotation-processor friction.
* **Decision:** Use **Jetpack Compose + Material 3** for all UI screens, **MVVM + Repository** (`StateFlow`), and **Manual DI (`AppContainer`)** in `Application` instead of XML Views or Hilt. Structure bottom navigation across `Home`, `Identify`, `Guide`, and `Settings` (with pushed `Languages`, `Theme`, and `About` screens) using a floating navigation bar with soft background scrim.
* **Consequences:**
  * (+) Declarative state rendering eliminates XML `findViewById`/adapter boilerplate; manual DI avoids `kapt`/`ksp` build errors for a 5-dependency graph.
  * (-) CameraX preview requires wrapping `PreviewView` inside Compose `AndroidView` (or `camera-compose` artifact, `VERIFY`).
