# AdivinUp — Agent & Project Rules

## Spec-Driven Development (OpenSpec)
This repository uses **OpenSpec** (`openspec/`, schema `spec-driven`) as the source of truth for product behavior and feature development.

- **Main specifications** live under `openspec/specs/<capability>/spec.md`.
- **Every new feature or behavioral change** MUST start with an OpenSpec change proposal (using `/openspec-propose` or `openspec new change`), be implemented via `/openspec-apply-change`, and be archived into `openspec/specs/` via `/openspec-archive-change` once complete.
- Run `openspec validate --all` after modifying specs or change proposals.

## Engineering Guardrails
- **Bilingual Parity:** All user-facing UI strings and word decks must support both **English (EN)** and **Spanish (ES)** with instant in-app switching.
- **Sensor & Emulator Compatibility:** Tilt controls use `TYPE_GRAVITY` (fallback: low-pass `TYPE_ACCELEROMETER`) on the Z-axis and must remain testable via pure unit tests (`TiltStateMachine`) and on-screen fallback buttons.
- **Verification:** Before finishing any code change, run:
  ```powershell
  .\gradlew.bat testDebugUnitTest assembleDebug
  ```
- **Deploying to a Connected Device:**
  ```powershell
  adb install -r app\build\outputs\apk\debug\app-debug.apk
  adb shell am start -n com.zeneke.adivinup/com.adivinup.app.MainActivity
  ```
