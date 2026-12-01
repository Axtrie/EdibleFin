> **Purpose:** Solo-developer Git workflow, branching, commit conventions, verification checklist, agent commit rules, and excluded files policy.
> **Owner Agent:** Governance (Solo Developer)
> **Read First:** [AGENTS.md](./AGENTS.md), [.gitignore](./.gitignore), [docs/FOLDER_STRUCTURE.md](./docs/FOLDER_STRUCTURE.md)

# CONTRIBUTING.md — Solo Developer & Agent Git Workflow

## 1. Branching Strategy (Solo Developer)
* Keep `main` always buildable and runnable on the Honor X7a.
* Work on short-lived branches per phase or module:
  * `feat/data-seed`
  * `feat/ml-pipeline`
  * `feat/android-core`
  * `feat/identify-tflite`
  * `fix/<issue-slug>`
* Merge into `main` only after local verification passes.

---

## 2. Conventional Commit Format
Use `type(scope): imperative summary`:
* `feat(android): add FishRepository offline JSON fallback`
* `feat(ml): add session-grouped dataset splitter`
* `fix(android): apply ExifInterface rotation before TFLite crop`
* `docs(contracts): update CONFIDENCE_THRESHOLD after val sweep`
* `chore(data): update seed_fish_catalog verified sources`

---

## 3. How AI Coding Agents Commit / Hand Off
1. An agent may modify **only** the paths it owns in [AGENTS.md](./AGENTS.md).
2. Before concluding a session, update/propose an entry in [CHANGELOG.md](./CHANGELOG.md) under `## [Unreleased]`.
3. Never run `git add .` blindly if `data/raw/`, `*.keras`, or `serviceAccountKey.json` are present—run `git status` first to confirm `.gitignore` blocks all datasets and secrets.

---

## 4. Merge / Pre-Commit Checklist
- [ ] Zero login/auth code, zero cloud inference URLs, zero ads/analytics SDKs added.
- [ ] All constants match [docs/CONTRACTS.md](./docs/CONTRACTS.md).
- [ ] Android changes compile and pass lint from `android-app/` (`.\gradlew.bat compileDebugKotlin lintDebug`, see [docs/ANDROID_STUDIO_SETUP.md](./docs/ANDROID_STUDIO_SETUP.md)).
- [ ] New uncertain assumptions tagged `VERIFY` and listed in [docs/VERIFY_BEFORE_BUILD.md](./docs/VERIFY_BEFORE_BUILD.md).
- [ ] No datasets, `.keras` checkpoints, `local.properties`, `*.jks`, or Firebase service account keys staged in Git.
